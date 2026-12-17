package com.example.quanlybaitapsinhvien;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Kiểm tra cấu trúc chuẩn .xlsx, định dạng XML và nội dung bảng điểm xuất ra. */
public class XuatExcelDiemTest {

    @Test
    public void xuatDiemBaiTracNghiem_taoFileXlsxHopLeVaDayDuThongTin() throws Exception {
        XuatExcelDiem.ThongTinTieuDe tieuDe = new XuatExcelDiem.ThongTinTieuDe(
                "BẢNG ĐIỂM BÀI TẬP TRẮC NGHIỆM",
                "Lập trình Thiết bị Di động & Android",
                "INT1412_01",
                "Bài kiểm tra <15 phút> \"Chương 1\"",
                "17/12/2026 13:20");

        List<XuatExcelDiem.DongDiemBai> ds = Arrays.asList(
                new XuatExcelDiem.DongDiemBai("SV001", "Lê Minh Cường", "sv.le@gmail.com",
                        "Đã hoàn thành", 1, 3, 10.0, 10.0, "16/12/2026 12:00"),
                new XuatExcelDiem.DongDiemBai("SV003", "Hoàng Anh Tuấn", "sv.hoang@gmail.com",
                        "Đã hoàn thành", 2, 3, 8.0, 8.5, "17/12/2026 08:30"),
                new XuatExcelDiem.DongDiemBai("SV002", "Phạm Quốc Dung", "sv.pham@gmail.com",
                        "Chưa làm", 0, 3, null, null, "")
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XuatExcelDiem.ghiBangDiemBaiTracNghiem(out, tieuDe, ds);

        Map<String, String> entries = docTatCaEntryXlsx(out.toByteArray());
        kiemTraEntryBatBuocVaXmlHopLe(entries);

        String sheet = entries.get("xl/worksheets/sheet1.xml");
        assertNotNull(sheet);
        assertTrue(sheet.contains("Lê Minh Cường"));
        assertTrue(sheet.contains("Lập trình Thiết bị Di động &amp; Android"));
        assertTrue(sheet.contains("Bài kiểm tra &lt;15 phút&gt; &quot;Chương 1&quot;"));
        assertTrue(sheet.contains("<v>10.00</v>"));
        assertTrue(sheet.contains("<v>8.00</v>"));
        assertTrue(sheet.contains("<v>8.50</v>"));
        // Điểm trung bình của 2 SV đã làm: (10.0 + 8.0) / 2 = 9.00
        assertTrue(sheet.contains("<v>9.00</v>"));
        assertTrue(sheet.contains("Đã làm: 2/3"));
    }

    @Test
    public void xuatDiemMonHoc_taoBangTongHopNhieuBaiTracNghiemHopLe() throws Exception {
        XuatExcelDiem.ThongTinTieuDe tieuDe = new XuatExcelDiem.ThongTinTieuDe(
                "BẢNG TỔNG HỢP ĐIỂM TRẮC NGHIỆM MÔN HỌC",
                "Lập trình Thiết bị Di động",
                "INT1412_01",
                "Tổng hợp 2 bài trắc nghiệm",
                "17/12/2026 13:20");

        List<String> tenBai = Arrays.asList("Kiểm tra 15p #1", "Kiểm tra 15p #2");
        List<XuatExcelDiem.DongDiemMon> ds = Arrays.asList(
                new XuatExcelDiem.DongDiemMon("SV001", "Lê Minh Cường", "sv.le@gmail.com",
                        Arrays.asList(10.0, 9.0), 2, 9.5),
                new XuatExcelDiem.DongDiemMon("SV003", "Hoàng Anh Tuấn", "sv.hoang@gmail.com",
                        Arrays.asList(8.0, null), 1, 8.0)
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XuatExcelDiem.ghiBangDiemMonTracNghiem(out, tieuDe, tenBai, ds);

        Map<String, String> entries = docTatCaEntryXlsx(out.toByteArray());
        kiemTraEntryBatBuocVaXmlHopLe(entries);

        String sheet = entries.get("xl/worksheets/sheet1.xml");
        assertNotNull(sheet);
        assertTrue(sheet.contains("Kiểm tra 15p #1"));
        assertTrue(sheet.contains("Kiểm tra 15p #2"));
        assertTrue(sheet.contains("Chưa làm"));
        assertTrue(sheet.contains("<v>9.50</v>"));
        // TB chung lớp: (9.5 + 8.0) / 2 = 8.75
        assertTrue(sheet.contains("<v>8.75</v>"));
    }

    @Test
    public void taoTenTepAnToan_vaTenCotExcel_hoatDongDung() {
        assertEquals("Diem_INT1412_01_Bai_kiem_tra_15_phut.xlsx",
                XuatExcelDiem.taoTenTepAnToan("Điểm INT1412_01: Bài kiểm tra 15 phút!"));
        assertEquals("Bang_diem_trac_nghiem.xlsx", XuatExcelDiem.taoTenTepAnToan("   "));
        assertEquals("A", XuatExcelDiem.tenCotExcel(0));
        assertEquals("Z", XuatExcelDiem.tenCotExcel(25));
        assertEquals("AA", XuatExcelDiem.tenCotExcel(26));
        assertEquals("AB", XuatExcelDiem.tenCotExcel(27));
    }

    private Map<String, String> docTatCaEntryXlsx(byte[] data) throws Exception {
        Map<String, String> ketQua = new HashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry entry;
            byte[] buf = new byte[4096];
            while ((entry = zis.getNextEntry()) != null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                int len;
                while ((len = zis.read(buf)) > 0) bos.write(buf, 0, len);
                ketQua.put(entry.getName(), bos.toString(StandardCharsets.UTF_8.name()));
                zis.closeEntry();
            }
        }
        return ketQua;
    }

    private void kiemTraEntryBatBuocVaXmlHopLe(Map<String, String> entries) throws Exception {
        List<String> batBuoc = Arrays.asList(
                "[Content_Types].xml",
                "_rels/.rels",
                "xl/workbook.xml",
                "xl/_rels/workbook.xml.rels",
                "xl/styles.xml",
                "xl/worksheets/sheet1.xml"
        );
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        for (String ten : batBuoc) {
            assertTrue("Thiếu entry chuẩn OOXML: " + ten, entries.containsKey(ten));
            String xml = entries.get(ten);
            assertNotNull(xml);
            factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        }
        assertEquals(Collections.singleton(6).iterator().next().intValue(), entries.size());
    }
}
