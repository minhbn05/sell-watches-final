package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.GioiThieuCongTy;
import vn.fpoly.backend_datn.Entity.MauSac;
import vn.fpoly.backend_datn.Repository.GioiThieuCongTyRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GioiThieuCongTyService {
    @Autowired
    private GioiThieuCongTyRepository gioiThieuCongTyRepository;

    public GioiThieuCongTyService(GioiThieuCongTyRepository gioiThieuCongTyRepository){
        this.gioiThieuCongTyRepository = gioiThieuCongTyRepository;
    }
    public Page<GioiThieuCongTy> getAllGioiThieuCongTy(int pageGTCT, int sizeGTCT){
        Pageable pageable = PageRequest.of(pageGTCT, sizeGTCT);
        return gioiThieuCongTyRepository.findAll(pageable);
    }
    public List<GioiThieuCongTy> getAllContactCongTyKhachHang(String trangThai){
        return gioiThieuCongTyRepository.hienThiContactKhachHang(trangThai);
    }

    public GioiThieuCongTy saveCongTy(GioiThieuCongTy gioiThieuCongTy){
        return gioiThieuCongTyRepository.save(gioiThieuCongTy);
    }

    public void capNhatCongTy(GioiThieuCongTy gioiThieuCongTy){
        gioiThieuCongTyRepository.save(gioiThieuCongTy);
    }

    public void deleteCongTy(Integer idGioiThieuCongTy){
        gioiThieuCongTyRepository.deleteById(idGioiThieuCongTy);
    }

    public void capNhatTrangThai(Integer idGioiThieuCongTy, String trangThai){
        GioiThieuCongTy gioiThieuCongTy = gioiThieuCongTyRepository.findById(idGioiThieuCongTy)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giới thiệu công ty với ID: " + idGioiThieuCongTy));
        gioiThieuCongTy.setTrangThai(trangThai);
        gioiThieuCongTy.setNgayUpdate(LocalDateTime.now());
        gioiThieuCongTyRepository.save(gioiThieuCongTy);
    }

//    public Page<GioiThieuCongTy> timKiemCongTy(String tenMauSac, int pageMS, int sizeMS){
//        Pageable pageable = PageRequest.of(pageMS, sizeMS);
//        return mauSacRepository.timKiemTenMauSac(tenMauSac,pageable);
//    }
}
