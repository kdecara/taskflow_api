package com.taskflow.taskflow.repositories;

import com.taskflow.taskflow.domain.Task;
import com.taskflow.taskflow.domain.TradeException;
import jakarta.persistence.Id;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeExceptionRepository extends JpaRepository<TradeException, Long> {

}