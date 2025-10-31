package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.fpoly.backend_datn.Entity.SanPham;
// import vn.fpoly.backend_datn.Entity.SanPhamChiTiet; // Không sử dụng trực tiếp
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Service.*;
// import vn.fpoly.backend_datn.Response.ChiTietSanPhamResponse; // Không sử dụng
import org.springframework.core.io.Resource;
import vn.fpoly.backend_datn.Response.SanPhamVoiKhoangGiaResponse;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SanPhamController {
    @Autowired
    private DanhMucService danhMucService;
    @Autowired
    private ThuongHieuService thuongHieuService;
    @Autowired
    private BoMayService boMayService;
    @Autowired
    private SanPhamService sanPhamService;
    @Autowired
    private SanPhamRepository sanPhamRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;
    @Autowired
    private ExcelService excelService;

    @Autowired
    private MauSacService mauSacService;
    @Autowired
    private DayDeoService dayDeoService;
    @Autowired
    private NguoiDungService nguoiDungService;

    @GetMapping("/kiemTraTrungTenSanPham")
    public ResponseEntity<Map<String, Object>> kiemTraTrungTenSanPham(
            @RequestParam String tenSanPham,
            @RequestParam(required = false) Integer idSanPhamHienTai) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Kiểm tra trùng tên sản phẩm trong toàn bộ database
            boolean isDuplicate = false;
            String message = "";
            
            if (idSanPhamHienTai != null) {
                // Trường hợp cập nhật: kiểm tra trùng tên với sản phẩm khác
                isDuplicate = sanPhamRepository.existsByTenSanPhamAndIdSanPhamNot(tenSanPham, idSanPhamHienTai);
                if (isDuplicate) {
                    message = "Tên sản phẩm '" + tenSanPham + "' đã tồn tại trong hệ thống. Vui lòng chọn tên khác.";
                }
            } else {
                // Trường hợp tạo mới: kiểm tra trùng tên với bất kỳ sản phẩm nào
                isDuplicate = sanPhamRepository.existsByTenSanPham(tenSanPham);
                if (isDuplicate) {
                    message = "Tên sản phẩm '" + tenSanPham + "' đã tồn tại trong hệ thống. Vui lòng chọn tên khác.";
                }
            }
            
            response.put("success", true);
            response.put("isDuplicate", isDuplicate);
            response.put("message", message);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi khi kiểm tra tên sản phẩm: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/hienThiDanhSachSanPham")
    public Map<String, Object> hienThiDanhSachSanPham(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(defaultValue = "0") int pageTH,
                                                      @RequestParam(defaultValue = "10") int sizeTH,
                                                      @RequestParam(defaultValue = "0") int pageDM,
                                                      @RequestParam(defaultValue = "10") int sizeDM,
                                                      @RequestParam(defaultValue = "0") int pageBM,
                                                      @RequestParam(defaultValue = "10") int sizeBM) {
        Page<SanPham> pageSanPham = sanPhamService.getAllSanPham(page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("listSanPham", pageSanPham.getContent());
        result.put("trangHienTai", pageSanPham.getNumber());
        result.put("tongSoTrang", pageSanPham.getTotalPages());

        result.put("listThuongHieu", thuongHieuService.getAllThuongHieu(pageTH,sizeTH));
        result.put("listDanhMuc", danhMucService.getAllDanhMuc(pageDM, sizeDM));
        result.put("listBoMay", boMayService.getAllBoMay(pageBM, sizeBM));
        return result;
    }

    // API lấy thông tin sản phẩm chính
    @GetMapping("/chiTietSanPham/{idSanPham}")
    public ResponseEntity<SanPham> getSanPhamChinh(@PathVariable Integer idSanPham) {
        SanPham sanPham = sanPhamRepository.findById(idSanPham)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
        return ResponseEntity.ok(sanPham);
    }

    // API lấy danh sách biến thể (phân trang)
    @GetMapping("/chiTietSanPham/{idSanPham}/bienThe")
    public ResponseEntity<Map<String, Object>> getBienTheSanPham(
            @PathVariable Integer idSanPham,
            @RequestParam(defaultValue = "0") int pageSpct,
            @RequestParam(defaultValue = "5") int sizeSpct,
            @RequestParam(defaultValue = "0") int pageMS,
            @RequestParam(defaultValue = "10") int sizeMS,
            @RequestParam(defaultValue = "0") int pageDD,
            @RequestParam(defaultValue = "10") int sizeDD) {

        Page<SanPhamChiTiet> pageResult = sanPhamChiTietRepository.findBySanPhamId(
                idSanPham,
                PageRequest.of(pageSpct, sizeSpct)
        );

        Map<String, Object> response = new HashMap<>();
        response.put("listSanPhamChiTiet", pageResult.getContent());
        response.put("trangHienTaiSPCT", pageResult.getNumber());
        response.put("tongSoTrangSPCT", pageResult.getTotalPages());

        response.put("listMauSac", mauSacService.getAllMauSac(pageMS,sizeMS));
        response.put("listDayDeo", dayDeoService.getAllDayDeo(pageDD, sizeDD));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/xoaSanPhamTheoId/{idSanPham}")
    public ResponseEntity<Void> xoaSanPhamTheoId(@RequestParam Integer idNguoiDung, @PathVariable("idSanPham") Integer idSanPham){
        if (!nguoiDungService.nguoiDungCoQuyen(idNguoiDung, "Xóa sản phẩm")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        sanPhamService.deleteSanPham(idSanPham);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/themSanPhamMoi")
    public ResponseEntity<?> themSanPhamMoi(@RequestParam Integer idNguoiDung, @RequestBody SanPham sanPham){
        if (!nguoiDungService.nguoiDungCoQuyen(idNguoiDung, "Thêm sản phẩm")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền thêm sản phẩm");
        }
        
        // Kiểm tra trùng tên sản phẩm trước khi tạo
        if (sanPhamRepository.existsByTenSanPham(sanPham.getTenSanPham())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Tên sản phẩm '" + sanPham.getTenSanPham() + "' đã tồn tại trong hệ thống. Vui lòng chọn tên khác.");
        }
        
        SanPham sanPhamMoi = sanPhamService.saveSanPham(sanPham);
        return ResponseEntity.status(HttpStatus.CREATED).body(sanPhamMoi);
    }

    @PutMapping("/sanPhamCapNhat/{idSanPham}")
    public ResponseEntity<?> capNhatSanPham(@RequestParam Integer idNguoiDung, @PathVariable Integer idSanPham, @RequestBody SanPham sanPham){
        if (!nguoiDungService.nguoiDungCoQuyen(idNguoiDung, "Sửa sản phẩm")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền sửa sản phẩm");
        }
        
        try{
            // Kiểm tra trùng tên sản phẩm trước khi cập nhật (loại trừ sản phẩm hiện tại)
            if (sanPhamRepository.existsByTenSanPhamAndIdSanPhamNot(sanPham.getTenSanPham(), idSanPham)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Tên sản phẩm '" + sanPham.getTenSanPham() + "' đã tồn tại trong hệ thống. Vui lòng chọn tên khác.");
            }
            
            sanPham.setIdSanPham(idSanPham);
            sanPhamService.capNhatSanPham(sanPham);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @GetMapping("/locSanPhamTongHop")
    public ResponseEntity<Page<SanPham>> locSanPhamTongHop(
            @RequestParam(required = false) Integer idDanhMuc,
            @RequestParam(required = false) Integer idBoMay,
            @RequestParam(required = false) Integer idThuongHieu,
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                sanPhamService.locSanPhamTongHop(idDanhMuc, idBoMay,idThuongHieu, trangThai, page, size)
        );
    }

    @GetMapping("/timKiemSanPham")
    public ResponseEntity<Page<SanPham>> timKiemSanPhamChung(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                sanPhamService.timKiemSanPham(keyword, page, size)
        );
    }

    //Hiển thị danh sách sản phẩm theo trạng thái
    @GetMapping("/hienThiDanhSachTheoTrangThai")
    public Map<String, Object> hienThiDanhSachTheoTrangThai(@RequestParam(defaultValue = "0") int page1,
                                                      @RequestParam(defaultValue = "40") int size1,
                                                            @RequestParam(defaultValue = "0") int pageTH,
                                                            @RequestParam(defaultValue = "10") int sizeTH,
                                                            @RequestParam(defaultValue = "0") int pageDM,
                                                            @RequestParam(defaultValue = "10") int sizeDM,
                                                            @RequestParam(defaultValue = "0") int pageBM,
                                                            @RequestParam(defaultValue = "10") int sizeBM) {
        Page<SanPham> pageSanPhamTheoTrangThai = sanPhamService.danhSachSanPhamTheoTrangThai("Đang bán",page1, size1);
        
        // Tạo danh sách sản phẩm với khoảng giá
        List<SanPhamVoiKhoangGiaResponse> listSanPhamVoiKhoangGia = pageSanPhamTheoTrangThai.getContent().stream()
                .map(sanPham -> {
                    Map<String, BigDecimal> khoangGia = sanPhamChiTietService.getKhoangGiaSanPham(sanPham.getIdSanPham());
                    return new SanPhamVoiKhoangGiaResponse(
                            sanPham,
                            khoangGia.get("giaMin"),
                            khoangGia.get("giaMax")
                    );
                })
                .toList();
        
        Map<String, Object> result = new HashMap<>();
        result.put("listSanPhamTheoTrangThai", listSanPhamVoiKhoangGia);
        result.put("trangHienTaiTheoTrangThai", pageSanPhamTheoTrangThai.getNumber());
        result.put("tongSoTrangTheoTrangThai", pageSanPhamTheoTrangThai.getTotalPages());

        result.put("listThuongHieu", thuongHieuService.getAllThuongHieu(pageTH, sizeTH));
        result.put("listDanhMuc", danhMucService.getAllDanhMuc(pageDM, sizeDM));
        result.put("listBoMay", boMayService.getAllBoMay(pageBM, sizeBM));
        return result;
    }

    @GetMapping("/download-template")
    public ResponseEntity<Resource> downloadTemplate() {
        try {
            Resource resource = excelService.getTemplateFile();
            // RFC 5987 header with UTF-8 filename
            String prettyName = "danh sách đồng hồ.xlsx";
            String asciiFallback = "danh-sach-dong-ho.xlsx";
            String encoded = java.net.URLEncoder.encode(prettyName, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
            String contentDisposition = "attachment; filename=\"" + asciiFallback + "\"; filename*=UTF-8''" + encoded;
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/download-template-sp")
    public ResponseEntity<Resource> downloadTemplateSanPhamOnly() {
        try {
            Resource resource = excelService.getSanPhamTemplate();
            String prettyName = "template-san-pham.xlsx";
            String encoded = java.net.URLEncoder.encode(prettyName, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
            String contentDisposition = "attachment; filename=template-san-pham.xlsx; filename*=UTF-8''" + encoded;
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/download-template-spct")
    public ResponseEntity<Resource> downloadTemplateSpctOnly() {
        try {
            Resource resource = excelService.getSpctTemplate();
            String prettyName = "template-bien-the-san-pham.xlsx";
            String encoded = java.net.URLEncoder.encode(prettyName, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
            String contentDisposition = "attachment; filename=template-bien-the-san-pham.xlsx; filename*=UTF-8''" + encoded;
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/import-excel")
    public ResponseEntity<?> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = excelService.importExcel(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/import-excel-sp")
    public ResponseEntity<?> importExcelSanPham(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = excelService.importSanPhamExcel(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/import-excel-spct")
    public ResponseEntity<?> importExcelSpct(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = excelService.importSpctExcel(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    //Bên khách hàng
    @GetMapping("/locSanPhamBenKhachHangTongHop")
    public ResponseEntity<Map<String, Object>> locSanPhamBenKhachHangTongHop(
            @RequestParam(required = false) Integer idThuongHieu,
            @RequestParam(required = false) Integer idDanhMuc,
            @RequestParam(required = false) Integer idBoMay,
            @RequestParam(required = false) String chatLieuKinh,
            @RequestParam(required = false) String chatLieuThanMay,
            @RequestParam(required = false) String noiSanXuat,
            @RequestParam(required = false) String hinhDang,
            @RequestParam(required = false) String duongKinhMatSo,
            @RequestParam(required = false) Integer idDayDeo,
            @RequestParam(defaultValue = "0") int page1,
            @RequestParam(defaultValue = "40") int size1) {
        
        Page<SanPham> pageSanPham = sanPhamService.locSanPhamBenKhachHangTongHop(idThuongHieu,idDanhMuc,
                idBoMay, chatLieuKinh,
                chatLieuThanMay, noiSanXuat,
                hinhDang, duongKinhMatSo,
                idDayDeo
                ,page1, size1);
        
        // Tạo danh sách sản phẩm với khoảng giá
        List<SanPhamVoiKhoangGiaResponse> listSanPhamVoiKhoangGia = pageSanPham.getContent().stream()
                .map(sanPham -> {
                    Map<String, BigDecimal> khoangGia = sanPhamChiTietService.getKhoangGiaSanPham(sanPham.getIdSanPham());
                    return new SanPhamVoiKhoangGiaResponse(
                            sanPham,
                            khoangGia.get("giaMin"),
                            khoangGia.get("giaMax")
                    );
                })
                .toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", listSanPhamVoiKhoangGia);
        response.put("totalPages", pageSanPham.getTotalPages());
        response.put("number", pageSanPham.getNumber());
        response.put("size", pageSanPham.getSize());
        
        return ResponseEntity.ok(response);
    }


    // API lấy khoảng giá của sản phẩm
    @GetMapping("/khoangGiaSanPham/{idSanPham}")
    public ResponseEntity<Map<String, BigDecimal>> getKhoangGiaSanPham(@PathVariable Integer idSanPham) {
        Map<String, BigDecimal> khoangGia = sanPhamChiTietService.getKhoangGiaSanPham(idSanPham);
        return ResponseEntity.ok(khoangGia);
    }
}
