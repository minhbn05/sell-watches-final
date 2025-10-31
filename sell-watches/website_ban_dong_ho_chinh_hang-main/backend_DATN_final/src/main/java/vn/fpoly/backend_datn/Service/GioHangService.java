package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.GioHang;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Repository.GioHangRepository;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Response.GioHangResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GioHangService {

    @Autowired
    private GioHangRepository gioHangRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public GioHangResponse themVaoGioHang(Integer idNguoiDung, Integer idSanPhamChiTiet, Integer soLuong) {
        // Kiểm tra người dùng và sản phẩm chi tiết
        Optional<NguoiDung> nguoiDung = nguoiDungRepository.findById(idNguoiDung);
        Optional<SanPhamChiTiet> sanPhamChiTiet = sanPhamChiTietRepository.findById(idSanPhamChiTiet);

        if (!nguoiDung.isPresent() || !sanPhamChiTiet.isPresent()) {
            throw new RuntimeException("Không tìm thấy người dùng hoặc sản phẩm");
        }

        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
        Optional<GioHang> gioHangExist = gioHangRepository.findByNguoiDungAndSanPhamChiTiet(idNguoiDung, idSanPhamChiTiet);

        if (gioHangExist.isPresent()) {
            // Nếu đã có, cập nhật số lượng
            GioHang gioHang = gioHangExist.get();
            gioHang.setSoLuongMua(gioHang.getSoLuongMua() + soLuong);
            gioHang.setNgayUpdate(LocalDateTime.now());
            gioHang = gioHangRepository.save(gioHang);
            return convertToResponse(gioHang);
        } else {
            // Nếu chưa có, tạo mới
            GioHang gioHang = new GioHang();
            gioHang.setIdNguoiDung(nguoiDung.get());
            gioHang.setIdSanPhamChiTiet(sanPhamChiTiet.get());
            gioHang.setSoLuongMua(soLuong);
            gioHang.setNgayTao(LocalDateTime.now());
            gioHang.setNgayUpdate(LocalDateTime.now());
            gioHang.setTrangThai("ACTIVE");
            // Lưu giá tại thời điểm thêm vào giỏ hàng
            if (sanPhamChiTiet.get().getGiaKhuyenMai() != null) {
                gioHang.setGiaLucThem(sanPhamChiTiet.get().getGiaKhuyenMai());
            } else {
                gioHang.setGiaLucThem(sanPhamChiTiet.get().getGiaGoc());
            }
            gioHang = gioHangRepository.save(gioHang);
            return convertToResponse(gioHang);
        }
    }

    public List<GioHangResponse> layGioHangTheoNguoiDung(Integer idNguoiDung) {
        List<GioHang> gioHangList = gioHangRepository.findByNguoiDungId(idNguoiDung);
        return gioHangList.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public Long demSoLuongGioHang(Integer idNguoiDung) {
        return gioHangRepository.countByNguoiDungId(idNguoiDung);
    }

    public void xoaKhoiGioHang(Integer idGioHang) {
        gioHangRepository.deleteById(idGioHang);
    }

    public GioHangResponse capNhatSoLuong(Integer idGioHang, Integer soLuongMoi) {
        Optional<GioHang> gioHang = gioHangRepository.findById(idGioHang);
        if (gioHang.isPresent()) {
            GioHang gh = gioHang.get();
            gh.setSoLuongMua(soLuongMoi);
            gh.setNgayUpdate(LocalDateTime.now());
            gh = gioHangRepository.save(gh);
            return convertToResponse(gh);
        }
        throw new RuntimeException("Không tìm thấy giỏ hàng");
    }

    private GioHangResponse convertToResponse(GioHang gioHang) {
        GioHangResponse response = new GioHangResponse();
        response.setIdGioHang(gioHang.getIdGioHang());
        response.setIdSanPhamChiTiet(gioHang.getIdSanPhamChiTiet().getIdSanPhamChiTiet());
        response.setTenSanPham(gioHang.getIdSanPhamChiTiet().getIdSanPham().getTenSanPham());
        response.setHinhAnhMacDinh(gioHang.getIdSanPhamChiTiet().getHinhAnhMacDinh());
        response.setTenThuongHieu(gioHang.getIdSanPhamChiTiet().getIdSanPham().getIdThuongHieu().getTenThuongHieu());
        response.setLogo(gioHang.getIdSanPhamChiTiet().getIdSanPham().getIdThuongHieu().getLogo());
        response.setGiaKhuyenMai(gioHang.getGiaLucThem() != null ? gioHang.getGiaLucThem().doubleValue() : null);
        response.setSoLuongMua(gioHang.getSoLuongMua());
        response.setTrangThai(gioHang.getTrangThai());
        return response;
    }
} 