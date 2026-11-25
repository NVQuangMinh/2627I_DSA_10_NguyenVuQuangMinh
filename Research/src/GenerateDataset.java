import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Sinh bộ dữ liệu thí nghiệm tái lập được (cùng seed 42 với MergeSort).
 * File đầy đủ N = 2_000_000 quá lớn để nộp từng trial, nên lưu mẫu đại diện
 * và mô tả giao thức sinh dữ liệu.
 */
public class GenerateDataset {
    public static void main(String[] args) throws IOException {
        Path dir = Paths.get("data", "bo_du_lieu");
        Files.createDirectories(dir);

        int[] sampleSizes = {1000, 10000, 100000};
        Random rand = new Random(42);

        for (int n : sampleSizes) {
            Path file = dir.resolve("random_n" + n + "_seed42.txt");
            try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                w.write(Integer.toString(n));
                w.newLine();
                int[] a = MergeSort.generateRandomArray(n, rand);
                for (int i = 0; i < a.length; i++) {
                    if (i > 0) {
                        w.write(' ');
                    }
                    w.write(Integer.toString(a[i]));
                }
                w.newLine();
            }
            System.out.println("Wrote " + file.toAbsolutePath());
        }

        Path meta = dir.resolve("README_bo_du_lieu.txt");
        String metaText =
                "BO DU LIEU THI NGHIEM MERGESORT CUTOFF\n"
                        + "=====================================\n"
                        + "- Phan phoi: so nguyen 32-bit deu (java.util.Random.nextInt())\n"
                        + "- Seed chinh: 42 (giong MergeSort.java)\n"
                        + "- Kich thuoc do thoi gian: 100000, 500000, 1000000, 2000000\n"
                        + "- So lan chay moi cap (N, CUTOFF): 7; lay trimmed mean (bo min, max)\n"
                        + "- Moi lan do dung mot mang ngau nhien MOI (khong tai su dung mang da sort)\n"
                        + "- File mau trong thu muc nay: N = 1000, 10000, 100000\n"
                        + "- Mang N lon duoc sinh luc chay MergeSort, khong luu het de tranh file hang GB\n";
        Files.writeString(meta, metaText, StandardCharsets.UTF_8);
        System.out.println("Wrote " + meta.toAbsolutePath());
    }
}
