package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.DanhGiaSanPham;
import vn.fpoly.backend_datn.Response.DanhGiaSanPhamResponseDTO;
import vn.fpoly.backend_datn.Service.DanhGiaSanPhamService;
import java.util.List;

@RestController
public class DanhGiaSanPhamController {
    @Autowired
    private DanhGiaSanPhamService danhGiaSanPhamService;

    // Thêm đánh giá (mapping mới: nhận DTO hoặc các id, không nhận entity trực tiếp)
    @PostMapping("/api/danh-gia/them")
    public ResponseEntity<DanhGiaSanPham> themDanhGia(@RequestParam Integer idNguoiDung,
                                                     @RequestParam Integer idSanPhamChiTiet,
                                                     @RequestParam Long idChiTietDonHang,
                                                     @RequestParam Integer soSao,
                                                     @RequestParam String noiDung) {
        DanhGiaSanPham result = danhGiaSanPhamService.themDanhGia(idNguoiDung, idSanPhamChiTiet, idChiTietDonHang, soSao, noiDung);
        if (result == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(result);
    }

    // Duyệt đánh giá
    @PutMapping("/api/danh-gia/phe-duyet/{id}")
    public ResponseEntity<DanhGiaSanPham> pheDuyetDanhGia(@PathVariable Integer id, @RequestParam String trangThai) {
        DanhGiaSanPham result = danhGiaSanPhamService.pheDuyetDanhGia(id, trangThai);
        if (result == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(result);
    }

    // Lấy tất cả đánh giá
    @GetMapping("/api/danh-gia/tat-ca")
    public ResponseEntity<List<DanhGiaSanPham>> layTatCaDanhGia() {
        return ResponseEntity.ok(danhGiaSanPhamService.layTatCaDanhGia());
    }

    // Lấy đánh giá theo sản phẩm chi tiết
    @GetMapping("/api/danh-gia/san-pham-chi-tiet/{id}")
    public ResponseEntity<List<DanhGiaSanPham>> layTheoSanPhamChiTiet(@PathVariable Integer id) {
        return ResponseEntity.ok(danhGiaSanPhamService.layDanhGiaTheoSanPhamChiTiet(id));
    }

    // Lấy đánh giá theo trạng thái
    @GetMapping("/api/danh-gia/trang-thai")
    public ResponseEntity<List<DanhGiaSanPham>> layTheoTrangThai(@RequestParam String trangThai) {
        return ResponseEntity.ok(danhGiaSanPhamService.layDanhGiaTheoTrangThai(trangThai));
    }

    // API lấy danh sách đánh giá đã duyệt kèm thông tin tổng hợp cho 1 biến thể sản phẩm
    @GetMapping("/api/danh-gia/hien-thi/{idSanPhamChiTiet}")
    public ResponseEntity<List<DanhGiaSanPhamResponseDTO>> layDanhGiaHienThiTheoSanPhamChiTiet(@PathVariable Integer idSanPhamChiTiet) {
        return ResponseEntity.ok(danhGiaSanPhamService.layDanhGiaHienThiTheoSanPhamChiTiet(idSanPhamChiTiet));
    }

    // Tìm kiếm đánh giá theo tên sản phẩm, tên khách hàng, trạng thái phê duyệt, số sao, có phân trang
    @GetMapping("/api/danh-gia/tim-kiem-phan-trang")
    public ResponseEntity<Page<DanhGiaSanPham>> timKiemDanhGiaPhanTrang(@RequestParam(required = false) String tenSanPham,
                                                                       @RequestParam(required = false) String tenKhachHang,
                                                                       @RequestParam(required = false, name = "trangThaiPheDuyet") String trangThaiPheDuyet,
                                                                       @RequestParam(required = false) Integer soSao,
                                                                       @RequestParam(defaultValue = "0") int page,
                                                                       @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(danhGiaSanPhamService.timKiemDanhGiaPhanTrang(tenSanPham, tenKhachHang, trangThaiPheDuyet, soSao, pageable));
    }

    // Xóa đánh giá
    @DeleteMapping("/api/danh-gia/xoa/{id}")
    public ResponseEntity<Void> xoaDanhGia(@PathVariable Integer id) {
        danhGiaSanPhamService.xoaDanhGia(id);
        return ResponseEntity.ok().build();
    }
}
