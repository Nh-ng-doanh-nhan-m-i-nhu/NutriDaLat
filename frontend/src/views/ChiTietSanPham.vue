<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import {
  ShoppingBag,
  Package,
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
import { tenDanhMucNgan } from '@/utils/danhMuc'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useGioHangStore } from '@/stores/gioHang'

import AnhBaoBi from '@/components/AnhBaoBi.vue'
import CauChuyenNguonGoc from '@/components/CauChuyenNguonGoc.vue'
import { anhSanPhamHienCo, anhTheoQuyCach, baoBiTheoNhom, laAnhMinhHoaAI } from '@/utils/baoBi'

const route = useRoute()
const router = useRouter()
const gioHangStore = useGioHangStore()

const sanPham = ref(null)
const bienTheDuocChon = ref(null)
const soLuong = ref(1)
const dangTai = ref(true)
const thongBaoLoi = ref('')
const thongBaoThemThanhCong = ref(false)
const anhDaChon = ref('')
const anhLoi = ref(new Set())
const baoBiNhom = computed(() => baoBiTheoNhom[sanPham.value?.danhMucSlug])
const anhBaoLoi = ref(false)
const anhQuyCach = computed(() => anhTheoQuyCach(sanPham.value?.slug, bienTheDuocChon.value?.sku))
const baoBiQuyCach = computed(() => anhQuyCach.value.find(anh => anh.laAnhDaiDien)?.srcTachNen)
const danhSachAnh = computed(() => {
  const thuVien = anhQuyCach.value.filter(anh => !anhLoi.value.has(anh.src))
  if (thuVien.length) return thuVien
  return (sanPham.value?.danhSachAnh ?? []).map((anh, i) => ({
    ...anh, src: anhSanPhamHienCo(anh.duongDanUrl ?? anh.objectKey), tenGoc: 'Ảnh ' + (i + 1),
  })).filter(anh => anh.src && !anhLoi.value.has(anh.src))
})
const anhDaiDien = computed(() => danhSachAnh.value.find(anh => anh.laAnhDaiDien) ?? danhSachAnh.value[0])
const anhChinh = computed(() =>
  danhSachAnh.value.find(anh => anh.src === anhDaChon.value)?.src ?? anhDaiDien.value?.src,
)

let lanTai = 0
async function taiChiTietSanPham(slug) {
  const lanNay = ++lanTai
  dangTai.value = true
  sanPham.value = null
  bienTheDuocChon.value = null
  soLuong.value = 1
  anhBaoLoi.value = false
  anhDaChon.value = ''
  anhLoi.value.clear()
  thongBaoLoi.value = ''
  try {
    const res = await goiApi(`/cong-khai/san-pham/${slug}`)
    if (lanNay === lanTai && res?.duLieu) {
      if (res.duLieu.slug !== slug) {
        await router.replace({
          name: 'chi-tiet-san-pham',
          params: { slug: res.duLieu.slug },
          query: route.query,
          hash: route.hash,
        })
        return
      }
      sanPham.value = res.duLieu
      if (sanPham.value.bienThes && sanPham.value.bienThes.length > 0) {
        // Mặc định chọn biến thể đầu tiên còn hàng hoặc biến thể 0
        const conHang = sanPham.value.bienThes.find((b) => b.conHang)
        bienTheDuocChon.value = conHang || sanPham.value.bienThes[0]
      }
    }
  } catch (err) {
    if (lanNay === lanTai) thongBaoLoi.value = err.message || 'Không tìm thấy sản phẩm yêu cầu'
  } finally {
    if (lanNay === lanTai) dangTai.value = false
  }
}

function chonBienThe(bt) {
  bienTheDuocChon.value = bt
  anhDaChon.value = ''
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
  if (!bienTheDuocChon.value?.conHang) return
  gioHangStore.themBienThe({
    bienTheId: bienTheDuocChon.value.id,
    sanPhamId: sanPham.value.id,
    tenSanPham: sanPham.value.ten,
    tenBienThe: bienTheDuocChon.value.tenBienThe,
    sku: bienTheDuocChon.value.sku,
    quyCach: bienTheDuocChon.value.quyCach,
    donGiaTamTinh: bienTheDuocChon.value.giaBan,
    soLuong: soLuong.value,
    anhDaiDien: anhDaiDien.value?.srcNho ?? anhDaiDien.value?.src ?? '',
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

watch(() => route.params.slug, slug => { if (slug) taiChiTietSanPham(slug) }, { immediate: true })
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
      <div v-if="dangTai" class="text-center py-5 dang-tai-san-pham">
        <div class="spinner-border text-success" role="status">
          <span class="visually-hidden">Đang tải...</span>
        </div>
      </div>

      <!-- Lỗi không tìm thấy -->
      <div v-else-if="thongBaoLoi" class="alert alert-warning d-flex flex-wrap align-items-center gap-2" role="alert">
        <AlertCircle :size="20" aria-hidden="true" />
        <div>{{ thongBaoLoi }}</div>
        <button type="button" class="btn nut-phu btn-sm" @click="taiChiTietSanPham(route.params.slug)">Thử lại</button>
      </div>

      <!-- Nội dung chi tiết sản phẩm -->
      <div v-else-if="sanPham" class="row g-4 g-lg-5">
        <!-- Cột ảnh sản phẩm -->
        <div class="col-12 col-md-6">
          <AnhBaoBi v-if="!anhChinh && baoBiNhom && !anhBaoLoi" :src="baoBiNhom.src"
            :ten="'Bao bì NutriDaLat đại diện cho nhóm ' + baoBiNhom.ten" @loi="anhBaoLoi = true" />
          <figure v-else class="anh-chi-tiet mb-3">
            <img v-if="anhChinh" :key="anhChinh" :src="anhChinh" :alt="sanPham.ten" width="1600" height="1600"
              @error="anhLoi.add($event.currentTarget.getAttribute('src'))" />
            <div v-else class="anh-du-phong d-grid text-center gap-2 text-muted"><Package :size="42" class="mx-auto" aria-hidden="true" /><span class="small">Minh họa · Chưa có ảnh sản phẩm thật</span></div>
          </figure>
          <p v-if="anhChinh && laAnhMinhHoaAI(anhChinh)" class="ghi-chu-anh-ai">Ảnh minh họa AI, bao bì trong ảnh chỉ mang tính minh họa.</p>

          <div
            v-if="danhSachAnh.length > 1"
            class="d-flex gap-2 overflow-auto"
            role="group"
            aria-label="Góc ảnh sản phẩm"
          >
            <button
              v-for="anh in danhSachAnh"
              :key="anh.id ?? anh.src"
              type="button"
              class="btn p-0 border card-bo-goc overflow-hidden"
              :class="{ 'border-success border-2': anhChinh === anh.src }"
              style="width: 70px; height: 70px;"
              :aria-label="anh.tenGoc"
              :aria-pressed="anhChinh === anh.src"
              @click="anhDaChon = anh.src"
            >
              <img :src="anh.srcNho || anh.src" class="w-100 h-100 object-fit-cover" alt="" />
            </button>
          </div>
        </div>

        <!-- Cột thông tin & đặt hàng -->
        <div class="col-12 col-md-6">
          <span class="badge huy-hieu-danh-muc px-3 py-2 text-uppercase mb-2">
            {{ tenDanhMucNgan(sanPham.danhMucSlug, sanPham.danhMucTen) || 'Đặc sản Đà Lạt' }}
          </span>

          <h1 class="tieu-de-cua-hang mb-3">{{ sanPham.ten }}</h1>

          <!-- Giá niêm yết theo biến thể -->
          <div class="gia-chi-tiet p-3 card-bo-goc mb-4">
            <span class="text-muted small d-block">Giá sản phẩm</span>
            <div class="d-flex align-items-baseline gap-2">
              <span class="h2 fw-bold text-success mb-0">
                {{ dinhDangTienVnd(bienTheDuocChon?.giaBan || sanPham.giaTu) }}
              </span>
              <span class="small text-muted">/ {{ bienTheDuocChon?.quyCach || 'Gói/Hộp' }}</span>
            </div>
          </div>

          <RouterLink v-if="sanPham.danhMucSlug" :to="{ name: 'san-pham', query: { danhMuc: sanPham.danhMucSlug } }" class="ve-danh-muc">Xem thêm trong danh mục {{ tenDanhMucNgan(sanPham.danhMucSlug, sanPham.danhMucTen) }}</RouterLink>

          <!-- Mô tả ngắn -->
          <p class="text-muted mb-4">{{ sanPham.moTaNgan }}</p>

          <!-- Chọn biến thể (SKU, quy cách) -->
          <div class="mb-4">
            <label class="form-label fw-bold small text-uppercase text-muted">
              Chọn quy cách
            </label>
            <div class="danh-sach-bien-the" role="group" aria-label="Phân loại sản phẩm">
              <button
                v-for="bt in sanPham.bienThes"
                :key="bt.id"
                type="button"
                class="btn nut-bien-the py-2 px-3 text-start"
                :aria-pressed="bienTheDuocChon?.id === bt.id"
                :class="{
                  'active-bien-the': bienTheDuocChon?.id === bt.id,
                  'opacity-50': !bt.conHang,
                }"
                @click="chonBienThe(bt)"
              >
                <div class="fw-bold">{{ bt.tenBienThe }}</div>
                <small class="d-block text-muted">
                  {{ bt.quyCach }} — {{ dinhDangTienVnd(bt.giaBan) }}
                </small>
                <!-- Trạng thái còn hàng BR-011: Không lộ số tồn kho -->
                <small
                  class="badge mt-1"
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
                <button class="btn btn-outline-secondary" type="button" aria-label="Giảm số lượng" @click="giamSoLuong">
                  <Minus :size="16" />
                </button>
                <input
                  v-model.number="soLuong"
                  aria-label="Số lượng đặt"
                  type="text"
                  class="form-control text-center fw-bold"
                  readonly
                />
                <button class="btn btn-outline-secondary" type="button" aria-label="Tăng số lượng" @click="tangSoLuong">
                  <Plus :size="16" />
                </button>
              </div>
              <span class="text-muted small">
                Tạm tính: <strong>{{ dinhDangTienVnd((bienTheDuocChon?.giaBan || 0) * soLuong) }}</strong>
              </span>
            </div>
          </div>

          <!-- Nút hành động Mua & Thêm giỏ -->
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
              class="btn nut-chinh flex-grow-1 py-3 px-4 d-inline-flex align-items-center justify-content-center gap-2 fw-bold"
              :disabled="!bienTheDuocChon?.conHang"
              @click="muaNgay"
            >
              <span>Mua ngay</span>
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
                {{ sanPham.moTa || sanPham.moTaNgan || 'Thông tin nguồn gốc đang được cập nhật.' }}
              </p>
            </div>
          </div>
        </div>
      </div>
      <CauChuyenNguonGoc v-if="baoBiNhom" :nhom="sanPham.danhMucSlug" :anh="baoBiQuyCach" />
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.huy-hieu-danh-muc {
  background-color: var(--mau-kem-sang);
  color: var(--mau-nau-tra);
  font-weight: 600;
  width: fit-content;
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

.anh-chi-tiet { aspect-ratio: 1.2; display: grid; place-items: center; overflow: hidden; border: 1px solid var(--vien-cua-hang); border-radius: 18px; background: var(--nen-phu); color: var(--chu-phu-cua-hang); }
.anh-chi-tiet img { width: 100%; height: 100%; min-height: 0; object-fit: contain; }
.ghi-chu-anh-ai { margin: -.4rem 0 .75rem; font-size: .76rem; color: var(--chu-phu-cua-hang); }
.gia-chi-tiet { background: var(--nen-phu); }
.danh-sach-bien-the { display: flex; flex-wrap: wrap; gap: .6rem; }
.nut-bien-the { border: 1px solid var(--vien-cua-hang); border-radius: 9px; background: var(--nen-the); color: var(--chu-cua-hang); }
.nut-bien-the:hover, .nut-bien-the.active-bien-the { border-color: #55715c; background: #e5ecdf; color: var(--chu-cua-hang); box-shadow: none; }
.ve-danh-muc { display: inline-block; margin: 0 0 .9rem; color: var(--nhan-cua-hang); font-size: .83rem; text-underline-offset: .2em; }
@media (max-width: 575px) {
  .chi-tiet-san-pham .tieu-de-cua-hang { font-size: clamp(1.65rem, 7vw, 2rem); }
  .chi-tiet-san-pham .anh-chi-tiet { max-height: 285px; }
  .chi-tiet-san-pham .anh-chi-tiet:has(.anh-du-phong) { aspect-ratio: 2 / 1; }
}

.dang-tai-san-pham { min-height: calc(100svh - 80px); }
.danh-sach-bien-the { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 9rem), 1fr)); align-items: stretch; }
.nut-bien-the { display: grid; gap: .18rem; justify-items: start; align-content: start; min-height: 82px; }
.nut-bien-the.active-bien-the { box-shadow: inset 0 0 0 1px var(--nhan-cua-hang); }
.nut-bien-the:focus-visible { outline: 3px solid var(--nhan-cua-hang); outline-offset: 2px; }
</style>
