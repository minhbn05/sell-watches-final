package vn.fpoly.backend_datn.Controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.DonHang;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Response.DoanhThuResponseDTO;
import vn.fpoly.backend_datn.Response.ThongKeTrangThaiDonHangDTO;
import vn.fpoly.backend_datn.Response.TopSanPhamBanChayDTO;
import vn.fpoly.backend_datn.Service.DonHangService;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Repository.ChiTietDonHangRepository;
import vn.fpoly.backend_datn.Service.KhuyenMaiService;
import vn.fpoly.backend_datn.Service.NguoiDungService;
import vn.fpoly.backend_datn.Service.EmailService;
import vn.fpoly.backend_datn.Service.SanPhamChiTietService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/don-hang")
public class DonHangController {
    private static final Logger logger = LoggerFactory.getLogger(DonHangController.class);
    @Autowired
    private DonHangService donHangService;
    @Autowired
    private KhuyenMaiService khuyenMaiService;
    @Autowired
    private SerialRepository serialRepository;
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;
    @Autowired
    private NguoiDungService nguoiDungService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;

    @GetMapping
    public Map<String, Object> getAll(@RequestParam(defaultValue = "0") int pageDH,
                                      @RequestParam(defaultValue = "10") int sizeDH,
                                      @RequestParam(defaultValue = "0") int pageKM,
                                      @RequestParam(defaultValue = "10") int sizeKM) {
        Page<DonHang> pageDonHang = donHangService.getAllDonHang(pageDH, sizeDH);
        Map<String, Object> result = new HashMap<>();
        result.put("listDonHang", pageDonHang.getContent());
        result.put("trangHienTai", pageDonHang.getNumber());
        result.put("tongSoTrang", pageDonHang.getTotalPages());
        result.put("totalElements", pageDonHang.getTotalElements());
        result.put("listKhuyenMai", khuyenMaiService.getAllKhuyenMai(pageKM, sizeKM));
        return result;
    }

    @PostMapping
    public DonHang create(@RequestBody DonHang donHang) {
        return donHangService.createDonHang(donHang);
    }

    @GetMapping("/{id}")
    public DonHang getById(@PathVariable Long id) {
        return donHangService.getDonHangById(id);
    }

    @PutMapping("/{id}")
    public DonHang update(@PathVariable Long id, @RequestBody DonHang donHang) {
        donHang.setNgayUpdate(java.time.LocalDateTime.now());
        return donHangService.updateDonHang(id, donHang);
    }

    @DeleteMapping("/{id}")
    public DonHang cancel(@PathVariable Long id) {
        return donHangService.cancelDonHang(id);
    }

    @GetMapping("/khach-le/{idKhachLe}")
    public ResponseEntity<List<DonHang>> getDonHangByKhachLe(@PathVariable Long idKhachLe) {
        List<DonHang> donHangList = donHangService.getDonHangByKhachLeId(idKhachLe);
        return ResponseEntity.ok(donHangList);
    }

    @GetMapping("/sort")
    public Page<DonHang> sortByTongTien(@RequestParam(defaultValue = "desc") String sortDirection,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return donHangService.sortDonHangByTongTien(sortDirection, pageable);
    }

    @GetMapping("/locDonHangTongHop")
    public ResponseEntity<Map<String, Object>> locDonHang(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String trangThaiDonHang,
            @RequestParam(required = false) String phuongThucThanhToan,
            @RequestParam(required = false) Integer trangThaiThanhToan,
            @RequestParam(required = false) String hinhThucBanHang,
            @RequestParam(defaultValue = "0") int pageDH,
            @RequestParam(defaultValue = "10") int sizeDH,
            @RequestParam(defaultValue = "0") int pageKM,
            @RequestParam(defaultValue = "10") int sizeKM) {
        Page<DonHang> pageDonHang = donHangService.boLocDonHang(keyword, trangThaiDonHang,
                phuongThucThanhToan, trangThaiThanhToan, hinhThucBanHang, pageDH, sizeDH);
        Map<String, Object> result = new HashMap<>();
        result.put("listDonHang", pageDonHang.getContent());
        result.put("trangHienTai", pageDonHang.getNumber());
        result.put("tongSoTrang", pageDonHang.getTotalPages());
        result.put("totalElements", pageDonHang.getTotalElements());
        result.put("listKhuyenMai", khuyenMaiService.getAllKhuyenMai(pageKM, sizeKM));
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateField(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            DonHang result = donHangService.updateFields(id, updates);
            return ResponseEntity.ok(result);
        } catch (IllegalStateException e) {
            // Trả về lỗi 409 với message rõ ràng khi hết hàng
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PatchMapping("/hoan-tien/{id}")
    public ResponseEntity<?> hoanTienDonHang(@PathVariable Long id) {
        Optional<DonHang> optional = donHangService.getDonHangByIdOptional(id);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy đơn hàng");
        }
        DonHang donHang = optional.get();
        if (!"Đã trả hàng".equals(donHang.getTrangThaiDonHang())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Chỉ hoàn tiền cho đơn hàng đã trả hàng");
        }
        donHang.setTrangThaiThanhToan(3); // 3 = Đã hoàn tiền
        donHang.setNgayUpdate(java.time.LocalDateTime.now());
        donHangService.save(donHang);
        return ResponseEntity.ok("Đã hoàn tiền cho đơn hàng");
    }

    @GetMapping("/nguoi-dung/{idNguoiDung}")
    public List<DonHang> getByNguoiDung(@PathVariable Integer idNguoiDung) {
        return donHangService.getDonHangByNguoiDung(idNguoiDung);
    }

    /**
     * Xác nhận đơn hàng với danh sách serial được chọn thủ công
     * Body: { idDonHang: Long, serials: [ { idChiTietDonHang, serialIds: [Long] } ] }
     */
    @PostMapping("/xac-nhan-serial")
    public ResponseEntity<?> xacNhanDonHangVoiSerial(@RequestBody Map<String, Object> payload) {
        Long idDonHang = Long.valueOf(payload.get("idDonHang").toString());
        List<Map<String, Object>> serials = (List<Map<String, Object>>) payload.get("serials");
        // Cập nhật trạng thái, ngày bán và idChiTietDonHang cho serial được chọn
        for (Map<String, Object> item : serials) {
            Long idChiTietDonHang = Long.valueOf(item.get("idChiTietDonHang").toString());
            List<Integer> serialIds = (List<Integer>) item.get("serialIds");
            logger.info("Xac nhan serial cho idChiTietDonHang: {} - serialIds: {}", idChiTietDonHang, serialIds);
            for (Integer serialId : serialIds) {
                Serial serial = serialRepository.findById(serialId).orElse(null);
                logger.info("Dang cap nhat serialId: {} cho idChiTietDonHang: {}", serialId, idChiTietDonHang);
                if (serial != null && "Còn hàng".equals(serial.getTrangThai())) {
                    serial.setTrangThai("Đã bán");
                    serial.setNgayBan(java.time.LocalDateTime.now());
                    serial.setIdChiTietDonHang(idChiTietDonHang);
                    serialRepository.save(serial);
                    // Cập nhật lại tồn kho cho biến thể này
                    if (serial.getIdSanPhamChiTiet() != null) {
                        sanPhamChiTietService.updateSoLuongTonKho(serial.getIdSanPhamChiTiet().getIdSanPhamChiTiet());
                    }
                } else {
                    logger.warn("Serial {} khong ton tai hoac khong o trang thai 'Còn hàng'", serialId);
                }
            }
        }
        // Chuyển trạng thái đơn hàng sang Đã xác nhận
        donHangService.updateFields(idDonHang, Map.of(
                "trangThaiDonHang", "Đã xác nhận",
                "ngayUpdate", java.time.LocalDateTime.now()
        ));
        return ResponseEntity.ok().body("Xác nhận đơn hàng và cập nhật serial thành công");
    }

    @PostMapping("/xac-nhan-don-hang/{id}")
    public ResponseEntity<?> xacNhanDonHang(@RequestParam Integer idNguoiDung, @PathVariable Long id) {
        if (!nguoiDungService.coQuyen(idNguoiDung, "Xác nhận đơn hàng")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền xác nhận đơn hàng");
        }
        // Cập nhật trạng thái đơn hàng sang Đã xác nhận
        DonHang donHang = donHangService.updateFields(id, Map.of(
                "trangThaiDonHang", "Đã xác nhận",
                "ngayUpdate", java.time.LocalDateTime.now()
        ));
        // Gửi email xác nhận cho khách hàng
        emailService.sendOrderConfirmation(donHang);
        return ResponseEntity.ok("Xác nhận đơn hàng thành công!");
    }

    @PostMapping("/dang-giao-don-hang/{id}")
    public ResponseEntity<?> dangGiaoDonHang(@RequestParam Integer idNguoiDung, @PathVariable Long id) {
        if (!nguoiDungService.coQuyen(idNguoiDung, "Đang giao đơn hàng")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền chuyển đơn hàng sang trạng thái Đang giao");
        }
        // ... logic chuyển trạng thái ...
        return ResponseEntity.ok("Đơn hàng đã chuyển sang trạng thái Đang giao!");
    }

//    @PostMapping("/hoan-thanh-don-hang/{id}")
//    public ResponseEntity<?> hoanThanhDonHang(@RequestParam Integer idNguoiDung, @PathVariable Long id) {
//        if (!nguoiDungService.coQuyen(idNguoiDung, "Hoàn thành đơn hàng")) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền hoàn thành đơn hàng");
//        }
//        // Cập nhật trạng thái đơn hàng sang Hoàn thành
//        // Logic trong updateFields sẽ tự động cập nhật trạng thái thanh toán thành "Đã thanh toán"
//        DonHang donHang = donHangService.updateFields(id, Map.of(
//                "trangThaiDonHang", "Hoàn thành",
//                "ngayUpdate", java.time.LocalDateTime.now()
//        ));
//        return ResponseEntity.ok("Đơn hàng đã hoàn thành!");
//    }

    @PostMapping("/huy-don-hang/{id}")
    public ResponseEntity<?> huyDonHang(@RequestParam Integer idNguoiDung, @PathVariable Long id) {
        if (!nguoiDungService.coQuyen(idNguoiDung, "Hủy đơn hàng")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền hủy đơn hàng");
        }
        // ... logic hủy đơn hàng ...
        return ResponseEntity.ok("Đơn hàng đã bị hủy!");
    }

    @GetMapping("/doanh-thu-khuyen-mai-hoan-thanh")
    public ResponseEntity<java.math.BigDecimal> getDoanhThuKhuyenMaiHoanThanh() {
        return ResponseEntity.ok(donHangService.tinhTongDoanhThuKhuyenMaiHoanThanh());
    }

    @GetMapping("/thong-ke-trang-thai")
    public ResponseEntity<Map<String, Object>> getThongKeTrangThai() {
        Map<String, Object> thongKe = new HashMap<>();
        thongKe.put("giaoThanhCong", donHangService.demDonHangTheoTrangThai("Hoàn thành"));
        thongKe.put("daHuy", donHangService.demDonHangTheoTrangThai("Đã hủy"));
        return ResponseEntity.ok(thongKe);
    }

    // check khuyen mai da su dung
    @GetMapping("/khuyen-mai-da-su-dung/{idKhuyenMai}")
    public ResponseEntity<List<NguoiDung>> getNguoiDungSuDungKhuyenMai(@PathVariable Integer idKhuyenMai) {
        List<NguoiDung> nguoiDungList = donHangService.getNguoiDungSuDungKhuyenMai(idKhuyenMai);
        return ResponseEntity.ok(nguoiDungList);
    }

    @GetMapping("/thong-ke-doanh-thu")
    public ResponseEntity<DoanhThuResponseDTO> thongKeDoanhThu(
            @RequestParam int year,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day) {
        DoanhThuResponseDTO result = donHangService.thongKeDoanhThu(year, status, month, day);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/top-san-pham-ban-chay")
    public ResponseEntity<List<TopSanPhamBanChayDTO>> getTopSanPhamBanChay(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "5") int limit) {
        List<TopSanPhamBanChayDTO> result = donHangService.getTopSanPhamBanChay(year, month, day, status, limit);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/thong-ke-trang-thai-don-hang")
    public ResponseEntity<List<ThongKeTrangThaiDonHangDTO>> thongKeTrangThaiDonHang(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day) {
        List<ThongKeTrangThaiDonHangDTO> result = donHangService.thongKeTrangThaiDonHang(year, month, day);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/top-khach-hang-online")
    public ResponseEntity<List<vn.fpoly.backend_datn.Response.TopKhachHangDTO>> topKhachHangOnline(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(donHangService.topKhachHangOnline(year, month, day, limit));
    }

    @GetMapping("/tong-tien-nhap")
    public ResponseEntity<Long> getTongTienNhap(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day) {
        long tongTienNhap = donHangService.tinhTongTienNhap(year, month, day);
        return ResponseEntity.ok(tongTienNhap);
    }







    @GetMapping("/hoa-don/{id}")
    public ResponseEntity<byte[]> xuatHoaDon(@PathVariable Long id) {
        try {
            byte[] bytes = donHangService.xuatHoaDonWord(id);

            // Build RFC 5987 compliant Content-Disposition header with UTF-8 filename
            java.nio.charset.Charset UTF8 = java.nio.charset.StandardCharsets.UTF_8;
            String prettyName = "Hóa đơn khách hàng " + id + ".docx";
            String asciiFallback = ("hoa-don-khach-hang-" + id + ".docx").replaceAll("\\s+", "-");
            String encoded = java.net.URLEncoder.encode(prettyName, UTF8).replace("+", "%20");
            String contentDisposition = "attachment; filename=\"" + asciiFallback + "\"; filename*=UTF-8''" + encoded;

            return ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                    .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/hoan-thanh-don-hang/{id}")
    public ResponseEntity<?> hoanThanhDonHang(@RequestParam Integer idNguoiDung, @PathVariable Long id) {
        if (!nguoiDungService.coQuyen(idNguoiDung, "Hoàn thành đơn hàng")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền hoàn thành đơn hàng");
        }

        // Kiểm tra nếu đơn hàng đang giao và chưa đủ 1 ngày
        DonHang donHang = donHangService.getDonHangById(id);
        if ("Đang giao".equals(donHang.getTrangThaiDonHang()) && donHang.getThoiGianDangGiao() != null) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime oneHourAgo = donHang.getThoiGianDangGiao().plusMinutes(1); // Test với 1 giờ thay vì 1 ngày
            if (now.isBefore(oneHourAgo)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Chỉ có thể hoàn thành đơn hàng sau 1 giờ kể từ khi bắt đầu giao hàng hoặc khi khách hàng xác nhận");
            }
        }

        // Cập nhật trạng thái đơn hàng sang Hoàn thành
        // Logic trong updateFields sẽ tự động cập nhật trạng thái thanh toán thành "Đã thanh toán"
        donHang = donHangService.updateFields(id, Map.of(
                "trangThaiDonHang", "Hoàn thành",
                "ngayUpdate", java.time.LocalDateTime.now()
        ));
        return ResponseEntity.ok("Đơn hàng đã hoàn thành!");
    }

    @PostMapping("/khach-xac-nhan-hoan-thanh/{id}")
    public ResponseEntity<?> khachXacNhanHoanThanh(@PathVariable Long id) {
        try {
            // Kiểm tra đơn hàng có tồn tại không
            DonHang donHang = donHangService.getDonHangById(id);
            if (donHang == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy đơn hàng");
            }

            // Kiểm tra trạng thái đơn hàng phải là "Đang giao"
            if (!"Đang giao".equals(donHang.getTrangThaiDonHang())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Chỉ có thể xác nhận hoàn thành đơn hàng khi trạng thái là 'Đang giao'");
            }

            // Cập nhật trạng thái đơn hàng sang Hoàn thành
            donHang = donHangService.updateFields(id, Map.of(
                    "trangThaiDonHang", "Hoàn thành",
                    "ngayUpdate", java.time.LocalDateTime.now()
            ));

            return ResponseEntity.ok("Đã xác nhận hoàn thành đơn hàng thành công!");
        } catch (Exception e) {
            logger.error("Lỗi khi khách hàng xác nhận hoàn thành đơn hàng: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Có lỗi xảy ra khi xác nhận hoàn thành đơn hàng");
        }
    }
}
