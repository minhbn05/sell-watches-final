package vn.fpoly.backend_datn.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import vn.fpoly.backend_datn.Entity.MauSac;
import vn.fpoly.backend_datn.Entity.NguoiDung;
import vn.fpoly.backend_datn.Service.NguoiDungService;
import vn.fpoly.backend_datn.Service.VaiTroService;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@RestController
public class NguoiDungController {
    @Autowired
    private NguoiDungService nguoiDungService;
    @Autowired
    private VaiTroService vaiTroService;
    @Value("${google.oauth.client.id}")
    private String googleClientId;

    @Value("${google.oauth.client.secret}")
    private String googleClientSecret;

    @Value("${facebook.app.id}")
    private String facebookAppId;

    @Value("${facebook.app.secret}")
    private String facebookAppSecret;

    @GetMapping("/hienThiDanhSachNguoiDung")
    public Map<String, Object> hienThiDanhSachNguoiDung(@RequestParam(name = "pageND", defaultValue = "0") int pageND,
                                                     @RequestParam(name = "sizeND", defaultValue = "10") int sizeND,
                                                        @RequestParam(name = "pageVT", defaultValue = "0") int pageVT,
                                                        @RequestParam(name = "sizeVT", defaultValue = "10") int sizeVT){
        Page<NguoiDung> danhSachNguoiDung = nguoiDungService.getAllNguoiDung(pageND, sizeND);
        Map<String, Object> result = new HashMap<>();
        result.put("listNguoiDung", danhSachNguoiDung.getContent());
        result.put("trangHienTai", danhSachNguoiDung.getNumber());
        result.put("tongSoTrang", danhSachNguoiDung.getTotalPages());
        result.put("listVaiTro", vaiTroService.getAllVaiTro(pageVT, sizeVT));
        result.put("totalElements", danhSachNguoiDung.getTotalElements());
        return result;
    }

    @PostMapping("/themNguoiDungMoi")
    public ResponseEntity<NguoiDung> themNguoiDungMoi(@RequestBody NguoiDung nguoiDung){
        NguoiDung nguoiDungMoi = nguoiDungService.saveNguoiDung(nguoiDung);
        return ResponseEntity.status(HttpStatus.CREATED).body(nguoiDungMoi);
    }

    @PutMapping("/nguoiDungCapNhat/{idNguoiDung}")
    public ResponseEntity<?> capNhatNguoiDung(@PathVariable Integer idNguoiDung, @RequestBody NguoiDung nguoiDung){
        try{
            nguoiDung.setIdNguoiDung(idNguoiDung);
            nguoiDungService.capNhatNguoiDung(nguoiDung);
            return ResponseEntity.ok("Cập nhật thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    @DeleteMapping("/xoaNguoiDungTheoId/{idNguoiDung}")
    public ResponseEntity<Void> xoaNguoiDungTheoId(@PathVariable("idNguoiDung") Integer idNguoiDung){
        nguoiDungService.deleteNguoiDung(idNguoiDung);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/khoaTaiKhoan/{idNguoiDung}")
    public ResponseEntity<?> khoaTaiKhoan(@PathVariable Integer idNguoiDung, @RequestBody Map<String, String> payload){
        try{
            String trangThai = payload.get("trangThai");
            nguoiDungService.khoaTaiKhoan(idNguoiDung, trangThai);
            return ResponseEntity.ok("Đã khóa tài khoản thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/moKhoaTaiKhoan/{idNguoiDung}")
    public ResponseEntity<?> moKhoaTaiKhoan(@PathVariable Integer idNguoiDung, @RequestBody Map<String, String> payload){
        try{
            String trangThai = payload.get("trangThai");
            nguoiDungService.moKhoaTaiKhoan(idNguoiDung, trangThai);
            return ResponseEntity.ok("Đã mở khóa tài khoản thành công!");
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/locNguoiDungTongHop")
    public ResponseEntity<Map<String, Object>> locThuongHieuTongHop(
            @RequestParam(required = false) String keyWord,
            @RequestParam(required = false) Integer idVaiTro,
            @RequestParam(required = false) String trangThai,
            @RequestParam(defaultValue = "0") int pageND,
            @RequestParam(defaultValue = "10") int sizeND,
            @RequestParam(name = "pageVT", defaultValue = "0") int pageVT,
            @RequestParam(name = "sizeVT", defaultValue = "10") int sizeVT) {

        Page<NguoiDung> pageNguoiDung = nguoiDungService.boLocNguoiDung(keyWord, idVaiTro,trangThai,pageND, sizeND);
        Map<String, Object> result = new HashMap<>();
        result.put("listNguoiDung", pageNguoiDung.getContent());
        result.put("trangHienTai", pageNguoiDung.getNumber());
        result.put("tongSoTrang", pageNguoiDung.getTotalPages());
        result.put("listVaiTro", vaiTroService.getAllVaiTro(pageVT, sizeVT));
        result.put("totalElements", pageNguoiDung.getTotalElements());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/nguoi-dung/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String usernameOrEmail = payload.get("usernameOrEmail");
        String matKhau = payload.get("matKhau");
        if (usernameOrEmail == null || matKhau == null) {
            return ResponseEntity.badRequest().body("Thiếu thông tin đăng nhập");
        }
        NguoiDung nguoiDung = nguoiDungService.login(usernameOrEmail, matKhau);
        if (nguoiDung == null) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "error_account");
            response.put("message", "Sai tên đăng nhập hoặc mật khẩu!");
            return ResponseEntity.ok(response);
        }
        if (nguoiDung.getTrangThai().equalsIgnoreCase("Đã khóa")) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "account_locked");
            response.put("message", "Tài khoản của bạn đã bị khóa!");
            return ResponseEntity.ok(response); // Trả về 200 OK
        }

        // Kiểm tra quyền
        if (nguoiDung.getIdVaiTro() == null || nguoiDung.getIdVaiTro().getVaiTroQuyenHans() == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Vai trò hoặc quyền hạn của người dùng bị thiếu!");
        }
        boolean hasNullQuyen = nguoiDung.getIdVaiTro().getVaiTroQuyenHans().stream().anyMatch(vtqh -> vtqh == null || vtqh.getQuyenHan() == null || vtqh.getQuyenHan().getTenQuyenHan() == null);
        if (hasNullQuyen) {
            System.out.println("LỖI: Có quyền hạn null trong vaiTroQuyenHans: " + nguoiDung.getIdVaiTro().getVaiTroQuyenHans());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Có quyền hạn null hoặc dữ liệu quyền bị lỗi. Kiểm tra lại bảng vai_tro_quyen_han và quyen_han trong database!");
        }
        // Ẩn mật khẩu khi trả về
        nguoiDung.setMatKhau(null);
        return ResponseEntity.ok(nguoiDung);
    }

    @PostMapping("/api/nguoi-dung/google-login")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> payload) {
        String token = payload.get("token");
        if (token == null) {
            return ResponseEntity.badRequest().body("Thiếu token Google");
        }
        try {
            String email = "";
            String tenDangNhap = "";
            String avatar = "";

            // Check if token is base64 encoded (from our custom implementation)
            if (token.length() > 100 && !token.contains(".")) {
                try {
                    // Decode base64 token
                    String decodedToken = new String(java.util.Base64.getDecoder().decode(token));
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode node = mapper.readTree(decodedToken);
                    email = node.get("email").asText();
                    tenDangNhap = node.has("name") ? node.get("name").asText() : "";
                    avatar = node.has("picture") ? node.get("picture").asText() : "";
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token format không hợp lệ!");
                }
            } else {
                // Original ID token validation
                RestTemplate restTemplate = new RestTemplate();
                String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + token;
                String response = restTemplate.getForObject(url, String.class);
                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(response);
                email = node.get("email").asText();
                tenDangNhap = node.has("name") ? node.get("name").asText() : "";
                avatar = node.has("picture") ? node.get("picture").asText() : "";
            }

            NguoiDung nguoiDung = nguoiDungService.loginWithGoogle(email, tenDangNhap, avatar);
            if (nguoiDung == null) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "account_locked");
                response.put("message", "Tài khoản của bạn đã bị khóa!");
                return ResponseEntity.ok(response);
            }
            nguoiDung.setMatKhau(null); // Ẩn mật khẩu
            return ResponseEntity.ok(nguoiDung);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token Google không hợp lệ hoặc lỗi xác thực: " + e.getMessage());
        }
    }

    @PostMapping("/api/nguoi-dung/google-oauth")
    public ResponseEntity<?> googleOAuth(@RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        String redirectUri = payload.get("redirectUri");

        if (code == null || redirectUri == null) {
            return ResponseEntity.badRequest().body("Thiếu code hoặc redirectUri");
        }

        try {
            // Exchange authorization code for access token
            String accessToken = exchangeCodeForAccessToken(code, redirectUri);

            // Get user info from Google
            Map<String, Object> userInfo = getUserInfoFromGoogle(accessToken);

            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");
            String picture = (String) userInfo.get("picture");

            // Process login with Google
            NguoiDung nguoiDung = nguoiDungService.loginWithGoogle(email, name, picture);
            if (nguoiDung == null) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "account_locked");
                response.put("message", "Tài khoản của bạn đã bị khóa!");
                return ResponseEntity.ok(response);
            }
            nguoiDung.setMatKhau(null); // Ẩn mật khẩu

            return ResponseEntity.ok(nguoiDung);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Lỗi xác thực Google OAuth: " + e.getMessage());
        }
    }

    private String exchangeCodeForAccessToken(String code, String redirectUri) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String requestBody = "client_id=" + googleClientId +
                "&client_secret=" + googleClientSecret +
                "&code=" + code +
                "&grant_type=authorization_code" +
                "&redirect_uri=" + redirectUri;

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        String url = "https://oauth2.googleapis.com/token";
        String response = restTemplate.postForObject(url, request, String.class);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(response);

        if (node.has("access_token")) {
            return node.get("access_token").asText();
        } else {
            throw new RuntimeException("Không thể lấy access token từ Google");
        }
    }

    private Map<String, Object> getUserInfoFromGoogle(String accessToken) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<String> request = new HttpEntity<>(headers);

        String url = "https://www.googleapis.com/oauth2/v2/userinfo";
        String response = restTemplate.exchange(url, HttpMethod.GET, request, String.class).getBody();

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response, Map.class);
    }

    @PostMapping("/api/nguoi-dung/facebook-oauth")
    public ResponseEntity<?> facebookOAuth(@RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        String redirectUri = payload.get("redirectUri");

        if (code == null || redirectUri == null) {
            return ResponseEntity.badRequest().body("Thiếu code hoặc redirectUri");
        }

        try {
            // Exchange authorization code for access token
            String accessToken = exchangeFacebookCodeForAccessToken(code, redirectUri);

            // Get user info from Facebook
            Map<String, Object> userInfo = getUserInfoFromFacebook(accessToken);

            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");
            String picture = null;

            // Get picture URL if available
            if (userInfo.containsKey("picture") && userInfo.get("picture") instanceof Map) {
                Map<String, Object> pictureData = (Map<String, Object>) userInfo.get("picture");
                if (pictureData.containsKey("data") && pictureData.get("data") instanceof Map) {
                    Map<String, Object> data = (Map<String, Object>) pictureData.get("data");
                    picture = (String) data.get("url");
                }
            }

            // Process login with Facebook
            NguoiDung nguoiDung = nguoiDungService.loginWithFacebook(email, name, picture);
            if (nguoiDung == null) {
                Map<String, String> response = new HashMap<>();
                response.put("error", "account_locked");
                response.put("message", "Tài khoản của bạn đã bị khóa!");
                return ResponseEntity.ok(response);
            }
            nguoiDung.setMatKhau(null); // Ẩn mật khẩu

            return ResponseEntity.ok(nguoiDung);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Lỗi xác thực Facebook OAuth: " + e.getMessage());
        }
    }

    private String exchangeFacebookCodeForAccessToken(String code, String redirectUri) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        String url = "https://graph.facebook.com/v18.0/oauth/access_token" +
                "?client_id=" + facebookAppId +
                "&redirect_uri=" + redirectUri +
                "&client_secret=" + facebookAppSecret +
                "&code=" + code;

        String response = restTemplate.getForObject(url, String.class);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(response);

        if (node.has("access_token")) {
            return node.get("access_token").asText();
        } else {
            throw new RuntimeException("Không thể lấy access token từ Facebook: " + response);
        }
    }

    private Map<String, Object> getUserInfoFromFacebook(String accessToken) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // Generate app secret proof
        String appSecretProof = generateAppSecretProof(accessToken, facebookAppSecret);

        String url = "https://graph.facebook.com/me" +
                "?fields=id,name,email,picture.type(large)" +
                "&access_token=" + accessToken +
                "&appsecret_proof=" + appSecretProof;

        String response = restTemplate.getForObject(url, String.class);

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(response, Map.class);
    }

    private String generateAppSecretProof(String accessToken, String appSecret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] digest = mac.doFinal(accessToken.getBytes(StandardCharsets.UTF_8));

        StringBuilder hexString = new StringBuilder();
        for (byte b : digest) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    @PutMapping("/api/nguoi-dung/doi-mat-khau/{idNguoiDung}")
    public ResponseEntity<?> doiMatKhau(@PathVariable("idNguoiDung") Integer idNguoiDung, @RequestBody Map<String, String> payload) {
        String matKhauMoi = payload.get("matKhau");
        if (matKhauMoi == null || matKhauMoi.length() < 6) {
            return ResponseEntity.badRequest().body("Mật khẩu mới tối thiểu 6 ký tự");
        }
        NguoiDung nguoiDung = nguoiDungService.findById(idNguoiDung);
        if (nguoiDung == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy người dùng");
        }
        nguoiDung.setMatKhau(matKhauMoi);
        nguoiDungService.capNhatNguoiDung(nguoiDung); // Sửa lại dùng capNhatNguoiDung
        return ResponseEntity.ok("Đổi mật khẩu thành công");
    }

    @PostMapping("/api/nguoi-dung/kiem-tra-mat-khau/{idNguoiDung}")
    public ResponseEntity<Boolean> kiemTraMatKhau(@PathVariable("idNguoiDung") Integer idNguoiDung, @RequestBody Map<String, String> payload) {
        System.out.println("Goi API kiem tra mat khau, idNguoiDung: " + idNguoiDung + ", payload: " + payload);
        if (payload == null) {
            System.out.println("Payload null");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
        }
        String matKhau = payload.get("matKhau");
        NguoiDung nguoiDung = nguoiDungService.findById(idNguoiDung);
        if (nguoiDung == null) {
            System.out.println("Nguoi dung null");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
        if (matKhau == null) {
            System.out.println("Mat khau null");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(false);
        }
        System.out.println("Mat khau nhap: " + matKhau);
        System.out.println("Mat khau DB: " + nguoiDung.getMatKhau());
        boolean match = nguoiDung.getMatKhau() != null && nguoiDung.getMatKhau().equals(matKhau);
        return ResponseEntity.ok(match);
    }

    @PostMapping("/api/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body("Vui lòng nhập email");
        }
        NguoiDung nguoiDung = nguoiDungService.findByEmail(email);
        if (nguoiDung == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email không tồn tại trong hệ thống");
        }
        // Random mật khẩu mới
        String newPassword = java.util.UUID.randomUUID().toString().substring(0, 8);
        nguoiDung.setMatKhau(newPassword);
        nguoiDungService.capNhatNguoiDung(nguoiDung);
        // Gửi email mật khẩu mới
        nguoiDungService.sendPasswordToUser(email, newPassword);
        return ResponseEntity.ok("Mật khẩu mới đã được gửi về email của bạn");
    }
    @GetMapping("/api/nguoi-dung")
    public List<NguoiDung> getAll() {
        return nguoiDungService.getAll();
    }

    @GetMapping("/api/kiem-tra-trang-thai/{idNguoiDung}")
    public ResponseEntity<Map<String, Object>> kiemTraTrangThaiTaiKhoan(@PathVariable Integer idNguoiDung) {
        Map<String, Object> response = new HashMap<>();
        try {
            NguoiDung nguoiDung = nguoiDungService.findById(idNguoiDung);
            if (nguoiDung == null) {
                response.put("exists", false);
                response.put("trangThai", null);
                response.put("biKhoa", false);
                return ResponseEntity.ok(response);
            }

            response.put("exists", true);
            response.put("trangThai", nguoiDung.getTrangThai());
            response.put("biKhoa", "Đã khóa".equals(nguoiDung.getTrangThai()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Trả về 200 để tránh hiển thị lỗi đỏ ở console phía frontend
            response.put("exists", false);
            response.put("error", "Lỗi khi kiểm tra trạng thái: " + e.getMessage());
            response.put("biKhoa", false);
            return ResponseEntity.ok(response);
        }
    }
    @GetMapping("/api/nguoi-dung/{idNguoiDung}")
    public ResponseEntity<?> getNguoiDungById(@PathVariable Integer idNguoiDung) {
        NguoiDung nguoiDung = nguoiDungService.findById(idNguoiDung);
        if (nguoiDung == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy người dùng");
        }
        nguoiDung.setMatKhau(null); // Không trả về mật khẩu
        return ResponseEntity.ok(nguoiDung);
    }

    @GetMapping("/api/nguoi-dung/thong-ke-trang-thai")
    public ResponseEntity<Map<String, Object>> getThongKeNguoiDungTheoTrangThai() {
        Map<String, Object> thongKe = nguoiDungService.getThongKeNguoiDungTheoTrangThai();
        return ResponseEntity.ok(thongKe);
    }

}
