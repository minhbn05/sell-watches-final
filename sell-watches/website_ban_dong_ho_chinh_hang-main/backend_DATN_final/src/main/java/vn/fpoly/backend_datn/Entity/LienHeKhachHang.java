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
@Table(name = "lien_he_khach_hang")
public class LienHeKhachHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lien_he_khach_hang")
    private int idLienHeKhachHang;
    @Column(name = "ten_nguoi_gui")
    private String tenNguoiGui;
    @Column(name = "email_nguoi_gui")
    private String emailNguoiGui;
    @Column(name = "so_dien_thoai")
    private String soDienThoai;
    @Column(name = "noi_dung")
    private String noiDung;
    @Column(name = "trang_thai")
    private String trangThai;
    @Column(name = "phan_hoi")
    private String phanHoi;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;

}
