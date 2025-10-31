package vn.fpoly.backend_datn.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.MauSac;

import java.util.Optional;

@Repository
public interface MauSacRepository extends JpaRepository<MauSac, Integer> {
    @Query("SELECT ms FROM MauSac ms")
    Page<MauSac> danhSachMauSac(Pageable pageable);

    @Query("SELECT ms FROM MauSac ms WHERE (:tenMauSac IS NULL OR ms.tenMauSac = :tenMauSac)")
    Page<MauSac> timKiemTenMauSac(@Param("tenMauSac") String tenMauSac, Pageable pageable);

    Optional<MauSac> findByTenMauSac(String tenMauSac);
}
