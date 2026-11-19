<script setup>
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { RouterLink } from 'vue-router'
import {
  ArrowRight,
  ArrowLeft,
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
  Play,
  Pause,
  ExternalLink,
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import { useGioHangStore } from '@/stores/gioHang'

const gioHangStore = useGioHangStore()

// 5 Chương đặc sản Đà Lạt điện ảnh (The 5 Highland Story Chapters)
const chuongDacSan = [
  {
    id: 1,
    slug: 'tra-da-lat',
    ten: 'Trà Đà Lạt',
    danhHieu: 'Búp Trà Ngậm Sương & Atiso Thanh Mát',
    vungDat: 'Cầu Đất & Trại Mát • Cao độ 1.500m',
    moTaNgan: 'Búp trà Ô Long bọc sương sớm cùng Atiso thanh nhiệt giữ trọn vị mộc dịu mát của xứ sở sương mù.',
    moTaChiTiet: 'Thu hoạch từ những búp atiso tươi xanh trên đất Đà Lạt và búp ô long thuần chủng Cầu Đất quanh năm mây phủ. Sấy nhiệt thấp giữ trọn vẹn dược tính tự nhiên và hoạt chất cynarin thanh lọc cơ thể.',
    dacDiem: ['Thanh nhiệt, giải độc gan', 'Hậu vị ngọt sâu kéo dài', 'Đóng gói màng lọc tiệt trùng'],
    hinhAnh: 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=1200&q=80',
    bieuTuong: Leaf,
    mauNhan: '#244F38',
    mauPhu: '#E5A93C',
    theTag: 'Thanh lọc cao nguyên',
  },
  {
    id: 2,
    slug: 'ca-phe-cau-dat',
    ten: 'Cà phê Cầu Đất',
    danhHieu: 'Nữ Hoàng Arabica Trên Đỉnh 1.650m',
    vungDat: 'Xã Trạm Hành, Cầu Đất • Cao độ 1.650m',
    moTaNgan: '100% hạt Arabica Bourbon hái chín cây, rang mộc độ vừa giữ trọn nốt hương hoa quả quyến rũ.',
    moTaChiTiet: 'Nằm trên độ cao vàng 1.650m với biên độ nhiệt ngày đêm lớn, hạt cà phê tích tụ vị chua thanh trái cây và hương thơm hoa cà phê ngào ngạt, được rang mộc tỉ mỉ không tẩm ướp phụ gia.',
    dacDiem: ['Nốt hương hoa quả thanh mát', 'Vị đắng êm dịu, không gắt', 'Có dòng phin giấy tiện dụng'],
    hinhAnh: 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?auto=format&fit=crop&w=1200&q=80',
    bieuTuong: Coffee,
    mauNhan: '#A97A48',
    mauPhu: '#E5A93C',
    theTag: 'Arabica Cầu Đất 1.650m',
  },
  {
    id: 3,
    slug: 'bot-matcha',
    ten: 'Bột Matcha & liên quan',
    danhHieu: 'Sắc Xanh Ngọc Bích Tencha Cối Đá',
    vungDat: 'Vườn trà non Cầu Đất • Che râm truyền thống',
    moTaNgan: 'Bột matcha siêu mịn xay cối đá granite, thơm nồng mùi rong biển non và dồi dào chất chống oxy hóa.',
    moTaChiTiet: 'Được chế biến từ những búp trà xanh được che lưới đen 20 ngày trước khi thu hoạch nhằm kích thích diệp lục tố và axit amin theanine. Xay bằng cối đá granite quay chậm giữ màu xanh ngọc bích tự nhiên.',
    dacDiem: ['Siêu mịn không cặn bột', 'Giàu chất chống oxy hóa EGCG', 'Thích hợp pha chế & làm bánh'],
    hinhAnh: 'https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=1200&q=80',
    bieuTuong: Sparkles,
    mauNhan: '#557A46',
    mauPhu: '#E5A93C',
    theTag: 'Xay cối đá siêu mịn',
  },
  {
    id: 4,
    slug: 'trai-cay-say-mut',
    ten: 'Trái cây sấy & hồng treo gió',
    danhHieu: 'Mật Ngọt Đơn Dương & Sương Lạnh Gió Ngàn',
    vungDat: 'Đơn Dương & Lạc Dương • Công nghệ Nhật Bản',
    moTaNgan: 'Hồng vuông treo gió tự nhiên 30 ngày dẻo quánh mật thơm và dâu tây New Zealand sấy thăng hoa giòn rụm.',
    moTaChiTiet: 'Những quả hồng Đơn Dương chín mọng được gọt vỏ thủ công và treo trong nhà kính công nghệ Nhật Bản suốt 30 ngày, hấp thụ nắng gió cao nguyên tạo nên lớp mật dẻo ngọt tự nhiên không pha đường.',
    dacDiem: ['Không phẩm màu, không chất bảo quản', 'Giữ trọn 95% vitamin quả tươi', 'Vỏ dai giòn, mật hồng ứa ngọt'],
    hinhAnh: 'https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=1200&q=80',
    bieuTuong: PackageCheck,
    mauNhan: '#C84B31',
    mauPhu: '#D94A38',
    theTag: 'Mật ngọt tự nhiên 30 ngày',
  },
  {
    id: 5,
    slug: 'hat-dinh-duong',
    ten: 'Hạt dinh dưỡng',
    danhHieu: 'Bùi Béo Tinh Túy Đất Đỏ Bazan Lâm Hà',
    vungDat: 'Vùng cao nguyên Lâm Hà • Đất đỏ bazan',
    moTaNgan: 'Hạt mắc ca nứt vỏ sấy chín tự nhiên thơm bùi ngậy và hạt điều rang củi giòn rụm bổ dưỡng cho tim mạch.',
    moTaChiTiet: 'Cây mắc ca được nuôi dưỡng trên nền đất đỏ bazan màu mỡ. Quả rụng tự nhiên khi đủ độ già, sau đó sấy chín nứt vỏ trong 72 giờ ở nhiệt độ thích hợp, bảo lưu toàn bộ hàm lượng Omega-3 và chất béo lành mạnh.',
    dacDiem: ['Đã khứa nứt vỏ sẵn, tặng kèm dụng cụ', 'Giàu Omega-3 & khoáng chất', 'Sấy chín giòn rụm, bùi béo tự nhiên'],
    hinhAnh: 'https://images.unsplash.com/photo-1508746829417-e6f548d8d6ed?auto=format&fit=crop&w=1200&q=80',
    bieuTuong: Nut,
    mauNhan: '#A97A48',
    mauPhu: '#E5A93C',
    theTag: 'Đặc sản Lâm Hà nứt vỏ',
  },
]

// State quản lý Slide Trình Chiếu
const chuongHienTai = ref(0)
const dangChayTuDong = ref(true)
const tienDoSlide = ref(0)
let boDemSlide = null
const thoiGianSlide = 6000 // 6 giây mỗi slide

function batDauTuDong() {
  dungTuDong()
  tienDoSlide.value = 0
  const buoc = 100 / (thoiGianSlide / 50)
  boDemSlide = setInterval(() => {
    if (!dangChayTuDong.value) return
    tienDoSlide.value += buoc
    if (tienDoSlide.value >= 100) {
      tienDoSlide.value = 0
      chuongHienTai.value = (chuongHienTai.value + 1) % chuongDacSan.length
    }
  }, 50)
}

function dungTuDong() {
  if (boDemSlide) {
    clearInterval(boDemSlide)
    boDemSlide = null
  }
}

function chuyenSlide(index) {
  chuongHienTai.value = index
  tienDoSlide.value = 0
}

function slideKeTiep() {
  chuongHienTai.value = (chuongHienTai.value + 1) % chuongDacSan.length
  tienDoSlide.value = 0
}

function slideTruocDo() {
  chuongHienTai.value = (chuongHienTai.value - 1 + chuongDacSan.length) % chuongDacSan.length
  tienDoSlide.value = 0
}

function toggleTuDong() {
  dangChayTuDong.value = !dangChayTuDong.value
}

// Danh sách sản phẩm nổi bật
const sanPhamNoiBat = ref([])
const dangTaiSanPham = ref(true)
const sanPhamActiveIndex = ref(0)
const danhMucTab = ref('tat-ca')

const cacDanhMucTab = [
  { ma: 'tat-ca', ten: 'Tất cả đặc sản', icon: Sparkles },
  { ma: 'tra-da-lat', ten: 'Trà Đà Lạt', icon: Leaf },
  { ma: 'ca-phe-cau-dat', ten: 'Cà phê Cầu Đất', icon: Coffee },
  { ma: 'bot-matcha', ten: 'Bột Matcha & Thảo mộc', icon: Sparkles },
  { ma: 'trai-cay-say-mut', ten: 'Trái cây sấy & Mứt', icon: PackageCheck },
  { ma: 'hat-dinh-duong', ten: 'Hạt dinh dưỡng', icon: Nut },
]

const danhSachHienThi = computed(() => {
  if (danhMucTab.value === 'tat-ca') return sanPhamNoiBat.value
  return sanPhamNoiBat.value.filter((sp) => {
    const slug = sp.danhMucSlug || ''
    const ten = sp.danhMucTen?.toLowerCase() || ''
    if (danhMucTab.value === 'tra-da-lat') return slug.includes('tra') || ten.includes('trà')
    if (danhMucTab.value === 'ca-phe-cau-dat') return slug.includes('ca-phe') || ten.includes('cà phê')
    if (danhMucTab.value === 'bot-matcha') return slug.includes('matcha') || ten.includes('matcha')
    if (danhMucTab.value === 'trai-cay-say-mut') return slug.includes('say') || slug.includes('mut') || ten.includes('sấy') || ten.includes('mứt')
    if (danhMucTab.value === 'hat-dinh-duong') return slug.includes('hat') || ten.includes('hạt')
    return true
  })
})

// Thông báo thêm giỏ hàng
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

function cuonDenPhan(id) {
  const el = document.getElementById(id)
  if (el) {
    el.scrollIntoView({ behavior: 'smooth' })
  }
}

// Banner sản phẩm hiển thị liên tục thay đổi trên Hero (Auto-cycling Showcase)
const sanPhamBannerChay = [
  {
    ten: 'Hồng Chẻ Sấy Dẻo & Treo Gió',
    slug: 'hong-che-say-deo-tu-nhien',
    gia: '95.000 đ',
    tag: 'Đặc Sản Tiến Vua',
    vung: 'Đơn Dương • Sấy dẻo mật ngọt tự nhiên',
    hinhAnh: 'https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=800&q=80',
  },
  {
    ten: 'Cà Phê Arabica Cầu Đất Hảo Hạng',
    slug: 'ca-phe-culi-arabica-cau-dat',
    gia: '160.000 đ',
    tag: 'Bourbon 1.650m',
    vung: 'Xã Trạm Hành • Hương hoa quả thanh tao',
    hinhAnh: 'https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=800&q=80',
  },
  {
    ten: 'Trà Ô Long Cầu Đất & Atiso Thượng Hạng',
    slug: 'tra-o-long-cau-dat',
    gia: '85.000 đ',
    tag: 'Búp Ngậm Sương Sớm',
    vung: 'Trại Mát • Mát gan giải độc thanh lọc',
    hinhAnh: 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80',
  },
  {
    ten: 'Matcha Tencha Cối Đá Granite',
    slug: 'bot-matcha-nguyen-chat',
    gia: '120.000 đ',
    tag: 'Siêu Mịn Xanh Ngọc Bích',
    vung: 'Cầu Đất • Dồi dào EGCG chống oxy hóa',
    hinhAnh: 'https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=800&q=80',
  },
  {
    ten: 'Hạt Mắc Ca Lâm Hà Sấy Nứt Vỏ',
    slug: 'hat-mac-ca-lam-ha-nut-vo',
    gia: '145.000 đ',
    tag: 'Nữ Hoàng Các Loại Hạt',
    vung: 'Lâm Hà • Bùi béo giàu Omega-3',
    hinhAnh: 'https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=800&q=80',
  },
  {
    ten: 'Mít Sấy Giòn & Xoài Sấy Dẻo',
    slug: 'mit-say-gion-nguyen-mieng',
    gia: '48.000 đ',
    tag: 'Sấy Thăng Hoa Chân Không',
    vung: 'Đà Lạt • Giòn rụm không dầu mỡ',
    hinhAnh: 'https://images.unsplash.com/photo-1628088062854-d1870b4553da?auto=format&fit=crop&w=800&q=80',
  },
]

const bannerHienTaiIndex = ref(0)
let boDemBannerHero = null

function chuyenBannerHeroKeTiep() {
  bannerHienTaiIndex.value = (bannerHienTaiIndex.value + 1) % sanPhamBannerChay.length
}

function chonBannerHero(idx) {
  bannerHienTaiIndex.value = idx
}

onMounted(async () => {
  batDauTuDong()
  boDemBannerHero = setInterval(chuyenBannerHeroKeTiep, 3500)
  try {
    const res = await goiApi('/cong-khai/san-pham')
    const list = res?.duLieu?.content || res?.duLieu || []
    sanPhamNoiBat.value = list
  } catch (err) {
    console.warn('Lỗi tải sản phẩm nổi bật:', err)
  } finally {
    dangTaiSanPham.value = false
  }
})

onUnmounted(() => {
  dungTuDong()
  if (boDemBannerHero) clearInterval(boDemBannerHero)
})
</script>

<template>
  <div class="trang-chu-trinh-chieu">
    <!-- Thanh Thông Báo Giỏ Hàng Nổi (Toast) -->
    <Transition name="fade">
      <div v-if="thongBaoThem" class="thong-bao-noi-gio-hang">
        <div class="d-flex align-items-center gap-2">
          <CheckCircle2 :size="20" class="text-success" />
          <span class="fw-medium text-dark">{{ thongBaoThem }}</span>
        </div>
        <RouterLink to="/gio-hang" class="btn btn-sm nut-da-quy py-1 px-3 ms-3">
          Xem giỏ
        </RouterLink>
      </div>
    </Transition>

    <!-- MÀN 1: HERO STAGE - BÌNH MINH TRÊN ĐỈNH CAO NGUYÊN 1.500M -->
    <section id="man-1-hero" class="san-khau-hero position-relative overflow-hidden text-white d-flex align-items-center">
      <!-- Lớp hình ảnh nền & sương mờ -->
      <div class="anh-nen-hero" style="background-image: url('https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1920&q=80');"></div>
      <div class="lop-phu-dien-anh"></div>

      <!-- Hiệu ứng sương mù lơ lửng -->
      <div class="lop-suong-mu-chuyen-dong"></div>

      <div class="container position-relative py-5 z-2">
        <div class="row align-items-center g-5 min-vh-75">
          <div class="col-12 col-lg-7">
            <!-- Huy hiệu Vàng Dã Quỳ -->
            <div class="d-inline-flex align-items-center gap-2 huy-hieu-da-quy mb-4">
              <Sparkles :size="16" />
              <span>CAO NGUYÊN ĐÀ LẠT 1.500M • SƯƠNG PHỦ QUANH NĂM</span>
            </div>

            <h1 class="display-3 fw-bold tieu-de-trinh-chieu mb-4 lh-tight">
              Tinh hoa Đà Lạt <br />
              <span class="chu-nhan-da-quy">trong từng món quà</span>
            </h1>

            <p class="lead dong-gioi-thieu-hero mb-4 text-light-emerald">
              Hành trình thưởng thức đặc sản nguyên bản từ đỉnh đồi sương mù Cầu Đất đến thung lũng màu mỡ Đơn Dương.
              Đóng gói sạch, chuẩn vị cao nguyên, mua sắm COD tiện lợi không cần tài khoản.
            </p>

            <!-- Bộ nút hành động điện ảnh -->
            <div class="d-flex flex-wrap align-items-center gap-3 pt-2">
              <button @click="cuonDenPhan('man-2-chuong')" class="btn nut-da-quy py-3 px-4 fw-bold">
                <Compass :size="20" />
                <span>Khám phá 5 Vị Hương</span>
              </button>

              <RouterLink to="/san-pham" class="btn nut-kinh-suong py-3 px-4 fw-bold text-white">
                <span>Xem tất cả sản phẩm</span>
                <ArrowRight :size="18" />
              </RouterLink>
            </div>

            <!-- 3 Chỉ số tự hào cao nguyên -->
            <div class="row g-3 mt-4 pt-4 border-top border-light border-opacity-25">
              <div class="col-4">
                <div class="chi-so-cao-nguyen">
                  <span class="con-so fw-bold display-6">1.500m</span>
                  <small class="chu-giai d-block text-white-50">Độ cao khí hậu mát mẻ</small>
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
                  <small class="chu-giai d-block text-white-50">Đặt cọc • Kiểm tra khi nhận</small>
                </div>
              </div>
            </div>
          </div>

          <!-- Bên phải: Khung hình 3D thẻ đặc sản cao nguyên hiển thị liên tục thay đổi các sản phẩm -->
          <div class="col-12 col-lg-5">
            <div class="khung-trinh-dien-hero position-relative">
              <div class="the-anh-chinh-hero card border-0 overflow-hidden shadow-2xl position-relative">
                <!-- Vùng ảnh chuyển đổi liên tục giữa các sản phẩm -->
                <div class="vung-anh-banner-chay position-relative" style="height: 440px;">
                  <Transition name="fade-banner" mode="out-in">
                    <img
                      :key="bannerHienTaiIndex"
                      :src="sanPhamBannerChay[bannerHienTaiIndex].hinhAnh"
                      :alt="sanPhamBannerChay[bannerHienTaiIndex].ten"
                      class="img-fluid w-100 h-100 object-fit-cover anh-banner-active"
                    />
                  </Transition>

                  <!-- Nút chấm tròn chuyển banner -->
                  <div class="cac-cham-banner-hero position-absolute top-0 end-0 m-3 d-flex gap-1 z-3">
                    <button
                      v-for="(sp, idx) in sanPhamBannerChay"
                      :key="idx"
                      type="button"
                      class="cham-banner-item"
                      :class="{ 'kich-hoat': idx === bannerHienTaiIndex }"
                      :title="sp.ten"
                      @click="chonBannerHero(idx)"
                    ></button>
                  </div>

                  <!-- Thông tin nổi của sản phẩm đang chiếu -->
                  <div class="thong-tin-noi-anh p-4 position-absolute bottom-0 start-0 w-100 z-2">
                    <div class="d-flex align-items-center justify-content-between mb-2">
                      <span class="badge bg-warning text-dark px-3 py-1 fw-bold">
                        {{ sanPhamBannerChay[bannerHienTaiIndex].tag }}
                      </span>
                      <span class="badge bg-dark bg-opacity-75 text-warning fw-bold fs-6 font-monospace">
                        {{ sanPhamBannerChay[bannerHienTaiIndex].gia }}
                      </span>
                    </div>
                    <h3 class="h5 fw-bold text-white mb-1">
                      {{ sanPhamBannerChay[bannerHienTaiIndex].ten }}
                    </h3>
                    <p class="small text-white-50 mb-2">
                      {{ sanPhamBannerChay[bannerHienTaiIndex].vung }}
                    </p>
                    <RouterLink
                      :to="`/san-pham/${sanPhamBannerChay[bannerHienTaiIndex].slug}`"
                      class="btn btn-sm nut-da-quy py-1 px-3 d-inline-flex align-items-center gap-1"
                    >
                      <span>Xem chi tiết</span>
                      <ArrowRight :size="14" />
                    </RouterLink>
                  </div>
                </div>
              </div>

              <!-- Thẻ lơ lửng 1: Địa danh -->
              <div class="the-lo-lung the-dia-danh kinh-suong-mu-toi p-3 rounded-4 shadow-lg hieu-ung-lo-lung">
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
              <div class="the-lo-lung the-giao-hang kinh-suong-mu-toi p-3 rounded-4 shadow-lg" style="animation: lơLửngNhẹ 6s ease-in-out infinite 2s;">
                <div class="d-flex align-items-center gap-3">
                  <div class="bieu-tuong-nho bg-success text-white rounded-circle p-2">
                    <Truck :size="20" />
                  </div>
                  <div>
                    <strong class="d-block text-white small">Giao COD Toàn Quốc</strong>
                    <small class="text-white-50" style="font-size: 0.72rem;">Tự động đo km cước chuẩn</small>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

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
                <strong class="d-block small text-dark">Showroom Hải Phòng</strong>
                <span class="extra-small text-muted">118 Cát Bi, Q. Hải An</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- MÀN 2: BỘ TRÌNH CHIẾU ĐIỆN ẢNH — 5 VỊ HƯƠNG ĐẶC SẢN ĐÀ LẠT -->
    <section id="man-2-chuong" class="san-khau-chuong py-5 position-relative">
      <div class="container py-lg-4">
        <!-- Tiêu đề phân đoạn -->
        <div class="d-flex flex-column flex-md-row align-items-md-end justify-content-between mb-4 pb-2 border-bottom">
          <div>
            <div class="d-inline-flex align-items-center gap-2 text-uppercase fw-bold text-success small mb-2">
              <Compass :size="16" />
              <span>Chuyến Viễn Du Giác Quan</span>
            </div>
            <h2 class="display-6 fw-bold tieu-de-phan-doan mb-1">
              5 Chương Vị Hương Trứ Danh
            </h2>
            <p class="text-muted mb-0">
              Chạm vào từng nét đặc trưng của thiên nhiên cao nguyên Đà Lạt qua 5 dòng sản phẩm đóng gói.
            </p>
          </div>

          <!-- Nút điều khiển trình chiếu -->
          <div class="d-flex align-items-center gap-2 mt-3 mt-md-0">
            <button
              @click="toggleTuDong"
              class="btn btn-sm nut-dieu-khien-slide d-flex align-items-center gap-1"
              :class="dangChayTuDong ? 'active' : ''"
              title="Bật/Tắt tự động chạy slide"
            >
              <component :is="dangChayTuDong ? Pause : Play" :size="14" />
              <span>{{ dangChayTuDong ? 'Tự động' : 'Tạm dừng' }}</span>
            </button>
            <button @click="slideTruocDo" class="btn btn-sm nut-dieu-khien-slide" aria-label="Slide trước">
              <ArrowLeft :size="16" />
            </button>
            <button @click="slideKeTiep" class="btn btn-sm nut-dieu-khien-slide" aria-label="Slide tiếp">
              <ArrowRight :size="16" />
            </button>
          </div>
        </div>

        <!-- Thanh Tab 5 Chương có Progress Bar -->
        <div class="thanh-tab-chuong mb-4">
          <div class="row g-2">
            <div
              v-for="(chuong, idx) in chuongDacSan"
              :key="chuong.id"
              class="col"
            >
              <button
                @click="chuyenSlide(idx)"
                class="the-tab-chuong w-100 text-start p-3 position-relative border-0"
                :class="chuongHienTai === idx ? 'active-tab' : ''"
              >
                <!-- Thanh tiến trình tự động chạy -->
                <div
                  v-if="chuongHienTai === idx && dangChayTuDong"
                  class="thanh-tien-do-chay"
                  :style="{ width: tienDoSlide + '%' }"
                ></div>

                <div class="d-flex align-items-center gap-2 mb-1">
                  <component :is="chuong.bieuTuong" :size="18" :style="{ color: chuongHienTai === idx ? chuong.mauNhan : '#66736b' }" />
                  <span class="chuong-stt fw-bold" :style="{ color: chuongHienTai === idx ? chuong.mauNhan : '#66736b' }">0{{ idx + 1 }}</span>
                </div>
                <strong class="ten-tab-chuong d-block text-truncate">{{ chuong.ten }}</strong>
              </button>
            </div>
          </div>
        </div>

        <!-- VÙNG HIỂN THỊ NỘI DUNG SLIDE CHƯƠNG ĐẶC SẢN -->
        <div class="man-chieu-chinh card border-0 shadow-xl overflow-hidden rounded-4">
          <Transition name="slide-fade" mode="out-in">
            <div
              :key="chuongHienTai"
              class="row g-0 align-items-stretch"
            >
              <!-- Cột Ảnh Lớn Trình Chiếu Điện Ảnh -->
              <div class="col-12 col-lg-7 position-relative khung-anh-slide">
                <img
                  :src="chuongDacSan[chuongHienTai].hinhAnh"
                  :alt="chuongDacSan[chuongHienTai].ten"
                  class="img-fluid w-100 h-100 object-fit-cover anh-slide-chuyen-dong"
                  style="min-height: 480px; max-height: 560px;"
                />
                <div class="lop-gradient-slide"></div>

                <!-- Thẻ huy hiệu trên ảnh -->
                <div class="position-absolute top-0 start-0 m-4 d-flex flex-column gap-2">
                  <span class="badge text-dark fw-bold px-3 py-2 rounded-pill shadow-sm bg-warning">
                    {{ chuongDacSan[chuongHienTai].theTag }}
                  </span>
                  <span class="badge text-white px-3 py-1 rounded-pill bg-dark bg-opacity-75">
                    {{ chuongDacSan[chuongHienTai].vungDat }}
                  </span>
                </div>

                <!-- Thông số chỉ báo dưới ảnh -->
                <div class="position-absolute bottom-0 start-0 m-4 text-white z-2">
                  <span class="text-uppercase small tracking-wide opacity-75">Chương 0{{ chuongHienTai + 1 }} / 05</span>
                  <h3 class="display-6 fw-bold mb-0 text-white">{{ chuongDacSan[chuongHienTai].danhHieu }}</h3>
                </div>
              </div>

              <!-- Cột Nội Dung & Trải Nghiệm Thưởng Thức -->
              <div class="col-12 col-lg-5 p-4 p-xl-5 d-flex flex-column justify-content-between bg-white">
                <div>
                  <div class="d-flex align-items-center gap-2 mb-2">
                    <component :is="chuongDacSan[chuongHienTai].bieuTuong" :size="24" :style="{ color: chuongDacSan[chuongHienTai].mauNhan }" />
                    <span class="text-uppercase small fw-bold" :style="{ color: chuongDacSan[chuongHienTai].mauNhan }">
                      {{ chuongDacSan[chuongHienTai].ten }}
                    </span>
                  </div>

                  <h3 class="h3 fw-bold text-dark mb-3">
                    {{ chuongDacSan[chuongHienTai].danhHieu }}
                  </h3>

                  <p class="text-muted mb-4 lead" style="font-size: 1rem; line-height: 1.7;">
                    {{ chuongDacSan[chuongHienTai].moTaChiTiet }}
                  </p>

                  <!-- 3 Điểm nhấn đặc trưng -->
                  <div class="danh-sach-dac-diem mb-4">
                    <div
                      v-for="(diem, dIdx) in chuongDacSan[chuongHienTai].dacDiem"
                      :key="dIdx"
                      class="d-flex align-items-center gap-2 mb-2"
                    >
                      <CheckCircle2 :size="18" class="text-success flex-shrink-0" />
                      <span class="small text-secondary fw-medium">{{ diem }}</span>
                    </div>
                  </div>
                </div>

                <!-- Nút chuyển tới sản phẩm dòng này -->
                <div class="pt-3 border-top d-flex align-items-center justify-content-between flex-wrap gap-2">
                  <RouterLink
                    :to="`/san-pham?danhMuc=${chuongDacSan[chuongHienTai].slug}`"
                    class="btn nut-chinh px-4 py-2 fw-bold d-inline-flex align-items-center gap-2"
                  >
                    <span>Khám phá các sản phẩm {{ chuongDacSan[chuongHienTai].ten }}</span>
                    <ArrowRight :size="16" />
                  </RouterLink>

                  <small class="text-muted fst-italic">Hương vị nguyên bản Đà Lạt</small>
                </div>
              </div>
            </div>
          </Transition>
        </div>
      </div>
    </section>

    <!-- MÀN 3: SÀN DIỄN ĐẶC SẢN TIÊU BIỂU (SPECIALTY SHOWCASE REEL) -->
    <section id="man-3-san-pham" class="san-khau-san-pham py-5 bg-white border-top border-bottom">
      <div class="container py-lg-4">
        <div class="d-flex align-items-end justify-content-between mb-4 flex-wrap gap-3">
          <div>
            <div class="d-inline-flex align-items-center gap-2 text-uppercase fw-bold text-success small mb-1">
              <Sparkles :size="16" />
              <span>Sản Phẩm Đóng Gói Sẵn Sàng</span>
            </div>
            <h2 class="display-6 fw-bold tieu-de-phan-doan mb-0">
              Sàn Diễn Đặc Sản Tiêu Biểu & Phong Phú
            </h2>
            <p class="text-muted small mb-0 mt-1">Tuyển chọn các dòng Trà, Cà phê Cầu Đất, Trái cây sấy & Hạt dinh dưỡng chất lượng cao</p>
          </div>

          <div class="d-flex align-items-center gap-2">
            <RouterLink to="/san-pham" class="btn nut-phu btn-sm d-inline-flex align-items-center gap-1">
              <span>Xem toàn bộ danh mục</span>
              <ArrowRight :size="16" />
            </RouterLink>
          </div>
        </div>

        <!-- Thanh Tab Bộ Lọc Danh Mục Phong Cách DaLaVi -->
        <div class="d-flex align-items-center gap-2 overflow-auto pb-2 mb-4 thanh-tab-danh-muc">
          <button
            v-for="dm in cacDanhMucTab"
            :key="dm.ma"
            type="button"
            class="btn btn-sm rounded-pill px-3 py-2 text-nowrap d-inline-flex align-items-center gap-2 border"
            :class="danhMucTab === dm.ma ? 'btn-success text-white fw-bold shadow-sm' : 'btn-outline-secondary'"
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
        <div v-else class="row g-4">
          <div
            v-for="sp in danhSachHienThi"
            :key="sp.id"
            class="col-12 col-sm-6 col-lg-3"
          >
            <div class="card h-100 the-san-pham-slide card-bo-goc border-0 shadow-sm overflow-hidden">
              <div class="position-relative bg-light">
                <img
                  :src="sp.anhDaiDien || 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=500&q=80'"
                  :alt="sp.ten"
                  class="card-img-top object-fit-cover"
                  style="height: 220px;"
                  loading="lazy"
                  @error="$event.target.src = 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=500&q=80'"
                />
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
                      @click="themNhanhVaoGio(sp)"
                      class="btn btn-sm btn-outline-success p-2 rounded-circle"
                      title="Thêm nhanh vào giỏ hàng"
                      aria-label="Thêm nhanh vào giỏ hàng"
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

    <!-- MÀN 4: 4 CỘT MỐC AN TÂM (TRỰC TIẾP TỪ NÔNG TRẠI ĐẾN TAY BẠN) -->
    <section id="man-4-an-tam" class="san-khau-an-tam py-5 position-relative">
      <div class="container py-lg-4">
        <div class="text-center mb-5">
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
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative">
              <div class="con-so-buoc">01</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <Truck :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Giao COD Toàn Quốc</h3>
              <p class="small text-muted mb-0">
                Không yêu cầu tạo tài khoản hay đặt cọc trước. Tính phí tự động theo khoảng cách km từ kho Đà Lạt.
              </p>
            </div>
          </div>

          <!-- Cột mốc 2 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative">
              <div class="con-so-buoc">02</div>
              <div class="bieu-tuong-buoc mx-auto mb-3 bg-light-emerald text-success">
                <ShieldCheck :size="28" />
              </div>
              <h3 class="h6 fw-bold mb-2">Chuẩn Vệ Sinh ATTP</h3>
              <p class="small text-muted mb-0">
                100% nông sản có nguồn gốc xuất xứ rõ ràng, đóng gói đạt chuẩn vệ sinh an toàn thực phẩm.
              </p>
            </div>
          </div>

          <!-- Cột mốc 3 -->
          <div class="col-12 col-md-6 col-lg-3">
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative">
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
            <div class="the-cot-moc the-noi-dung p-4 h-100 text-center position-relative">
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

    <!-- MÀN 4.5: HỢP TÁC ĐẠI LÝ & GÓC CẨM NANG NÔNG SẢN CAO NGUYÊN (PHONG CÁCH DALAVI) -->
    <section class="san-khau-dalavi py-5 bg-white border-top border-bottom">
      <div class="container py-lg-4">
        <div class="row g-4 align-items-stretch">
          <!-- Cột 1: Mời hợp tác Đại lý & Nhà phân phối -->
          <div class="col-12 col-lg-6">
            <div class="card border-0 shadow-sm p-4 p-md-5 rounded-4 h-100 the-dalavi-daily d-flex flex-column justify-content-between text-white">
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
                <RouterLink to="/dai-ly" class="btn nut-da-quy py-2 px-4 fw-bold d-inline-flex align-items-center gap-2">
                  <span>Tìm hiểu chính sách Đại lý</span>
                  <ArrowRight :size="16" />
                </RouterLink>
              </div>
            </div>
          </div>

          <!-- Cột 2: Cẩm nang ẩm thực & Phân biệt đặc sản chính gốc -->
          <div class="col-12 col-lg-6">
            <div class="card border-0 shadow-sm p-4 p-md-5 rounded-4 h-100 the-dalavi-blog d-flex flex-column justify-content-between">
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

    <!-- MÀN 5: GRAND FINALE — LỜI MỜI GỌI TỪ CAO NGUYÊN HOÀNG HÔN -->
    <section id="man-5-loi-moi" class="san-khau-cta py-5 text-white position-relative overflow-hidden">
      <div class="anh-nen-cta" style="background-image: url('https://images.unsplash.com/photo-1519681393784-d120267933ba?auto=format&fit=crop&w=1920&q=80');"></div>
      <div class="lop-phu-cta"></div>

      <div class="container position-relative py-5 text-center z-2">
        <div class="mx-auto" style="max-width: 720px;">
          <span class="badge text-uppercase px-3 py-2 huy-hieu-da-quy mb-3">
            Mang Hương Vị Đà Lạt Về Bàn Trà Của Bạn
          </span>

          <h2 class="display-5 fw-bold mb-3">
            Sẵn Sàng Chọn Món Quà Cao Nguyên Ý Nghĩa?
          </h2>

          <p class="lead text-light-emerald mb-4">
            Từ những búp trà xanh thanh nhiệt đến hạt cà phê Arabica Cầu Đất rang mộc,
            NutriDaLat trao gửi trọn vẹn tình cảm và hương sắc Đà Lạt đến người thân và đối tác của bạn.
          </p>

          <div class="d-flex flex-wrap justify-content-center gap-3">
            <RouterLink to="/san-pham" class="btn nut-da-quy py-3 px-5 fw-bold fs-6">
              <span>Bắt đầu chọn đặc sản ngay</span>
              <ArrowRight :size="18" />
            </RouterLink>

            <RouterLink to="/lien-he" class="btn nut-kinh-suong py-3 px-4 fw-bold text-white">
              <span>Liên hệ tư vấn quà biếu</span>
            </RouterLink>
          </div>
        </div>
      </div>
    </section>
  </div>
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
  min-height: 85vh;
  background-color: #193b29;
}

.anh-nen-hero {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transform: scale(1.03);
  filter: brightness(0.7) contrast(1.1);
  transition: transform 10s ease;
}

.lop-phu-dien-anh {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(25, 59, 41, 0.94) 0%,
    rgba(36, 79, 56, 0.85) 50%,
    rgba(75, 56, 76, 0.78) 100%
  );
}

.lop-suong-mu-chuyen-dong {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 20% 50%, rgba(255, 255, 255, 0.12) 0%, transparent 60%);
  animation: trôiSươngMù 12s ease-in-out infinite alternate;
  pointer-events: none;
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

.cac-cham-banner-hero {
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(4px);
  padding: 4px 8px;
  border-radius: 20px;
}

.cham-banner-item {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.8);
  background: rgba(255, 255, 255, 0.4);
  padding: 0;
  cursor: pointer;
  transition: all 0.25s ease;
}

.cham-banner-item.kich-hoat {
  background: var(--mau-vang-da-quy);
  border-color: var(--mau-vang-da-quy);
  width: 20px;
  border-radius: 5px;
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

.thong-tin-noi-anh {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.9) 0%, transparent 100%);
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

/* MÀN 2: 5 CHƯƠNG ĐẶC SẢN ĐIỆN ẢNH */
.san-khau-chuong {
  background-color: var(--mau-kem-sang);
}

.tieu-de-phan-doan {
  color: var(--mau-xanh-thong);
  font-weight: 800;
}

.nut-dieu-khien-slide {
  background-color: white;
  border: 1px solid var(--mau-vien);
  color: var(--mau-chu-chinh);
  border-radius: var(--bo-goc-tron);
  padding: 6px 12px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.nut-dieu-khien-slide:hover,
.nut-dieu-khien-slide.active {
  background-color: var(--mau-xanh-thong);
  color: white;
  border-color: var(--mau-xanh-thong);
}

/* Tab 5 chương */
.thanh-tab-chuong {
  overflow-x: auto;
}

.the-tab-chuong {
  background-color: white;
  border-radius: var(--bo-goc-vua);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.the-tab-chuong:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.08);
}

.the-tab-chuong.active-tab {
  background-color: #f1ede3;
  border: 1px solid rgba(36, 79, 56, 0.2) !important;
  box-shadow: 0 6px 20px rgba(36, 79, 56, 0.12);
}

.thanh-tien-do-chay {
  position: absolute;
  bottom: 0;
  left: 0;
  height: 3px;
  background: linear-gradient(to right, var(--mau-xanh-thong), var(--mau-vang-da-quy));
  transition: width 0.05s linear;
}

.ten-tab-chuong {
  font-size: 0.88rem;
  color: var(--mau-chu-chinh);
}

/* Màn chiếu chính */
.man-chieu-chinh {
  background-color: white;
  min-height: 500px;
}

.khung-anh-slide {
  overflow: hidden;
}

.anh-slide-chuyen-dong {
  transition: transform 8s ease;
}

.man-chieu-chinh:hover .anh-slide-chuyen-dong {
  transform: scale(1.05);
}

.lop-gradient-slide {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0.3) 0%,
    transparent 40%,
    rgba(0, 0, 0, 0.85) 100%
  );
}

/* MÀN 3: SẢN PHẨM TIÊU BIỂU */
.san-khau-san-pham {
  background-color: white;
}

.the-san-pham-slide {
  transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1), box-shadow 0.3s ease;
  border-radius: var(--bo-goc-vua);
}

.the-san-pham-slide:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 36px rgba(25, 59, 41, 0.12) !important;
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

/* MÀN 5: CTA HOÀNG HÔN */
.san-khau-cta {
  min-height: 60vh;
  background-color: var(--mau-tim-hoang-hon);
  display: flex;
  align-items: center;
}

.anh-nen-cta {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  filter: brightness(0.4) contrast(1.2);
}

.lop-phu-cta {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(25, 59, 41, 0.92) 0%,
    rgba(75, 56, 76, 0.85) 60%,
    rgba(36, 79, 56, 0.9) 100%
  );
}

/* Transition Animations */
.slide-fade-enter-active {
  transition: all 0.4s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from {
  transform: translateX(20px);
  opacity: 0;
}

.slide-fade-leave-to {
  transform: translateX(-20px);
  opacity: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
