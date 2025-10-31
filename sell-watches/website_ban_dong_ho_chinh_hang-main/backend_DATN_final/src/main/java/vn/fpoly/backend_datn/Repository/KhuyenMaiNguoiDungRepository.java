package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.KhuyenMaiNguoiDung;

public interface KhuyenMaiNguoiDungRepository extends JpaRepository<KhuyenMaiNguoiDung, Integer> {
    @Modifying
    @Transactional
    @Query("DELETE FROM KhuyenMaiNguoiDung kmnd WHERE kmnd.khuyenMai.idKhuyenMai = :kmId AND kmnd.nguoiDung.idNguoiDung = :userId")
    void deleteByKhuyenMaiIdAndNguoiDungId(@Param("kmId") Integer kmId, @Param("userId") Integer userId);

    // Thêm phương thức lấy danh sách theo id khuyến mãi
    java.util.List<KhuyenMaiNguoiDung> findByKhuyenMai_IdKhuyenMai(Integer idKhuyenMai);
} 