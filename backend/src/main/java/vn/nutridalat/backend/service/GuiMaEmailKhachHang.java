package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GuiMaEmailKhachHang {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String diaChiGui;

    public GuiMaEmailKhachHang(ObjectMapper mapper,
            @Value("${nutridalat.khach-hang.email.resend-api-key:}") String apiKey,
            @Value("${nutridalat.khach-hang.email.from:}") String diaChiGui) {
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.diaChiGui = diaChiGui;
    }

    public boolean khaDung() {
        return !apiKey.isBlank() && !diaChiGui.isBlank();
    }

    public void gui(String diaChiNhan, String ma, String mucDich, String khoaGui) {
        String chuDe = "KHOI_PHUC_MAT_KHAU".equals(mucDich) ? "Khôi phục mật khẩu" : "Xác minh tài khoản";
        var noiDung = Map.of("from", diaChiGui, "to", List.of(diaChiNhan),
                "subject", "NutriDaLat · " + chuDe,
                "text", chuDe + " NutriDaLat\n\nMã của bạn: " + ma
                        + "\nMã hết hạn sau 15 phút. Vui lòng giữ mã riêng tư.");
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.resend.com/emails"))
                    .timeout(Duration.ofSeconds(6))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", "nutridalat/" + khoaGui)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(noiDung)))
                    .build();
            var response = http.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) throw guiThatBai();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw guiThatBai();
        } catch (IOException ex) {
            throw guiThatBai();
        }
    }

    private static ResponseStatusException guiThatBai() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa gửi được mã qua email. Vui lòng thử lại.");
    }
}
