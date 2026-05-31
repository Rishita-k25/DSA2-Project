// CO3 Case Study — X (Twitter)
// Retweet-Reach Prediction using Bounded-Depth BFS on Follower Graph
// Student: Rishita | Roll No: 2520030367 | Branch: CSE

import java.util.*;

public class CO3_BFS_TwitterReach {

    // ─────────────────────────────────────────────────────────────
    //  Bounded BFS
    //  Returns the set of users reachable from `source`
    //  within exactly `maxDepth` hops (source excluded).
    //  Time complexity: O(V + E) for the visited subgraph.
    // ─────────────────────────────────────────────────────────────
    static Set<String> bfsBounded(Map<String, List<String>> adj,
                                  String source, int maxDepth) {

        Set<String>   visited = new HashSet<>();
        Set<String>   reached = new HashSet<>();

        // Queue stores pairs: [userId, depth]
        Deque<Object[]> queue = new ArrayDeque<>();

        visited.add(source);
        queue.offer(new Object[]{source, 0});

        System.out.println("\n  BFS Queue Trace:");
        System.out.printf("  %-10s %-7s %-35s %s%n",
                          "Dequeue", "Depth", "Neighbours Discovered", "Visited Set Size");
        System.out.println("  " + "─".repeat(75));

        while (!queue.isEmpty()) {
            Object[] cur   = queue.poll();
            String   u     = (String) cur[0];
            int      depth = (int)    cur[1];

            List<String> discovered = new ArrayList<>();

            // ── Pruning: don't expand beyond maxDepth ────────────
            if (depth < maxDepth) {
                List<String> neighbours = adj.getOrDefault(u, Collections.emptyList());

                // Process alphabetically (consistent, deterministic trace)
                List<String> sorted = new ArrayList<>(neighbours);
                Collections.sort(sorted);

                for (String v : sorted) {
                    if (!visited.contains(v)) {
                        visited.add(v);
                        reached.add(v);
                        queue.offer(new Object[]{v, depth + 1});
                        discovered.add(v);
                    }
                }
            } else {
                // At maxDepth: node is reached but neighbours not expanded
                if (!u.equals(source)) reached.add(u);
            }

            System.out.printf("  %-10s %-7d %-35s %d%n",
                              u, depth,
                              discovered.isEmpty() ? "[depth-limit or leaf]"
                                                   : String.join(", ", discovered),
                              visited.size());
        }

        return reached;
    }

    // ─────────────────────────────────────────────────────────────
    //  Build the 9-node follower graph from the scenario
    //  Edge X → Y means "X is followed by Y"
    //  (tweet by X is visible to Y, so Y is reachable from X)
    // ─────────────────────────────────────────────────────────────
    static Map<String, List<String>> buildGraph() {
        Map<String, List<String>> adj = new LinkedHashMap<>();

        // Using adjacency-list representation
        // adj.get(u) = list of users who follow u (i.e., reachable in 1 hop from u)
        adj.put("A", Arrays.asList("B", "C"));
        adj.put("B", Arrays.asList("D", "E"));
        adj.put("C", Arrays.asList("E", "F"));   // E reachable via both B and C
        adj.put("D", Arrays.asList("G"));
        adj.put("E", Arrays.asList("G", "H"));   // G via D and E; H via E and F
        adj.put("F", Arrays.asList("H", "I"));
        adj.put("G", Collections.emptyList());
        adj.put("H", Collections.emptyList());
        adj.put("I", Collections.emptyList());

        return adj;
    }

    // ─────────────────────────────────────────────────────────────
    //  Capacity analysis helpers
    // ─────────────────────────────────────────────────────────────
    static void capacityAnalysis() {
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("  Capacity Analysis under 500 ms p99 budget");
        System.out.println("══════════════════════════════════════════════════════");

        double overlapFactor = 0.70;   // 30% overlap => 70% of edges go to new nodes
        double usPerVisit    = 2.0;    // 2 µs per graph-neighbour visit

        long depth1 = 50_000L;
        long depth2 = (long)(depth1 * 500 * overlapFactor);
        long depth3 = (long)(depth2 * 500 * overlapFactor);

        long totalVisited = 1 + depth1 + depth2 + depth3;

        System.out.println("\n  [With visited-set — correct BFS]");
        System.out.printf("  Depth-1 distinct users : %,d%n", depth1);
        System.out.printf("  Depth-2 distinct users : %,d%n", depth2);
        System.out.printf("  Depth-3 distinct users : %,d%n", depth3);
        System.out.printf("  Total reachable nodes  : %,d%n", totalVisited);
        double timeMs = totalVisited * usPerVisit / 1000.0;
        System.out.printf("  Estimated time         : %.1f ms  (budget = 500 ms)%n", timeMs);
        System.out.printf("  Feasible?              : %s%n",
                          timeMs <= 500 ? "YES" : "NO — production must sample/cap fanout");

        System.out.println("\n  [Without visited-set — naive BFS re-enqueues duplicates]");
        // Naive: each depth-2 node may be reached via each depth-1 node
        long naiveDepth2 = depth1 * 500;
        long naiveDepth3 = naiveDepth2 * 500;
        long naiveTotal  = 1 + depth1 + naiveDepth2 + naiveDepth3;
        double naiveMs   = naiveTotal * usPerVisit / 1000.0;
        System.out.printf("  Depth-2 (naive)        : %,d%n", naiveDepth2);
        System.out.printf("  Depth-3 (naive)        : %,d%n", naiveDepth3);
        System.out.printf("  Total work (naive)     : %,d visits%n", naiveTotal);
        System.out.printf("  Estimated time (naive) : %.0f ms  — completely infeasible%n", naiveMs);
    }

    // ─────────────────────────────────────────────────────────────
    //  Main
    // ─────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("  X (Twitter) — Retweet-Reach Prediction via BFS");
        System.out.println("══════════════════════════════════════════════════════");

        Map<String, List<String>> adj = buildGraph();

        System.out.println("\nFollower graph edges (X → Y means tweet by X visible to Y):");
        for (Map.Entry<String, List<String>> e : adj.entrySet())
            System.out.println("  " + e.getKey() + " -> " + e.getValue());

        // ── Run bounded BFS from author A, depth ≤ 3 ─────────────
        System.out.println("\nRunning BFS from author A, maxDepth = 3 ...");
        Set<String> reached = bfsBounded(adj, "A", 3);

        // Sort for clean output
        List<String> sortedReached = new ArrayList<>(reached);
        Collections.sort(sortedReached);

        System.out.println("\n═══════════════════════════════════════");
        System.out.println("  RESULTS");
        System.out.println("═══════════════════════════════════════");
        System.out.println("  Reached users (excl. A): " + sortedReached);
        System.out.println("  Total reach             : " + reached.size() + " users");

        System.out.println("\n  Double-count prevention:");
        System.out.println("  E reachable via B AND C -> first seen via B; C's edge skipped");
        System.out.println("  G reachable via D AND E -> first seen via D; E's edge skipped");
        System.out.println("  H reachable via E AND F -> first seen via E; F's edge skipped");

        System.out.println("\n  Time Complexity:");
        System.out.println("  BFS with visited-set : O(V + E) for visited subgraph");
        System.out.println("  Visited-set ops      : O(1) amortised (HashSet)");
        System.out.println("  Naive BFS (no set)   : O(fan-out^depth) — exponential");

        // ── Capacity analysis ─────────────────────────────────────
        System.out.println();
        capacityAnalysis();
    }
}
