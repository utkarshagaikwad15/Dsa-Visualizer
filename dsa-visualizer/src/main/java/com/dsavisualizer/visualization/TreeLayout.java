package com.dsavisualizer.visualization;

import com.dsavisualizer.model.TreeNode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Decides where every tree node goes. x comes from the in-order position (rank) and y from the depth.
 * Two neighbouring nodes in in-order are always on different levels, so nodes can never overlap.
 * This class has no JavaFX code, so it is unit-tested.
 */
public final class TreeLayout {

    /** rank = position in in-order (0 = leftmost), depth = level (0 = root), parent = parent value or null. */
    public record Placed(int value, int rank, int depth, Integer parent) {
    }

    private TreeLayout() {
    }

    public static Map<Integer, Placed> compute(TreeNode root) {
        Map<Integer, Placed> layout = new LinkedHashMap<>();
        walk(root, null, 0, new int[] {0}, layout);
        return layout;
    }

    public static int maxDepth(Map<Integer, Placed> layout) {
        int max = 0;
        for (Placed placed : layout.values()) {
            max = Math.max(max, placed.depth());
        }
        return max;
    }

    private static void walk(TreeNode node, Integer parent, int depth, int[] counter, Map<Integer, Placed> out) {
        if (node == null) {
            return;
        }
        walk(node.getLeft(), node.getValue(), depth + 1, counter, out);
        out.put(node.getValue(), new Placed(node.getValue(), counter[0]++, depth, parent));
        walk(node.getRight(), node.getValue(), depth + 1, counter, out);
    }
}
