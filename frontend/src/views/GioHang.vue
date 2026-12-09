<script setup>
import { ref, onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  ShoppingBag,
  Trash2,
  Plus,
  Minus,
  ArrowRight,
  ShieldAlert,
  ArrowLeft,
  Tag,
  CheckCircle2,
  XCircle,
} from 'lucide-vue-next'
import { useGioHangStore } from '@/stores/gioHang'
import { anhTrongGio, laAnhMinhHoaAi, tenTrongGio } from '@/utils/baoBi'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const router = useRouter()
const gioHangStore = useGioHangStore()

const maVoucherNhap = ref(gioHangStore.thongTinVoucher?.maKhuyenMai || '')
const dangKiemTraVoucher = ref(false)
const thongBaoVoucher = ref('')
const loaiThongBao = ref('')
const danhSachVoucherGoiY = ref([])

onMounted(async () => {
  try {
    const res = await goiApi('/cong-khai/khuyen-mai/hieu-luc')
    if (res?.thanhCong) {
      danhSachVoucherGoiY.value = res.duLieu || []
    }
  } catch {
    // ignore
  }
})

function tangSoLuong(bienTheId, soLuongHienTai) {
  gioHangStore.capNhatSoLuong(bienTheId, soLuongHienTai + 1)
  if (gioHangStore.thongTinVoucher) {
    kiemTraVoucher(gioHangStore.thongTinVoucher.maKhuyenMai)
  }
}

function giamSoLuong(bienTheId, soLuongHienTai) {
  if (soLuongHienTai > 1) {
    gioHangStore.capNhatSoLuong(bienTheId, soLuongHienTai - 1)
    if (gioHangStore.thongTinVoucher) {
      kiemTraVoucher(gioHangStore.thongTinVoucher.maKhuyenMai)
    }
  } else {
    xoaMuc(bienTheId)
  }
}

function xoaMuc(bienTheId) {
  gioHangStore.xoaBienThe(bienTheId)
  if (gioHangStore.thongTinVoucher && gioHangStore.danhSachMuc.length > 0) {
    kiemTraVoucher(gioHangStore.thongTinVoucher.maKhuyenMai)
  } else {
    gioHangStore.goBoVoucher()
  }
}

async function kiemTraVoucher(maCanDung) {
  const ma = (maCanDung || maVoucherNhap.value || '').trim()
  if (!ma) {
    thongBaoVoucher.value = 'Vui lòng nhập mã ưu đãi.'
    loaiThongBao.value = 'danger'
    return
  }

  dangKiemTraVoucher.value = true
  thongBaoVoucher.value = ''
  try {
    const res = await goiApi(
      `/cong-khai/khuyen-mai/kiem-tra?ma=${encodeURIComponent(ma)}&tongTienHang=${gioHangStore.tongTienTamTinh}`
    )
    const kq = res?.duLieu
    if (kq && kq.hopLe) {
      gioHangStore.datThongTinVoucher(kq)
      maVoucherNhap.value = kq.maKhuyenMai
      thongBaoVoucher.value = kq.thongBao
      loaiThongBao.value = 'success'
    } else {
      gioHangStore.goBoVoucher()
      thongBaoVoucher.value = kq?.thongBao || 'Mã ưu đãi không hợp lệ.'
      loaiThongBao.value = 'danger'
    }
  } catch (err) {
    gioHangStore.goBoVoucher()
    thongBaoVoucher.value = err.message || 'Lỗi kiểm tra voucher.'
    loaiThongBao.value = 'danger'
  } finally {
    dangKiemTraVoucher.value = false
  }
}

function goBoVoucher() {
  gioHangStore.goBoVoucher()
  maVoucherNhap.value = ''
  thongBaoVoucher.value = 'Đã hủy áp dụng mã ưu đãi.'
  loaiThongBao.value = 'info'
}

function chonVoucherGoiY(ma) {
  maVoucherNhap.value = ma
  kiemTraVoucher(ma)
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
      <div class="dau-trang-noi-dung">
        <nav class="buoc-mua-hang" aria-label="Các bước đặt hàng">
          <RouterLink to="/san-pham">Đặc sản</RouterLink><span aria-hidden="true">/</span>
          <span aria-current="step">Giỏ hàng</span><span aria-hidden="true">/</span><span>Thanh toán</span>
        </nav>
        <h1 class="tieu-de-cua-hang mb-2">Giỏ hàng</h1>
      </div>

      <!-- Khi giỏ hàng trống -->
      <div
        v-if="gioHangStore.danhSachMuc.length === 0"
        class="card border-0 shadow-sm card-bo-goc p-5 text-center bg-light"
      >
        <div class="py-4">
          <ShoppingBag :size="56" class="text-muted mb-3" />
          <h2 class="h5 fw-bold text-muted mb-2">Giỏ hàng của bạn đang trống</h2>
          <p class="text-muted small mb-4">
            Hãy khám phá các món đặc sản Đà Lạt đóng gói tươi ngon và thêm vào giỏ nhé!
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
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4">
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
              class="dong-hang-gio d-flex align-items-center justify-content-between py-3 border-bottom flex-wrap gap-2"
            >
              <div class="d-flex align-items-center gap-3">
                <img
                  v-if="anhTrongGio(muc)"
                  :src="anhTrongGio(muc)"
                  alt=""
                  class="rounded object-fit-cover"
                  style="width: 70px; height: 70px;"
                />
                <div>
                  <h3 class="h6 fw-bold mb-1">{{ tenTrongGio(muc) }}</h3>
                  <small v-if="laAnhMinhHoaAi(anhTrongGio(muc))" class="text-muted d-block">Ảnh minh họa AI</small>
                  <div class="small text-muted mb-1">
                    Phân loại: <span class="fw-semibold text-dark">{{ muc.tenBienThe }}</span>
                  </div>
                  <div class="small text-muted">
                    Đơn giá: <strong class="text-success">{{ dinhDangTienVnd(muc.donGiaTamTinh) }}</strong>
                  </div>
                </div>
              </div>

              <!-- Bộ tăng giảm số lượng & Thành tiền -->
              <div class="tac-vu-dong-hang d-flex align-items-center gap-2 gap-md-3 ms-auto">
                <div class="input-group" style="width: 110px;">
                  <button
                    class="btn btn-sm btn-outline-secondary"
                    type="button"
                    aria-label="Giảm số lượng"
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
                    aria-label="Tăng số lượng"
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

          <!-- Khung Mã Ưu Đãi / Voucher (Port từ Fitfood) -->
          <div class="card border-0 shadow-sm card-bo-goc p-4">
            <div class="d-flex align-items-center gap-2 mb-3">
              <Tag :size="20" class="text-success" />
              <h2 class="h6 fw-bold mb-0">Mã giảm giá & Ưu đãi NutriDaLat</h2>
            </div>

            <div class="row g-2 align-items-center mb-3">
              <div class="col-8 col-sm-9">
                <input
                  v-model="maVoucherNhap"
                  type="text"
                  class="form-control text-uppercase fw-bold"
                  placeholder="Nhập mã voucher (VD: NUTRIDALAT10)"
                  :disabled="dangKiemTraVoucher"
                />
              </div>
              <div class="col-4 col-sm-3">
                <button
                  v-if="!gioHangStore.thongTinVoucher"
                  type="button"
                  class="btn nut-chinh w-100 fw-bold"
                  :disabled="dangKiemTraVoucher || !maVoucherNhap"
                  @click="kiemTraVoucher()"
                >
                  <span v-if="dangKiemTraVoucher" class="spinner-border spinner-border-sm me-1"></span>
                  Áp dụng
                </button>
                <button
                  v-else
                  type="button"
                  class="btn btn-outline-danger w-100 fw-bold"
                  @click="goBoVoucher"
                >
                  Gỡ bỏ
                </button>
              </div>
            </div>

            <!-- Thông báo phản hồi voucher -->
            <div
              v-if="thongBaoVoucher"
              :class="['alert py-2 small d-flex align-items-center gap-2 mb-3', loaiThongBao === 'success' ? 'alert-success' : 'alert-warning']"
            >
              <CheckCircle2 v-if="loaiThongBao === 'success'" :size="16" />
              <XCircle v-else :size="16" />
              <span>{{ thongBaoVoucher }}</span>
            </div>

            <!-- Gợi ý voucher đang có hiệu lực -->
            <div v-if="danhSachVoucherGoiY.length > 0">
              <div class="small text-muted mb-2">Mã ưu đãi đang có sẵn cho bạn:</div>
              <div class="d-flex flex-wrap gap-2">
                <button
                  v-for="vc in danhSachVoucherGoiY"
                  :key="vc.id"
                  type="button"
                  class="btn btn-sm btn-outline-success badge-voucher d-inline-flex align-items-center gap-1"
                  @click="chonVoucherGoiY(vc.maKhuyenMai)"
                >
                  <span class="fw-bold">{{ vc.maKhuyenMai }}</span>
                  <span class="text-muted small">({{ vc.moTa }})</span>
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Cột tóm tắt thanh toán -->
        <div class="col-12 col-lg-4">
          <div class="card card-bo-goc p-4 khoi-thanh-toan-don">
            <h2 class="mb-3">Tóm tắt đơn hàng</h2>

            <div class="d-flex justify-content-between mb-2">
              <span class="text-muted">Tiền hàng</span>
              <strong class="text-dark">{{ dinhDangTienVnd(gioHangStore.tongTienTamTinh) }}</strong>
            </div>

            <!-- Hiển thị giảm giá voucher nếu có -->
            <div v-if="gioHangStore.tienGiamVoucher > 0" class="d-flex justify-content-between mb-2 text-danger">
              <span>Voucher ({{ gioHangStore.thongTinVoucher?.maKhuyenMai }}):</span>
              <strong>-{{ dinhDangTienVnd(gioHangStore.tienGiamVoucher) }}</strong>
            </div>

            <div class="d-flex justify-content-between mb-3">
              <span class="text-muted">Phí giao hàng</span>
              <span class="text-muted small">Tính tại bước tiếp theo</span>
            </div>

            <hr />

            <div class="d-flex justify-content-between align-items-baseline mb-4">
              <span class="fw-bold">Tổng thanh toán:</span>
              <span class="h4 fw-bold text-success mb-0">
                {{ dinhDangTienVnd(gioHangStore.tongTienSauGiam) }}
              </span>
            </div>

            <button
              type="button"
              class="btn nut-chinh w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2 mb-3"
              @click="chuyenSangThanhToan"
            >
              <span>Tiến hành đặt hàng</span>
              <ArrowRight :size="18" />
            </button>

            <!-- Ghi chú nghiệp vụ an toàn BR-003 -->
            <div class="d-flex gap-2 text-muted small p-2 rounded bg-white border">
              <ShieldAlert :size="24" class="text-warning flex-shrink-0" />
              <div style="font-size: 0.78rem; line-height: 1.4;">
                Hệ thống Backend sẽ kiểm tra tồn kho, cước vận chuyển và voucher chuẩn xác trước khi chốt đơn.
                Phương thức thanh toán COD toàn quốc — quý khách được đồng kiểm 100% trước khi nhận hàng.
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

.badge-voucher {
  border-style: dashed;
  font-size: 0.8rem;
  padding: 0.35rem 0.65rem;
}

.dong-hang-gio:last-child { border-bottom: 0 !important; }
.tac-vu-dong-hang { min-width: 0; flex-wrap: wrap; }
@media (max-width: 575px) {
  .tac-vu-dong-hang { width: 100%; justify-content: space-between; }
}
</style>
