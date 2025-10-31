package vn.fpoly.backend_datn.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fpoly.backend_datn.Entity.SanPham;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SanPhamVoiKhoangGiaResponse {
    private SanPham sanPham;
    private BigDecimal giaMin;
    private BigDecimal giaMax;
} 