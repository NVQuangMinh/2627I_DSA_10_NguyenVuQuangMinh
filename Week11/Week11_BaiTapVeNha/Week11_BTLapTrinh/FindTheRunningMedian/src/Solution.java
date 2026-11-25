import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

class Result {
    private static class Node implements Comparable<Node>{
        int val;
        int idx;
        public Node(int val, int idx) {
            this.val = val;
            this.idx = idx;
        }
        @Override
        public int compareTo(Node other) {
            if (this.val != other.val) {
                return Integer.compare(this.val, other.val);
            }
            return Integer.compare(this.idx, other.idx);
        }
    }
    public static List<Double> runningMedian (List<Integer> a) {
        TreeSet<Node> left = new TreeSet<>();
        TreeSet<Node> right = new TreeSet<>();
        List<Double> ans = new ArrayList<>();
        for(int i = 0; i < a.size(); i++) {
            Node cur = new Node(a.get(i), i);
            if (left.isEmpty() || cur.compareTo(left.last()) <= 0) {
                left.add(cur);
            } else {
                right.add(cur);
            }

            if (left.size() > right.size() + 1) {
                right.add(left.pollLast());
            } else if (right.size() > left.size()) {
                left.add(right.pollFirst());
            }

            if (left.size() > right.size()) {
                ans.add((double) left.last().val);
            } else {
                ans.add((left.last().val + right.first().val) / 2.0);
            }
        }
        return ans;
    }
}


public class Solution {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        List<Integer> a = new ArrayList<>();
        int n = sc.nextInt();
        for(int i = 0; i < n; i++) {
            a.add(sc.nextInt());
        }
        for (double num : Result.runningMedian(a)) {
            System.out.println(num);
        }
    }
 }