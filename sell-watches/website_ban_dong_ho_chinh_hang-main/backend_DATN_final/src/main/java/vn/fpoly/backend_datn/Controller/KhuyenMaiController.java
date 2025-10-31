package vn.fpoly.backend_datn.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Dto.KhuyenMaiDTO;
import vn.fpoly.backend_datn.Entity.KhuyenMai;
import vn.fpoly.backend_datn.Entity.KhuyenMaiNguoiDung;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Repository.KhuyenMaiNguoiDungRepository;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Service.KhuyenMaiService;
import vn.fpoly.backend_datn.Service.NguoiDungService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
public class KhuyenMaiController {
    @Autowired
    private KhuyenMaiService khuyenMaiService;
    @Autowired
    private NguoiDungService nguoiDungService;
    @Autowired
    private NguoiDungRepository nguoiDungRepository;
    @Autowired
    private KhuyenMaiNguoiDungRepository khuyenMaiNguoiDungRepository;
    @Autowired
    private ObjectMapper objectMapper;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @PostMapping("/api/khuyenMai/them")
    public ResponseEntity<KhuyenMai> create(@RequestBody Map<String, Object> payload) {
        KhuyenMai khuyenMai = new KhuyenMai();
        khuyenMai.setMaKhuyenMai((String) payload.get("maKhuyenMai"));
        khuyenMai.setTenKhuyenMai((String) payload.get("tenKhuyenMai"));
        khuyenMai.setGiaTriKhuyenMai(payload.get("giaTriKhuyenMai") != null ? Float.parseFloat(payload.get("giaTriKhuyenMai").toString()) : null);
        khuyenMai.setDieuKienApDung((String) payload.get("dieuKienApDung"));
        khuyenMai.setSoLuong(payload.get("soLuong") != null ? Integer.parseInt(payload.get("soLuong").toString()) : null);
        khuyenMai.setTrangThai("Đang áp dụng");
        khuyenMai.setLoaiKhuyenMai((String) payload.get("loaiKhuyenMai"));
        
        // Thêm phân loại khách hàng
        khuyenMai.setPhanLoaiKhachHang((String) payload.get("phanLoaiKhachHang"));
     
        try {
            String ngayBatDauStr = (String) payload.get("ngayBatDau");
            if (ngayBatDauStr != null && !ngayBatDauStr.isEmpty()) {
                if (ngayBatDauStr.length() == 16) ngayBatDauStr += ":00";
                khuyenMai.setNgayBatDau(LocalDateTime.parse(ngayBatDauStr, formatter));
            }
            String ngayKetThucStr = (String) payload.get("ngayKetThuc");
            if (ngayKetThucStr != null && !ngayKetThucStr.isEmpty()) {
                if (ngayKetThucStr.length() == 16) ngayKetThucStr += ":00";
                khuyenMai.setNgayKetThuc(LocalDateTime.parse(ngayKetThucStr, formatter));
            }
        } catch (Exception e) {
            khuyenMai.setNgayBatDau(null);
            khuyenMai.setNgayKetThuc(null);
        }
        khuyenMai.setNgayTao(LocalDateTime.now());
        khuyenMai.setNgayUpdate(LocalDateTime.now());
        
        // Lưu khuyến mãi
        KhuyenMai saved = khuyenMaiService.save(khuyenMai);
        
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/api/khuyenMai/sua/{id}")
    public ResponseEntity<KhuyenMai> update(@PathVariable Integer id, @RequestBody KhuyenMai khuyenMai) {
        if (khuyenMai.getNguoiSuDungId() == null || khuyenMai.getNguoiSuDungId().trim().isEmpty()) {
            khuyenMai.setNguoiSuDungId(null);
        } else {
            khuyenMai.setNguoiSuDungId(khuyenMai.getNguoiSuDungId());
        }
        return ResponseEntity.ok(khuyenMaiService.update(id, khuyenMai));
    }

    @DeleteMapping("/api/khuyenMai/xoa/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        khuyenMaiService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/khuyenMai/xem/{id}")
    public ResponseEntity<KhuyenMai> getById(@PathVariable Integer id) {
        Optional<KhuyenMai> result = khuyenMaiService.findById(id);
        return result.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/api/khuyenMai/xem")
    public  Map<String, Object> danhSachKhuyenMai(
            @RequestParam(defaultValue = "0") int pageKM,
            @RequestParam(defaultValue = "10") int sizeKM) {
        Page<KhuyenMai> pageKhuyemMai = khuyenMaiService.getAllKhuyenMai(pageKM, sizeKM);
        Map<String, Object> result = new HashMap<>();
        List<KhuyenMaiDTO> content = new ArrayList<>();
        pageKhuyemMai.getContent().forEach(i -> {
            KhuyenMaiDTO ob = new KhuyenMaiDTO();
            ob.setIdKhuyenMai(i.getIdKhuyenMai());
            ob.setMaKhuyenMai(i.getMaKhuyenMai());
            ob.setTenKhuyenMai(i.getTenKhuyenMai());
            ob.setGiaTriKhuyenMai(i.getGiaTriKhuyenMai());
            ob.setNgayBatDau(i.getNgayBatDau());
            ob.setNgayKetThuc(i.getNgayKetThuc());
            ob.setDieuKienApDung(i.getDieuKienApDung());
            ob.setTrangThai(i.getTrangThai());
            ob.setNgayTao(i.getNgayTao());
            ob.setNgayUpdate(i.getNgayUpdate());
            ob.setSoLuong(i.getSoLuong());
            ob.setLoaiKhuyenMai(i.getLoaiKhuyenMai());
            ob.setNguoiSuDungId(i.getNguoiSuDungId());
            ob.setPhanLoaiKhachHang(i.getPhanLoaiKhachHang());
            
            if(i.getNguoiSuDungId()!=null && !i.getNguoiSuDungId().isBlank()) {
                var u = nguoiDungRepository.findById(Integer.parseInt(i.getNguoiSuDungId()));
                ob.setNguoiSuDungTen(u.map(NguoiDung::getHoTen).orElse(null));
            }
            
            // Lấy danh sách user được gán cho mã này (nếu có)
            List<Integer> userIds = khuyenMaiNguoiDungRepository.findByKhuyenMai_IdKhuyenMai(i.getIdKhuyenMai()).stream()
                .map(kmnd -> kmnd.getNguoiDung() != null ? kmnd.getNguoiDung().getIdNguoiDung() : null)
                .filter(Objects::nonNull)
                .toList();
            ob.setNguoiSuDungIds(userIds);
            content.add(ob);
        });
        result.put("listKhuyenMai", content);
        result.put("trangHienTai", pageKhuyemMai.getNumber());
        result.put("tongSoTrang", pageKhuyemMai.getTotalPages());

        return result;
    }

    @GetMapping("/api/khuyenMai/locKhuyenMai")
    public ResponseEntity<Map<String, Object>> locKhuyenMai(
            @RequestParam(required = false) String tenKhuyenMai,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String nguoiSuDung,
            @RequestParam(defaultValue = "0") int pageKM,
            @RequestParam(defaultValue = "10") int sizeKM) {
        Page<KhuyenMai> pageKhuyenMai = khuyenMaiService.locKhuyenMai(tenKhuyenMai,trangThai,nguoiSuDung,pageKM, sizeKM);
        Map<String, Object> result = new HashMap<>();
        List<KhuyenMaiDTO> content = new ArrayList<>();
        pageKhuyenMai.getContent().forEach(i -> {
            KhuyenMaiDTO ob = new KhuyenMaiDTO();
            ob.setIdKhuyenMai(i.getIdKhuyenMai());
            ob.setMaKhuyenMai(i.getMaKhuyenMai());
            ob.setTenKhuyenMai(i.getTenKhuyenMai());
            ob.setGiaTriKhuyenMai(i.getGiaTriKhuyenMai());
            ob.setNgayBatDau(i.getNgayBatDau());
            ob.setNgayKetThuc(i.getNgayKetThuc());
            ob.setDieuKienApDung(i.getDieuKienApDung());
            ob.setTrangThai(i.getTrangThai());
            ob.setNgayTao(i.getNgayTao());
            ob.setNgayUpdate(i.getNgayUpdate());
            ob.setSoLuong(i.getSoLuong());
            ob.setLoaiKhuyenMai(i.getLoaiKhuyenMai());
            ob.setNguoiSuDungId(i.getNguoiSuDungId());
            ob.setPhanLoaiKhachHang(i.getPhanLoaiKhachHang());
            if(i.getNguoiSuDungId()!=null && !i.getNguoiSuDungId().isBlank()) {
                var u = nguoiDungRepository.findById(Integer.parseInt(i.getNguoiSuDungId()));
                ob.setNguoiSuDungTen(u.map(NguoiDung::getHoTen).orElse(null));
            }
            // Lấy danh sách user được gán cho mã này (nếu có)
            List<Integer> userIds = khuyenMaiNguoiDungRepository.findAll().stream()
                .filter(kmnd -> kmnd.getKhuyenMai() != null && kmnd.getKhuyenMai().getIdKhuyenMai() == i.getIdKhuyenMai())
                .map(kmnd -> kmnd.getNguoiDung() != null ? kmnd.getNguoiDung().getIdNguoiDung() : null)
                .filter(Objects::nonNull)
                .toList();
            ob.setNguoiSuDungIds(userIds);
            content.add(ob);
        });
        result.put("listKhuyenMai", content);
        result.put("trangHienTai", pageKhuyenMai.getNumber());
        result.put("tongSoTrang", pageKhuyenMai.getTotalPages());
        return ResponseEntity.ok(result);
    }

    /**
     * Lấy danh sách khuyến mãi áp dụng cho người dùng dựa trên phân loại khách hàng và tổng tiền đơn hàng
     */
    @GetMapping("/api/khuyenMai/cho-nguoi-dung/{idNguoiDung}")
    public ResponseEntity<List<KhuyenMai>> getKhuyenMaiChoNguoiDung(
            @PathVariable Integer idNguoiDung,
            @RequestParam(name = "orderTotal", required = false, defaultValue = "0") double orderTotal) {
        List<KhuyenMai> khuyenMaiList = khuyenMaiService.getKhuyenMaiApDungChoNguoiDung(idNguoiDung, orderTotal);
        return ResponseEntity.ok(khuyenMaiList);
    }

    /**
     * Cập nhật phân loại khách hàng cho tất cả người dùng
     */
    @PostMapping("/api/khuyenMai/cap-nhat-phan-loai-tat-ca")
    public ResponseEntity<String> capNhatPhanLoaiTatCa() {
        nguoiDungService.capNhatPhanLoaiTatCaKhachHang();
        return ResponseEntity.ok("Đã cập nhật phân loại khách hàng cho tất cả người dùng");
    }
}
