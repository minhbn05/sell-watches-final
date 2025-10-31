package vn.fpoly.backend_datn.Controller;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.QuyenHan;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Entity.ThuongHieu;
import vn.fpoly.backend_datn.Entity.VaiTro;
import vn.fpoly.backend_datn.Service.QuyenHanService;
import vn.fpoly.backend_datn.Service.VaiTroService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class VaiTroController {
    @Autowired
    private VaiTroService vaiTroService;

    @Autowired
    private QuyenHanService quyenHanService;

    @GetMapping("/hienThiDanhSachVaiTro")
    public Map<String, Object> hienThiDanhSachVaiTro(@RequestParam(name = "pageVT", defaultValue = "0") int pageVT,
                                                     @RequestParam(name = "sizeVT", defaultValue = "10") int sizeVT){
        Page<VaiTro> danhSachVaiTro = vaiTroService.getAllVaiTro(pageVT, sizeVT);
        Map<String, Object> result = new HashMap<>();
        result.put("listVaiTro", danhSachVaiTro.getContent());
        result.put("trangHienTai", danhSachVaiTro.getNumber());
        result.put("tongSoTrang", danhSachVaiTro.getTotalPages());
        result.put("totalElements", danhSachVaiTro.getTotalElements());
        return result;
    }

    @DeleteMapping("/xoaVaiTroTheoId/{idVaiTro}")
    public ResponseEntity<Void> xoaVaiTroTheoId(@PathVariable("idVaiTro") Integer idVaiTro){
        vaiTroService.xoaVaiTro(idVaiTro);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/themDanhSachVaiTro")
    public ResponseEntity<VaiTro> themVaiTroMoi(@RequestBody VaiTro vaiTro){
        VaiTro vaiTroMoi = vaiTroService.saveVaiTro(vaiTro);
        return ResponseEntity.status(HttpStatus.CREATED).body(vaiTroMoi);
    }

    @PutMapping("/vaiTroCapNhat/{idVaiTro}")
    public ResponseEntity<?> capNhatVaiTro(@PathVariable Integer idVaiTro, @RequestBody VaiTro vaiTro){
        try{
            vaiTro.setIdVaiTro(idVaiTro);
            vaiTroService.capNhatVaiTro(vaiTro);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // API lấy danh sách quyền hạn
    @GetMapping("/danhSachQuyenHan")
    public ResponseEntity<List<QuyenHan>> getDanhSachQuyenHan() {
        List<QuyenHan> danhSachQuyenHan = quyenHanService.getAllQuyenHan();
        return ResponseEntity.ok(danhSachQuyenHan);
    }

    // API lấy quyền hạn của vai trò
    @GetMapping("/vaiTro/{idVaiTro}/quyenHan")
    public ResponseEntity<List<QuyenHan>> getQuyenHanCuaVaiTro(@PathVariable Integer idVaiTro) {
        List<QuyenHan> quyenHanCuaVaiTro = vaiTroService.getQuyenHanCuaVaiTro(idVaiTro);
        return ResponseEntity.ok(quyenHanCuaVaiTro);
    }

    // API cập nhật quyền hạn cho vai trò
    @PutMapping("/vaiTro/{idVaiTro}/phanQuyen")
    public ResponseEntity<?> phanQuyenChoVaiTro(@PathVariable Integer idVaiTro,
                                                @RequestBody List<Integer> danhSachIdQuyenHan) {
        try {
            vaiTroService.phanQuyenChoVaiTro(idVaiTro, danhSachIdQuyenHan);
            return ResponseEntity.ok("Phân quyền thành công!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // API debug để kiểm tra dữ liệu
    @GetMapping("/debug/quyenHan")
    public ResponseEntity<Map<String, Object>> debugQuyenHan() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<QuyenHan> allQuyenHan = quyenHanService.getAllQuyenHan();
            result.put("totalQuyenHan", allQuyenHan.size());
            result.put("danhSachQuyenHan", allQuyenHan);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    // API kiểm tra chi tiết quyền hạn của vai trò
    @GetMapping("/debug/vaiTro/{idVaiTro}/quyenHan")
    public ResponseEntity<Map<String, Object>> debugVaiTroQuyenHan(@PathVariable Integer idVaiTro) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<QuyenHan> quyenHanCuaVaiTro = vaiTroService.getQuyenHanCuaVaiTro(idVaiTro);
            List<QuyenHan> allQuyenHan = quyenHanService.getAllQuyenHan();

            result.put("vaiTroId", idVaiTro);
            result.put("totalQuyenHan", allQuyenHan.size());
            result.put("quyenHanCuaVaiTro", quyenHanCuaVaiTro);
            result.put("soQuyenHanCuaVaiTro", quyenHanCuaVaiTro.size());
            result.put("allQuyenHan", allQuyenHan);
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }
}
