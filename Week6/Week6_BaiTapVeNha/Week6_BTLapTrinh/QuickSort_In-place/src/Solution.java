import java.io.*;
import java.util.*;

public class Solution {
    private static int partition(int[] ar, int low, int high) {
        int pivot = ar[high];
        int i = low;

        for (int j = low; j < high; j++) {
            if (ar[j] < pivot) {
                int temp = ar[i];
                ar[i] = ar[j];
                ar[j] = temp;
                i++;
            }
        }
        int temp = ar[i];
        ar[i] = ar[high];
        ar[high] = temp;
        printArray(ar);
        return i;
    }

    private static void quickSort(int[] ar, int low, int high) {
        if (low < high) {
            int pi = partition(ar, low, high);
            quickSort(ar, low, pi - 1);
            quickSort(ar, pi + 1, high);
        }
    }

    private static void printArray(int[] ar) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ar.length; i++) {
            sb.append(ar[i]);
            if (i < ar.length - 1) {
                sb.append(" ");
            }
        }
        System.out.println(sb.toString());
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;

        int n = scanner.nextInt();
        int[] ar = new int[n];
        for (int i = 0; i < n; i++) {
            ar[i] = scanner.nextInt();
        }
        scanner.close();

        quickSort(ar, 0, n - 1);
    }
}