package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import vn.fpoly.backend_datn.Entity.DanhGiaSanPham;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Repository.ChiTietDonHangRepository;
import vn.fpoly.backend_datn.Repository.DanhGiaSanPhamRepository;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Response.DanhGiaSanPhamResponseDTO;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DanhGiaSanPhamService {
    @Autowired
    private DanhGiaSanPhamRepository danhGiaSanPhamRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;
    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    public List<DanhGiaSanPham> layTatCaDanhGia() {
        return danhGiaSanPhamRepository.findAll();
    }

    public List<DanhGiaSanPham> layDanhGiaTheoSanPhamChiTiet(Integer idSanPhamChiTiet) {
        SanPhamChiTiet spct = sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
        if (spct == null) return List.of();
        return danhGiaSanPhamRepository.findBySanPhamChiTiet(spct);
    }

    public List<DanhGiaSanPham> layDanhGiaTheoTrangThai(String trangThai) {
        return danhGiaSanPhamRepository.findByTrangThaiPheDuyet(trangThai);
    }

    public Optional<DanhGiaSanPham> layDanhGiaTheoId(Integer id) {
        return danhGiaSanPhamRepository.findById(id);
    }

    public DanhGiaSanPham pheDuyetDanhGia(Integer id, String trangThai) {
        Optional<DanhGiaSanPham> opt = danhGiaSanPhamRepository.findById(id);
        if (opt.isPresent()) {
            DanhGiaSanPham danhGia = opt.get();
            danhGia.setTrangThaiPheDuyet(trangThai);
            danhGia.setNgaySua(new Date());
            return danhGiaSanPhamRepository.save(danhGia);
        }
        return null;
    }

    public void xoaDanhGia(Integer id) {
        danhGiaSanPhamRepository.deleteById(id);
    }

    public List<DanhGiaSanPhamResponseDTO> layDanhGiaHienThiTheoSanPhamChiTiet(Integer idSanPhamChiTiet) {
        System.out.println("[DEBUG] Gọi lấy đánh giá hiển thị cho idSanPhamChiTiet: " + idSanPhamChiTiet);
        List<Object[]> nativeResult = danhGiaSanPhamRepository.getAllDanhGiaSanPhamResponseByIdSanPhamChiTietNative(idSanPhamChiTiet);
        System.out.println("[DEBUG][NATIVE] Số lượng đánh giá native trả về: " + nativeResult.size());
        for (Object[] row : nativeResult) {
            System.out.println("[DEBUG][NATIVE] Đánh giá: id=" + row[0] + ", sản phẩm=" + row[1] + ", người dùng=" + row[2]);
        }
        List<DanhGiaSanPhamResponseDTO> result = new java.util.ArrayList<>();
        for (Object[] row : nativeResult) {
            DanhGiaSanPhamResponseDTO dto = new DanhGiaSanPhamResponseDTO(
                    ((Number) row[0]).intValue(), // idDanhGia
                    (String) row[1],              // tenSanPham
                    (String) row[2],              // tenNguoiDung
                    row[3] != null ? ((Number) row[3]).intValue() : null, // soSao
                    (String) row[4],              // noiDung
                    (String) row[5],              // trangThaiPheDuyet
                    row[6] != null ? ((Number) row[6]).intValue() : null, // soLuongMua
                    row[7] != null ? new java.math.BigDecimal(row[7].toString()) : null, // tongTienMotSanPham
                    row[8] != null ? (Date) row[8] : null, // ngayTao
                    row[9] != null ? new java.math.BigDecimal(row[9].toString()) : null, // giaBan
                    row[10] != null ? (String) row[10] : ""
            );
            result.add(dto);
        }
        System.out.println("[DEBUG] Số lượng đánh giá trả về: " + result.size());
        for (DanhGiaSanPhamResponseDTO dto : result) {
            System.out.println("[DEBUG] Đánh giá: " + dto.getIdDanhGia() + ", Sản phẩm: " + dto.getTenSanPham() + ", Người dùng: " + dto.getTenNguoiDung());
        }
        return result;
    }

    public DanhGiaSanPham themDanhGia(Integer idNguoiDung, Integer idSanPhamChiTiet, Long idChiTietDonHang, Integer soSao, String noiDung) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(idNguoiDung).orElse(null);
        SanPhamChiTiet sanPhamChiTiet = sanPhamChiTietRepository.findById(idSanPhamChiTiet).orElse(null);
        ChiTietDonHang chiTietDonHang = chiTietDonHangRepository.findById(idChiTietDonHang).orElse(null);
        if (nguoiDung == null || sanPhamChiTiet == null || chiTietDonHang == null) return null;
        // Kiểm tra đã tồn tại đánh giá cho chi tiết đơn hàng này chưa
        if (danhGiaSanPhamRepository.findByChiTietDonHang(chiTietDonHang).isPresent()) {
            return null;
        }
        DanhGiaSanPham danhGia = new DanhGiaSanPham();
        danhGia.setNguoiDung(nguoiDung);
        danhGia.setSanPhamChiTiet(sanPhamChiTiet);
        danhGia.setChiTietDonHang(chiTietDonHang);
        danhGia.setSoSao(soSao);
        danhGia.setNoiDung(noiDung);
        danhGia.setNgayTao(new Date());
        danhGia.setTrangThaiPheDuyet("Chờ duyệt");
        return danhGiaSanPhamRepository.save(danhGia);
    }

    public Page<DanhGiaSanPham> timKiemDanhGiaPhanTrang(String tenSanPham, String tenKhachHang, String trangThaiPheDuyet, Integer soSao, Pageable pageable) {
        return danhGiaSanPhamRepository.searchByFilter(
                tenSanPham,
                tenKhachHang,
                trangThaiPheDuyet,
                soSao,
                pageable
        );
    }
}
