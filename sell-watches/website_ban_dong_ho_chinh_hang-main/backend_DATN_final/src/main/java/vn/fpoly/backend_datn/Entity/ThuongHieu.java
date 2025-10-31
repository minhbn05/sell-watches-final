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
@Table(name = "thuong_hieu")
public class ThuongHieu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_thuong_hieu")
    private int idThuongHieu;
    @Column(name = "ma_thuong_hieu")
    private String maThuongHieu;
    @Column(name = "ten_thuong_hieu")
    private String tenThuongHieu;
    @Column(name = "xuat_xu")
    private String xuatXu;
    @Column(name = "mo_ta")
    private String moTa;
    @Column(name = "logo")
    private String logo;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

}
