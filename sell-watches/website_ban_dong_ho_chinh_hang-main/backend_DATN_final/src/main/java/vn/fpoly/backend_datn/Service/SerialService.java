package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fpoly.backend_datn.Entity.Serial;
import vn.fpoly.backend_datn.Repository.SerialRepository;
import vn.fpoly.backend_datn.Service.SanPhamChiTietService;

import java.util.List;
import java.util.Optional;

/**
 * Service quản lý logic nghiệp vụ liên quan đến Serial
 * Xử lý các thao tác CRUD và truy vấn serial
 */
@Service
public class SerialService {
    
    @Autowired
    private SerialRepository serialRepository;

    @Autowired
    private SanPhamChiTietService sanPhamChiTietService;

    public SerialService(SerialRepository serialRepository) {
        this.serialRepository = serialRepository;
    }
    public Page<Serial> getAllSerial(int pageSR, int sizeSR) {
        Pageable pageable = PageRequest.of(pageSR, sizeSR);
        return serialRepository.findAll(pageable);
    }
    public Page<Serial> getSerialByBienThe(Integer idBienThe, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTiet(idBienThe, pageable);
    }
    public List<Serial> getSerialByBienThe(Integer idBienThe) {
        return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTiet(idBienThe);
    }
    public Optional<Serial> findBySoSerial(String soSerial) {
        return serialRepository.findBySoSerial(soSerial);
    }

    public Serial saveSerial(Serial serial) {
        Serial saved = serialRepository.save(serial);
        if (serial.getIdSanPhamChiTiet() != null) {
            sanPhamChiTietService.updateSoLuongTonKho(serial.getIdSanPhamChiTiet().getIdSanPhamChiTiet());
        }
        return saved;
    }

    public Page<Serial> getSerialByBienTheAndSearch(Integer idBienThe, int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page, size);

        // Logic lọc dựa trên search và status
        if (search != null && !search.trim().isEmpty() && status != null && !status.trim().isEmpty()) {
            return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTietAndSoSerialContainingIgnoreCaseAndTrangThai(idBienThe, search, status, pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTietAndSoSerialContainingIgnoreCase(idBienThe, search, pageable);
        } else if (status != null && !status.trim().isEmpty()) {
            return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idBienThe, status, pageable);
        } else {
            return serialRepository.findByIdSanPhamChiTiet_IdSanPhamChiTiet(idBienThe, pageable);
        }
    }

    public Long countByBienThe(Integer idBienThe) {
        return serialRepository.countByIdSanPhamChiTiet_IdSanPhamChiTiet(idBienThe);
    }
    public Long countByBienTheAndTrangThai(Integer idBienThe, String trangThai) {
        return serialRepository.countByIdSanPhamChiTiet_IdSanPhamChiTietAndTrangThai(idBienThe, trangThai);
    }
}
