package vn.nutridalat.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

@Service
public class GuiEmailHeThong {
    private static final URI RESEND = URI.create("https://api.resend.com/emails");

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String diaChiGui;
    private final URI hopThuGia;

    public GuiEmailHeThong(ObjectMapper mapper, Environment environment,
            @Value("${nutridalat.khach-hang.email.resend-api-key:}") String apiKey,
            @Value("${nutridalat.khach-hang.email.from:}") String diaChiGui,
            @Value("${nutridalat.khach-hang.email.test-sink-port:0}") int congHopThuGia) {
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.diaChiGui = diaChiGui;
        this.hopThuGia = environment.acceptsProfiles(Profiles.of("local & !prod & !production"))
                && congHopThuGia > 0 && congHopThuGia <= 65535
                ? URI.create("http://127.0.0.1:" + congHopThuGia + "/emails") : null;
    }

    public boolean daCauHinh() {
        return !apiKey.isBlank() && !diaChiGui.isBlank();
    }

    public boolean gui(String diaChiNhan, String chuDe, String noiDung, String khoaGui) {
        return daCauHinh() && guiDen(RESEND, diaChiGui, diaChiNhan, chuDe, noiDung, khoaGui);
    }

    public boolean coTheGuiDonHang(String diaChiNhan) {
        return hopThuGia == null ? daCauHinh() : diaChiNhan.toLowerCase(Locale.ROOT).endsWith("@example.test");
    }

    public boolean guiDonHang(String diaChiNhan, String chuDe, String noiDung, String khoaGui) {
        if (!coTheGuiDonHang(diaChiNhan)) {
            return false;
        }
        if (hopThuGia != null) {
            return guiDen(hopThuGia, "don-hang@example.test", diaChiNhan, chuDe, noiDung, khoaGui);
        }
        return gui(diaChiNhan, chuDe, noiDung, khoaGui);
    }

    private boolean guiDen(URI noiGui, String nguoiGui, String diaChiNhan, String chuDe, String noiDung, String khoaGui) {
        var payload = Map.of("from", nguoiGui, "to", List.of(diaChiNhan), "subject", chuDe, "text", noiDung);
        try {
            var request = HttpRequest.newBuilder(noiGui)
                    .timeout(Duration.ofSeconds(6))
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", "nutridalat/" + khoaGui);
            if (RESEND.equals(noiGui)) {
                request.header("Authorization", "Bearer " + apiKey);
            }
            var response = http.send(request.POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
                    .build(), HttpResponse.BodyHandlers.discarding());
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (IOException | IllegalArgumentException ex) {
            return false;
        }
    }
}
