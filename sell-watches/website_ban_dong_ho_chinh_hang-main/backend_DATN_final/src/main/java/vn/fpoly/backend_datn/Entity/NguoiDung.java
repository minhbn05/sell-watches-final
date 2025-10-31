package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Getter
@Setter
@Table(name = "nguoi_dung")
public class NguoiDung {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nguoi_dung")
    private int idNguoiDung;
    @Column(name = "ma_nguoi_dung")
    private String maNguoiDung;
    @Column(name = "ten_dang_nhap")
    private String tenDangNhap;
    @Column(name = "ho_ten")
    private String hoTen;
    @Column(name = "mat_khau")
    private String matKhau;
    @Column(name = "email")
    private String email;
    @Column(name = "so_dien_thoai")
    private String soDienThoai;
    @Column(name = "gioi_tinh")
    private Boolean gioiTinh;
    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;
    @Column(name = "avatar")
    private String avatar;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

    @ManyToOne
    @JoinColumn(name = "id_vai_tro")
    private VaiTro idVaiTro;

    @Column(name = "dia_chi")
    private String diaChi;

    @Column(name = "phan_loai")
    private String phanLoai;
    @Column(name = "trang_thai")
    private String trangThai;

}
