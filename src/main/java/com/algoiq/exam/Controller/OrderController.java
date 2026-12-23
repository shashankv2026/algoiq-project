package com.algoiq.exam.Controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.algoiq.exam.DTO.OrderRequest;
import com.algoiq.exam.Model.TradeOrder;
import com.algoiq.exam.Service.TradeOrderService;
import jakarta.validation.Valid;

@RestController
public class OrderController {

	private TradeOrderService service;

	@Autowired
	public OrderController(TradeOrderService service) {
		super();
		this.service = service;
	}
	
	
	@PostMapping("/api/orders")
	public TradeOrder createTradeOrder(@Valid @RequestBody OrderRequest request, Authentication auth) {
		
		return service.placeOrder(request, auth.getName());
	}
	
	@GetMapping("/api/orders")
	public List<TradeOrder> getTrades(Authentication auth) {
		return service.getOrders(auth.getName());
	}

	@DeleteMapping("/api/orders/{id}")
	public TradeOrder cancel(@PathVariable long id, Authentication auth) {
		boolean admin = auth.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
		return service.cancel(id, auth.getName(), admin);
	}
}
