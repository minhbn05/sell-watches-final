package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.BaoHanh;

import java.util.List;

@Repository
public interface BaoHanhRepository extends JpaRepository<BaoHanh, Integer> {

    @Query("SELECT b FROM BaoHanh b WHERE " +
           "(:tenKhachHang IS NULL OR :tenKhachHang = '' OR b.tenKhachHang LIKE %:tenKhachHang%) OR " +
           "(:soDienThoai IS NULL OR :soDienThoai = '' OR b.soDienThoai LIKE %:soDienThoai%) OR " +
           "(:soSerial IS NULL OR :soSerial = '' OR b.soSerial LIKE %:soSerial%) OR " +
           "(:maDonHang IS NULL OR :maDonHang = '' OR b.maDonHang LIKE %:maDonHang%)")
    List<BaoHanh> timKiemBaoHanh(@Param("tenKhachHang") String tenKhachHang, 
                                   @Param("soDienThoai") String soDienThoai,
                                   @Param("soSerial") String soSerial,
                                   @Param("maDonHang") String maDonHang);

    @Query("SELECT b FROM BaoHanh b WHERE " +
           "(:tenKhachHang IS NULL OR :tenKhachHang = '' OR b.tenKhachHang LIKE %:tenKhachHang%) OR " +
           "(:soDienThoai IS NULL OR :soDienThoai = '' OR b.soDienThoai LIKE %:soDienThoai%) OR " +
           "(:soSerial IS NULL OR :soSerial = '' OR b.soSerial LIKE %:soSerial%) OR " +
           "(:maDonHang IS NULL OR :maDonHang = '' OR b.maDonHang LIKE %:maDonHang%)")
    Page<BaoHanh> timKiemBaoHanhPhanTrang(@Param("tenKhachHang") String tenKhachHang, 
                                            @Param("soDienThoai") String soDienThoai,
                                            @Param("soSerial") String soSerial,
                                            @Param("maDonHang") String maDonHang,
                                            Pageable pageable);

    @Query("SELECT b FROM BaoHanh b WHERE " +
           "((:tenKhachHang IS NULL OR :tenKhachHang = '' OR b.tenKhachHang LIKE %:tenKhachHang%) OR " +
           "(:soDienThoai IS NULL OR :soDienThoai = '' OR b.soDienThoai LIKE %:soDienThoai%) OR " +
           "(:soSerial IS NULL OR :soSerial = '' OR b.soSerial LIKE %:soSerial%) OR " +
           "(:maDonHang IS NULL OR :maDonHang = '' OR b.maDonHang LIKE %:maDonHang%)) AND " +
           "(:trangThai IS NULL OR :trangThai = '' OR b.trangThai = :trangThai)")
    Page<BaoHanh> timKiemVaLocBaoHanh(@Param("tenKhachHang") String tenKhachHang, 
                                        @Param("soDienThoai") String soDienThoai,
                                        @Param("soSerial") String soSerial,
                                        @Param("maDonHang") String maDonHang,
                                        @Param("trangThai") String trangThai,
                                        Pageable pageable);

    List<BaoHanh> findByTrangThai(String trangThai);
    
    Page<BaoHanh> findByTrangThai(String trangThai, Pageable pageable);
}














