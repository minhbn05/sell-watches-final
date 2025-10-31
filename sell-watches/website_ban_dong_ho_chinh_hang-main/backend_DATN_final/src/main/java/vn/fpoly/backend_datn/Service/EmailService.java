package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import vn.fpoly.backend_datn.Entity.DonHang;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Entity.Serial;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private SerialRepository serialRepository;

    public void sendOrderConfirmation(DonHang donHang) {
        // Tạo email xác nhận đơn hàng
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(donHang.getEmailNguoiNhan());
            helper.setSubject("Xác nhận đơn hàng: " + donHang.getMaDonHang());

            // Xây dựng nội dung HTML cho email
            StringBuilder html = new StringBuilder();
            html.append("<h2>Cảm ơn bạn đã đặt hàng tại AuraTick!</h2>");
            html.append("<p>Mã đơn hàng: <b>").append(donHang.getMaDonHang()).append("</b></p>");
            html.append("<p>Khách hàng: ").append(donHang.getHoTenNguoiNhan()).append("</p>");
            html.append("<p>SĐT: ").append(donHang.getSoDienThoaiNguoiNhan()).append("</p>");
            html.append("<p>Địa chỉ: ").append(donHang.getDiaChiNhanHang()).append("</p>");
            html.append("<p>Ngày đặt hàng: ")
                .append(donHang.getNgayTao() != null ? donHang.getNgayTao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) : "")
                .append("</p>");
            html.append("<p>Trạng thái đơn hàng: <b>")
                .append(donHang.getTrangThaiDonHang() != null ? donHang.getTrangThaiDonHang() : "")
                .append("</b></p>");
            String trangThaiThanhToan = (donHang.getTrangThaiThanhToan() == 1) ? "Đã thanh toán" : "Chưa thanh toán";
            html.append("<p>Trạng thái thanh toán: <b>").append(trangThaiThanhToan).append("</b></p>");

            // Bảng chi tiết đơn hàng
            html.append("<h3>Chi tiết đơn hàng:</h3>");
            html.append("<table border='1' cellpadding='5'><tr><th>Tên sản phẩm</th><th>Số serial</th><th>Giá</th></tr>");

            // Đảm bảo mỗi ChiTietDonHang có object SanPhamChiTiet
            for (ChiTietDonHang ctdh : donHang.getChiTietDonHangList()) {
                if (ctdh.getSanPhamChiTiet() == null && ctdh.getIdSanPhamChiTiet() != null) {
                    SanPhamChiTiet spct = sanPhamChiTietRepository.findById(ctdh.getIdSanPhamChiTiet()).orElse(null);
                    ctdh.setSanPhamChiTiet(spct);
                }
            }

            NumberFormat vndFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
            for (ChiTietDonHang ctdh : donHang.getChiTietDonHangList()) {
                // Nếu thiếu thông tin sản phẩm thì bỏ qua dòng này
                if (ctdh.getSanPhamChiTiet() != null && ctdh.getSanPhamChiTiet().getIdSanPham() != null) {
                    String tenSp = ctdh.getSanPhamChiTiet().getIdSanPham().getTenSanPham();
                    String soSerial = "";
                    // Lấy danh sách serial đã bán cho sản phẩm này
                    List<Serial> serialList = serialRepository.findByIdChiTietDonHangAndTrangThai(ctdh.getIdChiTietDonHang(), "Đã bán");
                    if (serialList != null && !serialList.isEmpty()) {
                        soSerial = serialList.stream()
                            .map(Serial::getSoSerial)
                            .filter(s -> s != null && !s.isEmpty())
                            .collect(Collectors.joining(", "));
                    }
                    String gia = ctdh.getGiaBanThoiDiem() != null ? vndFormat.format(ctdh.getGiaBanThoiDiem()) + " ₫" : "";
                    html.append("<tr>");
                    html.append("<td>").append(tenSp != null ? tenSp : "").append("</td>");
                    html.append("<td>").append(soSerial).append("</td>");
                    html.append("<td>").append(gia).append("</td>");
                    html.append("</tr>");
                }
            }
            String tongTien = donHang.getTongTienDonHang() != null ? vndFormat.format(donHang.getTongTienDonHang()) + " ₫" : "";
            html.append("</table>");
            html.append("<p><b>Tổng tiền: ").append(tongTien).append("</b></p>");
            html.append("<p>Chúng tôi sẽ liên hệ và giao hàng sớm nhất!</p>");

            // Thiết lập nội dung email và gửi
            helper.setText(html.toString(), true);
            mailSender.send(message);
        } catch (MessagingException e) {
            // Xử lý lỗi gửi email
            e.printStackTrace();
        }
    }

    // Thêm hàm gửi mật khẩu cho user khi đăng ký tài khoản
    public void sendPasswordToUser(String email, String matKhau) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject("Mật khẩu tài khoản AuraTick");
            StringBuilder html = new StringBuilder();
            html.append("<div style='font-family:sans-serif; font-size:15px;'>");
            html.append("<h2>Chào mừng bạn đến với AuraTick!</h2>");
            html.append("<p>Cảm ơn bạn đã đăng ký tài khoản tại <b>AuraTick</b>.</p>");
            html.append("<p><b>Mật khẩu đăng nhập của bạn là:</b> <span style='color:#2d8cf0;font-size:18px;'>" + matKhau + "</span></p>");
            html.append("<p>Vui lòng sử dụng mật khẩu này để đăng nhập vào hệ thống tại <a href='http://localhost:5173/khachHangApp/dangNhapWebsite/dangNhapForm'>trang đăng nhập</a>.</p>");
            html.append("<p style='color:#e67e22;'><i>Lưu ý: Để bảo mật, hãy đổi mật khẩu sau khi đăng nhập lần đầu và không chia sẻ mật khẩu này cho bất kỳ ai.</i></p>");
            html.append("<br><p>Trân trọng,<br><b>Đội ngũ AuraTick</b></p>");
            html.append("<hr style='border:none;border-top:1px solid #eee;margin:16px 0'>");
            html.append("<small>Đây là email tự động, vui lòng không trả lời email này.</small>");
            html.append("</div>");
            helper.setText(html.toString(), true);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Không gửi được email mật khẩu cho " + email + ": " + e.getMessage());
        }
    }
    // Thêm hàm gửi mật khẩu cho user khi đăng nhập bằng Google
    public void sendPasswordForGoogleLogin(String email, String matKhau) {
        sendPasswordForSocialLogin(email, matKhau, "Google");
    }

    // Thêm hàm gửi mật khẩu cho user khi đăng nhập bằng Facebook
    public void sendPasswordForFacebookLogin(String email, String matKhau) {
        sendPasswordForSocialLogin(email, matKhau, "Facebook");
    }

    // Hàm chung gửi mật khẩu cho đăng nhập social (Google/Facebook)
    private void sendPasswordForSocialLogin(String email, String matKhau, String socialProvider) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setSubject("Mật khẩu đăng nhập AuraTick - Đăng nhập " + socialProvider);
            StringBuilder html = new StringBuilder();
            html.append("<div style='font-family:sans-serif; font-size:15px;'>");
            html.append("<h2>Chào mừng bạn đến với AuraTick!</h2>");
            html.append("<p>Bạn đã đăng nhập thành công bằng <b>tài khoản " + socialProvider + "</b> tại <b>AuraTick</b>.</p>");
            html.append("<p>Để bạn có thể đăng nhập trực tiếp bằng email và mật khẩu, chúng tôi đã tạo mật khẩu cho tài khoản của bạn:</p>");
            html.append("<p><b>Email đăng nhập:</b> " + email + "</p>");
            html.append("<p><b>Mật khẩu đăng nhập:</b> <span style='color:#2d8cf0;font-size:18px;font-weight:bold;'>" + matKhau + "</span></p>");
            html.append("<p>Bạn có thể sử dụng thông tin này để đăng nhập trực tiếp vào hệ thống tại <a href='http://localhost:5173/khachHangApp/dangNhapWebsite/dangNhapForm' style='color:#2d8cf0;'>trang đăng nhập</a>.</p>");
            html.append("<p style='color:#e67e22;'><i>Lưu ý: Để bảo mật, bạn nên đổi mật khẩu sau khi đăng nhập và không chia sẻ thông tin này cho bất kỳ ai.</i></p>");
            html.append("<br><p>Trân trọng,<br><b>Đội ngũ AuraTick</b></p>");
            html.append("<hr style='border:none;border-top:1px solid #eee;margin:16px 0'>");
            html.append("<small>Đây là email tự động, vui lòng không trả lời email này.</small>");
            html.append("</div>");
            helper.setText(html.toString(), true);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Không gửi được email mật khẩu " + socialProvider + " login cho " + email + ": " + e.getMessage());
        }
    }

    public void sendEmailLienHe(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            StringBuilder html = new StringBuilder();
            html.append("<div style='font-family:sans-serif; font-size:15px;'>");
            html.append("<h2 style='color:#2d8cf0;'>AuraTick - Phản hồi liên hệ khách hàng</h2>");
            html.append("<p>Xin chào Quý khách,</p>");
            html.append("<p>Cảm ơn Quý khách đã liên hệ với <b>AuraTick</b>. Chúng tôi đã nhận được yêu cầu của Quý khách và xin phản hồi như sau:</p>");
            html.append("<div style='background:#f6f6f6; border-left:4px solid #2d8cf0; padding:12px 16px; margin:16px 0;'><b>Nội dung phản hồi:</b><br>" + body + "</div>");
            html.append("<p>Nếu Quý khách còn bất kỳ thắc mắc nào, vui lòng phản hồi lại email này hoặc liên hệ hotline <b>1900 1234</b> để được hỗ trợ nhanh nhất.</p>");
            html.append("<br><p>Trân trọng,<br><b>Đội ngũ AuraTick</b></p>");
            html.append("<hr style='border:none;border-top:1px solid #eee;margin:16px 0'>");
            html.append("<small>Đây là email tự động, vui lòng không trả lời email này.</small>");
            html.append("</div>");
            helper.setText(html.toString(), true);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Không gửi được email phản hồi cho " + to + ": " + e.getMessage());
        }
    }

    public void sendWarrantyApprovalEmail(vn.fpoly.backend_datn.Entity.BaoHanh bh) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(bh.getEmail());
            helper.setSubject("AuraTick - Xác nhận đăng ký bảo hành");
            StringBuilder html = new StringBuilder();
            html.append("<div style='font-family:sans-serif; font-size:15px;'>");
            html.append("<h2 style='color:#2d8cf0;'>AuraTick - Xác nhận bảo hành</h2>");
            html.append("<p>Xin chào <b>" + (bh.getTenKhachHang() != null ? bh.getTenKhachHang() : "Quý khách") + "</b>,</p>");
            html.append("<p>Đăng ký bảo hành của Quý khách đã được <b>chấp nhận</b>.</p>");
            html.append("<p><b>Thông tin bảo hành:</b></p>");
            html.append("<ul>");
            html.append("<li>Số serial: <b>" + (bh.getSoSerial() != null ? bh.getSoSerial() : "") + "</b></li>");
            html.append("<li>Mã đơn hàng: <b>" + (bh.getMaDonHang() != null ? bh.getMaDonHang() : "") + "</b></li>");
            html.append("<li>Ngày mua: <b>" + (bh.getNgayMua() != null ? bh.getNgayMua().toString() : "") + "</b></li>");
            html.append("<li>Trạng thái: <b>" + (bh.getTrangThai() != null ? bh.getTrangThai() : "") + "</b></li>");
            html.append("</ul>");
            html.append("<p>Nếu cần hỗ trợ thêm, vui lòng liên hệ hotline <b>1900 1234</b>.</p>");
            html.append("<br><p>Trân trọng,<br><b>Đội ngũ AuraTick</b></p>");
            html.append("<hr style='border:none;border-top:1px solid #eee;margin:16px 0'>");
            html.append("<small>Đây là email tự động, vui lòng không trả lời email này.</small>");
            html.append("</div>");
            helper.setText(html.toString(), true);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Không gửi được email xác nhận bảo hành cho " + bh.getEmail() + ": " + e.getMessage());
        }
    }
} 