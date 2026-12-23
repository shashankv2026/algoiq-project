package com.algoiq.exam.Model;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import jakarta.persistence.*;

@Entity
public class Account {
	@Id
	private String username;
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	private BigDecimal funds;
	public BigDecimal getFunds() { return funds; }
	public void setFunds(BigDecimal funds) { this.funds = funds; }
}
