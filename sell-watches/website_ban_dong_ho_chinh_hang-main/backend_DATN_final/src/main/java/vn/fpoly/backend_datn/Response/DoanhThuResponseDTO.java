package vn.fpoly.backend_datn.Response;

import java.util.List;

public class DoanhThuResponseDTO {
    private long tongDoanhThu;
    private int tongDonHang;
    private List<Long> doanhThuTheoThang;
    private List<Integer> donHangTheoThang;
    private List<String> categories; // Thêm cho frontend vẽ chart động
    private List<Long> doanhThuTheoNgay; // Nếu lọc theo ngày
    private List<Integer> donHangTheoNgay; // Nếu lọc theo ngày
    private List<Long> doanhThuTheoGio; // Nếu lọc theo giờ
    private List<Integer> donHangTheoGio; // Nếu lọc theo giờ

    public DoanhThuResponseDTO() {}

    public DoanhThuResponseDTO(long tongDoanhThu, int tongDonHang, List<Long> doanhThuTheoThang, List<Integer> donHangTheoThang) {
        this.tongDoanhThu = tongDoanhThu;
        this.tongDonHang = tongDonHang;
        this.doanhThuTheoThang = doanhThuTheoThang;
        this.donHangTheoThang = donHangTheoThang;
    }

    public long getTongDoanhThu() { return tongDoanhThu; }
    public void setTongDoanhThu(long tongDoanhThu) { this.tongDoanhThu = tongDoanhThu; }

    public int getTongDonHang() { return tongDonHang; }
    public void setTongDonHang(int tongDonHang) { this.tongDonHang = tongDonHang; }

    public List<Long> getDoanhThuTheoThang() { return doanhThuTheoThang; }
    public void setDoanhThuTheoThang(List<Long> doanhThuTheoThang) { this.doanhThuTheoThang = doanhThuTheoThang; }

    public List<Integer> getDonHangTheoThang() { return donHangTheoThang; }
    public void setDonHangTheoThang(List<Integer> donHangTheoThang) { this.donHangTheoThang = donHangTheoThang; }

    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
    public List<Long> getDoanhThuTheoNgay() { return doanhThuTheoNgay; }
    public void setDoanhThuTheoNgay(List<Long> doanhThuTheoNgay) { this.doanhThuTheoNgay = doanhThuTheoNgay; }
    public List<Integer> getDonHangTheoNgay() { return donHangTheoNgay; }
    public void setDonHangTheoNgay(List<Integer> donHangTheoNgay) { this.donHangTheoNgay = donHangTheoNgay; }
    public List<Long> getDoanhThuTheoGio() { return doanhThuTheoGio; }
    public void setDoanhThuTheoGio(List<Long> doanhThuTheoGio) { this.doanhThuTheoGio = doanhThuTheoGio; }
    public List<Integer> getDonHangTheoGio() { return donHangTheoGio; }
    public void setDonHangTheoGio(List<Integer> donHangTheoGio) { this.donHangTheoGio = donHangTheoGio; }
} 