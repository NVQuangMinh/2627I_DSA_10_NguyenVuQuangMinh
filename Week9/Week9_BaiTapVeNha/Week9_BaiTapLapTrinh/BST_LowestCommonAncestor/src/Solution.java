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

    public static Node LCA(Node root, int n1, int n2) {
        while (root != null) {
            if(n1 < root.value && n2 < root.value) {
                root = root.left;
            } else if (n1 > root.value && n2 > root.value) {
                root = root.right;
            } else {
                break;
            }
        }
        return root;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        Node root = null;
        for (int i = 0; i < N; i++) {
            root = insert(root, sc.nextInt());
        }
        int n1 = sc.nextInt();
        int n2 = sc.nextInt();
        System.out.println(LCA(root, n1, n2).value);
        sc.close();
    }
}
