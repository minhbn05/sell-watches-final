package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import vn.fpoly.backend_datn.Repository.ChiTietDonHangRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Entity.Serial;

import java.util.List;

@Service
public class ChiTietDonHangService {
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;

    @Autowired
    private SerialRepository serialRepository;

    public ChiTietDonHang createChiTietDonHang(ChiTietDonHang chiTietDonHang) {
        return chiTietDonHangRepository.save(chiTietDonHang);
    }

    public List<ChiTietDonHang> getChiTietDonHangByDonHangId(Long idDonHang) {
        List<ChiTietDonHang> list = chiTietDonHangRepository.findAll().stream()
            .filter(ct -> ct.getDonHang() != null && ct.getDonHang().getIdDonHang().equals(idDonHang))
            .toList();
        // Bổ sung serials đã bán cho từng chi tiết đơn hàng
        for (ChiTietDonHang ctdh : list) {
            Long idChiTietDonHang = ctdh.getIdChiTietDonHang();
            java.util.List<Serial> serialList = serialRepository.findByIdChiTietDonHangAndTrangThai(idChiTietDonHang, "Đã bán");
            java.util.List<String> serials = serialList.stream().map(Serial::getSoSerial).toList();
            try {
                java.lang.reflect.Field f = ctdh.getClass().getDeclaredField("serials");
                f.setAccessible(true);
                f.set(ctdh, serials);
            } catch (Exception e) {
                // Nếu chưa có field serials, thêm động
                try {
                    java.lang.reflect.Field f = ctdh.getClass().getSuperclass().getDeclaredField("serials");
                    f.setAccessible(true);
                    f.set(ctdh, serials);
                } catch (Exception ignore) {}
            }
        }
        return list;
    }

    public ChiTietDonHang updateChiTietDonHang(Long idChiTietDonHang, ChiTietDonHang chiTietDonHang) {
        if (chiTietDonHangRepository.existsById(idChiTietDonHang)) {
            chiTietDonHang.setIdChiTietDonHang(idChiTietDonHang);
            return chiTietDonHangRepository.save(chiTietDonHang);
        }
        return null;
    }
    public void deleteChiTietDonHang(Long idChiTietDonHang) {
        chiTietDonHangRepository.deleteById(idChiTietDonHang);
    }
}
