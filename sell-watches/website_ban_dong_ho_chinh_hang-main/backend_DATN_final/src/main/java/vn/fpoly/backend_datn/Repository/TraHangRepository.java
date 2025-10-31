package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.TraHang;

import java.util.List;

@Repository
public interface TraHangRepository extends JpaRepository<TraHang, Integer> {
    List<TraHang> findByNguoiDungIdNguoiDung(Integer idNguoiDung);
    List<TraHang> findByDonHangIdDonHang(Long idDonHang);
    List<TraHang> findByTrangThai(String trangThai);
    Page<TraHang> findAll(Pageable pageable);
    List<TraHang> findByDonHang_MaDonHang(String maDonHang);
}
