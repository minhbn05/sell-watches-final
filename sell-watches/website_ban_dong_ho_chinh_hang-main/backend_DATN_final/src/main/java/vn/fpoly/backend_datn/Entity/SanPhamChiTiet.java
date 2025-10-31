package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Getter
@Setter
@Table(name = "san_pham_chi_tiet")
public class SanPhamChiTiet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_san_pham_chi_tiet")
    private int idSanPhamChiTiet;
    @Column(name = "ma_bien_the")
    private String maBienThe;
    @Column(name = "gia_goc")
    private BigDecimal giaGoc;
    @Column(name = "gia_khuyen_mai")
    private BigDecimal giaKhuyenMai;
    @Column(name = "mo_ta_chi_tiet")
    private String moTaChiTiet;
    // Chú thích: Trường này chỉ dùng cho import/export, KHÔNG dùng cho logic bán hàng. Tồn kho động luôn lấy từ số serial 'Còn hàng'.
    @Column(name = "so_luong_ton_kho")
    private Integer soLuongTonKho;
    @Column(name = "hinh_anh_mac_dinh")
    private String hinhAnhMacDinh;
    @Column(name = "trang_thai")
    private String trangThai;

    @ManyToOne
    @JoinColumn(name = "id_san_pham")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private SanPham idSanPham;

    @ManyToOne
    @JoinColumn(name = "id_mau_sac")
    private MauSac idMauSac;

    @ManyToOne
    @JoinColumn(name = "id_day_deo")
    private DayDeo idDayDeo;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
}
