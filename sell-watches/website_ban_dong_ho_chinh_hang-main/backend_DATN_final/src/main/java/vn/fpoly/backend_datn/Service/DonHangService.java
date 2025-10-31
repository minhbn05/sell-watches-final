package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.DonHang;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Entity.ChiTietDonHang;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Entity.KhuyenMai;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Repository.DonHangRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Repository.ChiTietDonHangRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.KhuyenMaiRepository;
import vn.fpoly.backend_datn.Repository.KhuyenMaiNguoiDungRepository;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Optional;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import vn.fpoly.backend_datn.Response.DoanhThuResponseDTO;
import vn.fpoly.backend_datn.Response.ThongKeTrangThaiDonHangDTO;
import vn.fpoly.backend_datn.Response.TopSanPhamBanChayDTO;
import vn.fpoly.backend_datn.Service.EmailService;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import vn.fpoly.backend_datn.Entity.KhuyenMaiNguoiDung;
import vn.fpoly.backend_datn.Entity.KhachLe;

@Service
public class DonHangService {
    @Autowired
    private DonHangRepository donHangRepository;
    @Autowired
    private SerialRepository serialRepository;
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private KhuyenMaiRepository khuyenMaiRepository;
    @Autowired
    private KhuyenMaiNguoiDungRepository khuyenMaiNguoiDungRepository;
    @Autowired
    private NguoiDungService nguoiDungService;
    @Autowired
    private KhachLeService khachLeService;
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;
    @Autowired
    private SanPhamService sanPhamService;
    @PersistenceContext
    private EntityManager entityManager;


    public Page<DonHang> getAllDonHang(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return donHangRepository.danhSachDonHang(pageable);
    }

    /**
     * Tạo mới đơn hàng (đặt hàng/checkout)
     * - Kiểm tra user đã dùng mã khuyến mãi này chưa (chỉ tính các đơn KHÔNG bị hủy)
     * - Nếu hợp lệ, lưu đơn hàng, trừ số lượng mã khuyến mãi
     * - Nếu là đơn tại quầy, cập nhật serial cho sản phẩm
     */
    public DonHang createDonHang(DonHang donHang) {
        // Kiểm tra khuyến mãi nếu có
        if (donHang.getKhuyenMai() != null && donHang.getNguoiDung() != null) {
            Integer userId = donHang.getNguoiDung().getIdNguoiDung();
            Integer kmId = donHang.getKhuyenMai().getIdKhuyenMai();
            
            // Lấy khuyến mãi để biết phân loại
            KhuyenMai km = khuyenMaiRepository.findById(kmId).orElse(null);

            // Chỉ chặn sử dụng lại đối với các mã KHÔNG dành riêng cho nhân viên
            if (km == null || !"NHANVIEN".equals(km.getPhanLoaiKhachHang())) {
                Integer soLanSuDung = donHangRepository.countByNguoiDungAndKhuyenMaiNative(userId, kmId);
                if (soLanSuDung > 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn đã sử dụng mã khuyến mãi này rồi!");
                }
            }

            // Kiểm tra số lượng khuyến mãi còn lại
            if (km != null && km.getSoLuong() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã khuyến mãi đã hết!");
            }
            
            // Trừ số lượng khuyến mãi
            if (km != null) {
                km.setSoLuong(km.getSoLuong() - 1);
                khuyenMaiRepository.save(km);
            }
        }

        // Nếu frontend gửi tongTienThucTe thì dùng luôn, nếu không thì fallback về tongTienDonHang
        java.math.BigDecimal tongTienThucTe = donHang.getTongTienThucTe();
        if (tongTienThucTe == null) {
            tongTienThucTe = donHang.getTongTienDonHang();
        }
        donHang.setTongTienThucTe(tongTienThucTe);
        donHang.setNgayTao(java.time.LocalDateTime.now()); // Đảm bảo luôn set ngày tạo hiện tại
        
        // Lưu thông tin khách lẻ nếu là đơn hàng tại quầy
        if ("Tại quầy".equals(donHang.getHinhThucBanHang())) {
            try {
                KhachLe khachLe = khachLeService.timHoacTaoKhachLe(
                    donHang.getHoTenNguoiNhan(),
                    donHang.getSoDienThoaiNguoiNhan(),
                    donHang.getEmailNguoiNhan(),
                    donHang.getDiaChiNhanHang(),
                    donHang.getTongTienDonHang()
                );
                donHang.setKhachLe(khachLe);
            } catch (Exception e) {
                System.err.println("Lỗi khi lưu thông tin khách lẻ: " + e.getMessage());
                // Không throw exception để không ảnh hưởng đến việc tạo đơn hàng
            }
        }
        
        DonHang savedDonHang = donHangRepository.save(donHang);

        // Lưu lịch sử sử dụng mã khuyến mãi
        if (savedDonHang.getKhuyenMai() != null && savedDonHang.getNguoiDung() != null) {
            KhuyenMaiNguoiDung kmnd = new KhuyenMaiNguoiDung();
            kmnd.setKhuyenMai(savedDonHang.getKhuyenMai());
            kmnd.setNguoiDung(savedDonHang.getNguoiDung());
            khuyenMaiNguoiDungRepository.save(kmnd);
        }

        // Nếu là đơn tại quầy, cập nhật serial cho sản phẩm
        if ("Tại quầy".equals(donHang.getHinhThucBanHang()) && donHang.getChiTietDonHangList() != null) {
            for (ChiTietDonHang ctdh : donHang.getChiTietDonHangList()) {
                // Gán đơn hàng cho chi tiết đơn hàng
                ctdh.setDonHang(savedDonHang);
                // Lưu chi tiết đơn hàng
                ChiTietDonHang savedCtdh = chiTietDonHangRepository.save(ctdh);

                // Sửa: cập nhật đúng serial khách đã chọn
                if (ctdh.getSerials() != null) {
                    for (String soSerial : ctdh.getSerials()) {
                        serialRepository.findBySoSerial(soSerial).ifPresent(serial -> {
                            serial.setTrangThai("Đã bán");
                            serial.setNgayBan(savedDonHang.getNgayTao());
                            serial.setIdChiTietDonHang(savedCtdh.getIdChiTietDonHang());
                            serialRepository.save(serial);
                            // Đồng bộ trạng thái sản phẩm cha sau khi bán serial
                            if (serial.getIdSanPhamChiTiet() != null && serial.getIdSanPhamChiTiet().getIdSanPham() != null) {
                                sanPhamService.capNhatTrangThaiTheoTonKho(serial.getIdSanPhamChiTiet().getIdSanPham().getIdSanPham());
                                // Đồng bộ luôn biến thể
                                sanPhamChiTietService.capNhatTrangThaiTheoTonKho(serial.getIdSanPhamChiTiet().getIdSanPhamChiTiet());
                            }
                        });
                    }
                } else {
                    System.out.println("ChiTietDonHang id " + ctdh.getIdChiTietDonHang() + " không có serials!");
                }
            }
        }

        return savedDonHang;
    }

    public DonHang getDonHangById(Long idDonHang) {
        Optional<DonHang> optional = donHangRepository.findById(idDonHang);
        if (optional.isPresent()) {
            return optional.get();
        }
        return null;
    }

    public Optional<DonHang> getDonHangByIdOptional(Long idDonHang) {
        return donHangRepository.findById(idDonHang);
    }

    public DonHang updateDonHang(Long idDonHang, DonHang donHang) {
        if (donHangRepository.existsById(idDonHang)) {
            donHang.setIdDonHang(idDonHang);
            // Nếu frontend gửi tongTienThucTe thì dùng luôn, nếu không thì fallback về tongTienDonHang
            java.math.BigDecimal tongTienThucTe = donHang.getTongTienThucTe();
            if (tongTienThucTe == null) {
                tongTienThucTe = donHang.getTongTienDonHang();
            }
            donHang.setTongTienThucTe(tongTienThucTe);
            return donHangRepository.save(donHang);
        }
        return null;
    }

    public void deleteDonHang(Long idDonHang) {
        donHangRepository.deleteById(idDonHang);
    }

    public Page<DonHang> getAllDonHang(Pageable pageable) {
        return donHangRepository.findAll(pageable);
    }

    public Page<DonHang> sortDonHangByTongTien(String sortDirection, Pageable pageable) {
        if ("asc".equalsIgnoreCase(sortDirection)) {
            return donHangRepository.findAllByOrderByTongTienDonHangAsc(pageable);
        } else {
            return donHangRepository.findAllByOrderByTongTienDonHangDesc(pageable);
        }
    }

    public Page<DonHang> boLocDonHang(
            String keyword,
            String trangThaiDonHang,
            String phuongThucThanhToan,
            Integer trangThaiThanhToan,
            String hinhThucBanHang,
            int pageDH, int sizeDH) {
        Pageable pageable = PageRequest.of(pageDH, sizeDH);
        return donHangRepository.searchWithFilter(
                keyword,
                trangThaiDonHang,
                phuongThucThanhToan,
                trangThaiThanhToan,
                hinhThucBanHang,
                pageable
        );
    }

    public DonHang cancelDonHang(Long idDonHang) {
        return updateFields(idDonHang, Map.of("trangThaiDonHang", "Đã hủy", "ngayUpdate", java.time.LocalDateTime.now()));
    }

    /**
     * Cập nhật các trường động cho đơn hàng (trạng thái, thanh toán, ...)
     * - Nếu chuyển sang trạng thái Đã hủy và có khuyến mãi thì hoàn lại số lượng (KHÔNG xóa mapping user-khuyến mãi)
     * - Tự động cập nhật các mốc thời gian xác nhận/giao/hoàn thành
     * - Tự động cập nhật phân loại khách hàng khi đơn hàng hoàn thành
     */
    public DonHang updateFields(Long idDonHang, Map<String, Object> updates) {
        Optional<DonHang> optional = donHangRepository.findById(idDonHang);
        if (optional.isPresent()) {
            DonHang donHang = optional.get();
            String oldTrangThai = donHang.getTrangThaiDonHang();
            String newTrangThai = updates.containsKey("trangThaiDonHang") ? (String) updates.get("trangThaiDonHang") : oldTrangThai;

            // Cập nhật các trường động
            updates.forEach((key, value) -> {
                switch (key) {
                    case "trangThaiDonHang" -> donHang.setTrangThaiDonHang((String) value);
                    case "trangThaiThanhToan" -> donHang.setTrangThaiThanhToan((Integer) value);
                    case "phuongThucThanhToan" -> donHang.setPhuongThucThanhToan((String) value);
                    case "hinhThucBanHang" -> donHang.setHinhThucBanHang((String) value);
                    case "ngayUpdate" -> donHang.setNgayUpdate((java.time.LocalDateTime) value);
                    case "lyDoHuy" -> donHang.setLyDoHuy((String) value);
                }
            });

            // Cập nhật các mốc thời gian trạng thái
            LocalDateTime now = LocalDateTime.now();
            if (!oldTrangThai.equals(newTrangThai)) {
                switch (newTrangThai) {
                    case "Đã xác nhận":
                        if (donHang.getThoiGianXacNhan() == null) {
                            donHang.setThoiGianXacNhan(now);
                        }
                        // Gửi email xác nhận khi đơn hàng được xác nhận
                        emailService.sendOrderConfirmation(donHang);
                        break;
                    case "Đang giao":
                        if (donHang.getThoiGianDangGiao() == null) {
                            donHang.setThoiGianDangGiao(now);
                        }
                        break;
                    case "Hoàn thành":
                        if (donHang.getThoiGianHoanThanh() == null) {
                            donHang.setThoiGianHoanThanh(now);
                        }
                        // Chỉ cập nhật trạng thái thanh toán thành "Đã thanh toán" nếu đơn hàng chưa được trả
                        // Nếu đơn hàng đã được trả (trạng thái thanh toán = 2 hoặc 3), thì giữ nguyên
                        Integer trangThaiThanhToanHienTai = donHang.getTrangThaiThanhToan();
                        if (trangThaiThanhToanHienTai == null || trangThaiThanhToanHienTai == 0) {
                            donHang.setTrangThaiThanhToan(1); // Đã thanh toán
                        }
                        
                        // Tự động cập nhật phân loại khách hàng khi đơn hàng hoàn thành
                        if (donHang.getNguoiDung() != null) {
                            nguoiDungService.capNhatPhanLoaiKhachHang(donHang.getNguoiDung().getIdNguoiDung());
                        }
                        break;
                }
            }

            // Nếu chuyển sang trạng thái Đã hủy thì xử lý hoàn lại tài nguyên
            if (!oldTrangThai.equals(newTrangThai) && "Đã hủy".equals(newTrangThai)) {
                // Hoàn lại số lượng khuyến mãi nếu có (KHÔNG xóa mapping user-khuyến mãi)
                if (donHang.getKhuyenMai() != null && donHang.getNguoiDung() != null) {
                    KhuyenMai km = khuyenMaiRepository.findById(donHang.getKhuyenMai().getIdKhuyenMai()).orElse(null);
                    if (km != null) {
                        km.setSoLuong(km.getSoLuong() + 1);
                        khuyenMaiRepository.save(km);
                    }
                }

                // Hoàn lại serial về trạng thái "Còn hàng" và cập nhật tồn kho
                if (donHang.getChiTietDonHangList() != null) {
                    for (ChiTietDonHang ct : donHang.getChiTietDonHangList()) {
                        // Tìm các serial đã bán cho chi tiết đơn hàng này
                        List<Serial> serials = serialRepository.findByIdChiTietDonHangAndTrangThai(ct.getIdChiTietDonHang(), "Đã bán");
                        for (Serial serial : serials) {
                            // Hoàn lại serial về trạng thái "Còn hàng"
                            serial.setTrangThai("Còn hàng");
                            serial.setNgayBan(null);
                            serial.setIdChiTietDonHang(null);
                            serialRepository.save(serial);
                        }

                        // Cập nhật lại tồn kho cho biến thể sản phẩm
                        if (ct.getSanPhamChiTiet() != null) {
                            sanPhamChiTietService.updateSoLuongTonKho(ct.getSanPhamChiTiet().getIdSanPhamChiTiet());
                            // Đồng bộ trạng thái sản phẩm cha
                            if (ct.getSanPhamChiTiet().getIdSanPham() != null) {
                                sanPhamService.capNhatTrangThaiTheoTonKho(ct.getSanPhamChiTiet().getIdSanPham().getIdSanPham());
                                sanPhamChiTietService.capNhatTrangThaiTheoTonKho(ct.getSanPhamChiTiet().getIdSanPhamChiTiet());
                            }
                        }
                    }
                }
            }
            donHang.setNgayUpdate(java.time.LocalDateTime.now());
            return donHangRepository.save(donHang);
        }
        return null;
    }

    public List<DonHang> getDonHangByNguoiDung(Integer idNguoiDung) {
        return donHangRepository.findByNguoiDung_IdNguoiDung(idNguoiDung);
    }

    /**
     * Cập nhật trạng thái thanh toán đơn hàng theo mã đơn hàng (dùng cho VNPay)
     * - Nếu thanh toán thành công qua VNPay thì chỉ cập nhật trạng thái thanh toán, KHÔNG tự động xác nhận đơn, KHÔNG cập nhật serial
     */
    public void capNhatTrangThaiThanhToan(String maDonHang, String trangThai) {
        DonHang donHang = donHangRepository.findByMaDonHang(maDonHang);
        if (donHang != null) {
            if ("Đã thanh toán".equals(trangThai)) {
                donHang.setTrangThaiDonHang("Chờ xác nhận");
            } else {
                donHang.setTrangThaiDonHang(trangThai);
            }
            // Chỉ cập nhật trạng thái thanh toán thành "Đã thanh toán" nếu đơn hàng chưa được trả
            // Nếu đơn hàng đã được trả (trạng thái thanh toán = 2 hoặc 3), thì giữ nguyên
            Integer trangThaiThanhToanHienTai = donHang.getTrangThaiThanhToan();
            if (trangThaiThanhToanHienTai == null || trangThaiThanhToanHienTai == 0) {
                donHang.setTrangThaiThanhToan(1); // 1 = đã thanh toán
            }
            donHang.setNgayUpdate(java.time.LocalDateTime.now());
            donHangRepository.save(donHang);
        }
    }

    public java.math.BigDecimal tinhTongDoanhThuKhuyenMaiHoanThanh() {
        List<DonHang> donHangHoanThanh = donHangRepository.findByTrangThaiDonHang("Hoàn thành");
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (DonHang dh : donHangHoanThanh) {
            if (dh.getTongTienThucTe() != null) {
                total = total.add(dh.getTongTienThucTe());
            }
        }
        return total;
    }

    public Long demDonHangTheoTrangThai(String trangThai) {
        return donHangRepository.countByTrangThaiDonHang(trangThai);
    }

    /**
     * Lấy danh sách người dùng đã sử dụng khuyến mãi (chỉ tính các đơn KHÔNG bị hủy)
     */
    public List<NguoiDung> getNguoiDungSuDungKhuyenMai(Integer idKhuyenMai) {
        List<DonHang> donHangs = donHangRepository.findByKhuyenMai_IdKhuyenMai(idKhuyenMai);
        return donHangs.stream()
                .filter(donHang -> donHang.getNguoiDung() != null && !"Đã hủy".equals(donHang.getTrangThaiDonHang()))
                .map(DonHang::getNguoiDung)
                .distinct()
                .collect(Collectors.toList());
    }

    public DoanhThuResponseDTO thongKeDoanhThu(int year, String status, Integer month, Integer day) {
        List<DonHang> donHangs;
        // Nếu status null hoặc 'Tất cả', chỉ lấy đơn 'Hoàn thành'
        if (status == null || status.isEmpty() || status.equals("Tất cả")) {
            donHangs = donHangRepository.findAll().stream()
                .filter(dh -> "Hoàn thành".equals(dh.getTrangThaiDonHang()))
                .toList();
        } else {
            donHangs = donHangRepository.findAll().stream()
                .filter(dh -> status.equals(dh.getTrangThaiDonHang()))
                .toList();
        }
        // Lọc theo năm
        donHangs = donHangs.stream()
                .filter(dh -> dh.getNgayTao() != null && dh.getNgayTao().getYear() == year)
                .toList();

        DoanhThuResponseDTO dto = new DoanhThuResponseDTO();
        
        if (month == null) {
            // Thống kê theo tháng
            long tongDoanhThu = 0L;
            int tongDonHang = donHangs.size();
            List<Long> doanhThuTheoThang = new java.util.ArrayList<>();
            List<Integer> donHangTheoThang = new java.util.ArrayList<>();
            java.util.List<String> categories = new java.util.ArrayList<>();
            for (int i = 0; i < 12; i++) {
                doanhThuTheoThang.add(0L);
                donHangTheoThang.add(0);
                categories.add("Th" + (i+1));
            }
            for (DonHang dh : donHangs) {
                if (dh.getNgayTao() != null) {
                    int m = dh.getNgayTao().getMonthValue() - 1; // 0-based
                    java.math.BigDecimal tongTien = dh.getTongTienThucTe();
                    long tien = tongTien != null ? tongTien.longValue() : 0L;
                    doanhThuTheoThang.set(m, doanhThuTheoThang.get(m) + tien);
                    donHangTheoThang.set(m, donHangTheoThang.get(m) + 1);
                    tongDoanhThu += tien;
                }
            }
            dto.setTongDoanhThu(tongDoanhThu);
            dto.setTongDonHang(tongDonHang);
            dto.setDoanhThuTheoThang(doanhThuTheoThang);
            dto.setDonHangTheoThang(donHangTheoThang);
            dto.setCategories(categories);
        } else if (day == null) {
            // Thống kê theo ngày trong tháng
            java.time.YearMonth yearMonth = java.time.YearMonth.of(year, month);
            int daysInMonth = yearMonth.lengthOfMonth();
            List<Long> doanhThuTheoNgay = new java.util.ArrayList<>();
            List<Integer> donHangTheoNgay = new java.util.ArrayList<>();
            java.util.List<String> categories = new java.util.ArrayList<>();
            for (int i = 0; i < daysInMonth; i++) {
                doanhThuTheoNgay.add(0L);
                donHangTheoNgay.add(0);
                categories.add(String.valueOf(i+1));
            }
            long tongDoanhThu = 0L;
            int tongDonHang = 0;
            for (DonHang dh : donHangs) {
                if (dh.getNgayTao() != null && dh.getNgayTao().getMonthValue() == month) {
                    int dayOfMonth = dh.getNgayTao().getDayOfMonth() - 1;
                    java.math.BigDecimal tongTien = dh.getTongTienThucTe();
                    long tien = tongTien != null ? tongTien.longValue() : 0L;
                    doanhThuTheoNgay.set(dayOfMonth, doanhThuTheoNgay.get(dayOfMonth) + tien);
                    donHangTheoNgay.set(dayOfMonth, donHangTheoNgay.get(dayOfMonth) + 1);
                    tongDoanhThu += tien;
                    tongDonHang++;
                }
            }
            dto.setTongDoanhThu(tongDoanhThu);
            dto.setTongDonHang(tongDonHang);
            dto.setDoanhThuTheoNgay(doanhThuTheoNgay);
            dto.setDonHangTheoNgay(donHangTheoNgay);
            dto.setCategories(categories);
        } else {
            // Thống kê theo giờ trong ngày
            List<Long> doanhThuTheoGio = new java.util.ArrayList<>();
            List<Integer> donHangTheoGio = new java.util.ArrayList<>();
            java.util.List<String> categories = new java.util.ArrayList<>();
            for (int i = 0; i < 24; i++) {
                doanhThuTheoGio.add(0L);
                donHangTheoGio.add(0);
                categories.add(String.valueOf(i) + "h");
            }
            long tongDoanhThu = 0L;
            int tongDonHang = 0;
            for (DonHang dh : donHangs) {
                if (dh.getNgayTao() != null && 
                    dh.getNgayTao().getMonthValue() == month && 
                    dh.getNgayTao().getDayOfMonth() == day) {
                    int hour = dh.getNgayTao().getHour();
                    java.math.BigDecimal tongTien = dh.getTongTienThucTe();
                    long tien = tongTien != null ? tongTien.longValue() : 0L;
                    doanhThuTheoGio.set(hour, doanhThuTheoGio.get(hour) + tien);
                    donHangTheoGio.set(hour, donHangTheoGio.get(hour) + 1);
                    tongDoanhThu += tien;
                    tongDonHang++;
                }
            }
            dto.setTongDoanhThu(tongDoanhThu);
            dto.setTongDonHang(tongDonHang);
            dto.setDoanhThuTheoGio(doanhThuTheoGio);
            dto.setDonHangTheoGio(donHangTheoGio);
            dto.setCategories(categories);
        }
        return dto;
    }

    public List<TopSanPhamBanChayDTO> getTopSanPhamBanChay(Integer year, Integer month, Integer day, String status, int limit) {
        List<Object[]> results = chiTietDonHangRepository.findTopSanPhamBanChay(year, month, day, status);
        return results.stream()
                .limit(limit)
                .map(row -> new TopSanPhamBanChayDTO(
                        (String) row[0],  // ten_san_pham
                        ((Number) row[1]).longValue()  // total_sold
                ))
                .collect(Collectors.toList());
    }

    public List<ThongKeTrangThaiDonHangDTO> thongKeTrangThaiDonHang(Integer year, Integer month, Integer day) {
        List<Object[]> raw = donHangRepository.thongKeTrangThaiDonHang(year, month, day);
        return raw.stream()
                .map(row -> new ThongKeTrangThaiDonHangDTO((String) row[0], ((Number) row[1]).longValue()))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<vn.fpoly.backend_datn.Response.TopKhachHangDTO> topKhachHangOnline(Integer year, Integer month, Integer day, int limit) {
        List<Object[]> raw = donHangRepository.topKhachHangOnline(year, month, day);
        return raw.stream()
                .map(row -> new vn.fpoly.backend_datn.Response.TopKhachHangDTO(
                        (String) row[0],
                        ((Number) row[1]).longValue()
                ))
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    public byte[] xuatHoaDonWord(Long idDonHang) throws Exception {
        DonHang dh = findById(idDonHang);
        if (dh == null) throw new IllegalArgumentException("Không tìm thấy đơn hàng");

        // Dùng Apache POI tạo file DOCX đơn giản
        org.apache.poi.xwpf.usermodel.XWPFDocument doc = new org.apache.poi.xwpf.usermodel.XWPFDocument();

        // Header công ty (logo + thông tin)
        addCompanyHeader(doc);

        // Tiêu đề
        var title = doc.createParagraph();
        title.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
        var runTitle = title.createRun();
        runTitle.setBold(true);
        runTitle.setFontFamily("Times New Roman");
        runTitle.setFontSize(18);
        runTitle.setText("HÓA ĐƠN BÁN HÀNG");
        runTitle.addBreak();

        // Bảng thông tin đơn hàng (phần bên phải modal)
        var infoTable = doc.createTable(1, 2);
        setTableWidthPct(infoTable, 100);
        // Dòng đầu làm dummy, sẽ được thay bởi addInfoRow
        addInfoRow(infoTable, "Mã đơn hàng", dh.getMaDonHang());
        addInfoRow(infoTable, "Họ tên người nhận", safe(
                dh.getNguoiDung() != null ? dh.getNguoiDung().getHoTen() : dh.getHoTenNguoiNhan()));
        addInfoRow(infoTable, "Số điện thoại người nhận", safe(dh.getSoDienThoaiNguoiNhan()));
        addInfoRow(infoTable, "Email người nhận", safe(dh.getEmailNguoiNhan()));
        addInfoRow(infoTable, "Địa chỉ nhận hàng", safe(dh.getDiaChiNhanHang()));
        addInfoRow(infoTable, "Tài khoản đặt hàng", safe(dh.getNguoiDung() != null ? dh.getNguoiDung().getHoTen() : ""));
        addInfoRow(infoTable, "Hình thức bán hàng", safe(dh.getHinhThucBanHang()));
        addInfoRow(infoTable, "Phương thức thanh toán", safe(dh.getPhuongThucThanhToan()));
        addInfoRow(infoTable, "Trạng thái thanh toán", parseTrangThaiThanhToan(dh.getTrangThaiThanhToan()));
        addInfoRow(infoTable, "Khuyến mãi", dh.getKhuyenMai() != null ? safe(dh.getKhuyenMai().getTenKhuyenMai()) : "Không áp dụng");
        addInfoRow(infoTable, "Ngày đặt hàng", formatDateTime(dh.getNgayTao()));
        addInfoRow(infoTable, "Thời gian xác nhận", formatDateTime(dh.getThoiGianXacNhan()));
        addInfoRow(infoTable, "Thời gian đang giao", formatDateTime(dh.getThoiGianDangGiao()));
        addInfoRow(infoTable, "Thời gian hoàn thành", formatDateTime(dh.getThoiGianHoanThanh()));
        addInfoRow(infoTable, "Trạng thái đơn hàng", safe(dh.getTrangThaiDonHang()));

        // Làm nổi bật cột trái của bảng thông tin
        styleInfoTable(infoTable);

        // Khoảng trống
        doc.createParagraph().createRun().addBreak();

        // Bảng sản phẩm (phần bên trái modal)
        var table = doc.createTable(1, 6);
        setTableWidthPct(table, 100);
        var header = table.getRow(0);
        setHeaderCell(header.getCell(0), "STT");
        setHeaderCell(header.getCell(1), "Tên sản phẩm");
        setHeaderCell(header.getCell(2), "Số serial");
        setHeaderCell(header.getCell(3), "Số lượng");
        setHeaderCell(header.getCell(4), "Đơn giá");
        setHeaderCell(header.getCell(5), "Thành tiền");

        int idx = 1;
        java.util.List<vn.fpoly.backend_datn.Entity.ChiTietDonHang> chiTietList = dh.getChiTietDonHangList();
        if (chiTietList != null) {
            for (var ct : chiTietList) {
                var row = table.createRow();
                setBodyCell(row.getCell(0), String.valueOf(idx++), org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER, false);
                String tenSp = ct.getSanPhamChiTiet() != null && ct.getSanPhamChiTiet().getIdSanPham() != null
                        ? ct.getSanPhamChiTiet().getIdSanPham().getTenSanPham() : "";
                setBodyCell(row.getCell(1), tenSp, org.apache.poi.xwpf.usermodel.ParagraphAlignment.LEFT, false);
                // Nối serial theo chi tiết đơn
                String serials = "";
                try {
                    var list = serialRepository.findByIdChiTietDonHangAndTrangThai(ct.getIdChiTietDonHang(), "Đã bán");
                    if (list != null && !list.isEmpty()) {
                        serials = String.join(", ", list.stream().map(vn.fpoly.backend_datn.Entity.Serial::getSoSerial).toList());
                    }
                } catch (Exception ignore) {}
                setBodyCell(row.getCell(2), serials, org.apache.poi.xwpf.usermodel.ParagraphAlignment.LEFT, false);
                setBodyCell(row.getCell(3), String.valueOf(ct.getSoLuongMua()), org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER, false);
                setBodyCell(row.getCell(4), formatCurrency(ct.getGiaBanThoiDiem()), org.apache.poi.xwpf.usermodel.ParagraphAlignment.RIGHT, false);
                setBodyCell(row.getCell(5), formatCurrency(ct.getTongTienMotSanPham()), org.apache.poi.xwpf.usermodel.ParagraphAlignment.RIGHT, true);
            }
        }

        var sum = doc.createParagraph();
        sum.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.RIGHT);
        var sumRun = sum.createRun();
        sumRun.setFontFamily("Times New Roman");
        sumRun.setBold(true);
        sumRun.setFontSize(12);
        java.math.BigDecimal tong = dh.getTongTienThucTe() != null ? dh.getTongTienThucTe() : dh.getTongTienDonHang();
        sumRun.setText("Tổng tiền: " + formatCurrency(tong));

        // Footer: bằng chữ + chữ ký
        addFooter(doc, tong);

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        doc.write(baos);
        doc.close();
        return baos.toByteArray();
    }

    private static String safe(Object o) { return o == null ? "" : o.toString(); }
    private static String formatDateTime(java.time.temporal.TemporalAccessor d) {
        try {
            if (d == null) return "";
            java.time.format.DateTimeFormatter f = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return java.time.LocalDateTime.from(d).format(f);
        } catch (Exception e) { return ""; }
    }
    private static String parseTrangThaiThanhToan(Integer t) {
        if (t == null) return "Chưa thanh toán";
        return switch (t) {
            case 1 -> "Đã thanh toán";
            case 2 -> "Chờ hoàn tiền";
            case 3 -> "Đã hoàn tiền";
            default -> "Chưa thanh toán";
        };
    }
    private static void addInfoRow(org.apache.poi.xwpf.usermodel.XWPFTable table, String key, String value) {
        var row = table.createRow();
        setBodyCell(row.getCell(0), key, org.apache.poi.xwpf.usermodel.ParagraphAlignment.LEFT, true);
        setBodyCell(row.getCell(1), value != null ? value : "", org.apache.poi.xwpf.usermodel.ParagraphAlignment.LEFT, false);
    }

    // ===== Helpers for styling =====
    private static void setTableWidthPct(org.apache.poi.xwpf.usermodel.XWPFTable table, int pct) {
        var ctTblPr = table.getCTTbl().getTblPr() == null ? table.getCTTbl().addNewTblPr() : table.getCTTbl().getTblPr();
        var width = ctTblPr.isSetTblW() ? ctTblPr.getTblW() : ctTblPr.addNewTblW();
        width.setType(org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth.PCT);
        width.setW(java.math.BigInteger.valueOf(pct * 50L)); // 100% = 5000
    }

    private static void setHeaderCell(org.apache.poi.xwpf.usermodel.XWPFTableCell cell, String text) {
        cell.removeParagraph(0);
        var p = cell.addParagraph();
        p.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
        var r = p.createRun();
        r.setFontFamily("Times New Roman");
        r.setBold(true);
        r.setFontSize(11);
        r.setText(text);
        cell.setColor("E7EFF9");
    }

    private static void setBodyCell(org.apache.poi.xwpf.usermodel.XWPFTableCell cell, String text,
                                    org.apache.poi.xwpf.usermodel.ParagraphAlignment align, boolean bold) {
        cell.removeParagraph(0);
        var p = cell.addParagraph();
        p.setAlignment(align);
        var r = p.createRun();
        r.setFontFamily("Times New Roman");
        r.setFontSize(11);
        r.setBold(bold);
        r.setText(text == null ? "" : text);
    }

    private static void styleInfoTable(org.apache.poi.xwpf.usermodel.XWPFTable table) {
        // Tô màu cột 1, làm đậm
        for (int i = 1; i < table.getNumberOfRows(); i++) {
            var row = table.getRow(i);
            if (row.getCell(0) != null) {
                row.getCell(0).setColor("F3F6F9");
            }
        }
    }

    private static String formatCurrency(java.math.BigDecimal v) {
        if (v == null) return "";
        java.text.NumberFormat nf = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(v);
    }

    private static void removeTableBorders(org.apache.poi.xwpf.usermodel.XWPFTable table) {
        var ctTblPr = table.getCTTbl().getTblPr() == null ? table.getCTTbl().addNewTblPr() : table.getCTTbl().getTblPr();
        var borders = ctTblPr.isSetTblBorders() ? ctTblPr.getTblBorders() : ctTblPr.addNewTblBorders();
        if (borders.isSetTop()) borders.unsetTop();
        if (borders.isSetBottom()) borders.unsetBottom();
        if (borders.isSetLeft()) borders.unsetLeft();
        if (borders.isSetRight()) borders.unsetRight();
        if (borders.isSetInsideH()) borders.unsetInsideH();
        if (borders.isSetInsideV()) borders.unsetInsideV();
    }

    // ===== Header/Footer builders =====
    private static void addCompanyHeader(org.apache.poi.xwpf.usermodel.XWPFDocument doc) {
        var table = doc.createTable(1, 2);
        setTableWidthPct(table, 100);
        removeTableBorders(table);
        // Cột logo
        try {
            // Thử nạp ảnh từ classpath nếu có (ví dụ: src/main/resources/logo/logo.png)
            var res = new org.springframework.core.io.ClassPathResource("image/logo.png");
            if (res.exists()) {
                try (var is = res.getInputStream()) {
                    var cell = table.getRow(0).getCell(0);
                    var p = cell.getParagraphs().get(0);
                    var r = p.createRun();
                    r.addPicture(is, org.apache.poi.xwpf.usermodel.Document.PICTURE_TYPE_PNG, "logo.png",
                            org.apache.poi.util.Units.toEMU(110), org.apache.poi.util.Units.toEMU(60));
                }
            }
        } catch (Exception ignore) {}

        // Cột thông tin chữ
        var cellInfo = table.getRow(0).getCell(1);
        cellInfo.removeParagraph(0);
        var p1 = cellInfo.addParagraph();
        var r1 = p1.createRun();
        r1.setBold(true);
        r1.setFontFamily("Times New Roman");
        r1.setColor("1F4E79");
        r1.setFontSize(13);
        r1.setText("AURATICK - NHÀ PHÂN PHỐI ĐỒNG HỒ ĐEO TAY CHÍNH HÃNG");

        var lines = new String[]{
            "Cơ sở: Số nhà 40 Đường Nội 2 - Đức Thượng - Hoài Đức - Hà Nội",
            "Điện thoại: 036.782.9720   Email: cuahangdonghoauratick@gmail.com",
            "STK: 1029037513 - Lưu Sơn Trường - NH Vietcombank"
        };
        for (String s : lines) {
            var p = cellInfo.addParagraph();
            var r = p.createRun();
            r.setFontFamily("Times New Roman");
            r.setColor("000080");
            r.setFontSize(10);
            r.setText(s);
        }
        // Khoảng trống
        doc.createParagraph().createRun().addBreak();
    }

    private static void addFooter(org.apache.poi.xwpf.usermodel.XWPFDocument doc, java.math.BigDecimal tong) {
        // Bằng chữ
        var pText = doc.createParagraph();
        var rText = pText.createRun();
        rText.setFontFamily("Times New Roman");
        rText.setFontSize(11);
        rText.setText("Bằng chữ:....................................................................................");

        // Ngày tháng và chữ ký
        var pDate = doc.createParagraph();
        pDate.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.RIGHT);
        var rDate = pDate.createRun();
        rDate.setFontFamily("Times New Roman");
        rDate.setItalic(true);
        java.time.LocalDate today = java.time.LocalDate.now();
        rDate.setText("Hà Nội, ngày " + today.getDayOfMonth() + " tháng " + today.getMonthValue() + " năm " + today.getYear());

        var signTable = doc.createTable(1, 2);
        setTableWidthPct(signTable, 100);
        removeTableBorders(signTable);
        var left = signTable.getRow(0).getCell(0);
        var right = signTable.getRow(0).getCell(1);
        left.removeParagraph(0); right.removeParagraph(0);
        var lp = left.addParagraph(); lp.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
        var rp = right.addParagraph(); rp.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
        var lr = lp.createRun(); lr.setFontFamily("Times New Roman"); lr.setFontSize(11); lr.setText("Người mua hàng"); lr.addBreak(); lr.setText("(Ký, ghi rõ họ tên)");
        var rr = rp.createRun(); rr.setFontFamily("Times New Roman"); rr.setFontSize(11); rr.setText("Người bán hàng"); rr.addBreak(); rr.setText("(Ký, ghi rõ họ tên)");
    }

    private static String tienBangChu(java.math.BigDecimal v) {
        try {
            java.math.BigInteger val = v.setScale(0, java.math.RoundingMode.DOWN).toBigInteger();
            String words = readNumberVI(val);
            return words.substring(0,1).toUpperCase() + words.substring(1) + " đồng";
        } catch (Exception e) {
            return formatCurrency(v) + " đồng";
        }
    }

    // Đọc số tiếng Việt cơ bản (đủ tới nghìn tỷ)
    private static String readNumberVI(java.math.BigInteger n) {
        if (n.equals(java.math.BigInteger.ZERO)) return "không";
        String[] dv = {"", " nghìn", " triệu", " tỷ", " nghìn tỷ", " triệu tỷ"};
        String[] cs = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
        String s = n.toString();
        int len = s.length();
        int groups = (len + 2) / 3;
        StringBuilder out = new StringBuilder();
        int start = len - groups * 3;
        if (start < 0) start += 3;
        int idx = 0;
        for (int g = 0; g < groups; g++) {
            int i = start + g * 3;
            int d1 = i >= 0 ? (s.charAt(i) - '0') : 0;
            int d2 = i + 1 >= 0 ? (s.charAt(i + 1) - '0') : 0;
            int d3 = i + 2 >= 0 ? (s.charAt(i + 2) - '0') : 0;
            if (d1 == 0 && d2 == 0 && d3 == 0) { idx++; continue; }
            // hàng trăm
            if (i >= 0) {
                if (d1 > 0) out.append(cs[d1]).append(" trăm");
                else out.append(" không trăm");
            }
            // hàng chục
            if (d2 > 1) {
                out.append(" ").append(cs[d2]).append(" mươi");
                if (d3 == 1) out.append(" mốt");
                else if (d3 == 5) out.append(" lăm");
                else if (d3 != 0) out.append(" ").append(cs[d3]);
            } else if (d2 == 1) {
                out.append(" mười");
                if (d3 == 5) out.append(" lăm");
                else if (d3 != 0) out.append(" ").append(cs[d3]);
            } else { // d2 == 0
                if (d3 != 0) {
                    out.append(" lẻ ").append(cs[d3]);
                }
            }
            out.append(dv[groups - g - 1]);
            idx++;
        }
        return out.toString().trim().replaceAll(" +", " ");
    }

    public DonHang findById(Long id) {
        return donHangRepository.findById(id).orElse(null);
    }
    public DonHang save(DonHang donHang) {
        return donHangRepository.save(donHang);
    }

    public List<DonHang> getDonHangByKhachLeId(Long idKhachLe) {
        return donHangRepository.findByKhachLeId(idKhachLe);
    }

    /**
     * Tính tổng tiền nhập: Giá gốc × Tổng số serial của từng biến thể
     */
    public long tinhTongTienNhap(Integer year, Integer month, Integer day) {
        // Query: Đếm tổng số serial của mỗi biến thể × giá gốc
        String sql = """
            SELECT COALESCE(SUM(spct.gia_goc * serial_count.tong_serial), 0) as tong_tien_nhap
            FROM san_pham_chi_tiet spct
            INNER JOIN (
                SELECT 
                    id_san_pham_chi_tiet,
                    COUNT(*) as tong_serial
                FROM serial 
                GROUP BY id_san_pham_chi_tiet
            ) serial_count ON spct.id_san_pham_chi_tiet = serial_count.id_san_pham_chi_tiet
            WHERE spct.gia_goc IS NOT NULL
            """;
        
        try {
            jakarta.persistence.Query query = entityManager.createNativeQuery(sql);
            Object result = query.getSingleResult();
            
            if (result != null) {
                return ((Number) result).longValue();
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi tính tổng tiền nhập: " + e.getMessage());
        }
        
        return 0L;
    }






}
