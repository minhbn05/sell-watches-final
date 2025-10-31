package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.KhachLe;
import vn.fpoly.backend_datn.Service.KhachLeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/khach-le")
public class KhachLeController {

    @Autowired
    private KhachLeService khachLeService;

    @GetMapping
    public ResponseEntity<List<KhachLe>> getAllKhachLe() {
        return ResponseEntity.ok(khachLeService.getAllKhachLe());
    }

    @GetMapping("/phan-trang")
    public ResponseEntity<Page<KhachLe>> getKhachLePhanTrang(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(khachLeService.getKhachLePhanTrang(pageable));
    }

    @GetMapping("/thong-ke")
    public ResponseEntity<Map<String, Object>> getThongKeKhachLe() {
        return ResponseEntity.ok(khachLeService.getThongKeKhachLe());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KhachLe> getKhachLeById(@PathVariable Long id) {
        Optional<KhachLe> khachLe = khachLeService.getKhachLeById(id);
        return khachLe.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tim-theo-sdt/{soDienThoai}")
    public ResponseEntity<KhachLe> getKhachLeBySoDienThoai(@PathVariable String soDienThoai) {
        Optional<KhachLe> khachLe = khachLeService.getKhachLeBySoDienThoai(soDienThoai);
        return khachLe.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tim-kiem")
    public ResponseEntity<List<KhachLe>> timKiemKhachLe(
            @RequestParam(required = false) String ten,
            @RequestParam(required = false) String soDienThoai) {
        return ResponseEntity.ok(khachLeService.timKiemKhachLe(ten, soDienThoai));
    }

    @GetMapping("/tim-kiem-phan-trang")
    public ResponseEntity<Page<KhachLe>> timKiemKhachLePhanTrang(
            @RequestParam(required = false) String ten,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(khachLeService.timKiemKhachLePhanTrang(ten, soDienThoai, pageable));
    }

    @GetMapping("/sap-xep-theo-ngay-mua")
    public ResponseEntity<List<KhachLe>> getKhachLeOrderByNgayMuaGanNhat() {
        return ResponseEntity.ok(khachLeService.getKhachLeOrderByNgayMuaGanNhat());
    }

    @GetMapping("/sap-xep-theo-so-lan-mua")
    public ResponseEntity<List<KhachLe>> getKhachLeOrderByTongSoLanMua() {
        return ResponseEntity.ok(khachLeService.getKhachLeOrderByTongSoLanMua());
    }

    @PostMapping
    public ResponseEntity<KhachLe> createKhachLe(@RequestBody KhachLe khachLe) {
        return ResponseEntity.ok(khachLeService.saveKhachLe(khachLe));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KhachLe> updateKhachLe(@PathVariable Long id, @RequestBody KhachLe khachLe) {
        Optional<KhachLe> existingKhachLe = khachLeService.getKhachLeById(id);
        if (existingKhachLe.isPresent()) {
            khachLe.setIdKhachLe(id);
            return ResponseEntity.ok(khachLeService.saveKhachLe(khachLe));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKhachLe(@PathVariable Long id) {
        khachLeService.deleteKhachLe(id);
        return ResponseEntity.ok().build();
    }
} 