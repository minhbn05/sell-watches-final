package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.BoMay;

import java.util.Optional;

@Repository
public interface BoMayRepository extends JpaRepository<BoMay, Integer> {
    @Query("SELECT bm FROM BoMay bm")
    Page<BoMay> danhSachBoMay(Pageable pageable);

    @Query("SELECT bm FROM BoMay bm WHERE (:tenBoMay IS NULL OR bm.tenBoMay = :tenBoMay) " +
            "AND (:xuatXuBoMay IS NULL OR bm.xuatXuBoMay = :xuatXuBoMay)")
    Page<BoMay> locBoMayTongHop(@Param("tenBoMay") String tenBoMay, @Param("xuatXuBoMay") String xuatXuBoMay, Pageable pageable);

    Optional<BoMay> findByTenBoMay(String tenBoMay);
}
