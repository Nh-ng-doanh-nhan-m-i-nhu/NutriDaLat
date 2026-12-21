package vn.nutridalat.backend.service.vanchuyen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vn.nutridalat.backend.config.VanChuyenDaHangProperties;
import vn.nutridalat.backend.entity.AnhXaDiaGioiVanChuyenEntity;
import vn.nutridalat.backend.entity.CauHinhHangVanChuyenEntity;
import vn.nutridalat.backend.entity.DonHangEntity;
import vn.nutridalat.backend.entity.PhuongXaEntity;
import vn.nutridalat.backend.repository.AnhXaDiaGioiVanChuyenRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Component
public class GhnCongVanChuyen implements CongVanChuyen {

    private static final Logger log = LoggerFactory.getLogger(GhnCongVanChuyen.class);
    public static final String MA_HANG = "GHN";
    private static final int GIOI_HAN_TRANG_DIA_GIOI = 200;
    private static final int SO_TRANG_DIA_GIOI_TOI_DA = 10;

    private final VanChuyenDaHangProperties props;
    private final AnhXaDiaGioiVanChuyenRepository anhXaRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GhnCongVanChuyen(
            VanChuyenDaHangProperties props,
            AnhXaDiaGioiVanChuyenRepository anhXaRepository,
            ObjectMapper objectMapper
    ) {
        this.props = props;
        this.anhXaRepository = anhXaRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                .build();
    }

    @Override
    public String maHang() {
        return MA_HANG;
    }

    @Override
    public String tenHang() {
        return "Giao Hàng Nhanh (GHN)";
    }

    @Override
    public boolean cheDoSandbox() {
        return props.getGhn().isSandbox();
    }

    @Override
    public boolean daCauHinhKhoaEnv() {
        var ghn = props.getGhn();
        return ghn.isEnabled()
                && ghn.getToken() != null && !ghn.getToken().isBlank()
                && ghn.getShopId() != null && !ghn.getShopId().isBlank();
    }

    @Override
    public KetQuaBaoGiaCong baoGia(YeuCauBaoGiaCong req, CauHinhHangVanChuyenEntity cauHinh) {
        if (!props.getGhn().isEnabled()) {
            return KetQuaBaoGiaCong.khongKhaDung("CHUA_CAU_HINH_KHOA",
                    "Hãng GHN chưa được bật trong cấu hình môi trường máy chủ (NUTRIDALAT_GHN_ENABLED=false).");
        }
        if (props.getGhn().getToken() == null || props.getGhn().getToken().isBlank()
                || props.getGhn().getShopId() == null || props.getGhn().getShopId().isBlank()) {
            return KetQuaBaoGiaCong.khongKhaDung("CHUA_CAU_HINH_KHOA",
                    "Hãng GHN chưa cấu hình Token hoặc ShopId trên máy chủ.");
        }

        boolean sandbox = cheDoSandbox();
        String baseUrl = props.getGhn().resolveBaseUrl(sandbox);

        if (req == null || req.phuongXa() == null || req.diaChiChiTiet() == null || req.diaChiChiTiet().isBlank()) {
            return KetQuaBaoGiaCong.khongKhaDung("THIEU_DIA_CHI_NHAN_HANG",
                    "Vui lòng nhập đầy đủ địa chỉ nhận hàng để tính phí GHN.");
        }

        Optional<AnhXaDiaGioiVanChuyenEntity> anhXaOpt = timHoacDongBoAnhXa(req.phuongXa(), baseUrl);
        if (anhXaOpt.isEmpty()) {
            return KetQuaBaoGiaCong.khongKhaDung("KHONG_CO_DIA_GIOI_ANH_XA",
                    "Địa bàn giao hàng chưa ánh xạ được sang mã hành chính của GHN.");
        }

        AnhXaDiaGioiVanChuyenEntity anhXa = anhXaOpt.get();
        String serviceTypeId = req.maDichVuUuTien() != null && !req.maDichVuUuTien().isBlank()
                ? req.maDichVuUuTien()
                : (cauHinh != null && cauHinh.getMaDichVuMacDinh() != null ? cauHinh.getMaDichVuMacDinh() : "2");

        try {
            Map<String, Object> feeBody = new LinkedHashMap<>();
            feeBody.put("service_type_id", parseIntegerOrDefault(serviceTypeId, 2));
            feeBody.put("weight", req.kienHang().tongKhoiLuongGram());
            feeBody.put("length", req.kienHang().chieuDaiCm());
            feeBody.put("width", req.kienHang().chieuRongCm());
            feeBody.put("height", req.kienHang().chieuCaoCm());
            int insuranceValue = req.kienHang().giaTriKhaiGia() != null
                    ? req.kienHang().giaTriKhaiGia().intValue() : 0;
            int codValue = "COD".equalsIgnoreCase(req.phuongThucThanhToan()) ? insuranceValue : 0;
            feeBody.put("insurance_value", insuranceValue);
            feeBody.put("cod_value", codValue);

            ganDiaChiVaoPayload(feeBody, anhXa, req.phuongXa(), req.diaChiChiTiet(), false);

            JsonNode feeJson = goiPostGhn(baseUrl + "/shiip/public-api/v2/shipping-order/fee", feeBody);
            int code = feeJson.path("code").asInt(-1);
            if (code != 200) {
                return KetQuaBaoGiaCong.khongKhaDung("NGOAI_TUYEN_HO_TRO",
                        "GHN chưa thể tính phí cho địa chỉ này.");
            }

            JsonNode total = feeJson.path("data").path("total");
            if (!total.isIntegralNumber() || !total.canConvertToLong() || total.asLong() < 0) {
                return KetQuaBaoGiaCong.khongKhaDung("LOI_KET_NOI_HANG",
                        "Phản hồi báo giá GHN không chứa tổng cước hợp lệ.");
            }

            long totalFee = total.asLong();
            OffsetDateTime eta = tinhLeadtimeGhn(baseUrl, anhXa, serviceTypeId);
            short minDays = 2;
            short maxDays = 4;
            if (eta != null) {
                long days = Math.max(1L, Duration.between(OffsetDateTime.now(), eta).toDays());
                minDays = (short) Math.max(1L, days - 1L);
                maxDays = (short) Math.max(minDays, days);
            } else {
                eta = OffsetDateTime.now().plusDays(maxDays);
            }

            String tenHangHienThi = cauHinh != null ? cauHinh.getTenHang() : tenHang();
            String tenDichVuHienThi = cauHinh != null && cauHinh.getTenDichVuMacDinh() != null
                    ? cauHinh.getTenDichVuMacDinh() : "Giao Hàng Nhanh (Chuẩn)";

            return KetQuaBaoGiaCong.thanhCong(List.of(new LuaChonCong(
                    MA_HANG, tenHangHienThi, serviceTypeId, tenDichVuHienThi,
                    BigDecimal.valueOf(totalFee),
                    "HANG_VAN_CHUYEN", "HANG_VAN_CHUYEN",
                    null, "API_HANG", null,
                    minDays, maxDays, eta,
                    "Cước tính trực tiếp từ API Giao Hàng Nhanh" + (sandbox ? " (Sandbox)" : "")
            )));
        } catch (HttpTimeoutException ex) {
            log.warn("Timeout khi bao gia GHN: {}", ex.getMessage());
            return KetQuaBaoGiaCong.khongKhaDung("TIMEOUT_HANG",
                    "Kết nối báo giá GHN quá thời gian chờ. Quý khách có thể chọn hãng khác.");
        } catch (Exception ex) {
            log.warn("Loi khi bao gia GHN: {}", ex.getMessage());
            return KetQuaBaoGiaCong.khongKhaDung("LOI_KET_NOI_HANG",
                    "Không thể lấy báo giá từ GHN tại thời điểm này.");
        }
    }

    @Override
    public KetQuaTaoVanDon taoVanDon(
            DonHangEntity donHang,
            PhuongXaEntity phuongXa,
            ThongSoKienHang kienHang,
            CauHinhHangVanChuyenEntity cauHinh
    ) {
        if (!props.getGhn().isCreateShipmentEnabled()) {
            throw new IllegalStateException("GHN hiện chỉ tính phí. Vui lòng tạo vận đơn trên GHN và ghi nhận bàn giao.");
        }
        if (!daCauHinhKhoaEnv()) {
            throw new IllegalStateException("GHN chưa bật hoặc chưa cấu hình Token/ShopId trong biến môi trường.");
        }
        boolean sandbox = cheDoSandbox();
        String baseUrl = props.getGhn().resolveBaseUrl(sandbox);

        AnhXaDiaGioiVanChuyenEntity anhXa = timHoacDongBoAnhXa(phuongXa, baseUrl)
                .orElseThrow(() -> new IllegalStateException("Chưa có ánh xạ địa giới GHN cho phường/xã đơn hàng."));

        String serviceTypeId = donHang.getMaDichVuVanChuyen() != null && !donHang.getMaDichVuVanChuyen().isBlank()
                ? donHang.getMaDichVuVanChuyen()
                : (cauHinh != null && cauHinh.getMaDichVuMacDinh() != null ? cauHinh.getMaDichVuMacDinh() : "2");

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("payment_type_id", 1); // Shop trả cước cho GHN (khách trả tổng COD gồm cước cho shop)
            body.put("required_note", "CHOXEMHANGKHONGTHU");
            body.put("client_order_code", donHang.getMaDonHang());
            body.put("to_name", donHang.getHoTenNguoiNhan());
            body.put("to_phone", donHang.getSoDienThoai());
            body.put("to_address", donHang.getDiaChiChiTiet() + ", " + donHang.getTenPhuongXaSnapshot() + ", " + donHang.getTenTinhSnapshot());

            ganDiaChiVaoPayload(body, anhXa, phuongXa, donHang.getDiaChiChiTiet(), true);

            long codAmount = "COD".equalsIgnoreCase(donHang.getPhuongThucThanhToan())
                    && donHang.getTongCod() != null ? donHang.getTongCod().longValue() : 0L;
            body.put("cod_amount", codAmount);
            body.put("weight", kienHang.tongKhoiLuongGram());
            body.put("length", kienHang.chieuDaiCm());
            body.put("width", kienHang.chieuRongCm());
            body.put("height", kienHang.chieuCaoCm());
            body.put("insurance_value", kienHang.giaTriKhaiGia() != null ? kienHang.giaTriKhaiGia().longValue() : 0L);
            body.put("service_type_id", parseIntegerOrDefault(serviceTypeId, 2));
            body.put("note", donHang.getGhiChuGiaoHang() != null ? donHang.getGhiChuGiaoHang() : "");

            List<Map<String, Object>> items = new ArrayList<>();
            for (var sp : kienHang.chiTiet()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", sp.tenSanPham());
                item.put("code", sp.sku());
                item.put("quantity", sp.soLuong());
                item.put("price", sp.donGia() != null ? sp.donGia().longValue() : 0L);
                item.put("weight", sp.khoiLuongGram());
                items.add(item);
            }
            if (!items.isEmpty()) {
                body.put("items", items);
            }

            JsonNode res = goiPostGhn(baseUrl + "/shiip/public-api/v2/shipping-order/create", body);
            int code = res.path("code").asInt(-1);
            if (code != 200) {
                throw new IllegalStateException("GHN tạo vận đơn thất bại: " + res.path("message").asText("Lỗi không xác định"));
            }

            JsonNode data = res.path("data");
            String orderCode = data.path("order_code").asText("");
            if (orderCode.isBlank()) {
                throw new IllegalStateException("GHN không trả về mã vận đơn (order_code).");
            }
            long totalFee = data.path("total_fee").asLong(donHang.getPhiVanChuyen().longValue());
            OffsetDateTime eta = parseIsoOffsetDateTime(data.path("expected_delivery_time").asText(null))
                    .orElse(donHang.getThoiGianGiaoDuKien());

            return new KetQuaTaoVanDon(
                    orderCode,
                    "ready_to_pick",
                    "CHO_LAY_HANG",
                    BigDecimal.valueOf(totalFee),
                    eta,
                    null,
                    res.toString()
            );
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể kết nối GHN để tạo vận đơn: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void huyVanDon(DonHangEntity donHang, String lyDo, CauHinhHangVanChuyenEntity cauHinh) {
        if (donHang.getMaVanDonDoiTac() == null || donHang.getMaVanDonDoiTac().isBlank() || !daCauHinhKhoaEnv()) {
            return;
        }
        boolean sandbox = cheDoSandbox();
        String baseUrl = props.getGhn().resolveBaseUrl(sandbox);
        try {
            Map<String, Object> body = Map.of("order_codes", List.of(donHang.getMaVanDonDoiTac()));
            JsonNode res = goiPostGhn(baseUrl + "/shiip/public-api/v2/shipping-order/cancel", body);
            if (res.path("code").asInt(-1) != 200) {
                log.warn("GHN tu choi huy van don {}: {}", donHang.getMaVanDonDoiTac(), res.path("message").asText());
            }
        } catch (Exception ex) {
            log.warn("Loi goi API huy van don GHN {}: {}", donHang.getMaVanDonDoiTac(), ex.getMessage());
        }
    }

    @Override
    public KetQuaTraCuuVanDon traCuuVanDon(DonHangEntity donHang, CauHinhHangVanChuyenEntity cauHinh) {
        if (donHang.getMaVanDonDoiTac() == null || donHang.getMaVanDonDoiTac().isBlank()) {
            throw new IllegalStateException("Đơn hàng chưa có mã vận đơn GHN.");
        }
        if (!daCauHinhKhoaEnv()) {
            throw new IllegalStateException("GHN chưa được bật hoặc chưa cấu hình khóa trên máy chủ.");
        }
        boolean sandbox = cheDoSandbox();
        String baseUrl = props.getGhn().resolveBaseUrl(sandbox);
        try {
            Map<String, Object> body = Map.of("order_code", donHang.getMaVanDonDoiTac());
            JsonNode res = goiPostGhn(baseUrl + "/shiip/public-api/v2/shipping-order/detail", body);
            if (res.path("code").asInt(-1) != 200) {
                throw new IllegalStateException("GHN tra cứu thất bại: " + res.path("message").asText());
            }
            JsonNode data = res.path("data");
            String ghnStatus = data.path("status").asText("ready_to_pick");
            OffsetDateTime eta = parseIsoOffsetDateTime(data.path("leadtime").asText(null))
                    .orElse(donHang.getThoiGianGiaoDuKien());
            return new KetQuaTraCuuVanDon(
                    donHang.getMaVanDonDoiTac(),
                    ghnStatus,
                    chuanHoaTrangThaiGhn(ghnStatus),
                    eta,
                    res.toString()
            );
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi tra cứu vận đơn GHN: " + ex.getMessage(), ex);
        }
    }

    public static String chuanHoaTrangThaiGhn(String ghnStatus) {
        if (ghnStatus == null) {
            return "DANG_XU_LY";
        }
        return switch (ghnStatus.toLowerCase(Locale.ROOT).trim()) {
            case "ready_to_pick", "picking", "money_collect_picking" -> "CHO_LAY_HANG";
            case "picked", "storing", "transporting", "sorting" -> "DANG_LUAN_CHUYEN";
            case "delivering", "money_collect_delivering" -> "DANG_GIAO";
            case "delivered" -> "GIAO_THANH_CONG";
            case "delivery_fail" -> "GIAO_THAT_BAI";
            case "waiting_to_return", "return", "return_transporting", "return_sorting", "returning" -> "DANG_HOAN";
            case "returned" -> "DA_HOAN";
            case "cancel" -> "DA_HUY";
            default -> "DANG_XU_LY";
        };
    }

    public Optional<AnhXaDiaGioiVanChuyenEntity> timHoacDongBoAnhXa(PhuongXaEntity px, String baseUrl) {
        if (px == null || px.getId() == null || !daCauHinhKhoaEnv()) {
            return Optional.empty();
        }
        try {
            String tenTinh = px.getTinhThanh() != null ? px.getTinhThanh().getTen() : "";
            if (ChuanHoaDiaGioiHelper.rutGonTenTinh(tenTinh).isBlank()
                    || ChuanHoaDiaGioiHelper.rutGonTenPhuongXa(px.getTen()).isBlank()) {
                return Optional.empty();
            }
            var cached = anhXaRepository.findByPhuongXaIdAndMaHang(px.getId(), MA_HANG);
            // Keep explicit district-based mappings if they match the requested address.
            if (cached.isPresent() && Boolean.FALSE.equals(cached.get().getCheDo2Cap())) {
                var cu = cached.get();
                return ChuanHoaDiaGioiHelper.rutGonTenTinh(tenTinh)
                        .equals(ChuanHoaDiaGioiHelper.rutGonTenTinh(cu.getTenTinhDoiTac()))
                        && ChuanHoaDiaGioiHelper.rutGonTenPhuongXa(px.getTen())
                        .equals(ChuanHoaDiaGioiHelper.rutGonTenPhuongXa(cu.getTenXaDoiTac()))
                        && parseIntegerOrDefault(cu.getMaHuyenDoiTac(), 0) > 0
                        && cu.getMaXaDoiTac() != null && !cu.getMaXaDoiTac().isBlank()
                        ? cached : Optional.empty();
            }
            // Revalidate v3 mappings saved before pagination was supported.
            var danhSachTinh = layDanhMucDiaGioi(baseUrl
                    + "/shiip/public-api/v3/master-data/province/all?", "province", 1);
            Optional<JsonNode> tinh = timDiaGioiMoi(danhSachTinh, tenTinh, true);
            if (tinh.isEmpty()) {
                return Optional.empty();
            }
            int provinceId = tinh.get().path("_id").asInt();
            var danhSachXa = layDanhMucDiaGioi(baseUrl
                    + "/shiip/public-api/v3/master-data/ward/all-by-province-id?province_id=" + provinceId + "&",
                    "ward", provinceId);
            Optional<JsonNode> xa = timDiaGioiMoi(danhSachXa, px.getTen(), false);
            if (xa.isEmpty()) {
                return Optional.empty();
            }
            var cu = cached.orElse(null);
            String maTinh = String.valueOf(provinceId);
            String maXa = xa.get().path("_id").asText();
            String tenTinhDoiTac = tinh.get().path("name").asText();
            String tenXaDoiTac = xa.get().path("name").asText();
            if (cu != null && Boolean.TRUE.equals(cu.getCheDo2Cap())
                    && maTinh.equals(cu.getMaTinhDoiTac()) && maXa.equals(cu.getMaXaDoiTac())
                    && tenTinhDoiTac.equals(cu.getTenTinhDoiTac()) && tenXaDoiTac.equals(cu.getTenXaDoiTac())) {
                return cached;
            }
            var entity = new AnhXaDiaGioiVanChuyenEntity();
            entity.setPhuongXaId(px.getId());
            entity.setMaHang(MA_HANG);
            entity.setMaTinhDoiTac(maTinh);
            entity.setTenTinhDoiTac(tenTinhDoiTac);
            entity.setMaXaDoiTac(maXa);
            entity.setTenXaDoiTac(tenXaDoiTac);
            entity.setCheDo2Cap(true);
            entity.setDuLieuGoc(xa.get().toString());
            // Báo giá chạy trong giao dịch chỉ đọc; dùng ánh xạ trả về trực tiếp, không lưu.
            return Optional.of(entity);
        } catch (Exception ex) {
            log.warn("Khong the tu dong anh xa dia gioi GHN cho phuong {}.", px.getId());
        }
        return Optional.empty();
    }

    private Collection<JsonNode> layDanhMucDiaGioi(String url, String loai, int parentId) throws Exception {
        Map<Integer, JsonNode> danhSach = new LinkedHashMap<>();
        // GHN v3 defines offset as the start position and limits each page to 200 rows.
        for (int trang = 0; trang < SO_TRANG_DIA_GIOI_TOI_DA; trang++) {
            JsonNode response = goiGetGhn(url + "offset=" + trang * GIOI_HAN_TRANG_DIA_GIOI
                    + "&limit=" + GIOI_HAN_TRANG_DIA_GIOI);
            JsonNode data = response.path("data");
            if (response.path("code").asInt(-1) != 200 || !data.isArray()
                    || data.size() > GIOI_HAN_TRANG_DIA_GIOI) {
                throw new IllegalStateException("Danh muc GHN khong hop le");
            }
            int soLuongTruoc = danhSach.size();
            for (JsonNode item : data) {
                JsonNode id = item.path("_id");
                JsonNode status = item.path("status");
                JsonNode parent = item.path("parent_id");
                if (!id.isIntegralNumber() || !id.canConvertToInt() || id.asInt() <= 0
                        || !item.path("name").isTextual() || item.path("name").asText().isBlank()
                        || !status.isIntegralNumber() || !status.canConvertToInt()
                        || !Set.of(1, 2, 10).contains(status.asInt())
                        || !loai.equals(item.path("type").asText())
                        || !parent.isIntegralNumber() || !parent.canConvertToInt() || parent.asInt() != parentId) {
                    throw new IllegalStateException("Dia gioi GHN khong hop le");
                }
                JsonNode truoc = danhSach.putIfAbsent(id.asInt(), item);
                if (truoc != null && !truoc.equals(item)) {
                    throw new IllegalStateException("Ma dia gioi GHN bi trung voi du lieu khac nhau");
                }
            }
            if (!data.isEmpty() && soLuongTruoc == danhSach.size()) {
                throw new IllegalStateException("Phan trang GHN khong tien trien");
            }
            if (data.size() < GIOI_HAN_TRANG_DIA_GIOI) {
                return danhSach.values();
            }
        }
        throw new IllegalStateException("Chua doc het danh muc GHN");
    }

    private static Optional<JsonNode> timDiaGioiMoi(Collection<JsonNode> danhSach, String ten, boolean laTinh) {
        java.util.function.Function<String, String> chuanHoa = laTinh
                ? ChuanHoaDiaGioiHelper::rutGonTenTinh : ChuanHoaDiaGioiHelper::rutGonTenPhuongXa;
        String chuan = chuanHoa.apply(ten);
        if (chuan.isBlank()) {
            return Optional.empty();
        }
        JsonNode ketQua = null;
        for (JsonNode item : danhSach) {
            if (item.path("status").asInt() != 1
                    || !chuan.equals(chuanHoa.apply(item.path("name").asText()))) {
                continue;
            }
            if (ketQua != null) {
                return Optional.empty();
            }
            ketQua = item;
        }
        return Optional.ofNullable(ketQua);
    }

    private void ganDiaChiVaoPayload(
            Map<String, Object> body,
            AnhXaDiaGioiVanChuyenEntity anhXa,
            PhuongXaEntity px,
            String diaChiChiTiet,
            boolean includeSender
    ) {
        var ghn = props.getGhn();
        boolean cheDo2Cap = Boolean.TRUE.equals(anhXa.getCheDo2Cap());

        if (cheDo2Cap) {
            body.put("is_new_to_address", true);
            String tenTinhDich = anhXa.getTenTinhDoiTac();
            if (tenTinhDich == null || tenTinhDich.isBlank()) {
                try {
                    tenTinhDich = px.getTinhThanh() != null ? px.getTinhThanh().getTen() : props.getKho().getTinhThanhTen();
                } catch (Exception ignored) {
                    tenTinhDich = props.getKho().getTinhThanhTen();
                }
            }
            body.put("to_province_name", tenTinhDich);
            body.put("to_ward_id_v2", Integer.parseInt(anhXa.getMaXaDoiTac()));
            body.put("to_address_v2", (diaChiChiTiet != null ? diaChiChiTiet : "") + ", " + px.getTen() + ", " + tenTinhDich);

            if (ghn.getFromWardIdV2() != null && !ghn.getFromWardIdV2().isBlank()) {
                body.put("is_new_from_address", true);
                body.put("from_province_name", ghn.getFromProvinceName());
                body.put("from_ward_id_v2", Integer.parseInt(ghn.getFromWardIdV2()));
                body.put("from_address_v2", props.getKho().getDiaChi() + ", " + props.getKho().getPhuongXaTen() + ", " + ghn.getFromProvinceName());
            } else if (ghn.getFromDistrictId() != null && !ghn.getFromDistrictId().isBlank()) {
                body.put("from_district_id", parseIntegerOrDefault(ghn.getFromDistrictId(), 0));
                if (ghn.getFromWardCode() != null && !ghn.getFromWardCode().isBlank()) {
                    body.put("from_ward_code", ghn.getFromWardCode());
                }
            }
        } else {
            body.put("is_new_to_address", false);
            if (anhXa.getMaHuyenDoiTac() != null && !anhXa.getMaHuyenDoiTac().isBlank()) {
                body.put("to_district_id", parseIntegerOrDefault(anhXa.getMaHuyenDoiTac(), 0));
            }
            body.put("to_ward_code", anhXa.getMaXaDoiTac());
            if (ghn.getFromDistrictId() != null && !ghn.getFromDistrictId().isBlank()) {
                body.put("from_district_id", parseIntegerOrDefault(ghn.getFromDistrictId(), 0));
            }
            if (ghn.getFromWardCode() != null && !ghn.getFromWardCode().isBlank()) {
                body.put("from_ward_code", ghn.getFromWardCode());
            }
        }

        if (includeSender) {
            body.put("from_name", props.getKho().getTen());
            if (props.getKho().getSdt() != null && !props.getKho().getSdt().isBlank()) {
                body.put("from_phone", props.getKho().getSdt());
            }
            body.put("from_address", props.getKho().getDiaChi());
            body.put("from_ward_name", props.getKho().getPhuongXaTen());
            body.put("from_district_name", props.getKho().getQuanHuyenTen());
            body.put("from_province_name", props.getKho().getTinhThanhTen());
        }
    }

    private OffsetDateTime tinhLeadtimeGhn(String baseUrl, AnhXaDiaGioiVanChuyenEntity anhXa, String serviceTypeId) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("service_id", parseIntegerOrDefault(serviceTypeId, 53320));
            if (Boolean.TRUE.equals(anhXa.getCheDo2Cap())) {
                body.put("is_new_to_address", true);
                body.put("to_ward_id_v2", Integer.parseInt(anhXa.getMaXaDoiTac()));
                if (props.getGhn().getFromWardIdV2() != null && !props.getGhn().getFromWardIdV2().isBlank()) {
                    body.put("is_new_from_address", true);
                    body.put("from_ward_id_v2", Integer.parseInt(props.getGhn().getFromWardIdV2()));
                }
            } else {
                if (anhXa.getMaHuyenDoiTac() != null) {
                    body.put("to_district_id", parseIntegerOrDefault(anhXa.getMaHuyenDoiTac(), 0));
                }
                body.put("to_ward_code", anhXa.getMaXaDoiTac());
                if (props.getGhn().getFromDistrictId() != null && !props.getGhn().getFromDistrictId().isBlank()) {
                    body.put("from_district_id", parseIntegerOrDefault(props.getGhn().getFromDistrictId(), 0));
                }
            }
            JsonNode res = goiPostGhn(baseUrl + "/shiip/public-api/v2/shipping-order/leadtime", body);
            if (res.path("code").asInt(-1) == 200) {
                long epochSec = res.path("data").path("leadtime").asLong(0L);
                if (epochSec > 0L) {
                    return OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSec), ZoneOffset.ofHours(7));
                }
            }
        } catch (Exception ex) {
            log.debug("Khong lay duoc leadtime GHN: {}", ex.getMessage());
        }
        return null;
    }

    private JsonNode goiPostGhn(String url, Object bodyObj) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(bodyObj);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                .header("Content-Type", "application/json")
                .header("Token", props.getGhn().getToken())
                .header("ShopId", props.getGhn().getShopId())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP GHN khong thanh cong");
        }
        return objectMapper.readTree(response.body());
    }

    private JsonNode goiGetGhn(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(Math.max(1000L, props.getTimeoutMs())))
                .header("Content-Type", "application/json")
                .header("Token", props.getGhn().getToken())
                .header("ShopId", props.getGhn().getShopId())
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP GHN khong thanh cong");
        }
        return objectMapper.readTree(response.body());
    }

    private static int parseIntegerOrDefault(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static Optional<OffsetDateTime> parseIsoOffsetDateTime(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OffsetDateTime.parse(value.trim()));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
