package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.AnhDongHo;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Repository.AnhDongHoRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AnhDongHoService {
    @Autowired
    private AnhDongHoRepository anhDongHoRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public List<AnhDongHo> themNhieuAnh(Integer idSanPhamChiTiet, List<String> danhSachAnh) {
        SanPhamChiTiet spct = sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
        if (spct == null) return new ArrayList<>();
        List<AnhDongHo> ketQua = new ArrayList<>();
        for (String tenAnh : danhSachAnh) {
            AnhDongHo anh = new AnhDongHo();
            anh.setDuongDanUrl(tenAnh);
            anh.setIdSanPhamChiTiet(spct);
            anh.setNgayTao(LocalDateTime.now());
            anh.setNgayUpdate(LocalDateTime.now());
            ketQua.add(anhDongHoRepository.save(anh));
        }
        return ketQua;
    }

    public List<AnhDongHo> getByIdSanPhamChiTiet(Integer idSanPhamChiTiet) {
        return anhDongHoRepository.findByIdSanPhamChiTiet_IdSanPhamChiTiet(idSanPhamChiTiet);
    }

    public void xoaAnhDongHo(Integer idAnhDongHo) {
        anhDongHoRepository.deleteById(idAnhDongHo);
    }
}