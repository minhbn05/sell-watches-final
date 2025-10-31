package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.KhachLe;
import vn.fpoly.backend_datn.Repository.KhachLeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class KhachLeService {

    @Autowired
    private KhachLeRepository khachLeRepository;

    public List<KhachLe> getAllKhachLe() {
        return khachLeRepository.findAll();
    }

    public Page<KhachLe> getKhachLePhanTrang(Pageable pageable) {
        return khachLeRepository.findAll(pageable);
    }

    public Map<String, Object> getThongKeKhachLe() {
        List<KhachLe> allKhachLe = khachLeRepository.findAll();
        
        long tongSoKhachLe = allKhachLe.size();
        long tongSoDonHang = allKhachLe.stream()
                .mapToLong(khach -> khach.getTongSoLanMua() != null ? khach.getTongSoLanMua() : 0)
                .sum();
        BigDecimal tongDoanhThu = allKhachLe.stream()
                .map(khach -> khach.getTongTienDaMua() != null ? khach.getTongTienDaMua() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal trungBinhMoiKhach = tongSoKhachLe > 0 ? 
                tongDoanhThu.divide(BigDecimal.valueOf(tongSoKhachLe), 2, BigDecimal.ROUND_HALF_UP) : 
                BigDecimal.ZERO;

        Map<String, Object> thongKe = new HashMap<>();
        thongKe.put("tongSoKhachLe", tongSoKhachLe);
        thongKe.put("tongSoDonHang", tongSoDonHang);
        thongKe.put("tongDoanhThu", tongDoanhThu);
        thongKe.put("trungBinhMoiKhach", trungBinhMoiKhach);

        return thongKe;
    }

    public Optional<KhachLe> getKhachLeById(Long id) {
        return khachLeRepository.findById(id);
    }

    public Optional<KhachLe> getKhachLeBySoDienThoai(String soDienThoai) {
        return khachLeRepository.findBySoDienThoai(soDienThoai);
    }

    public List<KhachLe> timKiemKhachLe(String ten, String soDienThoai) {
        return khachLeRepository.timKiemKhachLe(ten, soDienThoai);
    }

    public Page<KhachLe> timKiemKhachLePhanTrang(String ten, String soDienThoai, Pageable pageable) {
        if ((ten == null || ten.trim().isEmpty()) && (soDienThoai == null || soDienThoai.trim().isEmpty())) {
            return khachLeRepository.findAll(pageable);
        }
        return khachLeRepository.timKiemKhachLePhanTrang(ten, soDienThoai, pageable);
    }

    public List<KhachLe> getKhachLeOrderByNgayMuaGanNhat() {
        return khachLeRepository.findAllOrderByNgayMuaGanNhatDesc();
    }

    public List<KhachLe> getKhachLeOrderByTongSoLanMua() {
        return khachLeRepository.findAllOrderByTongSoLanMuaDesc();
    }

    public KhachLe saveKhachLe(KhachLe khachLe) {
        return khachLeRepository.save(khachLe);
    }

    public void deleteKhachLe(Long id) {
        khachLeRepository.deleteById(id);
    }

    /**
     * Tìm hoặc tạo khách lẻ mới, cập nhật thông tin nếu cần
     */
    public KhachLe timHoacTaoKhachLe(String hoTen, String soDienThoai, String email, String diaChi, BigDecimal tongTienDonHang) {
        Optional<KhachLe> existingKhachLe = khachLeRepository.findBySoDienThoai(soDienThoai);

        if (existingKhachLe.isPresent()) {
            // Cập nhật thông tin khách lẻ đã có
            KhachLe khachLe = existingKhachLe.get();
            khachLe.setHoTen(hoTen);
            if (email != null && !email.isEmpty()) {
                khachLe.setEmail(email);
            }
            if (diaChi != null && !diaChi.isEmpty()) {
                khachLe.setDiaChi(diaChi);
            }
            khachLe.setNgayMuaGanNhat(LocalDateTime.now());
            khachLe.setTongSoLanMua(khachLe.getTongSoLanMua() + 1);
            khachLe.setTongTienDaMua(khachLe.getTongTienDaMua().add(tongTienDonHang));

            return khachLeRepository.save(khachLe);
        } else {
            // Tạo khách lẻ mới
            KhachLe newKhachLe = new KhachLe();
            newKhachLe.setHoTen(hoTen);
            newKhachLe.setSoDienThoai(soDienThoai);
            newKhachLe.setEmail(email);
            newKhachLe.setDiaChi(diaChi);
            newKhachLe.setNgayMuaGanNhat(LocalDateTime.now());
            newKhachLe.setTongSoLanMua(1);
            newKhachLe.setTongTienDaMua(tongTienDonHang);

            return khachLeRepository.save(newKhachLe);
        }
    }
} 