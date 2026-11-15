<script setup>
import { ArrowRight, Minus, Plus, ShoppingBag, Trash2, ShieldCheck, Sparkles, Truck } from 'lucide-vue-next'
import { useGioHangStore } from '../stores/gioHang.js'
import { dinhDangTien } from '../utils/dinhDang.js'
import MinhHoaSanPham from '../components/MinhHoaSanPham.vue'

const gioHangStore = useGioHangStore()
</script>

<template>
  <section class="page-intro">
    <div class="container">
      <span class="eyebrow">
        <Sparkles :size="13" />
        ĐƠN HÀNG CỦA BẠN
      </span>
      <h1>Giỏ hàng đặc sản</h1>
      <p>Những thức quà tinh túy cao nguyên Đà Lạt bạn đã lựa chọn.</p>
    </div>
  </section>

  <div class="container section-space">
    <!-- Trường hợp giỏ hàng trống -->
    <div v-if="!gioHangStore.danhSachChiTiet.length" class="empty-state">
      <ShoppingBag :size="56" />
      <h2>Giỏ hàng của bạn đang trống</h2>
      <p>Hãy khám phá các thức quà cao nguyên từ Cầu Đất, Lạc Dương và lựa chọn sản phẩm yêu thích.</p>
      <RouterLink class="btn btn-brand" to="/san-pham">
        Khám phá bộ sưu tập đặc sản <ArrowRight :size="18" />
      </RouterLink>
    </div>

    <!-- Trường hợp giỏ hàng có sản phẩm -->
    <div v-else>
      <!-- Chỉ báo 3 bước mua sắm -->
      <div class="cart-steps">
        <div class="cart-step active">
          <span class="cart-step-num">1</span>
          <span>Giỏ hàng</span>
        </div>
        <div class="cart-step">
          <span class="cart-step-num">2</span>
          <span>Thông tin COD</span>
        </div>
        <div class="cart-step">
          <span class="cart-step-num">3</span>
          <span>Hoàn tất</span>
        </div>
      </div>

      <div class="cart-grid">
        <!-- Danh sách mặt hàng -->
        <section class="cart-list">
          <h2>Sản phẩm đã chọn ({{ gioHangStore.soLuongGioHang }})</h2>

          <article
            v-for="dong in gioHangStore.danhSachChiTiet"
            :key="dong.bienTheId"
            class="cart-row"
          >
            <!-- Hình bao bì minh họa nghệ thuật thu nhỏ -->
            <RouterLink class="cart-image" :to="'/san-pham/' + dong.sanPham.slug">
              <MinhHoaSanPham :san-pham="dong.sanPham" />
            </RouterLink>

            <!-- Thông tin & Bộ điều khiển số lượng -->
            <div>
              <RouterLink class="cart-name" :to="'/san-pham/' + dong.sanPham.slug">
                {{ dong.sanPham.ten }}
              </RouterLink>
              
              <p>
                <strong>Quy cách:</strong> {{ dong.bienThe.ten }} · {{ dinhDangTien(dong.bienThe.gia) }}
              </p>

              <div class="cart-controls">
                <div class="quantity">
                  <button
                    type="button"
                    :disabled="dong.soLuong <= 1"
                    aria-label="Giảm"
                    @click="gioHangStore.capNhatSoLuong(dong.bienTheId, dong.soLuong - 1)"
                  >
                    <Minus :size="14" />
                  </button>
                  <output>{{ dong.soLuong }}</output>
                  <button
                    type="button"
                    :disabled="dong.soLuong >= 20"
                    aria-label="Tăng"
                    @click="gioHangStore.capNhatSoLuong(dong.bienTheId, dong.soLuong + 1)"
                  >
                    <Plus :size="14" />
                  </button>
                </div>

                <button
                  class="remove-btn"
                  type="button"
                  @click="gioHangStore.xoaDong(dong.bienTheId)"
                >
                  <Trash2 :size="15" /> Xóa
                </button>
              </div>
            </div>

            <!-- Tổng tiền dòng -->
            <strong class="cart-amount">{{ dinhDangTien(dong.thanhTien) }}</strong>
          </article>

          <div class="mt-4 pt-2">
            <RouterLink class="text-link" to="/san-pham">
              ← Tiếp tục chọn thêm đặc sản khác
            </RouterLink>
          </div>
        </section>

        <!-- Khung tóm tắt đơn hàng -->
        <aside class="summary-box">
          <h2>Tóm tắt giỏ hàng</h2>

          <div class="summary-line">
            <span>Tạm tính tiền hàng</span>
            <strong>{{ dinhDangTien(gioHangStore.tongTienTamTinh) }}</strong>
          </div>

          <div class="summary-line">
            <span>Phí vận chuyển dự kiến</span>
            <span class="text-muted">Tính ở bước giao hàng</span>
          </div>

          <div class="summary-total">
            <span>Tổng tiền tạm tính</span>
            <strong>{{ dinhDangTien(gioHangStore.tongTienTamTinh) }}</strong>
          </div>

          <div class="secure-note mb-3">
            <Truck :size="18" />
            <span>Phí vận chuyển và thời hạn báo giá 15 phút (Quote Token) sẽ được áp dụng khi kết nối Backend.</span>
          </div>

          <RouterLink class="btn btn-brand w-100" to="/thanh-toan">
            Tiếp tục thanh toán COD <ArrowRight :size="17" />
          </RouterLink>
        </aside>
      </div>
    </div>
  </div>
</template>
