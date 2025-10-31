package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "san_pham")
public class SanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_san_pham")
    private int idSanPham;

    @ManyToOne
    @JoinColumn(name = "id_thuong_hieu")
    private ThuongHieu idThuongHieu;

    @Column(name = "ma_san_pham")
    private String maSanPham;
    @Column(name = "ten_san_pham")
    private String tenSanPham;
    @Column(name = "ngay_san_xuat")
    private LocalDate ngaySanXuat;
    @Column(name = "tinh_nang")
    private String tinhNang;
    @Column(name = "bao_hanh")
    private String baoHanh;
    @Column(name = "be_day_mat_so")
    private String beDayMatSo;
    @Column(name = "chat_lieu_kinh")
    private String chatLieuKinh;
    @Column(name = "hinh_dang")
    private String hinhDang;
    @Column(name = "chat_lieu_than_may")
    private String chatLieuThanMay;
    @Column(name = "duong_kinh_mat_so")
    private String duongKinhMatSo;
    @Column(name = "noi_san_xuat")
    private String noiSanXuat;
    @Column(name = "do_chong_nuoc")
    private String doChongNuoc;
    @Column(name = "trang_thai")
    private String trangThai;
    @Column(name = "anh_san_pham")
    private String anhSanPham;

    @ManyToOne
    @JoinColumn(name = "id_danh_muc")
    private DanhMuc idDanhMuc;

    @ManyToOne
    @JoinColumn(name = "id_bo_may")
    private BoMay idBoMay;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

}
