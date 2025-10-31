package vn.fpoly.backend_datn.Response;

public class DanhMucUsageDTO {
    private Integer idDanhMuc;
    private Long count;

    public DanhMucUsageDTO(Integer idDanhMuc, Long count) {
        this.idDanhMuc = idDanhMuc;
        this.count = count;
    }
    public Integer getIdDanhMuc() {
        return idDanhMuc;
    }
    public Long getCount() {
        return count;
    }
}














