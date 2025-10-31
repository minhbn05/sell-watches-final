package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "bao_hanh")
public class BaoHanh {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bao_hanh")
    private int idBaoHanh;
    
    @Column(name = "ten_khach_hang")
    private String tenKhachHang;
    
    @Column(name = "so_dien_thoai")
    private String soDienThoai;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "dia_chi")
    private String diaChi;
    
    @Column(name = "ngay_mua")
    private LocalDate ngayMua;
    
    @Column(name = "ngay_dang_ky")
    private LocalDateTime ngayDangKy;
    
    @Column(name = "trang_thai")
    private String trangThai;
    
    @Column(name = "noi_dung_phan_hoi")
    private String noiDungPhanHoi;
    
    @Column(name = "so_serial")
    private String soSerial;
    
    @Column(name = "ma_don_hang")
    private String maDonHang;
}
