package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Service.SanPhamChiTietService;
import vn.fpoly.backend_datn.Service.SerialService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controller quản lý các API liên quan đến Serial
 * Xử lý các request từ frontend về thao tác với serial
 */
@RestController
public class SerialController {
    
    @Autowired
    private SerialService serialService;
    
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;

    @GetMapping("/hienThiDanhSachSerial")
    public Map<String, Object> hienThiDanhSachSerial(
            @RequestParam(name = "pageSR", defaultValue = "0") int pageSR,
            @RequestParam(name = "sizeSR", defaultValue = "10") int sizeSR,
            @RequestParam(name = "pageSpct", defaultValue = "0") int pageSpct,
            @RequestParam(name = "sizeSpct", defaultValue = "10") int sizeSpct) {
        
        Page<Serial> danhSachSoSerial = serialService.getAllSerial(pageSR, sizeSR);
        Map<String, Object> result = new HashMap<>();
        result.put("listSerial", danhSachSoSerial.getContent());
        result.put("trangHienTai", danhSachSoSerial.getNumber());
        result.put("tongSoTrang", danhSachSoSerial.getTotalPages());
        result.put("listBienTheSanPham", sanPhamChiTietService.getAllSanPhamChiTiet(pageSpct, sizeSpct));
        return result;
    }

    @GetMapping("/serial-theo-bien-the/{idBienThe}")
    public Page<Serial> getSerialByBienThe(
            @PathVariable Integer idBienThe,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "trangThai", required = false) String trangThai) { // Dòng này đã được thêm
        return serialService.getSerialByBienTheAndSearch(idBienThe, page, size, search, trangThai); // Tham số status đã được truyền
    }


    @GetMapping("/serial-thong-ke/{idBienThe}")
    public Map<String, Object> getSerialThongKe(@PathVariable Integer idBienThe) {
        Map<String, Object> result = new HashMap<>();
        result.put("tongSo", serialService.countByBienThe(idBienThe));
        result.put("conHang", serialService.countByBienTheAndTrangThai(idBienThe, "Còn hàng"));
        result.put("daBan", serialService.countByBienTheAndTrangThai(idBienThe, "Đã bán"));
        return result;
    }

    @GetMapping("/api/serial/tim-theo-so/{soSerial}")
    public ResponseEntity<?> getSerialBySoSerial(@PathVariable String soSerial) {
        // Chuẩn hoá để dùng cho validate ở frontend khi chỉ check tồn tại: không thay đổi hành vi cũ
        if (soSerial == null || soSerial.isBlank()) {
            return ResponseEntity.notFound().build();
        }
        Optional<Serial> optionalSerial = serialService.findBySoSerial(soSerial);
        
        if (optionalSerial.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Serial serial = optionalSerial.get();
        if ("Đã bán".equalsIgnoreCase(serial.getTrangThai())) {
            return ResponseEntity.status(409).body(Map.of("message", "Serial đã bán, không thể thêm vào đơn hàng."));
        }

        return ResponseEntity.ok(serial);
    }

    /**
     * API kiểm tra tồn tại serial (luôn trả 200) để dùng cho validate frontend
     */
    @GetMapping("/api/serial/exists/{soSerial}")
    public ResponseEntity<?> existsSerial(@PathVariable String soSerial) {
        boolean exists = serialService.findBySoSerial(soSerial).isPresent();
        return ResponseEntity.ok(Map.of("exists", exists));
    }

    @PostMapping("/api/serial/them-serial")
    public ResponseEntity<?> themSerial(@RequestBody Map<String, Object> payload) {
        try {
            String soSerial = (String) payload.get("soSerial");
            Integer idSanPhamChiTiet = (Integer) payload.get("idSanPhamChiTiet");
            String trangThai = (String) payload.get("trangThai");

            // Validate định dạng chuẩn & chặt chẽ: 4-30, chỉ A-Za-z0-9-; không bắt đầu/kết thúc bằng '-', không '--'
            if (soSerial == null || !soSerial.matches("^(?!-)(?!.*--)[A-Za-z0-9-]{4,30}(?<!-)$")) {
                return ResponseEntity.badRequest().body("Định dạng số serial không hợp lệ (4-30 ký tự, chỉ A-Z a-z 0-9 và '-', không bắt đầu/kết thúc bằng '-', không có '--').");
            }

            // Kiểm tra serial đã tồn tại chưa
            if (serialService.findBySoSerial(soSerial).isPresent()) {
                return ResponseEntity.badRequest().body("Serial này đã tồn tại!");
            }

            // Tạo serial mới
            Serial newSerial = new Serial();
            newSerial.setSoSerial(soSerial);
            
            // Tạo object SanPhamChiTiet từ id
            SanPhamChiTiet sanPhamChiTiet = new SanPhamChiTiet();
            sanPhamChiTiet.setIdSanPhamChiTiet(idSanPhamChiTiet);
            newSerial.setIdSanPhamChiTiet(sanPhamChiTiet);
            newSerial.setTrangThai(trangThai != null ? trangThai : "Còn hàng");

            return ResponseEntity.ok(serialService.saveSerial(newSerial));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi khi thêm serial: " + e.getMessage());
        }
    }
}
