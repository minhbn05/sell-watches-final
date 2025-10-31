package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.TinTuc;

import java.util.List;

@Repository
public interface TinTucRepository extends JpaRepository<TinTuc,Integer> {
    
    @Query("SELECT t FROM TinTuc t LEFT JOIN FETCH t.nguoiDung ORDER BY t.ngayTao DESC")
    Page<TinTuc> findAllWithNguoiDung(Pageable pageable);
    
    @Query("SELECT t FROM TinTuc t LEFT JOIN FETCH t.nguoiDung WHERE t.trangThai = :trangThai ORDER BY t.ngayDang DESC")
    List<TinTuc> findByTrangThaiWithNguoiDung(@Param("trangThai") String trangThai);
    
    @Query("SELECT t FROM TinTuc t LEFT JOIN FETCH t.nguoiDung WHERE t.trangThai = :trangThai ORDER BY t.ngayDang DESC")
    Page<TinTuc> findByTrangThaiWithNguoiDung(@Param("trangThai") String trangThai, Pageable pageable);
}
