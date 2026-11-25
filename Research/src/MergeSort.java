import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MergeSort {
    // 1. THUẬT TOÁN MERGESORT VÀ INSERTION SORT
    private static void insertionSort(int[] a, int low, int high) {
        for (int i = low + 1; i <= high; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= low && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    private static void merge(int[] a, int[] aux, int low, int mid, int high) {
        for (int k = low; k <= high; k++) {
            aux[k] = a[k];
        }

        int i = low, j = mid + 1;
        for (int k = low; k <= high; k++) {
            if (i > mid) {
                a[k] = aux[j++];
            } else if (j > high) {
                a[k] = aux[i++];
            } else if (aux[j] < aux[i]) {
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++];
            }
        }
    }

    private static void sort(int[] a, int[] aux, int low, int high, int cutoff) {
        if (low >= high) {
            return;
        }
        if (cutoff > 0 && high - low + 1 <= cutoff) {
            insertionSort(a, low, high);
            return;
        }

        int mid = low + (high - low) / 2;
        sort(a, aux, low, mid, cutoff);
        sort(a, aux, mid + 1, high, cutoff);
        merge(a, aux, low, mid, high);
    }

    public static void mergesort(int[] a, int cutoff) {
        int[] aux = new int[a.length];
        sort(a, aux, 0, a.length - 1, cutoff);
    }

    // 2. SINH DỮ LIỆU THỬ NGHIỆM
    public static int[] generateRandomArray(int n, Random rand) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = rand.nextInt();
        }
        return a;
    }

    // 3. ENGINE ĐO THỜI GIAN VÀ IN KẾT QUẢ RA CONSOLE
    public static void main(String[] args) {
        int[] sizes = {100000, 500000, 1000000, 2000000};
        int[] cutoffs = {0, 2, 4, 6, 7, 8, 9, 10, 12, 15, 20, 25, 30};
        int trials = 7; // Runs = 7, loại bỏ 1 lần max và 1 lần min (Trimmed Mean)

        // Warm-up JVM để JIT Compiler tối ưu hóa code trước khi đo chính thức
        System.out.println("Đang thực hiện Warm-up JVM...");
        Random warmupRand = new Random(1);
        for (int i = 0; i < 5; i++) {
            int[] test = generateRandomArray(50000, warmupRand);
            mergesort(test, 10);
        }

        System.out.println("\n=== BẮT ĐẦU CHẠY THÍ NGHIỆM ==================================");
        System.out.println("Đang tính toán, vui lòng đợi trong giây lát...\n");

        // Tạo mảng 2D lưu thời gian trung bình [kích thước][cutoff]
        double[][] results = new double[sizes.length][cutoffs.length];

        Random rand = new Random(42); // Seed cố định để đảm bảo tính tái lập

        for (int sIdx = 0; sIdx < sizes.length; sIdx++) {
            int size = sizes[sIdx];
            for (int cIdx = 0; cIdx < cutoffs.length; cIdx++) {
                int cutoff = cutoffs[cIdx];

                long totalTimeNs = 0;
                long maxTime = Long.MIN_VALUE;
                long minTime = Long.MAX_VALUE;

                for (int t = 0; t < trials; t++) {
                    int[] original = generateRandomArray(size, rand);
                    int[] testArray = Arrays.copyOf(original, original.length);

                    System.gc(); // Gợi ý dọn dẹp bộ nhớ trước khi đo

                    long startTime = System.nanoTime();
                    mergesort(testArray, cutoff);
                    long endTime = System.nanoTime();

                    long duration = endTime - startTime;
                    totalTimeNs += duration;
                    maxTime = Math.max(maxTime, duration);
                    minTime = Math.min(minTime, duration);
                }

                long trimmedTotalTime = totalTimeNs - maxTime - minTime;
                double avgTimeMs = (trimmedTotalTime / (double) (trials - 2)) / 1_000_000.0;

                results[sIdx][cIdx] = avgTimeMs;
                System.out.printf(Locale.US, "N=%d, CUTOFF=%d -> %.2f ms%n", size, cutoff, avgTimeMs);
            }
        }

        // IN BẢNG KẾT QUẢ DẠNG MARKDOWN CÓ THỂ COPY TRỰC TIẾP VÀO BÁO CÁO
        System.out.println("### BẢNG KẾT QUẢ THỜI GIAN THỰC THI (ĐƠN VỊ: MS)");
        System.out.println();

        // In tiêu đề cột
        System.out.print("| Kích thước (N) |");
        for (int cutoff : cutoffs) {
            if (cutoff == 0) {
                System.out.print(" CUTOFF=0 (Thuần) |");
            } else {
                System.out.printf(" CUTOFF=%-2d |", cutoff);
            }
        }
        System.out.println();

        // In đường phân cách
        System.out.print("| :--- |");
        for (int i = 0; i < cutoffs.length; i++) {
            System.out.print(" :---: |");
        }
        System.out.println();

        // In dữ liệu từng dòng
        for (int sIdx = 0; sIdx < sizes.length; sIdx++) {
            System.out.printf("| %,14d |", sizes[sIdx]);
            for (int cIdx = 0; cIdx < cutoffs.length; cIdx++) {
                System.out.printf(" %8.2f ms |", results[sIdx][cIdx]);
            }
            System.out.println();
        }

        System.out.println("\n=== THÍ NGHIỆM HOÀN TẤT ===");
        writeCsv(sizes, cutoffs, results);
    }

    private static void writeCsv(int[] sizes, int[] cutoffs, double[][] results) {
        try {
            Path dir = Paths.get("data");
            Files.createDirectories(dir);
            Path csv = dir.resolve("ket_qua.csv");
            List<String> lines = new ArrayList<>();
            StringBuilder header = new StringBuilder("N");
            for (int cutoff : cutoffs) {
                header.append(",cutoff_").append(cutoff);
            }
            lines.add(header.toString());
            for (int sIdx = 0; sIdx < sizes.length; sIdx++) {
                StringBuilder row = new StringBuilder(Integer.toString(sizes[sIdx]));
                for (int cIdx = 0; cIdx < cutoffs.length; cIdx++) {
                    row.append(String.format(Locale.US, ",%.4f", results[sIdx][cIdx]));
                }
                lines.add(row.toString());
            }
            Files.write(csv, lines, StandardCharsets.UTF_8);
            System.out.println("Da ghi ket qua: " + csv.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Khong ghi duoc CSV: " + e.getMessage());
        }
    }
}