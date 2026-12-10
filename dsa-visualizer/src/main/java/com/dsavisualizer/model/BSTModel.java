package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree of ints, built from {@link TreeNode} objects. Smaller values go left, bigger go right.
 * Duplicate values are rejected. The tree does not balance itself, so sorted input makes it a long chain.
 */
public class BSTModel {

    /** What a delete did: how many children the node had and, for two children, the successor that replaced it. */
    public record DeleteResult(int value, int children, Integer successor) {
    }

    private TreeNode root;
    private int size;

    public TreeNode getRoot() {
        return root;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public void insert(int value) {
        TreeNode node = new TreeNode(value);
        if (root == null) {
            root = node;
            size++;
            return;
        }
        TreeNode current = root;
        while (true) {
            if (value == current.getValue()) {
                throw new IllegalArgumentException(
                        "Value " + value + " is already in the tree. This tree does not store duplicates.");
            }
            if (value < current.getValue()) {
                if (current.getLeft() == null) {
                    current.setLeft(node);
                    break;
                }
                current = current.getLeft();
            } else {
                if (current.getRight() == null) {
                    current.setRight(node);
                    break;
                }
                current = current.getRight();
            }
        }
        size++;
    }

    public boolean contains(int value) {
        TreeNode current = root;
        while (current != null) {
            if (value == current.getValue()) {
                return true;
            }
            current = value < current.getValue() ? current.getLeft() : current.getRight();
        }
        return false;
    }

    /** Values compared while walking down from the root towards the given value (stops at it, or at a missing child). */
    public List<Integer> pathTo(int value) {
        List<Integer> path = new ArrayList<>();
        TreeNode current = root;
        while (current != null) {
            path.add(current.getValue());
            if (value == current.getValue()) {
                break;
            }
            current = value < current.getValue() ? current.getLeft() : current.getRight();
        }
        return path;
    }

    public DeleteResult delete(int value) {
        if (root == null) {
            throw new IllegalStateException("The tree is empty: there is nothing to delete.");
        }
        TreeNode parent = null;
        TreeNode current = root;
        while (current != null && current.getValue() != value) {
            parent = current;
            current = value < current.getValue() ? current.getLeft() : current.getRight();
        }
        if (current == null) {
            throw new IllegalArgumentException("Value " + value + " is not in the tree.");
        }

        int children = (current.getLeft() != null ? 1 : 0) + (current.getRight() != null ? 1 : 0);
        Integer successorValue = null;
        if (children == 2) {
            // Replace the value by its in-order successor: the smallest value of the right subtree.
            TreeNode successorParent = current;
            TreeNode successor = current.getRight();
            while (successor.getLeft() != null) {
                successorParent = successor;
                successor = successor.getLeft();
            }
            successorValue = successor.getValue();
            current.setValue(successorValue);
            replaceChild(successorParent, successor, successor.getRight());
        } else {
            TreeNode child = current.getLeft() != null ? current.getLeft() : current.getRight();
            replaceChild(parent, current, child);
        }
        size--;
        return new DeleteResult(value, children, successorValue);
    }

    public List<Integer> inorder() {
        List<Integer> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    public List<Integer> preorder() {
        List<Integer> result = new ArrayList<>();
        preorder(root, result);
        return result;
    }

    public List<Integer> postorder() {
        List<Integer> result = new ArrayList<>();
        postorder(root, result);
        return result;
    }

    /** Level by level, left to right, using a small array-based queue written here (no java.util.Queue). */
    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        TreeNode[] queue = new TreeNode[size];
        int head = 0;
        int tail = 0;
        queue[tail++] = root;
        while (head < tail) {
            TreeNode node = queue[head++];
            result.add(node.getValue());
            if (node.getLeft() != null) {
                queue[tail++] = node.getLeft();
            }
            if (node.getRight() != null) {
                queue[tail++] = node.getRight();
            }
        }
        return result;
    }

    /** Number of levels: 0 for an empty tree, 1 for a single node. */
    public int height() {
        return height(root);
    }

    private int height(TreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.getLeft()), height(node.getRight()));
    }

    private void replaceChild(TreeNode parent, TreeNode oldChild, TreeNode newChild) {
        if (parent == null) {
            root = newChild;
        } else if (parent.getLeft() == oldChild) {
            parent.setLeft(newChild);
        } else {
            parent.setRight(newChild);
        }
    }

    private void inorder(TreeNode node, List<Integer> out) {
        if (node == null) {
            return;
        }
        inorder(node.getLeft(), out);
        out.add(node.getValue());
        inorder(node.getRight(), out);
    }

    private void preorder(TreeNode node, List<Integer> out) {
        if (node == null) {
            return;
        }
        out.add(node.getValue());
        preorder(node.getLeft(), out);
        preorder(node.getRight(), out);
    }

    private void postorder(TreeNode node, List<Integer> out) {
        if (node == null) {
            return;
        }
        postorder(node.getLeft(), out);
        postorder(node.getRight(), out);
        out.add(node.getValue());
    }
}
