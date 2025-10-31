package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;
// import vn.fpoly.backend_datn.Repository.SanPhamRepository; // Không sử dụng

import java.math.BigDecimal;
import java.util.HashMap;
// import java.util.List; // Không sử dụng
import java.util.Map;

@Service
public class SanPhamChiTietService {
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private SerialRepository serialRepository;

    public SanPhamChiTietService(SanPhamChiTietRepository sanPhamChiTietRepository){
        this.sanPhamChiTietRepository= sanPhamChiTietRepository;
    }

    public Page<SanPhamChiTiet> getAllSanPhamChiTiet(int pageSpct, int sizeSpct){
        Pageable pageable = PageRequest.of(pageSpct, sizeSpct);
        Page<SanPhamChiTiet> page = sanPhamChiTietRepository.danhSachSanPhamChiTiet(pageable);
        // Tính tồn kho động dựa vào serial còn hàng
        page.getContent().forEach(spct -> {
            long tonKho = serialRepository
                    .countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(spct.getIdSanPhamChiTiet(), "Còn hàng");
            spct.setSoLuongTonKho((int) tonKho);
            // Đồng bộ trạng thái theo tồn kho và lượng đã bán
            capNhatTrangThaiTheoTonKho(spct.getIdSanPhamChiTiet());
        });
        return page;
    }
    public SanPhamChiTiet themSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet){
        return sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    public SanPhamChiTiet capNhatSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet){
        return sanPhamChiTietRepository.save(sanPhamChiTiet);
    }

    public void xoaSanPhamChiTiet(Integer idSanPhamChiTiet){
        sanPhamChiTietRepository.deleteById(idSanPhamChiTiet);
    }

    public Map<String, BigDecimal> getKhoangGiaSanPham(Integer idSanPham) {
        Map<String, BigDecimal> result = new HashMap<>();
        BigDecimal minGia = sanPhamChiTietRepository.findMinGiaKhuyenMaiBySanPhamId(idSanPham);
        BigDecimal maxGia = sanPhamChiTietRepository.findMaxGiaKhuyenMaiBySanPhamId(idSanPham);
        
        result.put("giaMin", minGia);
        result.put("giaMax", maxGia);
        
        return result;
    }

    public Page<SanPhamChiTiet> locTongHopSPCT(Integer idSanPham, BigDecimal giaMin, BigDecimal giaMax, Integer idMauSac,Integer idDayDeo, int pageSpct, int sizeSpct) {
        Pageable pageable = PageRequest.of(pageSpct, sizeSpct);
        return sanPhamChiTietRepository.locSanPhamChiTietTheoKhoangGia(
                idSanPham,
                giaMin != null ? giaMin : null,
                giaMax != null ? giaMax : null,
                idMauSac, idDayDeo,
                pageable
        );
    }

    public SanPhamChiTiet themSanPhamChiTietVaSerial(SanPhamChiTiet sanPhamChiTiet, java.util.List<String> serialList) {
        SanPhamChiTiet saved = sanPhamChiTietRepository.save(sanPhamChiTiet);
        if (serialList != null) {
            for (String soSerial : serialList) {
                Serial serial = new Serial();
                serial.setIdSanPhamChiTiet(saved);
                serial.setSoSerial(soSerial);
                serial.setTrangThai("Còn hàng");
                serialRepository.save(serial);
            }
        }
        // Cập nhật lại tồn kho sau khi thêm serial
        updateSoLuongTonKho(saved.getIdSanPhamChiTiet());
        return saved;
    }

    // Cập nhật biến thể và danh sách serial (chỉ xóa/thêm serial chưa bán)
    public void capNhatSanPhamChiTietVaSerial(SanPhamChiTiet sanPhamChiTiet, java.util.List<String> serialList) {
        sanPhamChiTietRepository.save(sanPhamChiTiet);
        if (serialList != null) {
            // Lấy danh sách serial hiện tại của biến thể
            java.util.List<vn.fpoly.backend_datn.Entity.Serial> serials = serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTiet(sanPhamChiTiet.getIdSanPhamChiTiet());
            // Xóa serial không còn trong serialList (và chưa bán)
            for (vn.fpoly.backend_datn.Entity.Serial s : serials) {
                if (!serialList.contains(s.getSoSerial()) && !"Đã bán".equals(s.getTrangThai())) {
                    serialRepository.delete(s);
                }
            }
            // Thêm serial mới
            for (String soSerial : serialList) {
                boolean exists = serials.stream().anyMatch(s -> s.getSoSerial().equals(soSerial));
                if (!exists) {
                    vn.fpoly.backend_datn.Entity.Serial serial = new vn.fpoly.backend_datn.Entity.Serial();
                    serial.setIdSanPhamChiTiet(sanPhamChiTiet);
                    serial.setSoSerial(soSerial);
                    serial.setTrangThai("Còn hàng");
                    serialRepository.save(serial);
                }
            }
        }
        // Cập nhật lại tồn kho sau khi cập nhật serial
        updateSoLuongTonKho(sanPhamChiTiet.getIdSanPhamChiTiet());
    }

    // Hàm cập nhật lại số lượng tồn kho dựa trên serial còn hàng
    public void updateSoLuongTonKho(Integer idSanPhamChiTiet) {
        int tonKho = serialRepository
                .countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idSanPhamChiTiet, "Còn hàng")
                .intValue();
        sanPhamChiTietRepository.findById(idSanPhamChiTiet).ifPresent(spct -> {
            spct.setSoLuongTonKho(tonKho);
            sanPhamChiTietRepository.save(spct);
            capNhatTrangThaiTheoTonKho(idSanPhamChiTiet);
        });
    }

    /**
     * Đồng bộ trạng thái của biến thể theo tồn kho thực tế và số đã bán
     * - Nếu còn hàng > 0 → Còn hàng
     * - Nếu còn hàng = 0 và đã bán > 0 → Hết hàng
     * - Nếu còn hàng = 0 và đã bán = 0 → giữ Còn hàng (không ép Hết hàng)
     */
    public void capNhatTrangThaiTheoTonKho(Integer idSanPhamChiTiet) {
        if (idSanPhamChiTiet == null) return;
        sanPhamChiTietRepository.findById(idSanPhamChiTiet).ifPresent(spct -> {
            long soConHang = serialRepository
                    .countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idSanPhamChiTiet, "Còn hàng");
            long soDaBan = serialRepository
                    .countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idSanPhamChiTiet, "Đã bán");
            String newStatus;
            if (soConHang > 0) newStatus = "Còn hàng";
            else if (soConHang == 0 && soDaBan > 0) newStatus = "Hết hàng";
            else newStatus = "Còn hàng"; // chưa bán lần nào
            if (newStatus != null && !newStatus.equals(spct.getTrangThai())) {
                spct.setTrangThai(newStatus);
                sanPhamChiTietRepository.save(spct);
            }
        });
    }
}
