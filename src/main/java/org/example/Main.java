package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            Gson gson = new Gson();
            DataWrapper data = gson.fromJson(new FileReader("data/input.json"), DataWrapper.class);

            JsonArray resultsArray = new JsonArray();

            System.out.println("=== Transportation Network Optimization ===\n");

            for (GraphData graphData : data.graphs) {
                System.out.println("Processing Graph " + graphData.id +
                        " (Vertices: " + graphData.nodes.size() +
                        ", Edges: " + graphData.edges.size() + ")");

                Graph graph = new Graph(graphData.id, graphData.nodes, graphData.edges);

                // Prim's Algorithm
                long startTime = System.nanoTime();
                List<Edge> primMST = Prim.findMST(graph);
                long primTime = System.nanoTime() - startTime;
                int primOperations = Prim.getOperationsCount();
                int primCost = primMST.stream().mapToInt(Edge::getWeight).sum();

                // Kruskal's Algorithm
                startTime = System.nanoTime();
                List<Edge> kruskalMST = Kruskal.kruskalMST(graph);
                long kruskalTime = System.nanoTime() - startTime;
                int kruskalOperations = Kruskal.getOperationsCount();
                int kruskalCost = kruskalMST.stream().mapToInt(Edge::getWeight).sum();

                // Console output
                System.out.println("\nPrim's Algorithm:");
                System.out.println("MST Edges: " + primMST);
                System.out.println("Total Cost: " + primCost);
                System.out.println("Operations: " + primOperations);
                System.out.println("Time: " + (primTime / 1000000.0) + " ms");

                System.out.println("\nKruskal's Algorithm:");
                System.out.println("MST Edges: " + kruskalMST);
                System.out.println("Total Cost: " + kruskalCost);
                System.out.println("Operations: " + kruskalOperations);
                System.out.println("Time: " + (kruskalTime / 1000000.0) + " ms");

                System.out.println("\nVerification:");
                System.out.println("MST costs match: " + (primCost == kruskalCost));
                System.out.println("=================================\n");

                // Create JSON result
                JsonObject result = new JsonObject();
                result.addProperty("graph_id", graphData.id);

                JsonObject inputStats = new JsonObject();
                inputStats.addProperty("vertices", graphData.nodes.size());
                inputStats.addProperty("edges", graphData.edges.size());
                result.add("input_stats", inputStats);

                // Prim results
                JsonObject primResult = new JsonObject();
                primResult.add("mst_edges", edgesToJsonArray(primMST));
                primResult.addProperty("total_cost", primCost);
                primResult.addProperty("operations_count", primOperations);
                primResult.addProperty("execution_time_ms", primTime / 1000000.0);
                result.add("prim", primResult);

                // Kruskal results
                JsonObject kruskalResult = new JsonObject();
                kruskalResult.add("mst_edges", edgesToJsonArray(kruskalMST));
                kruskalResult.addProperty("total_cost", kruskalCost);
                kruskalResult.addProperty("operations_count", kruskalOperations);
                kruskalResult.addProperty("execution_time_ms", kruskalTime / 1000000.0);
                result.add("kruskal", kruskalResult);

                resultsArray.add(result);
            }

            // Write to JSON file
            writeResultsToJson(resultsArray);
            System.out.println("Results written to data/output.json");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static JsonArray edgesToJsonArray(List<Edge> edges) {
        JsonArray array = new JsonArray();
        for (Edge edge : edges) {
            JsonObject edgeObj = new JsonObject();
            edgeObj.addProperty("from", edge.getFrom());
            edgeObj.addProperty("to", edge.getTo());
            edgeObj.addProperty("weight", edge.getWeight());
            array.add(edgeObj);
        }
        return array;
    }

    private static void writeResultsToJson(JsonArray resultsArray) throws Exception {
        JsonObject output = new JsonObject();
        output.add("results", resultsArray);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter("data/output.json")) {
            gson.toJson(output, writer);
        }
    }

    static class DataWrapper {
        List<GraphData> graphs;
    }
}