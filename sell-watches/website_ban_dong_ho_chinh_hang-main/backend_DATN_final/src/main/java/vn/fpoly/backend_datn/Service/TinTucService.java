package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.TinTuc;
import vn.fpoly.backend_datn.Repository.TinTucRepository;

import java.util.List;
import java.util.Optional;

@Service
public class TinTucService {
    @Autowired
    private TinTucRepository tinTucRepository;

    public List<TinTuc> getAll() { return tinTucRepository.findAll(); }
    public Optional<TinTuc> getById(Integer id) { return tinTucRepository.findById(id); }
    public TinTuc save(TinTuc tinTuc) { return tinTucRepository.save(tinTuc); }
    public void delete(Integer id) { tinTucRepository.deleteById(id); }
    
    // Thêm method phân trang với join fetch để tối ưu performance
    public Page<TinTuc> getPage(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return tinTucRepository.findAllWithNguoiDung(pageable);
    }
    
    // Lấy tin tức đã đăng để hiển thị ở trang chủ
    public List<TinTuc> getTinTucDaDang() {
        return tinTucRepository.findByTrangThaiWithNguoiDung("Đã đăng");
    }
    
    // Lấy tin tức đã đăng với phân trang
    public Page<TinTuc> getTinTucDaDang(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return tinTucRepository.findByTrangThaiWithNguoiDung("Đã đăng", pageable);
    }
}
