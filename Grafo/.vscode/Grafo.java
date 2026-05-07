import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class Grafo {

    private Map<String, List<String>> grafo = new HashMap<>();

    void addNode(String node) {
        grafo.putIfAbsent(node, new ArrayList<>());
    }

    void addEdge(String source, String destination) {
        grafo.get(source).add(destination);
    }

    void print() {
        for (String node : grafo.keySet()) {
            System.out.println(node + " -> " + grafo.get(node));
        }
    }

    // DFS
    void dfs(String start) {
        Set<String> visited = new HashSet<>();
        dfsRecursivity(start, visited);
    }

    void dfsRecursivity(String node, Set<String> visited) {
        if (visited.contains(node))
            return;
        System.out.println(node + " - ");
        visited.add(node);

        for (String child : grafo.get(node)) {
            dfsRecursivity(child, visited);
        }
    }

    // BFS
    void bfs(String start) {
        Queue<String> q = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        q.add(start);
        visited.add(start);

        while (!q.isEmpty()) {
            String node = q.poll();
            System.out.println(node + "-");

            for (String child : grafo.get(node)) {
                if (!visited.contains(child)) {
                    q.add(child);
                    visited.add(child);
                }
            }
        }
    }

    void shorterWay(String start, String end) {
        Queue<String> q = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();

        q.add(start);
        visited.add(start);
        parent.put(start, null);

        while (!q.isEmpty()) {
            String node = q.poll();
            
            if (node.equals(end)) break;

            for (String child : grafo.get(node)) {
                if (!visited.contains(child)) {
                    q.add(child);
                    visited.add(child);
                    parent.put(child, node);
                }
            }
        }

        List<String> road = new ArrayList<>();
        String step = end;

        while (step != null) {
            road.add(step);
            step = parent.get(step);
        }

        Collections.reverse(road);

        System.out.println(road);
    }
}