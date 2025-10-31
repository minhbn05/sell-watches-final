package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.MauSac;
import vn.fpoly.backend_datn.Service.MauSacService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class MauSacController {
    @Autowired
    private MauSacService mauSacService;

    @GetMapping("/hienThiDanhSachMauSac")
    public Map<String, Object> hienThiDanhSachMauSac(@RequestParam(name = "pageMS", defaultValue = "0") int pageMS,
                                                    @RequestParam(name = "sizeMS", defaultValue = "10") int sizeMS){
        Page<MauSac> danhSachMauSac = mauSacService.getAllMauSac(pageMS, sizeMS);
        Map<String, Object> result = new HashMap<>();
        result.put("listMauSac", danhSachMauSac.getContent());
        result.put("trangHienTai", danhSachMauSac.getNumber());
        result.put("tongSoTrang", danhSachMauSac.getTotalPages());
        result.put("totalElements", danhSachMauSac.getTotalElements());
        result.put("usedIds", mauSacService.getUsedMauSacIds());
        return result;
    }

    @PostMapping("/themMauSacMoi")
    public ResponseEntity<MauSac> themMauSacMoi(@RequestBody MauSac mauSac){
        MauSac mauSacMoi = mauSacService.saveMauSac(mauSac);
        return ResponseEntity.status(HttpStatus.CREATED).body(mauSacMoi);
    }

    @PutMapping("/mauSacCapNhat/{idMauSac}")
    public ResponseEntity<?> capNhatMauSac(@PathVariable Integer idMauSac, @RequestBody MauSac mauSac){
        try{
            mauSac.setIdMauSac(idMauSac);
            mauSacService.capNhatMauSac(mauSac);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaMauSacTheoId/{idMauSac}")
    public ResponseEntity<Void> xoaMauSacTheoId(@PathVariable("idMauSac") Integer idMauSac){
        mauSacService.deleteMauSac(idMauSac);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/timKiemMauSacTheoTen")
    public ResponseEntity<Map<String, Object>> timKiemMauSacTheoTen(
            @RequestParam(required = false) String tenMauSac,
            @RequestParam(defaultValue = "0") int pageMS,
            @RequestParam(defaultValue = "10") int sizeMS) {

        Page<MauSac> pageMauSac = mauSacService.timKiemMauSacTheoTen(tenMauSac,pageMS, sizeMS);
        Map<String, Object> result = new HashMap<>();
        result.put("listMauSac", pageMauSac.getContent());
        result.put("trangHienTai", pageMauSac.getNumber());
        result.put("tongSoTrang", pageMauSac.getTotalPages());
        result.put("totalElements", pageMauSac.getTotalElements());
        return ResponseEntity.ok(result);
    }
}
