package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.DayDeo;
import vn.fpoly.backend_datn.Repository.DayDeoRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;

import java.util.List;

@Service
public class DayDeoService {
    @Autowired
    private DayDeoRepository dayDeoRepository;
    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    public DayDeoService(DayDeoRepository dayDeoRepository){
        this.dayDeoRepository = dayDeoRepository;
    }

    public Page<DayDeo> getAllDayDeo(int pageDD, int sizeDD){
        Pageable pageable = PageRequest.of(pageDD, sizeDD);
        return dayDeoRepository.danhSachDayDeo(pageable);
    }

    public DayDeo saveDayDeo(DayDeo dayDeo){
        return dayDeoRepository.save(dayDeo);
    }

    public void capNhatDayDeo(DayDeo dayDeo){
        dayDeoRepository.save(dayDeo);
    }

    public void deleteDayDeo(Integer idDayDeo){
        dayDeoRepository.deleteById(idDayDeo);
    }

    public Page<DayDeo> locDayDeoTongHop(String tenChatLieuDay, String mauSacDay,String kichThuoc, int pageDD, int sizeDD){
        Pageable pageable = PageRequest.of(pageDD, sizeDD);
        return dayDeoRepository.locDayDeoTongHop(tenChatLieuDay,mauSacDay,kichThuoc, pageable);
    }

    public List<Integer> getUsedDayDeoIds() {
        List<Object[]> rows = sanPhamChiTietRepository.countByDayDeo();
        return rows.stream().map(r -> (Integer) r[0]).toList();
    }
}
