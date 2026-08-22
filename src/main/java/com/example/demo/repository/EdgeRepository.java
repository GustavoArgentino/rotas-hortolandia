package com.example.demo.repository;

import com.example.demo.model.Edge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EdgeRepository extends JpaRepository<Edge, Long> {
    List<Edge> findByNomeRuaContainingIgnoreCase(String nome);
    List<Edge> findByOrigem_IdAndDestino_Id(Long origemId, Long destinoId);
}
