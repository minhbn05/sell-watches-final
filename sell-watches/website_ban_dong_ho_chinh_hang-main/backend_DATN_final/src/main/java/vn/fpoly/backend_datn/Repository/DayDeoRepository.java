package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.DayDeo;
import java.util.Optional;

@Repository
public interface DayDeoRepository extends JpaRepository<DayDeo, Integer> {
    @Query("SELECT dd FROM DayDeo dd")
    Page<DayDeo> danhSachDayDeo(Pageable pageable);

    @Query("SELECT dd FROM DayDeo dd WHERE (:tenChatLieuDay IS NULL OR dd.tenChatLieuDay = :tenChatLieuDay)" +
            "AND (:mauSacDay IS NULL OR dd.mauSacDay = :mauSacDay) " +
            "AND (:kichThuoc IS NULL OR dd.kichThuoc = :kichThuoc)")
    Page<DayDeo> locDayDeoTongHop(@Param("tenChatLieuDay") String tenChatLieuDay, @Param("mauSacDay") String mauSacDay, @Param("kichThuoc") String kichThuoc, Pageable pageable);

    Optional<DayDeo> findByTenChatLieuDay(String tenChatLieuDay);
}
