package com.algoiq.exam.Repository;

import com.algoiq.exam.Model.*;
import com.algoiq.exam.Repository.*;
import com.algoiq.exam.Service.*;
import java.math.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {
	List<WatchlistItem> findByUsername(String username);
}
