package com.example.demo.ann.repository;

import com.example.demo.ann.entity.TbAnnSendHistory;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface AnnSendHistoryRepository extends R2dbcRepository<TbAnnSendHistory, String> {
}
