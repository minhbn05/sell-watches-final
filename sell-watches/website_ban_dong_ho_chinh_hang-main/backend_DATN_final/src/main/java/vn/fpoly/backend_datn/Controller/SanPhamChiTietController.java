package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Response.SanPhamVoiKhoangGiaResponse;
import vn.fpoly.backend_datn.Service.DayDeoService;
import vn.fpoly.backend_datn.Service.MauSacService;
import vn.fpoly.backend_datn.Service.SanPhamChiTietService;
import vn.fpoly.backend_datn.Service.SanPhamService;
import vn.fpoly.backend_datn.Service.NguoiDungService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SanPhamChiTietController {
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;
    @Autowired
    private SanPhamService sanPhamService;
    @Autowired
    private MauSacService mauSacService;
    @Autowired
    private DayDeoService dayDeoService;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private SerialRepository serialRepository;
    @Autowired
    private NguoiDungService nguoiDungService;

    @GetMapping("/hienThiDanhSachSanPhamChiTiet")
    public Map<String, Object> danhSachSanPhamChiTiet(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(defaultValue = "0") int pageSpct,
                                                      @RequestParam(defaultValue = "10") int sizeSpct,
                                                      @RequestParam(defaultValue = "0") int pageMS,
                                                      @RequestParam(defaultValue = "10") int sizeMS,
                                                      @RequestParam(defaultValue = "0") int pageDD,
                                                      @RequestParam(defaultValue = "10") int sizeDD){
        Page<SanPhamChiTiet> pageSanPhamChiTiet = sanPhamChiTietService.getAllSanPhamChiTiet(pageSpct, sizeSpct);
        Map<String, Object> result = new HashMap<>();
        result.put("listSanPhamChiTiet", pageSanPhamChiTiet.getContent());
        result.put("trangHienTaiSPCT", pageSanPhamChiTiet.getNumber());
        result.put("tongSoTrangSPCT", pageSanPhamChiTiet.getTotalPages());

        result.put("listSanPham", sanPhamService.getAllSanPham(page, size));
        result.put("listMauSac", mauSacService.getAllMauSac(pageMS, sizeMS));
        result.put("listDayDeo", dayDeoService.getAllDayDeo(pageDD, sizeDD));
        return result;
    }

    // API lấy thông tin biến thể sản phẩm chính
    @GetMapping("/chiTietBienTheSanPham/{idSanPhamChiTiet}")
    public ResponseEntity<SanPhamChiTiet> getSanPhamChinh(@PathVariable Integer idSanPhamChiTiet) {
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(idSanPhamChiTiet)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm"));
        // Tính tồn kho động dựa vào serial còn hàng
        long tonKho = serialRepository.countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idSanPhamChiTiet, "Còn hàng");
        sanPhamChiTiet.setSoLuongTonKho((int) tonKho);
        return ResponseEntity.ok(sanPhamChiTiet);
    }

    @PostMapping("/themBienTheSanPhamMoi")
    public ResponseEntity<SanPhamChiTiet> themBienTheSanPhamMoi(@RequestBody Map<String, Object> payload){
        System.out.println("Payload nhận được: " + payload);
        java.util.List<String> serialList = null;
        if (payload.get("serialList") instanceof java.util.List<?>) {
            serialList = ((java.util.List<?>) payload.get("serialList")).stream()
                .filter(e -> e != null && e instanceof String)
                .map(e -> (String) e)
                .toList();
        }
        // XÓA serialList khỏi map trước khi convert
        payload.remove("serialList");
        // Xử lý ngày thủ công
        Object ngayTaoObj = payload.remove("ngayTao");
        Object ngayUpdateObj = payload.remove("ngayUpdate");
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        SanPhamChiTiet sanPhamChiTiet = null;
        try {
            sanPhamChiTiet = mapper.convertValue(payload, SanPhamChiTiet.class);
            if (ngayTaoObj instanceof String) {
                String s = ((String) ngayTaoObj).replace("Z", "");
                sanPhamChiTiet.setNgayTao(java.time.LocalDateTime.parse(s.substring(0, 19)));
            }
            if (ngayUpdateObj instanceof String) {
                String s = ((String) ngayUpdateObj).replace("Z", "");
                sanPhamChiTiet.setNgayUpdate(java.time.LocalDateTime.parse(s.substring(0, 19)));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Dữ liệu biến thể không hợp lệ: " + ex.getMessage());
        }
        SanPhamChiTiet sanPhamChiTietMoi = sanPhamChiTietService.themSanPhamChiTietVaSerial(sanPhamChiTiet, serialList);
        return ResponseEntity.status(HttpStatus.CREATED).body(sanPhamChiTietMoi);
    }

    @PutMapping("/sanPhamChiTietCapNhat/{idSanPhamChiTiet}")
    public ResponseEntity<?> capNhatSanPhamChiTiet(@PathVariable Integer idSanPhamChiTiet, @RequestBody Map<String, Object> payload){
        try{
            // Lấy serialList từ payload (nếu có)
            java.util.List<String> serialList = null;
            if (payload.get("serialList") instanceof java.util.List<?>) {
                serialList = ((java.util.List<?>) payload.get("serialList")).stream()
                    .filter(e -> e != null && e instanceof String)
                    .map(e -> (String) e)
                    .toList();
            }
            payload.remove("serialList");
            // Xử lý ngày thủ công
            Object ngayTaoObj = payload.remove("ngayTao");
            Object ngayUpdateObj = payload.remove("ngayUpdate");
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            SanPhamChiTiet sanPhamChiTiet = mapper.convertValue(payload, SanPhamChiTiet.class);
            sanPhamChiTiet.setIdSanPhamChiTiet(idSanPhamChiTiet);
            if (ngayTaoObj instanceof String) {
                String s = ((String) ngayTaoObj).replace("Z", "");
                sanPhamChiTiet.setNgayTao(java.time.LocalDateTime.parse(s.substring(0, 19)));
            }
            if (ngayUpdateObj instanceof String) {
                String s = ((String) ngayUpdateObj).replace("Z", "");
                sanPhamChiTiet.setNgayUpdate(java.time.LocalDateTime.parse(s.substring(0, 19)));
            }
            // Gọi service cập nhật biến thể và serial
            sanPhamChiTietService.capNhatSanPhamChiTietVaSerial(sanPhamChiTiet, serialList);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/xoaSanPhamChiTietTheoId/{idSanPhamChiTiet}")
    public ResponseEntity<Void> xoaSanPhamChiTiet(@PathVariable("idSanPhamChiTiet") Integer idSanPhamChiTiet){
        sanPhamChiTietService.xoaSanPhamChiTiet(idSanPhamChiTiet);
        return ResponseEntity.noContent().build();
    }

    //Bên khách hàng
    @GetMapping("/locBienTheSanPhamBenKhachHangTongHop")
    public ResponseEntity<Map<String, Object>> locSanPhamBenKhachHangTongHop(
            @RequestParam(required = false) Integer idSanPham,
            @RequestParam(required = false) BigDecimal giaMin,
            @RequestParam(required = false) BigDecimal giaMax,
            @RequestParam(required = false) Integer idMauSac,
            @RequestParam(required = false) Integer idDayDeo,
            @RequestParam(defaultValue = "0") int pageSpct,
            @RequestParam(defaultValue = "40") int sizeSpct,
            @RequestParam(defaultValue = "0") int pageMS,
            @RequestParam(defaultValue = "10") int sizeMS,
            @RequestParam(defaultValue = "0") int pageDD,
            @RequestParam(defaultValue = "10") int sizeDD,
            @RequestParam(defaultValue = "0") int pageSP,
            @RequestParam(defaultValue = "1000") int sizeSP) {

        Page<SanPhamChiTiet> pageSanPhamChiTiet = sanPhamChiTietService.locTongHopSPCT(idSanPham,giaMin, giaMax, idMauSac,idDayDeo,pageSpct, sizeSpct);
        Map<String, Object> result = new HashMap<>();
        result.put("listSanPhamChiTiet", pageSanPhamChiTiet.getContent());
        result.put("trangHienTaiSPCT", pageSanPhamChiTiet.getNumber());
        result.put("tongSoTrangSPCT", pageSanPhamChiTiet.getTotalPages());

        result.put("listMauSac", mauSacService.getAllMauSac(pageMS,sizeMS));
        result.put("listDayDeo", dayDeoService.getAllDayDeo(pageDD,sizeDD));
        result.put("listSanPham", sanPhamService.getAllSanPham(pageSP,sizeSP));

        return ResponseEntity.ok(result);
    }

}
