package com.algoiq.exam.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class TradeOrder {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private String symbol;
	
	@Enumerated(EnumType.STRING)
	private Side side;
	
	@Enumerated(EnumType.STRING)
	private OrderType orderType;
	
	private int quantity;
	
	private BigDecimal price;
	
	private String status;
	
	private LocalDateTime createdAt;
	private String username;
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	private String reason;
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
	private LocalDateTime filledAt;
	public LocalDateTime getFilledAt() { return filledAt; }
	public void setFilledAt(LocalDateTime filledAt) { this.filledAt = filledAt; }


	public TradeOrder() {
		
	}
		public long getId() {
			return id;
		}
		public void setId(long id) {
			this.id = id;
		}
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
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public LocalDateTime getCreatedAt() {
			return createdAt;
		}
		
		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}
	
		
		
	
	
}
