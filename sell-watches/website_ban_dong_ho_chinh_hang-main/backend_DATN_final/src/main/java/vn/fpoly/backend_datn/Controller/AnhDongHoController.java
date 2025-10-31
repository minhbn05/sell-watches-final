package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.AnhDongHo;
import vn.fpoly.backend_datn.Service.AnhDongHoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/anh-dong-ho")
public class AnhDongHoController {
    @Autowired
    private AnhDongHoService anhDongHoService;

    @PostMapping("/them-nhieu")
    public ResponseEntity<List<AnhDongHo>> themNhieuAnh(@RequestBody Map<String, Object> payload) {
        Integer idSanPhamChiTiet = (Integer) payload.get("idSanPhamChiTiet");
        List<String> danhSachAnh = (List<String>) payload.get("danhSachAnh");
        List<AnhDongHo> ketQua = anhDongHoService.themNhieuAnh(idSanPhamChiTiet, danhSachAnh);
        return ResponseEntity.ok(ketQua);
    }

    @GetMapping("/{idSanPhamChiTiet}")
    public ResponseEntity<List<AnhDongHo>> getAnhBySanPhamChiTiet(@PathVariable Integer idSanPhamChiTiet) {
        List<AnhDongHo> list = anhDongHoService.getByIdSanPhamChiTiet(idSanPhamChiTiet);
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/{idAnhDongHo}")
    public ResponseEntity<Void> xoaAnhDongHo(@PathVariable Integer idAnhDongHo) {
        anhDongHoService.xoaAnhDongHo(idAnhDongHo);
        return ResponseEntity.noContent().build();
    }
}