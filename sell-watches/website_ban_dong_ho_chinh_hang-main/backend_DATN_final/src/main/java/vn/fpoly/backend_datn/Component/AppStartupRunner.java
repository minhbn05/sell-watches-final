package vn.fpoly.backend_datn.Component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import vn.fpoly.backend_datn.Service.KhuyenMaiService;

@Component
public class AppStartupRunner {
    @Autowired
    private KhuyenMaiService khuyenMaiService;

    @EventListener(ApplicationReadyEvent.class)
    public void runAfterStartup() {
        khuyenMaiService.capNhatTrangThaiKhuyenMai();
    }
}
