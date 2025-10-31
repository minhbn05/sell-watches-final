package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.BaoHanh;
import vn.fpoly.backend_datn.Service.BaoHanhService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bao-hanh")
public class BaoHanhController {
    @Autowired
    private BaoHanhService baoHanhService;

    @PostMapping("/dang-ky")
    public BaoHanh dangKyBaoHanh(@RequestBody BaoHanh baoHanh) {
        return baoHanhService.dangKyBaoHanh(baoHanh);
    }

    @GetMapping("/danh-sach")
    public List<BaoHanh> getAllBaoHanh() {
        return baoHanhService.getAllBaoHanh();
    }

    @GetMapping("/tim-kiem")
    public ResponseEntity<List<BaoHanh>> timKiemBaoHanh(
            @RequestParam(required = false) String tenKhachHang,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(required = false) String soSerial,
            @RequestParam(required = false) String maDonHang) {
        return ResponseEntity.ok(baoHanhService.timKiemBaoHanh(tenKhachHang, soDienThoai, soSerial, maDonHang));
    }

    @GetMapping("/tim-kiem-phan-trang")
    public ResponseEntity<Page<BaoHanh>> timKiemBaoHanhPhanTrang(
            @RequestParam(required = false) String tenKhachHang,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(required = false) String soSerial,
            @RequestParam(required = false) String maDonHang,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(baoHanhService.timKiemBaoHanhPhanTrang(tenKhachHang, soDienThoai, soSerial, maDonHang, pageable));
    }

    @GetMapping("/tim-kiem-va-loc")
    public ResponseEntity<Page<BaoHanh>> timKiemVaLocBaoHanh(
            @RequestParam(required = false) String tenKhachHang,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(required = false) String soSerial,
            @RequestParam(required = false) String maDonHang,
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(baoHanhService.timKiemVaLocBaoHanh(tenKhachHang, soDienThoai, soSerial, maDonHang, trangThai, pageable));
    }

    @GetMapping("/theo-trang-thai")
    public ResponseEntity<List<BaoHanh>> getBaoHanhTheoTrangThai(
            @RequestParam(required = false) String trangThai) {
        return ResponseEntity.ok(baoHanhService.getBaoHanhTheoTrangThai(trangThai));
    }

    @GetMapping("/theo-trang-thai-phan-trang")
    public ResponseEntity<Page<BaoHanh>> getBaoHanhTheoTrangThaiPhanTrang(
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(baoHanhService.getBaoHanhTheoTrangThaiPhanTrang(trangThai, pageable));
    }

    @GetMapping("/danh-sach-phan-trang")
    public ResponseEntity<Page<BaoHanh>> getBaoHanhPhanTrang(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(baoHanhService.getBaoHanhPhanTrang(pageable));
    }

    @GetMapping("/thong-ke")
    public ResponseEntity<Map<String, Object>> getThongKeBaoHanh() {
        return ResponseEntity.ok(baoHanhService.getThongKeBaoHanh());
    }

    @GetMapping("/kiem-tra")
    public BaoHanhService.BaoHanhCheckResult kiemTraBaoHanh(
        @RequestParam String soSerial,
        @RequestParam(required = false) String maDonHang,
        @RequestParam String tenKhach,
        @RequestParam String soDienThoai,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String ngayMua) {
        return baoHanhService.checkBaoHanh(soSerial, maDonHang, tenKhach, soDienThoai, email, ngayMua);
    }

    @PutMapping("/xac-nhan/{id}")
    public BaoHanh xacNhan(@PathVariable("id") Integer id) {
        return baoHanhService.xacNhanBaoHanh(id);
    }

    @PutMapping("/tu-choi/{id}")
    public BaoHanh tuChoi(@PathVariable("id") Integer id) {
        return baoHanhService.tuChoiBaoHanh(id);
    }
}
