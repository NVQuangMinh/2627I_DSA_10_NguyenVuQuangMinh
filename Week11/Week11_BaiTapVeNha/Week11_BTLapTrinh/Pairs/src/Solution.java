import java.util.*;

class Result {
    public static int pair(int k, List<Integer> arr) {
        Collections.sort(arr);
        Set<Integer> dct = new HashSet<>();
        for (int i = 0; i < arr.size(); i++){
            dct.add(arr.get(i));
        }
        int count = 0;
        for (int i = 0; i < arr.size(); i++){
            if (dct.contains(arr.get(i) + k)) {
                count = count + 1;
            }
        }
        return count;
    }
}

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int k = sc.nextInt();
        List<Integer> arr = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            arr.add(sc.nextInt());
        }
        System.out.println(Result.pair(k, arr));
        sc.close();
    }
}
