package vn.fpoly.backend_datn.Response;

public class GenericUsageDTO {
    private Integer id;
    private Long count;

    public GenericUsageDTO(Integer id, Long count) {
        this.id = id;
        this.count = count;
    }

    public Integer getId() { return id; }
    public Long getCount() { return count; }
}














