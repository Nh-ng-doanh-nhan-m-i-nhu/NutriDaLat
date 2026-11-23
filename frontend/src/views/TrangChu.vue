<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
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
  Phone,
  ThumbsUp,
  Heart,
  Award,
  ShieldAlert,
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

const danhMucDacSan = [
  { ten: 'Trà Đà Lạt & Atiso', slug: 'tra-da-lat', anh: '/images/tach-tra-cao-nguyen.jpg' },
  { ten: 'Cà phê Cầu Đất', slug: 'ca-phe-cau-dat', anh: '/images/ca-phe-phin-cau-dat.jpg' },
  { ten: 'Bột Matcha Cối Đá', slug: 'bot-matcha', anh: '/images/matcha.jpg' },
  { ten: 'Trái cây sấy & Hồng treo gió', slug: 'trai-cay-say-mut', anh: '/images/hong-treo-gio-dalatfarm.jpg' },
  { ten: 'Hạt dinh dưỡng', slug: 'hat-dinh-duong', anh: '/images/hat-macca-dalatfarm.jpg' },
]

// Phản hồi thực tế từ khách hàng thưởng thức đặc sản NutriDaLat
const danhGiaKhachHang = [
  {
    id: 1,
    ten: 'Chị Thu Hà',
    khuVuc: 'Hà Nội',
    loaiSanPham: 'Hồng chẻ sấy dẻo & Hồng treo gió Đơn Dương',
    noiDung: 'Hồng treo gió dẻo quánh, mật tươm thơm lừng không bị ngọt gắt của đường. Thích nhất là được mở thùng đồng kiểm trước khi trả tiền cho bưu tá, đóng gói hút chân không rất cẩn thận!',
    soSao: 5,
    ngay: 'Đã mua hàng COD',
    avatar: 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=120&q=80',
  },
  {
    id: 2,
    ten: 'Anh Minh Quân',
    khuVuc: 'TP. Hồ Chí Minh',
    loaiSanPham: 'Cà phê Arabica Cầu Đất hảo hạng',
    noiDung: 'Cà phê rang mộc chuẩn gu, mở gói ra thơm nồng hương hoa quả sương sớm. Vị chua thanh dễ chịu, hậu vị ngọt kéo dài. Hệ thống tính cước theo khoảng cách rất rõ ràng và chuẩn xác.',
    soSao: 5,
    ngay: 'Đã mua hàng COD',
    avatar: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=120&q=80',
  },
  {
    id: 3,
    ten: 'Cô Mai Lan',
    khuVuc: 'Đà Nẵng',
    loaiSanPham: 'Trà Atiso búp sương & Bột Matcha Tencha',
    noiDung: 'Trà Atiso thanh nhiệt mát gan uống mỗi sáng rất dễ chịu. Đặt hàng COD cực kỳ tiện vì không bắt buộc tạo tài khoản hay thẻ phiền phức, kiểm tra đúng hàng rồi mới đưa tiền.',
    soSao: 5,
    ngay: 'Đã mua hàng COD',
    avatar: 'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=120&q=80',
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
  if (danhMucTab.value !== 'tat-ca') {
    return sanPhamNoiBat.value.filter(sp => sp.danhMucSlug === danhMucTab.value).slice(0, 8)
  }
  const sanPhamTheoDanhMuc = danhMucDacSan
    .map(dm => sanPhamNoiBat.value.find(sp => sp.danhMucSlug === dm.slug))
    .filter(Boolean)
  const sanPhamConLai = sanPhamNoiBat.value.filter(sp => !sanPhamTheoDanhMuc.includes(sp))
  return [...sanPhamTheoDanhMuc, ...sanPhamConLai].slice(0, 8)
})

const sanPhamHong = computed(() => sanPhamNoiBat.value.find(sp => sp.slug === 'hong-treo-gio-cong-nghe-nhat-ban'))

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

onMounted(async () => {
  const giamChuyenDong = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  dangChayTuDong.value = !giamChuyenDong
  batDauTuDong()
  boDemBannerHero = setInterval(() => {
    if (dangChayTuDong.value) chuyenBannerHeroKeTiep()
  }, 3500)
  try {
    const res = await goiApi('/cong-khai/san-pham?kichThuoc=48')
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
      <div v-if="thongBaoThem" class="thong-bao-noi-gio-hang shadow-lg">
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
          <h1 id="slogan">Cao nguyên<br />trong từng <em>món quà</em></h1>
          <p class="mo-ta-bia">Hành trình thưởng thức đặc sản nguyên bản từ đỉnh đồi sương mù Cầu Đất đến thung lũng màu mỡ Đơn Dương.</p>
          <div class="nut-bia">
            <RouterLink to="/san-pham" class="btn nut-chinh">Khám phá đặc sản <ArrowRight :size="17" /></RouterLink>
            <RouterLink to="/gioi-thieu" class="btn nut-phu">Về NutriDaLat</RouterLink>
          </div>
          <ul class="thong-tin-bia list-unstyled mb-0">
            <li><Truck :size="17" /> Giao hàng toàn quốc</li>
            <li><ShoppingBag :size="17" /> Đặt hàng không cần tài khoản</li>
          </ul>
        </div>
        <div class="anh-bia">
          <div class="khung-anh-rung">
            <img src="/images/rung-cao-nguyen.jpg" width="1600" height="1066" alt="Nắng xuyên qua lối đi trong rừng cao nguyên" fetchpriority="high" />
          </div>
          <span class="dau-la-bia" aria-hidden="true"><Leaf :size="30" :stroke-width="1.4" /></span>
          <RouterLink v-if="sanPhamHong" class="goi-y-bia" :to="'/san-pham/' + sanPhamHong.slug">
            <img src="/images/hong-treo-gio-dalatfarm.jpg" width="60" height="60" alt="" />
            <span><strong>Hồng treo gió Đà Lạt</strong><small>{{ dinhDangTienVnd(sanPhamHong.giaThapNhat || sanPhamHong.giaTu) }}</small></span>
            <ArrowRight :size="15" aria-hidden="true" />
          </RouterLink>
        </div>
      </div>
    </section>

    <nav class="dieu-huong-dac-san" aria-label="Nhóm đặc sản">
      <div class="container">
        <RouterLink v-for="dm in danhMucDacSan" :key="dm.slug" :to="{ path: '/san-pham', query: { danhMuc: dm.slug } }">{{ dm.ten }}</RouterLink>
      </div>
    </nav>
    <section class="khu-danh-muc py-5" aria-labelledby="tieu-de-danh-muc">
      <div class="container">
        <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4 reveal">
          <h2 id="tieu-de-danh-muc" class="tieu-de-phan-doan mb-0">5 dòng đặc sản Đà Lạt tuyển chọn</h2>
          <RouterLink to="/san-pham" class="lien-ket-danh-muc">Xem tất cả <ArrowRight :size="16" /></RouterLink>
        </div>
        <div class="luoi-danh-muc">
          <RouterLink
            v-for="(dm, idx) in danhMucDacSan" :key="dm.slug"
            :to="{ path: '/san-pham', query: { danhMuc: dm.slug } }"
            class="muc-danh-muc reveal" :style="{ '--d': idx }"
          >
            <span class="anh-danh-muc"><img :src="dm.anh" alt="" width="128" height="128" loading="lazy" /></span>
            <strong>{{ dm.ten }}</strong>
          </RouterLink>
        </div>
      </div>
    </section>

    <!-- MÀN 3: SÀN DIỄN ĐẶC SẢN TIÊU BIỂU (SPECIALTY SHOWCASE REEL) -->
    <section id="man-3-san-pham" class="san-khau-san-pham py-5 border-top border-bottom">
      <div class="container py-lg-4">
        <div class="d-flex align-items-end justify-content-between mb-4 flex-wrap gap-3 reveal">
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
        <p v-else-if="!danhSachHienThi.length" class="text-muted">Chưa có sản phẩm trong nhóm này.</p>
        <div v-else class="row g-3 g-md-4">
          <div
            v-for="sp in danhSachHienThi"
            :key="sp.id"
            class="col-6 col-lg-3"
          >
            <div
              class="card h-100 the-san-pham-slide card-bo-goc overflow-hidden card-hover-lift"
            >
              <div class="position-relative bg-light zoom-anh-hover">
                <img
                  :src="sp.anhDaiDien || danhMucDacSan.find(dm => dm.slug === sp.danhMucSlug)?.anh || '/images/tach-tra-cao-nguyen.jpg'"
                  :alt="sp.ten"
                  class="card-img-top anh-san-pham-trang-chu"
                  loading="lazy"
                  @error="$event.target.src = danhMucDacSan.find(dm => dm.slug === sp.danhMucSlug)?.anh || '/images/tach-tra-cao-nguyen.jpg'"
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
                <div class="d-flex align-items-center gap-1 text-warning small mb-1">
                  <Star :size="13" class="fill-warning text-warning" />
                  <Star :size="13" class="fill-warning text-warning" />
                  <Star :size="13" class="fill-warning text-warning" />
                  <Star :size="13" class="fill-warning text-warning" />
                  <Star :size="13" class="fill-warning text-warning" />
                  <span class="text-muted extra-small ms-1">5.0 (Chính gốc)</span>
                </div>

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

    <!-- MÀN 1: HERO STAGE - BÌNH MINH TRÊN ĐỈNH CAO NGUYÊN 1.500M -->
    <section id="cau-chuyen-cao-nguyen" class="san-khau-hero position-relative overflow-hidden text-white d-flex align-items-center">
      <!-- Lớp hình ảnh nền & sương mờ -->
      <div class="anh-nen-hero" style="background-image: url('https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1920&q=80');"></div>
      <div class="lop-phu-dien-anh"></div>

      <!-- Hiệu ứng sương mù lơ lửng -->
      <div class="lop-suong-mu-chuyen-dong"></div>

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

          <!-- Bên phải: Khung hình 3D thẻ đặc sản cao nguyên hiển thị liên tục thay đổi các sản phẩm -->
          <div class="col-12 col-lg-5 reveal-right">
            <div class="khung-trinh-dien-hero position-relative">
              <div class="the-anh-chinh-hero card border-0 overflow-hidden shadow-2xl position-relative">
                <div class="vung-anh-banner-chay position-relative" style="height: 440px;">
                  <Transition name="fade-banner" mode="out-in">
                    <img
                      :key="bannerHienTaiIndex"
                      :src="sanPhamBannerChay[bannerHienTaiIndex].hinhAnh"
                      :alt="sanPhamBannerChay[bannerHienTaiIndex].ten"
                      class="img-fluid w-100 h-100 object-fit-cover anh-banner-active"
                    />
                  </Transition>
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
                    <small class="text-white-50" style="font-size: 0.72rem;">Đồng kiểm 100% khi nhận</small>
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
                <strong class="d-block small text-dark">Địa chỉ</strong>
                <span class="extra-small text-muted">118 Cát Bi, Q. Hải An</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- DẢI MARQUEE CHẠY LIÊN TỤC CAM KẾT MỘC & COD ĐỒNG KIỂM (FITFOOD MOTION STYLE) -->
    <div class="khung-marquee-chay py-2 bg-dark text-white border-bottom position-relative z-2">
      <div class="duong-chay-marquee d-flex align-items-center gap-4 text-nowrap small">
        <span class="d-inline-flex align-items-center gap-2">
          <Leaf :size="15" class="text-warning" />
          <span>100% Nông Sản Mộc Cao Nguyên 1.500m</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Truck :size="15" class="text-warning" />
          <span>Giao Hàng COD Toàn Quốc — Đồng Kiểm 100% Trước Khi Trả Tiền</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Sparkles :size="15" class="text-warning" />
          <span>Hồng Treo Gió Đơn Dương & Cà Phê Arabica Cầu Đất Hảo Hạng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <ShieldCheck :size="15" class="text-warning" />
          <span>Đạt Chuẩn VSATTP & OCOP Lâm Đồng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <RotateCcw :size="15" class="text-warning" />
          <span>Đổi Trả Miễn Phí Trong 7 Ngày Nếu Hư Hỏng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Phone :size="15" class="text-warning" />
          <span>Hotline CSKH: 0388.880.701</span>
        </span>
        <span class="text-white-50">•</span>

        <!-- Lặp lại track để chạy vô tận mượt mà -->
        <span class="d-inline-flex align-items-center gap-2">
          <Leaf :size="15" class="text-warning" />
          <span>100% Nông Sản Mộc Cao Nguyên 1.500m</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Truck :size="15" class="text-warning" />
          <span>Giao Hàng COD Toàn Quốc — Đồng Kiểm 100% Trước Khi Trả Tiền</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Sparkles :size="15" class="text-warning" />
          <span>Hồng Treo Gió Đơn Dương & Cà Phê Arabica Cầu Đất Hảo Hạng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <ShieldCheck :size="15" class="text-warning" />
          <span>Đạt Chuẩn VSATTP & OCOP Lâm Đồng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <RotateCcw :size="15" class="text-warning" />
          <span>Đổi Trả Miễn Phí Trong 7 Ngày Nếu Hư Hỏng</span>
        </span>
        <span class="text-white-50">•</span>
        <span class="d-inline-flex align-items-center gap-2">
          <Phone :size="15" class="text-warning" />
          <span>Hotline CSKH: 0388.880.701</span>
        </span>
      </div>
    </div>

    <!-- MÀN 2: BỘ TRÌNH CHIẾU ĐIỆN ẢNH — 5 VỊ HƯƠNG ĐẶC SẢN ĐÀ LẠT -->
    <section id="man-2-chuong" class="san-khau-chuong py-5 position-relative">
      <div class="container py-lg-4">
        <!-- Tiêu đề phân đoạn -->
        <div class="d-flex flex-column flex-md-row align-items-md-end justify-content-between mb-4 pb-2 border-bottom reveal">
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
        <div class="thanh-tab-chuong mb-4 reveal">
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
        <div class="man-chieu-chinh card border-0 shadow-xl overflow-hidden rounded-4 reveal">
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
                    class="btn nut-chinh px-4 py-2 fw-bold d-inline-flex align-items-center gap-2 btn-shine"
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

    <section class="khoi-thuong-hieu py-5" aria-labelledby="tieu-de-thuong-hieu">
      <div class="container">
        <div class="row align-items-center g-4">
          <div class="col-12 col-md-6 reveal">
            <div class="vung-logo-gioi-thieu"><LogoNutriDaLat class="logo-gioi-thieu" /></div>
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
    <section class="san-khau-danh-gia py-5 bg-white border-top border-bottom">
      <div class="container py-lg-4">
        <div class="text-center mb-5 reveal">
          <div class="d-inline-flex align-items-center gap-2 text-uppercase fw-bold text-success small mb-2">
            <Heart :size="16" class="text-danger" />
            <span>Tiếng Nói Khách Hàng</span>
          </div>
          <h2 class="display-6 fw-bold tieu-de-phan-doan mb-2">
            Cảm Nhận Từ Khách Hàng Yêu Mộc
          </h2>
          <p class="text-muted mx-auto" style="max-width: 600px;">
            Những chia sẻ chân thật từ những người yêu trà, mê cà phê Cầu Đất và thích đặc sản sạch Đà Lạt trên khắp cả nước.
          </p>
        </div>

        <div class="row g-4">
          <div
            v-for="(dg, idx) in danhGiaKhachHang"
            :key="dg.id"
            class="col-12 col-md-4"
          >
            <div
              class="card h-100 p-4 border-0 shadow-sm rounded-4 the-danh-gia-kh card-hover-lift reveal"
              :style="{ '--d': idx + 1 }"
            >
              <div class="d-flex align-items-center gap-1 text-warning mb-3">
                <Star v-for="s in dg.soSao" :key="s" :size="16" class="fill-warning text-warning" />
              </div>

              <p class="text-dark small mb-4 flex-grow-1" style="line-height: 1.7;">
                "{{ dg.noiDung }}"
              </p>

              <div class="pt-3 border-top d-flex align-items-center gap-3">
                <img
                  :src="dg.avatar"
                  :alt="dg.ten"
                  class="rounded-circle object-fit-cover shadow-sm"
                  width="44"
                  height="44"
                />
                <div>
                  <strong class="d-block text-dark small">{{ dg.ten }}</strong>
                  <span class="extra-small text-muted">{{ dg.khuVuc }} • {{ dg.ngay }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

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
:global([data-theme="dark"]) .san-khau-chuong,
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
:global([data-theme="dark"]) .the-tab-chuong,
:global([data-theme="dark"]) .the-dalavi-blog,
:global([data-theme="dark"]) .the-danh-gia-kh {
  background-color: var(--mau-trang) !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: var(--mau-chu-chinh) !important;
}

:global([data-theme="dark"]) .the-tab-chuong.active-tab {
  background-color: #24352b !important;
  border-color: rgba(229, 169, 60, 0.4) !important;
}

:global([data-theme="dark"]) .bg-light-emerald {
  background-color: rgba(36, 79, 56, 0.25) !important;
  color: #70d19b !important;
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
  background: radial-gradient(ellipse at 12% 20%, #e5e8d876, transparent 55%), #f8f5ec;
  color: #193b29;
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
  font: 500 clamp(2.5rem, 5.1vw, 5.15rem)/1.06 Georgia, serif;
  letter-spacing: -.05em;
  margin: .75rem 0 1.25rem;
}

.bia-cao-nguyen h1 em { color: #41684f; white-space: nowrap; }

.mo-ta-bia { max-width: 26rem; color: #4b6053; line-height: 1.75; }
.nut-bia { display: flex; flex-wrap: wrap; gap: .75rem; margin-block: 1.6rem; }
.nut-bia .nut-phu { border-color: #244f38; color: #244f38; background: transparent; }
.nut-bia .nut-phu:hover { background: #e8eadd; }
.nut-bia a { display: inline-flex; align-items: center; gap: .6rem; padding: .72rem 1.15rem; border-radius: 6px; }
.thong-tin-bia { display: flex; flex-wrap: wrap; gap: .6rem 1.2rem; color: #4b6053; font-size: .8rem; }
.thong-tin-bia li { display: flex; align-items: center; gap: .4rem; }

.anh-bia {
  position: relative;
  min-width: 0;
  margin: 0 26px 0 25px;
  aspect-ratio: 1.13;
}

.anh-bia::before {
  content: '';
  position: absolute;
  inset: 12px -14px -12px 14px;
  border: 1px solid #b08d5b;
  border-radius: 50% 50% 12px 12px / 44% 44% 12px 12px;
}

.khung-anh-rung {
  position: absolute;
  inset: 0;
  border-radius: 50% 50% 12px 12px / 44% 44% 12px 12px;
  overflow: hidden;
  background: #244f38;
  box-shadow: 0 14px 35px #193b291c;
}

.khung-anh-rung img { width: 100%; height: 100%; object-fit: cover; object-position: 44% center; }
.dau-la-bia {
  position: absolute;
  top: 8%;
  right: -23px;
  display: grid;
  place-items: center;
  width: clamp(3.2rem, 6.4vw, 5.2rem);
  aspect-ratio: 1;
  border-radius: 50%;
  border: 5px solid #f8f5ec;
  background: #e7c487;
  color: #193b29;
}

.goi-y-bia {
  position: absolute;
  bottom: 6%;
  left: -24px;
  display: flex;
  align-items: center;
  gap: .65rem;
  background: #fffefa;
  border: 1px solid #e8dfcd;
  border-radius: 10px;
  box-shadow: 0 8px 24px #193b2920;
  padding: .55rem .75rem .55rem .55rem;
  color: #193b29;
  text-decoration: none;
}

.goi-y-bia img { width: 60px; height: 60px; border-radius: 5px; object-fit: contain; background: #f8f5ec; }
.goi-y-bia span { display: grid; gap: .2rem; font-size: .85rem; }
.goi-y-bia small { color: #577060; }
.goi-y-bia:hover, .goi-y-bia:focus-visible { color: #193b29; text-decoration: underline; }

.dieu-huong-dac-san { background: #244f38; }
.dieu-huong-dac-san .container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: .6rem 1.2rem;
  padding-block: .8rem;
  overflow-x: auto;
}

.dieu-huong-dac-san a { color: #fff7e6; font-size: .8rem; font-weight: 600; text-decoration: none; white-space: nowrap; }
.dieu-huong-dac-san a:hover, .dieu-huong-dac-san a:focus-visible { text-decoration: underline; text-underline-offset: 4px; }
.khu-danh-muc { background: var(--mau-kem-sang); }
.khu-danh-muc h2, .san-khau-san-pham h2 { font: 500 clamp(1.8rem, 3vw, 3rem)/1.12 Georgia, serif; }
.lien-ket-danh-muc { display: inline-flex; align-items: center; gap: .4rem; white-space: nowrap; color: inherit; text-underline-offset: 4px; }
.luoi-danh-muc { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 1rem; }
.muc-danh-muc { display: grid; justify-items: center; align-content: start; gap: .85rem; color: inherit; text-align: center; text-decoration: none; }
.muc-danh-muc:hover, .muc-danh-muc:focus-visible { color: inherit; text-decoration: underline; text-underline-offset: 4px; }
.anh-danh-muc { display: block; width: min(84%, 135px); aspect-ratio: 1; border-radius: 50%; overflow: hidden; border: 1px solid #dfdfd1; background: #eeefe6; }
.anh-danh-muc img { width: 100%; height: 100%; object-fit: cover; }

.anh-san-pham-trang-chu { aspect-ratio: 5 / 4; object-fit: contain; background: #f5f2e9; }
.san-khau-san-pham .the-san-pham-slide { border-color: #e3e6dd; border-radius: 8px; }

@media (max-width: 991px) {
  .bo-cuc-bia { gap: 1.5rem; }
  .anh-bia { margin-inline: 15px; }
  .dau-la-bia { right: -12px; }
  .goi-y-bia { left: -12px; }
}

@media (max-width: 767px) {
  .bo-cuc-bia { grid-template-columns: minmax(0, 1fr); gap: 1.75rem; }
  .anh-bia { width: min(calc(100% - 36px), 420px); margin: 0 auto; }
  .bia-cao-nguyen h1 { font-size: clamp(2.5rem, 10.5vw, 4rem); }
  .luoi-danh-muc { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 1.3rem .6rem; }
  .muc-danh-muc { font-size: .82rem; }
  .san-khau-san-pham .card-body { padding: .7rem !important; }
  .san-khau-san-pham .card-body > :last-child { flex-wrap: wrap; gap: .4rem; }
}

@media (prefers-reduced-motion: no-preference) {
  .loi-gioi-thieu-bia > *, .anh-bia { animation: hien-khoi 600ms cubic-bezier(.2,.7,.3,1) both; }
  .loi-gioi-thieu-bia h1 { animation-delay: 70ms; }
  .mo-ta-bia { animation-delay: 140ms; }
  .nut-bia { animation-delay: 210ms; }
  .thong-tin-bia { animation-delay: 280ms; }
  .anh-bia { animation-delay: 140ms; }
  .anh-danh-muc img, .anh-san-pham-trang-chu { transition: scale .35s ease; }
  .muc-danh-muc:is(:hover, :focus-visible) img, .the-san-pham-slide:hover .anh-san-pham-trang-chu { scale: 1.07; }
}

@keyframes hien-khoi {
  from { opacity: 0; transform: translateY(14px); }
  to { opacity: 1; transform: none; }
}


.vung-logo-gioi-thieu {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  place-items: center;
  padding-block: 48px;
  padding-inline: clamp(0px, calc((100% - 280px) / 2), 48px);
}
</style>
