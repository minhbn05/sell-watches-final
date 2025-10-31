package vn.fpoly.backend_datn.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fpoly.backend_datn.Entity.QuyenHan;
import vn.fpoly.backend_datn.Entity.ThuongHieu;
import vn.fpoly.backend_datn.Entity.VaiTro;
import vn.fpoly.backend_datn.Entity.VaiTroQuyenHan;
import vn.fpoly.backend_datn.Repository.QuyenHanRepository;
import vn.fpoly.backend_datn.Repository.VaiTroQuyenHanRepository;
import vn.fpoly.backend_datn.Repository.VaiTroRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VaiTroService {
    @Autowired
    private VaiTroRepository vaiTroRepository;

    @Autowired
    private VaiTroQuyenHanRepository vaiTroQuyenHanRepository;

    @Autowired
    private QuyenHanRepository quyenHanRepository;

    public Page<VaiTro> getAllVaiTro(int pageVT, int sizeVT) {
        Pageable pageable = PageRequest.of(pageVT, sizeVT);
        return vaiTroRepository.danhSachVaiTro(pageable);
    }

    public VaiTro saveVaiTro(VaiTro vaiTro) {
        return vaiTroRepository.save(vaiTro);
    }

    public void xoaVaiTro(Integer idVaiTro) {
        vaiTroQuyenHanRepository.deleteByVaiTroId(idVaiTro);
        vaiTroRepository.deleteById(idVaiTro);
    }

    public void capNhatVaiTro(VaiTro vaiTro){
        vaiTroRepository.save(vaiTro);
    }

    // Lấy quyền hạn của vai trò
    public List<QuyenHan> getQuyenHanCuaVaiTro(Integer idVaiTro) {
        List<VaiTroQuyenHan> vaiTroQuyenHans = vaiTroQuyenHanRepository.findByVaiTroId(idVaiTro);
        return vaiTroQuyenHans.stream()
                .map(VaiTroQuyenHan::getQuyenHan)
                .collect(Collectors.toList());
    }

    // Phân quyền cho vai trò
    @Transactional
    public void phanQuyenChoVaiTro(Integer idVaiTro, List<Integer> danhSachIdQuyenHan) {
        // Kiểm tra vai trò có tồn tại không
        Optional<VaiTro> vaiTroOptional = vaiTroRepository.findById(idVaiTro);
        if (!vaiTroOptional.isPresent()) {
            throw new RuntimeException("Vai trò không tồn tại!");
        }

        VaiTro vaiTro = vaiTroOptional.get();

        // Xóa tất cả quyền hạn hiện tại của vai trò
        vaiTroQuyenHanRepository.deleteByVaiTroId(idVaiTro);

        // Thêm quyền hạn mới cho vai trò
        for (Integer idQuyenHan : danhSachIdQuyenHan) {
            Optional<QuyenHan> quyenHanOptional = quyenHanRepository.findById(idQuyenHan);
            if (quyenHanOptional.isPresent()) {
                VaiTroQuyenHan vaiTroQuyenHan = new VaiTroQuyenHan();
                vaiTroQuyenHan.setVaiTro(vaiTro);
                vaiTroQuyenHan.setQuyenHan(quyenHanOptional.get());
                vaiTroQuyenHanRepository.save(vaiTroQuyenHan);
            }
        }
    }
}