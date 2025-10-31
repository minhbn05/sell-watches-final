package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.TraHang;
import vn.fpoly.backend_datn.Entity.DonHang;
import vn.fpoly.backend_datn.Entity.SanPhamChiTiet;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Repository.TraHangRepository;
import vn.fpoly.backend_datn.Repository.DonHangRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.NguoiDungRepository;
import vn.fpoly.backend_datn.Repository.SerialRepository;

import java.util.List;

@Service
public class TraHangService {
    @Autowired
    private TraHangRepository traHangRepository;

    @Autowired
    private DonHangRepository donHangRepository;
    @Autowired
    private SanPhamService sanPhamService;
    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private SerialRepository serialRepository;

    @Transactional
    public String yeuCauTraHang(Long idDonHang, Integer idNguoiDung, String lyDo) {
        try {
            // Kiểm tra đơn hàng tồn tại
            DonHang donHang = donHangRepository.findById(idDonHang)
                    .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

            // Kiểm tra người dùng tồn tại
            NguoiDung nguoiDung = nguoiDungRepository.findById(idNguoiDung)
                    .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

            // Kiểm tra trạng thái đơn hàng đã hoàn thành
            if (!"Hoàn thành".equalsIgnoreCase(donHang.getTrangThaiDonHang())) {
                return "Chỉ có thể trả hàng khi đơn hàng đã hoàn thành.";
            }

            // Kiểm tra thời gian trả hàng (trong vòng 3 ngày sau khi hoàn thành)
            if (donHang.getThoiGianHoanThanh() == null) {
                return "Đơn hàng chưa hoàn thành, không thể trả hàng.";
            }
            java.time.LocalDateTime thoiGianHoanThanh = donHang.getThoiGianHoanThanh();
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.Duration duration = java.time.Duration.between(thoiGianHoanThanh, now);
            if (duration.toDays() > 3) {
                return "Đã quá thời gian trả hàng (3 ngày).";
            }

            // Tạo yêu cầu trả hàng
            TraHang traHang = new TraHang();
            traHang.setDonHang(donHang);
            traHang.setNguoiDung(nguoiDung);
            traHang.setLyDo(lyDo);
            traHang.setTrangThai("Chờ xử lý");
            traHang.setNgayTra(new java.util.Date());
            traHang.setSoTienHoan(donHang.getTongTienDonHang());
            traHangRepository.save(traHang);

            // KHÔNG cập nhật trạng thái đơn hàng khi chỉ mới tạo yêu cầu trả hàng
            // Chỉ cập nhật khi yêu cầu được xác nhận

            // KHÔNG cập nhật kho khi chỉ mới tạo yêu cầu trả hàng
            // Chỉ cập nhật khi yêu cầu được xác nhận

            // TODO: Thực hiện hoàn tiền cho khách (tùy vào phương thức thanh toán)

            return "Yêu cầu trả hàng thành công. Số tiền sẽ được hoàn lại: " + traHang.getSoTienHoan();
        } catch (Exception e) {
            return "Yêu cầu trả hàng thất bại: " + e.getMessage();
        }
    }

    @Transactional
    public String xacNhanTraHang(Integer idTraHang) {
        try {
            TraHang traHang = traHangRepository.findById(idTraHang)
                    .orElseThrow(() -> new RuntimeException("Yêu cầu trả hàng không tồn tại"));
            traHang.setTrangThai("Đã xác nhận");
            traHangRepository.save(traHang);

            // Khi trạng thái trả hàng là 'Đã xác nhận' thì cập nhật đơn hàng và serial
            DonHang donHang = traHang.getDonHang();
            if (donHang != null) {
                // Cập nhật trạng thái đơn hàng thành "Đã trả hàng"
                donHang.setTrangThaiDonHang("Đã trả hàng");
                donHang.setTrangThaiThanhToan(2); // 2 = Chờ hoàn tiền
                donHangRepository.save(donHang);

                // Cập nhật kho: tăng số lượng tồn kho cho từng sản phẩm trong đơn hàng
                List<vn.fpoly.backend_datn.Entity.ChiTietDonHang> chiTietDonHangs = donHang.getChiTietDonHangList();
                for (vn.fpoly.backend_datn.Entity.ChiTietDonHang ct : chiTietDonHangs) {
                    SanPhamChiTiet spct = ct.getSanPhamChiTiet();
                    if (spct != null) {
                        spct.setSoLuongTonKho(spct.getSoLuongTonKho() + ct.getSoLuongMua());
                        sanPhamChiTietRepository.save(spct);
                    }
                }

                // Cập nhật lại serial về 'Còn hàng' cho các serial đã bán trong đơn hàng
                if (donHang.getChiTietDonHangList() != null) {
                    for (vn.fpoly.backend_datn.Entity.ChiTietDonHang ct : donHang.getChiTietDonHangList()) {
                        List<vn.fpoly.backend_datn.Entity.Serial> serials = serialRepository.findByIdChiTietDonHangAndTrangThai(ct.getIdChiTietDonHang(), "Đã bán");
                        for (vn.fpoly.backend_datn.Entity.Serial serial : serials) {
                            serial.setTrangThai("Còn hàng");
                            serial.setNgayBan(null);
                            serial.setIdChiTietDonHang(null);
                            serialRepository.save(serial);
                            // Đồng bộ trạng thái sản phẩm cha sau khi hoàn serial
                            if (serial.getIdSanPhamChiTiet() != null && serial.getIdSanPhamChiTiet().getIdSanPham() != null) {
                                sanPhamService.capNhatTrangThaiTheoTonKho(serial.getIdSanPhamChiTiet().getIdSanPham().getIdSanPham());
                                // Đồng bộ luôn biến thể
                                sanPhamChiTietService.capNhatTrangThaiTheoTonKho(serial.getIdSanPhamChiTiet().getIdSanPhamChiTiet());
                            }
                        }
                    }
                }
            }
            return "Xác nhận trả hàng thành công.";
        } catch (Exception e) {
            return "Xác nhận trả hàng thất bại: " + e.getMessage();
        }
    }

    @Transactional
    public String tuChoiTraHang(Integer idTraHang, String lyDoTuChoi) {
        try {
            TraHang traHang = traHangRepository.findById(idTraHang)
                    .orElseThrow(() -> new RuntimeException("Yêu cầu trả hàng không tồn tại"));
            traHang.setTrangThai("Từ chối");
            if (lyDoTuChoi != null && !lyDoTuChoi.isEmpty()) {
                traHang.setLyDo(traHang.getLyDo() + " | Lý do từ chối: " + lyDoTuChoi);
            }
            traHangRepository.save(traHang);

            // Đảm bảo trạng thái đơn hàng vẫn là "Hoàn thành" khi từ chối trả hàng
            DonHang donHang = traHang.getDonHang();
            if (donHang != null && !"Hoàn thành".equals(donHang.getTrangThaiDonHang())) {
                // Lưu trạng thái thanh toán hiện tại
                Integer trangThaiThanhToanHienTai = donHang.getTrangThaiThanhToan();
                
                // Cập nhật trạng thái đơn hàng
                donHang.setTrangThaiDonHang("Hoàn thành");
                donHangRepository.save(donHang);
                
                // Khôi phục trạng thái thanh toán nếu đã bị ghi đè
                if (trangThaiThanhToanHienTai != null && trangThaiThanhToanHienTai != 1) {
                    donHang.setTrangThaiThanhToan(trangThaiThanhToanHienTai);
                    donHangRepository.save(donHang);
                }
            }

            return "Yêu cầu trả hàng đã bị từ chối.";
        } catch (Exception e) {
            return "Từ chối yêu cầu trả hàng thất bại: " + e.getMessage();
        }
    }

    public List<TraHang> findByMaDonHang(String maDonHang) {
        return traHangRepository.findByDonHang_MaDonHang(maDonHang);
    }
}
