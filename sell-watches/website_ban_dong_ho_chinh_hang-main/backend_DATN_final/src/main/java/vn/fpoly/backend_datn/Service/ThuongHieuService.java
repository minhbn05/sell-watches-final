package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.ThuongHieu;
import vn.fpoly.backend_datn.Repository.ThuongHieuRepository;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Response.GenericUsageDTO;

import java.util.List;

@Service
public class ThuongHieuService {
    @Autowired
    private ThuongHieuRepository thuongHieuRepository;
    @Autowired
    private SanPhamRepository sanPhamRepository;

    public ThuongHieuService(ThuongHieuRepository thuongHieuRepository){
        this.thuongHieuRepository = thuongHieuRepository;
    }

    public Page<ThuongHieu> getAllThuongHieu(int pageTH, int sizeTH){
        Pageable pageable = PageRequest.of(pageTH, sizeTH);
        return thuongHieuRepository.danhSachThuongHieu(pageable);
    }
    public Page<ThuongHieu> danhSachThuongHieuTheoLoai(String moTa, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return thuongHieuRepository.danhSachThuongHieuTheoLoai(moTa, pageable);
    }
    public ThuongHieu saveThuongHieu(ThuongHieu thuongHieu){
        return thuongHieuRepository.save(thuongHieu);
    }

    public void capNhatThuongHieu(ThuongHieu thuongHieu){
        thuongHieuRepository.save(thuongHieu);
    }

    public void deleteThuongHieu(Integer idThuongHieu){
        thuongHieuRepository.deleteById(idThuongHieu);
    }

    public Page<ThuongHieu> locThuongHieuTongHop(String tenThuongHieu, String xuatXu, int pageTH, int sizeTH){
        Pageable pageable = PageRequest.of(pageTH, sizeTH);
        return thuongHieuRepository.locThuongHieuTongHop(tenThuongHieu,xuatXu, pageable);
    }

    public List<GenericUsageDTO> getUsageCounts() {
        return sanPhamRepository.countSanPhamByThuongHieu();
    }
}
