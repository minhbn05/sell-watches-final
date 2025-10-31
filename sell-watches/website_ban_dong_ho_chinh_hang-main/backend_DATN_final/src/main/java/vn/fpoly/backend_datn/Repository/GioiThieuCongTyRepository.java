package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.fpoly.backend_datn.Entity.GioiThieuCongTy;

import java.util.List;

public interface GioiThieuCongTyRepository extends JpaRepository<GioiThieuCongTy, Integer> {

    @Query("SELECT gtct FROM GioiThieuCongTy gtct WHERE (:trangThai IS NULL OR gtct.trangThai = :trangThai)")
    List<GioiThieuCongTy> hienThiContactKhachHang(@Param("trangThai") String trangThai);
}
