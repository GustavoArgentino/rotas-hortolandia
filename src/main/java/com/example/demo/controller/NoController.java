package com.example.demo.controller;

import com.example.demo.dto.PontoRota;
import com.example.demo.model.Node;
import com.example.demo.repository.NodeRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/nodes")
@CrossOrigin(origins = "*")
public class NoController {

    private final NodeRepository nodeRepository;

    public NoController(NodeRepository nodeRepository) {
        this.nodeRepository = nodeRepository;
    }

    // acha o nó (cruzamento) mais próximo de uma coordenada clicada no mapa
    @GetMapping("/proximo")
    public PontoRota noMaisProximo(@RequestParam double lat, @RequestParam double lon) {
        Node maisProximo = null;
        double menorDistancia = Double.MAX_VALUE;

        for (Node n : nodeRepository.findAll()) {
            double d = calcularDistancia(lat, lon, n.getLatitude(), n.getLongitude());
            if (d < menorDistancia) {
                menorDistancia = d;
                maisProximo = n;
            }
        }

        if (maisProximo == null) return null;
        return new PontoRota(maisProximo.getId(), maisProximo.getLatitude(), maisProximo.getLongitude());
    }

    private double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double x = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));
        return R * c;
    }
}
