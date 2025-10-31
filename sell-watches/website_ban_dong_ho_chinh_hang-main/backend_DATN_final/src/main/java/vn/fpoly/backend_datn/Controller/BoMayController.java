package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.BoMay;
import vn.fpoly.backend_datn.Service.BoMayService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class BoMayController {

    @Autowired
    private BoMayService boMayService;

    @GetMapping("/hienThiDanhSachBoMay")
    public Map<String, Object> hienThiDanhSachBoMay(@RequestParam(name = "pageBM", defaultValue = "0") int pageBM,
                                                      @RequestParam(name = "sizeBM", defaultValue = "10") int sizeBM){
        Page<BoMay> danhSachBoMay = boMayService.getAllBoMay(pageBM, sizeBM);
        Map<String, Object> result = new HashMap<>();
        result.put("listBoMay", danhSachBoMay.getContent());
        result.put("trangHienTai", danhSachBoMay.getNumber());
        result.put("tongSoTrang", danhSachBoMay.getTotalPages());
        result.put("totalElements", danhSachBoMay.getTotalElements());
        result.put("usageCounts", boMayService.getUsageCounts());
        return result;
    }

    @PostMapping("/themBoMayMoi")
    public ResponseEntity<BoMay> themBoMayMoi(@RequestBody BoMay boMay){
        BoMay boMayMoi = boMayService.saveBoMay(boMay);
        return ResponseEntity.status(HttpStatus.CREATED).body(boMayMoi);
    }

    @PutMapping("/boMayCapNhat/{idBoMay}")
    public ResponseEntity<?> capNhatBoMay(@PathVariable Integer idBoMay, @RequestBody BoMay boMay){
        try{
            boMay.setIdBoMay(idBoMay);
            boMayService.capNhatBoMay(boMay);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaBoMayTheoId/{idBoMay}")
    public ResponseEntity<Void> xoaBoMayTheoId(@PathVariable("idBoMay") Integer idBoMay){
        boMayService.deleteBoMay(idBoMay);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/locBoMayTongHop")
    public ResponseEntity<Map<String, Object>> locBoMayTongHop(
            @RequestParam(required = false) String tenBoMay,
            @RequestParam(required = false) String xuatXuBoMay,
            @RequestParam(defaultValue = "0") int pageBM,
            @RequestParam(defaultValue = "10") int sizeBM) {

        Page<BoMay> pageBoMay = boMayService.locBoMayTongHop(tenBoMay, xuatXuBoMay,pageBM, sizeBM);
        Map<String, Object> result = new HashMap<>();
        result.put("listBoMay", pageBoMay.getContent());
        result.put("trangHienTai", pageBoMay.getNumber());
        result.put("tongSoTrang", pageBoMay.getTotalPages());
        result.put("totalElements", pageBoMay.getTotalElements());
        return ResponseEntity.ok(result);
    }
}
