package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.KhuyenMai;

import java.time.LocalDateTime;

public interface KhuyenMaiRepository extends JpaRepository<KhuyenMai, Integer>, JpaSpecificationExecutor<KhuyenMai> {

    @Query("SELECT km FROM KhuyenMai km")
    Page<KhuyenMai> danhSachKhuyenMai(Pageable pageable);
    @Transactional
    @Modifying
    @Query("UPDATE KhuyenMai k SET k.trangThai = :trangThai WHERE k.idKhuyenMai = :id")
    void updateTrangThaiById(@Param("id") Integer id, @Param("trangThai") String trangThai);

    @Query("SELECT km FROM KhuyenMai km WHERE " +
            "(:tenKhuyenMai IS NULL OR km.tenKhuyenMai LIKE %:tenKhuyenMai%) AND " +
            "(:trangThai IS NULL OR km.trangThai = :trangThai) AND " +
            "( (:nguoiSuDungId IS NULL OR :nguoiSuDungId = '') " +
            "  OR NOT EXISTS (SELECT 1 FROM KhuyenMaiNguoiDung kmnd WHERE kmnd.khuyenMai = km) " +
            "  OR EXISTS (SELECT 1 FROM KhuyenMaiNguoiDung kmnd WHERE kmnd.khuyenMai = km AND kmnd.nguoiDung.idNguoiDung = CAST(:nguoiSuDungId AS int)) )")
    Page<KhuyenMai> boLocKhuyenMai(
            @Param("tenKhuyenMai") String tenKhuyenMai,
            @Param("trangThai") String trangThai,
            @Param("nguoiSuDungId") String nguoiSuDungId,
            Pageable pageable);

}
