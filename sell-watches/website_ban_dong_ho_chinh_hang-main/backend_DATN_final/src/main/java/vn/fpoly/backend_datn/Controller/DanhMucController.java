package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.DanhMuc;
import vn.fpoly.backend_datn.Service.DanhMucService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class DanhMucController {
    @Autowired
    private DanhMucService danhMucService;

    @GetMapping("/hienThiDanhSachDanhMuc")
    public Map<String, Object> hienThiDanhSachDanhMuc(@RequestParam(name = "pageDM", defaultValue = "0") int pageDM,
                                                         @RequestParam(name = "sizeDM", defaultValue = "10") int sizeDM){
        Page<DanhMuc> danhSachDanhMuc = danhMucService.getAllDanhMuc(pageDM, sizeDM);
        Map<String, Object> result = new HashMap<>();
        result.put("listDanhMuc", danhSachDanhMuc.getContent());
        result.put("trangHienTai", danhSachDanhMuc.getNumber());
        result.put("tongSoTrang", danhSachDanhMuc.getTotalPages());
        result.put("totalElements", danhSachDanhMuc.getTotalElements());
        result.put("usageCounts", danhMucService.getUsageCounts());
        return result;
    }

    @PostMapping("/themDanhMucMoi")
    public ResponseEntity<DanhMuc> themDanhMucMoi(@RequestBody DanhMuc danhMuc){
        DanhMuc danhMucMoi = danhMucService.saveDanhMuc(danhMuc);
        return ResponseEntity.status(HttpStatus.CREATED).body(danhMucMoi);
    }

    @PutMapping("/danhMucCapNhat/{idDanhMuc}")
    public ResponseEntity<?> capNhatDanhMuc(@PathVariable Integer idDanhMuc, @RequestBody DanhMuc danhMuc){
        try{
            danhMuc.setIdDanhMuc(idDanhMuc);
            danhMucService.capNhatDanhMuc(danhMuc);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaDanhMucTheoId/{idDanhMuc}")
    public ResponseEntity<Void> xoaDanhMucTheoId(@PathVariable("idDanhMuc") Integer idDanhMuc){
        danhMucService.deleteDanhMuc(idDanhMuc);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/locDanhMucTongHop")
    public ResponseEntity<Map<String, Object>> locDanhMucTongHop(
            @RequestParam(required = false) String tenDanhMuc,
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int pageDM,
            @RequestParam(defaultValue = "10") int sizeDM) {

        Page<DanhMuc> pageDanhMuc = danhMucService.locDanhMucTongHop(tenDanhMuc, trangThai,pageDM, sizeDM);
        Map<String, Object> result = new HashMap<>();
        result.put("listDanhMuc", pageDanhMuc.getContent());
        result.put("trangHienTai", pageDanhMuc.getNumber());
        result.put("tongSoTrang", pageDanhMuc.getTotalPages());
        result.put("totalElements", pageDanhMuc.getTotalElements());
        result.put("usageCounts", danhMucService.getUsageCounts());
        return ResponseEntity.ok(result);
    }
}
