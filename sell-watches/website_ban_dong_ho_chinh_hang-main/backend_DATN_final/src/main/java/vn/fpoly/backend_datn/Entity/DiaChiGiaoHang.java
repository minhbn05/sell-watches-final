package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "dia_chi_giao_hang")
public class DiaChiGiaoHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dia_chi_giao_hang")
    private int idDiaChiGiaoHang;

    @ManyToOne
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung idNguoiDung;

    @Column(name = "dia_chi_chi_tiet")
    private String diaChiChiTiet;
    @Column(name = "tinh_thanh")
    private String tinhThanh;
    @Column(name = "quan_huyen")
    private String quanHuyen;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
    @Column(name = "is_default")
    private Boolean isDefault = false;
}
