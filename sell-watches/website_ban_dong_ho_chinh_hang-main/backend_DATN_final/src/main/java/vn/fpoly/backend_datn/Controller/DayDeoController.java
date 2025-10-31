package vn.fpoly.backend_datn.Controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.DayDeo;
import vn.fpoly.backend_datn.Service.DayDeoService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class DayDeoController {
    @Autowired
    private DayDeoService dayDeoService;

    @GetMapping("/hienThiDanhSachDayDeo")
    public Map<String, Object> hienThiDanhSachDayDeo(@RequestParam(name = "pageDD", defaultValue = "0") int pageDD,
                                                     @RequestParam(name = "sizeDD", defaultValue = "10") int sizeDD){
        Page<DayDeo> danhSachDayDeo = dayDeoService.getAllDayDeo(pageDD, sizeDD);
        Map<String, Object> result = new HashMap<>();
        result.put("listDayDeo", danhSachDayDeo.getContent());
        result.put("trangHienTai", danhSachDayDeo.getNumber());
        result.put("tongSoTrang", danhSachDayDeo.getTotalPages());
        result.put("totalElements", danhSachDayDeo.getTotalElements());
        result.put("usedIds", dayDeoService.getUsedDayDeoIds());
        return result;
    }

    @PostMapping("/themDayDeoMoi")
    public ResponseEntity<DayDeo> themDayDeoMoi(@RequestBody DayDeo dayDeo){
        DayDeo dayDeoMoi = dayDeoService.saveDayDeo(dayDeo);
        return ResponseEntity.status(HttpStatus.CREATED).body(dayDeoMoi);
    }

    @PutMapping("/dayDeoCapNhat/{idDayDeo}")
    public ResponseEntity<?> capNhatDayDeo(@PathVariable Integer idDayDeo, @RequestBody DayDeo dayDeo){
        try{
            dayDeo.setIdDayDeo(idDayDeo);
            dayDeoService.capNhatDayDeo(dayDeo);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaDayDeoTheoId/{idDayDeo}")
    public ResponseEntity<Void> xoaDayDeoTheoId(@PathVariable("idDayDeo") Integer idDayDeo){
        dayDeoService.deleteDayDeo(idDayDeo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/locDayDeoTongHop")
    public ResponseEntity<Map<String, Object>> locThuongHieuTongHop(
            @RequestParam(required = false) String tenChatLieuDay,
            @RequestParam(required = false) String mauSacDay,
            @RequestParam(required = false) String kichThuoc,
            @RequestParam(defaultValue = "0") int pageDD,
            @RequestParam(defaultValue = "10") int sizeDD) {

        Page<DayDeo> pageDayDeo = dayDeoService.locDayDeoTongHop(tenChatLieuDay, mauSacDay,kichThuoc,pageDD, sizeDD);
        Map<String, Object> result = new HashMap<>();
        result.put("listDayDeo", pageDayDeo.getContent());
        result.put("trangHienTai", pageDayDeo.getNumber());
        result.put("tongSoTrang", pageDayDeo.getTotalPages());
        result.put("totalElements", pageDayDeo.getTotalElements());
        return ResponseEntity.ok(result);
    }
}
