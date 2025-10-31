package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.DanhMuc;
import vn.fpoly.backend_datn.Repository.DanhMucRepository;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Response.DanhMucUsageDTO;

import java.util.List;

@Service
public class DanhMucService {
    @Autowired
    private DanhMucRepository danhMucRepository;
    @Autowired
    private SanPhamRepository sanPhamRepository;

    public DanhMucService(DanhMucRepository danhMucRepository){
        this.danhMucRepository = danhMucRepository;
    }

    public Page<DanhMuc> getAllDanhMuc(int pageDM, int sizeDM){
        Pageable pageable = PageRequest.of(pageDM, sizeDM);
        return danhMucRepository.danhSachDanhMuc(pageable);
    }
    public DanhMuc saveDanhMuc(DanhMuc danhMuc){
        return danhMucRepository.save(danhMuc);
    }

    public void capNhatDanhMuc(DanhMuc danhMuc){
        danhMucRepository.save(danhMuc);
    }

    public void deleteDanhMuc(Integer idDanhMuc){
        danhMucRepository.deleteById(idDanhMuc);
    }
    public Page<DanhMuc> locDanhMucTongHop(String tenDanhMuc, String trangThai, int pageDM, int sizeDM){
        Pageable pageable = PageRequest.of(pageDM, sizeDM);
        return danhMucRepository.locDanhMucTong(tenDanhMuc,trangThai, pageable);
    }

    public List<DanhMucUsageDTO> getUsageCounts() {
        return sanPhamRepository.countSanPhamByDanhMuc();
    }
}
