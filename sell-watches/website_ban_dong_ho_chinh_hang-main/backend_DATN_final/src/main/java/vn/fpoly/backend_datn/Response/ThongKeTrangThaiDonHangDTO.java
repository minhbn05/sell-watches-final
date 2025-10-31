package vn.fpoly.backend_datn.Response;

public class ThongKeTrangThaiDonHangDTO {
    private String trangThai;
    private Long soLuong;

    public ThongKeTrangThaiDonHangDTO(String trangThai, Long soLuong) {
        this.trangThai = trangThai;
        this.soLuong = soLuong;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Long getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Long soLuong) {
        this.soLuong = soLuong;
    }
} 