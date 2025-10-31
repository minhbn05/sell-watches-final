package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.AnhDongHo;

import java.util.List;

@Repository
public interface AnhDongHoRepository extends JpaRepository<AnhDongHo, Integer> {
    List<AnhDongHo> findByIdSanPhamChiTiet_IdSanPhamChiTiet(Integer idSanPhamChiTiet);
}