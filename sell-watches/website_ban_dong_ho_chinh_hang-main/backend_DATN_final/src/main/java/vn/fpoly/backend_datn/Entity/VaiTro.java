package vn.fpoly.backend_datn.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "vai_tro")
public class VaiTro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vai_tro")
    private int idVaiTro;
    @Column(name = "ten_vai_tro")
    private String tenVaiTro;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
    @Column(name = "mo_ta")
    private String moTa;
    @OneToMany(mappedBy = "vaiTro", fetch = FetchType.EAGER)
    @JsonManagedReference("vaiTro-vaiTroQuyenHan")
    private List<VaiTroQuyenHan> vaiTroQuyenHans;
}
