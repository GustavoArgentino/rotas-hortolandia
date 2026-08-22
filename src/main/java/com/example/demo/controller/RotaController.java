package com.example.demo.controller;

import com.example.demo.dto.PontoRota;
import com.example.demo.service.RotaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rota")
@CrossOrigin(origins = "*") 
public class RotaController {

    private final RotaService rotaService;

    public RotaController(RotaService rotaService) {
        this.rotaService = rotaService;
    }

    @GetMapping
    public List<PontoRota> getRota(@RequestParam Long origem, @RequestParam Long destino) {
        return rotaService.calcularRotaComCoordenadas(origem, destino);
    }
}