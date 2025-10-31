package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.GioHang;
import vn.fpoly.backend_datn.Repository.GioHangRepository;
import vn.fpoly.backend_datn.Response.GioHangResponse;
import vn.fpoly.backend_datn.Service.GioHangService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/gio-hang")
public class GioHangController {

    @Autowired
    private GioHangService gioHangService;

    @Autowired
    private GioHangRepository gioHangRepository;

    @PostMapping("/them")
    public ResponseEntity<GioHangResponse> themVaoGioHang(
            @RequestParam Integer idNguoiDung,
            @RequestParam Integer idSanPhamChiTiet,
            @RequestParam(defaultValue = "1") Integer soLuong) {
        try {
            GioHangResponse response = gioHangService.themVaoGioHang(idNguoiDung, idSanPhamChiTiet, soLuong);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{idNguoiDung}")
    public ResponseEntity<List<GioHangResponse>> layGioHangTheoNguoiDung(@PathVariable Integer idNguoiDung) {
        try {
            List<GioHangResponse> gioHangList = gioHangService.layGioHangTheoNguoiDung(idNguoiDung);
            return ResponseEntity.ok(gioHangList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/dem/{idNguoiDung}")
    public ResponseEntity<Long> demSoLuongGioHang(@PathVariable Integer idNguoiDung) {
        try {
            Long soLuong = gioHangService.demSoLuongGioHang(idNguoiDung);
            return ResponseEntity.ok(soLuong);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{idGioHang}")
    public ResponseEntity<Void> xoaKhoiGioHang(@PathVariable Integer idGioHang) {
        try {
            gioHangService.xoaKhoiGioHang(idGioHang);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/cap-nhat-so-luong")
    public ResponseEntity<GioHangResponse> capNhatSoLuong(
            @RequestParam Integer idGioHang,
            @RequestParam Integer soLuongMoi) {
        try {
            GioHangResponse response = gioHangService.capNhatSoLuong(idGioHang, soLuongMoi);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

//Thanh toán
@PostMapping("/thanh-toan")
public ResponseEntity<?> thanhToanGioHang(
        @RequestParam Integer idNguoiDung,
        @RequestBody List<Integer> danhSachIdGioHang) {

    if (danhSachIdGioHang == null || danhSachIdGioHang.isEmpty()) {
        return ResponseEntity.badRequest().body("Vui lòng chọn ít nhất một sản phẩm");
    }

    List<GioHang> gioHangList = gioHangRepository.findByIdGioHangIn(danhSachIdGioHang);

    // Sửa lỗi equals
    boolean invalidItems = gioHangList.stream()
            .anyMatch(gh -> !Objects.equals(gh.getIdNguoiDung().getIdNguoiDung(), idNguoiDung));

    if (invalidItems) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền thanh toán sản phẩm này");
    }

    Map<String, Object> response = new HashMap<>();
    response.put("message", "Đã nhận yêu cầu thanh toán thành công");
    response.put("soLuongSanPham", gioHangList.size());

    // Sửa lỗi tính toán BigDecimal
    BigDecimal tongTien = gioHangList.stream()
            .map(gh -> gh.getGiaLucThem().multiply(BigDecimal.valueOf(gh.getSoLuongMua())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    response.put("tongTien", tongTien);

    return ResponseEntity.ok(response);
}
} 