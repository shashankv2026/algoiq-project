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

@Service
public class InstrumentService {

	public InstrumentRepository instrumentRepo;

	@Autowired
	public InstrumentService(InstrumentRepository instrumentRepo) {
		super();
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
		if(instrumentRepo.existsBySymbol(instrument.getSymbol())){
			throw new InstrumentAlreadyExistsException("This instrument already exists");
		}
		
		return instrumentRepo.save(instrument);
	}
	
	
	public void deleteInstruments(long id) {
		if(!instrumentRepo.existsById(id)){
			throw new InstrumentNotFoundException("instrument with" + id + " not found");
		}
		  instrumentRepo.deleteById(id);
	}

}
