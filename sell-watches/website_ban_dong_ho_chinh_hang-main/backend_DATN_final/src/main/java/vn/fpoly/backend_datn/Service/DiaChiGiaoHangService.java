package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.DiaChiGiaoHang;
import vn.fpoly.backend_datn.Repository.DiaChiGiaoHangRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DiaChiGiaoHangService {
    @Autowired
    private DiaChiGiaoHangRepository repo;

    public List<DiaChiGiaoHang> getByUser(Integer userId) {
        return repo.findByIdNguoiDung_IdNguoiDung(userId);
    }

    public DiaChiGiaoHang save(DiaChiGiaoHang diaChi) {
        return repo.save(diaChi);
    }

    public void delete(Integer id) {
        repo.deleteById(id);
    }

    public Optional<DiaChiGiaoHang> getById(Integer id) {
        return repo.findById(id);
    }

    public void setDefaultAddress(Integer userId, Integer addressId) {
        repo.updateAllIsDefaultFalse(userId);
        repo.updateIsDefaultTrue(addressId);
    }
} 