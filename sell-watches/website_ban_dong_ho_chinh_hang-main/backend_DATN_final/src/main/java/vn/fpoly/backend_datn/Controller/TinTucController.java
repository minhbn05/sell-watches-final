package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Entity.TinTuc;
import vn.fpoly.backend_datn.Service.NguoiDungService;
import vn.fpoly.backend_datn.Service.TinTucService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/tin-tuc")

public class TinTucController {
    @Autowired
    private TinTucService tinTucService;
    @Autowired
    private NguoiDungService nguoiDungService;


    @GetMapping
    public List<TinTuc> getAll() { return tinTucService.getAll(); }

    @GetMapping("/{id}")
    public Optional<TinTuc> getById(@PathVariable Integer id) { return tinTucService.getById(id); }
    
    // Thêm endpoint phân trang
    @GetMapping("/page")
    public Page<TinTuc> getPage(@RequestParam(defaultValue = "0") int page, 
                                @RequestParam(defaultValue = "5") int size) {
        return tinTucService.getPage(page, size);
    }
    
    // Endpoint lấy tin tức đã đăng cho trang chủ
    @GetMapping("/da-dang")
    public List<TinTuc> getTinTucDaDang() {
        return tinTucService.getTinTucDaDang();
    }

        @PostMapping
        public ResponseEntity<?> createTinTuc(@RequestBody TinTuc tinTuc) {
            try {
                // Tự set NguoiDung dựa trên id được truyền trong body
                Integer idNguoiDung = tinTuc.getNguoiDung().getIdNguoiDung();
                System.out.println("ID người dùng được gửi: " + idNguoiDung);
                
                NguoiDung nguoiDung = nguoiDungService.findById(idNguoiDung);
                if (nguoiDung == null) {
                    System.out.println("Không tìm thấy người dùng với ID: " + idNguoiDung);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Người dùng không tồn tại với ID: " + idNguoiDung);
                }

                tinTuc.setNguoiDung(nguoiDung);
                tinTuc.setNgayTao(java.time.LocalDateTime.now()); // Set ngày tạo khi tạo mới
                tinTuc.setNgayUpdate(java.time.LocalDateTime.now()); // Set ngày update khi tạo mới
                // Không set ngayDang ở đây, chỉ set khi đăng bài

                tinTucService.save(tinTuc);
                return ResponseEntity.ok("Thêm tin tức thành công");
            } catch (Exception e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Lỗi khi lưu tin tức: " + e.getMessage());
            }
        }

    @PutMapping("/{id}")
    public TinTuc update(@PathVariable Integer id, @RequestBody TinTuc tinTuc) {
        // Lấy tin tức hiện tại từ database
        Optional<TinTuc> existingTinTuc = tinTucService.getById(id);
        if (existingTinTuc.isPresent()) {
            TinTuc existing = existingTinTuc.get();
            // Giữ nguyên ngayTao và ngayDang từ database
            tinTuc.setNgayTao(existing.getNgayTao());
            tinTuc.setNgayDang(existing.getNgayDang());
            tinTuc.setNgayUpdate(java.time.LocalDateTime.now()); // Set ngày update khi cập nhật
        }
        tinTuc.setIdTinTuc(id);
        return tinTucService.save(tinTuc);
    }

    @PostMapping("/{id}/dang-bai")
    public ResponseEntity<?> dangBai(@PathVariable Integer id) {
        try {
            TinTuc tinTuc = tinTucService.getById(id).orElse(null);
            if (tinTuc == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy tin tức");
            }
            
            tinTuc.setTrangThai("Đã đăng");
            tinTuc.setNgayDang(java.time.LocalDateTime.now()); // Set ngày đăng khi đăng bài
            tinTuc.setNgayUpdate(java.time.LocalDateTime.now()); // Cập nhật ngày update
            
            tinTucService.save(tinTuc);
            return ResponseEntity.ok("Đăng bài thành công");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi đăng bài: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) { tinTucService.delete(id); }
}
