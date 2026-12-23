package com.algoiq.exam.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.algoiq.exam.Model.Exchange;
import com.algoiq.exam.Model.Instrument;

@Repository
public interface InstrumentRepository extends JpaRepository<Instrument, Long>{

	Optional<Instrument> findBySymbol(String symbol);
	
	boolean existsBySymbol(String symbol);
	
	List<Instrument>findByExchangeOrderBySymbolAsc(Exchange exchange);
	
	List<Instrument>findByLastPriceBetweenOrderByLastPriceAsc(BigDecimal min, BigDecimal max); 
}
