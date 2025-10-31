package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.DonHangTam;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonHangTamRepository extends JpaRepository<DonHangTam, Long> {
    
    Optional<DonHangTam> findByMaTam(String maTam);
    
    @Query("SELECT d FROM DonHangTam d WHERE d.thoiGianTao < :thoiGianHan AND d.daSuDung = false")
    List<DonHangTam> findExpiredOrders(@Param("thoiGianHan") long thoiGianHan);
    
    @Query("SELECT d FROM DonHangTam d WHERE d.daSuDung = false")
    List<DonHangTam> findUnusedOrders();
} 