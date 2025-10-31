package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonBackReference;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "vai_tro_quyen_han")
public class VaiTroQuyenHan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vai_tro_quyen_han")
    private int idVaiTroQuyenHan;

    @ManyToOne
    @JoinColumn(name = "id_quyen_han")
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"vaiTroQuyenHans"})
    private QuyenHan quyenHan;

    @ManyToOne
    @JoinColumn(name = "id_vai_tro")
    @JsonBackReference("vaiTro-vaiTroQuyenHan")
    private VaiTro vaiTro;

}
