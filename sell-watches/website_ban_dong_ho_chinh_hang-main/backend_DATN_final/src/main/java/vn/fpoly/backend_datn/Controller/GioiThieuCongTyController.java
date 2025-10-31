package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.GioiThieuCongTy;
import vn.fpoly.backend_datn.Entity.MauSac;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Response.SanPhamVoiKhoangGiaResponse;
import vn.fpoly.backend_datn.Service.GioiThieuCongTyService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gioiThieuCongTy")
public class GioiThieuCongTyController {
    @Autowired
    private GioiThieuCongTyService gioiThieuCongTyService;

    @GetMapping("/danhSachGioiThieuCongTy")
    public Map<String, Object> hienThiGioiThieuCongTy(@RequestParam(name = "pageGTCT", defaultValue = "0") int pageGTCT,
                                                        @RequestParam(name = "sizeGTCT", defaultValue = "10") int sizeGTCT){
        Page<GioiThieuCongTy> gioiThieuCongTy = gioiThieuCongTyService.getAllGioiThieuCongTy(pageGTCT, sizeGTCT);
        Map<String, Object> result = new HashMap<>();
        result.put("listGioiThieuCT", gioiThieuCongTy.getContent());
        result.put("trangHienTai", gioiThieuCongTy.getNumber());
        result.put("tongSoTrang", gioiThieuCongTy.getTotalPages());
        result.put("totalElements", gioiThieuCongTy.getTotalElements());
        return result;
    }
    //Hiển thị danh sách sản phẩm theo trạng thái
    @GetMapping("/hienThiContactBenKhachHang")
    public Map<String, Object> hienThiContactBenKhachHang() {
        List<GioiThieuCongTy> hienThiContact = gioiThieuCongTyService.getAllContactCongTyKhachHang("Đã đăng");

        Map<String, Object> result = new HashMap<>();
        result.put("listContactTheoTrangThai", hienThiContact);
        return result;
    }


    @PostMapping("/themGioiThieuCongTyMoi")
    public ResponseEntity<GioiThieuCongTy> themGioiThieuCongTyMoi(@RequestBody GioiThieuCongTy gioiThieuCongTy){
        GioiThieuCongTy gioiThieuCongTyMoi = gioiThieuCongTyService.saveCongTy(gioiThieuCongTy);
        return ResponseEntity.status(HttpStatus.CREATED).body(gioiThieuCongTyMoi);
    }

    @PutMapping("/congTyCapNhat/{idGioiThieuCongTy}")
    public ResponseEntity<?> capNhatCongTy(@PathVariable Integer idGioiThieuCongTy, @RequestBody GioiThieuCongTy gioiThieuCongTy){
        try{
            gioiThieuCongTy.setIdGioiThieuCongTy(idGioiThieuCongTy);
            gioiThieuCongTyService.capNhatCongTy(gioiThieuCongTy);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaCongTyTheoId/{idGioiThieuCongTy}")
    public ResponseEntity<Void> xoaCongTyTheoId(@PathVariable("idGioiThieuCongTy") Integer idGioiThieuCongTy){
        gioiThieuCongTyService.deleteCongTy(idGioiThieuCongTy);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/capNhatTrangThai/{idGioiThieuCongTy}")
    public ResponseEntity<?> capNhatTrangThai(@PathVariable Integer idGioiThieuCongTy, @RequestParam String trangThai){
        try{
            gioiThieuCongTyService.capNhatTrangThai(idGioiThieuCongTy, trangThai);
            return ResponseEntity.ok("Cập nhật trạng thái thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
//
//    @GetMapping("/timKiemMauSacTheoTen")
//    public ResponseEntity<Map<String, Object>> timKiemMauSacTheoTen(
//            @RequestParam(required = false) String tenMauSac,
//            @RequestParam(defaultValue = "0") int pageMS,
//            @RequestParam(defaultValue = "10") int sizeMS) {
//
//        Page<MauSac> pageMauSac = mauSacService.timKiemMauSacTheoTen(tenMauSac,pageMS, sizeMS);
//        Map<String, Object> result = new HashMap<>();
//        result.put("listMauSac", pageMauSac.getContent());
//        result.put("trangHienTai", pageMauSac.getNumber());
//        result.put("tongSoTrang", pageMauSac.getTotalPages());
//        result.put("totalElements", pageMauSac.getTotalElements());
//        return ResponseEntity.ok(result);
//    }
}
