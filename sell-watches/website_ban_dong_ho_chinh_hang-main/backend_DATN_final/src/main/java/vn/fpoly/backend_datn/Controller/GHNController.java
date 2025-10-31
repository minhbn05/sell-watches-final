package vn.fpoly.backend_datn.Controller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ghn")
public class GHNController {
    private static final String GHN_TOKEN = "ba92270b-57c2-11f0-8ee3-bacae8173278";
    private static final int SHOP_ID = 4278523;
    private static final int FROM_DISTRICT_ID = 1542;
    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping("/calculate-fee")
    public ResponseEntity<?> calculateFee(@RequestBody Map<String, Object> payload) {
        Integer toDistrictId = (Integer) payload.get("toDistrictId");
        Integer serviceId = (Integer) payload.get("serviceId");
        Integer weight = (Integer) payload.getOrDefault("weight", 1000);
        Integer insuranceValue = (Integer) payload.getOrDefault("insuranceValue", 0);
        try {
            String url = "https://online-gateway.ghn.vn/shiip/public-api/v2/shipping-order/fee";
            Map<String, Object> body = new HashMap<>();
            body.put("from_district_id", FROM_DISTRICT_ID);
            body.put("service_id", serviceId);
            body.put("to_district_id", toDistrictId);
            body.put("weight", weight);
            body.put("insurance_value", insuranceValue);
            body.put("shop_id", SHOP_ID);
            HttpHeaders headers = new HttpHeaders();
            headers.set("Token", GHN_TOKEN);
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            Map response = restTemplate.postForObject(url, entity, Map.class);
            Object fee = ((Map)((Map)response.get("data"))).get("total");
            return ResponseEntity.ok(Map.of("fee", fee));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "GHN API error", "detail", e.getMessage()));
        }
    }

    @GetMapping("/provinces")
    public ResponseEntity<?> getProvinces() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Token", GHN_TOKEN);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                "https://online-gateway.ghn.vn/shiip/public-api/master-data/province",
                HttpMethod.GET, entity, String.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi lấy tỉnh/thành: " + e.getMessage());
        }
    }

    @GetMapping("/districts")
    public ResponseEntity<?> getDistricts(@RequestParam("province_id") int provinceId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Token", GHN_TOKEN);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            String url = "https://online-gateway.ghn.vn/shiip/public-api/master-data/district?province_id=" + provinceId;
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET, entity, String.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi lấy quận/huyện: " + e.getMessage());
        }
    }

    @PostMapping("/available-services")
    public ResponseEntity<?> getAvailableServices(@RequestBody Map<String, Object> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Token", GHN_TOKEN);
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            String url = "https://online-gateway.ghn.vn/shiip/public-api/v2/shipping-order/available-services";
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi lấy dịch vụ GHN: " + e.getMessage());
        }
    }
} 