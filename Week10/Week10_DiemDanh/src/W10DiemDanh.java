import java.util.Scanner;

public class W10DiemDanh {

    public static int max(int[] a, int left, int right) {
        if (left == right) return a[left];     
        int mid = (left + right) / 2;            
        int maxLeft = max(a, left, mid);         
        int maxRight = max(a, mid + 1, right);   
        return Math.max(maxLeft, maxRight);      
    }

    public static int min(int[] a, int left, int right) {
        if (left == right) return a[left];
        int mid = (left + right) / 2;
        int minLeft = min(a, left, mid);
        int minRight = min(a, mid + 1, right);
        return Math.min(minLeft, minRight);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextInt();
        }
        System.out.println("Max = " + max(a, 0, n - 1));
        System.out.println("Min = " + min(a, 0, n - 1));
    }
}
