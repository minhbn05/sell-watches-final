package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "serial")
public class Serial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_serial")
    private int idSerial;

    @ManyToOne
    @JoinColumn(name = "id_san_pham_chi_tiet")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private SanPhamChiTiet idSanPhamChiTiet;

    @Column(name = "so_serial")
    private String soSerial;
    @Column(name = "ngay_ban")
    private LocalDateTime ngayBan;
    @Column(name = "trang_thai")
    private String trangThai;

    @Column(name = "id_chi_tiet_don_hang")
    private Long idChiTietDonHang;
}
