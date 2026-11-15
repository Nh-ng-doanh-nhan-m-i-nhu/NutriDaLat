<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, SlidersHorizontal, X, Sparkles, Filter } from 'lucide-vue-next'
import { danhSachDanhMuc, danhSachSanPham } from '../data/duLieuMau.js'
import { boDauTiengViet } from '../utils/dinhDang.js'
import TheSanPham from '../components/TheSanPham.vue'

const route = useRoute()
const router = useRouter()

const tuKhoa = ref(typeof route.query.tim === 'string' ? route.query.tim : '')
const danhMucDangChon = ref(typeof route.query.danhMuc === 'string' ? route.query.danhMuc : '')
const sapXep = ref('mac-dinh')
const trang = ref(1)
const moiTrang = 9

watch(
  () => route.query,
  q => {
    tuKhoa.value = typeof q.tim === 'string' ? q.tim : ''
    danhMucDangChon.value = typeof q.danhMuc === 'string' ? q.danhMuc : ''
    trang.value = 1
  }
)

const danhSachLoc = computed(() => {
  const tu = boDauTiengViet(tuKhoa.value)
  const kq = danhSachSanPham.filter(sp => {
    const khopDanhMuc = !danhMucDangChon.value || sp.danhMuc === danhMucDangChon.value
    const noiDung = sp.ten + ' ' + sp.moTa + ' ' + (sp.xuatXu || '') + ' ' + (danhSachDanhMuc.find(dm => dm.ma === sp.danhMuc)?.ten || '')
    const khopTuKhoa = !tu || boDauTiengViet(noiDung).includes(tu)
    return khopDanhMuc && khopTuKhoa
  })

  if (sapXep.value === 'gia-tang') {
    return [...kq].sort((a, b) => a.bienThe[0].gia - b.bienThe[0].gia)
  }
  if (sapXep.value === 'gia-giam') {
    return [...kq].sort((a, b) => b.bienThe[0].gia - a.bienThe[0].gia)
  }
  if (sapXep.value === 'ten') {
    return [...kq].sort((a, b) => a.ten.localeCompare(b.ten, 'vi'))
  }
  return kq
})

const tongTrang = computed(() => Math.max(1, Math.ceil(danhSachLoc.value.length / moiTrang)))
const hienThi = computed(() =>
  danhSachLoc.value.slice((trang.value - 1) * moiTrang, trang.value * moiTrang)
)

const tenDanhMucHienTai = computed(() => {
  return danhSachDanhMuc.find(dm => dm.ma === danhMucDangChon.value)?.ten || 'Tất cả đặc sản'
})

function apDung() {
  trang.value = 1
  router.replace({
    path: '/san-pham',
    query: {
      ...(tuKhoa.value.trim() ? { tim: tuKhoa.value.trim() } : {}),
      ...(danhMucDangChon.value ? { danhMuc: danhMucDangChon.value } : {})
    }
  })
}

function chonDanhMucNhanh(ma) {
  danhMucDangChon.value = ma
  apDung()
}

function xoaLoc() {
  tuKhoa.value = ''
  danhMucDangChon.value = ''
  sapXep.value = 'mac-dinh'
  apDung()
}
</script>

<template>
  <!-- Page Intro Banner -->
  <section class="page-intro">
    <div class="container">
      <span class="eyebrow">
        <Sparkles :size="13" />
        BỘ SƯU TẬP CAO NGUYÊN
      </span>
      <h1>Đặc sản tinh tuyển Đà Lạt</h1>
      <p>Năm nhóm thức quà chắt chiu từ sương sớm và thổ nhưỡng trù phú Cầu Đất, Lạc Dương.</p>
    </div>
  </section>

  <div class="container section-space catalog">
    <!-- Cột Bộ lọc bên trái -->
    <aside class="filter-panel">
      <h2>
        <SlidersHorizontal :size="18" />
        Bộ lọc đặc sản
      </h2>

      <form @submit.prevent="apDung">
        <!-- Tìm kiếm từ khóa -->
        <div class="filter-group">
          <label for="tim-danh-sach">Tìm theo tên hoặc xuất xứ</label>
          <div class="filter-search">
            <Search :size="16" />
            <input
              id="tim-danh-sach"
              v-model="tuKhoa"
              type="search"
              placeholder="Trà Oolong, Cầu Đất..."
            />
          </div>
        </div>

        <!-- Chọn danh mục -->
        <div class="filter-group">
          <label for="chon-danh-muc">Nhóm đặc sản</label>
          <select
            id="chon-danh-muc"
            v-model="danhMucDangChon"
            class="form-select"
            @change="apDung"
          >
            <option value="">Tất cả danh mục (5 nhóm)</option>
            <option
              v-for="dm in danhSachDanhMuc"
              :key="dm.ma"
              :value="dm.ma"
            >
              {{ dm.ten }}
            </option>
          </select>
        </div>

        <!-- Nút thao tác lọc -->
        <button type="submit" class="btn btn-brand w-100">
          Áp dụng bộ lọc
        </button>

        <button
          v-if="tuKhoa || danhMucDangChon || sapXep !== 'mac-dinh'"
          type="button"
          class="clear-filter"
          @click="xoaLoc"
        >
          <X :size="15" /> Xóa tất cả bộ lọc
        </button>
      </form>

      <div class="mt-4 pt-3 border-top">
        <p class="demo-note">
          * Dữ liệu giá và tồn kho hiển thị mẫu. Khi tích hợp API Backend, tồn kho thực tế và mã giảm giá sẽ được đồng bộ trực tiếp.
        </p>
      </div>
    </aside>

    <!-- Cột Danh sách sản phẩm bên phải -->
    <div>
      <div class="results-head">
        <div>
          <span>Đang xem: <strong>{{ tenDanhMucHienTai }}</strong></span>
          <span class="ms-2 badge bg-light text-dark border">
            {{ danhSachLoc.length }} sản phẩm
          </span>
        </div>

        <label>
          Sắp xếp:
          <select v-model="sapXep" class="form-select" @change="trang = 1">
            <option value="mac-dinh">Thứ tự mặc định</option>
            <option value="gia-tang">Giá tăng dần</option>
            <option value="gia-giam">Giá giảm dần</option>
            <option value="ten">Tên A → Z</option>
          </select>
        </label>
      </div>

      <!-- Danh mục quick pills -->
      <div class="d-flex flex-wrap gap-2 mb-4">
        <button
          type="button"
          class="btn btn-sm"
          :class="danhMucDangChon === '' ? 'btn-brand' : 'btn-cream'"
          @click="chonDanhMucNhanh('')"
        >
          Tất cả
        </button>
        <button
          v-for="dm in danhSachDanhMuc"
          :key="dm.ma"
          type="button"
          class="btn btn-sm"
          :class="danhMucDangChon === dm.ma ? 'btn-brand' : 'btn-cream'"
          @click="chonDanhMucNhanh(dm.ma)"
        >
          {{ dm.ten }}
        </button>
      </div>

      <!-- Lưới sản phẩm -->
      <div v-if="hienThi.length" class="product-grid results-grid">
        <TheSanPham
          v-for="sp in hienThi"
          :key="sp.id"
          :san-pham="sp"
        />
      </div>

      <!-- Trạng thái trống -->
      <div v-else class="empty-state">
        <Search :size="48" />
        <h2>Không tìm thấy đặc sản phù hợp</h2>
        <p>Không có sản phẩm nào khớp với tiêu chí tìm kiếm hiện tại. Hãy thử từ khóa khác hoặc xóa bộ lọc.</p>
        <button type="button" class="btn btn-brand" @click="xoaLoc">
          Xóa toàn bộ bộ lọc
        </button>
      </div>

      <!-- Phân trang -->
      <nav v-if="tongTrang > 1" class="pages" aria-label="Phân trang sản phẩm">
        <button
          v-for="so in tongTrang"
          :key="so"
          type="button"
          :aria-current="so === trang ? 'page' : undefined"
          :class="{ active: so === trang }"
          @click="trang = so"
        >
          {{ so }}
        </button>
      </nav>
    </div>
  </div>
</template>
