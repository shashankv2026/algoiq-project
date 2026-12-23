package com.algoiq.exam.Service;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import com.algoiq.exam.DTO.OrderRequest;
import com.algoiq.exam.Exception.InstrumentNotFoundException;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

/** Changes are synchronized, and each transaction commits inside the lock. */
@Service
public class TradeOrderService {
	private static final BigDecimal STEP = new BigDecimal("0.05");
	private final TradeOrderRepository orders;
	private final InstrumentRepository instruments;
	private final AccountRepository accounts;
	private final TransactionTemplate tx;

	public TradeOrderService(TradeOrderRepository o, InstrumentRepository i, AccountRepository a, TransactionTemplate t) {
		orders = o; instruments = i; accounts = a; tx = t;
	}

	public synchronized TradeOrder placeOrder(OrderRequest r, String user) {
		return tx.execute(s -> {
			Instrument in = instrument(r.getSymbol());
			boolean limit = r.getOrderType() == OrderType.LIMIT;
			BigDecimal price = limit ? r.getPrice() : in.getLastPrice();
			if (price == null || price.signum() <= 0 || (limit && price.remainder(STEP).signum() != 0))
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be a positive multiple of 0.05");
			TradeOrder o = new TradeOrder();
			o.setUsername(user);
			o.setSymbol(in.getSymbol());
			o.setSide(r.getSide());
			o.setOrderType(r.getOrderType());
			o.setQuantity(r.getQuantity());
			o.setPrice(price);
			o.setCreatedAt(LocalDateTime.now());
			if (r.getSide() == Side.BUY && total(price, r.getQuantity()).compareTo(available(user)) > 0)
				o.setReason("Insufficient funds");
			if (r.getSide() == Side.SELL && r.getQuantity() > sellable(user, in.getSymbol()))
				o.setReason("Insufficient holdings");
			o.setStatus(o.getReason() == null ? "Open" : "Rejected");
			orders.save(o);
			if (!limit && o.getReason() == null) fill(o);
			return o;
		});
	}

	public List<TradeOrder> getOrders(String user) {
		return orders.findByUsernameOrderByCreatedAtDesc(user);
	}

	public synchronized TradeOrder cancel(long id, String user, boolean admin) {
		return tx.execute(s -> {
			TradeOrder o = orders.findById(id).filter(x -> admin || user.equals(x.getUsername()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
			if (!"Open".equals(o.getStatus()))
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only open orders can be cancelled");
			o.setStatus("Cancelled");
			return o;
		});
	}

	public synchronized void tick() {
		for (Instrument in : instruments.findAll()) {
			if (in.getLastPrice() == null || in.getLastPrice().signum() <= 0) continue;
			double move = 1 + ThreadLocalRandom.current().nextDouble(-0.005, 0.005);
			applyPrice(in.getSymbol(), in.getLastPrice().multiply(BigDecimal.valueOf(move))
				.divide(STEP, 0, RoundingMode.HALF_UP).multiply(STEP).max(STEP));
		}
	}

	public synchronized void applyPrice(String symbol, BigDecimal price) {
		tx.executeWithoutResult(s -> {
			Instrument in = instrument(symbol);
			if (in.getOpenPrice() == null) in.setOpenPrice(in.getLastPrice());
			in.setLastPrice(price);
			for (TradeOrder o : orders.findByStatus("Open")) {
				if (!o.getSymbol().equals(symbol)) continue;
				int c = price.compareTo(o.getPrice());
				if (o.getSide() == Side.BUY ? c <= 0 : c >= 0) fill(o);
			}
		});
	}

	public synchronized Map<String, Object> portfolio(String user) {
		return tx.execute(s -> {
			List<Map<String, Object>> list = new ArrayList<>();
			List<Map<String, Object>> sales = new ArrayList<>();
			holdings(user, sales).forEach((symbol, h) -> {
				BigDecimal price = instruments.findBySymbol(symbol).map(Instrument::getLastPrice).orElse(h[1]);
				list.add(Map.of("symbol", symbol, "quantity", h[0].intValue(), "average", money(h[1]),
					"price", price, "realised", money(h[2]), "mtm", money(price.subtract(h[1]).multiply(h[0]))));
			});
			Collections.reverse(sales);
			return Map.of("funds", available(user), "positions", list, "sales", sales);
		});
	}

	/** symbol -> {quantity, average price, realised P&L} */
	private Map<String, BigDecimal[]> holdings(String user) {
		return holdings(user, new ArrayList<>());
	}

	private Map<String, BigDecimal[]> holdings(String user, List<Map<String, Object>> sales) {
		Map<String, BigDecimal[]> map = new TreeMap<>();
		for (TradeOrder o : orders.findByUsernameAndStatusOrderByFilledAtAscIdAsc(user, "Complete")) {
			BigDecimal[] h = map.computeIfAbsent(o.getSymbol(),
				k -> new BigDecimal[] { BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO });
			BigDecimal qty = BigDecimal.valueOf(o.getQuantity());
			if (o.getSide() == Side.BUY) {
				h[1] = h[1].multiply(h[0]).add(o.getPrice().multiply(qty))
					.divide(h[0].add(qty), 6, RoundingMode.HALF_UP);
				h[0] = h[0].add(qty);
			} else {
				h[2] = h[2].add(o.getPrice().subtract(h[1]).multiply(qty));
				h[0] = h[0].subtract(qty);
				sales.add(Map.of("time", o.getFilledAt().toString(), "symbol", o.getSymbol(), "quantity", o.getQuantity(),
					"buy", money(h[1]), "sell", money(o.getPrice()), "profit", money(o.getPrice().subtract(h[1]).multiply(qty))));
			}
		}
		return map;
	}

	private void fill(TradeOrder o) {
		Account a = account(o.getUsername());
		BigDecimal value = total(o.getPrice(), o.getQuantity());
		a.setFunds(o.getSide() == Side.BUY ? a.getFunds().subtract(value) : a.getFunds().add(value));
		o.setStatus("Complete");
		o.setFilledAt(LocalDateTime.now());
	}

	/** Funds minus money reserved by open BUY orders. */
	private BigDecimal available(String user) {
		BigDecimal funds = account(user).getFunds();
		for (TradeOrder o : orders.findByStatus("Open"))
			if (user.equals(o.getUsername()) && o.getSide() == Side.BUY)
				funds = funds.subtract(total(o.getPrice(), o.getQuantity()));
		return funds;
	}

	private int sellable(String user, String symbol) {
		BigDecimal[] h = holdings(user).get(symbol);
		int reserved = orders.findByStatus("Open").stream()
			.filter(o -> user.equals(o.getUsername()) && symbol.equals(o.getSymbol()) && o.getSide() == Side.SELL)
			.mapToInt(TradeOrder::getQuantity).sum();
		return (h == null ? 0 : h[0].intValue()) - reserved;
	}

	private Account account(String user) {
		return accounts.findById(user).orElseGet(() -> {
			Account a = new Account();
			a.setUsername(user);
			a.setFunds(new BigDecimal("100000.00"));
			return accounts.save(a);
		});
	}
	private Instrument instrument(String symbol) {
		return instruments.findBySymbol(symbol).orElseThrow(() -> new InstrumentNotFoundException("Instrument not found"));
	}
	private static BigDecimal total(BigDecimal p, int q) { return p.multiply(BigDecimal.valueOf(q)); }
	private static BigDecimal money(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP); }
}
