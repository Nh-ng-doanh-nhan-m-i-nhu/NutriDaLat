<script setup>
import { RouterLink, useRouter } from 'vue-router'
import {
  ShoppingBag,
  Trash2,
  Plus,
  Minus,
  ArrowRight,
  ShieldAlert,
  ArrowLeft,
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { dinhDangTienVnd } from '@/services/apiClient'

const router = useRouter()
const gioHangStore = useGioHangStore()

function tangSoLuong(bienTheId, soLuongHienTai) {
  gioHangStore.capNhatSoLuong(bienTheId, soLuongHienTai + 1)
}

function giamSoLuong(bienTheId, soLuongHienTai) {
  if (soLuongHienTai > 1) {
    gioHangStore.capNhatSoLuong(bienTheId, soLuongHienTai - 1)
  } else {
    xoaMuc(bienTheId)
  }
}

function xoaMuc(bienTheId) {
  gioHangStore.xoaBienThe(bienTheId)
}

function chuyenSangThanhToan() {
  if (gioHangStore.danhSachMuc.length > 0) {
    router.push('/thanh-toan')
  }
}
</script>

<template>
  <main class="gio-hang py-5">
    <div class="container">
      <h1 class="h3 fw-bold mb-4 tieu-de-trang">Giỏ hàng của bạn</h1>

      <!-- Khi giỏ hàng trống -->
      <div
        v-if="gioHangStore.danhSachMuc.length === 0"
        class="card border-0 shadow-sm card-bo-goc p-5 text-center bg-light"
      >
        <div class="py-4">
          <ShoppingBag :size="56" class="text-muted mb-3" />
          <h2 class="h5 fw-bold text-muted mb-2">Giỏ hàng của bạn đang trống</h2>
          <p class="text-muted small mb-4">
            Hãy khám phá các món đặc sản Đà Lạt chất lượng và thêm vào giỏ nhé!
          </p>
          <RouterLink to="/san-pham" class="btn nut-chinh px-4 py-2">
            Khám phá đặc sản ngay
          </RouterLink>
        </div>
      </div>

      <!-- Khi có sản phẩm trong giỏ -->
      <div v-else class="row g-4">
        <!-- Bảng danh sách dòng sản phẩm -->
        <div class="col-12 col-lg-8">
          <div class="card border-0 shadow-sm card-bo-goc p-4">
            <div class="d-flex align-items-center justify-content-between pb-3 border-bottom mb-3">
              <span class="fw-bold">
                Có {{ gioHangStore.tongSoLuong }} sản phẩm trong giỏ
              </span>
              <button
                type="button"
                class="btn btn-sm text-danger text-decoration-none d-inline-flex align-items-center gap-1"
                @click="gioHangStore.lamTrongGio"
              >
                <Trash2 :size="16" />
                <span>Xóa toàn bộ</span>
              </button>
            </div>

            <!-- Danh sách từng mặt hàng -->
            <div
              v-for="muc in gioHangStore.danhSachMuc"
              :key="muc.bienTheId"
              class="d-flex align-items-center justify-content-between py-3 border-bottom flex-wrap gap-3"
            >
              <div class="d-flex align-items-center gap-3">
                <img
                  :src="muc.anhDaiDien || 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=150&q=80'"
                  :alt="muc.tenSanPham"
                  class="rounded object-fit-cover"
                  style="width: 70px; height: 70px;"
                />
                <div>
                  <h3 class="h6 fw-bold mb-1">{{ muc.tenSanPham }}</h3>
                  <div class="small text-muted mb-1">
                    Phân loại: <span class="fw-semibold text-dark">{{ muc.tenBienThe }}</span>
                  </div>
                  <div class="small text-muted">
                    Đơn giá: <strong class="text-success">{{ dinhDangTienVnd(muc.donGiaTamTinh) }}</strong>
                  </div>
                </div>
              </div>

              <!-- Bộ tăng giảm số lượng & Thành tiền -->
              <div class="d-flex align-items-center gap-4 ms-auto">
                <div class="input-group" style="width: 110px;">
                  <button
                    class="btn btn-sm btn-outline-secondary"
                    type="button"
                    @click="giamSoLuong(muc.bienTheId, muc.soLuong)"
                  >
                    <Minus :size="14" />
                  </button>
                  <input
                    type="text"
                    class="form-control form-control-sm text-center fw-bold bg-white"
                    :value="muc.soLuong"
                    readonly
                  />
                  <button
                    class="btn btn-sm btn-outline-secondary"
                    type="button"
                    @click="tangSoLuong(muc.bienTheId, muc.soLuong)"
                  >
                    <Plus :size="14" />
                  </button>
                </div>

                <div class="text-end" style="min-width: 100px;">
                  <span class="d-block text-muted small" style="font-size: 0.75rem;">Thành tiền</span>
                  <strong class="text-dark">
                    {{ dinhDangTienVnd(muc.donGiaTamTinh * muc.soLuong) }}
                  </strong>
                </div>

                <button
                  type="button"
                  class="btn btn-sm btn-outline-light text-danger p-2"
                  title="Xóa sản phẩm"
                  @click="xoaMuc(muc.bienTheId)"
                >
                  <Trash2 :size="18" />
                </button>
              </div>
            </div>

            <div class="pt-3">
              <RouterLink
                to="/san-pham"
                class="btn btn-sm text-decoration-none text-muted d-inline-flex align-items-center gap-1"
              >
                <ArrowLeft :size="16" />
                <span>Tiếp tục chọn thêm đặc sản khác</span>
              </RouterLink>
            </div>
          </div>
        </div>

        <!-- Cột tóm tắt thanh toán -->
        <div class="col-12 col-lg-4">
          <div class="card border-0 shadow-sm card-bo-goc p-4 bg-light">
            <h2 class="h5 fw-bold mb-3 tieu-de-trang">Tóm tắt đơn hàng</h2>

            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Tạm tính tiền hàng:</span>
              <strong class="text-dark">{{ dinhDangTienVnd(gioHangStore.tongTienTamTinh) }}</strong>
            </div>

            <div class="d-flex justify-content-between mb-3">
              <span class="text-muted">Phí vận chuyển:</span>
              <span class="text-muted small">Tính tại bước tiếp theo</span>
            </div>

            <hr />

            <div class="d-flex justify-content-between align-items-baseline mb-4">
              <span class="fw-bold">Tổng tạm tính:</span>
              <span class="h4 fw-bold text-success mb-0">
                {{ dinhDangTienVnd(gioHangStore.tongTienTamTinh) }}
              </span>
            </div>

            <button
              type="button"
              class="btn nut-chinh w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2 mb-3"
              @click="chuyenSangThanhToan"
            >
              <span>Tiến hành đặt hàng COD</span>
              <ArrowRight :size="18" />
            </button>

            <!-- Ghi chú nghiệp vụ an toàn BR-003 -->
            <div class="d-flex gap-2 text-muted small p-2 rounded bg-white border">
              <ShieldAlert :size="24" class="text-warning flex-shrink-0" />
              <div style="font-size: 0.78rem; line-height: 1.4;">
                Hệ thống Backend sẽ kiểm tra lại tồn kho và cước vận chuyển chuẩn xác trước khi chốt đơn.
                Khách nhận hàng thanh toán tiền mặt (COD).
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.tieu-de-trang {
  color: var(--mau-xanh-thong);
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}
</style>
