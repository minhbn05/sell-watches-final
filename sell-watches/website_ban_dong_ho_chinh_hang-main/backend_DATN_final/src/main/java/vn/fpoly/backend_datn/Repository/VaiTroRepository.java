package vn.fpoly.backend_datn.Repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.VaiTro;

import java.util.List;

@Repository
public interface VaiTroRepository extends JpaRepository<VaiTro,Integer> {
    @Query("SELECT vt FROM VaiTro vt")
    Page<VaiTro> danhSachVaiTro(Pageable pageable);

    //    Tìm kiếm theo tên (search)
    @Query("SELECT vt FROM VaiTro vt WHERE vt.tenVaiTro LIKE %:keyword% ")
    List<VaiTro> timKiemTheoNhieuTruong(@Param("keyword") String keyword);

    // Lọc theo xuat xu (filter), giả sử có thuộc tính xuat xu
    @Query("SELECT vt FROM VaiTro vt WHERE vt.tenVaiTro = :tenVaiTro")
    List<VaiTro> locTheoTenVaiTro(@Param("tenVaiTro") String tenVaiTro);
}
