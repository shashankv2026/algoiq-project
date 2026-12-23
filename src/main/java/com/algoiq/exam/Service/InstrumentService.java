package com.algoiq.exam.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.algoiq.exam.Exception.InstrumentAlreadyExistsException;
import com.algoiq.exam.Exception.InstrumentNotFoundException;
import com.algoiq.exam.Model.Instrument;
import com.algoiq.exam.Repository.InstrumentRepository;
import com.algoiq.exam.Repository.TradeOrderRepository;

@Service
public class InstrumentService {

	public InstrumentRepository instrumentRepo;

	private TradeOrderRepository tradeRepo;

	@Autowired
	public InstrumentService(InstrumentRepository instrumentRepo, TradeOrderRepository tradeRepo) {
		super();
		this.tradeRepo = tradeRepo;
		this.instrumentRepo = instrumentRepo;
	}
	
	public List<Instrument> getInstruments() {
		return instrumentRepo.findAll(Sort.by("symbol").ascending());
	}
	
	public Instrument getInstrumentsBySymbol(String symbol) {
		return instrumentRepo.findBySymbol(symbol).orElseThrow(() -> new InstrumentNotFoundException("Instrument not found: " + symbol));
	}
	
	public  List<Instrument> instrumentsinRange(BigDecimal min,BigDecimal max){
		return instrumentRepo.findByLastPriceBetweenOrderByLastPriceAsc(min, max);
	}
	
	public Instrument createInstruments(Instrument instrument) {
		if (instrument.getLastPrice() == null || instrument.getLastPrice().signum() <= 0
				|| instrument.getLastPrice().remainder(new BigDecimal("0.05")).signum() != 0
				|| !instrument.getSymbol().matches("[A-Z0-9&-]{1,20}")) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
				"Use a symbol of capital letters or digits, and a price that is a positive multiple of 0.05");
		}
		instrument.setId(0);
		instrument.setOpenPrice(instrument.getLastPrice());
		if(instrumentRepo.existsBySymbol(instrument.getSymbol())){
			throw new InstrumentAlreadyExistsException("This instrument already exists");
		}
		
		return instrumentRepo.save(instrument);
	}
	
	
	public void deleteInstruments(long id) {
		if(!instrumentRepo.existsById(id)){
			throw new InstrumentNotFoundException("instrument with" + id + " not found");
		}
		String symbol = instrumentRepo.findById(id).orElseThrow().getSymbol();
		boolean traded = tradeRepo.findAll().stream().anyMatch(o -> symbol.equals(o.getSymbol())
				&& ("Open".equals(o.getStatus()) || "Complete".equals(o.getStatus())));
		if (traded) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
				"This stock has orders, so it cannot be removed");
		}
		instrumentRepo.deleteById(id);
	}

}
