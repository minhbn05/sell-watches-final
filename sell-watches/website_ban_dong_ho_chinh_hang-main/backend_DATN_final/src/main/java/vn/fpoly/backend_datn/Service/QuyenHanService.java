package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.QuyenHan;
import vn.fpoly.backend_datn.Repository.QuyenHanRepository;

import java.util.List;

@Service
public class QuyenHanService {
    @Autowired
    private QuyenHanRepository quyenHanRepository;

    public List<QuyenHan> getAllQuyenHan() {
        return quyenHanRepository.findAll();
    }
}