package com.algoiq.exam;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PriceFeed implements CommandLineRunner {
	private final TradeOrderService service;
	private final InstrumentRepository repo;
	@Value("${app.feed.enabled:true}")
	private boolean enabled;

	public PriceFeed(TradeOrderService service, InstrumentRepository repo) { this.service = service; this.repo = repo; }

	@Override
	public void run(String... args) {
		String[][] data = { {"INFY", "1500"}, {"TCS", "3500"}, {"SBIN", "800"} };
		for (String[] d : data)
			if (!repo.existsBySymbol(d[0]))
				repo.save(new Instrument(d[0], d[0], Exchange.NSE, 1, new BigDecimal(d[1])));
	}

	@Scheduled(fixedRate = 2000)
	public void update() { if (enabled) service.tick(); }
}
