package vn.fpoly.backend_datn.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "chi_tiet_don_hang")
public class ChiTietDonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chi_tiet_don_hang")
    private Long idChiTietDonHang;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_don_hang", nullable = false)
    private DonHang donHang;

    @Column(name = "id_san_pham_chi_tiet", nullable = false)
    private Integer idSanPhamChiTiet;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_san_pham_chi_tiet", referencedColumnName = "id_san_pham_chi_tiet", insertable = false, updatable = false)
    private SanPhamChiTiet sanPhamChiTiet;

    @Column(name = "so_luong_mua", nullable = false)
    private Integer soLuongMua;

    @Column(name = "gia_ban_thoi_diem", nullable = false)
    private BigDecimal giaBanThoiDiem;

    @Column(name = "tong_tien_mot_san_pham", nullable = false)
    private BigDecimal tongTienMotSanPham;

    @Transient
    private List<String> serials;
}
