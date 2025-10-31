package vn.fpoly.backend_datn.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietSanPhamResponse {
    private SanPham sanPham;
    private List<SanPhamChiTiet> listSanPhamChiTiet;
} 