import java.io.*;
import java.math.*;
import java.security.*;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.regex.*;
import java.util.stream.*;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

class Result {
    public static int findMedian(List<Integer> arr) {
        return quickSelect(arr, 0, arr.size() - 1, arr.size() / 2);
    }

    private static int quickSelect(List<Integer> arr, int low, int high, int k) {
        if (low >= high) return arr.get(low);
        int pivotIndex = low + new Random().nextInt(high - low + 1);
        int pivotValue = arr.get(pivotIndex);

        swap(arr, pivotIndex, high);
        int i = low;
        for (int j = low; j < high; j++) {
            if (arr.get(j) < pivotValue) {
                swap(arr, i++, j);
            }
        }
        swap(arr, i, high);
        if (i == k) {
            return arr.get(i);
        } else if (i > k) {
            return quickSelect(arr, low, i - 1, k);
        } else {
            return quickSelect(arr, i + 1, high, k);
        }
    }

    private static void swap(List<Integer> arr, int i, int j) {
        int temp = arr.get(i);
        arr.set(i, arr.get(j));
        arr.set(j, temp);
    }

}

public class Solution {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        List<Integer> arr = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            arr.add(scanner.nextInt());
        }
        int result = Result.findMedian(arr);
        System.out.println(result);
        scanner.close();
    }
}
