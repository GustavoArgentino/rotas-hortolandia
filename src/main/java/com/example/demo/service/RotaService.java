package com.example.demo.service;

import com.example.demo.model.Edge;
import com.example.demo.model.Node;
import com.example.demo.dto.PontoRota;
import com.example.demo.repository.EdgeRepository;
import com.example.demo.repository.NodeRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RotaService {

    private final EdgeRepository edgeRepository;
    private final NodeRepository nodeRepository;

    public RotaService(EdgeRepository edgeRepository, NodeRepository nodeRepository) {
        this.edgeRepository = edgeRepository;
        this.nodeRepository = nodeRepository;
    }

    public List<PontoRota> calcularRotaComCoordenadas(Long origemId, Long destinoId) {
        List<Long> caminhoIds = calcularRota(origemId, destinoId);
        List<PontoRota> resultado = new ArrayList<>();
        double distanciaAcumulada = 0;
        
        for (int i = 0; i < caminhoIds.size(); i++) {
            Long id = caminhoIds.get(i);
            Node n = nodeRepository.findById(id).orElse(null);
            if (n != null) {
                String nomeRua = "";
                double distanciaSegmento = 0;
                
                // Se não é o primeiro ponto, encontra a aresta anterior e pega a distância
                if (i > 0) {
                    Long idAnterior = caminhoIds.get(i - 1);
                    List<Edge> edges = edgeRepository.findByOrigem_IdAndDestino_Id(idAnterior, id);
                    if (!edges.isEmpty()) {
                        Edge edge = edges.get(0);
                        nomeRua = edge.getNomeRua();
                        distanciaSegmento = edge.getPeso();
                        distanciaAcumulada += distanciaSegmento;
                    }
                }
                
                resultado.add(new PontoRota(n.getId(), n.getLatitude(), n.getLongitude(), 
                    nomeRua, distanciaSegmento, distanciaAcumulada));
            }
        }
        return resultado;
    }

    public List<Long> calcularRota(Long origemId, Long destinoId) {
        // monta a lista de adjacência a partir do banco, ignorando ruas bloqueadas
        Map<Long, List<Edge>> grafo = new HashMap<>();
        for (Edge e : edgeRepository.findAll()) {
            if (e.isBloqueada()) continue; // rua bloqueada não entra no grafo
            grafo.computeIfAbsent(e.getOrigem().getId(), k -> new ArrayList<>()).add(e);
        }

        Map<Long, Double> distancias = new HashMap<>();
        Map<Long, Long> anterior = new HashMap<>();
        PriorityQueue<Long> fila = new PriorityQueue<>(
                Comparator.comparingDouble(id -> distancias.getOrDefault(id, Double.MAX_VALUE))
        );

        distancias.put(origemId, 0.0);
        fila.add(origemId);

        while (!fila.isEmpty()) {
            Long atual = fila.poll();
            if (atual.equals(destinoId)) break;

            for (Edge edge : grafo.getOrDefault(atual, Collections.emptyList())) {
                Long vizinho = edge.getDestino().getId();
                double novaDist = distancias.get(atual) + edge.getPeso();

                if (novaDist < distancias.getOrDefault(vizinho, Double.MAX_VALUE)) {
                    distancias.put(vizinho, novaDist);
                    anterior.put(vizinho, atual);
                    fila.add(vizinho);
                }
            }
        }

        List<Long> caminho = new ArrayList<>();
        Long atual = destinoId;
        while (atual != null) {
            caminho.add(atual);
            atual = anterior.get(atual);
        }
        Collections.reverse(caminho);

        if (caminho.isEmpty() || !caminho.get(0).equals(origemId)) {
            return Collections.emptyList();
        }
        return caminho;
    }
}
