package vn.fpoly.backend_datn.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class KhuyenMaiDTO {
    private Integer idKhuyenMai;
    private String maKhuyenMai;
    private String tenKhuyenMai;
    private Float giaTriKhuyenMai;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private String dieuKienApDung;
    private String trangThai;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayUpdate;
    private Integer soLuong;
    private String nguoiSuDungId;
    private String nguoiSuDungTen;
    private String loaiKhuyenMai;
    private String phanLoaiKhachHang;
    private List<Integer> nguoiSuDungIds;
}
