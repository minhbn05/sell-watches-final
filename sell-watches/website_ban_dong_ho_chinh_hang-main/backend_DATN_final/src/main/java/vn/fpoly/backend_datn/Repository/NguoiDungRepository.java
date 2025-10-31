package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.NguoiDung;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Integer> {

    @Query("""
        SELECT nd FROM NguoiDung nd 
        WHERE (:keyWord IS NULL OR 
               nd.maNguoiDung LIKE %:keyWord% OR 
               nd.hoTen LIKE %:keyWord% OR 
               nd.email LIKE %:keyWord% OR 
               nd.diaChi LIKE %:keyWord% OR 
               nd.soDienThoai LIKE %:keyWord%)
        AND (:idVaiTro IS NULL OR nd.idVaiTro.idVaiTro = :idVaiTro)
        AND (:trangThai IS NULL OR nd.trangThai = :trangThai)
        """)
    Page<NguoiDung> boLocNguoiDungTongHop(
            @Param("keyWord") String keyWord,
            @Param("idVaiTro") Integer idVaiTro,
            @Param("trangThai") String trangThai,
            Pageable pageable
    );

    @Query("""
        SELECT nd FROM NguoiDung nd 
        WHERE (nd.tenDangNhap = :usernameOrEmail OR nd.email = :usernameOrEmail)
        AND nd.matKhau = :matKhau
    """)
    NguoiDung findByUsernameOrEmailAndMatKhau(@Param("usernameOrEmail") String usernameOrEmail, @Param("matKhau") String matKhau);

    NguoiDung findByEmail(String email);
    NguoiDung findByTenDangNhap(String tenDangNhap);
    NguoiDung findBySoDienThoai(String soDienThoai);
}
