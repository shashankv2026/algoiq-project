package com.algoiq.exam.Model;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import jakarta.persistence.*;

@Entity
public class WatchlistItem {
	@Id @GeneratedValue
	private Long id;
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	private String username;
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	private String symbol;
	public String getSymbol() { return symbol; }
	public void setSymbol(String symbol) { this.symbol = symbol; }
}
