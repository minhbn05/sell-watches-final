package vn.fpoly.backend_datn.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.DonHangTam;
import vn.fpoly.backend_datn.Repository.DonHangTamRepository;

import java.util.Map;
import java.util.Optional;

@Service
public class DonHangTamService {
    
    @Autowired
    private DonHangTamRepository donHangTamRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Lưu thông tin đơn hàng tạm
    public String luuDonHangTam(Map<String, Object> thongTinDonHang) throws Exception {
        String maTam = "TMP" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        
        DonHangTam donHangTam = new DonHangTam();
        donHangTam.setMaTam(maTam);
        donHangTam.setThongTinDonHangJson(objectMapper.writeValueAsString(thongTinDonHang));
        donHangTam.setThoiGianTao(System.currentTimeMillis());
        donHangTam.setDaSuDung(false);
        
        donHangTamRepository.save(donHangTam);
        return maTam;
    }
    
    // Lấy thông tin đơn hàng tạm
    public Map<String, Object> layThongTinDonHangTam(String maTam) throws Exception {
        Optional<DonHangTam> optional = donHangTamRepository.findByMaTam(maTam);
        if (optional.isPresent()) {
            DonHangTam donHangTam = optional.get();
            if (!donHangTam.isDaSuDung()) {
                return objectMapper.readValue(donHangTam.getThongTinDonHangJson(), Map.class);
            }
        }
        return null;
    }
    
    // Đánh dấu đã sử dụng
    public void danhDauDaSuDung(String maTam) {
        Optional<DonHangTam> optional = donHangTamRepository.findByMaTam(maTam);
        if (optional.isPresent()) {
            DonHangTam donHangTam = optional.get();
            donHangTam.setDaSuDung(true);
            donHangTamRepository.save(donHangTam);
        }
    }
    
    // Xóa đơn hàng tạm đã hết hạn (chạy định kỳ)
    @Scheduled(fixedRate = 300000) // Chạy mỗi 5 phút
    public void xoaDonHangTamHetHan() {
        long thoiGianHan = System.currentTimeMillis() - (30 * 60 * 1000); // 30 phút trước
        var expiredOrders = donHangTamRepository.findExpiredOrders(thoiGianHan);
        donHangTamRepository.deleteAll(expiredOrders);
    }
} 