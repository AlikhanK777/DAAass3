package org.example;

import java.util.*;

public class Prim {
    private static int operationsCount = 0;

    public static List<Edge> findMST(Graph graph) {
        operationsCount = 0;
        List<Edge> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        if (graph.getNodes().isEmpty()) return result;

        visited.add(graph.getNodes().get(0));
        operationsCount++;

        while (visited.size() < graph.getNodes().size()) {
            Edge minEdge = null;

            for (Edge edge : graph.getEdges()) {
                operationsCount++;
                boolean fromVisited = visited.contains(edge.getFrom());
                boolean toVisited = visited.contains(edge.getTo());

                if ((fromVisited && !toVisited) || (!fromVisited && toVisited)) {
                    if (minEdge == null || edge.getWeight() < minEdge.getWeight()) {
                        minEdge = edge;
                        operationsCount++;
                    }
                }
            }

            if (minEdge != null) {
                result.add(minEdge);
                operationsCount++;
                if (visited.contains(minEdge.getFrom())) {
                    visited.add(minEdge.getTo());
                } else {
                    visited.add(minEdge.getFrom());
                }
                operationsCount++;
            }
        }

        return result;
    }

    public static int getOperationsCount() {
        return operationsCount;
    }
}