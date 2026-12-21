package vn.nutridalat.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "nutridalat.van-chuyen")
public class VanChuyenDaHangProperties {

    private long timeoutMs = 5000L;
    private Kho kho = new Kho();
    private NoiBo noiBo = new NoiBo();
    private Ghn ghn = new Ghn();
    private Ghtk ghtk = new Ghtk();

    public long getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(long timeoutMs) { this.timeoutMs = timeoutMs; }
    public Kho getKho() { return kho; }
    public void setKho(Kho kho) { this.kho = kho; }
    public NoiBo getNoiBo() { return noiBo; }
    public void setNoiBo(NoiBo noiBo) { this.noiBo = noiBo; }
    public Ghn getGhn() { return ghn; }
    public void setGhn(Ghn ghn) { this.ghn = ghn; }
    public Ghtk getGhtk() { return ghtk; }
    public void setGhtk(Ghtk ghtk) { this.ghtk = ghtk; }

    public String resolveWebhookSecret(String maHang) {
        if (maHang == null || maHang.isBlank()) {
            return null;
        }
        return switch (maHang.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "GHN" -> ghn.getWebhookSecret();
            case "GHTK" -> ghtk.getWebhookSecret();
            case "NOI_BO" -> noiBo.getWebhookSecret();
            default -> null;
        };
    }

    public static class NoiBo {
        private String webhookSecret = "";

        public String getWebhookSecret() { return webhookSecret; }
        public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
    }

    public static class Kho {
        private String ten = "NutriDaLat";
        private String sdt = "0388880701";
        private String diaChi = "118 Cát Bi";
        private String tinhThanhTen = "Hải Phòng";
        private String quanHuyenTen = "Hải An";
        private String phuongXaTen = "Phường Cát Bi";

        public String getTen() { return ten; }
        public void setTen(String ten) { this.ten = ten; }
        public String getSdt() { return sdt; }
        public void setSdt(String sdt) { this.sdt = sdt; }
        public String getDiaChi() { return diaChi; }
        public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
        public String getTinhThanhTen() { return tinhThanhTen; }
        public void setTinhThanhTen(String tinhThanhTen) { this.tinhThanhTen = tinhThanhTen; }
        public String getQuanHuyenTen() { return quanHuyenTen; }
        public void setQuanHuyenTen(String quanHuyenTen) { this.quanHuyenTen = quanHuyenTen; }
        public String getPhuongXaTen() { return phuongXaTen; }
        public void setPhuongXaTen(String phuongXaTen) { this.phuongXaTen = phuongXaTen; }
    }

    public static class Ghn {
        private boolean enabled = false;
        private boolean sandbox = true;
        private boolean createShipmentEnabled = false;
        private String token = "";
        private String shopId = "";
        private String fromProvinceName = "Hải Phòng";
        private String fromWardIdV2 = "";
        private String fromDistrictId = "";
        private String fromWardCode = "";
        private String webhookSecret = "";
        private String apiBaseUrl = "";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isSandbox() { return sandbox; }
        public void setSandbox(boolean sandbox) { this.sandbox = sandbox; }
        public boolean isCreateShipmentEnabled() { return createShipmentEnabled; }
        public void setCreateShipmentEnabled(boolean value) { this.createShipmentEnabled = value; }
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getShopId() { return shopId; }
        public void setShopId(String shopId) { this.shopId = shopId; }
        public String getFromProvinceName() { return fromProvinceName; }
        public void setFromProvinceName(String fromProvinceName) { this.fromProvinceName = fromProvinceName; }
        public String getFromWardIdV2() { return fromWardIdV2; }
        public void setFromWardIdV2(String fromWardIdV2) { this.fromWardIdV2 = fromWardIdV2; }
        public String getFromDistrictId() { return fromDistrictId; }
        public void setFromDistrictId(String fromDistrictId) { this.fromDistrictId = fromDistrictId; }
        public String getFromWardCode() { return fromWardCode; }
        public void setFromWardCode(String fromWardCode) { this.fromWardCode = fromWardCode; }
        public String getWebhookSecret() { return webhookSecret; }
        public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
        public String getApiBaseUrl() { return apiBaseUrl; }
        public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }

        public String resolveBaseUrl(boolean sandboxMode) {
            if (apiBaseUrl != null && !apiBaseUrl.isBlank()) {
                return apiBaseUrl.replaceAll("/+$", "");
            }
            return sandboxMode ? "https://dev-online-gateway.ghn.vn" : "https://online-gateway.ghn.vn";
        }
    }

    public static class Ghtk {
        private boolean enabled = false;
        private boolean sandbox = false;
        private String token = "";
        private String partnerCode = "";
        private String pickAddressId = "";
        private String webhookSecret = "";
        private String apiBaseUrl = "";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isSandbox() { return sandbox; }
        public void setSandbox(boolean sandbox) { this.sandbox = sandbox; }
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getPartnerCode() { return partnerCode; }
        public void setPartnerCode(String partnerCode) { this.partnerCode = partnerCode; }
        public String getPickAddressId() { return pickAddressId; }
        public void setPickAddressId(String pickAddressId) { this.pickAddressId = pickAddressId; }
        public String getWebhookSecret() { return webhookSecret; }
        public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
        public String getApiBaseUrl() { return apiBaseUrl; }
        public void setApiBaseUrl(String apiBaseUrl) { this.apiBaseUrl = apiBaseUrl; }

        public String resolveBaseUrl(boolean sandboxMode) {
            if (apiBaseUrl != null && !apiBaseUrl.isBlank()) {
                return apiBaseUrl.replaceAll("/+$", "");
            }
            return sandboxMode ? "https://services-staging.ghtklab.com" : "https://services.giaohangtietkiem.vn";
        }
    }
}
