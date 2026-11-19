package vn.nutridalat.backend.common;

import java.math.BigDecimal;

public class XungDotGiaCuocException extends RuntimeException {

    private final BigDecimal tongCodCu;
    private final BigDecimal tongCodMoi;

    public XungDotGiaCuocException(String thongDiep, BigDecimal tongCodCu, BigDecimal tongCodMoi) {
        super(thongDiep);
        this.tongCodCu = tongCodCu;
        this.tongCodMoi = tongCodMoi;
    }

    public BigDecimal getTongCodCu() { return tongCodCu; }
    public BigDecimal getTongCodMoi() { return tongCodMoi; }
}
