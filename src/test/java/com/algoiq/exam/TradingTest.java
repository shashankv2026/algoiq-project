package com.algoiq.exam;

import com.algoiq.exam.DTO.OrderRequest;
import com.algoiq.exam.Model.*;
import com.algoiq.exam.Service.TradeOrderService;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "app.feed.enabled=false")
class TradingTest {
	@Autowired TradeOrderService service;

	@BeforeEach void reset() { price("1500"); }
	void price(String p) { service.applyPrice("INFY", new BigDecimal(p)); }
	TradeOrder order(String user, Side side, int qty, String limit) {
		OrderRequest r = new OrderRequest();
		r.setSymbol("INFY"); r.setSide(side); r.setQuantity(qty);
		r.setOrderType(limit == null ? OrderType.MARKET : OrderType.LIMIT);
		if (limit != null) r.setPrice(new BigDecimal(limit));
		return service.placeOrder(r, user);
	}

	@Test void marketBuyCompletes() { assertEquals("Complete", order("a", Side.BUY, 10, null).getStatus()); }
	@Test void rejectsWithoutFunds() { assertEquals("Insufficient funds", order("b", Side.BUY, 70, null).getReason()); }
	@Test void rejectsWithoutHoldings() { assertEquals("Insufficient holdings", order("c", Side.SELL, 1, null).getReason()); }
	@Test void cancelTwiceFails() {
		long id = order("d", Side.BUY, 5, "1490").getId();
		assertEquals("Cancelled", service.cancel(id, "d", false).getStatus());
		assertThrows(ResponseStatusException.class, () -> service.cancel(id, "d", false));
	}
	@Test void profitAndLoss() {
		order("e", Side.BUY, 10, null);
		price("1530");
		order("e", Side.SELL, 4, null);
		price("1520");
		String result = service.portfolio("e").toString();
		assertTrue(result.contains("realised=120.00"));
		assertTrue(result.contains("mtm=120.00"));
	}
	
	@Test
	void limitBuyFillsWhenPriceReached() {
	    TradeOrder placed = order("f", Side.BUY, 5, "1490");
	    assertEquals("Open", placed.getStatus());

	    price("1485");

	    TradeOrder after = service.getOrders("f").get(0);
	    assertEquals("Complete", after.getStatus());
	    assertEquals(0, after.getPrice().compareTo(new BigDecimal("1490")));
	}
}
