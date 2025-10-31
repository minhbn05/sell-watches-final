package vn.fpoly.backend_datn.Dto;

public class DanhGiaSanPhamDTO {
    private Long id;
    private String noiDung;
    private Integer soSao;
    private String trangThai;
    private String hoTen; // tên khách hàng
    private String tenSanPham; // tên sản phẩm

    // Constructor
    public DanhGiaSanPhamDTO(Long id, String noiDung, Integer soSao, String trangThai, String hoTen, String tenSanPham) {
        this.id = id;
        this.noiDung = noiDung;
        this.soSao = soSao;
        this.trangThai = trangThai;
        this.hoTen = hoTen;
        this.tenSanPham = tenSanPham;
    }

    // Getters và setters
    // ...
}