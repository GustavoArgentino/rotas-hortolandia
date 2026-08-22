package com.example.demo.controller;

import com.example.demo.dto.SegmentoRua;
import com.example.demo.model.Edge;
import com.example.demo.repository.EdgeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ruas")
@CrossOrigin(origins = "*")
public class RuaController {

    private final EdgeRepository edgeRepository;

    public RuaController(EdgeRepository edgeRepository) {
        this.edgeRepository = edgeRepository;
    }

    // lista os segmentos de rua únicos (sem duplicar ida/volta) pra desenhar no mapa
    @GetMapping
    public List<SegmentoRua> listarRuas() {
        List<Edge> todas = edgeRepository.findAll();
        Map<String, SegmentoRua> unicos = new LinkedHashMap<>();

        for (Edge e : todas) {
            Long a = e.getOrigem().getId();
            Long b = e.getDestino().getId();
            // chave normalizada pra não duplicar a mesma rua nos dois sentidos
            String chave = Math.min(a, b) + "-" + Math.max(a, b);

            if (!unicos.containsKey(chave) || e.isBloqueada()) {
                unicos.put(chave, new SegmentoRua(
                        a, b,
                        e.getOrigem().getLatitude(), e.getOrigem().getLongitude(),
                        e.getDestino().getLatitude(), e.getDestino().getLongitude(),
                        e.getNomeRua(),
                        e.isBloqueada()
                ));
            }
        }
        return new ArrayList<>(unicos.values());
    }

    // bloqueia a rua entre dois pontos (nos dois sentidos)
    @PostMapping("/bloquear")
    public Map<String, Object> bloquear(@RequestParam Long origem, @RequestParam Long destino) {
        return alterarBloqueio(origem, destino, true);
    }

    // desbloqueia a rua entre dois pontos
    @PostMapping("/desbloquear")
    public Map<String, Object> desbloquear(@RequestParam Long origem, @RequestParam Long destino) {
        return alterarBloqueio(origem, destino, false);
    }

    private Map<String, Object> alterarBloqueio(Long origem, Long destino, boolean valor) {
        List<Edge> diretas = edgeRepository.findByOrigem_IdAndDestino_Id(origem, destino);
        List<Edge> inversas = edgeRepository.findByOrigem_IdAndDestino_Id(destino, origem);

        List<Edge> afetadas = new ArrayList<>();
        afetadas.addAll(diretas);
        afetadas.addAll(inversas);

        for (Edge e : afetadas) {
            e.setBloqueada(valor);
        }
        edgeRepository.saveAll(afetadas);

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("bloqueada", valor);
        resposta.put("arestasAfetadas", afetadas.size());
        return resposta;
    }
}
