package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Getter
@Setter
@Table(name = "khuyen_mai")
public class KhuyenMai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_khuyen_mai")
    private int idKhuyenMai;
    @Column(name = "ma_khuyen_mai")
    private String maKhuyenMai;
    @Column(name = "ten_khuyen_mai")
    private String tenKhuyenMai;
    @Column(name = "gia_tri_khuyen_mai")
    private Float giaTriKhuyenMai;
    @Column(name = "ngay_bat_dau")
    private LocalDateTime ngayBatDau;
    @Column(name = "ngay_ket_thuc")
    private LocalDateTime ngayKetThuc;
    @Column(name = "dieu_kien_ap_dung")
    private String dieuKienApDung;
    @Column(name = "trang_thai")
    private String trangThai;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
    @Column(name = "so_luong")
    private Integer soLuong;
    @Column(name = "nguoi_su_dung")
    private String nguoiSuDungId;
    @Column(name = "loai_khuyen_mai")
    private String loaiKhuyenMai;
    @Column(name = "phan_loai_khach_hang")
    private String phanLoaiKhachHang;
}
