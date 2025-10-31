package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "tra_hang")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TraHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tra_hang")
    private Integer idTraHang;

    @ManyToOne
    @JoinColumn(name = "id_don_hang")
    private DonHang donHang;

    @ManyToOne
    @JoinColumn(name = "id_nguoi_dung")
    private NguoiDung nguoiDung;

    @Column(name = "ngay_tra")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngayTra;

    @Column(name = "ly_do")
    private String lyDo;

    @Column(name = "trang_thai")
    private String trangThai;

    @Column(name = "so_tien_hoan")
    private BigDecimal soTienHoan;
}
