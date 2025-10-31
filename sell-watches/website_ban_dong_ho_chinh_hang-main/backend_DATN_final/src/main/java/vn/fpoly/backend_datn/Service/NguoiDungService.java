package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Entity.VaiTro;
import vn.fpoly.backend_datn.Entity.DonHang;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Repository.DonHangRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@Service
public class NguoiDungService {
    @Autowired
    private NguoiDungRepository nguoiDungRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private DonHangRepository donHangRepository;

    public Page<NguoiDung> getAllNguoiDung(int pageND, int sizeND) {
        Pageable pageable = PageRequest.of(pageND, sizeND);
        return nguoiDungRepository.findAll(pageable);
    }

    public NguoiDung saveNguoiDung(NguoiDung nguoiDung) {
        // Kiểm tra trùng email
        if (nguoiDung.getEmail() != null && nguoiDungRepository.findByEmail(nguoiDung.getEmail()) != null) {
            throw new RuntimeException("Email đã tồn tại!");
        }
        // Kiểm tra trùng tên đăng nhập
        if (nguoiDung.getTenDangNhap() != null && nguoiDungRepository.findByTenDangNhap(nguoiDung.getTenDangNhap()) != null) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }
        // Kiểm tra trùng số điện thoại
        if (nguoiDung.getSoDienThoai() != null && nguoiDungRepository.findBySoDienThoai(nguoiDung.getSoDienThoai()) != null) {
            throw new RuntimeException("Số điện thoại đã tồn tại!");
        }
        if (nguoiDung.getNgayTao() == null) {
            nguoiDung.setNgayTao(java.time.LocalDateTime.now());
        }
        // Bổ sung logic phân loại cho nhân viên bán hàng
        if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 2) {
            nguoiDung.setPhanLoai("NHANVIEN");
        } else if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 4) {
            if (nguoiDung.getPhanLoai() == null) {
                nguoiDung.setPhanLoai("THUONG"); // Mặc định là khách thường
            }
        } else {
            nguoiDung.setPhanLoai(null);
        }
        NguoiDung saved = nguoiDungRepository.save(nguoiDung);
        // Gửi email mật khẩu nếu có email và mật khẩu
        if (saved.getEmail() != null && saved.getMatKhau() != null) {
            try {
                // Lưu ý: matKhau ở đây là mật khẩu random từ frontend, chưa mã hóa
                emailService.sendPasswordToUser(saved.getEmail(), nguoiDung.getMatKhau());
                System.out.println("Đã gửi email mật khẩu thành công cho: " + saved.getEmail());
            } catch (Exception e) {
                System.err.println("Lỗi gửi email mật khẩu cho " + saved.getEmail() + ": " + e.getMessage());
                // Không throw exception để không ảnh hưởng đến việc tạo người dùng
            }
        } else {
            System.out.println("Không gửi email vì thiếu email hoặc mật khẩu. Email: " + saved.getEmail() + ", Mật khẩu: " + (saved.getMatKhau() != null ? "có" : "không"));
        }
        return saved;
    }

    public void capNhatNguoiDung(NguoiDung nguoiDung) {
        // Lấy thông tin người dùng hiện tại từ database
        NguoiDung existingNguoiDung = nguoiDungRepository.findById(nguoiDung.getIdNguoiDung())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + nguoiDung.getIdNguoiDung()));
        
        // Kiểm tra trùng email (trừ chính mình)
        NguoiDung existingEmail = nguoiDungRepository.findByEmail(nguoiDung.getEmail());
        if (nguoiDung.getEmail() != null && existingEmail != null && existingEmail.getIdNguoiDung() != nguoiDung.getIdNguoiDung()) {
            throw new RuntimeException("Email đã tồn tại!");
        }
        // Kiểm tra trùng tên đăng nhập (trừ chính mình)
        NguoiDung existingUsername = nguoiDungRepository.findByTenDangNhap(nguoiDung.getTenDangNhap());
        if (nguoiDung.getTenDangNhap() != null && existingUsername != null && existingUsername.getIdNguoiDung() != nguoiDung.getIdNguoiDung()) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }
        // Kiểm tra trùng số điện thoại (trừ chính mình)
        NguoiDung existingPhone = nguoiDungRepository.findBySoDienThoai(nguoiDung.getSoDienThoai());
        if (nguoiDung.getSoDienThoai() != null && existingPhone != null && existingPhone.getIdNguoiDung() != nguoiDung.getIdNguoiDung()) {
            throw new RuntimeException("Số điện thoại đã tồn tại!");
        }
        
        // Giữ nguyên các trường quan trọng từ dữ liệu cũ
        nguoiDung.setMatKhau(existingNguoiDung.getMatKhau()); // Luôn giữ nguyên mật khẩu cũ
        nguoiDung.setNgayTao(existingNguoiDung.getNgayTao()); // Giữ nguyên ngày tạo
        nguoiDung.setNgayUpdate(LocalDateTime.now()); // Cập nhật ngày update
        
        // Xử lý phân loại dựa trên vai trò
        if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 2) {
            nguoiDung.setPhanLoai("NHANVIEN");
        } else if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 4) {
            // Giữ nguyên phân loại hiện tại nếu là khách hàng
            if (nguoiDung.getPhanLoai() == null) {
                nguoiDung.setPhanLoai(existingNguoiDung.getPhanLoai());
            }
        } else {
            nguoiDung.setPhanLoai(null);
        }
        
        nguoiDungRepository.save(nguoiDung);
    }

    public void deleteNguoiDung(Integer idNguoiDung) {
        nguoiDungRepository.deleteById(idNguoiDung);
    }

    public void khoaTaiKhoan(Integer idNguoiDung, String trangThai) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(idNguoiDung)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + idNguoiDung));
        
        nguoiDung.setTrangThai(trangThai);
        nguoiDung.setNgayUpdate(LocalDateTime.now());
        nguoiDungRepository.save(nguoiDung);
    }

    public void moKhoaTaiKhoan(Integer idNguoiDung, String trangThai) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(idNguoiDung)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + idNguoiDung));
        
        nguoiDung.setTrangThai(trangThai);
        nguoiDung.setNgayUpdate(LocalDateTime.now());
        nguoiDungRepository.save(nguoiDung);
    }

    public Page<NguoiDung> boLocNguoiDung(
            String keyWord,
            Integer idVaiTro,
            String trangThai, int pageND, int sizeND) {
        Pageable pageable = PageRequest.of(pageND, sizeND);
        return nguoiDungRepository.boLocNguoiDungTongHop(
                keyWord,
                idVaiTro,
            trangThai,
            pageable
        );
    }
    private boolean isMaNguoiDungExists(String maNguoiDung) {
        return nguoiDungRepository.findAll().stream()
                .anyMatch(nd -> maNguoiDung.equals(nd.getMaNguoiDung()));
    }
    private String generateMaNguoiDung() {
        try {
            // Đếm số lượng người dùng hiện tại
            long count = nguoiDungRepository.count();

            // Tạo mã theo format KH + 6 số (ví dụ: KH000001, KH000002, ...)
            String maNguoiDung = String.format("KH%06d", count + 1);

            // Kiểm tra xem mã này đã tồn tại chưa
            while (isMaNguoiDungExists(maNguoiDung)) {
                count++;
                maNguoiDung = String.format("KH%06d", count + 1);
            }

            return maNguoiDung;
        } catch (Exception e) {
            // Fallback: sử dụng timestamp
            return "KH" + String.format("%06d", System.currentTimeMillis() % 1000000);
        }
    }

    public NguoiDung login(String usernameOrEmail, String matKhau) {
        return nguoiDungRepository.findByUsernameOrEmailAndMatKhau(usernameOrEmail, matKhau);
    }

    public boolean coQuyen(Integer idNguoiDung, String tenQuyen) {
        Optional<NguoiDung> optionalNguoiDung = nguoiDungRepository.findById(idNguoiDung);
        if (optionalNguoiDung.isEmpty()) return false;
        NguoiDung nguoiDung = optionalNguoiDung.get();
        if (nguoiDung.getIdVaiTro() == null || nguoiDung.getIdVaiTro().getVaiTroQuyenHans() == null) return false;
        return nguoiDung.getIdVaiTro().getVaiTroQuyenHans().stream()
                .anyMatch(vtqh -> vtqh.getQuyenHan() != null && tenQuyen.equals(vtqh.getQuyenHan().getTenQuyenHan()));
    }

    // Thêm hàm này để tương thích với controller
    public boolean nguoiDungCoQuyen(Integer idNguoiDung, String tenQuyen) {
        return coQuyen(idNguoiDung, tenQuyen);
    }

    public NguoiDung loginWithGoogle(String email, String tenDangNhap, String avatar) {
        NguoiDung nguoiDung = loginWithSocial(email, tenDangNhap, avatar, "Google");
        if (nguoiDung != null && "Đã khóa".equalsIgnoreCase(nguoiDung.getTrangThai())) {
            // Nếu tài khoản bị khóa, không cho đăng nhập
            return null;
        }
        return nguoiDung;
    }

    public NguoiDung loginWithFacebook(String email, String tenDangNhap, String avatar) {
        NguoiDung nguoiDung = loginWithSocial(email, tenDangNhap, avatar, "Facebook");
        if (nguoiDung != null && "Đã khóa".equalsIgnoreCase(nguoiDung.getTrangThai())) {
            // Nếu tài khoản bị khóa, không cho đăng nhập
            return null;
        }
        return nguoiDung;
    }

    private NguoiDung loginWithSocial(String email, String tenDangNhap, String avatar, String provider) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email);
        boolean isNewUser = false;
        boolean needSendPassword = false;

        if (nguoiDung == null) {
            // Tạo user mới
            isNewUser = true;
            nguoiDung = new NguoiDung();

            // Tạo mã người dùng tự động
            String maNguoiDung = generateMaNguoiDung();
            nguoiDung.setMaNguoiDung(maNguoiDung);

            nguoiDung.setEmail(email);
            nguoiDung.setHoTen(tenDangNhap);
            nguoiDung.setAvatar(avatar);
            nguoiDung.setTenDangNhap(tenDangNhap); // Lưu username từ Google/Facebook
            nguoiDung.setNgayTao(LocalDateTime.now());
            nguoiDung.setNgayUpdate(LocalDateTime.now());
            // Gán vai trò mặc định (ví dụ: khách hàng)
            VaiTro vaiTroMacDinh = new VaiTro();
            vaiTroMacDinh.setIdVaiTro(4); // idVaiTro=4 là khách hàng, sửa nếu khác
            nguoiDung.setIdVaiTro(vaiTroMacDinh);
            nguoiDung.setTrangThai("Hoạt động");
            nguoiDung.setPhanLoai("THUONG"); // Mặc định là khách thường
            needSendPassword = true;
        } else {
            // Cập nhật thông tin user đã tồn tại
            boolean hasChanges = false;

            // Cập nhật họ tên nếu khác
            if (tenDangNhap != null && !tenDangNhap.equals(nguoiDung.getHoTen())) {
                nguoiDung.setHoTen(tenDangNhap);
                hasChanges = true;
            }

            // Cập nhật avatar nếu khác
            if (avatar != null && !avatar.equals(nguoiDung.getAvatar())) {
                nguoiDung.setAvatar(avatar);
                hasChanges = true;
            }

            // Đặt tenDangNhap = username nếu chưa có hoặc khác
            if (nguoiDung.getTenDangNhap() == null || !nguoiDung.getTenDangNhap().equals(tenDangNhap)) {
                nguoiDung.setTenDangNhap(tenDangNhap);
                hasChanges = true;
            }

            if (hasChanges) {
                nguoiDung.setNgayUpdate(LocalDateTime.now());
            }

            // Kiểm tra nếu chưa có mật khẩu thì cần gửi mật khẩu mới
            if (nguoiDung.getMatKhau() == null || nguoiDung.getMatKhau().isEmpty()) {
                needSendPassword = true;
            }
        }

        // Tạo mật khẩu random nếu cần
        if (needSendPassword) {
            String randomPassword = java.util.UUID.randomUUID().toString().substring(0, 8);
            nguoiDung.setMatKhau(randomPassword);

            // Lưu user trước
            nguoiDung = nguoiDungRepository.save(nguoiDung);

            // Gửi email mật khẩu cho social login
            try {
                if ("Google".equals(provider)) {
                    emailService.sendPasswordForGoogleLogin(email, randomPassword);
                } else if ("Facebook".equals(provider)) {
                    emailService.sendPasswordForFacebookLogin(email, randomPassword);
                }
                System.out.println("Đã gửi email mật khẩu " + provider + " login thành công cho: " + email);
            } catch (Exception e) {
                System.err.println("Lỗi gửi email mật khẩu " + provider + " login cho " + email + ": " + e.getMessage());
                // Không throw exception để không ảnh hưởng đến việc đăng nhập
            }
        } else {
            // Lưu user nếu có thay đổi
            nguoiDung = nguoiDungRepository.save(nguoiDung);
        }

        return nguoiDung;
    }

    public NguoiDung findById(Integer id) {
        return nguoiDungRepository.findById(id).orElse(null);
    }

    public NguoiDung findByEmail(String email) {
        return nguoiDungRepository.findByEmail(email);
    }

    public void sendPasswordToUser(String email, String matKhau) {
        emailService.sendPasswordToUser(email, matKhau);
    }
    
    public List<NguoiDung> getAll() {
        return nguoiDungRepository.findAll();
    }

    /**
     * Cập nhật phân loại khách hàng dựa trên số đơn hàng đã mua
     * @param idNguoiDung ID của người dùng cần cập nhật
     */
    public void capNhatPhanLoaiKhachHang(Integer idNguoiDung) {
        Optional<NguoiDung> optionalNguoiDung = nguoiDungRepository.findById(idNguoiDung);
        if (optionalNguoiDung.isEmpty()) {
            return;
        }

        NguoiDung nguoiDung = optionalNguoiDung.get();
        
        // Đếm số đơn hàng đã hoàn thành (không tính đơn đã hủy)
        long soDonHang = donHangRepository.countByNguoiDungIdAndTrangThaiDonHangNot(
            idNguoiDung, "Đã hủy");
        
        // Phân loại dựa trên số đơn hàng
        String phanLoaiMoi;
        if (soDonHang < 5) {
            phanLoaiMoi = "THUONG";
        } else if (soDonHang <= 10) {
            phanLoaiMoi = "QUEN";
        } else {
            phanLoaiMoi = "VIP";
        }
        
        // Cập nhật nếu phân loại thay đổi
        if (!phanLoaiMoi.equals(nguoiDung.getPhanLoai())) {
            nguoiDung.setPhanLoai(phanLoaiMoi);
            nguoiDung.setNgayUpdate(LocalDateTime.now());
            nguoiDungRepository.save(nguoiDung);
        }
    }

    /**
     * Lấy phân loại khách hàng hiện tại
     * @param idNguoiDung ID của người dùng
     * @return Phân loại khách hàng (THUONG, QUEN, VIP)
     */
    public String getPhanLoaiKhachHang(Integer idNguoiDung) {
        Optional<NguoiDung> optionalNguoiDung = nguoiDungRepository.findById(idNguoiDung);
        if (optionalNguoiDung.isEmpty()) {
            return "THUONG"; // Mặc định
        }
        return optionalNguoiDung.get().getPhanLoai();
    }

    public String getPhanLoaiNguoiDung(NguoiDung nguoiDung) {
        if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 2) {
            return "NHANVIEN";
        }
        return nguoiDung.getPhanLoai();
    }

    /**
     * Cập nhật phân loại cho tất cả khách hàng
     * Có thể gọi định kỳ hoặc khi cần thiết
     */
    public void capNhatPhanLoaiTatCaKhachHang() {
        List<NguoiDung> tatCaNguoiDung = nguoiDungRepository.findAll();
        for (NguoiDung nguoiDung : tatCaNguoiDung) {
            // Chỉ cập nhật cho khách hàng (vai trò khách hàng, id = 4)
            if (nguoiDung.getIdVaiTro() != null && nguoiDung.getIdVaiTro().getIdVaiTro() == 4) {
                capNhatPhanLoaiKhachHang(nguoiDung.getIdNguoiDung());
            }
            // Nếu là nhân viên (id = 2) thì giữ nguyên "NHANVIEN"
        }
    }

    /**
     * Lấy thống kê người dùng theo trạng thái
     * @return Map chứa số lượng người dùng theo từng trạng thái
     */
    public Map<String, Object> getThongKeNguoiDungTheoTrangThai() {
        List<NguoiDung> tatCaNguoiDung = nguoiDungRepository.findAll();
        
        long tongSoNguoiDung = tatCaNguoiDung.size();
        long dangHoatDong = tatCaNguoiDung.stream()
                .filter(nd -> "Hoạt động".equals(nd.getTrangThai()))
                .count();
        long biKhoa = tatCaNguoiDung.stream()
                .filter(nd -> "Đã khóa".equals(nd.getTrangThai()))
                .count();
        
        Map<String, Object> thongKe = new HashMap<>();
        thongKe.put("tongSoNguoiDung", tongSoNguoiDung);
        thongKe.put("dangHoatDong", dangHoatDong);
        thongKe.put("biKhoa", biKhoa);
        
        return thongKe;
    }
}
