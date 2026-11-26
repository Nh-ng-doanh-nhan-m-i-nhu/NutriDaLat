package vn.nutridalat.backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.nutridalat.backend.entity.*;
import vn.nutridalat.backend.repository.*;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Đồng bộ mã v2 từ Province Open API. Đơn hàng vẫn tham chiếu ID nội bộ. */
@Service
@Profile("!test")
public class DanhMucDiaGioi {
    private static final Logger log = LoggerFactory.getLogger(DanhMucDiaGioi.class);
    private final ObjectMapper mapper;
    private final TinhThanhRepository tinhRepo;
    private final PhuongXaRepository xaRepo;
    private final KhuVucVanChuyenRepository vungRepo;
    public DanhMucDiaGioi(ObjectMapper mapper, TinhThanhRepository tinhRepo, PhuongXaRepository xaRepo,
                          KhuVucVanChuyenRepository vungRepo) {
        this.mapper = mapper;
        this.tinhRepo = tinhRepo;
        this.xaRepo = xaRepo;
        this.vungRepo = vungRepo;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Tinh(int code, String name, List<Xa> wards) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Xa(int code, String name) {}

    private List<Tinh> taiDanhMuc() throws Exception {
        var request = HttpRequest.newBuilder(URI.create("https://provinces.open-api.vn/api/v2/?depth=2"))
                .timeout(Duration.ofSeconds(8)).GET().build();
        try {
            var response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()
                    .send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 200) {
                var tinh = mapper.readValue(response.body(), Tinh[].class);
                if (tinh.length > 0 && Arrays.stream(tinh).allMatch(t -> t.wards() != null && !t.wards().isEmpty()))
                    return List.of(tinh);
            }
        } catch (java.io.IOException e) {
            log.info("Dùng bản địa giới v2 đi kèm do API chưa phản hồi.");
        }
        try (var stream = new ClassPathResource("dia-gioi-v2.json").getInputStream()) {
            return List.of(mapper.readValue(stream, Tinh[].class));
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void dongBo() throws Exception {
        var tinhTheoMa = tinhRepo.findAll().stream().collect(Collectors.toMap(TinhThanhEntity::getMa, Function.identity()));
        var xaTheoMa = xaRepo.findAll().stream().collect(Collectors.toMap(PhuongXaEntity::getMa, Function.identity()));
        var vungTheoMa = vungRepo.findAll().stream().collect(Collectors.toMap(KhuVucVanChuyenEntity::getMaVung, Function.identity()));
        for (var tinhApi : taiDanhMuc()) {
            String ma = "VN2-" + tinhApi.code();
            var tinh = tinhTheoMa.getOrDefault(ma, new TinhThanhEntity());
            tinh.setMa(ma);
            tinh.setTen(tinhApi.name());
            tinhRepo.save(tinh);
            for (var xaApi : tinhApi.wards()) {
                String maXa = "VN2-" + xaApi.code();
                var xa = xaTheoMa.remove(maXa);
                if (xa == null) xa = new PhuongXaEntity();
                xa.setMa(maXa);
                xa.setTen(xaApi.name());
                xa.setDangHieuLuc(true);
                xa.setTinhThanhId(tinh.getId());
                String maVung = maVung(tinhApi.code(), xaApi.name());
                var vung = vungTheoMa.computeIfAbsent(maVung, key -> {
                    var entity = new KhuVucVanChuyenEntity();
                    entity.setMaVung(key);
                    entity.setTenVung(tenVung(key));
                    return vungRepo.save(entity);
                });
                xa.setKhuVucVanChuyenId(vung.getId());
                xaRepo.save(xa);
            }
            tinh.setDangHieuLuc(true);
            tinhTheoMa.remove(ma);
        }
        xaTheoMa.values().stream().filter(x -> x.getMa().startsWith("VN2-")).forEach(x -> x.setDangHieuLuc(false));
        tinhTheoMa.values().stream().filter(t -> t.getMa().startsWith("VN2-")).forEach(t -> t.setDangHieuLuc(false));
    }

    private static String maVung(int maTinh, String tenXa) {
        if (maTinh == 68) return tenXa.startsWith("Phường") && tenXa.contains("Đà Lạt")
                ? "NOI_THANH_DALAT" : "LAM_DONG_NGOAI_THANH";
        if (maTinh <= 37) return "MIEN_BAC";
        return maTinh >= 75 ? "MIEN_NAM" : "MIEN_TRUNG_TAY_NGUYEN";
    }

    private static String tenVung(String ma) {
        return switch (ma) {
            case "NOI_THANH_DALAT" -> "Nội thành Đà Lạt";
            case "LAM_DONG_NGOAI_THANH" -> "Lâm Đồng ngoài nội thành";
            case "MIEN_BAC" -> "Miền Bắc";
            case "MIEN_NAM" -> "Miền Nam";
            default -> "Miền Trung và Tây Nguyên";
        };
    }
}
