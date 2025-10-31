package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.GioiThieuCongTy;
import vn.fpoly.backend_datn.Entity.LienHeKhachHang;
import vn.fpoly.backend_datn.Repository.LienHeKhachHangRepository;

import java.util.List;

@Service
public class LienHeKhachHangService {

    @Autowired
    private LienHeKhachHangRepository lienHeKhachHangRepository;

    public LienHeKhachHangService(LienHeKhachHangRepository lienHeKhachHangRepository){
        this.lienHeKhachHangRepository = lienHeKhachHangRepository;
    }

    public Page<LienHeKhachHang> getAllLienHeKhachHangs(int pageLH, int sizeLH){
        Pageable pageable = PageRequest.of(pageLH, sizeLH);
        return lienHeKhachHangRepository.findAll(pageable);
    }
    public LienHeKhachHang saveLienHeKH(LienHeKhachHang lienHeKhachHang){
        return lienHeKhachHangRepository.save(lienHeKhachHang);
    }
    public void deleteLienHe(Integer idLienHeKhachHang){
        lienHeKhachHangRepository.deleteById(idLienHeKhachHang);
    }

    public LienHeKhachHang phanHoiLienHe(int idLienHeKhachHang, String phanHoi) {
        LienHeKhachHang lh = lienHeKhachHangRepository.findById(idLienHeKhachHang)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy liên hệ!"));
        lh.setPhanHoi(phanHoi);
        lh.setTrangThai("Đã phản hồi");
        return lienHeKhachHangRepository.save(lh);
    }
}
