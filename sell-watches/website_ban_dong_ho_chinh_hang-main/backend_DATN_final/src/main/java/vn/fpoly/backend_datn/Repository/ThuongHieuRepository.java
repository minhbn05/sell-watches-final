package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.ThuongHieu;

import java.util.List;

@Repository
public interface ThuongHieuRepository extends JpaRepository<ThuongHieu, Integer> {
    @Query("SELECT th FROM ThuongHieu th")
    Page<ThuongHieu> danhSachThuongHieu(Pageable pageable);

    @Query("SELECT th FROM ThuongHieu th WHERE th.moTa = :moTa")
    Page<ThuongHieu> danhSachThuongHieuTheoLoai(@Param("moTa") String moTa, Pageable pageable);

    // Tìm thương hiệu theo tên
    ThuongHieu findByTenThuongHieu(String tenThuongHieu);

    @Query("SELECT th FROM ThuongHieu th WHERE (:tenThuongHieu IS NULL OR th.tenThuongHieu = :tenThuongHieu)" +
            "AND (:xuatXu IS NULL OR th.xuatXu = :xuatXu)")
    Page<ThuongHieu> locThuongHieuTongHop(@Param("tenThuongHieu") String tenThuongHieu, @Param("xuatXu") String xuatXu, Pageable pageable);
}
