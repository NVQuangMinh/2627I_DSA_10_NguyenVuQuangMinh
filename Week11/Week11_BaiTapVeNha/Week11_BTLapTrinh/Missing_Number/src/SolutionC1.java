import java.io.*;
import java.util.*;

class ResultC1 {
    public static List<Integer> missingNumbers(List<Integer> arr, List<Integer> brr) {
        Map<Integer, Integer> freqBrr = new HashMap<>();
        Map<Integer, Integer> freqArr = new HashMap<>();
        List<Integer> ans = new ArrayList<>();
        for (int num: brr) {
            freqBrr.put(num, freqBrr.getOrDefault(num, 0) + 1);
        }
        for (int num: arr) {
            freqArr.put(num, freqArr.getOrDefault(num, 0) + 1);
        }
        for (int num: freqBrr.keySet()){
            if (!freqBrr.get(num).equals(freqArr.getOrDefault(num, 0))) {
                ans.add(num);
            }
        }
        Collections.sort(ans);
        return ans;
    }
}

public class SolutionC1 {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        List<Integer> arr = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            arr.add(sc.nextInt());
        }
        int K = sc.nextInt();
        List<Integer> brr = new ArrayList<>();
        for (int i = 0; i < K; i++) {
            brr.add(sc.nextInt());
        }
        List ans = ResultC1.missingNumbers(arr, brr);
        for (int i = 0; i < ans.size(); i++){
            System.out.print(ans.get(i) + " ");
        }
        sc.close();
    }
}

// n là số phần tử của mảng arr
// m là số phần tử của mảng brr
// u là số lượng phần tử khác nhau trong brr
// k là số lượng phần tử bị thiếu tìm được
// Độ phức tạp thời gian: O(m) + O(n) + O(u) + O(klog k) = O(n + m + klog k) = O(m + n) (u < m)
// Độ phức tạp không gian: O(m) (u <= m)