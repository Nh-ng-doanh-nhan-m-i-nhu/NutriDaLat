<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import {
  ArrowLeft,
  CheckCircle2,
  Minus,
  Plus,
  ShoppingBag,
  Truck,
  Sparkles,
  MapPin,
  Mountain,
  Clock,
  Award,
  ChevronDown,
  ChevronUp
} from 'lucide-vue-next'
import { laySanPhamTheoSlug, layDanhMucTheoMa, danhSachSanPham } from '../data/duLieuMau.js'
import { dinhDangTien } from '../utils/dinhDang.js'
import { useGioHangStore } from '../stores/gioHang.js'
import MinhHoaSanPham from '../components/MinhHoaSanPham.vue'
import TheSanPham from '../components/TheSanPham.vue'

const route = useRoute()
const gioHangStore = useGioHangStore()

const sanPham = computed(() => laySanPhamTheoSlug(route.params.slug))
const bienTheId = ref(sanPham.value?.bienThe[0]?.id || 0)
const soLuong = ref(1)
const daThem = ref(false)

// Accordion states
const accordionMo = ref({
  nguonGoc: true,
  thuongThuc: true,
  giaoHang: false
})

function toggleAccordion(key) {
  accordionMo.value[key] = !accordionMo.value[key]
}

watch(sanPham, sp => {
  bienTheId.value = sp?.bienThe[0]?.id || 0
  soLuong.value = 1
  daThem.value = false
})

const bienTheDangChon = computed(() =>
  sanPham.value?.bienThe.find(item => item.id === bienTheId.value)
)

const danhMuc = computed(() => layDanhMucTheoMa(sanPham.value?.danhMuc))

const sanPhamCungLoai = computed(() => {
  if (!sanPham.value) return []
  return danhSachSanPham
    .filter(sp => sp.danhMuc === sanPham.value.danhMuc && sp.id !== sanPham.value.id)
    .slice(0, 3)
})

function themGio() {
  if (gioHangStore.themVaoGio(bienTheId.value, soLuong.value)) {
    daThem.value = true
  }
}
</script>

<template>
  <div v-if="sanPham" class="container section-space">
    <!-- Breadcrumbs điều hướng -->
    <nav class="breadcrumbs" aria-label="Đường dẫn điều hướng">
      <RouterLink to="/">Trang chủ</RouterLink>
      <span>/</span>
      <RouterLink to="/san-pham">Sản phẩm</RouterLink>
      <span>/</span>
      <RouterLink :to="{ path: '/san-pham', query: { danhMuc: sanPham.danhMuc } }">
        {{ danhMuc?.ten }}
      </RouterLink>
      <span>/</span>
      <span class="current">{{ sanPham.ten }}</span>
    </nav>

    <!-- Chi tiết sản phẩm 2 cột -->
    <div class="detail-grid">
      <!-- Cột trái: Gallery minh họa bao bì vector nghệ thuật lớn -->
      <div class="detail-gallery">
        <MinhHoaSanPham :san-pham="sanPham" lon />
      </div>

      <!-- Cột phải: Thông tin sản phẩm, Terroir, Giá & Đặt mua -->
      <div class="detail-info">
        <div class="d-flex align-items-center gap-2 mb-2">
          <span class="eyebrow eyebrow-pine">{{ danhMuc?.ten }}</span>
          <span v-if="sanPham.huyHieu" class="badge bg-light text-success border">
            ✦ {{ sanPham.huyHieu }}
          </span>
        </div>

        <h1>{{ sanPham.ten }}</h1>
        <p class="detail-lead">{{ sanPham.moTa }}</p>

        <!-- Tasting Notes Tags -->
        <div v-if="sanPham.huongVi && sanPham.huongVi.length" class="d-flex flex-wrap gap-2 mb-3">
          <span
            v-for="(vi, idx) in sanPham.huongVi"
            :key="idx"
            class="note-chip"
            style="font-size: 11px; padding: 4px 10px;"
          >
            ✦ {{ vi }}
          </span>
        </div>

        <!-- Khung giá sản phẩm -->
        <div class="detail-price-box">
          <div class="detail-price">
            {{ bienTheDangChon ? dinhDangTien(bienTheDangChon.gia) : '—' }}
          </div>
          <div class="detail-price-sub">
            Đã bao gồm thuế giá trị gia tăng · Giá minh họa giao diện
          </div>
        </div>

        <!-- Thông số thổ nhưỡng & Quy trình (Terroir specs) -->
        <div class="detail-terroir-grid">
          <div class="terroir-item">
            <div class="terroir-icon"><MapPin :size="16" /></div>
            <div>
              <small>Xuất xứ vùng trồng</small>
              <strong>{{ sanPham.xuatXu || 'Đà Lạt, Lâm Đồng' }}</strong>
            </div>
          </div>

          <div class="terroir-item">
            <div class="terroir-icon"><Mountain :size="16" /></div>
            <div>
              <small>Độ cao thổ nhưỡng</small>
              <strong>{{ sanPham.doCao || '1.500m' }}</strong>
            </div>
          </div>

          <div class="terroir-item">
            <div class="terroir-icon"><Award :size="16" /></div>
            <div>
              <small>Quy trình chế biến</small>
              <strong>{{ sanPham.quyTrinh || 'Ủ mộc truyền thống' }}</strong>
            </div>
          </div>

          <div class="terroir-item">
            <div class="terroir-icon"><Clock :size="16" /></div>
            <div>
              <small>Hạn sử dụng</small>
              <strong>{{ sanPham.hanSuDung || '12 tháng' }}</strong>
            </div>
          </div>
        </div>

        <hr />

        <!-- Lựa chọn quy cách đóng gói (Biến thể) -->
        <fieldset class="variants">
          <legend>
            <span>Quy cách đóng gói:</span>
            <strong v-if="bienTheDangChon" class="text-success ms-1">{{ bienTheDangChon.ten }}</strong>
          </legend>
          <div class="variant-options">
            <label
              v-for="bt in sanPham.bienThe"
              :key="bt.id"
              :class="{ active: bienTheId === bt.id }"
            >
              <input
                v-model="bienTheId"
                type="radio"
                name="bien-the"
                :value="bt.id"
              />
              <strong>{{ bt.ten }}</strong>
              <small>{{ dinhDangTien(bt.gia) }}</small>
            </label>
          </div>
        </fieldset>

        <!-- Bộ chọn số lượng & Nút Thêm vào giỏ -->
        <div class="detail-actions">
          <div class="quantity">
            <button
              type="button"
              :disabled="soLuong <= 1"
              aria-label="Giảm số lượng"
              @click="soLuong--"
            >
              <Minus :size="16" />
            </button>
            <output>{{ soLuong }}</output>
            <button
              type="button"
              :disabled="soLuong >= 20"
              aria-label="Tăng số lượng"
              @click="soLuong++"
            >
              <Plus :size="16" />
            </button>
          </div>

          <button type="button" class="btn btn-brand" @click="themGio">
            <ShoppingBag :size="18" /> Thêm vào giỏ hàng
          </button>
        </div>

        <!-- Thông báo đã thêm vào giỏ -->
        <p v-if="daThem" class="added-msg" role="status">
          <CheckCircle2 :size="18" />
          <span>Đã thêm <strong>{{ soLuong }}</strong> sản phẩm vào giỏ hàng.</span>
          <RouterLink to="/gio-hang">Xem giỏ hàng →</RouterLink>
        </p>

        <!-- Lưu ý vận chuyển & COD -->
        <div class="detail-footnote">
          <Truck :size="18" />
          <div>
            <strong>Giao hàng COD an tâm:</strong> Phí vận chuyển và thời gian giao hàng dự kiến sẽ được tính toán tự động qua Quote Token khi kết nối Backend API.
          </div>
        </div>
      </div>
    </div>

    <!-- Khối Accordion Câu chuyện & Hướng dẫn sử dụng -->
    <section class="detail-accordion">
      <!-- 1. Về nông sản & Nguồn gốc -->
      <div class="accordion-item">
        <button
          type="button"
          class="accordion-header"
          @click="toggleAccordion('nguonGoc')"
        >
          <span>1. Nguồn gốc thổ nhưỡng & Quy trình sản xuất</span>
          <ChevronUp v-if="accordionMo.nguonGoc" :size="18" />
          <ChevronDown v-else :size="18" />
        </button>
        <div v-show="accordionMo.nguonGoc" class="accordion-content">
          <p>
            {{ sanPham.moTa }} Sản phẩm được thu hái thủ công từ vùng trồng {{ sanPham.xuatXu || 'Đà Lạt' }} 
            ở độ cao {{ sanPham.doCao || '1.500m' }}, nơi có biên độ nhiệt ngày đêm lý tưởng giúp tích tụ lượng đường và hương thơm tự nhiên đặc trưng.
          </p>
          <p v-if="sanPham.thanhPhan">
            <strong>Thành phần:</strong> {{ sanPham.thanhPhan }}
          </p>
          <p v-if="sanPham.quyTrinh">
            <strong>Quy trình chế biến:</strong> {{ sanPham.quyTrinh }}
          </p>
        </div>
      </div>

      <!-- 2. Hướng dẫn thưởng thức / Pha chế -->
      <div v-if="sanPham.huongDan" class="accordion-item">
        <button
          type="button"
          class="accordion-header"
          @click="toggleAccordion('thuongThuc')"
        >
          <span>2. Hướng dẫn thưởng thức & Bảo quản</span>
          <ChevronUp v-if="accordionMo.thuongThuc" :size="18" />
          <ChevronDown v-else :size="18" />
        </button>
        <div v-show="accordionMo.thuongThuc" class="accordion-content">
          <p>{{ sanPham.huongDan }}</p>
          <p><strong>Bảo quản:</strong> Nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp. Đóng kín bao bì sau mỗi lần sử dụng.</p>
        </div>
      </div>

      <!-- 3. Chính sách COD không cần tài khoản -->
      <div class="accordion-item">
        <button
          type="button"
          class="accordion-header"
          @click="toggleAccordion('giaoHang')"
        >
          <span>3. Đặt hàng COD & Bảo mật thông tin</span>
          <ChevronUp v-if="accordionMo.giaoHang" :size="18" />
          <ChevronDown v-else :size="18" />
        </button>
        <div v-show="accordionMo.giaoHang" class="accordion-content">
          <p>
            NutriDaLat hỗ trợ khách vãng lai đặt hàng giao tận tay thanh toán khi nhận hàng (COD) mà không cần đăng ký tài khoản. 
            Mọi đơn hàng được bảo vệ bằng cơ chế Quote Token 15 phút chống trượt giá và mã xác minh kiện hàng thực tế (DVC) 
            nhằm đảm bảo quyền riêng tư của quý khách.
          </p>
        </div>
      </div>
    </section>

    <!-- Sản phẩm cùng danh mục -->
    <section v-if="sanPhamCungLoai.length" class="mt-5 pt-4">
      <div class="section-head mb-4">
        <div>
          <span class="eyebrow">CÙNG BỘ SƯU TẬP</span>
          <h2>Có thể bạn cũng thích</h2>
        </div>
      </div>
      <div class="product-grid" style="grid-template-columns: repeat(3, minmax(0, 1fr));">
        <TheSanPham
          v-for="spLienQuan in sanPhamCungLoai"
          :key="spLienQuan.id"
          :san-pham="spLienQuan"
        />
      </div>
    </section>
  </div>

  <!-- Trường hợp không tìm thấy sản phẩm -->
  <div v-else class="container empty-state section-space">
    <h1>Không tìm thấy đặc sản yêu cầu</h1>
    <p>Sản phẩm bạn đang tìm kiếm có thể đã được thay đổi hoặc tạm ngưng cung cấp.</p>
    <RouterLink class="btn btn-brand" to="/san-pham">
      <ArrowLeft :size="18" /> Xem bộ sưu tập đặc sản
    </RouterLink>
  </div>
</template>
