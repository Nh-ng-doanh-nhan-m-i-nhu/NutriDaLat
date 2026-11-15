<script setup>
import { AlertTriangle, ArrowLeft, LockKeyhole, ShieldCheck, MapPin, Truck } from 'lucide-vue-next'
import { useGioHangStore } from '../stores/gioHang.js'
import { dinhDangTien } from '../utils/dinhDang.js'

const gioHangStore = useGioHangStore()

// Danh mục 34 tỉnh/thành phố hiện hành theo quyết định D-05 (gồm Lâm Đồng, TP.HCM, Hà Nội, Đà Nẵng...)
const danhSachTinhThanh = [
  'Lâm Đồng (Đà Lạt)',
  'Thành phố Hồ Chí Minh',
  'Hà Nội',
  'Đà Nẵng',
  'Hải Phòng',
  'Cần Thơ',
  'Bình Dương',
  'Đồng Nai',
  'Bà Rịa - Vũng Tàu',
  'Khánh Hòa',
  'Đắk Lắk',
  'Gia Lai',
  'Bình Thuận',
  'Ninh Thuận',
  'Bình Định',
  'Quảng Nam',
  'Thừa Thiên Huế',
  'Quảng Bình',
  'Nghệ An',
  'Thanh Hóa',
  'Bắc Ninh',
  'Hải Dương',
  'Hưng Yên',
  'Nam Định',
  'Thái Bình',
  'Vĩnh Phúc',
  'Phú Thọ',
  'Thái Nguyên',
  'Quảng Ninh',
  'Long An',
  'Tiền Giang',
  'Bến Tre',
  'An Giang',
  'Kiên Giang'
]
</script>

<template>
  <section class="page-intro">
    <div class="container">
      <span class="eyebrow">
        <ShieldCheck :size="13" />
        COD KHÔNG CẦN TÀI KHOẢN
      </span>
      <h1>Thông tin nhận hàng COD</h1>
      <p>Đặt hàng nhanh chóng, kiểm tra hàng tận tay trước khi thanh toán.</p>
    </div>
  </section>

  <div class="container section-space">
    <!-- Chỉ báo 3 bước -->
    <div class="cart-steps">
      <div class="cart-step">
        <span class="cart-step-num">✓</span>
        <span>Giỏ hàng</span>
      </div>
      <div class="cart-step active">
        <span class="cart-step-num">2</span>
        <span>Thông tin COD</span>
      </div>
      <div class="cart-step">
        <span class="cart-step-num">3</span>
        <span>Hoàn tất</span>
      </div>
    </div>

    <div class="cart-grid">
      <!-- Cột trái: Cảnh báo & Form địa chỉ -->
      <div>
        <div class="warning">
          <AlertTriangle :size="24" />
          <div>
            <strong>Giao diện thử nghiệm — Chưa tiếp nhận đơn hàng thật</strong>
            <p>
              Vui lòng không nhập thông tin cá nhân thực tế. Tính năng tính phí tự động, 
              cấp Quote Token 15 phút và tạo đơn COD đang chờ tích hợp Backend API.
            </p>
          </div>
        </div>

        <section class="form-panel">
          <h2>
            <span>Địa chỉ nhận hàng</span>
            <small>Chờ kết nối Backend</small>
          </h2>

          <fieldset disabled class="address-form">
            <label>
              Họ và tên người nhận
              <input class="form-control" placeholder="Ví dụ: Nguyễn Văn An" />
            </label>

            <label>
              Số điện thoại
              <input class="form-control" placeholder="Ví dụ: 0912 345 678" />
            </label>

            <label>
              Tỉnh / Thành phố (Theo danh mục hành chính D-05)
              <select class="form-select">
                <option value="">Chọn tỉnh / thành phố</option>
                <option v-for="tinh in danhSachTinhThanh" :key="tinh" :value="tinh">
                  {{ tinh }}
                </option>
              </select>
            </label>

            <label>
              Phường / Xã / Thị trấn
              <select class="form-select">
                <option value="">Chọn phường / xã</option>
              </select>
            </label>

            <label class="wide">
              Địa chỉ chi tiết (Số nhà, tên đường, thôn/ấp)
              <input class="form-control" placeholder="Ví dụ: 12 Hoàng Hoa Thám, Phường 10" />
            </label>

            <label class="wide">
              Ghi chú giao hàng
              <textarea
                class="form-control"
                rows="3"
                placeholder="Ví dụ: Giao giờ hành chính, gọi trước khi giao..."
              ></textarea>
            </label>
          </fieldset>

          <h3 class="payment-title">Phương thức thanh toán</h3>
          <div class="p-3 border rounded bg-light mb-3">
            <div class="d-flex align-items-center gap-2">
              <Truck :size="18" class="text-success" />
              <strong>Thanh toán khi nhận hàng (COD)</strong>
            </div>
            <p class="demo-note mb-0 mt-1">
              Khách hàng không cần đăng ký tài khoản. Bạn được quyền đồng kiểm kiện hàng trước khi thanh toán cho đơn vị vận chuyển.
            </p>
          </div>

          <!-- Thông báo bản quyền bản đồ (TC-SEC-014 Geoapify/OSM Attribution) -->
          <div class="p-2 border rounded bg-white text-muted" style="font-size: 11px;">
            <MapPin :size="14" class="d-inline me-1" />
            Dịch vụ chuẩn hóa địa chỉ sử dụng dữ liệu từ OpenStreetMap và Geoapify (Attribution: © OpenStreetMap contributors, © Geoapify).
          </div>
        </section>
      </div>

      <!-- Cột phải: Tóm tắt đơn hàng & Trạng thái khóa -->
      <aside class="summary-box">
        <h2>Đơn hàng mẫu</h2>

        <div
          v-for="dong in gioHangStore.danhSachChiTiet"
          :key="dong.bienTheId"
          class="summary-line"
        >
          <span>{{ dong.sanPham.ten }} × {{ dong.soLuong }}</span>
          <strong>{{ dinhDangTien(dong.thanhTien) }}</strong>
        </div>

        <div class="summary-line">
          <span>Tạm tính tiền hàng</span>
          <strong>{{ dinhDangTien(gioHangStore.tongTienTamTinh) }}</strong>
        </div>

        <div class="summary-line">
          <span>Phí vận chuyển</span>
          <span class="text-muted">Chờ báo giá API</span>
        </div>

        <div class="summary-total">
          <span>Tổng tiền COD</span>
          <strong>Chưa xác định</strong>
        </div>

        <div class="secure-note">
          <ShieldCheck :size="18" />
          <span>Backend sẽ xác thực Quote Token 15 phút và kiểm tra tồn kho trước khi lưu đơn hàng.</span>
        </div>

        <button type="button" disabled class="btn btn-brand w-100">
          <LockKeyhole :size="16" /> Chưa thể đặt hàng
        </button>

        <div class="mt-3 text-center">
          <RouterLink class="text-link" to="/gio-hang">
            <ArrowLeft :size="15" /> Quay lại giỏ hàng
          </RouterLink>
        </div>
      </aside>
    </div>
  </div>
</template>
