package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.DanhMuc;

import java.util.Optional;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, Integer> {
    @Query("SELECT dm FROM DanhMuc dm")
    Page<DanhMuc> danhSachDanhMuc(Pageable pageable);

    @Query("SELECT dm FROM DanhMuc dm WHERE (:tenDanhMuc IS NULL OR dm.tenDanhMuc = :tenDanhMuc) " +
            "AND (:trangThai IS NULL OR dm.trangThai = :trangThai)")
    Page<DanhMuc> locDanhMucTong(@Param("tenDanhMuc") String tenDanhMuc, @Param("trangThai") String trangThai, Pageable pageable);

    Optional<DanhMuc> findByTenDanhMuc(String tenDanhMuc);
}
