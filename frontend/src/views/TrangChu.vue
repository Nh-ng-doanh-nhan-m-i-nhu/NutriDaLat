<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { anhTheoQuyCach, anhTrungBay, laAnhMinhHoaAi } from '@/utils/baoBi'
import KeDacSan from '@/components/KeDacSan.vue'
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import {
  ArrowRight,
  Coffee,
  Leaf,
  Nut,
  PackageCheck,
  Sparkles,
  ShieldCheck,
  Truck,
  RotateCcw,
  Star,
  CheckCircle2,
  Compass,
  MapPin,
  ChevronRight,
  ShoppingBag,
  Check,
  Flame,
  Clock,
  ExternalLink,
  Phone,
  Heart,
  Award,
  ShieldAlert,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { bannerMacDinh, duongDanNoiDung } from '@/utils/noiDungWebsite'
import { tenDanhMucNgan } from '@/utils/danhMuc'
import { useGioHangStore } from '@/stores/gioHang'

const gioHangStore = useGioHangStore()
const router = useRouter()


const danhMucDacSan = [
  { ten: 'Trà', slug: 'tra-da-lat' },
  { ten: 'Cà phê', slug: 'ca-phe-cau-dat' },
  { ten: 'Bột matcha', slug: 'bot-matcha' },
  { ten: 'Trái cây sấy', slug: 'trai-cay-say-mut' },
  { ten: 'Hạt dinh dưỡng', slug: 'hat-dinh-duong' },
]

// Danh sách sản phẩm nổi bật
const sanPhamNoiBat = ref([])
const dangTaiSanPham = ref(true)
const loiTaiSanPham = ref(false)
const anhSanPhamLoi = ref(new Set())
const danhMucTab = ref('tat-ca')

const cacDanhMucTab = [
  { ma: 'tat-ca', ten: 'Tất cả đặc sản', icon: Sparkles },
  { ma: 'tra-da-lat', ten: 'Trà', icon: Leaf },
  { ma: 'ca-phe-cau-dat', ten: 'Cà phê', icon: Coffee },
  { ma: 'bot-matcha', ten: 'Bột matcha', icon: Sparkles },
  { ma: 'trai-cay-say-mut', ten: 'Trái cây sấy', icon: PackageCheck },
  { ma: 'hat-dinh-duong', ten: 'Hạt dinh dưỡng', icon: Nut },
]

const danhSachHienThi = computed(() => {
  const coAnh = sanPhamNoiBat.value
    .map(sp => ({ sp, src: anhTrungBay(sp, anhSanPhamLoi.value) }))
    .filter(the => the.src)
  if (danhMucTab.value !== 'tat-ca') {
    return coAnh.filter(the => the.sp.danhMucSlug === danhMucTab.value).slice(0, 8)
  }
  const sanPhamTheoDanhMuc = danhMucDacSan
    .map(dm => coAnh.find(the => the.sp.danhMucSlug === dm.slug))
    .filter(Boolean)
  const sanPhamConLai = coAnh.filter(the => !sanPhamTheoDanhMuc.includes(the))
  return [...sanPhamTheoDanhMuc, ...sanPhamConLai].slice(0, 8)
})


// Thông báo thêm giỏ hàng
const thongBaoThem = ref(null)
const loiThemGio = ref('')
const sanPhamDangThem = ref(null)
let henThongBao

async function themNhanhVaoGio(sp) {
  if (sanPhamDangThem.value) return
  sanPhamDangThem.value = sp.id
  loiThemGio.value = ''
  try {
    const res = await goiApi(`/cong-khai/san-pham/${sp.slug}`)
    const chiTiet = res?.duLieu
    const bienThes = chiTiet?.bienThes ?? chiTiet?.danhSachBienThe ?? []
    const bienThe = bienThes[0]
    if (bienThes.length !== 1 || !bienThe?.conHang) {
      await router.push({ name: 'chi-tiet-san-pham', params: { slug: sp.slug } })
      return
    }
    if (bienThe) {
      const anhQuyCach = anhTheoQuyCach(sp.slug, bienThe.sku).find(anh => anh.laAnhDaiDien)
      gioHangStore.themBienThe({
        bienTheId: bienThe.id,
        sanPhamId: chiTiet.id,
        tenSanPham: chiTiet.ten,
        tenBienThe: bienThe.tenBienThe,
        sku: bienThe.sku,
        quyCach: bienThe.quyCach || 'Quy cách chuẩn',
        donGiaTamTinh: Number(bienThe.giaBan),
        anhDaiDien: anhQuyCach?.srcNho || sp.anhDaiDien ||
          chiTiet.danhSachAnh?.[0]?.duongDanUrl || chiTiet.danhSachAnh?.[0]?.objectKey || '',
        soLuong: 1,
      })
      thongBaoThem.value = `Đã thêm "${chiTiet.ten} (${bienThe.tenBienThe})" vào giỏ hàng!`
      window.clearTimeout(henThongBao)
      henThongBao = window.setTimeout(() => { thongBaoThem.value = null }, 3500)
    }
  } catch {
    loiThemGio.value = 'Chưa thể thêm vào giỏ. Vui lòng thử lại hoặc mở chi tiết sản phẩm.'
  } finally {
    sanPhamDangThem.value = null
  }
}

// Nội dung và banner tiếp tục lấy từ cấu hình trang chủ.
const cauHinhBanner = ref(bannerMacDinh)
const danhMucDangHien = ref(null)
const cacAnhBanner = ref([])
const anhBannerBiLoi = ref(new Set())
const anhBanner = computed(() => cacAnhBanner.value.find(anh => !anhBannerBiLoi.value.has(anh.id)))
const nhomHienThi = computed(() => danhMucDangHien.value ?? danhMucDacSan)

async function taiNoiDungTrangChu() {
  try {
    const { duLieu } = await goiApi('/cong-khai/trang-chu')
    if (duLieu?.cauHinhGiaoDien?.bannerChinh) cauHinhBanner.value = { ...bannerMacDinh, ...duLieu.cauHinhGiaoDien.bannerChinh }
    if (Array.isArray(duLieu?.banners)) cacAnhBanner.value = duLieu.banners.map(anh => ({
      ...anh, src: duongDanNoiDung(anh.imageKey), link: duongDanNoiDung(anh.linkUrl),
    })).filter(anh => anh.src)
    if (Array.isArray(duLieu?.danhMucs)) danhMucDangHien.value = duLieu.danhMucs.map(dm => ({
      slug: dm.slug, ten: tenDanhMucNgan(dm.slug, dm.ten),
    }))
  } catch {
    // Giữ nội dung mặc định nếu dịch vụ chưa sẵn sàng.
  }
}
async function taiSanPhamNoiBat() {
  dangTaiSanPham.value = true
  loiTaiSanPham.value = false
  try {
    const { duLieu } = await goiApi('/cong-khai/san-pham?kichThuoc=100')
    sanPhamNoiBat.value = duLieu?.content ?? []
  } catch {
    loiTaiSanPham.value = true
  } finally {
    dangTaiSanPham.value = false
  }
}

onMounted(() => {
  taiNoiDungTrangChu()
  taiSanPhamNoiBat()
})

onUnmounted(() => window.clearTimeout(henThongBao))
</script>

<template>
  <main class="trang-chu-trinh-chieu">
    <!-- Thanh Thông Báo Giỏ Hàng Nổi (Toast) -->
    <Transition name="fade">
      <div v-if="thongBaoThem" class="thong-bao-noi-gio-hang shadow-lg" role="status">
        <div class="d-flex align-items-center gap-2">
          <CheckCircle2 :size="20" class="text-success" />
          <span class="fw-medium text-dark">{{ thongBaoThem }}</span>
        </div>
        <RouterLink to="/gio-hang" class="btn btn-sm nut-da-quy py-1 px-3 ms-3 btn-shine">
          Xem giỏ
        </RouterLink>
      </div>
    </Transition>

    <section id="man-1-hero" class="bia-cao-nguyen" aria-labelledby="slogan">
      <div class="container bo-cuc-bia">
        <div class="loi-gioi-thieu-bia">
          <p class="thuong-hieu-bia">Quà tặng &amp; Đặc sản Đà Lạt</p>
          <h1 id="slogan">{{ cauHinhBanner.tieuDe }}<br /><span>{{ cauHinhBanner.tieuDePhu }}</span></h1>
          <p class="mo-ta-bia">{{ cauHinhBanner.moTa }}</p>
          <div class="nut-bia">
            <RouterLink to="/san-pham" class="btn nut-chinh">Xem tất cả sản phẩm <ArrowRight :size="17" /></RouterLink>
            <RouterLink to="/gioi-thieu" class="btn nut-phu">Về NutriDaLat</RouterLink>
          </div>
          <ul class="thong-tin-bia list-unstyled mb-0">
            <li><Truck :size="17" /> Giao hàng toàn quốc</li>
            <li><ShoppingBag :size="17" /> Đặt hàng không cần tài khoản</li>
          </ul>
        </div>
        <KeDacSan :danh-muc="nhomHienThi" />
      </div>
    </section>

    <!-- MÀN 3: SÀN DIỄN ĐẶC SẢN TIÊU BIỂU (SPECIALTY SHOWCASE REEL) -->
    <section id="man-3-san-pham" class="san-khau-san-pham py-5 border-top border-bottom">
      <div class="container py-lg-4">
        <div class="d-flex align-items-end justify-content-between mb-4 flex-wrap gap-3 reveal">
          <div>
            <h2 class="display-6 fw-bold tieu-de-phan-doan mb-0">
              Đặc sản nổi bật
            </h2>
            <p class="text-muted small mb-0 mt-1">Chọn nhóm đặc sản để xem sản phẩm và giá.</p>
          </div>

          <div class="d-flex align-items-center gap-2">
            <RouterLink to="/san-pham" class="btn nut-phu btn-sm d-inline-flex align-items-center gap-1">
              <span>Xem tất cả sản phẩm</span>
              <ArrowRight :size="16" />
            </RouterLink>
          </div>
        </div>

        <!-- Thanh Tab Bộ Lọc Danh Mục Phong Cách DaLaVi -->
        <div class="d-flex align-items-center gap-2 overflow-auto pb-2 mb-4 thanh-tab-danh-muc reveal">
          <button
            v-for="dm in cacDanhMucTab"
            :key="dm.ma"
            type="button"
            class="btn btn-sm rounded-pill px-3 py-2 text-nowrap d-inline-flex align-items-center gap-2 border"
            :class="danhMucTab === dm.ma ? 'btn-success text-white fw-bold shadow-sm' : 'btn-outline-secondary'"
            :aria-pressed="danhMucTab === dm.ma"
            @click="danhMucTab = dm.ma"
          >
            <component :is="dm.icon" :size="15" />
            <span>{{ dm.ten }}</span>
          </button>
        </div>

        <!-- Trạng thái tải -->
        <div v-if="dangTaiSanPham" class="text-center py-5">
          <div class="spinner-border text-success" role="status"></div>
          <p class="text-muted mt-2 small">Đang chuẩn bị sản phẩm từ cao nguyên...</p>
        </div>

        <!-- Danh sách sản phẩm theo danh mục lọc -->
        <div v-else-if="loiTaiSanPham" class="alert alert-warning d-flex flex-wrap align-items-center gap-2" role="alert">
          Chưa thể tải sản phẩm.
          <button type="button" class="btn nut-phu btn-sm" @click="taiSanPhamNoiBat">Thử lại</button>
        </div>
        <p v-else-if="!danhSachHienThi.length" class="text-muted">Chưa có sản phẩm trong nhóm này.</p>
        <div v-else class="row g-3 g-md-4">
          <p v-if="loiThemGio" class="alert alert-warning" role="alert">{{ loiThemGio }}</p>
          <div
            v-for="{ sp, src } in danhSachHienThi"
            :key="sp.id"
            class="col-6 col-lg-3"
          >
            <div
              class="card h-100 the-san-pham-slide card-bo-goc overflow-hidden card-hover-lift"
            >
              <div class="position-relative">
                <RouterLink class="anh-goi-noi-bat" :to="`/san-pham/${sp.slug}`" :aria-label="sp.ten">
                  <img :src="src" :alt="sp.ten" class="anh-san-pham-trang-chu" loading="lazy"
                    @error="anhSanPhamLoi.add($event.currentTarget.getAttribute('src'))" />
                  <small v-if="laAnhMinhHoaAi(src)" class="nhan-anh-ai">Ảnh minh họa AI</small>
                </RouterLink>
                <!-- Huy hiệu phân loại -->
                <span class="badge position-absolute top-0 start-0 m-2 huy-hieu-danh-muc-card">
                  {{ sp.danhMucTen || 'Đặc sản Đà Lạt' }}
                </span>

                <!-- Huy hiệu trạng thái tồn kho bảo mật BR-011: Chỉ hiển thị Còn hàng / Tạm hết hàng, KHÔNG hiển thị số lượng tồn -->
                <span
                  class="badge position-absolute bottom-0 end-0 m-2"
                  :class="sp.conHang ? 'bg-success' : 'bg-warning text-dark'"
                >
                  {{ sp.conHang ? 'Còn hàng' : 'Tạm hết' }}
                </span>
              </div>

              <div class="card-body d-flex flex-column p-3">
                <h3 class="card-title h6 fw-bold mb-2 dong-tieu-de-sp">
                  <RouterLink :to="`/san-pham/${sp.slug}`" class="text-dark text-decoration-none">
                    {{ sp.ten }}
                  </RouterLink>
                </h3>
                <p class="card-text text-muted small mb-3 text-truncate-2 flex-grow-1">
                  {{ sp.moTaNgan }}
                </p>

                <!-- Giá & Nút tương tác -->
                <div class="pt-2 border-top d-flex align-items-center justify-content-between">
                  <div>
                    <small class="text-muted d-block" style="font-size: 0.72rem;">Giá khởi điểm</small>
                    <strong class="text-success fs-6">{{ dinhDangTienVnd(sp.giaThapNhat || sp.giaTu) }}</strong>
                  </div>

                  <div class="d-flex align-items-center gap-1">
                    <button
                      v-if="sp.conHang"
                      type="button" :disabled="!!sanPhamDangThem" @click="themNhanhVaoGio(sp)"
                      class="btn btn-sm btn-outline-success p-2 rounded-circle"
                      title="Chọn mua sản phẩm"
                      :aria-label="'Chọn mua ' + sp.ten"
                    >
                      <ShoppingBag :size="16" />
                    </button>
                    <RouterLink :to="`/san-pham/${sp.slug}`" class="btn btn-sm nut-chinh px-2 py-1">
                      Xem
                    </RouterLink>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- MÀN 1: HERO STAGE - BÌNH MINH TRÊN ĐỈNH CAO NGUYÊN 1.500M -->


    <!-- DẢI CAM KẾT CHẤT LƯỢNG VÀNG — PHONG CÁCH DALAVI -->
    <section class="dai-cam-ket-vang py-3 bg-white border-bottom shadow-sm position-relative z-2">
      <div class="container">
        <div class="row g-3 text-center text-md-start">
          <div class="col-6 col-md-3">
            <div class="d-flex align-items-center gap-2 justify-content-center justify-content-md-start">
              <div class="icon-cam-ket bg-success-subtle text-success p-2 rounded-circle">
                <Leaf :size="20" />
              </div>
              <div>
                <strong class="d-block small text-dark">100% Chính Gốc Đà Lạt</strong>
                <span class="extra-small text-muted">Cầu Đất, Đơn Dương, Lâm Hà</span>
              </div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="d-flex align-items-center gap-2 justify-content-center justify-content-md-start">
              <div class="icon-cam-ket bg-warning-subtle text-warning-emphasis p-2 rounded-circle">
                <ShieldCheck :size="20" />
              </div>
              <div>
                <strong class="d-block small text-dark">Chuẩn VSATTP & OCOP</strong>
                <span class="extra-small text-muted">Sấy nhiệt sạch, không phụ gia</span>
              </div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="d-flex align-items-center gap-2 justify-content-center justify-content-md-start">
              <div class="icon-cam-ket bg-primary-subtle text-primary p-2 rounded-circle">
                <Truck :size="20" />
              </div>
              <div>
                <strong class="d-block small text-dark">Giao Hàng COD Toàn Quốc</strong>
                <span class="extra-small text-muted">Đồng kiểm khi nhận, không cọc</span>
              </div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="d-flex align-items-center gap-2 justify-content-center justify-content-md-start">
              <div class="icon-cam-ket bg-danger-subtle text-danger p-2 rounded-circle">
                <MapPin :size="20" />
              </div>
              <div>
                <strong class="d-block small text-dark">Địa chỉ</strong>
                <span class="extra-small text-muted">118 Cát Bi, Q. Hải An</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="khoi-thuong-hieu py-5" aria-labelledby="tieu-de-thuong-hieu">
      <div class="container">
        <div class="row align-items-center g-4">
          <div class="col-12 col-md-6 reveal">
            <component v-if="anhBanner" :is="anhBanner.link ? 'a' : 'div'" :href="anhBanner.link || undefined"
              class="banner-thuong-hieu">
              <img :key="anhBanner.id" :src="anhBanner.src" :alt="anhBanner.altText || anhBanner.ten"
                loading="lazy" @error="anhBannerBiLoi.add(anhBanner.id)" />
            </component>
            <div v-else class="vung-logo-gioi-thieu"><LogoNutriDaLat class="logo-gioi-thieu" /></div>
          </div>
          <div class="col-12 col-md-6 reveal">
            <h2 id="tieu-de-thuong-hieu" class="tieu-de-phan-doan">NutriDaLat</h2>
            <p class="lead mb-3">Quà tặng &amp; Đặc sản Đà Lạt</p>
            <p>Chọn trà, cà phê, matcha, trái cây sấy và hạt dinh dưỡng để thưởng thức hoặc gửi tặng.</p>
            <RouterLink to="/gioi-thieu" class="btn nut-chinh">Về NutriDaLat <ArrowRight :size="16" /></RouterLink>
          </div>
        </div>
      </div>
    </section>

    <!-- SECTION CAM KẾT VÀNG COD & ĐỒNG KIỂM TẬN NƠI (DALAVI REASSURANCE) -->
    <section class="san-khau-cod-nong-trai py-5 bg-light-emerald border-bottom position-relative">
      <div class="container py-lg-4">
        <div class="row align-items-center g-5">
          <!-- Cột Trái: Cam kết Đồng kiểm 100% COD -->
          <div class="col-12 col-lg-6 reveal-left">
            <span class="badge bg-success text-white px-3 py-1 rounded-pill fw-bold mb-3 text-uppercase">
              An Tâm Tuyệt Đối Khi Nhận Hàng
            </span>
            <h2 class="display-6 fw-bold tieu-de-phan-doan mb-3">
              100% Đồng Kiểm Tận Tay <br />
              <span class="text-success">Hài Lòng Mới Thanh Toán COD</span>
            </h2>
            <p class="text-muted lead mb-4" style="font-size: 1.05rem; line-height: 1.7;">
              Tại NutriDaLat, chúng tôi tin rằng sự minh bạch tạo nên niềm tin vững bền. Bạn hoàn toàn có quyền mở thùng, kiểm tra tem niêm phong, ngửi hương thơm tự nhiên của búp trà và cà phê trước khi gửi tiền cho shipper.
            </p>

            <div class="d-flex flex-column gap-3 mb-4">
              <div class="d-flex align-items-start gap-3 p-3 bg-white rounded-3 shadow-sm card-hover-lift">
                <div class="p-2 bg-success-subtle text-success rounded-circle flex-shrink-0">
                  <CheckCircle2 :size="20" />
                </div>
                <div>
                  <strong class="d-block text-dark">Kiểm tra đúng sản phẩm & hạn sử dụng mới</strong>
                  <span class="small text-muted">Được quyền kiểm tra quy cách đóng gói, bao bì hút chân không nguyên vẹn.</span>
                </div>
              </div>

              <div class="d-flex align-items-start gap-3 p-3 bg-white rounded-3 shadow-sm card-hover-lift">
                <div class="p-2 bg-warning-subtle text-warning-emphasis rounded-circle flex-shrink-0">
                  <ShieldCheck :size="20" />
                </div>
                <div>
                  <strong class="d-block text-dark">Không đặt cọc — Không rủi ro chuyển khoản</strong>
                  <span class="small text-muted">Mặc định thanh toán tiền mặt COD khi nhận hàng, hoàn toàn an tâm và tiện lợi.</span>
                </div>
              </div>

              <div class="d-flex align-items-start gap-3 p-3 bg-white rounded-3 shadow-sm card-hover-lift">
                <div class="p-2 bg-primary-subtle text-primary rounded-circle flex-shrink-0">
                  <RotateCcw :size="20" />
                </div>
                <div>
                  <strong class="d-block text-dark">Đổi trả miễn phí trong 7 ngày</strong>
                  <span class="small text-muted">Hỗ trợ đổi trả tức thì nếu sản phẩm không đúng chất lượng cao nguyên như cam kết.</span>
                </div>
              </div>
            </div>

            <RouterLink to="/san-pham" class="btn nut-da-quy py-3 px-4 fw-bold btn-shine">
              <span>Đặt hàng COD đồng kiểm ngay</span>
              <ArrowRight :size="18" />
            </RouterLink>
          </div>

          <!-- Cột Phải: Hình ảnh nông trại và câu chuyện người trồng trà 1.500m -->
          <div class="col-12 col-lg-6 reveal-right">
            <div class="position-relative">
              <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
                <img
                  src="https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=900&q=80"
                  alt="Nông trại trà Đà Lạt 1.500m"
                  class="w-100 object-fit-cover"
                  style="height: 420px;"
                />
                <div class="position-absolute bottom-0 start-0 end-0 p-4 bg-dark bg-opacity-75 text-white">
                  <div class="d-flex align-items-center gap-2 text-warning mb-2">
                    <MapPin :size="18" />
                    <span class="fw-bold small">Đỉnh Đồi Sương Mù Cầu Đất & Đơn Dương</span>
                  </div>
                  <p class="mb-0 small text-white-50 fst-italic">
                    "Chúng tôi chăm chút từng búp trà, từng quả hồng bằng tấm lòng mộc mạc của người nông dân cao nguyên. Khi nhận hàng, bạn hãy mở ra ngửi hương vị mộc trước rồi mới yên tâm trả tiền."
                  </p>
                </div>
              </div>

              <!-- Badge nổi góc -->
              <div class="position-absolute top-0 end-0 m-3 p-3 bg-warning text-dark rounded-4 shadow-lg text-center fw-bold" style="max-width: 130px;">
                <span class="d-block display-6 fw-bold">100%</span>
                <small style="font-size: 0.72rem; line-height: 1.2;">ĐỒNG KIỂM COD TOÀN QUỐC</small>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- MÀN 4: 4 CỘT MỐC AN TÂM (TRỰC TIẾP TỪ NÔNG TRẠI ĐẾN TAY BẠN) -->
    <section id="man-4-an-tam" class="san-khau-an-tam py-5 position-relative">
      <div class="container py-lg-4">
        <div class="text-center mb-5 reveal">
          <span class="badge text-uppercase px-3 py-2 bg-success text-white mb-2">Cam Kết Khép Kín</span>
          <h2 class="display-6 fw-bold tieu-de-phan-doan mb-2">
            Hành Trình Mua Sắm Minh Bạch
          </h2>
          <p class="text-muted mx-auto" style="max-width: 650px;">
            Quy trình hoàn chỉnh từ lúc chọn món quà trên cao nguyên tới khi bưu tá giao tận tay và bảo hành sau bán.
          </p>
        </div>

        <div class="row g-4">
          <!-- Cột mốc 1 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative card-hover-lift reveal" style="--d: 1;">
              <div class="con-so-buoc">01</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <Truck :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Giao COD Toàn Quốc</h3>
              <p class="small text-muted mb-0">
                Không yêu cầu tạo tài khoản hay đặt cọc trước. Tự động tính cước minh bạch theo km từ kho Đà Lạt.
              </p>
            </div>
          </div>

          <!-- Cột mốc 2 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative card-hover-lift reveal" style="--d: 2;">
              <div class="con-so-buoc">02</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <ShieldCheck :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Chuẩn Vệ Sinh ATTP</h3>
              <p class="small text-muted mb-0">
                100% nông sản có nguồn gốc xuất xứ rõ ràng, đóng gói đạt chuẩn vệ sinh an toàn thực phẩm OCOP.
              </p>
            </div>
          </div>

          <!-- Cột mốc 3 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative card-hover-lift reveal" style="--d: 3;">
              <div class="con-so-buoc">03</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <RotateCcw :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Hóa Đơn & Tra Cứu Bill</h3>
              <p class="small text-muted mb-0">
                Tra cứu công khai bằng Bill Token hoặc 4 số cuối SĐT, hiển thị chi tiết lộ trình vận chuyển và giá tiền.
              </p>
            </div>
          </div>

          <!-- Cột mốc 4 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative card-hover-lift reveal" style="--d: 4;">
              <div class="con-so-buoc">04</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <Star :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Đánh Giá Xác Thực 24h</h3>
              <p class="small text-muted mb-0">
                Chỉ người mua nhận hàng thành công mới được gửi nhận xét trong vòng 24 giờ, minh bạch và chân thật.
              </p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- SECTION ĐÁNH GIÁ TỪ KHÁCH HÀNG THƯỞNG MỘC -->


    <!-- MÀN 4.5: HỢP TÁC ĐẠI LÝ & GÓC CẨM NANG NÔNG SẢN CAO NGUYÊN (PHONG CÁCH DALAVI) -->
    <section class="san-khau-dalavi py-5 bg-white border-bottom">
      <div class="container py-lg-4">
        <div class="row g-4 align-items-stretch">
          <!-- Cột 1: Mời hợp tác Đại lý & Nhà phân phối -->
          <div class="col-12 col-lg-6">
            <div class="card border-0 shadow-sm p-4 p-md-5 rounded-4 h-100 the-dalavi-daily d-flex flex-column justify-content-between text-white reveal-left">
              <div>
                <span class="badge bg-warning text-dark px-3 py-1 rounded-pill fw-bold mb-3">
                  CHÍNH SÁCH ĐẠI LÝ & CTV
                </span>
                <h3 class="h3 fw-bold mb-3">
                  Cùng NutriDaLat Phát Triển Thị Trường Đặc Sản Toàn Quốc
                </h3>
                <p class="text-white-50 small mb-4">
                  Trở thành đối tác phân phối hoặc cộng tác viên bán hàng nông sản Đà Lạt chính ngạch với chiết khấu lên đến 35%, hỗ trợ tư liệu truyền thông, mẫu thử và đổi hàng cận hạn linh hoạt.
                </p>
                <div class="d-flex flex-column gap-2 small mb-4">
                  <div class="d-flex align-items-center gap-2">
                    <CheckCircle2 :size="16" class="text-warning flex-shrink-0" />
                    <span>Nguồn hàng OCOP, ATVSTP khép kín từ Lâm Đồng</span>
                  </div>
                  <div class="d-flex align-items-center gap-2">
                    <CheckCircle2 :size="16" class="text-warning flex-shrink-0" />
                    <span>Hỗ trợ Dropshipping — Không lo tồn kho hay vốn lớn</span>
                  </div>
                </div>
              </div>
              <div>
                <RouterLink to="/dai-ly" class="btn nut-da-quy py-2 px-4 fw-bold d-inline-flex align-items-center gap-2 btn-shine">
                  <span>Tìm hiểu chính sách Đại lý</span>
                  <ArrowRight :size="16" />
                </RouterLink>
              </div>
            </div>
          </div>

          <!-- Cột 2: Cẩm nang ẩm thực & Phân biệt đặc sản chính gốc -->
          <div class="col-12 col-lg-6">
            <div class="card border-0 shadow-sm p-4 p-md-5 rounded-4 h-100 the-dalavi-blog d-flex flex-column justify-content-between reveal-right">
              <div>
                <span class="badge bg-success-subtle text-success px-3 py-1 rounded-pill fw-bold mb-3">
                  CẨM NANG & TIN NÔNG SẢN
                </span>
                <h3 class="h3 fw-bold mb-3 text-dark">
                  Bí Quyết Chọn Quà Biếu & Thưởng Trà Cao Nguyên
                </h3>
                <p class="text-muted small mb-4">
                  Cập nhật các bài viết cẩm nang ẩm thực: cách phân biệt hồng treo gió Đà Lạt với hồng sấy nhập khẩu, kỹ thuật ủ cà phê Arabica Cầu Đất và công dụng thanh nhiệt của trà hoa Atiso.
                </p>
                <div class="d-flex flex-column gap-3 mb-4">
                  <RouterLink to="/blog" class="d-flex align-items-start gap-3 text-decoration-none text-dark group-item-hover">
                    <img src="https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=120&q=80" alt="Hồng treo gió" class="rounded-3 object-fit-cover flex-shrink-0" width="70" height="50" />
                    <div>
                      <strong class="d-block small text-dark tieu-de-blog-hover">Cách nhận biết hồng treo gió công nghệ Nhật Bản chính gốc</strong>
                      <small class="text-muted extra-small">Cẩm nang đặc sản • 5 phút đọc</small>
                    </div>
                  </RouterLink>
                  <RouterLink to="/blog" class="d-flex align-items-start gap-3 text-decoration-none text-dark group-item-hover">
                    <img src="https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=120&q=80" alt="Arabica Cầu Đất" class="rounded-3 object-fit-cover flex-shrink-0" width="70" height="50" />
                    <div>
                      <strong class="d-block small text-dark tieu-de-blog-hover">Vì sao Arabica Cầu Đất 1.650m là nữ hoàng cà phê Việt Nam?</strong>
                      <small class="text-muted extra-small">Văn hóa cà phê • 4 phút đọc</small>
                    </div>
                  </RouterLink>
                </div>
              </div>
              <div>
                <RouterLink to="/blog" class="btn btn-outline-success py-2 px-4 fw-bold d-inline-flex align-items-center gap-2">
                  <span>Xem tất cả bài viết</span>
                  <ArrowRight :size="16" />
                </RouterLink>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    <section id="cau-chuyen-cao-nguyen" class="san-khau-hero position-relative overflow-hidden text-white d-flex align-items-center">
      <div class="container position-relative py-5 z-2">
        <div class="row align-items-center g-5 min-vh-75">
          <div class="col-12 col-lg-7 reveal-left">
            <!-- Huy hiệu Vàng Dã Quỳ -->


            <p class="lead dong-gioi-thieu-hero mb-4 text-light-emerald">
              Hành trình thưởng thức đặc sản nguyên bản từ đỉnh đồi sương mù Cầu Đất đến thung lũng màu mỡ Đơn Dương.
              Đóng gói sạch, chuẩn vị cao nguyên, mua sắm COD tiện lợi và được đồng kiểm 100% trước khi thanh toán.
            </p>

            <div class="d-flex flex-wrap align-items-center gap-3 pt-2 mb-4">

              <RouterLink to="/dai-ly" class="btn nut-kinh-suong py-3 px-4 fw-bold text-white">
                <span>Chính sách Đại lý & CTV</span>
                <ArrowRight :size="18" />
              </RouterLink>
            </div>

            <!-- 3 Chỉ số tự hào cao nguyên -->
            <div class="row g-3 pt-4 border-top border-light border-opacity-25">
              <div class="col-4">
                <div class="chi-so-cao-nguyen">
                  <span class="con-so fw-bold display-6">1.500m</span>
                  <small class="chu-giai d-block text-white-50">Độ cao khí hậu mát lành</small>
                </div>
              </div>
              <div class="col-4">
                <div class="chi-so-cao-nguyen">
                  <span class="con-so fw-bold display-6">100%</span>
                  <small class="chu-giai d-block text-white-50">Đặc sản đóng gói chính gốc</small>
                </div>
              </div>
              <div class="col-4">
                <div class="chi-so-cao-nguyen">
                  <span class="con-so fw-bold display-6">0 Đ</span>
                  <small class="chu-giai d-block text-white-50">Đặt cọc • Đồng kiểm khi nhận</small>
                </div>
              </div>
            </div>
          </div>

          <div class="col-12 col-lg-5 reveal-right">
            <div class="khung-trinh-dien-hero position-relative">
              <img src="/images/rung-cao-nguyen.jpg" width="1600" height="1066" alt="" loading="lazy" class="img-fluid rounded-4" />
              <!-- Thẻ lơ lửng 1: Địa danh -->
              <div class="the-lo-lung the-dia-danh kinh-suong-mu-toi p-3 rounded-4 shadow-lg">
                <div class="d-flex align-items-center gap-3">
                  <div class="bieu-tuong-nho bg-warning text-dark rounded-circle p-2">
                    <MapPin :size="20" />
                  </div>
                  <div>
                    <strong class="d-block text-white small">Cầu Đất • Đơn Dương</strong>
                    <small class="text-white-50" style="font-size: 0.72rem;">Nguồn nguyên liệu chính ngạch</small>
                  </div>
                </div>
              </div>

              <!-- Thẻ lơ lửng 2: Giao COD -->
              <div class="the-lo-lung the-giao-hang kinh-suong-mu-toi p-3 rounded-4 shadow-lg">
                <div class="d-flex align-items-center gap-3">
                  <div class="bieu-tuong-nho bg-success text-white rounded-circle p-2">
                    <Truck :size="20" />
                  </div>
                  <div>
                    <strong class="d-block text-white small">Giao COD Toàn Quốc</strong>
                    <small class="text-white-50" style="font-size: 0.72rem;">Đồng kiểm 100% khi nhận</small>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
/* Toàn bộ bố cục phong cách trình chiếu điện ảnh (Cinematic Presentation) */
.trang-chu-trinh-chieu {
  background-color: var(--mau-kem-sang);
  color: var(--mau-chu-chinh);
}

/* Toast nổi giỏ hàng */
.thong-bao-noi-gio-hang {
  position: fixed;
  top: 85px;
  right: 20px;
  background: white;
  border-left: 4px solid var(--mau-xanh-thong);
  padding: 12px 20px;
  border-radius: var(--bo-goc-nho);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  z-index: 1050;
  display: flex;
  align-items: center;
}

/* MÀN 1: HERO CINEMATIC STAGE */
.san-khau-hero {
  min-height: min(65vh, 660px);
  background-color: #193b29;
}

.huy-hieu-da-quy {
  background: rgba(229, 169, 60, 0.2);
  color: var(--mau-vang-da-quy);
  border: 1px solid rgba(229, 169, 60, 0.5);
  padding: 6px 14px;
  border-radius: var(--bo-goc-tron);
  font-size: 0.8rem;
  letter-spacing: 0.8px;
}

.tieu-de-trinh-chieu {
  font-weight: 800;
  letter-spacing: -0.02em;
}

.chu-nhan-da-quy {
  background: linear-gradient(135deg, #ffd782 0%, var(--mau-vang-da-quy) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.dong-gioi-thieu-hero {
  color: #d1dfd6;
  max-width: 620px;
  line-height: 1.7;
}

.nut-kinh-suong {
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border: 1.5px solid rgba(255, 255, 255, 0.35);
  border-radius: var(--bo-goc-tron);
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.nut-kinh-suong:hover {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.6);
  transform: translateY(-2px);
}

.chi-so-cao-nguyen .con-so {
  color: var(--mau-vang-da-quy);
  font-weight: 800;
}

.the-anh-chinh-hero {
  border-radius: var(--bo-goc-lon);
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.45);
}

/* Hiệu ứng ảnh sản phẩm chạy liên tục trên Hero Banner */
.vung-anh-banner-chay {
  position: relative;
  overflow: hidden;
}

.anh-banner-active {
  transition: transform 6s ease-out;
}

.the-anh-chinh-hero:hover .anh-banner-active {
  transform: scale(1.05);
}

.fade-banner-enter-active,
.fade-banner-leave-active {
  transition: opacity 0.6s ease;
}

.fade-banner-enter-from,
.fade-banner-leave-to {
  opacity: 0;
}

/* Thẻ phong cách DaLaVi */
.the-dalavi-daily {
  background: radial-gradient(circle at 80% 20%, #244F38 0%, #153122 100%);
  border: 1px solid rgba(229, 169, 60, 0.3) !important;
}

.the-dalavi-blog {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08) !important;
}

.group-item-hover {
  transition: transform 0.2s;
}

.group-item-hover:hover {
  transform: translateX(4px);
}

.group-item-hover:hover .tieu-de-blog-hover {
  color: var(--mau-xanh-thong) !important;
}

.the-lo-lung {
  position: absolute;
  z-index: 3;
}

.the-dia-danh {
  top: -15px;
  right: -15px;
}

.the-giao-hang {
  bottom: -20px;
  left: -20px;
}

/* MÀN 3: SẢN PHẨM TIÊU BIỂU */
.san-khau-san-pham {
  background-color: white;
}

.the-san-pham-slide {
  border-radius: var(--bo-goc-vua);
}

.huy-hieu-danh-muc-card {
  background-color: rgba(248, 245, 236, 0.95);
  color: var(--mau-xanh-thong);
  font-weight: 600;
  backdrop-filter: blur(6px);
  border: 1px solid rgba(36, 79, 56, 0.15);
}

.dong-tieu-de-sp {
  min-height: 40px;
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* SECTION COD NÔNG TRẠI */
.san-khau-cod-nong-trai {
  background-color: #f2f7f4;
}

/* SECTION ĐÁNH GIÁ */
.the-danh-gia-kh {
  background-color: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.fill-warning {
  fill: #e5a93c;
}

/* MÀN 4: AN TÂM */
.the-cot-moc {
  transition: transform 0.25s ease;
}

.the-cot-moc:hover {
  transform: translateY(-4px);
}

.con-so-buoc {
  position: absolute;
  top: 10px;
  right: 15px;
  font-size: 2.2rem;
  font-weight: 900;
  color: rgba(36, 79, 56, 0.08);
  line-height: 1;
}

.bieu-tuong-buoc {
  width: 56px;
  height: 56px;
  border-radius: var(--bo-goc-vua);
  display: flex;
  align-items: center;
  justify-content: center;
}

.bg-light-emerald {
  background-color: #e9f2ec;
}

/* Tinh chỉnh Chế độ tối (Dark Mode) cho các phân đoạn Trang Chủ — Dịu mắt, không lóa */
:global([data-theme="dark"]) .san-khau-an-tam,
:global([data-theme="dark"]) .san-khau-dalavi,
:global([data-theme="dark"]) .san-khau-danh-gia {
  background-color: var(--mau-kem-sang) !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme="dark"]) .san-khau-san-pham {
  background-color: #1a271f !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme="dark"]) .san-khau-cod-nong-trai {
  background-color: #1b2921 !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme="dark"]) .man-chieu-chinh,
:global([data-theme="dark"]) .the-dalavi-blog,
:global([data-theme="dark"]) .the-danh-gia-kh {
  background-color: var(--mau-trang) !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: var(--mau-chu-chinh) !important;
}


:global([data-theme="dark"]) .bg-light-emerald {
  background-color: rgba(36, 79, 56, 0.25) !important;
  color: #70d19b !important;
}

/* Transition Animations */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
.logo-gioi-thieu { margin: 0 auto; }
.khoi-thuong-hieu { background: var(--mau-kem-sang); color: var(--mau-chu-chinh); }

@media (prefers-reduced-motion: reduce) {
  .trang-chu-trinh-chieu * {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
    scroll-behavior: auto !important;
  }
}


.bia-cao-nguyen {
  background: radial-gradient(ellipse at 12% 20%, #e5e8d876, transparent 55%), var(--nen-giay);
  color: var(--chu-cua-hang);
}

.bo-cuc-bia {
  display: grid;
  grid-template-columns: 1fr minmax(0, 1fr);
  align-items: center;
  gap: clamp(2rem, 6vw, 6rem);
  padding-block: clamp(2rem, 5vw, 4.25rem);
}

.thuong-hieu-bia {
  display: flex;
  align-items: center;
  gap: .75rem;
  color: #785525;
  font-size: .75rem;
  font-weight: 600;
  letter-spacing: .12em;
  text-transform: uppercase;
}

.thuong-hieu-bia::before { content: ''; width: 1.75rem; height: 1px; background: #a97a48; }

.bia-cao-nguyen h1 {
  font: 500 clamp(2.35rem, 4.18vw, 4.7rem)/1.08 var(--font-chinh);
  text-wrap: balance;
  letter-spacing: -.05em;
  margin: .75rem 0 1.25rem;
}

.bia-cao-nguyen h1 span { color: #41684f; }

.mo-ta-bia { max-width: 26rem; color: #4b6053; line-height: 1.75; }
.nut-bia { display: flex; flex-wrap: wrap; gap: .75rem; margin-block: 1.6rem; }
.nut-bia .nut-phu { border-color: #244f38; color: #244f38; background: transparent; }
.nut-bia .nut-phu:hover { background: #e8eadd; }
.nut-bia a { display: inline-flex; align-items: center; gap: .6rem; padding: .72rem 1.15rem; border-radius: 6px; }
.thong-tin-bia { display: flex; flex-wrap: wrap; gap: .6rem 1.2rem; color: #4b6053; font-size: .8rem; }
.thong-tin-bia li { display: flex; align-items: center; gap: .4rem; }


.anh-goi-noi-bat {
  display: grid;
  place-items: center;
  overflow: hidden;
  background: var(--nen-phu);
  color: var(--chu-phu-cua-hang);
  aspect-ratio: 5 / 4;
}
.anh-san-pham-trang-chu { width: 100%; height: 100%; object-fit: contain; }
.san-khau-san-pham .the-san-pham-slide { border-color: var(--vien-cua-hang); border-radius: 13px; }
.banner-thuong-hieu { display: block; border-radius: var(--bo-cua-hang); overflow: hidden; }
.banner-thuong-hieu img { width: 100%; height: auto; display: block; }

@media (max-width: 767px) {
  .bo-cuc-bia { grid-template-columns: minmax(0, 1fr); gap: 1.1rem; padding-block: 1.5rem 1.7rem; }
  .bia-cao-nguyen h1 { font-size: clamp(2rem, 8.5vw, 3.5rem); margin-block: .55rem .8rem; }
  .mo-ta-bia { font-size: .9rem; line-height: 1.52; margin-bottom: 0; }
  .nut-bia { margin-block: .9rem; gap: .4rem; }
  .nut-bia a { padding: .65rem .7rem; min-height: 44px; font-size: .8rem; }
  .thong-tin-bia { font-size: .72rem; gap: .45rem .8rem; }
  .san-khau-san-pham .card-body { padding: .75rem !important; }
  .san-khau-san-pham .card-body > :last-child { flex-wrap: wrap; gap: .4rem; }
}

.vung-logo-gioi-thieu {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  place-items: center;
  padding-block: 48px;
  padding-inline: clamp(0px, calc((100% - 280px) / 2), 48px);
}
.nhan-anh-ai { position: absolute; bottom: .4rem; left: .4rem; padding: .15rem .35rem; border-radius: .4rem; background: var(--nen-the); color: var(--chu-cua-hang); font-size: .65rem; }
</style>
