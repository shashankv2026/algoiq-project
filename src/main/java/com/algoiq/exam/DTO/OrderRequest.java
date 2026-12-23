package com.algoiq.exam.DTO;

import java.math.BigDecimal;

import com.algoiq.exam.Model.OrderType;
import com.algoiq.exam.Model.Side;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class OrderRequest {
	
	@NotBlank
	private String symbol;
	
	@NotNull
	private Side side;
	
	@NotNull
	private OrderType orderType;
	
	@Min(value=1) @Max(value=10000)
	private int quantity;
	
	@DecimalMin(value="1.0")
	private BigDecimal price;

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public Side getSide() {
		return side;
	}

	public void setSide(Side side) {
		this.side = side;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	
	
	
}



