package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "anh_dong_ho")
public class AnhDongHo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_anh_dong_ho")
    private int idAnhDongHo;
    @Column(name = "duong_dan_url")
    private String duongDanUrl;

    @ManyToOne
    @JoinColumn(name = "id_san_pham_chi_tiet")
    private SanPhamChiTiet idSanPhamChiTiet;

    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
}
