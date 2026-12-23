package com.algoiq.exam.Controller;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class UserController {
	private final TradeOrderService service;
	private final WatchlistRepository watchlist;
	private final InstrumentRepository instruments;

	public UserController(TradeOrderService s, WatchlistRepository w, InstrumentRepository i) {
		service = s; watchlist = w; instruments = i;
	}

	@GetMapping("/me")
	public Map<String, Object> me(Authentication auth, CsrfToken csrf) {
		boolean viewer = auth.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_VIEWER"));
		return Map.of("name", auth.getName(), "canTrade", !viewer, "isAdmin", auth.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN")), "header", csrf.getHeaderName(), "token", csrf.getToken());
	}
	@GetMapping("/positions")
	public Map<String, Object> positions(Authentication auth) { return service.portfolio(auth.getName()); }

	@GetMapping("/watchlist")
	public List<String> list(Authentication auth) {
		return watchlist.findByUsername(auth.getName()).stream().map(WatchlistItem::getSymbol).toList();
	}
	@PostMapping("/watchlist/{symbol}")
	public void add(@PathVariable String symbol, Authentication auth) {
		if (!instruments.existsBySymbol(symbol))
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Instrument not found");
		if (list(auth).contains(symbol)) {
		    throw new ResponseStatusException(HttpStatus.CONFLICT, symbol + "Already present in your watchlist");
		}
		WatchlistItem item = new WatchlistItem();
		item.setUsername(auth.getName());
		item.setSymbol(symbol);
		watchlist.save(item);
	}
	@DeleteMapping("/watchlist/{symbol}")
	public void remove(@PathVariable String symbol, Authentication auth) {
		watchlist.findByUsername(auth.getName()).stream()
			.filter(w -> w.getSymbol().equals(symbol)).forEach(watchlist::delete);
	}
}
