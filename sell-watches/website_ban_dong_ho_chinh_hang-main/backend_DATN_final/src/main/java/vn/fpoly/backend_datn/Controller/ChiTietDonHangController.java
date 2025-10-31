package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import vn.fpoly.backend_datn.Service.ChiTietDonHangService;

import java.util.List;

@RestController
public class ChiTietDonHangController {

    @Autowired
    private ChiTietDonHangService chiTietDonHangService;

    @PostMapping("/api/chiTietDonHang/them")
    public ChiTietDonHang createChiTietDonHang(@RequestBody ChiTietDonHang chiTietDonHang) {
        return chiTietDonHangService.createChiTietDonHang(chiTietDonHang);
    }

    @GetMapping("/api/chiTietDonHang/donHang/{donHangId}")
    public List<ChiTietDonHang> getChiTietDonHangByDonHangId(@PathVariable Long donHangId) {
        return chiTietDonHangService.getChiTietDonHangByDonHangId(donHangId);
    }

    @PutMapping("/api/chiTietDonHang/sua/{id}")
    public ChiTietDonHang updateChiTietDonHang(@PathVariable Long id, @RequestBody ChiTietDonHang chiTietDonHang) {
        return chiTietDonHangService.updateChiTietDonHang(id, chiTietDonHang);
    }

    @DeleteMapping("/api/chiTietDonHang/xoa/{id}")
    public void deleteChiTietDonHang(@PathVariable Long id) {
        chiTietDonHangService.deleteChiTietDonHang(id);
    }
}
