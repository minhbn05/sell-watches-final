package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.BoMay;
import vn.fpoly.backend_datn.Repository.BoMayRepository;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Response.GenericUsageDTO;

import java.util.List;

@Service
public class BoMayService {
    @Autowired
    private BoMayRepository boMayRepository;
    @Autowired
    private SanPhamRepository sanPhamRepository;

    public BoMayService(BoMayRepository boMayRepository){
        this.boMayRepository = boMayRepository;
    }

    public Page<BoMay> getAllBoMay(int pageBM, int sizeBM){
        Pageable  pageable = PageRequest.of(pageBM, sizeBM);
        return boMayRepository.danhSachBoMay(pageable);
    }

    public BoMay saveBoMay(BoMay boMay){
        return boMayRepository.save(boMay);
    }

    public void capNhatBoMay(BoMay boMay){
        boMayRepository.save(boMay);
    }

    public void deleteBoMay(Integer idBoMay){
        boMayRepository.deleteById(idBoMay);
    }

    public Page<BoMay> locBoMayTongHop(String tenBoMay, String xuatXuBoMay, int pageBM, int sizeBM){
        Pageable pageable = PageRequest.of(pageBM, sizeBM);
        return boMayRepository.locBoMayTongHop(tenBoMay, xuatXuBoMay, pageable);
    }

    public List<GenericUsageDTO> getUsageCounts() {
        return sanPhamRepository.countSanPhamByBoMay();
    }
}
