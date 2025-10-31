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
@Table(name = "day_deo")
public class DayDeo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_day_deo")
    private int idDayDeo;
    @Column(name = "ma_day_deo")
    private String maDayDeo;
    @Column(name = "ten_chat_lieu_day")
    private String tenChatLieuDay;
    @Column(name = "mau_sac_day")
    private String mauSacDay;
    @Column(name = "kich_thuoc")
    private String kichThuoc;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_update")
    private LocalDateTime ngayUpdate;
}
