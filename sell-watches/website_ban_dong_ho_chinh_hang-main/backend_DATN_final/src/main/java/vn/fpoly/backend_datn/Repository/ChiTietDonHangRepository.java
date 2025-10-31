package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;

import java.util.List;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, Long> {
    @Query(value = "SELECT s.ten_san_pham, SUM(c.so_luong_mua) as total_sold " +
            "FROM chi_tiet_don_hang c " +
            "JOIN san_pham_chi_tiet sct ON c.id_san_pham_chi_tiet = sct.id_san_pham_chi_tiet " +
            "JOIN san_pham s ON sct.id_san_pham = s.id_san_pham " +
            "JOIN don_hang dh ON c.id_don_hang = dh.id_don_hang " +
            "WHERE (:year IS NULL OR YEAR(dh.ngay_tao) = :year) " +
            "AND (:month IS NULL OR MONTH(dh.ngay_tao) = :month) " +
            "AND (:day IS NULL OR DAY(dh.ngay_tao) = :day) " +
            "AND (:status IS NULL OR dh.trang_thai_don_hang = :status) " +
            "GROUP BY s.ten_san_pham " +
            "ORDER BY total_sold DESC", nativeQuery = true)
    List<Object[]> findTopSanPhamBanChay(
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("day") Integer day,
            @Param("status") String status
    );
}
