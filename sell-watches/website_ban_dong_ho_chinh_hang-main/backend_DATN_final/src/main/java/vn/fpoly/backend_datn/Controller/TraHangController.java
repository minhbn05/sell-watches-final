package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Dto.TraHangDTO;
import vn.fpoly.backend_datn.Entity.TraHang;
import vn.fpoly.backend_datn.Repository.TraHangRepository;
import vn.fpoly.backend_datn.Response.TraHangResponseDTO;
import vn.fpoly.backend_datn.Service.TraHangService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tra-hang")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class TraHangController {
    @Autowired
    private TraHangService traHangService;

    @Autowired
    private TraHangRepository traHangRepository;

    @PostMapping("/yeu-cau")
    public ResponseEntity<?> yeuCauTraHang(@RequestBody TraHangDTO traHangDTO) {
        try {
            String result = traHangService.yeuCauTraHang(
                traHangDTO.getIdDonHang().longValue(),
                traHangDTO.getIdNguoiDung(),
                traHangDTO.getLyDo()
            );
            Map<String, Object> response = new HashMap<>();
            response.put("message", result);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/xac-nhan/{idTraHang}")
    public ResponseEntity<?> xacNhanTraHang(@PathVariable Integer idTraHang) {
        try {
            String result = traHangService.xacNhanTraHang(idTraHang);
            Map<String, Object> response = new HashMap<>();
            response.put("message", result);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/tu-choi/{idTraHang}")
    public ResponseEntity<?> tuChoiTraHang(@PathVariable Integer idTraHang, @RequestParam(required = false) String lyDoTuChoi) {
        try {
            String result = traHangService.tuChoiTraHang(idTraHang, lyDoTuChoi);
            Map<String, Object> response = new HashMap<>();
            response.put("message", result);
            response.put("status", "success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/nguoi-dung/{idNguoiDung}")
    public ResponseEntity<?> getTraHangByNguoiDung(@PathVariable Integer idNguoiDung) {
        try {
            List<TraHang> traHangs = traHangRepository.findByNguoiDungIdNguoiDung(idNguoiDung);
            return ResponseEntity.ok(traHangs);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/don-hang/{idDonHang}")
    public ResponseEntity<?> getTraHangByDonHang(@PathVariable Long idDonHang) {
        try {
            List<TraHang> traHangs = traHangRepository.findByDonHangIdDonHang(idDonHang);
            return ResponseEntity.ok(traHangs);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/trang-thai/{trangThai}")
    public ResponseEntity<?> getTraHangByTrangThai(@PathVariable String trangThai) {
        try {
            List<TraHang> traHangs = traHangRepository.findByTrangThai(trangThai);
            return ResponseEntity.ok(traHangs);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("")
    public ResponseEntity<?> getAllTraHang(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        try {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
            org.springframework.data.domain.Page<TraHang> traHangPage = traHangRepository.findAll(pageable);
            // Map entity -> DTO
            List<TraHangResponseDTO> dtoList = traHangPage.getContent().stream().map(tr -> new TraHangResponseDTO(
                tr.getIdTraHang(),
                tr.getDonHang() != null ? tr.getDonHang().getMaDonHang() : null,
                tr.getNguoiDung() != null ? tr.getNguoiDung().getHoTen() : null,
                tr.getNgayTra(),
                tr.getLyDo(),
                tr.getTrangThai(),
                tr.getSoTienHoan()
            )).toList();
            Map<String, Object> response = new HashMap<>();
            response.put("content", dtoList);
            response.put("currentPage", traHangPage.getNumber());
            response.put("totalItems", traHangPage.getTotalElements());
            response.put("totalPages", traHangPage.getTotalPages());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/search-ma-don-hang")
    public ResponseEntity<?> searchByMaDonHang(@RequestParam String maDonHang) {
        try {
            List<TraHang> traHangs = traHangService.findByMaDonHang(maDonHang);
            return ResponseEntity.ok(traHangs);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }
}
