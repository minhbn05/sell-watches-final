package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.GioiThieuCongTy;
import vn.fpoly.backend_datn.Entity.LienHeKhachHang;
import vn.fpoly.backend_datn.Service.LienHeKhachHangService;
import vn.fpoly.backend_datn.Service.EmailService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class LienHeKhachHangController {
    @Autowired
    private LienHeKhachHangService lienHeKhachHangService;
    @Autowired
    private EmailService emailService;

    @GetMapping("/danhSachLienHeKhachHang")
    public Map<String, Object> hienThiLienHe(@RequestParam(name = "pageLH", defaultValue = "0") int pageLH,
                                                      @RequestParam(name = "sizeLH", defaultValue = "10") int sizeLH){
        Page<LienHeKhachHang> lienHeKhachHang = lienHeKhachHangService.getAllLienHeKhachHangs(pageLH, sizeLH);
        Map<String, Object> result = new HashMap<>();
        result.put("listLienHe", lienHeKhachHang.getContent());
        result.put("trangHienTai", lienHeKhachHang.getNumber());
        result.put("tongSoTrang", lienHeKhachHang.getTotalPages());
        result.put("totalElements", lienHeKhachHang.getTotalElements());
        return result;
    }

    @PostMapping("/themLienHeMoi")
    public ResponseEntity<LienHeKhachHang> themLienHeMoi(@RequestBody LienHeKhachHang lienHeKhachHang){
        LienHeKhachHang lienHeKhachHangMoi = lienHeKhachHangService.saveLienHeKH(lienHeKhachHang);
        return ResponseEntity.status(HttpStatus.CREATED).body(lienHeKhachHangMoi);
    }

    @DeleteMapping("/xoaLienHeTheoId/{idLienHeKhachHang}")
    public ResponseEntity<Void> xoaLienHeTheoId(@PathVariable("idLienHeKhachHang") Integer idLienHeKhachHang){
        lienHeKhachHangService.deleteLienHe(idLienHeKhachHang);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/phanHoiLienHe")
    public ResponseEntity<?> phanHoiLienHe(@RequestParam int idLienHeKhachHang, @RequestParam String phanHoi) {
        LienHeKhachHang lh = lienHeKhachHangService.phanHoiLienHe(idLienHeKhachHang, phanHoi);
        emailService.sendEmailLienHe(lh.getEmailNguoiGui(), "Phản hồi liên hệ từ cửa hàng", phanHoi);
        return ResponseEntity.ok("Phản hồi đã được gửi!");
    }
}
