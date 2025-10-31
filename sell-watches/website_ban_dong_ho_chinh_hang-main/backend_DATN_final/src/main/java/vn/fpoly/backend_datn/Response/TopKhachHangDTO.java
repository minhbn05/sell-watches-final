package vn.fpoly.backend_datn.Response;

public class TopKhachHangDTO {
    private String tenKhachHang;
    private Long soDonHang;

    public TopKhachHangDTO(String tenKhachHang, Long soDonHang) {
        this.tenKhachHang = tenKhachHang;
        this.soDonHang = soDonHang;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public Long getSoDonHang() {
        return soDonHang;
    }

    public void setSoDonHang(Long soDonHang) {
        this.soDonHang = soDonHang;
    }
}


















