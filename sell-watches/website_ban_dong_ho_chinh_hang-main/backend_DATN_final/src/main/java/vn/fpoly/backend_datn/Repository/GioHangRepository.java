package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.GioHang;

import java.util.List;
import java.util.Optional;

@Repository
public interface GioHangRepository extends JpaRepository<GioHang, Integer> {
    
    @Query("SELECT gh FROM GioHang gh WHERE gh.idNguoiDung.idNguoiDung = :idNguoiDung AND gh.trangThai = 'ACTIVE'")
    List<GioHang> findByNguoiDungId(@Param("idNguoiDung") Integer idNguoiDung);
    
    @Query("SELECT gh FROM GioHang gh WHERE gh.idNguoiDung.idNguoiDung = :idNguoiDung AND gh.idSanPhamChiTiet.idSanPhamChiTiet = :idSanPhamChiTiet AND gh.trangThai = 'ACTIVE'")
    Optional<GioHang> findByNguoiDungAndSanPhamChiTiet(@Param("idNguoiDung") Integer idNguoiDung, @Param("idSanPhamChiTiet") Integer idSanPhamChiTiet);
    
    @Query("SELECT COUNT(gh) FROM GioHang gh WHERE gh.idNguoiDung.idNguoiDung = :idNguoiDung AND gh.trangThai = 'ACTIVE'")
    Long countByNguoiDungId(@Param("idNguoiDung") Integer idNguoiDung);

    //Thanh toán
    @Query("SELECT gh FROM GioHang gh WHERE gh.idGioHang IN :ids AND gh.trangThai = 'ACTIVE'")
    List<GioHang> findByIdGioHangIn(@Param("ids") List<Integer> ids);
}
