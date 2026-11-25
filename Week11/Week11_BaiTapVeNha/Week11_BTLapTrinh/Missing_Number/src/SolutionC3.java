import java.io.*;
import java.util.*;

class ResultC3 {
    public static List<Integer> missingNumbers(List<Integer> arr, List<Integer> brr) {
        int min = Collections.min(brr);
        List<Integer> ans = new ArrayList<>();
        int[] lst = new int[101];
        for (int num: brr) {
            lst[num - min]++;
        }
        for(int num: arr){
            lst[num - min]--;
        }
        for (int i = 0; i < lst.length; i++) {
            if(lst[i] > 0) {
                ans.add(i + min);
            }
        }
        return ans;
    }
}

public class SolutionC3 {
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
        List ans = ResultC3.missingNumbers(arr, brr);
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
// Độ phức tạp thời gian: O(m + n)
// Độ phức tạp không gian: O(1)