package vn.fpoly.backend_datn.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "don_hang")
public class DonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_don_hang")
    private Long idDonHang;

    @Column(name = "ma_don_hang", nullable = false)
    private String maDonHang;

    @ManyToOne
    @JoinColumn(name = "id_khuyen_mai")
    private KhuyenMai khuyenMai;

    @Column(name = "tong_tien_don_hang", nullable = false)
    private BigDecimal tongTienDonHang;

    @Column(name = "tong_tien_thuc_te", nullable = false)
    private BigDecimal tongTienThucTe;

    @Column(name = "hinh_thuc_ban_hang", nullable = false)
    private String hinhThucBanHang;

    @Column(name = "phuong_thuc_thanh_toan", nullable = false)
    private String phuongThucThanhToan;

    @Column(name = "trang_thai_don_hang", nullable = false)
    private String trangThaiDonHang;

    @Column(name = "trang_thai_thanh_toan", nullable = false)
    private int trangThaiThanhToan;
    @Column(name = "ly_do_huy")
    private String lyDoHuy;


    @ManyToOne
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung nguoiDung; // Nhân viên bán hàng

    @ManyToOne
    @JoinColumn(name = "id_khach_le")
    private KhachLe khachLe; // Khách lẻ mua hàng

    @Column(name = "ho_ten_nguoi_nhan")
    private String hoTenNguoiNhan;

    @Column(name = "dia_chi_nhan_hang")
    private String diaChiNhanHang;
    @Column(name = "van_chuyen")
    private String vanChuyen;
    @Column(name = "so_dien_thoai_nguoi_nhan", nullable = false)
    private String soDienThoaiNguoiNhan;

    @Column(name = "email_nguoi_nhan", nullable = false)
    private String emailNguoiNhan;

    @Column(name = "thoi_gian_xac_nhan")
    private LocalDateTime thoiGianXacNhan;

    @Column(name = "thoi_gian_dang_giao")
    private LocalDateTime thoiGianDangGiao;

    @Column(name = "thoi_gian_hoan_thanh")
    private LocalDateTime thoiGianHoanThanh;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao;

    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

    @JsonManagedReference
    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ChiTietDonHang> chiTietDonHangList;
}
