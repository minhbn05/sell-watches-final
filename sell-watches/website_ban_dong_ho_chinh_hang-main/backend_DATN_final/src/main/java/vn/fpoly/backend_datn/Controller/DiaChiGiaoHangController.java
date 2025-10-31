package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.fpoly.backend_datn.Entity.DiaChiGiaoHang;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Service.DiaChiGiaoHangService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/dia-chi")
@CrossOrigin(origins = "http://localhost:5173")
public class DiaChiGiaoHangController {
    @Autowired
    private DiaChiGiaoHangService service;
    @Autowired
    private NguoiDungRepository nguoiDungRepo;

    // Lấy danh sách địa chỉ của user
    @GetMapping
    public List<DiaChiGiaoHang> getAll(@RequestParam Integer userId) {
        return service.getByUser(userId);
    }

    // Thêm mới địa chỉ
    @PostMapping
    public DiaChiGiaoHang add(@RequestBody DiaChiGiaoHang diaChi) {
        // Đảm bảo gán đúng đối tượng NguoiDung
        Optional<NguoiDung> userOpt = nguoiDungRepo.findById(diaChi.getIdNguoiDung().getIdNguoiDung());
        userOpt.ifPresent(diaChi::setIdNguoiDung);
        return service.save(diaChi);
    }

    // Sửa địa chỉ
    @PutMapping("/{id}")
    public DiaChiGiaoHang update(@PathVariable Integer id, @RequestBody DiaChiGiaoHang diaChi) {
        diaChi.setIdDiaChiGiaoHang(id);
        Optional<NguoiDung> userOpt = nguoiDungRepo.findById(diaChi.getIdNguoiDung().getIdNguoiDung());
        userOpt.ifPresent(diaChi::setIdNguoiDung);
        return service.save(diaChi);
    }

    // Xóa địa chỉ
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    @PutMapping("/{addressId}/set-default")
    public ResponseEntity<?> setDefaultAddress(@PathVariable Integer addressId, @RequestParam Integer userId) {
        service.setDefaultAddress(userId, addressId);
        return ResponseEntity.ok().build();
    }
} 