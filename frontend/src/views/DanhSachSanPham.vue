<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { Search, Filter, ShoppingBag, ArrowUpDown, AlertCircle, CheckCircle2 } from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useGioHangStore } from '@/stores/gioHang'

const route = useRoute()
const router = useRouter()
const gioHangStore = useGioHangStore()

const danhSachDanhMuc = ref([])
const danhSachSanPham = ref([])
const dangTai = ref(false)
const thongBaoLoi = ref('')

const tuKhoa = ref(route.query.timKiem || '')
const danhMucDuocChon = ref(route.query.danhMuc || '')
const sapXep = ref(route.query.sapXep || 'mac-dinh')

async function taiDanhMuc() {
  try {
    const res = await goiApi('/cong-khai/san-pham/danh-muc')
    danhSachDanhMuc.value = res?.duLieu || []
  } catch (err) {
    console.error('Lỗi tải danh mục:', err)
  }
}

async function taiDanhSachSanPham() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const params = new URLSearchParams()
    if (danhMucDuocChon.value) params.append('danhMucSlug', danhMucDuocChon.value)
    if (tuKhoa.value) params.append('tuKhoa', tuKhoa.value)

    const queryStr = params.toString() ? `?${params.toString()}` : ''
    const res = await goiApi(`/cong-khai/san-pham${queryStr}`)
    danhSachSanPham.value = res?.duLieu?.content || res?.duLieu || []
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách sản phẩm'
  } finally {
    dangTai.value = false
  }
}

const sanPhamHienThi = computed(() => {
  let list = [...danhSachSanPham.value]
  if (sapXep.value === 'gia-tang') {
    list.sort((a, b) => Number(a.giaThapNhat || a.giaTu || 0) - Number(b.giaThapNhat || b.giaTu || 0))
  } else if (sapXep.value === 'gia-giam') {
    list.sort((a, b) => Number(b.giaThapNhat || b.giaTu || 0) - Number(a.giaThapNhat || a.giaTu || 0))
  } else if (sapXep.value === 'ten-az') {
    list.sort((a, b) => a.ten.localeCompare(b.ten))
  }
  return list
})

function chonDanhMuc(slug) {
  danhMucDuocChon.value = slug
  capNhatUrl()
  taiDanhSachSanPham()
}

function xuLyTimKiem() {
  capNhatUrl()
  taiDanhSachSanPham()
}

function capNhatUrl() {
  const query = {}
  if (danhMucDuocChon.value) query.danhMuc = danhMucDuocChon.value
  if (tuKhoa.value) query.timKiem = tuKhoa.value
  if (sapXep.value !== 'mac-dinh') query.sapXep = sapXep.value
  router.replace({ query })
}

const thongBaoThem = ref(null)

async function themNhanhVaoGio(sp) {
  try {
    const res = await goiApi(`/cong-khai/san-pham/${sp.slug}`)
    const chiTiet = res?.duLieu
    const bienThe = chiTiet?.bienThes?.[0] || chiTiet?.danhSachBienThe?.[0]
    if (bienThe) {
      gioHangStore.themBienThe({
        bienTheId: bienThe.id,
        sanPhamId: chiTiet.id,
        tenSanPham: chiTiet.ten,
        tenBienThe: bienThe.tenBienThe,
        sku: bienThe.sku,
        quyCach: bienThe.quyCach || 'Quy cách chuẩn',
        donGiaTamTinh: Number(bienThe.giaBan),
        anhUrl: sp.anhDaiDien || chiTiet.danhSachAnh?.[0]?.duongDanUrl || chiTiet.danhSachAnh?.[0]?.objectKey || '',
        soLuong: 1,
      })
      thongBaoThem.value = `Đã thêm "${chiTiet.ten} (${bienThe.tenBienThe})" vào giỏ hàng!`
      setTimeout(() => {
        thongBaoThem.value = null
      }, 3000)
    }
  } catch (err) {
    console.warn('Lỗi thêm nhanh vào giỏ:', err)
  }
}

onMounted(async () => {
  await taiDanhMuc()
  await taiDanhSachSanPham()
})
</script>

<template>
  <main class="danh-sach-san-pham py-5">
    <div class="container">
      <!-- Toast thông báo thêm giỏ hàng -->
      <Transition name="fade">
        <div v-if="thongBaoThem" class="thong-bao-noi-gio-hang shadow-lg position-fixed bottom-0 start-50 translate-middle-x mb-4 z-3 p-3 bg-white rounded-4 border d-flex align-items-center gap-3" style="max-width: 480px;">
          <CheckCircle2 :size="20" class="text-success flex-shrink-0" />
          <span class="small fw-medium text-dark">{{ thongBaoThem }}</span>
          <RouterLink to="/gio-hang" class="btn btn-sm nut-chinh btn-shine text-nowrap ms-auto">
            Xem giỏ
          </RouterLink>
        </div>
      </Transition>

      <!-- Tiêu đề trang phong cách Lora Serif -->
      <div class="text-center mb-5">
        <span class="badge-dac-san mb-2">
          ĐẶC SẢN NGUYÊN BẢN ĐÀ LẠT
        </span>
        <h1 class="tieu-de-serif h2 fw-bold mb-2">Đặc Sản Cao Nguyên NutriDaLat</h1>
        <p class="text-muted mx-auto font-serif fst-italic" style="max-width: 650px;">
          "Cao nguyên trong từng món quà" — Đóng gói sạch, chuẩn OCOP & VSATTP, giao COD toàn quốc đồng kiểm tận tay.
        </p>
      </div>

      <!-- Thanh công cụ tìm kiếm và lọc -->
      <div class="card card-bo-goc p-3 mb-4 shadow-sm border-0">
        <div class="row g-3 align-items-center">
          <div class="col-12 col-md-5">
            <div class="input-group">
              <span class="input-group-text bg-white border-end-0 text-muted">
                <Search :size="18" />
              </span>
              <input
                v-model="tuKhoa"
                type="text"
                class="form-control border-start-0 ps-0"
                placeholder="Tìm tên sản phẩm, atiso, cà phê, matcha..."
                @keyup.enter="xuLyTimKiem"
              />
              <button class="btn nut-chinh px-3" type="button" @click="xuLyTimKiem">
                Tìm
              </button>
            </div>
          </div>

          <div class="col-12 col-md-7 d-flex align-items-center justify-content-md-end gap-2 flex-wrap">
            <div class="d-flex align-items-center gap-1 text-muted small me-2">
              <ArrowUpDown :size="16" />
              <span>Sắp xếp:</span>
            </div>
            <select v-model="sapXep" class="form-select form-select-sm w-auto" @change="capNhatUrl">
              <option value="mac-dinh">Thứ tự mặc định</option>
              <option value="gia-tang">Giá: Thấp đến cao</option>
              <option value="gia-giam">Giá: Cao đến thấp</option>
              <option value="ten-az">Tên: A - Z</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Tabs 5 nhóm danh mục sản phẩm chính -->
      <div class="d-flex align-items-center gap-2 overflow-auto pb-3 mb-4 thanh-cuon-ngang">
        <button
          type="button"
          class="btn btn-sm px-3 py-2 rounded-pill text-nowrap"
          :class="!danhMucDuocChon ? 'nut-chinh' : 'nut-phu'"
          @click="chonDanhMuc('')"
        >
          Tất cả sản phẩm
        </button>
        <button
          v-for="dm in danhSachDanhMuc"
          :key="dm.id"
          type="button"
          class="btn btn-sm px-3 py-2 rounded-pill text-nowrap"
          :class="danhMucDuocChon === dm.slug ? 'nut-chinh' : 'nut-phu'"
          @click="chonDanhMuc(dm.slug)"
        >
          {{ dm.ten }}
        </button>
      </div>

      <!-- Trạng thái tải dữ liệu -->
      <div v-if="dangTai" class="text-center py-5">
        <div class="spinner-border text-success" role="status">
          <span class="visually-hidden">Đang tải...</span>
        </div>
        <p class="text-muted mt-2">Đang tải danh sách đặc sản...</p>
      </div>

      <!-- Thông báo lỗi nếu có -->
      <div v-else-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2" role="alert">
        <AlertCircle :size="20" />
        <div>{{ thongBaoLoi }}</div>
      </div>

      <!-- Danh sách sản phẩm rỗng -->
      <div v-else-if="sanPhamHienThi.length === 0" class="text-center py-5 card border-0 bg-light">
        <div class="py-4">
          <ShoppingBag :size="48" class="text-muted mb-3" />
          <h4 class="h5 text-muted">Không tìm thấy sản phẩm nào</h4>
          <p class="text-muted small">Hãy thử tìm với từ khóa khác hoặc chuyển sang danh mục khác.</p>
          <button class="btn nut-phu btn-sm mt-2" @click="danhMucDuocChon = ''; tuKhoa = ''; taiDanhSachSanPham()">
            Xem tất cả sản phẩm
          </button>
        </div>
      </div>

      <!-- Grid danh sách sản phẩm chuẩn cao cấp -->
      <div v-else class="row g-4">
        <div
          v-for="sp in sanPhamHienThi"
          :key="sp.id"
          class="col-12 col-sm-6 col-lg-4 col-xl-3"
        >
          <div class="the-san-pham-pro shadow-sm">
            <div class="khung-anh-san-pham position-relative">
              <img
                :src="sp.anhDaiDien || sp.danhSachAnh?.[0]?.duongDanUrl || '/placeholder-product.jpg'"
                :alt="sp.ten"
                loading="lazy"
                @error="$event.target.src = 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80'"
              />
              <span class="badge-dac-san position-absolute top-0 start-0 m-2.5">
                {{ sp.danhMucTen || sp.tenDanhMuc || 'Đặc sản Đà Lạt' }}
              </span>

              <!-- Huy hiệu trạng thái tồn kho bảo mật BR-011: Chỉ hiển thị Còn hàng / Tạm hết hàng -->
              <span
                class="badge position-absolute bottom-0 end-0 m-2.5 rounded-pill px-2.5 py-1"
                :class="sp.conHang ? 'bg-success text-white' : 'bg-warning text-dark'"
                style="font-size: 0.72rem; font-weight: 700;"
              >
                {{ sp.conHang ? '● Còn hàng' : 'Tạm hết' }}
              </span>
            </div>

            <div class="card-body d-flex flex-column p-3.5 flex-grow-1">
              <h2 class="card-title h6 fw-bold mb-2 dong-tieu-de">
                <RouterLink :to="`/san-pham/${sp.slug}`" class="text-dark text-decoration-none">
                  {{ sp.ten }}
                </RouterLink>
              </h2>
              <p class="card-text text-muted small mb-3 text-truncate-2 flex-grow-1" style="font-size: 0.82rem; line-height: 1.5;">
                {{ sp.moTaNgan || 'Sản phẩm đặc sản đóng gói chất lượng cao từ Đà Lạt.' }}
              </p>

              <div class="d-flex align-items-center justify-content-between pt-2.5 border-top mt-auto">
                <div>
                  <small class="text-muted d-block" style="font-size: 0.7rem;">Giá khởi điểm</small>
                  <strong class="fs-6" style="color: var(--mau-xanh-thong);">{{ dinhDangTienVnd(sp.giaThapNhat || sp.giaTu) }}</strong>
                </div>
                <div class="d-flex align-items-center gap-2">
                  <button
                    v-if="sp.conHang"
                    @click="themNhanhVaoGio(sp)"
                    class="nut-them-gio-nhanh"
                    title="Thêm nhanh vào giỏ hàng"
                    aria-label="Thêm nhanh vào giỏ hàng"
                  >
                    <ShoppingBag :size="16" />
                  </button>
                  <RouterLink
                    :to="`/san-pham/${sp.slug}`"
                    class="btn btn-sm nut-chinh btn-shine px-3 py-1.5 rounded-pill"
                  >
                    Xem
                  </RouterLink>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.huy-hieu-danh-muc {
  background-color: var(--mau-kem-sang);
  color: var(--mau-nau-tra);
  font-weight: 600;
  letter-spacing: 0.5px;
}

.tieu-de-chinh {
  color: var(--mau-xanh-thong);
}

.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.card-san-pham {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card-san-pham:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(36, 79, 56, 0.12) !important;
}

.dong-tieu-de {
  line-height: 1.4;
  height: 2.8rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.gia-san-pham {
  color: var(--mau-xanh-thong);
  font-size: 1.1rem;
}

.huy-hieu-loai {
  background-color: rgba(36, 79, 56, 0.85);
  backdrop-filter: blur(4px);
  color: var(--mau-kem-sang);
  font-size: 0.7rem;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
  font-weight: 500;
}

.nut-chinh:hover {
  background-color: var(--mau-xanh-dam);
  border-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.nut-phu {
  background-color: var(--mau-kem-sang);
  border-color: var(--mau-vien);
  color: var(--mau-chu-chinh);
  font-weight: 500;
}

.nut-phu:hover {
  background-color: #ede7d8;
  color: var(--mau-chu-chinh);
}

.nut-xem-chi-tiet {
  background-color: var(--mau-xanh-thong);
  color: var(--mau-trang);
  border-radius: var(--bo-goc-nho);
  text-decoration: none;
  font-weight: 500;
}

.nut-xem-chi-tiet:hover {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.thanh-cuon-ngang::-webkit-scrollbar {
  height: 4px;
}
.thanh-cuon-ngang::-webkit-scrollbar-thumb {
  background-color: var(--mau-vien);
  border-radius: 4px;
}
</style>
