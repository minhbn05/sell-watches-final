package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.KhuyenMai;
import vn.fpoly.backend_datn.Repository.KhuyenMaiRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class KhuyenMaiService {

    @Autowired
    private KhuyenMaiRepository khuyenMaiRepository;
    
    @Autowired
    private NguoiDungService nguoiDungService;
    
    public Page<KhuyenMai> getAllKhuyenMai(int pageKM, int sizeKM) {
        Pageable pageable = PageRequest.of(pageKM, sizeKM);
//        return khuyenMaiRepository.findAllKhuyenMai(pageable);
        return khuyenMaiRepository.findAll(pageable);
    }
    // khi  thêm luu gọi tinh trang thai
    public KhuyenMai save(KhuyenMai khuyenMai) {
        khuyenMai.setNgayTao(LocalDateTime.now());
        khuyenMai.setTrangThai(
                tinhTrangThai(khuyenMai.getNgayBatDau(), khuyenMai.getNgayKetThuc())
        );
        return khuyenMaiRepository.save(khuyenMai);

    }

    public KhuyenMai update(Integer id, KhuyenMai khuyenMai) {
        KhuyenMai existing = khuyenMaiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi"));

        existing.setTenKhuyenMai(khuyenMai.getTenKhuyenMai());
        existing.setGiaTriKhuyenMai(khuyenMai.getGiaTriKhuyenMai());
        existing.setNgayBatDau(khuyenMai.getNgayBatDau());
        existing.setNgayKetThuc(khuyenMai.getNgayKetThuc());
        existing.setSoLuong(khuyenMai.getSoLuong());
        existing.setNgayUpdate(LocalDateTime.now());
        existing.setDieuKienApDung(khuyenMai.getDieuKienApDung());
        existing.setLoaiKhuyenMai(khuyenMai.getLoaiKhuyenMai());
        existing.setPhanLoaiKhachHang(khuyenMai.getPhanLoaiKhachHang());
        // Luôn tính lại trạng thái
        existing.setTrangThai(tinhTrangThai(existing.getNgayBatDau(), existing.getNgayKetThuc()));
        return khuyenMaiRepository.save(existing);
    }

    public void delete(Integer id) {
        if (!khuyenMaiRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy khuyến mãi");
        }
        khuyenMaiRepository.deleteById(id);
    }

        @Scheduled(cron = "0 * * * * ?") // Chạy mỗi phút
    public void capNhatTrangThaiKhuyenMai() {
        List<KhuyenMai> danhSach = khuyenMaiRepository.findAll();

        for (KhuyenMai km : danhSach) {
            String trangThaiHienTai = km.getTrangThai();
            String trangThaiMoi = tinhTrangThai(km.getNgayBatDau(), km.getNgayKetThuc());

            if (!Objects.equals(trangThaiHienTai, trangThaiMoi)) {
                km.setTrangThai(trangThaiMoi);
                khuyenMaiRepository.save(km);
            }
        }
    }
    // cập nhật trạng thái chuyển động trạng thái
    private String tinhTrangThai(LocalDateTime ngayBatDau, LocalDateTime ngayKetThuc) {
        LocalDateTime hienTai = LocalDateTime.now();

        if (hienTai.isBefore(ngayBatDau)) {
            return "Sắp diễn ra";
        } else if (!hienTai.isAfter(ngayKetThuc)) {
            return "Đang áp dụng";
        } else {
            return "Kết thúc";
        }
    }

    public Optional<KhuyenMai> findById(Integer id) {
        return khuyenMaiRepository.findById(id);
    }

    public Page<KhuyenMai> locKhuyenMai(
            String tenKhuyenMai,
            String trangThai,
            String nguoiSuDung,
            int pageKM, int sizeKM) {
        Pageable pageable = PageRequest.of(pageKM, sizeKM);
        return khuyenMaiRepository.boLocKhuyenMai(
                tenKhuyenMai,
                trangThai,
                nguoiSuDung,
                pageable
        );
    }

    /**
     * Kiểm tra xem khuyến mãi có áp dụng cho người dùng dựa trên phân loại khách hàng không
     * @param khuyenMai Khuyến mãi cần kiểm tra
     * @param idNguoiDung ID của người dùng
     * @return true nếu khuyến mãi áp dụng cho người dùng này
     */
    public boolean kiemTraKhuyenMaiApDungChoNguoiDung(KhuyenMai khuyenMai, Integer idNguoiDung) {
        // Nếu khuyến mãi không có phân loại khách hàng, áp dụng cho tất cả
        if (khuyenMai.getPhanLoaiKhachHang() == null || khuyenMai.getPhanLoaiKhachHang().isEmpty()) {
            return true;
        }
        
        // Lấy phân loại khách hàng của người dùng
        String phanLoaiNguoiDung = nguoiDungService.getPhanLoaiKhachHang(idNguoiDung);
        
        // Kiểm tra xem phân loại khách hàng có khớp không
        return khuyenMai.getPhanLoaiKhachHang().equals(phanLoaiNguoiDung);
    }

    /**
     * Lấy danh sách khuyến mãi áp dụng cho người dùng dựa trên phân loại khách hàng và tổng tiền đơn hàng
     * @param idNguoiDung ID của người dùng
     * @param orderTotal Tổng giá trị đơn hàng
     * @return Danh sách khuyến mãi áp dụng
     */
    public List<KhuyenMai> getKhuyenMaiApDungChoNguoiDung(Integer idNguoiDung, double orderTotal) {
        String phanLoaiNguoiDung = nguoiDungService.getPhanLoaiKhachHang(idNguoiDung);
        List<KhuyenMai> tatCaKhuyenMai = khuyenMaiRepository.findAll();
        return tatCaKhuyenMai.stream()
                .filter(km -> {
                    boolean trangThaiOk = "Đang áp dụng".equals(km.getTrangThai()) || "Sắp diễn ra".equals(km.getTrangThai());
                    return trangThaiOk;
                })
                .filter(km -> {
                    boolean phanLoaiOk = km.getPhanLoaiKhachHang() == null || 
                                       km.getPhanLoaiKhachHang().isEmpty() || 
                                       km.getPhanLoaiKhachHang().equals(phanLoaiNguoiDung);
                    return phanLoaiOk;
                })
                .filter(km -> {
                    // Check điều kiện áp dụng (giá trị đơn hàng tối thiểu)
                    try {
                        if (km.getDieuKienApDung() == null || km.getDieuKienApDung().isEmpty()) return true;
                        double minOrder = Double.parseDouble(km.getDieuKienApDung());
                        return orderTotal >= minOrder;
                    } catch (Exception e) {
                        return true; // Nếu không parse được thì bỏ qua điều kiện
                    }
                })
                .toList();
    }
}
