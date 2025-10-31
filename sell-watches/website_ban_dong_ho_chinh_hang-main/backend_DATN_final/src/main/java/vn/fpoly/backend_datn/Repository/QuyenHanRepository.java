package vn.fpoly.backend_datn.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.fpoly.backend_datn.Entity.QuyenHan;

@Repository
public interface QuyenHanRepository extends JpaRepository<QuyenHan, Integer> {
}