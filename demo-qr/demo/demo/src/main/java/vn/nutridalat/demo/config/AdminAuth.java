package vn.nutridalat.demo.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Kiểm tra mật khẩu admin gửi qua header X-Admin-Key. */
@Component
public class AdminAuth {

    @Value("${admin.key:}")
    private String adminKey;

    public void require(String key) {
        boolean ok = !adminKey.isBlank() && key != null
                && MessageDigest.isEqual(
                        adminKey.getBytes(StandardCharsets.UTF_8),
                        key.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai mật khẩu admin");
        }
    }
}
