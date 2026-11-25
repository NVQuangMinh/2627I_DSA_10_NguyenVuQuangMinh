import java.io.*;
import java.util.*;

class ResultC2 {
    public static List<Integer> missingNumbers(List<Integer> arr, List<Integer> brr) {
        Collections.sort(arr);
        Collections.sort(brr);
        List<Integer> ans = new ArrayList<>();
        int j = 0;
        int i = 0;
        while (j < brr.size()) {
            if (i < arr.size() && brr.get(j).equals(arr.get(i))) {
                i++;
                j++;
            } else {
                if(ans.isEmpty() || !ans.get((ans.size() - 1)).equals(brr.get(j))) {
                    ans.add(brr.get(j));
                }
                j++;
            }
        }
        return ans;
    }
}

public class SolutionC2 {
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
        List ans = ResultC2.missingNumbers(arr, brr);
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
// Độ phức tạp thời gian: O(nlog n + mlog m + m) = O(nlog n + mlog m)
// Độ phức tạp không gian: O(1)