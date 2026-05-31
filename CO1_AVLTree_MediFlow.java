// CO1 Case Study — MediFlow Hospital
// Patient Appointment Indexing using AVL Tree
// Student: Rishita | Roll No: 2520030367 | Branch: CSE

public class CO1_AVLTree_MediFlow {

    // ─────────────────────────────────────────
    //  Node definition
    // ─────────────────────────────────────────
    static class AVLNode {
        int key;
        AVLNode left, right;
        int height;

        AVLNode(int key) {
            this.key    = key;
            this.height = 1;
        }
    }

    // ─────────────────────────────────────────
    //  Helper utilities
    // ─────────────────────────────────────────
    static int height(AVLNode n) {
        return (n == null) ? 0 : n.height;
    }

    static int balance(AVLNode n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    static void updateHeight(AVLNode n) {
        if (n != null)
            n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // ─────────────────────────────────────────
    //  Rotations
    // ─────────────────────────────────────────

    // Right rotation (fixes LL imbalance)
    static AVLNode rotateRight(AVLNode y) {
        AVLNode x  = y.left;
        AVLNode T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left  = T2;

        // Update heights (y first because it is now lower)
        updateHeight(y);
        updateHeight(x);

        System.out.println("  [RR-rotation] pivot=" + y.key +
                           "  new-root=" + x.key);
        return x;
    }

    // Left rotation (fixes RR imbalance)
    static AVLNode rotateLeft(AVLNode x) {
        AVLNode y  = x.right;
        AVLNode T2 = y.left;

        // Perform rotation
        y.left  = x;
        x.right = T2;

        // Update heights
        updateHeight(x);
        updateHeight(y);

        System.out.println("  [LR-rotation] pivot=" + x.key +
                           "  new-root=" + y.key);
        return y;
    }

    // ─────────────────────────────────────────
    //  Insert with AVL rebalancing
    // ─────────────────────────────────────────
    static AVLNode insert(AVLNode node, int key) {
        // 1. Standard BST insert
        if (node == null) return new AVLNode(key);

        if (key < node.key)
            node.left  = insert(node.left,  key);
        else if (key > node.key)
            node.right = insert(node.right, key);
        else
            return node; // duplicate keys not allowed

        // 2. Update height of this ancestor
        updateHeight(node);

        // 3. Get balance factor to check for imbalance
        int bf = balance(node);

        // ── LL case ──────────────────────────
        if (bf > 1 && key < node.left.key)
            return rotateRight(node);

        // ── RR case ──────────────────────────
        if (bf < -1 && key > node.right.key)
            return rotateLeft(node);

        // ── LR case ──────────────────────────
        if (bf > 1 && key > node.left.key) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // ── RL case ──────────────────────────
        if (bf < -1 && key < node.right.key) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    // ─────────────────────────────────────────
    //  Delete with AVL rebalancing
    // ─────────────────────────────────────────
    static AVLNode minNode(AVLNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    static AVLNode delete(AVLNode node, int key) {
        if (node == null) return null;

        if (key < node.key)
            node.left  = delete(node.left,  key);
        else if (key > node.key)
            node.right = delete(node.right, key);
        else {
            // Node to delete found
            if (node.left == null)  return node.right;
            if (node.right == null) return node.left;

            // Two children: replace with in-order successor
            AVLNode successor = minNode(node.right);
            node.key   = successor.key;
            node.right = delete(node.right, successor.key);
        }

        updateHeight(node);
        int bf = balance(node);

        if (bf > 1 && balance(node.left) >= 0)
            return rotateRight(node);
        if (bf > 1 && balance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (bf < -1 && balance(node.right) <= 0)
            return rotateLeft(node);
        if (bf < -1 && balance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    // ─────────────────────────────────────────
    //  Print tree (sideways, right→root→left)
    // ─────────────────────────────────────────
    static void printTree(AVLNode node, String indent, boolean isRight) {
        if (node == null) return;
        printTree(node.right, indent + (isRight ? "        " : " |      "), true);
        System.out.println(indent + (isRight ? " /" : " \\") +
                           "─── " + node.key + " (h=" + node.height +
                           ", bf=" + balance(node) + ")");
        printTree(node.left,  indent + (isRight ? " |      " : "        "), false);
    }

    // ─────────────────────────────────────────
    //  SLA check helper
    // ─────────────────────────────────────────
    static void slaCheck(String label, int treeHeight) {
        long lookupNs   = (long) treeHeight * 200;   // 200 ns per hop
        double budgetMs = 5.0;
        double usedPct  = (lookupNs / 1_000_000.0) / budgetMs * 100.0;
        System.out.printf("  %-25s height=%d  worst-case=%d ns  = %.4f%% of 5ms SLA%n",
                          label, treeHeight, lookupNs, usedPct);
    }

    // ─────────────────────────────────────────
    //  Main
    // ─────────────────────────────────────────
    public static void main(String[] args) {

        // ── Part (a): Plain BST ───────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  PART (a) — Plain BST from appointment-order sequence");
        System.out.println("═══════════════════════════════════════════════════════");
        int[] sequence = {20, 30, 35, 40, 45, 50, 60, 65, 70, 75, 80, 85, 90};

        // Near-sorted input → BST degenerates to right-skewed chain
        // Height = n-1 = 12 for 13 nodes
        int bstHeight = sequence.length - 1; // degenerate case
        System.out.println("Insertion order: 20 30 35 40 45 50 60 65 70 75 80 85 90");
        System.out.println("Near-sorted input causes right-skewed BST (degenerate).");
        slaCheck("Plain BST", bstHeight);
        System.out.println();

        // ── Part (b): AVL Tree ────────────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  PART (b) — AVL Tree construction");
        System.out.println("═══════════════════════════════════════════════════════");
        AVLNode root = null;
        for (int id : sequence) {
            System.out.println("Inserting: " + id);
            root = insert(root, id);
        }
        System.out.println("\nFinal AVL Tree (right → root → left):");
        printTree(root, "", true);
        System.out.println("\nAVL tree height: " + height(root));
        slaCheck("AVL Tree", height(root));
        System.out.println();

        // ── Part (c): Noon deletions ──────────────────────────────────
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("  PART (c) — Noon deletions: 30, 70, 50");
        System.out.println("═══════════════════════════════════════════════════════");
        int[] toDelete = {30, 70, 50};
        for (int key : toDelete) {
            System.out.println("Deleting: " + key);
            root = delete(root, key);
        }
        System.out.println("\nPost-delete AVL Tree:");
        printTree(root, "", true);
        System.out.println("\nPost-delete analysis:");
        slaCheck("Post-delete AVL",      height(root));
        slaCheck("Post-delete plain BST", 10);   // estimated after 3 deletes from skewed tree
        System.out.println("\nLargest structural change caused by: deleting 50");
        System.out.println("Reason: 50 has two children -> in-order successor replacement");
        System.out.println("        triggers height recalculation + potential rotation.");
    }
}
