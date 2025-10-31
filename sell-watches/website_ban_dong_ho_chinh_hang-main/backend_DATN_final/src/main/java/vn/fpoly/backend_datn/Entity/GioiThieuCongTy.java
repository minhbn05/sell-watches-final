package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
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
@Table(name = "gioi_thieu_cong_ty")
public class GioiThieuCongTy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_gioi_thieu_cong_ty")
    private int idGioiThieuCongTy;
    @Column(name = "ten_cong_ty")
    private String tenCongTy;
    @Column(name = "dia_chi")
    private String diaChi;
    @Column(name = "so_dien_thoai")
    private String soDienThoai;
    @Column(name = "email")
    private String emailCongTy;
    @Column(name = "website")
    private String websiteCongTy;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
    @Column(name = "trang_thai")
    private String trangThai;
}
