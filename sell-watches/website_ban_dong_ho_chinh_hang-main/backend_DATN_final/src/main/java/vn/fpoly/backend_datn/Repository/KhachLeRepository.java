package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.KhachLe;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhachLeRepository extends JpaRepository<KhachLe, Long> {

    Optional<KhachLe> findBySoDienThoai(String soDienThoai);

    Optional<KhachLe> findByEmail(String email);

    @Query("SELECT k FROM KhachLe k WHERE k.hoTen LIKE %:ten% OR k.soDienThoai LIKE %:soDienThoai%")
    List<KhachLe> timKiemKhachLe(@Param("ten") String ten, @Param("soDienThoai") String soDienThoai);

    @Query("SELECT k FROM KhachLe k WHERE " +
           "(:ten IS NULL OR :ten = '' OR k.hoTen LIKE %:ten%) OR " +
           "(:soDienThoai IS NULL OR :soDienThoai = '' OR k.soDienThoai LIKE %:soDienThoai%)")
    Page<KhachLe> timKiemKhachLePhanTrang(@Param("ten") String ten, @Param("soDienThoai") String soDienThoai, Pageable pageable);

    @Query("SELECT k FROM KhachLe k ORDER BY k.ngayMuaGanNhat DESC")
    List<KhachLe> findAllOrderByNgayMuaGanNhatDesc();

    @Query("SELECT k FROM KhachLe k ORDER BY k.tongSoLanMua DESC")
    List<KhachLe> findAllOrderByTongSoLanMuaDesc();
} 