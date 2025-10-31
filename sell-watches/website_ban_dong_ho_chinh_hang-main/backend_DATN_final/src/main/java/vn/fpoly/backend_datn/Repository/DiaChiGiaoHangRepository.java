package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.DiaChiGiaoHang;

import java.util.List;

public interface DiaChiGiaoHangRepository extends JpaRepository<DiaChiGiaoHang, Integer> {
    List<DiaChiGiaoHang> findByIdNguoiDung_IdNguoiDung(Integer idNguoiDung);

    @Transactional
    @Modifying
    @Query("UPDATE DiaChiGiaoHang d SET d.isDefault = false WHERE d.idNguoiDung.idNguoiDung = :userId")
    void updateAllIsDefaultFalse(Integer userId);

    @Transactional
    @Modifying
    @Query("UPDATE DiaChiGiaoHang d SET d.isDefault = true WHERE d.idDiaChiGiaoHang = :addressId")
    void updateIsDefaultTrue(Integer addressId);
} 