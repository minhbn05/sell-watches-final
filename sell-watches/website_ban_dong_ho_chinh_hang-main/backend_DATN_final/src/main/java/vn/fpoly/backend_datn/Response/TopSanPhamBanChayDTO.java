package vn.fpoly.backend_datn.Response;

public class TopSanPhamBanChayDTO {
    private String tenSanPham;
    private Long soLuongBan;

    public TopSanPhamBanChayDTO(String tenSanPham, Long soLuongBan) {
        this.tenSanPham = tenSanPham;
        this.soLuongBan = soLuongBan;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public Long getSoLuongBan() {
        return soLuongBan;
    }

    public void setSoLuongBan(Long soLuongBan) {
        this.soLuongBan = soLuongBan;
    }
} 