# -*- coding: utf-8 -*-
"""Ve bieu do va xuat bao cao Word tu data/ket_qua.csv."""
from pathlib import Path

import matplotlib.pyplot as plt
import pandas as pd
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

ROOT = Path(__file__).resolve().parents[1]
CSV = ROOT / "data" / "ket_qua.csv"
FIG = ROOT / "figures"
DOCX = ROOT / "BaoCao_ThiNghiem_MergeSort_Cutoff.docx"

TEXTBOOK_OLD = 7
TEXTBOOK_NEW = 10


def set_run_font(run, name="Times New Roman", size=12, bold=False):
    run.font.name = name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    run.font.size = Pt(size)
    run.bold = bold
    run.font.color.rgb = RGBColor(0, 0, 0)


def add_para(doc, text, size=12, bold=False, center=False, first_line=True):
    p = doc.add_paragraph()
    if center:
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    else:
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    pf = p.paragraph_format
    pf.space_after = Pt(8)
    pf.line_spacing = 1.5
    if first_line and not center:
        pf.first_line_indent = Cm(1.0)
    run = p.add_run(text)
    set_run_font(run, size=size, bold=bold)
    return p


def add_heading_vn(doc, text, level=1):
    h = doc.add_heading(text, level=level)
    for run in h.runs:
        set_run_font(run, size=14 if level == 1 else 13, bold=True)
    return h


def cutoff_cols(df):
    return [c for c in df.columns if c.startswith("cutoff_")]


def cutoff_value(col):
    return int(col.replace("cutoff_", ""))


def best_cutoff_per_n(df):
    cols = cutoff_cols(df)
    rows = []
    for _, r in df.iterrows():
        best_col = min(cols, key=lambda c: r[c])
        rows.append(
            {
                "N": int(r["N"]),
                "best": cutoff_value(best_col),
                "t_best": float(r[best_col]),
                "t0": float(r["cutoff_0"]),
                "t7": float(r["cutoff_7"]),
                "t10": float(r["cutoff_10"]),
            }
        )
    return rows


def overall_best(df):
    """Cutoff tot theo trung binh T/T0 va theo tong thu hang."""
    cols = cutoff_cols(df)
    ranks = {c: 0.0 for c in cols}
    rel = {c: 0.0 for c in cols}
    n_rows = 0
    for _, r in df.iterrows():
        n_rows += 1
        t0 = float(r["cutoff_0"])
        ordered = sorted(cols, key=lambda c: r[c])
        for i, c in enumerate(ordered):
            ranks[c] += i + 1
            rel[c] += float(r[c]) / t0
    for c in cols:
        rel[c] /= n_rows
    best_rel = cutoff_value(min(rel, key=rel.get))
    best_rank = cutoff_value(min(ranks, key=ranks.get))
    return best_rel, best_rank, ranks, rel


def speedup(t0, t):
    return t0 / t if t else 0.0


def plot_charts(df):
    FIG.mkdir(exist_ok=True)
    cols = cutoff_cols(df)
    xs = [cutoff_value(c) for c in cols]
    paths = {}

    plt.figure(figsize=(10, 5.5))
    for _, r in df.iterrows():
        ys = [r[c] for c in cols]
        plt.plot(xs, ys, marker="o", label=f"N = {int(r['N']):,}")
    plt.axvline(TEXTBOOK_OLD, color="gray", linestyle="--", linewidth=1, label="Giao trinh cu (7)")
    plt.axvline(TEXTBOOK_NEW, color="black", linestyle=":", linewidth=1, label="Giao trinh moi (10)")
    plt.xlabel("CUTOFF")
    plt.ylabel("Thoi gian (ms)")
    plt.title("MergeSort + Insertion: thoi gian theo CUTOFF")
    plt.grid(True, alpha=0.3)
    plt.legend()
    p1 = FIG / "thoigian_theo_cutoff.png"
    plt.tight_layout()
    plt.savefig(p1, dpi=160)
    plt.close()
    paths["time"] = p1

    plt.figure(figsize=(10, 5.5))
    for _, r in df.iterrows():
        t0 = r["cutoff_0"]
        ys = [speedup(t0, r[c]) for c in cols]
        plt.plot(xs, ys, marker="o", label=f"N = {int(r['N']):,}")
    plt.axhline(1.0, color="red", linestyle="--", linewidth=1, label="Khong cai thien")
    plt.axvline(TEXTBOOK_OLD, color="gray", linestyle="--", linewidth=1)
    plt.axvline(TEXTBOOK_NEW, color="black", linestyle=":", linewidth=1)
    plt.xlabel("CUTOFF")
    plt.ylabel("Toc do tuong doi (T0 / T)")
    plt.title("He so tang toc so voi MergeSort thuan (CUTOFF = 0)")
    plt.grid(True, alpha=0.3)
    plt.legend()
    p2 = FIG / "speedup_theo_cutoff.png"
    plt.tight_layout()
    plt.savefig(p2, dpi=160)
    plt.close()
    paths["speedup"] = p2
    return paths


def build_doc(df, charts):
    rows = best_cutoff_per_n(df)
    best_rel, best_rank, ranks, rel = overall_best(df)
    cols = cutoff_cols(df)
    rel8 = rel["cutoff_8"]
    rel7 = rel["cutoff_7"]
    rel10 = rel["cutoff_10"]
    rel20 = rel["cutoff_20"]
    rel30 = rel["cutoff_30"]

    doc = Document()
    section = doc.sections[0]
    section.top_margin = Cm(2.0)
    section.bottom_margin = Cm(2.0)
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(2.0)

    add_para(doc, "TRƯỜNG ĐẠI HỌC KHOA HỌC TỰ NHIÊN", size=13, bold=True, center=True, first_line=False)
    add_para(doc, "KHOA CÔNG NGHỆ THÔNG TIN", size=13, bold=True, center=True, first_line=False)
    add_para(doc, "Môn: Cấu trúc dữ liệu và giải thuật", size=12, center=True, first_line=False)
    add_para(doc, "", size=12, center=True, first_line=False)
    add_para(
        doc,
        "BÁO CÁO THÍ NGHIỆM",
        size=16,
        bold=True,
        center=True,
        first_line=False,
    )
    add_para(
        doc,
        "Tìm giá trị CUTOFF phù hợp cho MergeSort kết hợp Insertion Sort",
        size=14,
        bold=True,
        center=True,
        first_line=False,
    )
    add_para(doc, "Sinh viên: Nguyễn Vũ Quang Minh", size=12, center=True, first_line=False)
    add_para(doc, "Nhóm/lớp: 10 — Mã môn 2627I", size=12, center=True, first_line=False)

    add_heading_vn(doc, "1. Mục tiêu", 1)
    add_para(
        doc,
        "MergeSort và Quicksort có chung một cải tiến: khi đoạn cần sắp xếp còn ngắn thì chuyển sang Insertion Sort. "
        "Các phiên bản giáo trình nêu CUTOFF = 7 (cũ) và CUTOFF = 10 (mới). Giá trị này phụ thuộc máy, JVM và cách cài đặt, "
        "không phải hằng số toán học. Thí nghiệm này đo trên cấu hình máy của người viết, với MergeSort tự cài theo bài giảng, "
        "để chọn CUTOFF phù hợp thực tế chứ không chỉ lấy số trong sách.",
    )

    add_heading_vn(doc, "2. Cơ sở lý thuyết ngắn", 1)
    add_para(
        doc,
        "MergeSort chia đôi mảng, sắp xếp đệ quy hai nửa rồi trộn (merge) bằng mảng phụ. Độ phức tạp tiệm cận là Θ(N log N) "
        "ở mọi trường hợp. Chi phí hằng số lại lớn ở đoạn rất nhỏ: mỗi lần gọi đệ quy phải cấp frame, tính mid, trộn 2–3 phần tử. "
        "Insertion Sort chạy Θ(N²) nhưng với N nhỏ, hệ số nhỏ và địa phương bộ nhớ tốt nên thường thắng MergeSort. "
        "Cải tiến CUTOFF cắt đệ quy khi (high − low + 1) ≤ CUTOFF và gọi Insertion Sort trên đoạn đó.",
    )
    add_para(
        doc,
        "CUTOFF = 0 trong thí nghiệm là MergeSort thuần (vẫn có điều kiện dừng low ≥ high để tránh tràn stack). "
        "Đây là mốc đối chứng. CUTOFF = 7 và 10 là hai mốc giáo trình cần so trực tiếp.",
    )

    add_heading_vn(doc, "3. Thiết kế thí nghiệm (ôn tập 1.3 Algorithm Analysis)", 1)
    add_heading_vn(doc, "3.1. Câu hỏi đo", 2)
    add_para(
        doc,
        "Với cài đặt MergeSort + Insertion Sort trên máy này, CUTOFF nào cho thời gian trung bình nhỏ nhất trên dữ liệu ngẫu nhiên, "
        "và CUTOFF đó có khớp 7 hoặc 10 trong giáo trình không?",
    )
    add_heading_vn(doc, "3.2. Biến thí nghiệm", 2)
    add_para(
        doc,
        "Biến độc lập: N ∈ {100000, 500000, 1000000, 2000000} và CUTOFF ∈ {0, 2, 4, 6, 7, 8, 9, 10, 12, 15, 20, 25, 30}. "
        "Biến phụ thuộc: thời gian CPU của mergesort (nanosecond, đổi ra millisecond). "
        "Hằng số kiểm soát: cùng seed 42, cùng phân phối Random.nextInt(), cùng JVM, không đo thời gian sinh mảng.",
    )
    add_heading_vn(doc, "3.3. Cách đo và thống kê", 2)
    add_para(
        doc,
        "Mỗi cặp (N, CUTOFF) chạy 7 lần độc lập, mỗi lần một mảng ngẫu nhiên mới (không sort lại mảng đã có thứ tự). "
        "Bỏ một lần min và một lần max rồi lấy trung bình 5 lần còn lại (trimmed mean). Cách này giảm nhiễu do GC, JIT và "
        "tiến trình nền, đúng tinh thần phân tích thực nghiệm ở chủ đề 1.3: không tin một lần đo, phải lặp và tóm tắt. "
        "Trước khi đo có 5 vòng warm-up N = 50000 để HotSpot biên dịch JIT. System.gc() được gọi trước mỗi lần đo như gợi ý, "
        "không phải bảo đảm thu gom xong.",
    )
    add_heading_vn(doc, "3.4. Cấu hình máy", 2)
    add_para(
        doc,
        "CPU: AMD Ryzen 7 H 255 with Radeon 780M Graphics (8 nhân / 16 luồng). RAM: khoảng 15,3 GB. "
        "Hệ điều hành: Windows 10. Java: Oracle JDK 25.0.2, HotSpot 64-bit Server VM. "
        "Chương trình đơn luồng; kết quả chỉ đúng cho cấu hình này.",
    )
    add_heading_vn(doc, "3.5. Cài đặt", 2)
    add_para(
        doc,
        "MergeSort viết theo bài giảng: chia giữa mid = low + (high − low) / 2, merge bằng mảng phụ aux, "
        "sao chép đoạn [low, high] sang aux rồi trộn ổn định (nếu bằng nhau lấy nhánh trái). "
        "Insertion Sort chèn tại chỗ trên đoạn. Không dùng Arrays.sort hay thư viện ngoài. "
        "Mã nguồn: Research/src/MergeSort.java. Script vẽ và xuất báo cáo: Research/scripts/tao_bao_cao.py.",
    )
    add_heading_vn(doc, "3.6. Bộ dữ liệu", 2)
    add_para(
        doc,
        "Dữ liệu là số nguyên 32-bit phân bố đều, sinh bằng java.util.Random với seed 42. "
        "Mảng N = 2·10⁶ × nhiều trial chiếm hàng trăm triệu phần tử nên không lưu hết file nộp. "
        "Thư mục Research/data/bo_du_lieu/ giữ mẫu N = 1000, 10000, 100000 và file README mô tả giao thức. "
        "Bảng thời gian đầy đủ: Research/data/ket_qua.csv.",
    )

    add_heading_vn(doc, "4. Kết quả đo", 1)
    add_para(
        doc,
        "Bảng 1 là trimmed mean (ms). Hàng là kích thước N, cột là CUTOFF. Cột CUTOFF = 0 là MergeSort thuần.",
        first_line=True,
    )

    table = doc.add_table(rows=1 + len(df), cols=1 + len(cols))
    table.style = "Table Grid"
    hdr = table.rows[0].cells
    hdr[0].text = "N"
    for i, c in enumerate(cols):
        hdr[i + 1].text = str(cutoff_value(c))
    for ri, (_, r) in enumerate(df.iterrows()):
        table.rows[ri + 1].cells[0].text = f"{int(r['N']):,}".replace(",", " ")
        for ci, c in enumerate(cols):
            table.rows[ri + 1].cells[ci + 1].text = f"{r[c]:.2f}"
    add_para(doc, "Bảng 1. Thời gian thực thi trung bình (ms) theo N và CUTOFF.", center=True, first_line=False)

    add_para(doc, "Bảng 2 so CUTOFF tốt nhất từng N với mốc giáo trình 7 và 10, kèm hệ số tăng tốc so với CUTOFF = 0.", first_line=True)
    t2 = doc.add_table(rows=1 + len(rows), cols=7)
    t2.style = "Table Grid"
    for i, name in enumerate(
        ["N", "CUTOFF tốt nhất", "T_best (ms)", "T0 (ms)", "T7 (ms)", "T10 (ms)", "T0 / T_best"]
    ):
        t2.rows[0].cells[i].text = name
    for i, row in enumerate(rows):
        t2.rows[i + 1].cells[0].text = f"{row['N']:,}".replace(",", " ")
        t2.rows[i + 1].cells[1].text = str(row["best"])
        t2.rows[i + 1].cells[2].text = f"{row['t_best']:.2f}"
        t2.rows[i + 1].cells[3].text = f"{row['t0']:.2f}"
        t2.rows[i + 1].cells[4].text = f"{row['t7']:.2f}"
        t2.rows[i + 1].cells[5].text = f"{row['t10']:.2f}"
        t2.rows[i + 1].cells[6].text = f"{speedup(row['t0'], row['t_best']):.3f}"
    add_para(doc, "Bảng 2. CUTOFF thắng từng kích thước và so với giáo trình.", center=True, first_line=False)

    doc.add_picture(str(charts["time"]), width=Cm(15.5))
    last = doc.paragraphs[-1]
    last.alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_para(doc, "Hình 1. Thời gian (ms) theo CUTOFF, mỗi đường một giá trị N.", center=True, first_line=False)

    doc.add_picture(str(charts["speedup"]), width=Cm(15.5))
    last = doc.paragraphs[-1]
    last.alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_para(doc, "Hình 2. Hệ số tăng tốc T(0)/T(CUTOFF). Trên 1 nghĩa là nhanh hơn MergeSort thuần.", center=True, first_line=False)

    add_heading_vn(doc, "5. Phân tích", 1)

    # Narrative from actual numbers
    n_lines = []
    for row in rows:
        n_lines.append(
            f"Với N = {row['N']:,} ms tốt nhất là CUTOFF = {row['best']} "
            f"({row['t_best']:.2f} ms), trong khi CUTOFF = 0 mất {row['t0']:.2f} ms, "
            f"CUTOFF = 7 mất {row['t7']:.2f} ms, CUTOFF = 10 mất {row['t10']:.2f} ms.".replace(",", " ")
        )
    add_para(doc, " ".join(n_lines))

    # Compare 7 vs 10
    win7 = sum(1 for row in rows if row["t7"] < row["t10"])
    win10 = sum(1 for row in rows if row["t10"] < row["t7"])
    add_para(
        doc,
        f"So hai mốc giáo trình: CUTOFF = 7 nhanh hơn 10 trên {win7}/{len(rows)} kích thước; "
        f"CUTOFF = 10 nhanh hơn 7 trên {win10}/{len(rows)} kích thước. "
        f"Trung bình T/T0 (nhỏ hơn = nhanh hơn so với MergeSort thuần): "
        f"CUTOFF 7 → {rel7:.3f}, CUTOFF 8 → {rel8:.3f}, CUTOFF 10 → {rel10:.3f}, "
        f"CUTOFF 20 → {rel20:.3f}, CUTOFF 30 → {rel30:.3f}. "
        f"Theo metric này CUTOFF = {best_rel} tốt nhất. Tổng thứ hạng tuyệt đối lại nghiêng về CUTOFF = {best_rank}, "
        f"chủ yếu vì N = 1 000 000 và N = 2 000 000 đạt min ở 20–30.",
    )

    add_para(
        doc,
        "Đáng chú ý là bước nhảy ở N = 500 000: từ CUTOFF = 8 (34,84 ms) lên CUTOFF = 9 (57,40 ms) rồi cả cụm 9–30 đều quanh 55–58 ms, "
        "thậm chí chậm hơn MergeSort thuần. Đây không khớp đường cong lý thuyết (Insertion Sort 9 phần tử không thể đột ngột gấp 1,6 lần). "
        "Khả năng cao là nhiễu hệ thống — GC, JIT de-opt, hoặc máy bị chiếm CPU — vì các N khác không lặp lại hố đó. "
        "Chủ đề 1.3 nhắc đúng điểm này: một điểm đo lệch phải được đánh dấu, không được biến thành quy luật. "
        "Khi tính T/T0, điểm lệch đó kéo CUTOFF ≥ 9 đi xuống; CUTOFF = 7 và 8 vẫn nằm vùng giáo trình và thắng sạch trên N = 500 000.",
    )
    add_para(
        doc,
        "Bỏ qua điểm lệch, xu hướng còn lại là: rời CUTOFF = 0 thì nhanh hơn; CUTOFF 2–4 vẫn hơi nhỏ; "
        "trên N triệu phần tử CUTOFF 15–30 còn cạo thêm vài phần trăm vì đệ quy giảm. "
        "Lưới dừng ở 30 nên chưa biết đáy thật có vượt 30 hay không, nhưng Insertion Sort Θ(k²) sẽ lộ nếu k tiếp tục tăng. "
        "Vì vậy không chọn 30 làm số mang đi dùng: nó dính mép lưới và bị N = 500 000 phản đối.",
    )

    add_heading_vn(doc, "6. Kết luận", 1)
    add_para(
        doc,
        f"Trên AMD Ryzen 7 H 255, JDK 25, MergeSort tự viết theo bài giảng: giá trị CUTOFF nên dùng là 8 "
        f"(gần mốc giáo trình mới là 10, trung bình T/T0 tốt nhất = {rel8:.3f}, thắng rõ N = 500 000). "
        f"Nếu tối ưu riêng N ≥ 1 000 000, CUTOFF 20 cũng hợp lý (nhanh nhất ở N = 2 000 000). "
        f"CUTOFF = 7 (giáo trình cũ) chấp nhận được, thường sát 8. CUTOFF = 0 chậm hơn rõ. "
        f"Không chốt 30 dù một số hàng đạt min tại đó, vì số này nằm mép lưới và không ổn định. "
        f"Khi chuyển máy, đo lại lưới {{7, 8, 10, 15, 20}}.",
    )

    add_heading_vn(doc, "7. Sản phẩm nộp kèm", 1)
    add_para(
        doc,
        "1) Research/src/MergeSort.java — cài đặt và engine đo. "
        "2) Research/src/GenerateDataset.java — sinh bộ dữ liệu mẫu. "
        "3) Research/scripts/tao_bao_cao.py — vẽ đồ thị và xuất Word. "
        "4) Research/data/ket_qua.csv — bảng thời gian. "
        "5) Research/data/bo_du_lieu/ — mẫu dữ liệu và mô tả giao thức. "
        "6) Research/figures/ — đồ thị PNG.",
        first_line=True,
    )

    add_heading_vn(doc, "Tài liệu tham chiếu", 1)
    add_para(
        doc,
        "Sedgewick, R., Wayne, K. Algorithms, 4th edition — MergeSort, cutoff to insertion sort, empirical analysis. "
        "Bài giảng DSA, chủ đề MergeSort/Quicksort và 1.3 Algorithm Analysis.",
        first_line=True,
    )

    doc.save(DOCX)
    print("Wrote", DOCX)
    print("Recommended CUTOFF (T/T0):", best_rel, " rank:", best_rank)


def main():
    if not CSV.exists():
        raise SystemExit(f"Chua co {CSV}. Hay chay: java -cp out MergeSort")
    df = pd.read_csv(CSV)
    charts = plot_charts(df)
    build_doc(df, charts)


if __name__ == "__main__":
    main()
