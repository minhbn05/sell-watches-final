package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.BaoHanh;
import vn.fpoly.backend_datn.Repository.BaoHanhRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Repository.DonHangRepository;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Entity.DonHang;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import vn.fpoly.backend_datn.Service.EmailService;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Entity.SanPham;

@Service
public class BaoHanhService {
    @Autowired
    private BaoHanhRepository baoHanhRepository;
    @Autowired
    private SerialRepository serialRepository;
    @Autowired
    private DonHangRepository donHangRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public BaoHanh dangKyBaoHanh(BaoHanh baoHanh) {
        baoHanh.setTrangThai("Chờ xác nhận");
        baoHanh.setNgayDangKy(LocalDateTime.now());
        return baoHanhRepository.save(baoHanh);
    }

    public List<BaoHanh> getAllBaoHanh() {
        return baoHanhRepository.findAll();
    }

    public List<BaoHanh> timKiemBaoHanh(String tenKhachHang, String soDienThoai, String soSerial, String maDonHang) {
        return baoHanhRepository.timKiemBaoHanh(tenKhachHang, soDienThoai, soSerial, maDonHang);
    }

    public Page<BaoHanh> timKiemBaoHanhPhanTrang(String tenKhachHang, String soDienThoai, String soSerial, String maDonHang, Pageable pageable) {
        return baoHanhRepository.timKiemBaoHanhPhanTrang(tenKhachHang, soDienThoai, soSerial, maDonHang, pageable);
    }

    public Page<BaoHanh> timKiemVaLocBaoHanh(String tenKhachHang, String soDienThoai, String soSerial, String maDonHang, String trangThai, Pageable pageable) {
        return baoHanhRepository.timKiemVaLocBaoHanh(tenKhachHang, soDienThoai, soSerial, maDonHang, trangThai, pageable);
    }

    public List<BaoHanh> getBaoHanhTheoTrangThai(String trangThai) {
        if (trangThai == null || trangThai.trim().isEmpty()) {
            return baoHanhRepository.findAll();
        }
        return baoHanhRepository.findByTrangThai(trangThai);
    }

    public Page<BaoHanh> getBaoHanhTheoTrangThaiPhanTrang(String trangThai, Pageable pageable) {
        if (trangThai == null || trangThai.trim().isEmpty()) {
            return baoHanhRepository.findAll(pageable);
        }
        return baoHanhRepository.findByTrangThai(trangThai, pageable);
    }

    public Page<BaoHanh> getBaoHanhPhanTrang(Pageable pageable) {
        return baoHanhRepository.findAll(pageable);
    }

    public Map<String, Object> getThongKeBaoHanh() {
        List<BaoHanh> allBaoHanh = baoHanhRepository.findAll();
        
        long tongSoBaoHanh = allBaoHanh.size();
        long choXacNhan = allBaoHanh.stream().filter(bh -> "Chờ xác nhận".equals(bh.getTrangThai())).count();
        long daXacNhan = allBaoHanh.stream().filter(bh -> "Đã xác nhận".equals(bh.getTrangThai())).count();
        long daTuChoi = allBaoHanh.stream().filter(bh -> "Đã từ chối".equals(bh.getTrangThai())).count();
        
        Map<String, Object> thongKe = new HashMap<>();
        thongKe.put("tongSoBaoHanh", tongSoBaoHanh);
        thongKe.put("choXacNhan", choXacNhan);
        thongKe.put("daXacNhan", daXacNhan);
        thongKe.put("daTuChoi", daTuChoi);
        
        return thongKe;
    }

    public BaoHanhCheckResult checkBaoHanh(String soSerial, String maDonHang, String tenKhach, String soDienThoai, String email, String ngayMua) {
        // Kiểm tra serial có tồn tại và đã bán chưa
        Optional<Serial> serialOpt = serialRepository.findBySoSerial(soSerial);
        if (serialOpt.isEmpty()) {
            return new BaoHanhCheckResult(false, "Số serial không tồn tại trong hệ thống");
        }

        Serial serial = serialOpt.get();
        if (!"Đã bán".equals(serial.getTrangThai())) {
            return new BaoHanhCheckResult(false, "Serial này chưa được bán");
        }

        // Kiểm tra đơn hàng có tồn tại và hoàn thành không
        if (maDonHang != null && !maDonHang.trim().isEmpty()) {
            DonHang donHang = donHangRepository.findByMaDonHang(maDonHang);
            if (donHang == null) {
                return new BaoHanhCheckResult(false, "Mã đơn hàng không tồn tại");
            }

            if (!"Hoàn thành".equals(donHang.getTrangThaiDonHang())) {
                return new BaoHanhCheckResult(false, "Đơn hàng chưa hoàn thành, không thể bảo hành");
            }

            // Kiểm tra thông tin khách hàng có khớp không
            if (!tenKhach.equalsIgnoreCase(donHang.getHoTenNguoiNhan())) {
                return new BaoHanhCheckResult(false, "Tên khách hàng không khớp với đơn hàng");
            }

            if (!soDienThoai.equals(donHang.getSoDienThoaiNguoiNhan())) {
                return new BaoHanhCheckResult(false, "Số điện thoại không khớp với đơn hàng");
            }

            if (email != null && !email.trim().isEmpty() && !email.equals(donHang.getEmailNguoiNhan())) {
                return new BaoHanhCheckResult(false, "Email không khớp với đơn hàng");
            }

            // Kiểm tra ngày mua có khớp không
            if (ngayMua != null && !ngayMua.trim().isEmpty() && donHang.getNgayTao() != null) {
                try {
                    java.time.LocalDate ngayMuaKhach = java.time.LocalDate.parse(ngayMua);
                    java.time.LocalDate ngayDatHang = donHang.getNgayTao().toLocalDate();

                    if (!ngayMuaKhach.isEqual(ngayDatHang)) {
                        return new BaoHanhCheckResult(false, "Ngày mua không khớp với ngày đặt hàng (yêu cầu trùng ngày)");
                    }
                } catch (Exception e) {
                    return new BaoHanhCheckResult(false, "Ngày mua không đúng định dạng (yyyy-MM-dd)");
                }
            }

            // Kiểm tra serial có thuộc về đơn hàng này không
            if (serial.getIdChiTietDonHang() != null) {
                // TODO: Có thể kiểm tra khớp idChiTietDonHang thuộc đơn hàng maDonHang nếu cần
            }

            // Tính thời hạn bảo hành từ sản phẩm
            WarrantyInfo warrantyInfo = tinhThongTinBaoHanh(serial, donHang);

            // Nếu đã hết hạn bảo hành, báo không hợp lệ
            if (warrantyInfo != null && !warrantyInfo.conHanBaoHanh) {
                return new BaoHanhCheckResult(false,
                        "Đã hết hạn bảo hành vào " + warrantyInfo.ngayHetHan + ", thời hạn: " + warrantyInfo.thoiHanBaoHanh,
                        donHang, warrantyInfo);
            }

            return new BaoHanhCheckResult(true,
                    warrantyInfo != null ? ("Trong thời hạn bảo hành, còn " + warrantyInfo.soNgayConLai + " ngày") : "Thông tin bảo hành hợp lệ",
                    donHang, warrantyInfo);
        }

        // Nếu không có mã đơn hàng, chỉ kiểm tra serial và thông tin cơ bản
        return new BaoHanhCheckResult(true, "Serial hợp lệ, cần kiểm tra thêm thông tin đơn hàng");
    }

    private WarrantyInfo tinhThongTinBaoHanh(Serial serial, DonHang donHang) {
        try {
            // Lấy sản phẩm từ serial -> sản phẩm chi tiết -> sản phẩm
            SanPhamChiTiet spct = serial.getIdSanPhamChiTiet();
            SanPham sanPham = spct != null ? spct.getIdSanPham() : null;
            String baoHanhText = sanPham != null ? sanPham.getBaoHanh() : null;
            if (baoHanhText == null || baoHanhText.trim().isEmpty() || donHang.getNgayTao() == null) {
                return null;
            }
            int thang = parseThangBaoHanh(baoHanhText);
            if (thang <= 0) {
                return null;
            }
            java.time.LocalDate ngayMua = donHang.getNgayTao().toLocalDate();
            java.time.LocalDate ngayHetHan = ngayMua.plusMonths(thang);
            java.time.LocalDate homNay = java.time.LocalDate.now();
            boolean conHan = !homNay.isAfter(ngayHetHan);
            long conLai = conHan ? java.time.temporal.ChronoUnit.DAYS.between(homNay, ngayHetHan) : 0;
            WarrantyInfo info = new WarrantyInfo();
            info.thoiHanBaoHanh = baoHanhText;
            info.ngayHetHan = ngayHetHan;
            info.conHanBaoHanh = conHan;
            info.soNgayConLai = conLai;
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    private int parseThangBaoHanh(String text) {
        String lower = text.toLowerCase().trim();
        // Tìm số đầu tiên trong chuỗi
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(lower);
        int number = m.find() ? Integer.parseInt(m.group(1)) : 0;
        if (number <= 0) return 0;
        if (lower.contains("năm") || lower.contains("nam")) {
            return number * 12;
        }
        // Mặc định tháng
        return number;
    }

    public static class WarrantyInfo {
        public String thoiHanBaoHanh;
        public java.time.LocalDate ngayHetHan;
        public boolean conHanBaoHanh;
        public long soNgayConLai;
    }

    public BaoHanh xacNhanBaoHanh(Integer idBaoHanh) {
        BaoHanh bh = baoHanhRepository.findById(idBaoHanh)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký bảo hành"));
        bh.setTrangThai("Đã xác nhận");
        BaoHanh saved = baoHanhRepository.save(bh);
        // Gửi email thông báo xác nhận bảo hành
        try {
            if (bh.getEmail() != null && !bh.getEmail().isEmpty()) {
                emailService.sendWarrantyApprovalEmail(saved);
            }
        } catch (Exception e) {
            System.out.println("Không gửi được email xác nhận bảo hành: " + e.getMessage());
        }
        return saved;
    }

    public BaoHanh tuChoiBaoHanh(Integer idBaoHanh) {
        BaoHanh bh = baoHanhRepository.findById(idBaoHanh)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký bảo hành"));
        bh.setTrangThai("Đã từ chối");
        return baoHanhRepository.save(bh);
    }

    // Class kết quả kiểm tra
    public static class BaoHanhCheckResult {
        private boolean hopLe;
        private String message;
        private DonHang donHang;
        private WarrantyInfo warranty;

        public BaoHanhCheckResult(boolean hopLe, String message) {
            this.hopLe = hopLe;
            this.message = message;
        }

        public BaoHanhCheckResult(boolean hopLe, String message, DonHang donHang) {
            this.hopLe = hopLe;
            this.message = message;
            this.donHang = donHang;
        }

        public BaoHanhCheckResult(boolean hopLe, String message, DonHang donHang, WarrantyInfo warranty) {
            this.hopLe = hopLe;
            this.message = message;
            this.donHang = donHang;
            this.warranty = warranty;
        }

        // Getters
        public boolean isHopLe() { return hopLe; }
        public String getMessage() { return message; }
        public DonHang getDonHang() { return donHang; }
        public WarrantyInfo getWarranty() { return warranty; }
    }
}
