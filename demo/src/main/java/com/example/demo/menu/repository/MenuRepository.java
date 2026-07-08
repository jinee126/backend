package com.example.demo.menu.repository;

import com.example.demo.menu.entity.Menu;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface MenuRepository extends R2dbcRepository<Menu, Integer> {
}
