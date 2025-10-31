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
@Table(name = "bo_may")
public class BoMay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bo_may")
    private int idBoMay;
    @Column(name = "ma_bo_may")
    private String maBoMay;
    @Column(name = "ten_bo_may")
    private String tenBoMay;
    @Column(name = "xuat_xu_bo_may")
    private String xuatXuBoMay;
    @Column(name = "mo_ta_bo_may")
    private String moTaBoMay;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;

}
