package com.example.demo.controller;

import com.example.demo.dto.PontoRota;
import com.example.demo.model.Edge;
import com.example.demo.repository.EdgeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/buscar")
@CrossOrigin(origins = "*")
public class BuscaController {

    private final EdgeRepository edgeRepository;

    public BuscaController(EdgeRepository edgeRepository) {
        this.edgeRepository = edgeRepository;
    }

    @GetMapping("/rua")
    public List<PontoRota> buscarPorRua(@RequestParam String nome) {
        List<Edge> edges = edgeRepository.findByNomeRuaContainingIgnoreCase(nome);
        Map<Long, PontoRota> pontosUnicos = new LinkedHashMap<>();
        for (Edge e : edges) {
            pontosUnicos.put(e.getOrigem().getId(),
                new PontoRota(e.getOrigem().getId(), e.getOrigem().getLatitude(), e.getOrigem().getLongitude()));
        }
        return new ArrayList<>(pontosUnicos.values());
    }
}