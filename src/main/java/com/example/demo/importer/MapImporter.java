package com.example.demo.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.demo.model.Edge;
import com.example.demo.model.Node;
import com.example.demo.repository.EdgeRepository;
import com.example.demo.repository.NodeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class MapImporter implements CommandLineRunner {

    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;

    public MapImporter(NodeRepository nodeRepository, EdgeRepository edgeRepository) {
        this.nodeRepository = nodeRepository;
        this.edgeRepository = edgeRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (nodeRepository.count() > 0) {
            System.out.println("Mapa já importado, pulando.");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new ClassPathResource("hortolandia.json").getInputStream());
        JsonNode elements = root.get("elements");

        Map<Long, Node> nodesMap = new HashMap<>();

        for (JsonNode el : elements) {
            if (el.get("type").asText().equals("node")) {
                long id = el.get("id").asLong();
                double lat = el.get("lat").asDouble();
                double lon = el.get("lon").asDouble();
                nodesMap.put(id, new Node(id, lat, lon));
            }
        }
        nodeRepository.saveAll(nodesMap.values());

        List<Edge> edges = new ArrayList<>();
        for (JsonNode el : elements) {
            if (el.get("type").asText().equals("way")) {

                // pega o nome da rua, se existir
                String nomeRua = el.has("tags") && el.get("tags").has("name")
                        ? el.get("tags").get("name").asText()
                        : "Sem nome";

                JsonNode nodeIds = el.get("nodes");
                for (int i = 0; i < nodeIds.size() - 1; i++) {
                    Node a = nodesMap.get(nodeIds.get(i).asLong());
                    Node b = nodesMap.get(nodeIds.get(i + 1).asLong());
                    if (a == null || b == null) continue;

                    double distancia = calcularDistancia(a, b);
                    edges.add(new Edge(a, b, distancia, nomeRua));
                    edges.add(new Edge(b, a, distancia, nomeRua));
                }
            }
        }
        edgeRepository.saveAll(edges);

        System.out.println("Importação concluída: " + nodesMap.size() + " nodes, " + edges.size() + " edges.");
    }

    private double calcularDistancia(Node a, Node b) {
        double R = 6371000;
        double lat1 = Math.toRadians(a.getLatitude());
        double lat2 = Math.toRadians(b.getLatitude());
        double deltaLat = Math.toRadians(b.getLatitude() - a.getLatitude());
        double deltaLon = Math.toRadians(b.getLongitude() - a.getLongitude());

        double x = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));

        return R * c;
    }
}