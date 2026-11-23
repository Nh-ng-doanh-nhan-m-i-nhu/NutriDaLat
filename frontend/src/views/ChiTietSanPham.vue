<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import {
  ShoppingBag,
  Check,
  ChevronRight,
  ShieldCheck,
  Truck,
  RotateCcw,
  Star,
  AlertCircle,
  Plus,
  Minus,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useGioHangStore } from '@/stores/gioHang'

const route = useRoute()
const router = useRouter()
const gioHangStore = useGioHangStore()

const sanPham = ref(null)
const bienTheDuocChon = ref(null)
const soLuong = ref(1)
const dangTai = ref(true)
const thongBaoLoi = ref('')
const thongBaoThemThanhCong = ref(false)
const anhChinh = ref('')

async function taiChiTietSanPham() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const slug = route.params.slug
    const res = await goiApi(`/cong-khai/san-pham/${slug}`)
    if (res?.duLieu) {
      sanPham.value = res.duLieu
      if (sanPham.value.bienThes && sanPham.value.bienThes.length > 0) {
        // Mặc định chọn biến thể đầu tiên còn hàng hoặc biến thể 0
        const conHang = sanPham.value.bienThes.find((b) => b.conHang)
        bienTheDuocChon.value = conHang || sanPham.value.bienThes[0]
      }
      if (sanPham.value.danhSachAnh && sanPham.value.danhSachAnh.length > 0) {
        anhChinh.value = sanPham.value.danhSachAnh[0].duongDanUrl
      }
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không tìm thấy sản phẩm yêu cầu'
  } finally {
    dangTai.value = false
  }
}

function chonBienThe(bt) {
  bienTheDuocChon.value = bt
}

function tangSoLuong() {
  soLuong.value++
}

function giamSoLuong() {
  if (soLuong.value > 1) {
    soLuong.value--
  }
}

function themVaoGio() {
  if (!bienTheDuocChon.value) return
  gioHangStore.themBienThe({
    bienTheId: bienTheDuocChon.value.id,
    sanPhamId: sanPham.value.id,
    tenSanPham: sanPham.value.ten,
    tenBienThe: bienTheDuocChon.value.tenBienThe,
    sku: bienTheDuocChon.value.sku,
    quyCach: bienTheDuocChon.value.quyCach,
    donGiaTamTinh: bienTheDuocChon.value.giaBan,
    soLuong: soLuong.value,
    anhDaiDien: anhChinh.value,
  })

  thongBaoThemThanhCong.value = true
  setTimeout(() => {
    thongBaoThemThanhCong.value = false
  }, 3000)
}

function muaNgay() {
  themVaoGio()
  router.push('/thanh-toan')
}

onMounted(() => {
  taiChiTietSanPham()
})
</script>

<template>
  <main class="chi-tiet-san-pham py-4">
    <div class="container">
      <!-- Breadcrumbs -->
      <nav aria-label="breadcrumb" class="mb-4">
        <ol class="breadcrumb small">
          <li class="breadcrumb-item">
            <RouterLink to="/" class="text-muted text-decoration-none">Trang chủ</RouterLink>
          </li>
          <li class="breadcrumb-item">
            <RouterLink to="/san-pham" class="text-muted text-decoration-none">Sản phẩm</RouterLink>
          </li>
          <li v-if="sanPham" class="breadcrumb-item active text-dark" aria-current="page">
            {{ sanPham.ten }}
          </li>
        </ol>
      </nav>

      <!-- Trạng thái tải -->
      <div v-if="dangTai" class="text-center py-5">
        <div class="spinner-border text-success" role="status">
          <span class="visually-hidden">Đang tải...</span>
        </div>
      </div>

      <!-- Lỗi không tìm thấy -->
      <div v-else-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2">
        <AlertCircle :size="20" />
        <div>{{ thongBaoLoi }}</div>
      </div>

      <!-- Nội dung chi tiết sản phẩm -->
      <div v-else-if="sanPham" class="row g-5">
        <!-- Cột ảnh sản phẩm -->
        <div class="col-12 col-md-6">
          <div class="card border-0 shadow-sm card-bo-goc overflow-hidden bg-light mb-3">
            <img
              :src="anhChinh || 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80'"
              :alt="sanPham.ten"
              class="img-fluid w-100 object-fit-cover"
              style="max-height: 450px;"
            />
          </div>

          <!-- Thumbnail gallery -->
          <div
            v-if="sanPham.danhSachAnh && sanPham.danhSachAnh.length > 1"
            class="d-flex gap-2 overflow-auto"
          >
            <button
              v-for="anh in sanPham.danhSachAnh"
              :key="anh.id"
              type="button"
              class="btn p-0 border card-bo-goc overflow-hidden"
              :class="{ 'border-success border-2': anhChinh === anh.duongDanUrl }"
              style="width: 70px; height: 70px;"
              @click="anhChinh = anh.duongDanUrl"
            >
              <img :src="anh.duongDanUrl" class="w-100 h-100 object-fit-cover" :alt="sanPham.ten" />
            </button>
          </div>
        </div>

        <!-- Cột thông tin & đặt hàng -->
        <div class="col-12 col-md-6">
          <span class="badge-dac-san mb-2">
            {{ sanPham.tenDanhMuc || 'ĐẶC SẢN CHÍNH GỐC ĐÀ LẠT' }}
          </span>

          <h1 class="h2 font-serif fw-bold tieu-de-san-pham mb-2" style="color: var(--mau-xanh-thong);">
            {{ sanPham.ten }}
          </h1>

          <!-- Đánh giá sao tóm tắt -->
          <div class="d-flex align-items-center gap-2 mb-3">
            <div class="d-flex text-warning">
              <Star :size="16" class="fill-warning" />
              <Star :size="16" class="fill-warning" />
              <Star :size="16" class="fill-warning" />
              <Star :size="16" class="fill-warning" />
              <Star :size="16" class="fill-warning" />
            </div>
            <span class="small text-muted">100% Đánh giá từ người mua thực tế</span>
          </div>

          <!-- Giá niêm yết theo biến thể -->
          <div class="bg-light p-3.5 card-bo-goc mb-4 border" style="border-color: var(--mau-vien) !important;">
            <span class="text-muted small d-block mb-1">Giá niêm yết:</span>
            <div class="d-flex align-items-baseline gap-2">
              <span class="h2 fw-bold mb-0" style="color: var(--mau-xanh-thong);">
                {{ dinhDangTienVnd(bienTheDuocChon?.giaBan || sanPham.giaTu) }}
              </span>
              <span class="small text-muted">/ {{ bienTheDuocChon?.quyCach || 'Gói/Hộp' }}</span>
            </div>
          </div>

          <!-- Mô tả ngắn -->
          <p class="text-muted mb-4" style="line-height: 1.7;">{{ sanPham.moTaNgan }}</p>

          <!-- Chọn biến thể (SKU, quy cách) -->
          <div class="mb-4">
            <label class="form-label fw-bold small text-uppercase text-muted">
              Chọn phân loại quy cách đóng gói:
            </label>
            <div class="d-flex flex-wrap gap-2">
              <button
                v-for="bt in sanPham.bienThes"
                :key="bt.id"
                type="button"
                class="btn btn-outline-secondary card-bo-goc py-2.5 px-3 text-start"
                :class="{
                  'active-bien-the': bienTheDuocChon?.id === bt.id,
                  'opacity-50': !bt.conHang,
                }"
                @click="chonBienThe(bt)"
              >
                <div class="fw-bold">{{ bt.tenBienThe }}</div>
                <small class="d-block" :class="bienTheDuocChon?.id === bt.id ? 'text-white' : 'text-muted'">
                  {{ bt.quyCach }} — {{ dinhDangTienVnd(bt.giaBan) }}
                </small>
                <!-- Trạng thái còn hàng BR-011: Không lộ số tồn kho -->
                <small
                  class="badge mt-1 rounded-pill"
                  :class="bt.conHang ? 'bg-success' : 'bg-warning text-dark'"
                >
                  {{ bt.conHang ? 'Còn hàng' : 'Tạm hết' }}
                </small>
              </button>
            </div>
          </div>

          <!-- Bộ đếm số lượng -->
          <div class="mb-4">
            <label class="form-label fw-bold small text-uppercase text-muted">Số lượng đặt:</label>
            <div class="d-flex align-items-center gap-3">
              <div class="input-group" style="width: 140px;">
                <button class="btn btn-outline-secondary" type="button" @click="giamSoLuong">
                  <Minus :size="16" />
                </button>
                <input
                  v-model.number="soLuong"
                  type="text"
                  class="form-control text-center fw-bold"
                  readonly
                />
                <button class="btn btn-outline-secondary" type="button" @click="tangSoLuong">
                  <Plus :size="16" />
                </button>
              </div>
              <span class="text-muted small">
                Tạm tính: <strong class="text-success fs-6">{{ dinhDangTienVnd((bienTheDuocChon?.giaBan || 0) * soLuong) }}</strong>
              </span>
            </div>
          </div>

          <!-- Nút hành động Mua & Thêm giỏ (PaulCodes4 & Fitfood style) -->
          <div class="d-flex gap-3 mb-4 flex-wrap">
            <button
              type="button"
              class="btn nut-phu flex-grow-1 py-3 px-4 d-inline-flex align-items-center justify-content-center gap-2 fw-bold"
              :disabled="!bienTheDuocChon?.conHang"
              @click="themVaoGio"
            >
              <ShoppingBag :size="20" />
              <span>Thêm vào giỏ</span>
            </button>
            <button
              type="button"
              class="btn nut-chinh nut-vang-nang-shine btn-shine flex-grow-1 py-3 px-4 d-inline-flex align-items-center justify-content-center gap-2 fw-bold"
              :disabled="!bienTheDuocChon?.conHang"
              @click="muaNgay"
            >
              <span>Mua ngay (Đồng kiểm COD)</span>
              <ChevronRight :size="18" />
            </button>
          </div>

          <!-- Thông báo thêm giỏ thành công -->
          <div
            v-if="thongBaoThemThanhCong"
            class="alert alert-success d-flex align-items-center justify-content-between p-3 card-bo-goc"
          >
            <div class="d-flex align-items-center gap-2">
              <Check :size="20" />
              <span>Đã thêm <strong>{{ soLuong }}</strong> sản phẩm vào giỏ hàng!</span>
            </div>
            <RouterLink to="/gio-hang" class="btn btn-sm btn-success">Xem giỏ hàng</RouterLink>
          </div>

          <!-- Cam kết chất lượng NutriDaLat -->
          <div class="border-top pt-4">
            <div class="row g-3">
              <div class="col-6 d-flex align-items-center gap-2">
                <Truck :size="20" class="text-success" />
                <small class="text-muted">Giao COD toàn quốc</small>
              </div>
              <div class="col-6 d-flex align-items-center gap-2">
                <ShieldCheck :size="20" class="text-success" />
                <small class="text-muted">Đặc sản đóng gói chuẩn ATTP</small>
              </div>
              <div class="col-6 d-flex align-items-center gap-2">
                <RotateCcw :size="20" class="text-success" />
                <small class="text-muted">Đổi trả nếu phát hiện lỗi</small>
              </div>
              <div class="col-6 d-flex align-items-center gap-2">
                <Star :size="20" class="text-success" />
                <small class="text-muted">Đánh giá minh bạch 24h</small>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Tabs chi tiết mô tả sản phẩm & đánh giá -->
      <div v-if="sanPham" class="mt-5 pt-4 border-top">
        <ul class="nav nav-tabs mb-4" id="chiTietTab" role="tablist">
          <li class="nav-item" role="presentation">
            <button
              class="nav-link active fw-bold text-success"
              id="mota-tab"
              data-bs-toggle="tab"
              data-bs-target="#mota"
              type="button"
              role="tab"
            >
              Mô tả chi tiết & Nguồn gốc
            </button>
          </li>
        </ul>

        <div class="tab-content" id="chiTietTabContent">
          <div class="tab-pane fade show active" id="mota" role="tabpanel">
            <div class="card card-bo-goc p-4 border-0 bg-light">
              <h3 class="h5 fw-bold mb-3 text-success">Thông tin nguồn gốc & chất lượng</h3>
              <p style="white-space: pre-line; line-height: 1.8;">
                {{ sanPham.moTa || sanPham.moTaNgan || 'Sản phẩm được đóng gói tại Đà Lạt, tuân thủ nghiêm ngặt quy trình vệ sinh an toàn thực phẩm.' }}
              </p>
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

.tieu-de-san-pham {
  color: var(--mau-chu-chinh);
}

.huy-hieu-danh-muc {
  background-color: var(--mau-kem-sang);
  color: var(--mau-nau-tra);
  font-weight: 600;
  width: fit-content;
}

.active-bien-the {
  background-color: var(--mau-xanh-thong) !important;
  color: var(--mau-kem-sang) !important;
  border-color: var(--mau-xanh-thong) !important;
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

.nut-phu {
  background-color: var(--mau-kem-sang);
  border-color: var(--mau-vien);
  color: var(--mau-chu-chinh);
}

.nut-phu:hover {
  background-color: #ede7d8;
  color: var(--mau-chu-chinh);
}
</style>
