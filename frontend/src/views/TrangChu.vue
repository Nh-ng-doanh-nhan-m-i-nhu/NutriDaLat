<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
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
} from 'lucide-vue-next'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'

const danhSachNhom = [
  {
    slug: 'tra-da-lat',
    ten: 'Trà Đà Lạt',
    moTa: 'Trà Atiso thanh nhiệt, trà ô long Cầu Đất thơm nồng thượng hạng.',
    bieuTuong: Leaf,
  },
  {
    slug: 'ca-phe-cau-dat',
    ten: 'Cà phê Cầu Đất',
    moTa: 'Arabica Cầu Đất và Robusta rang mộc thơm quyến rũ trên độ cao 1.500m.',
    bieuTuong: Coffee,
  },
  {
    slug: 'bot-matcha',
    ten: 'Bột Matcha & liên quan',
    moTa: 'Bột trà xanh matcha nguyên chất từ búp trà non Đà Lạt giàu chất chống oxy hóa.',
    bieuTuong: Sparkles,
  },
  {
    slug: 'trai-cay-say-mut',
    ten: 'Trái cây sấy & hồng treo gió',
    moTa: 'Hồng treo gió công nghệ Nhật Bản, dâu tây sấy giòn, thập cẩm sấy dẻo tự nhiên.',
    bieuTuong: PackageCheck,
  },
  {
    slug: 'hat-dinh-duong',
    ten: 'Hạt dinh dưỡng',
    moTa: 'Hạt mắc ca Lâm Hà nứt vỏ tự nhiên, hạt điều rang muối giòn bùi bổ dưỡng.',
    bieuTuong: Nut,
  },
]

const sanPhamNoiBat = ref([])
const dangTaiSanPham = ref(true)

onMounted(async () => {
  try {
    const res = await goiApi('/cong-khai/san-pham')
    const list = res?.duLieu?.content || res?.duLieu || []
    sanPhamNoiBat.value = list.slice(0, 4)
  } catch (err) {
    console.warn('Lỗi tải sản phẩm nổi bật:', err)
  } finally {
    dangTaiSanPham.value = false
  }
})
</script>

<template>
  <div class="trang-chu">
    <!-- Hero Section -->
    <section class="khu-hero py-5">
      <div class="container py-lg-4">
        <div class="row align-items-center g-5">
          <div class="col-12 col-lg-7">
            <span class="nhan-nhom mb-3 d-inline-block">
              Nông sản & Đặc sản Đà Lạt đóng gói
            </span>
            <h1 class="display-5 fw-bold tieu-de-hero mb-3">
              Tinh hoa Đà Lạt trong từng món quà
            </h1>
            <p class="lead chu-phu mb-4">
              Đặt mua đặc sản Đà Lạt đóng gói sạch, thơm ngon dễ dàng bằng hình thức COD không cần tài khoản.
              Đơn hàng được nhân viên gọi điện xác nhận trước khi giao và kiểm tra Bill công khai minh bạch.
            </p>
            <div class="d-flex flex-wrap gap-3">
              <RouterLink to="/san-pham" class="btn nut-chinh d-inline-flex align-items-center gap-2 py-3 px-4 fw-bold">
                <span>Khám phá sản phẩm</span>
                <ArrowRight :size="18" />
              </RouterLink>
              <RouterLink to="/gioi-thieu" class="btn nut-phu py-3 px-4 fw-bold">
                Về thương hiệu
              </RouterLink>
            </div>
          </div>

          <div class="col-12 col-lg-5">
            <div class="position-relative">
              <img
                src="https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80"
                alt="Đặc sản NutriDaLat"
                class="img-fluid rounded-4 shadow-lg w-100 object-fit-cover"
                style="height: 380px;"
              />
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 4 Giá trị vượt trội -->
    <section class="py-4 bg-white border-top border-bottom">
      <div class="container">
        <div class="row g-4 text-center">
          <div class="col-6 col-md-3 d-flex flex-column align-items-center">
            <Truck :size="28" class="text-success mb-2" />
            <strong class="small text-dark">Giao COD toàn quốc</strong>
            <span class="text-muted" style="font-size: 0.75rem;">Nhận hàng kiểm tra thanh toán</span>
          </div>
          <div class="col-6 col-md-3 d-flex flex-column align-items-center">
            <ShieldCheck :size="28" class="text-success mb-2" />
            <strong class="small text-dark">Chứng nhận ATTP</strong>
            <span class="text-muted" style="font-size: 0.75rem;">Đóng gói tiêu chuẩn xuất khẩu</span>
          </div>
          <div class="col-6 col-md-3 d-flex flex-column align-items-center">
            <RotateCcw :size="28" class="text-success mb-2" />
            <strong class="small text-dark">Đổi trả linh hoạt</strong>
            <span class="text-muted" style="font-size: 0.75rem;">Hỗ trợ xử lý trong 72 giờ</span>
          </div>
          <div class="col-6 col-md-3 d-flex flex-column align-items-center">
            <Star :size="28" class="text-success mb-2" />
            <strong class="small text-dark">Đánh giá minh bạch</strong>
            <span class="text-muted" style="font-size: 0.75rem;">100% người mua thực tế xác minh</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 5 Nhóm Danh Mục Đặc Sản -->
    <section class="py-5 khu-danh-muc">
      <div class="container">
        <div class="text-center mb-5">
          <span class="nhan-nhom mb-2 d-inline-block">Danh mục tuyển chọn</span>
          <h2 class="h2 fw-bold tieu-de-hero mb-2">5 Dòng Đặc Sản Trứ Danh</h2>
          <p class="chu-phu mx-auto" style="max-width: 650px;">
            Hệ thống kinh doanh tập trung vào 5 nhóm sản phẩm nông sản đặc trưng nhất của cao nguyên Đà Lạt.
          </p>
        </div>

        <div class="row g-4">
          <div
            v-for="nhom in danhSachNhom"
            :key="nhom.slug"
            class="col-12 col-md-6 col-lg-4"
          >
            <RouterLink
              :to="`/san-pham?danhMuc=${nhom.slug}`"
              class="the-noi-dung p-4 h-100 d-flex flex-column text-decoration-none card-danh-muc"
            >
              <div class="bieu-tuong-nhom mb-3">
                <component :is="nhom.bieuTuong" :size="24" />
              </div>
              <h3 class="h5 fw-bold mb-2 text-dark">{{ nhom.ten }}</h3>
              <p class="chu-phu small mb-3 flex-grow-1">{{ nhom.moTa }}</p>
              <div class="d-flex align-items-center gap-1 text-success fw-semibold small mt-auto">
                <span>Xem sản phẩm</span>
                <ArrowRight :size="16" />
              </div>
            </RouterLink>
          </div>
        </div>
      </div>
    </section>

    <!-- Sản Phẩm Nổi Bật -->
    <section class="py-5 bg-white border-top">
      <div class="container">
        <div class="d-flex align-items-end justify-content-between mb-4 flex-wrap gap-2">
          <div>
            <span class="nhan-nhom mb-2 d-inline-block">Đặc sản bán chạy</span>
            <h2 class="h3 fw-bold tieu-de-hero mb-0">Sản phẩm tiêu biểu NutriDaLat</h2>
          </div>
          <RouterLink to="/san-pham" class="btn nut-phu btn-sm d-inline-flex align-items-center gap-1">
            <span>Xem tất cả</span>
            <ArrowRight :size="16" />
          </RouterLink>
        </div>

        <div v-if="dangTaiSanPham" class="text-center py-4">
          <div class="spinner-border text-success" role="status"></div>
        </div>

        <div v-else class="row g-4">
          <div
            v-for="sp in sanPhamNoiBat"
            :key="sp.id"
            class="col-12 col-sm-6 col-lg-3"
          >
            <div class="card h-100 card-san-pham card-bo-goc border-0 shadow-sm overflow-hidden">
              <div class="position-relative bg-light">
                <img
                  :src="sp.anhDaiDien || sp.danhSachAnh?.[0]?.duongDanUrl || 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=500&q=80'"
                  :alt="sp.ten"
                  class="card-img-top object-fit-cover"
                  style="height: 200px;"
                  loading="lazy"
                />
                <span
                  class="badge position-absolute bottom-0 end-0 m-2"
                  :class="sp.conHang ? 'bg-success' : 'bg-warning text-dark'"
                >
                  {{ sp.conHang ? 'Còn hàng' : 'Tạm hết' }}
                </span>
              </div>

              <div class="card-body d-flex flex-column p-3">
                <h3 class="card-title h6 fw-bold mb-2">
                  <RouterLink :to="`/san-pham/${sp.slug}`" class="text-dark text-decoration-none">
                    {{ sp.ten }}
                  </RouterLink>
                </h3>
                <p class="card-text text-muted small mb-3 text-truncate-2 flex-grow-1">
                  {{ sp.moTaNgan }}
                </p>
                <div class="d-flex align-items-center justify-content-between pt-2 border-top">
                  <div>
                    <small class="text-muted d-block" style="font-size: 0.72rem;">Giá từ</small>
                    <strong class="text-success">{{ dinhDangTienVnd(sp.giaThapNhat || sp.giaTu) }}</strong>
                  </div>
                  <RouterLink :to="`/san-pham/${sp.slug}`" class="btn btn-sm nut-chinh px-2 py-1">
                    Xem chi tiết
                  </RouterLink>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.khu-hero {
  background-color: var(--mau-kem-sang);
}

.tieu-de-hero {
  color: var(--mau-xanh-thong);
}

.nhan-nhom {
  background-color: #ede7d8;
  color: var(--mau-nau-tra);
  padding: 6px 14px;
  border-radius: var(--bo-goc-nho);
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.the-noi-dung {
  background-color: var(--mau-trang);
  border: 1px solid var(--mau-vien);
  border-radius: var(--bo-goc-vua);
  box-shadow: var(--do-bong-the);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card-danh-muc:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(36, 79, 56, 0.12) !important;
}

.bieu-tuong-nhom {
  width: 48px;
  height: 48px;
  border-radius: var(--bo-goc-nho);
  background-color: var(--mau-kem-sang);
  color: var(--mau-xanh-thong);
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.card-san-pham {
  transition: transform 0.2s ease;
}
.card-san-pham:hover {
  transform: translateY(-3px);
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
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
