package vn.fpoly.backend_datn.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "don_hang_tam")
public class DonHangTam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ma_tam", unique = true)
    private String maTam;
    
    @Column(name = "thong_tin_don_hang", columnDefinition = "TEXT")
    private String thongTinDonHangJson;
    
    @Column(name = "thoi_gian_tao")
    private long thoiGianTao;
    
    @Column(name = "da_su_dung")
    private boolean daSuDung = false;

    // Constructors
    public DonHangTam() {}
    
    public DonHangTam(String maTam, String thongTinDonHangJson, long thoiGianTao) {
        this.maTam = maTam;
        this.thongTinDonHangJson = thongTinDonHangJson;
        this.thoiGianTao = thoiGianTao;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMaTam() {
        return maTam;
    }

    public void setMaTam(String maTam) {
        this.maTam = maTam;
    }

    public String getThongTinDonHangJson() {
        return thongTinDonHangJson;
    }

    public void setThongTinDonHangJson(String thongTinDonHangJson) {
        this.thongTinDonHangJson = thongTinDonHangJson;
    }

    public long getThoiGianTao() {
        return thoiGianTao;
    }

    public void setThoiGianTao(long thoiGianTao) {
        this.thoiGianTao = thoiGianTao;
    }

    public boolean isDaSuDung() {
        return daSuDung;
    }

    public void setDaSuDung(boolean daSuDung) {
        this.daSuDung = daSuDung;
    }
} 