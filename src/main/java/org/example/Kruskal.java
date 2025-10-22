package org.example;

import java.util.*;

public class Kruskal {
    private static int operationsCount = 0;

    public static List<Edge> kruskalMST(Graph graph) {
        operationsCount = 0;
        List<Edge> result = new ArrayList<>();
        List<Edge> edges = new ArrayList<>(graph.getEdges());

        edges.sort((a, b) -> a.getWeight() - b.getWeight());
        operationsCount += edges.size() * (int)(Math.log(edges.size()) + 1);

        Map<String, String> parent = new HashMap<>();

        for (String node : graph.getNodes()) {
            parent.put(node, node);
            operationsCount++;
        }

        for (Edge edge : edges) {
            operationsCount++;
            String root1 = find(parent, edge.getFrom());
            String root2 = find(parent, edge.getTo());

            if (!root1.equals(root2)) {
                result.add(edge);
                parent.put(root1, root2);
                operationsCount += 2;
            }
        }

        return result;
    }

    private static String find(Map<String, String> parent, String node) {
        operationsCount++;
        if (!parent.get(node).equals(node)) {
            parent.put(node, find(parent, parent.get(node)));
            operationsCount++;
        }
        return parent.get(node);
    }

    public static int getOperationsCount() {
        return operationsCount;
    }
}