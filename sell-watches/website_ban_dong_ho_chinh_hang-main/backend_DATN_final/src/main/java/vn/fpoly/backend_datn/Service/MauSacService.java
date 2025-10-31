package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.MauSac;
import vn.fpoly.backend_datn.Repository.MauSacRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;

import java.util.List;

@Service
public class MauSacService {
    @Autowired
    private MauSacRepository mauSacRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public MauSacService(MauSacRepository mauSacRepository){
        this.mauSacRepository=mauSacRepository;
    }

    public Page<MauSac> getAllMauSac(int pageMS, int sizeMS){
        Pageable pageable = PageRequest.of(pageMS, sizeMS);
        return mauSacRepository.danhSachMauSac(pageable);
    }

    public MauSac saveMauSac(MauSac mauSac){
        return mauSacRepository.save(mauSac);
    }

    public void capNhatMauSac(MauSac mauSac){
        mauSacRepository.save(mauSac);
    }

    public void deleteMauSac(Integer idMauSac){
        mauSacRepository.deleteById(idMauSac);
    }

    public Page<MauSac> timKiemMauSacTheoTen(String tenMauSac, int pageMS, int sizeMS){
        Pageable pageable = PageRequest.of(pageMS, sizeMS);
        return mauSacRepository.timKiemTenMauSac(tenMauSac,pageable);
    }

    public List<Integer> getUsedMauSacIds() {
        List<Object[]> rows = sanPhamChiTietRepository.countByMauSac();
        return rows.stream().map(r -> (Integer) r[0]).toList();
    }
}
