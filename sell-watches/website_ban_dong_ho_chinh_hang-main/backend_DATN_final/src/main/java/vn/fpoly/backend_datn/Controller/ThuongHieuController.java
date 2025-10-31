package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.ThuongHieu;
import vn.fpoly.backend_datn.Service.ThuongHieuService;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ThuongHieuController {
    @Autowired
    private ThuongHieuService thuongHieuService;

    @GetMapping("/hienThiDanhSachThuongHieu")
    public Map<String, Object> hienThiDanhSachThuongHieu(@RequestParam(name = "pageTH", defaultValue = "0") int pageTH,
                                                         @RequestParam(name = "sizeTH", defaultValue = "10") int sizeTH){
        Page<ThuongHieu> danhSachThuongHieu = thuongHieuService.getAllThuongHieu(pageTH, sizeTH);
        Map<String, Object> result = new HashMap<>();
        result.put("listThuongHieu", danhSachThuongHieu.getContent());
        result.put("trangHienTai", danhSachThuongHieu.getNumber());
        result.put("tongSoTrang", danhSachThuongHieu.getTotalPages());
        result.put("totalElements", danhSachThuongHieu.getTotalElements());
        result.put("usageCounts", thuongHieuService.getUsageCounts());
        return result;
    }
    @GetMapping("/danhSachThuongHieuNoiTieng")
    public Map<String, Object> danhSachThuongHieuNoiTieng(@RequestParam(name = "page", defaultValue = "0") int page,
                                                          @RequestParam(name = "size", defaultValue = "12") int size){
        Page<ThuongHieu> danhSachThuongHieuNoiTieng = thuongHieuService.danhSachThuongHieuTheoLoai("Thương hiệu nổi tiếng", page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("listThuongHieuNoiTieng", danhSachThuongHieuNoiTieng.getContent());
        result.put("trangHienTaiNoiTieng", danhSachThuongHieuNoiTieng.getNumber());
        result.put("tongSoTrangNoiTieng", danhSachThuongHieuNoiTieng.getTotalPages());
        return result;
    }
    @GetMapping("/danhSachThuongHieuXaXi")
    public Map<String, Object> danhSachThuongHieuXaXi(@RequestParam(name = "page", defaultValue = "0") int page,
                                                      @RequestParam(name = "size", defaultValue = "12") int size){
        Page<ThuongHieu> danhSachThuongHieuXaXi = thuongHieuService.danhSachThuongHieuTheoLoai("Thương hiệu xa xỉ", page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("listThuongHieuXaXi", danhSachThuongHieuXaXi.getContent());
        result.put("trangHienTaiXaXi", danhSachThuongHieuXaXi.getNumber());
        result.put("tongSoTrangXaXi", danhSachThuongHieuXaXi.getTotalPages());
        return result;
    }
    @PostMapping("/themThuongHieuMoi")
    public ResponseEntity<ThuongHieu> themThuongHieuMoi(@RequestBody ThuongHieu thuongHieu){
        ThuongHieu thuongHieuMoi = thuongHieuService.saveThuongHieu(thuongHieu);
        return ResponseEntity.status(HttpStatus.CREATED).body(thuongHieuMoi);
    }

    @PutMapping("/thuongHieuCapNhat/{idThuongHieu}")
    public ResponseEntity<?> capNhatThuongHieu(@PathVariable Integer idThuongHieu, @RequestBody ThuongHieu thuongHieu){
        try{
            thuongHieu.setIdThuongHieu(idThuongHieu);
            thuongHieuService.capNhatThuongHieu(thuongHieu);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaThuongHieuTheoId/{idThuongHieu}")
    public ResponseEntity<Void> xoaThuongHieuTheoId(@PathVariable("idThuongHieu") Integer idThuongHieu){
        thuongHieuService.deleteThuongHieu(idThuongHieu);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/locThuongHieuTongHop")
    public ResponseEntity<Map<String, Object>> locThuongHieuTongHop(
            @RequestParam(required = false) String tenThuongHieu,
            @RequestParam(required = false) String xuatXu,
            @RequestParam(defaultValue = "0") int pageTH,
            @RequestParam(defaultValue = "10") int sizeTH) {

        Page<ThuongHieu> pageThuongHieu = thuongHieuService.locThuongHieuTongHop(tenThuongHieu, xuatXu,pageTH, sizeTH);
        Map<String, Object> result = new HashMap<>();
        result.put("listThuongHieu", pageThuongHieu.getContent());
        result.put("trangHienTai", pageThuongHieu.getNumber());
        result.put("tongSoTrang", pageThuongHieu.getTotalPages());
        result.put("totalElements", pageThuongHieu.getTotalElements());
        return ResponseEntity.ok(result);
    }


}
