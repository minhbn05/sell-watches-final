package vn.fpoly.backend_datn.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TraHangDTO {
    @NotNull(message = "ID đơn hàng không được để trống")
    private Integer idDonHang;

    @NotNull(message = "ID người dùng không được để trống")
    private Integer idNguoiDung;

    @NotNull(message = "Lý do không được để trống")
    @Size(min = 10, max = 255, message = "Lý do phải từ 10 đến 255 ký tự")
    private String lyDo;
}
