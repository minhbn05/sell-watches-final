package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, Integer> {

    Optional<SanPhamChiTiet> findByMaBienThe(String maBienThe);

    @Query("SELECT spct FROM SanPhamChiTiet spct")
    Page<SanPhamChiTiet> danhSachSanPhamChiTiet(Pageable pageable);

    @Query("SELECT spct FROM SanPhamChiTiet spct WHERE spct.idSanPham.idSanPham = :idSanPham")
    Page<SanPhamChiTiet> findBySanPhamId(Integer idSanPham, Pageable pageable);

    @Query("SELECT MIN(spct.giaKhuyenMai) FROM SanPhamChiTiet spct WHERE spct.idSanPham.idSanPham = :idSanPham")
    BigDecimal findMinGiaKhuyenMaiBySanPhamId(@Param("idSanPham") Integer idSanPham);

    @Query("SELECT MAX(spct.giaKhuyenMai) FROM SanPhamChiTiet spct WHERE spct.idSanPham.idSanPham = :idSanPham")
    BigDecimal findMaxGiaKhuyenMaiBySanPhamId(@Param("idSanPham") Integer idSanPham);

    @Query("SELECT spct FROM SanPhamChiTiet spct WHERE " +
            "(:idSanPham IS NULL OR spct.idSanPham.idSanPham = :idSanPham) AND " +
            "(:giaMin IS NULL OR spct.giaKhuyenMai >= :giaMin) AND " +
            "(:giaMax IS NULL OR spct.giaKhuyenMai <= :giaMax) " +
            "AND (:idMauSac IS NULL OR spct.idMauSac.idMauSac = :idMauSac) " +
            "AND (:idDayDeo IS NULL OR spct.idDayDeo.idDayDeo = :idDayDeo)")
    Page<SanPhamChiTiet> locSanPhamChiTietTheoKhoangGia(
            @Param("idSanPham") Integer idSanPham,
            @Param("giaMin") BigDecimal giaMin,
            @Param("giaMax") BigDecimal giaMax,
            @Param("idMauSac") Integer idMauSac,
            @Param("idDayDeo") Integer idDayDeo,
            Pageable pageable);

    // Đếm số biến thể theo màu sắc và dây đeo để kiểm tra đang sử dụng
    @Query("SELECT spct.idMauSac.idMauSac, COUNT(spct) FROM SanPhamChiTiet spct WHERE spct.idMauSac IS NOT NULL GROUP BY spct.idMauSac.idMauSac")
    List<Object[]> countByMauSac();

    @Query("SELECT spct.idDayDeo.idDayDeo, COUNT(spct) FROM SanPhamChiTiet spct WHERE spct.idDayDeo IS NOT NULL GROUP BY spct.idDayDeo.idDayDeo")
    List<Object[]> countByDayDeo();
}
