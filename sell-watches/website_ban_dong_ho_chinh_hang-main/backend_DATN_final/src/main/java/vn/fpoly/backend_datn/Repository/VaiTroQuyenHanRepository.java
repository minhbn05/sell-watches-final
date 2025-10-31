package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.VaiTroQuyenHan;

import java.util.List;

public interface VaiTroQuyenHanRepository extends JpaRepository<VaiTroQuyenHan, Integer>{
    @Transactional
    @Modifying
    @Query("DELETE FROM VaiTroQuyenHan vq WHERE vq.vaiTro.idVaiTro = :vaiTroId")
    void deleteByVaiTroId(Integer vaiTroId);
    @Query("SELECT vq FROM VaiTroQuyenHan vq WHERE vq.vaiTro.idVaiTro = :vaiTroId")
    List<VaiTroQuyenHan> findByVaiTroId(Integer vaiTroId);
}