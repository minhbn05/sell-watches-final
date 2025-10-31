package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.fpoly.backend_datn.Entity.QuyenHan;
import vn.fpoly.backend_datn.Service.QuyenHanService;

import java.util.List;

@RestController
@RequestMapping("/api/quyen-han")
@CrossOrigin(origins = "http://localhost:5173")
public class QuyenHanController {

    @Autowired
    private QuyenHanService quyenHanService;
    @GetMapping("/hien-thi")
    public ResponseEntity<List<QuyenHan>> getAllQuyenHan() {
        return ResponseEntity.ok(quyenHanService.getAllQuyenHan());
    }
}