package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import vn.fpoly.backend_datn.Entity.DanhGiaSanPham;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Response.DanhGiaSanPhamResponseDTO;

import java.util.List;
import java.util.Optional;

public interface DanhGiaSanPhamRepository extends JpaRepository<DanhGiaSanPham, Integer> {
    List<DanhGiaSanPham> findBySanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet);
    List<DanhGiaSanPham> findByTrangThaiPheDuyet(String trangThaiPheDuyet);
    Optional<DanhGiaSanPham> findByChiTietDonHang(ChiTietDonHang chiTietDonHang);

    @Query(value = "SELECT d.id_danh_gia, s.ten_san_pham, n.ho_ten, d.so_sao, d.noi_dung, d.trang_thai_phe_duyet, c.so_luong_mua, c.tong_tien_mot_san_pham, d.ngay_tao, c.gia_ban_thoi_diem, ms.ten_mau_sac " +
           "FROM danh_gia_san_pham d " +
           "JOIN nguoi_dung n ON d.id_nguoi_dung = n.id_nguoi_dung " +
           "JOIN san_pham_chi_tiet sct ON d.id_san_pham_chi_tiet = sct.id_san_pham_chi_tiet " +
           "JOIN san_pham s ON sct.id_san_pham = s.id_san_pham " +
           "LEFT JOIN mau_sac ms ON sct.id_mau_sac = ms.id_mau_sac " +
           "JOIN chi_tiet_don_hang c ON d.id_chi_tiet_don_hang = c.id_chi_tiet_don_hang " +
           "WHERE d.id_san_pham_chi_tiet = :idSanPhamChiTiet AND d.trang_thai_phe_duyet = N'Đã duyệt'",
           nativeQuery = true)
    List<Object[]> getAllDanhGiaSanPhamResponseByIdSanPhamChiTietNative(@Param("idSanPhamChiTiet") Integer idSanPhamChiTiet);

    @Query("SELECT d FROM DanhGiaSanPham d " +
           "JOIN d.sanPhamChiTiet spct " +
           "JOIN spct.idSanPham sp " +
           "JOIN d.nguoiDung nd " +
           "WHERE (:tenSanPham IS NULL OR LOWER(sp.tenSanPham) LIKE LOWER(CONCAT('%', :tenSanPham, '%'))) " +
           "AND (:tenKhachHang IS NULL OR LOWER(nd.hoTen) LIKE LOWER(CONCAT('%', :tenKhachHang, '%')))")
    List<DanhGiaSanPham> searchByTenSanPhamOrTenKhachHang(@Param("tenSanPham") String tenSanPham, @Param("tenKhachHang") String tenKhachHang);

    @Query("SELECT d FROM DanhGiaSanPham d " +
           "JOIN d.sanPhamChiTiet spct " +
           "JOIN spct.idSanPham sp " +
           "JOIN d.nguoiDung nd " +
           "WHERE (:tenSanPham IS NULL OR LOWER(sp.tenSanPham) LIKE LOWER(CONCAT('%', :tenSanPham, '%'))) " +
           "AND (:tenKhachHang IS NULL OR LOWER(nd.hoTen) LIKE LOWER(CONCAT('%', :tenKhachHang, '%')))")
    Page<DanhGiaSanPham> searchByTenSanPhamOrTenKhachHang(@Param("tenSanPham") String tenSanPham, @Param("tenKhachHang") String tenKhachHang, Pageable pageable);


    @Query("SELECT d FROM DanhGiaSanPham d " +
           "JOIN d.sanPhamChiTiet spct " +
           "JOIN spct.idSanPham sp " +
           "JOIN d.nguoiDung nd " +
           "WHERE (:tenSanPham IS NULL OR LOWER(sp.tenSanPham) LIKE LOWER(CONCAT('%', :tenSanPham, '%'))) " +
           "AND (:tenKhachHang IS NULL OR LOWER(nd.hoTen) LIKE LOWER(CONCAT('%', :tenKhachHang, '%'))) " +
           "AND (:trangThai IS NULL OR LOWER(d.trangThaiPheDuyet) = LOWER(:trangThai)) " +
           "AND (:soSao IS NULL OR d.soSao = :soSao)")
    Page<DanhGiaSanPham> searchByFilter(@Param("tenSanPham") String tenSanPham,
                                        @Param("tenKhachHang") String tenKhachHang,
                                        @Param("trangThai") String trangThai,
                                        @Param("soSao") Integer soSao,
                                        Pageable pageable);
}
