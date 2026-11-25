import java.util.Scanner;

public class Solution {
    static class Node{
        int val;
         Node left;
         Node right;
         int height;
         public Node(int val) {
             this.val = val;
             this.height = 0;
         }
    }
    static int getHeight(Node node) {
        if(node == null) return -1;
        return node.height;
    }
    static int getBalance(Node node) {
        if(node == null) return 0;
        return getHeight(node.left) - getHeight(node.right);
    }
    static Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;

        return x;
    }
    static Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;

        return y;
    }
    public static Node insert(Node root, int new_val) {
        if (root == null)
            return new Node(new_val);

        if (new_val < root.val) {
            root.left = insert(root.left, new_val);
        } else if (new_val > root.val) {
            root.right = insert(root.right, new_val);
        } else {
            return root;
        }
        root.height = Math.max(getHeight(root.left), getHeight(root.right)) + 1;

        int balance = getBalance(root);

        if (balance > 1 && new_val < root.left.val) {
            return rightRotate(root);
        }
        if (balance < -1 && new_val > root.right.val) {
            return leftRotate(root);
        }
        if (balance > 1 && new_val > root.left.val) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }
        if (balance < -1 && new_val < root.right.val) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }
        return root;
    }
    static boolean first = true;
    public static void preOrder(Node root) {
        if (root == null) return;
        if (!first) System.out.print(" ");
        first = false;
        System.out.print(root.val + "(BF=" + getBalance(root) + ")");
        preOrder(root.left);
        preOrder(root.right);
    }
    public static void inOrder(Node root) {
        if (root == null) return;
        inOrder(root.left);
        if (!first) System.out.print(" ");
        first = false;
        System.out.print(root.val + "(BF=" + getBalance(root) + ")");
        inOrder(root.right);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        int rootVal = scanner.nextInt();
        Node root = new Node(rootVal);
        for (int i = 0; i < n - 1; i++) {
            int val = scanner.nextInt();
            root = insert(root, val);
        }
        int val = scanner.nextInt();
        root = insert(root, val);
        first = true;
        inOrder(root);
        System.out.println();
        first = true;
        preOrder(root);
        System.out.println();
        scanner.close();
    }
}
