package com.algoiq.exam.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.algoiq.exam.Model.TradeOrder;


@Repository
public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long>{
	
	List<TradeOrder> findAllByOrderByCreatedAtDesc();
	List<TradeOrder> findByUsernameOrderByCreatedAtDesc(String username);
	List<TradeOrder> findByUsernameAndStatusOrderByFilledAtAscIdAsc(String username, String status);
	List<TradeOrder> findByStatus(String status);

}
