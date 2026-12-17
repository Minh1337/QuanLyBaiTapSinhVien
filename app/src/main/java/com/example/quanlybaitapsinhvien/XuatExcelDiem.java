package com.example.quanlybaitapsinhvien;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Tạo tệp bảng điểm Excel chuẩn .xlsx (Office Open XML) bằng Java thuần,
 * không cần thư viện ngoài, giữ nguyên tiếng Việt UTF-8 và định dạng số cho cột điểm.
 */
public final class XuatExcelDiem {
    public static final String MIME_XLSX =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final int STYLE_MAC_DINH = 0;
    private static final int STYLE_TIEU_DE = 1;
    private static final int STYLE_MO_TA = 2;
    private static final int STYLE_HEADER = 3;
    private static final int STYLE_CHU_TRAI = 4;
    private static final int STYLE_CHU_GIUA = 5;
    private static final int STYLE_DIEM = 6;
    private static final int STYLE_TONG_CHU = 7;
    private static final int STYLE_TONG_DIEM = 8;
    private static final int STYLE_TONG_GIUA = 9;

    private XuatExcelDiem() { }

    /** Thông tin tiêu đề đầu trang bảng điểm. */
    public static final class ThongTinTieuDe {
        public final String tieuDeChinh;
        public final String tenHocPhan;
        public final String maLop;
        public final String tenBaiHoacPhamVi;
        public final String ngayXuat;

        public ThongTinTieuDe(String tieuDeChinh, String tenHocPhan, String maLop,
                              String tenBaiHoacPhamVi, String ngayXuat) {
            this.tieuDeChinh = anToanChuoi(tieuDeChinh);
            this.tenHocPhan = anToanChuoi(tenHocPhan);
            this.maLop = anToanChuoi(maLop);
            this.tenBaiHoacPhamVi = anToanChuoi(tenBaiHoacPhamVi);
            this.ngayXuat = anToanChuoi(ngayXuat);
        }
    }

    /** Một dòng điểm sinh viên của một bài tập trắc nghiệm. */
    public static final class DongDiemBai {
        public final String maSinhVien;
        public final String hoTen;
        public final String email;
        public final String trangThai;
        public final int soLuotDaLam;
        public final int soLuotToiDa;
        public final Double diemHienTai;
        public final Double diemCaoNhat;
        public final String thoiGianNop;

        public DongDiemBai(String maSinhVien, String hoTen, String email, String trangThai,
                           int soLuotDaLam, int soLuotToiDa, Double diemHienTai,
                           Double diemCaoNhat, String thoiGianNop) {
            this.maSinhVien = anToanChuoi(maSinhVien);
            this.hoTen = anToanChuoi(hoTen);
            this.email = anToanChuoi(email);
            this.trangThai = anToanChuoi(trangThai);
            this.soLuotDaLam = soLuotDaLam;
            this.soLuotToiDa = soLuotToiDa;
            this.diemHienTai = diemHienTai;
            this.diemCaoNhat = diemCaoNhat;
            this.thoiGianNop = anToanChuoi(thoiGianNop);
        }
    }

    /** Một dòng tổng hợp điểm các bài trắc nghiệm của sinh viên trong môn học/lớp. */
    public static final class DongDiemMon {
        public final String maSinhVien;
        public final String hoTen;
        public final String email;
        public final List<Double> diemTheoBai;
        public final int soBaiDaLam;
        public final Double diemTrungBinh;

        public DongDiemMon(String maSinhVien, String hoTen, String email,
                           List<Double> diemTheoBai, int soBaiDaLam, Double diemTrungBinh) {
            this.maSinhVien = anToanChuoi(maSinhVien);
            this.hoTen = anToanChuoi(hoTen);
            this.email = anToanChuoi(email);
            this.diemTheoBai = diemTheoBai;
            this.soBaiDaLam = soBaiDaLam;
            this.diemTrungBinh = diemTrungBinh;
        }
    }

    /** Ghi bảng điểm của một bài tập trắc nghiệm ra OutputStream dưới định dạng .xlsx. */
    public static void ghiBangDiemBaiTracNghiem(
            OutputStream out,
            ThongTinTieuDe tieuDe,
            List<DongDiemBai> danhSach) throws IOException {
        String[] cotHeader = {
                "STT", "Mã SV", "Họ và tên", "Email", "Trạng thái",
                "Số lượt làm", "Điểm lần mới nhất", "Điểm cao nhất", "Thời gian nộp"
        };
        double[] doRongCot = {7, 14, 26, 28, 16, 14, 18, 16, 20};

        StringBuilder sheet = new StringBuilder(4096);
        moSheet(sheet, doRongCot);
        ghiPhanTieuDe(sheet, tieuDe, cotHeader.length);
        ghiHangHeader(sheet, 5, cotHeader);

        int dong = 6;
        int soDaLam = 0;
        double tongDiem = 0.0;
        for (int i = 0; i < danhSach.size(); i++) {
            DongDiemBai sv = danhSach.get(i);
            sheet.append("<row r=\"").append(dong).append("\" ht=\"21\" customHeight=\"1\">");
            ghiOSoNguyen(sheet, 0, dong, i + 1, STYLE_CHU_GIUA);
            ghiOChu(sheet, 1, dong, sv.maSinhVien, STYLE_CHU_GIUA);
            ghiOChu(sheet, 2, dong, sv.hoTen, STYLE_CHU_TRAI);
            ghiOChu(sheet, 3, dong, sv.email, STYLE_CHU_TRAI);
            ghiOChu(sheet, 4, dong, sv.trangThai, STYLE_CHU_GIUA);
            ghiOChu(sheet, 5, dong, sv.soLuotDaLam + "/" + sv.soLuotToiDa, STYLE_CHU_GIUA);
            if (sv.diemHienTai != null) {
                ghiOSoThuc(sheet, 6, dong, sv.diemHienTai, STYLE_DIEM);
                soDaLam++;
                tongDiem += sv.diemHienTai;
            } else {
                ghiOChu(sheet, 6, dong, "-", STYLE_CHU_GIUA);
            }
            if (sv.diemCaoNhat != null) {
                ghiOSoThuc(sheet, 7, dong, sv.diemCaoNhat, STYLE_DIEM);
            } else {
                ghiOChu(sheet, 7, dong, "-", STYLE_CHU_GIUA);
            }
            ghiOChu(sheet, 8, dong, sv.thoiGianNop.isEmpty() ? "-" : sv.thoiGianNop, STYLE_CHU_GIUA);
            sheet.append("</row>");
            dong++;
        }

        // Hàng tổng kết
        sheet.append("<row r=\"").append(dong).append("\" ht=\"23\" customHeight=\"1\">");
        ghiOChu(sheet, 0, dong, "", STYLE_TONG_GIUA);
        ghiOChu(sheet, 1, dong, "TỔNG KẾT", STYLE_TONG_CHU);
        ghiOChu(sheet, 2, dong, "Tổng SV: " + danhSach.size(), STYLE_TONG_CHU);
        ghiOChu(sheet, 3, dong, "Đã làm: " + soDaLam + "/" + danhSach.size(), STYLE_TONG_CHU);
        ghiOChu(sheet, 4, dong, "", STYLE_TONG_GIUA);
        ghiOChu(sheet, 5, dong, "Điểm TB:", STYLE_TONG_GIUA);
        if (soDaLam > 0) {
            ghiOSoThuc(sheet, 6, dong, Math.round((tongDiem / soDaLam) * 100.0) / 100.0, STYLE_TONG_DIEM);
        } else {
            ghiOChu(sheet, 6, dong, "-", STYLE_TONG_GIUA);
        }
        ghiOChu(sheet, 7, dong, "", STYLE_TONG_GIUA);
        ghiOChu(sheet, 8, dong, "", STYLE_TONG_GIUA);
        sheet.append("</row>");

        dongSheet(sheet, cotHeader.length);
        dongGoiXlsx(out, "Bang diem bai TN", sheet.toString());
    }

    /** Ghi bảng tổng hợp điểm tất cả bài trắc nghiệm trong một lớp/môn học ra OutputStream (.xlsx). */
    public static void ghiBangDiemMonTracNghiem(
            OutputStream out,
            ThongTinTieuDe tieuDe,
            List<String> tenCacBai,
            List<DongDiemMon> danhSach) throws IOException {
        int soBai = tenCacBai.size();
        int tongCot = 4 + soBai + 2; // STT, MaSV, HoTen, Email, [Bai...], So bai da lam, Diem TB
        String[] cotHeader = new String[tongCot];
        double[] doRongCot = new double[tongCot];

        cotHeader[0] = "STT";
        cotHeader[1] = "Mã SV";
        cotHeader[2] = "Họ và tên";
        cotHeader[3] = "Email";
        doRongCot[0] = 7;
        doRongCot[1] = 14;
        doRongCot[2] = 26;
        doRongCot[3] = 28;

        for (int i = 0; i < soBai; i++) {
            cotHeader[4 + i] = tenCacBai.get(i);
            doRongCot[4 + i] = 20;
        }
        cotHeader[4 + soBai] = "Số bài đã làm";
        cotHeader[5 + soBai] = "Điểm TB trắc nghiệm";
        doRongCot[4 + soBai] = 15;
        doRongCot[5 + soBai] = 20;

        StringBuilder sheet = new StringBuilder(4096);
        moSheet(sheet, doRongCot);
        ghiPhanTieuDe(sheet, tieuDe, tongCot);
        ghiHangHeader(sheet, 5, cotHeader);

        int dong = 6;
        int soSvCoDiem = 0;
        double tongTbLop = 0.0;
        for (int i = 0; i < danhSach.size(); i++) {
            DongDiemMon sv = danhSach.get(i);
            sheet.append("<row r=\"").append(dong).append("\" ht=\"21\" customHeight=\"1\">");
            ghiOSoNguyen(sheet, 0, dong, i + 1, STYLE_CHU_GIUA);
            ghiOChu(sheet, 1, dong, sv.maSinhVien, STYLE_CHU_GIUA);
            ghiOChu(sheet, 2, dong, sv.hoTen, STYLE_CHU_TRAI);
            ghiOChu(sheet, 3, dong, sv.email, STYLE_CHU_TRAI);
            for (int j = 0; j < soBai; j++) {
                Double d = (sv.diemTheoBai != null && j < sv.diemTheoBai.size()) ? sv.diemTheoBai.get(j) : null;
                if (d != null) {
                    ghiOSoThuc(sheet, 4 + j, dong, d, STYLE_DIEM);
                } else {
                    ghiOChu(sheet, 4 + j, dong, "Chưa làm", STYLE_CHU_GIUA);
                }
            }
            ghiOChu(sheet, 4 + soBai, dong, sv.soBaiDaLam + "/" + soBai, STYLE_CHU_GIUA);
            if (sv.diemTrungBinh != null) {
                ghiOSoThuc(sheet, 5 + soBai, dong, sv.diemTrungBinh, STYLE_DIEM);
                soSvCoDiem++;
                tongTbLop += sv.diemTrungBinh;
            } else {
                ghiOChu(sheet, 5 + soBai, dong, "-", STYLE_CHU_GIUA);
            }
            sheet.append("</row>");
            dong++;
        }

        // Hàng tổng kết lớp
        sheet.append("<row r=\"").append(dong).append("\" ht=\"23\" customHeight=\"1\">");
        ghiOChu(sheet, 0, dong, "", STYLE_TONG_GIUA);
        ghiOChu(sheet, 1, dong, "TỔNG KẾT", STYLE_TONG_CHU);
        ghiOChu(sheet, 2, dong, "Tổng SV: " + danhSach.size(), STYLE_TONG_CHU);
        ghiOChu(sheet, 3, dong, "Có điểm: " + soSvCoDiem + "/" + danhSach.size(), STYLE_TONG_CHU);
        for (int j = 0; j < soBai; j++) {
            ghiOChu(sheet, 4 + j, dong, "", STYLE_TONG_GIUA);
        }
        ghiOChu(sheet, 4 + soBai, dong, "TB chung:", STYLE_TONG_GIUA);
        if (soSvCoDiem > 0) {
            ghiOSoThuc(sheet, 5 + soBai, dong, Math.round((tongTbLop / soSvCoDiem) * 100.0) / 100.0, STYLE_TONG_DIEM);
        } else {
            ghiOChu(sheet, 5 + soBai, dong, "-", STYLE_TONG_GIUA);
        }
        sheet.append("</row>");

        dongSheet(sheet, tongCot);
        dongGoiXlsx(out, "Bang diem mon hoc", sheet.toString());
    }

    /** Tạo tên tệp .xlsx không dấu, an toàn cho hệ thống tệp Android và Windows. */
    public static String taoTenTepAnToan(String goc) {
        String s = anToanChuoi(goc).replace('đ', 'd').replace('Đ', 'D');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        s = s.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (s.isEmpty()) s = "Bang_diem_trac_nghiem";
        if (s.length() > 64) s = s.substring(0, 64).replaceAll("_+$", "");
        return s + ".xlsx";
    }

    private static void moSheet(StringBuilder sb, double[] doRongCot) {
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
          .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
          .append("<cols>");
        for (int i = 0; i < doRongCot.length; i++) {
            int colIdx = i + 1;
            sb.append("<col min=\"").append(colIdx).append("\" max=\"").append(colIdx)
              .append("\" width=\"").append(String.format(Locale.ROOT, "%.1f", doRongCot[i]))
              .append("\" customWidth=\"1\"/>");
        }
        sb.append("</cols><sheetData>");
    }

    private static void ghiPhanTieuDe(StringBuilder sb, ThongTinTieuDe t, int tongCot) {
        sb.append("<row r=\"1\" ht=\"26\" customHeight=\"1\">");
        ghiOChu(sb, 0, 1, t.tieuDeChinh, STYLE_TIEU_DE);
        sb.append("</row>");

        sb.append("<row r=\"2\" ht=\"20\" customHeight=\"1\">");
        String dongMon = "Môn học: " + t.tenHocPhan + (t.maLop.isEmpty() ? "" : " · Mã lớp: " + t.maLop);
        ghiOChu(sb, 0, 2, dongMon, STYLE_MO_TA);
        sb.append("</row>");

        sb.append("<row r=\"3\" ht=\"20\" customHeight=\"1\">");
        String dongPhu = t.tenBaiHoacPhamVi + (t.ngayXuat.isEmpty() ? "" : " · Ngày xuất: " + t.ngayXuat);
        ghiOChu(sb, 0, 3, dongPhu, STYLE_MO_TA);
        sb.append("</row>");

        sb.append("<row r=\"4\" ht=\"10\" customHeight=\"1\"/>");
    }

    private static void ghiHangHeader(StringBuilder sb, int dong, String[] headers) {
        sb.append("<row r=\"").append(dong).append("\" ht=\"28\" customHeight=\"1\">");
        for (int i = 0; i < headers.length; i++) {
            ghiOChu(sb, i, dong, headers[i], STYLE_HEADER);
        }
        sb.append("</row>");
    }

    private static void dongSheet(StringBuilder sb, int tongCot) {
        String cotCuoi = tenCotExcel(Math.max(0, tongCot - 1));
        sb.append("</sheetData>");
        if (tongCot > 1) {
            sb.append("<mergeCells count=\"3\">")
              .append("<mergeCell ref=\"A1:").append(cotCuoi).append("1\"/>")
              .append("<mergeCell ref=\"A2:").append(cotCuoi).append("2\"/>")
              .append("<mergeCell ref=\"A3:").append(cotCuoi).append("3\"/>")
              .append("</mergeCells>");
        }
        sb.append("</worksheet>");
    }

    private static void ghiOChu(StringBuilder sb, int cot, int dong, String giaTri, int style) {
        String sach = locKyTuHopLeXml(anToanChuoi(giaTri));
        String ref = tenCotExcel(cot) + dong;
        sb.append("<c r=\"").append(ref).append("\" s=\"").append(style).append("\" t=\"inlineStr\"><is><t");
        if (!sach.isEmpty() && (Character.isWhitespace(sach.charAt(0))
                || Character.isWhitespace(sach.charAt(sach.length() - 1)))) {
            sb.append(" xml:space=\"preserve\"");
        }
        sb.append('>').append(escapeXml(sach)).append("</t></is></c>");
    }

    private static void ghiOSoNguyen(StringBuilder sb, int cot, int dong, int giaTri, int style) {
        String ref = tenCotExcel(cot) + dong;
        sb.append("<c r=\"").append(ref).append("\" s=\"").append(style).append("\"><v>")
          .append(giaTri).append("</v></c>");
    }

    private static void ghiOSoThuc(StringBuilder sb, int cot, int dong, double giaTri, int style) {
        String ref = tenCotExcel(cot) + dong;
        sb.append("<c r=\"").append(ref).append("\" s=\"").append(style).append("\"><v>")
          .append(String.format(Locale.ROOT, "%.2f", giaTri)).append("</v></c>");
    }

    static String tenCotExcel(int chiSoCot) {
        StringBuilder sb = new StringBuilder();
        int n = chiSoCot;
        do {
            sb.insert(0, (char) ('A' + (n % 26)));
            n = (n / 26) - 1;
        } while (n >= 0);
        return sb.toString();
    }

    private static void dongGoiXlsx(OutputStream out, String tenTrang, String sheetXml) throws IOException {
        String tenTrangSach = locTenTrang(tenTrang);
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            ghiEntry(zip, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                            + "</Types>");

            ghiEntry(zip, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                            + "</Relationships>");

            ghiEntry(zip, "xl/workbook.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                            + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                            + "<sheets><sheet name=\"" + escapeXml(tenTrangSach) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                            + "</workbook>");

            ghiEntry(zip, "xl/_rels/workbook.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                            + "</Relationships>");

            ghiEntry(zip, "xl/styles.xml", taoStylesXml());
            ghiEntry(zip, "xl/worksheets/sheet1.xml", sheetXml);
        }
    }

    private static String taoStylesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<numFmts count=\"1\">"
                + "<numFmt numFmtId=\"164\" formatCode=\"0.00\"/>"
                + "</numFmts>"
                + "<fonts count=\"5\">"
                + "<font><sz val=\"11\"/><color rgb=\"FF1F2937\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"14\"/><color rgb=\"FF4C1D95\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FF4C1D95\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FF1F2937\"/><name val=\"Calibri\"/></font>"
                + "<font><i/><sz val=\"10\"/><color rgb=\"FF4B5563\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"4\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF3E8FF\"/><bgColor indexed=\"64\"/></patternFill></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF8FAFC\"/><bgColor indexed=\"64\"/></patternFill></fill>"
                + "</fills>"
                + "<borders count=\"2\">"
                + "<border><left/><right/><top/><bottom/><diagonal/></border>"
                + "<border>"
                + "<left style=\"thin\"><color rgb=\"FFCBD5E1\"/></left>"
                + "<right style=\"thin\"><color rgb=\"FFCBD5E1\"/></right>"
                + "<top style=\"thin\"><color rgb=\"FFCBD5E1\"/></top>"
                + "<bottom style=\"thin\"><color rgb=\"FFCBD5E1\"/></bottom>"
                + "<diagonal/>"
                + "</border>"
                + "</borders>"
                + "<cellStyleXfs count=\"1\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/>"
                + "</cellStyleXfs>"
                + "<cellXfs count=\"10\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"left\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"left\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"left\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"left\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"164\" fontId=\"3\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
                + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
                + "</cellXfs>"
                + "</styleSheet>";
    }

    private static void ghiEntry(ZipOutputStream zip, String tenEntry, String noiDung) throws IOException {
        zip.putNextEntry(new ZipEntry(tenEntry));
        zip.write(noiDung.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String locTenTrang(String ten) {
        String s = anToanChuoi(ten).replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        if (s.isEmpty()) s = "Bang diem";
        return s.length() > 31 ? s.substring(0, 31) : s;
    }

    private static String locKyTuHopLeXml(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 0x9 || c == 0xA || c == 0xD || (c >= 0x20 && c <= 0xD7FF) || (c >= 0xE000 && c <= 0xFFFD)) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String escapeXml(String s) {
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&apos;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }

    private static String anToanChuoi(String s) {
        return s == null ? "" : s;
    }
}
