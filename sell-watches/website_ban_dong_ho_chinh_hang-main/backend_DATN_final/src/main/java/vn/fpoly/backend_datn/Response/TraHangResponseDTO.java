package vn.fpoly.backend_datn.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TraHangResponseDTO {
    private Integer idTraHang;
    private String maDonHang;
    private String tenKhachHang;
    private Date ngayTra;
    private String lyDo;
    private String trangThai;
    private BigDecimal soTienHoan;
} 