package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Response.DanhMucUsageDTO;
import vn.fpoly.backend_datn.Response.GenericUsageDTO;

import java.util.List;
import java.util.Optional;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, Integer> {
    Optional<SanPham> findByMaSanPham(String maSanPham);

    Optional<SanPham> findByTenSanPham(String tenSanPham);

    boolean existsByTenSanPham(String tenSanPham);

    // Kiểm tra trùng tên sản phẩm nhưng loại trừ một sản phẩm cụ thể (dùng cho cập nhật)
    boolean existsByTenSanPhamAndIdSanPhamNot(String tenSanPham, Integer idSanPham);

    java.util.List<SanPham> findAllByTenSanPham(String tenSanPham);

    @Query("SELECT sp FROM SanPham sp")
    Page<SanPham> danhSachSanPham(Pageable pageable);

    @Query("SELECT sp FROM SanPham sp WHERE (:trangThai IS NULL OR sp.trangThai = :trangThai)")
    Page<SanPham> danhSachSanPhamTheoTrangThai(@Param("trangThai") String trangThai, Pageable pageable);

    @Query("SELECT sp FROM SanPham sp WHERE " +
            "(:idDanhMuc IS NULL OR sp.idDanhMuc.idDanhMuc = :idDanhMuc) AND " +
            "(:idBoMay IS NULL OR sp.idBoMay.idBoMay = :idBoMay) AND " +
            "(:idThuongHieu IS NULL OR sp.idThuongHieu.idThuongHieu = :idThuongHieu) AND " +
            "(:trangThai IS NULL OR sp.trangThai = :trangThai)")
    Page<SanPham> locSanPhamTongHop(
            @Param("idDanhMuc") Integer idDanhMuc,
            @Param("idBoMay") Integer idBoMay,
            @Param("idThuongHieu") Integer idThuongHieu,
            @Param("trangThai") String trangThai,
            Pageable pageable);

    @Query("SELECT sp FROM SanPham sp WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR " +
            "LOWER(sp.maSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.noiSanXuat) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.tinhNang) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.chatLieuKinh) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.hinhDang) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.beDayMatSo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.duongKinhMatSo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.doChongNuoc) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(sp.chatLieuThanMay) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<SanPham> timKiemSanPham(@Param("keyword") String keyword, Pageable pageable);

//Bên khách hàng
    @Query("""
    SELECT DISTINCT sp FROM SanPham sp
    LEFT JOIN SanPhamChiTiet spct ON spct.idSanPham.idSanPham = sp.idSanPham
    WHERE sp.trangThai = :trangThai
      AND (:idThuongHieu IS NULL OR sp.idThuongHieu.idThuongHieu = :idThuongHieu)
      AND (:idDanhMuc IS NULL OR sp.idDanhMuc.idDanhMuc = :idDanhMuc)
      AND (:idBoMay IS NULL OR sp.idBoMay.idBoMay = :idBoMay)
      AND (:chatLieuKinh IS NULL OR sp.chatLieuKinh = :chatLieuKinh)
      AND (:chatLieuThanMay IS NULL OR sp.chatLieuThanMay = :chatLieuThanMay)
      AND (:noiSanXuat IS NULL OR sp.noiSanXuat = :noiSanXuat)
      AND (:hinhDang IS NULL OR sp.hinhDang = :hinhDang)
      AND (:duongKinhMatSo IS NULL OR sp.duongKinhMatSo = :duongKinhMatSo)
      AND (:idDayDeo IS NULL OR spct.idDayDeo.idDayDeo = :idDayDeo)
    """)
    Page<SanPham> locSanPhamBenKhachHangTongHop(
            @Param("trangThai") String trangThai,
            @Param("idThuongHieu") Integer idThuongHieu,
            @Param("idDanhMuc") Integer idDanhMuc,
            @Param("idBoMay") Integer idBoMay,
            @Param("chatLieuKinh") String chatLieuKinh,
            @Param("chatLieuThanMay") String chatLieuThanMay,
            @Param("noiSanXuat") String noiSanXuat,
            @Param("hinhDang") String hinhDang,
            @Param("duongKinhMatSo") String duongKinhMatSo,
            @Param("idDayDeo") Integer idDayDeo,
            Pageable pageable);

    // Kiểm tra tên sản phẩm có tồn tại không (không phân biệt hoa thường)
    boolean existsByTenSanPhamIgnoreCase(String tenSanPham);

    // Đếm số sản phẩm theo danh mục để kiểm tra danh mục đang được sử dụng
    @Query("SELECT new vn.fpoly.backend_datn.Response.DanhMucUsageDTO(sp.idDanhMuc.idDanhMuc, COUNT(sp)) " +
           "FROM SanPham sp WHERE sp.idDanhMuc IS NOT NULL GROUP BY sp.idDanhMuc.idDanhMuc")
    List<DanhMucUsageDTO> countSanPhamByDanhMuc();

    @Query("SELECT new vn.fpoly.backend_datn.Response.GenericUsageDTO(sp.idThuongHieu.idThuongHieu, COUNT(sp)) " +
           "FROM SanPham sp WHERE sp.idThuongHieu IS NOT NULL GROUP BY sp.idThuongHieu.idThuongHieu")
    List<GenericUsageDTO> countSanPhamByThuongHieu();

    @Query("SELECT new vn.fpoly.backend_datn.Response.GenericUsageDTO(sp.idBoMay.idBoMay, COUNT(sp)) " +
           "FROM SanPham sp WHERE sp.idBoMay IS NOT NULL GROUP BY sp.idBoMay.idBoMay")
    List<GenericUsageDTO> countSanPhamByBoMay();
}
