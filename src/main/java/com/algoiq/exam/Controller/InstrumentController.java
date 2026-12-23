package com.algoiq.exam.Controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.algoiq.exam.Model.Instrument;
import com.algoiq.exam.Service.InstrumentService;


@RestController
public class InstrumentController {

	private InstrumentService service;

	@Autowired
	public InstrumentController(InstrumentService service) {
		super();
		this.service = service;
	}
	
	
	@GetMapping("/api/instruments")
	public List<Instrument> getInstruments() {	
		return service.getInstruments();	
	}
	
	@GetMapping("/api/instruments/{symbol}")
	public Instrument getInstrumentsBySymbol(@PathVariable String symbol) {	
		return service.getInstrumentsBySymbol(symbol);	
	}
	
	@GetMapping("/api/instruments/search")
	public List<Instrument> instrumentsInRange(@RequestParam BigDecimal min, @RequestParam BigDecimal max){
		return service.instrumentsinRange(min, max);
	}
	
	@PostMapping("/api/instruments")
	public Instrument createInstruments(@jakarta.validation.Valid @RequestBody Instrument instrument) {
		
		return service.createInstruments(instrument);
	}
	
	@DeleteMapping("/api/instruments/{id}")
	
	public void deleteInstruments(@PathVariable long id) {
		service.deleteInstruments(id);
	}
}
