package vn.fpoly.backend_datn.Response;

import java.math.BigDecimal;
import java.util.Date;

public class DanhGiaSanPhamResponseDTO {
    private Integer idDanhGia;
    private String tenSanPham;
    private String tenNguoiDung;
    private Integer soSao;
    private String noiDung;
    private String trangThaiPheDuyet;
    private Integer soLuongMua;
    private BigDecimal tongTienMotSanPham;
    private Date ngayTao;
    private BigDecimal giaBan;
    private String mauSac;

    public DanhGiaSanPhamResponseDTO(Integer idDanhGia, String tenSanPham, String tenNguoiDung, Integer soSao, String noiDung, String trangThaiPheDuyet, Integer soLuongMua, BigDecimal tongTienMotSanPham, Date ngayTao, BigDecimal giaBan, String mauSac) {
        this.idDanhGia = idDanhGia;
        this.tenSanPham = tenSanPham;
        this.tenNguoiDung = tenNguoiDung;
        this.soSao = soSao;
        this.noiDung = noiDung;
        this.trangThaiPheDuyet = trangThaiPheDuyet;
        this.soLuongMua = soLuongMua;
        this.tongTienMotSanPham = tongTienMotSanPham;
        this.ngayTao = ngayTao;
        this.giaBan = giaBan;
        this.mauSac = mauSac;
    }

    // Getters and setters
    public Integer getIdDanhGia() { return idDanhGia; }
    public void setIdDanhGia(Integer idDanhGia) { this.idDanhGia = idDanhGia; }
    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
    public String getTenNguoiDung() { return tenNguoiDung; }
    public void setTenNguoiDung(String tenNguoiDung) { this.tenNguoiDung = tenNguoiDung; }
    public Integer getSoSao() { return soSao; }
    public void setSoSao(Integer soSao) { this.soSao = soSao; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public String getTrangThaiPheDuyet() { return trangThaiPheDuyet; }
    public void setTrangThaiPheDuyet(String trangThaiPheDuyet) { this.trangThaiPheDuyet = trangThaiPheDuyet; }
    public Integer getSoLuongMua() { return soLuongMua; }
    public void setSoLuongMua(Integer soLuongMua) { this.soLuongMua = soLuongMua; }
    public BigDecimal getTongTienMotSanPham() { return tongTienMotSanPham; }
    public void setTongTienMotSanPham(BigDecimal tongTienMotSanPham) { this.tongTienMotSanPham = tongTienMotSanPham; }

    public Date getNgayTao() { return ngayTao; }
    public void setNgayTao(Date ngayTao) { this.ngayTao = ngayTao; }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) { this.giaBan = giaBan; }

    public String getMauSac() { return mauSac; }
    public void setMauSac(String mauSac) { this.mauSac = mauSac; }
}

