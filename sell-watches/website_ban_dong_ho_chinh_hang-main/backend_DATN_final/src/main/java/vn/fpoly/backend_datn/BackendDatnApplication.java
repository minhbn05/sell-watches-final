package vn.fpoly.backend_datn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BackendDatnApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendDatnApplication.class, args);
    }

}
