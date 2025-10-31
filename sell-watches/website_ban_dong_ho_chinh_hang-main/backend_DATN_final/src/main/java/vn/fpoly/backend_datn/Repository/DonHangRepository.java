package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.fpoly.backend_datn.Entity.DonHang;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface DonHangRepository extends JpaRepository<DonHang, Long>, JpaSpecificationExecutor<DonHang> {

    @Query("SELECT dh FROM DonHang dh ORDER BY dh.ngayTao DESC")
    Page<DonHang> danhSachDonHang(Pageable pageable);
    @Query("SELECT d FROM DonHang d LEFT JOIN d.nguoiDung nd WHERE " +
            "(:keyword IS NULL OR " +
            "d.maDonHang LIKE %:keyword% OR " +
            "nd.maNguoiDung LIKE %:keyword% OR " +
            "nd.hoTen LIKE %:keyword% OR " +
            "nd.email LIKE %:keyword% OR " +
            "nd.diaChi LIKE %:keyword% OR " +
            "nd.soDienThoai LIKE %:keyword%) AND " +
            "(:trangThaiDonHang IS NULL OR d.trangThaiDonHang = :trangThaiDonHang) AND " +
            "(:phuongThucThanhToan IS NULL OR d.phuongThucThanhToan = :phuongThucThanhToan) AND " +
            "(:trangThaiThanhToan IS NULL OR d.trangThaiThanhToan = :trangThaiThanhToan) AND " +
            "(:hinhThucBanHang IS NULL OR d.hinhThucBanHang = :hinhThucBanHang) " +
            "ORDER BY d.ngayTao DESC")
    Page<DonHang> searchWithFilter(
            @Param("keyword") String keyword,
            @Param("trangThaiDonHang") String trangThaiDonHang,
            @Param("phuongThucThanhToan") String phuongThucThanhToan,
            @Param("trangThaiThanhToan") Integer trangThaiThanhToan,
            @Param("hinhThucBanHang") String hinhThucBanHang,
            Pageable pageable);

    Page<DonHang> findAllByOrderByTongTienDonHangAsc(Pageable pageable);
    Page<DonHang> findAllByOrderByTongTienDonHangDesc(Pageable pageable);

    List<DonHang> findByNguoiDung_IdNguoiDung(Integer idNguoiDung);

    @EntityGraph(attributePaths = "chiTietDonHangList")
    @Override
    java.util.Optional<DonHang> findById(Long id);

    DonHang findByMaDonHang(String maDonHang);

    @Query("SELECT dh FROM DonHang dh " +
           "LEFT JOIN FETCH dh.chiTietDonHangList ctdh " +
           "LEFT JOIN FETCH ctdh.sanPhamChiTiet spct " +
           "LEFT JOIN FETCH spct.idSanPham sp " +
           "WHERE dh.idDonHang = :id")
    DonHang findFullById(@Param("id") Long id);

    List<DonHang> findByTrangThaiDonHang(String trangThaiDonHang);
    
    Long countByTrangThaiDonHang(String trangThaiDonHang);

    List<DonHang> findByKhuyenMai_IdKhuyenMai(Integer idKhuyenMai);

    @Query(value = "SELECT COUNT(*) FROM don_hang WHERE id_nguoi_dung = :userId AND id_khuyen_mai = :kmId AND trang_thai_don_hang <> N'Đã hủy'", nativeQuery = true)
    Integer countByNguoiDungAndKhuyenMaiNative(@Param("userId") Integer userId, @Param("kmId") Integer kmId);

    /**
     * Đếm số đơn hàng của một người dùng (không tính đơn đã hủy)
     * @param nguoiDungId ID của người dùng
     * @param trangThaiDonHang Trạng thái đơn hàng cần loại trừ
     * @return Số lượng đơn hàng
     */
    @Query("SELECT COUNT(d) FROM DonHang d WHERE d.nguoiDung.idNguoiDung = :nguoiDungId AND d.trangThaiDonHang <> :trangThaiDonHang")
    Long countByNguoiDungIdAndTrangThaiDonHangNot(@Param("nguoiDungId") Integer nguoiDungId, @Param("trangThaiDonHang") String trangThaiDonHang);
    @Query(value = "SELECT d.trang_thai_don_hang, COUNT(*) as so_luong " +
            "FROM don_hang d " +
            "WHERE (:year IS NULL OR YEAR(d.ngay_tao) = :year) " +
            "AND (:month IS NULL OR MONTH(d.ngay_tao) = :month) " +
            "AND (:day IS NULL OR DAY(d.ngay_tao) = :day) " +
            "GROUP BY d.trang_thai_don_hang", nativeQuery = true)
    List<Object[]> thongKeTrangThaiDonHang(@Param("year") Integer year, @Param("month") Integer month, @Param("day") Integer day);

    @Query("SELECT dh FROM DonHang dh WHERE dh.khachLe.idKhachLe = :idKhachLe ORDER BY dh.ngayTao DESC")
    List<DonHang> findByKhachLeId(@Param("idKhachLe") Long idKhachLe);

    @Query(value = "SELECT nd.ho_ten AS ten_khach, COUNT(*) AS so_don " +
            "FROM don_hang d " +
            "JOIN nguoi_dung nd ON nd.id_nguoi_dung = d.id_nguoi_dung " +
            "WHERE d.trang_thai_don_hang = N'Hoàn thành' " +
            "AND d.hinh_thuc_ban_hang = N'Online' " +
            "AND (:year IS NULL OR YEAR(d.ngay_tao) = :year) " +
            "AND (:month IS NULL OR MONTH(d.ngay_tao) = :month) " +
            "AND (:day IS NULL OR DAY(d.ngay_tao) = :day) " +
            "GROUP BY nd.ho_ten " +
            "ORDER BY so_don DESC", nativeQuery = true)
    List<Object[]> topKhachHangOnline(@Param("year") Integer year, @Param("month") Integer month, @Param("day") Integer day);
}
