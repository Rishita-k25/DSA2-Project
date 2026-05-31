// CO2 Case Study — Uber Bengaluru
// Surge Multiplier Management using Segment Tree with Lazy Propagation
// Student: Rishita | Roll No: 2520030367 | Branch: CSE

public class CO2_SegmentTree_Uber {

    // ─────────────────────────────────────────────────────────────
    //  Segment Tree with Lazy Propagation
    //  Supports: range-add update  |  range-max query
    //  Both operations: O(log n)
    // ─────────────────────────────────────────────────────────────
    static class SegTreeLazy {
        double[] tree;   // max value stored at each node
        double[] lazy;   // pending add-delta (not yet pushed to children)
        int n;

        SegTreeLazy(int n, double[] arr) {
            this.n  = n;
            tree    = new double[4 * n];
            lazy    = new double[4 * n];
            build(1, 0, n - 1, arr);
        }

        // ── Build ────────────────────────────────────────────────
        void build(int node, int lo, int hi, double[] arr) {
            lazy[node] = 0;
            if (lo == hi) {
                tree[node] = arr[lo];
                return;
            }
            int mid = (lo + hi) / 2;
            build(2 * node,     lo,      mid, arr);
            build(2 * node + 1, mid + 1, hi,  arr);
            tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
        }

        // ── Push pending lazy down to children ───────────────────
        void pushDown(int node) {
            if (lazy[node] != 0) {
                // Left child
                tree[2 * node]     += lazy[node];
                lazy[2 * node]     += lazy[node];
                // Right child
                tree[2 * node + 1] += lazy[node];
                lazy[2 * node + 1] += lazy[node];
                // Clear parent's pending marker
                lazy[node] = 0;
            }
        }

        // ── Range add: add delta to every element in [l, r] ─────
        void updateRange(int node, int lo, int hi, int l, int r, double delta) {
            // Case 1: No overlap — do nothing
            if (r < lo || hi < l) return;

            // Case 2: Full overlap — apply lazy mark and return
            if (l <= lo && hi <= r) {
                tree[node] += delta;
                lazy[node] += delta;
                return;
            }

            // Case 3: Partial overlap — push down, recurse, pull up
            pushDown(node);
            int mid = (lo + hi) / 2;
            updateRange(2 * node,     lo,      mid, l, r, delta);
            updateRange(2 * node + 1, mid + 1, hi,  l, r, delta);
            tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
        }

        // Public wrapper
        void update(int l, int r, double delta) {
            System.out.printf("  update [%d, %d] += %.1f%n", l, r, delta);
            updateRange(1, 0, n - 1, l, r, delta);
        }

        // ── Range max query ──────────────────────────────────────
        double queryMax(int node, int lo, int hi, int l, int r) {
            if (r < lo || hi < l) return Double.NEGATIVE_INFINITY;
            if (l <= lo && hi <= r) return tree[node];

            pushDown(node);
            int mid = (lo + hi) / 2;
            double leftMax  = queryMax(2 * node,     lo,      mid, l, r);
            double rightMax = queryMax(2 * node + 1, mid + 1, hi,  l, r);
            return Math.max(leftMax, rightMax);
        }

        // Public wrapper
        double query(int l, int r) {
            double result = queryMax(1, 0, n - 1, l, r);
            System.out.printf("  query  max[%d, %d] => %.2f%n", l, r, result);
            return result;
        }

        // ── Print current leaf values ────────────────────────────
        void printLeaves() {
            System.out.print("  Zone values: ");
            for (int i = 0; i < n; i++) {
                double v = queryMax(1, 0, n - 1, i, i);
                System.out.printf("z%d=%.1f ", i, v);
                if ((i + 1) % 8 == 0) System.out.print("\n               ");
            }
            System.out.println();
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  Main — replay the 7:00 PM – 7:01 PM Uber Bengaluru trace
    // ─────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        int n = 16;
        double[] zones = new double[n];
        for (int i = 0; i < n; i++) zones[i] = 1.0;   // all zones start at 1.0

        SegTreeLazy st = new SegTreeLazy(n, zones);

        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("  Uber Bengaluru — Surge Multiplier Segment Tree Trace");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.printf("  n = %d zones, all initialised to 1.0%n%n", n);

        // ── Operation 1 ──────────────────────────────────────────
        System.out.println("Op 1 — M.G. Road event ends:");
        st.update(3, 9, 0.5);
        st.printLeaves();

        // ── Operation 2 ──────────────────────────────────────────
        System.out.println("Op 2 — Whitefield IT shift ends:");
        st.update(7, 14, 0.3);
        st.printLeaves();

        // ── Operation 3 ──────────────────────────────────────────
        System.out.println("Op 3 — Global max query:");
        st.query(0, 15);
        System.out.println();

        // ── Operation 4 ──────────────────────────────────────────
        System.out.println("Op 4 — Cricket stadium emptying:");
        st.update(2, 6, 0.7);
        st.printLeaves();

        // ── Operation 5 ──────────────────────────────────────────
        System.out.println("Op 5 — Rider app: cheapest zone in [4,10]:");
        st.query(4, 10);
        System.out.println();

        // ── Complexity summary ────────────────────────────────────
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("  Time Complexity Summary");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.printf("  Range Update  (lazy propagation) : O(log n) = O(log %d) = O(%d)%n",
                          n, (int)(Math.log(n)/Math.log(2)));
        System.out.printf("  Range Max Query                  : O(log n) = O(%d)%n",
                          (int)(Math.log(n)/Math.log(2)));
        System.out.printf("  Build                            : O(n)     = O(%d)%n", n);
        System.out.println();
        System.out.println("  Why NOT a Fenwick (BIT)?");
        System.out.println("  BIT supports prefix-sum queries + point updates in O(log n).");
        System.out.println("  It cannot answer range-MAX queries in O(log n) — only range-SUM.");
        System.out.println("  This workload needs range-add + range-max => Segment Tree required.");
        System.out.println();
        System.out.println("  Why NOT a Sparse Table?");
        System.out.println("  Sparse Table is static (O(n log n) build, O(1) query) but");
        System.out.println("  does NOT support updates. Uber's surge values change every few");
        System.out.println("  seconds => dynamic updates are mandatory.");
    }
}
