package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;

import java.util.List;
import java.util.Optional;

/**
 * Repository quản lý thao tác với bảng Serial
 * Chứa các method truy vấn serial theo các tiêu chí khác nhau
 */
@Repository
public interface SerialRepository extends JpaRepository<Serial, Integer> {

    // ==================== QUERY VỚI PHÂN TRANG ====================
    
    /**
     * Lấy danh sách serial theo biến thể sản phẩm (có phân trang)
     * @param idBienThe ID của biến thể sản phẩm
     * @param pageable Thông tin phân trang
     * @return Page chứa danh sách serial
     */
    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe")
    Page<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTiet(@Param("idBienThe") Integer idBienThe, Pageable pageable);

    /**
     * Lấy tất cả serial trong hệ thống (có phân trang)
     * @param pageable Thông tin phân trang
     * @return Page chứa danh sách serial
     */
    @Query("SELECT s FROM Serial s")
    Page<Serial> danhSachSerial(Pageable pageable);

    // ==================== QUERY KHÔNG PHÂN TRANG ====================
    
    /**
     * Lấy tất cả serial theo biến thể sản phẩm (không phân trang)
     * @param idBienThe ID của biến thể sản phẩm
     * @return List chứa tất cả serial của biến thể
     */
    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe")
    List<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTiet(@Param("idBienThe") Integer idBienThe);

    /**
     * Tìm serial theo số serial
     * @param soSerial Số serial cần tìm
     * @return Optional chứa serial nếu tìm thấy
     */
    @Query("SELECT s FROM Serial s WHERE s.soSerial = :soSerial")
    Optional<Serial> findBySoSerial(@Param("soSerial") String soSerial);

    /**
     * Lấy danh sách serial theo biến thể và trạng thái (sắp xếp theo ID tăng dần)
     * @param idSanPhamChiTiet ID của biến thể sản phẩm
     * @param trangThai Trạng thái cần lọc
     * @return List chứa serial theo điều kiện
     */
    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idSanPhamChiTiet AND s.trangThai = :trangThai ORDER BY s.idSerial ASC")
    List<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThaiOrderByIdSerialAsc(@Param("idSanPhamChiTiet") Integer idSanPhamChiTiet, @Param("trangThai") String trangThai);

    /**
     * Lấy danh sách serial theo biến thể và trạng thái
     * @param trangThai Trạng thái cần lọc
     * @return List chứa serial theo điều kiện
     */
    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe AND s.trangThai = :trangThai")
    Page<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(@Param("idBienThe") Integer idBienThe, @Param("trangThai") String trangThai, Pageable pageable);

    /**
     * Lấy danh sách serial theo sản phẩm chi tiết và trạng thái
     * @param sanPhamChiTiet Sản phẩm chi tiết
     * @param trangThai Trạng thái cần lọc
     * @return List chứa serial theo điều kiện
     */
    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet = :sanPhamChiTiet AND s.trangThai = :trangThai")
    List<Serial> findBySanPhamChiTietAndTrangThai(@Param("sanPhamChiTiet") SanPhamChiTiet sanPhamChiTiet, @Param("trangThai") String trangThai);

    /**
     * Lấy danh sách serial theo chi tiết đơn hàng và trạng thái
     * @param idChiTietDonHang ID của chi tiết đơn hàng
     * @param trangThai Trạng thái cần lọc
     * @return List chứa serial theo điều kiện
     */
    @Query("SELECT s FROM Serial s WHERE s.idChiTietDonHang = :idChiTietDonHang AND s.trangThai = :trangThai")
    List<Serial> findByIdChiTietDonHangAndTrangThai(@Param("idChiTietDonHang") Long idChiTietDonHang, @Param("trangThai") String trangThai);

    // ==================== COUNT QUERIES ====================
    
    /**
     * Đếm tổng số serial theo biến thể sản phẩm
     * @param idBienThe ID của biến thể sản phẩm
     * @return Số lượng serial
     */
    @Query("SELECT COUNT(s) FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe")
    Long countByIdSanPhamChiTiet_IdSanPhamChiTiet(@Param("idBienThe") Integer idBienThe);


    @Query("SELECT COUNT(s) FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe AND s.trangThai = :trangThai")
    Long countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(@Param("idBienThe") Integer idBienThe, @Param("trangThai") String trangThai);

    /**
     * Đếm tổng số serial theo SẢN PHẨM cha và trạng thái serial
     */
    @Query("SELECT COUNT(s) FROM Serial s WHERE s.idSanPhamChiTiet.idSanPham.idSanPham = :idSanPham AND s.trangThai = :trangThai")
    Long countBySanPhamIdAndTrangThai(@Param("idSanPham") Integer idSanPham, @Param("trangThai") String trangThai);

    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe AND LOWER(s.soSerial) LIKE LOWER(CONCAT('%', :soSerial, '%')) AND s.trangThai = :trangThai")
    Page<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTietAndSoSerialContainingIgnoreCaseAndTrangThai(@Param("idBienThe") Integer idBienThe, @Param("soSerial") String soSerial, @Param("trangThai") String trangThai, Pageable pageable);

    @Query("SELECT s FROM Serial s WHERE s.idSanPhamChiTiet.idSanPhamChiTiet = :idBienThe AND LOWER(s.soSerial) LIKE LOWER(CONCAT('%', :soSerial, '%'))")
    Page<Serial> findByIdSanPhamChiTiet_IdSanPhamChiTietAndSoSerialContainingIgnoreCase(@Param("idBienThe") Integer idBienThe, @Param("soSerial") String soSerial, Pageable pageable);
} 