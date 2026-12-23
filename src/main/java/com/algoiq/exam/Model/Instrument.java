package com.algoiq.exam.Model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Instrument {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@NotBlank
	@Column(unique = true,nullable=false)
	private String symbol;
	
	private String name;
	
	@Enumerated(EnumType.STRING)
	@NotNull
	private Exchange exchange;
	
	@Min(value=1)
	private int lotSize;
	
	@DecimalMin(value="0.0")
	private BigDecimal lastPrice;
	private BigDecimal openPrice;
	public BigDecimal getOpenPrice() { return openPrice; }
	public void setOpenPrice(BigDecimal openPrice) { this.openPrice = openPrice; }


	public Instrument() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Instrument(@NotBlank String symbol, String name, @NotBlank Exchange exchange, @Min(1) int lotSize,
			@DecimalMin("0.0") BigDecimal lastPrice) {
		super();
		this.symbol = symbol;
		this.name = name;
		this.exchange = exchange;
		this.lotSize = lotSize;
		this.lastPrice = lastPrice;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Exchange getExchange() {
		return exchange;
	}

	public void setExchange(Exchange exchange) {
		this.exchange = exchange;
	}

	public int getLotSize() {
		return lotSize;
	}

	public void setLotSize(int lotSize) {
		this.lotSize = lotSize;
	}

	public BigDecimal getLastPrice() {
		return lastPrice;
	}

	public void setLastPrice(BigDecimal lastPrice) {
		this.lastPrice = lastPrice;
	}
	
	
}
