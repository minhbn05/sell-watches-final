package vn.fpoly.backend_datn.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class GioHangResponse {
    private Integer idGioHang;
    private Integer idSanPhamChiTiet;
    private String tenSanPham;
    private String hinhAnhMacDinh;
    private String tenThuongHieu;
    private String logo;
    private Double giaKhuyenMai;
    private Integer soLuongMua;
    private String trangThai;
} 