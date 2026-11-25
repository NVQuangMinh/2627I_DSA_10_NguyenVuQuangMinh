import java.io.*;
import java.util.*;

class Node {
    int value;
    Node right;
    Node left;
    public Node(int value) {
        this.value = value;
        this.right = null;
        this.left = null;
    }
}

public class Solution {
    public static Node insert(Node root, int value) {
        if (root == null) return new Node(value);
        if (value < root.value) root.left = insert(root.left, value);
        else if (value > root.value) root.right = insert(root.right, value);
        return root;
    }

    public static void preOrder(Node root) {
        if (root == null) return;
        System.out.print(root.value + " ");
        preOrder(root.left);
        preOrder(root.right);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        Node root = null;
        for (int i = 0; i < N - 1; i++) {
            root = insert(root, sc.nextInt());
        }
        preOrder(root);
        System.out.println();
        sc.close();
    }
}
