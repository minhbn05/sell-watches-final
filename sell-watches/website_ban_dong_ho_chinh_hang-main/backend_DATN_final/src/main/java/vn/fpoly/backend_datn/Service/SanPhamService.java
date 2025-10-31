package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;


@Service
public class SanPhamService {
    @Autowired
    private SanPhamRepository sanPhamRepository;
    
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private SerialRepository serialRepository;

    public SanPhamService(SanPhamRepository sanPhamRepository){
        this.sanPhamRepository = sanPhamRepository;
    }

    public Page<SanPham> getAllSanPham(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        Page<SanPham> p = sanPhamRepository.danhSachSanPham(pageable);
        // Đồng bộ trạng thái theo tồn kho thực tế (serial)
        p.getContent().forEach(sp -> capNhatTrangThaiTheoTonKho(sp.getIdSanPham()));
        return p;
    }
    public void deleteSanPham(Integer idSanPham){
        sanPhamRepository.deleteById(idSanPham);
    }

    public SanPham saveSanPham(SanPham sanPham){
        return sanPhamRepository.save(sanPham);
    }
    public void capNhatSanPham(SanPham sanPham){
        // Nếu tổng serial "Còn hàng" = 0 VÀ đã có bán (>0) -> set trạng thái "Hết hàng"; ngược lại giữ nguyên trạng thái gửi lên
        try {
            Integer idSanPham = sanPham.getIdSanPham();
            if (idSanPham != null) {
                Long soConHang = serialRepository.countBySanPhamIdAndTrangThai(idSanPham, "Còn hàng");
                Long soDaBan = serialRepository.countBySanPhamIdAndTrangThai(idSanPham, "Đã bán");
                
                // Chỉ thay đổi trạng thái khi thực sự cần thiết
                if (soConHang != null && soConHang == 0L && soDaBan != null && soDaBan > 0L) {
                    // Hết hàng: không còn serial "Còn hàng" và đã có bán
                    sanPham.setTrangThai("Hết hàng");
                }
                // Các trường hợp khác giữ nguyên trạng thái gửi lên
            }
        } catch (Exception ignored) {}
        sanPhamRepository.save(sanPham);
    }

    public void capNhatTrangThaiTheoTonKho(Integer idSanPham) {
        if (idSanPham == null) return;
        SanPham sp = sanPhamRepository.findById(idSanPham).orElse(null);
        if (sp == null) return;
        Long soConHang = serialRepository.countBySanPhamIdAndTrangThai(idSanPham, "Còn hàng");
        Long soDaBan = serialRepository.countBySanPhamIdAndTrangThai(idSanPham, "Đã bán");
        String newStatus;
        
        if (soConHang != null && soConHang > 0L) {
            // Còn hàng: có serial "Còn hàng"
            newStatus = "Đang bán";
        } else if (soConHang != null && soConHang == 0L && soDaBan != null && soDaBan > 0L) {
            // Hết hàng: không còn serial "Còn hàng" và đã có bán
            newStatus = "Hết hàng";
        } else {
            // Chưa có bán lần nào hoặc không có serial: giữ nguyên trạng thái hiện tại
            newStatus = sp.getTrangThai();
        }
        
        if (!newStatus.equals(sp.getTrangThai())) {
            sp.setTrangThai(newStatus);
            sanPhamRepository.save(sp);
        }
    }

    public Page<SanPham> locSanPhamTongHop(Integer idDanhMuc, Integer idBoMay, Integer idThuongHieu, String trangThai, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return sanPhamRepository.locSanPhamTongHop(idDanhMuc, idBoMay, idThuongHieu,trangThai, pageable);
    }

    public Page<SanPham> timKiemSanPham(String keyword, int page1, int size1){
        Pageable pageable = PageRequest.of(page1, size1);
        return sanPhamRepository.timKiemSanPham(keyword, pageable);
    }
    public Page<SanPham> danhSachSanPhamTheoTrangThai(String trangThai, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return sanPhamRepository.danhSachSanPhamTheoTrangThai(trangThai, pageable);
    }

    public Page<SanPham> locSanPhamBenKhachHangTongHop( Integer idThuongHieu,Integer idDanhMuc,Integer idBoMay,
                                                        String chatLieuKinh,String chatLieuThanMay,String noiSanXuat,
                                                        String hinhDang, String duongKinhMatSo,Integer idDayDeo,int page1, int size1){
        Pageable pageable = PageRequest.of(page1, size1);
        return sanPhamRepository.locSanPhamBenKhachHangTongHop("Đang bán",idThuongHieu,
                idDanhMuc, idBoMay, chatLieuKinh, chatLieuThanMay,
                noiSanXuat, hinhDang, duongKinhMatSo, idDayDeo,pageable);
    }

}