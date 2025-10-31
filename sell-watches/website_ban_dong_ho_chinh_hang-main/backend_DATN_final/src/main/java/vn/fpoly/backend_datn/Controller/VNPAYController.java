package vn.fpoly.backend_datn.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.fpoly.backend_datn.Service.DonHangService;
import vn.fpoly.backend_datn.Service.DonHangTamService;
import vn.fpoly.backend_datn.Service.VNPAYService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping
public class VNPAYController {
    @Autowired
    private VNPAYService vnPayService;

    @Autowired
    private DonHangService donHangService;
    
    @Autowired
    private DonHangTamService donHangTamService;

    // Chuyển hướng người dùng đến cổng thanh toán VNPAY (web truyền thống)
    @PostMapping("/submitOrder")
    public String submidOrder(@RequestParam("amount") int orderTotal,
                              @RequestParam("orderInfo") String orderInfo,
                              HttpServletRequest request){
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        String vnpayUrl = vnPayService.createOrder(request, orderTotal, orderInfo, baseUrl);
        return "redirect:" + vnpayUrl;
    }

    // API REST cho frontend SPA: tạo link thanh toán VNPay và trả về JSON
    @PostMapping("/api/payment/vnpay")
    public ResponseEntity<?> createVnpayPayment(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        try {
            // Lưu thông tin đơn hàng tạm
            String maTam = donHangTamService.luuDonHangTam(payload);
            
            // Lấy amount từ payload một cách an toàn
            Object amountObj = payload.get("tongTienDonHang");
            if (amountObj == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Thiếu thông tin tổng tiền đơn hàng");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            int amount;
            if (amountObj instanceof Number) {
                amount = ((Number) amountObj).intValue();
            } else {
                amount = Integer.parseInt(amountObj.toString());
            }
            
            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            String vnpayUrl = vnPayService.createOrder(request, amount, maTam, baseUrl);
            
            Map<String, String> response = new HashMap<>();
            response.put("payUrl", vnpayUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Có lỗi khi tạo thanh toán VNPay: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Endpoint để simulate thanh toán thành công trong môi trường test
    @PostMapping("/api/payment/vnpay/test-success")
    public ResponseEntity<?> simulateVnpaySuccess(@RequestBody vn.fpoly.backend_datn.Entity.DonHang donHang) {
        try {
            vn.fpoly.backend_datn.Entity.DonHang savedOrder = donHangService.createDonHang(donHang);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Thanh toán thành công (Test Mode)");
            response.put("order", savedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Có lỗi khi tạo đơn hàng: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // Endpoint để simulate thanh toán thất bại trong môi trường test
    @PostMapping("/api/payment/vnpay/test-fail")
    public ResponseEntity<?> simulateVnpayFail(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        String orderInfo = (String) payload.get("orderInfo");
        int amount = (int) payload.get("amount");
        
        // Tạo response giống như VNPAY trả về khi thanh toán thất bại
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Thanh toán thất bại (Test Mode)");
        response.put("orderInfo", orderInfo);
        response.put("amount", amount);
        response.put("status", "99"); // 99 = thất bại
        
        return ResponseEntity.ok(response);
    }

    // Endpoint để xử lý đặt hàng khi thanh toán thành công
    @PostMapping("/api/payment/process-order")
    public ResponseEntity<?> processOrder(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        try {
            // Gọi service để xử lý đặt hàng
            Map<String, Object> result = vnPayService.processOrder(payload);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Có lỗi xảy ra khi xử lý đơn hàng: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // Sau khi hoàn tất thanh toán, VNPAY sẽ chuyển hướng trình duyệt về URL này
    @GetMapping("/vnpay-payment-return")
    public void paymentCompleted(HttpServletRequest request, HttpServletResponse response) throws java.io.IOException {
        int paymentStatus = vnPayService.orderReturn(request);
        String maTam = request.getParameter("vnp_OrderInfo"); // mã tạm

        if (paymentStatus == 1) {
            try {
                // Lấy thông tin đơn hàng tạm
                Map<String, Object> thongTinDonHang = donHangTamService.layThongTinDonHangTam(maTam);
                
                if (thongTinDonHang != null) {
                    // Tạo đơn hàng thật sự từ thông tin tạm
                    vn.fpoly.backend_datn.Entity.DonHang donHang = taoDonHangTuThongTinTam(thongTinDonHang);
                    vn.fpoly.backend_datn.Entity.DonHang savedOrder = donHangService.createDonHang(donHang);
                    
                    // Đánh dấu đã sử dụng
                    donHangTamService.danhDauDaSuDung(maTam);
                    
                    // Chuyển hướng về trang cảm ơn frontend
                    String redirectUrl = "http://localhost:5173/khachHangApp/thankyou?orderId=" + savedOrder.getIdDonHang();
                    String html = "<html><head><script>window.location='" + redirectUrl + "';</script></head><body></body></html>";
                    response.setContentType("text/html");
                    response.getWriter().write(html);
                } else {
                    // Không tìm thấy thông tin đơn hàng tạm
                    String redirectUrl = "http://localhost:5173/loi-thanh-toan?error=invalid_order";
                    String html = "<html><head><script>window.location='" + redirectUrl + "';</script></head><body></body></html>";
                    response.setContentType("text/html");
                    response.getWriter().write(html);
                }
            } catch (Exception e) {
                // Có lỗi khi tạo đơn hàng
                System.err.println("=== LỖI TẠO ĐƠN HÀNG VNPAY ===");
                System.err.println("Mã tạm: " + maTam);
                System.err.println("Lỗi: " + e.getMessage());
                e.printStackTrace();
                
                String redirectUrl = "http://localhost:5173/loi-thanh-toan?error=create_order_failed";
                String html = "<html><head><script>window.location='" + redirectUrl + "';</script></head><body></body></html>";
                response.setContentType("text/html");
                response.getWriter().write(html);
            }
        } else {
            // Thanh toán thất bại, chuyển hướng về trang lỗi
            String redirectUrl = "http://localhost:5173/loi-thanh-toan?error=payment_failed";
            String html = "<html><head><script>window.location='" + redirectUrl + "';</script></head><body></body></html>";
            response.setContentType("text/html");
            response.getWriter().write(html);
        }
    }
    
    // Hàm tạo đơn hàng từ thông tin tạm
    private vn.fpoly.backend_datn.Entity.DonHang taoDonHangTuThongTinTam(Map<String, Object> thongTinDonHang) {
        vn.fpoly.backend_datn.Entity.DonHang donHang = new vn.fpoly.backend_datn.Entity.DonHang();
        
        // Set các thông tin cơ bản với kiểm tra null
        donHang.setMaDonHang((String) thongTinDonHang.get("maDonHang"));
        donHang.setHoTenNguoiNhan((String) thongTinDonHang.get("hoTenNguoiNhan"));
        donHang.setSoDienThoaiNguoiNhan((String) thongTinDonHang.get("soDienThoaiNguoiNhan"));
        donHang.setEmailNguoiNhan((String) thongTinDonHang.get("emailNguoiNhan"));
        donHang.setDiaChiNhanHang((String) thongTinDonHang.get("diaChiNhanHang"));
        donHang.setHinhThucBanHang((String) thongTinDonHang.get("hinhThucBanHang"));
        
        // Xử lý số tiền an toàn
        Object tongTienDonHangObj = thongTinDonHang.get("tongTienDonHang");
        if (tongTienDonHangObj != null) {
            donHang.setTongTienDonHang(new java.math.BigDecimal(tongTienDonHangObj.toString()));
        }
        
        Object tongTienThucTeObj = thongTinDonHang.get("tongTienThucTe");
        if (tongTienThucTeObj != null) {
            donHang.setTongTienThucTe(new java.math.BigDecimal(tongTienThucTeObj.toString()));
        }
        
        donHang.setPhuongThucThanhToan((String) thongTinDonHang.get("phuongThucThanhToan"));
        donHang.setVanChuyen((String) thongTinDonHang.get("vanChuyen"));
        donHang.setTrangThaiDonHang("Chờ xác nhận");
        donHang.setTrangThaiThanhToan(1); // Đã thanh toán
        
        // Set người dùng
        if (thongTinDonHang.get("nguoiDung") != null) {
            Map<String, Object> nguoiDungMap = (Map<String, Object>) thongTinDonHang.get("nguoiDung");
            vn.fpoly.backend_datn.Entity.NguoiDung nguoiDung = new vn.fpoly.backend_datn.Entity.NguoiDung();
            Object idNguoiDungObj = nguoiDungMap.get("idNguoiDung");
            if (idNguoiDungObj != null) {
                if (idNguoiDungObj instanceof Number) {
                    nguoiDung.setIdNguoiDung(((Number) idNguoiDungObj).intValue());
                } else {
                    nguoiDung.setIdNguoiDung(Integer.parseInt(idNguoiDungObj.toString()));
                }
                donHang.setNguoiDung(nguoiDung);
            }
        }
        
        // Set khuyến mãi nếu có
        if (thongTinDonHang.get("khuyenMai") != null) {
            Map<String, Object> khuyenMaiMap = (Map<String, Object>) thongTinDonHang.get("khuyenMai");
            vn.fpoly.backend_datn.Entity.KhuyenMai khuyenMai = new vn.fpoly.backend_datn.Entity.KhuyenMai();
            Object idKhuyenMaiObj = khuyenMaiMap.get("idKhuyenMai");
            if (idKhuyenMaiObj != null) {
                if (idKhuyenMaiObj instanceof Number) {
                    khuyenMai.setIdKhuyenMai(((Number) idKhuyenMaiObj).intValue());
                } else {
                    khuyenMai.setIdKhuyenMai(Integer.parseInt(idKhuyenMaiObj.toString()));
                }
                donHang.setKhuyenMai(khuyenMai);
            }
        }
        
        // Tạo chiTietDonHangList từ thông tin tạm
        if (thongTinDonHang.get("chiTietDonHangList") != null) {
            java.util.List<vn.fpoly.backend_datn.Entity.ChiTietDonHang> chiTietList = new java.util.ArrayList<>();
            java.util.List<Map<String, Object>> chiTietData = (java.util.List<Map<String, Object>>) thongTinDonHang.get("chiTietDonHangList");
            
            for (Map<String, Object> chiTietMap : chiTietData) {
                vn.fpoly.backend_datn.Entity.ChiTietDonHang chiTiet = new vn.fpoly.backend_datn.Entity.ChiTietDonHang();
                
                // Set thông tin sản phẩm chi tiết
                if (chiTietMap.get("idSanPhamChiTiet") != null) {
                    vn.fpoly.backend_datn.Entity.SanPhamChiTiet sanPhamChiTiet = new vn.fpoly.backend_datn.Entity.SanPhamChiTiet();
                    Object idSanPhamChiTietObj = chiTietMap.get("idSanPhamChiTiet");
                    int idSPCT = (idSanPhamChiTietObj instanceof Number)
                        ? ((Number) idSanPhamChiTietObj).intValue()
                        : Integer.parseInt(idSanPhamChiTietObj.toString());
                    sanPhamChiTiet.setIdSanPhamChiTiet(idSPCT);
                    chiTiet.setSanPhamChiTiet(sanPhamChiTiet);
                    chiTiet.setIdSanPhamChiTiet(idSPCT); // FIX: set id cho mapping
                }
                // Set số lượng mua
                if (chiTietMap.get("soLuongMua") != null) {
                    Object soLuongObj = chiTietMap.get("soLuongMua");
                    int soLuong = (soLuongObj instanceof Number)
                        ? ((Number) soLuongObj).intValue()
                        : Integer.parseInt(soLuongObj.toString());
                    chiTiet.setSoLuongMua(soLuong);
                } else {
                    chiTiet.setSoLuongMua(1);
                }
                // Set giá bán thời điểm
                if (chiTietMap.get("giaBanThoiDiem") != null) {
                    Object giaBanObj = chiTietMap.get("giaBanThoiDiem");
                    chiTiet.setGiaBanThoiDiem(new java.math.BigDecimal(giaBanObj.toString()));
                } else {
                    chiTiet.setGiaBanThoiDiem(java.math.BigDecimal.ZERO);
                }
                // Set tổng tiền một sản phẩm
                if (chiTietMap.get("tongTienMotSanPham") != null) {
                    Object tongTienObj = chiTietMap.get("tongTienMotSanPham");
                    chiTiet.setTongTienMotSanPham(new java.math.BigDecimal(tongTienObj.toString()));
                } else {
                    chiTiet.setTongTienMotSanPham(java.math.BigDecimal.ZERO);
                }
                
                chiTietList.add(chiTiet);
            }
            // FIX: set donHang cho từng chi tiết
            for (vn.fpoly.backend_datn.Entity.ChiTietDonHang chiTiet : chiTietList) {
                chiTiet.setDonHang(donHang);
            }
            donHang.setChiTietDonHangList(chiTietList);
        }
        
        return donHang;
    }
}
