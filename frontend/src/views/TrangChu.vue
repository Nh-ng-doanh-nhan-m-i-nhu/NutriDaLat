<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { ArrowRight, CheckCircle2, Coffee, Leaf, Nut, PackageCheck, Sparkles, WifiOff } from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'

const danhSachNhom = [
  {
    ma: 'tra-da-lat',
    ten: 'Trà Đà Lạt',
    moTa: 'Trà ô long, trà atiso và các dòng trà đóng gói từ vùng cao nguyên.',
    bieuTuong: Leaf,
  },
  {
    ma: 'ca-phe-cau-dat',
    ten: 'Cà phê Cầu Đất',
    moTa: 'Arabica Cầu Đất và các dòng cà phê rang xay đóng gói nguyên chất.',
    bieuTuong: Coffee,
  },
  {
    ma: 'bot-matcha',
    ten: 'Bột Matcha & liên quan',
    moTa: 'Bột matcha nguyên chất cùng các sản phẩm pha chế từ trà xanh.',
    bieuTuong: Sparkles,
  },
  {
    ma: 'trai-cay-say-mut',
    ten: 'Trái cây sấy, hồng treo gió & mứt',
    moTa: 'Hồng treo gió, trái cây sấy dẻo/giòn và mứt đặc sản đóng gói.',
    bieuTuong: PackageCheck,
  },
  {
    ma: 'hat-dinh-duong',
    ten: 'Hạt dinh dưỡng',
    moTa: 'Hạt mắc ca, hạt điều và các dòng hạt dinh dưỡng tuyển chọn.',
    bieuTuong: Nut,
  },
]

const trangThaiBackend = ref({
  dangTai: true,
  ketNoiDuoc: false,
  thongTin: null,
})

onMounted(async () => {
  try {
    const ketQua = await goiApi('/he-thong/suc-khoe')
    trangThaiBackend.value = {
      dangTai: false,
      ketNoiDuoc: true,
      thongTin: ketQua?.duLieu || null,
    }
  } catch {
    trangThaiBackend.value = {
      dangTai: false,
      ketNoiDuoc: false,
      thongTin: null,
    }
  }
})
</script>

<template>
  <section class="khu-hero py-5">
    <div class="container py-lg-4">
      <div class="row align-items-center g-4">
        <div class="col-12 col-lg-7">
          <span class="nhan-nhom mb-3">Đặc sản Đà Lạt đóng gói</span>
          <h1 class="display-5 fw-bold tieu-de-hero mb-3">
            Tinh hoa Đà Lạt trong từng món quà
          </h1>
          <p class="lead chu-phu mb-4">
            Đặt mua đặc sản Đà Lạt dễ dàng bằng hình thức COD không cần tài khoản.
            Đơn hàng được nhân viên xác nhận trước khi giao và hỗ trợ tra cứu đúng
            đơn qua Bill điện tử có mã QR.
          </p>
          <div class="d-flex flex-wrap gap-3">
            <RouterLink to="/san-pham" class="btn nut-chinh d-inline-flex align-items-center gap-2">
              <span>Khám phá sản phẩm</span>
              <ArrowRight :size="18" />
            </RouterLink>
            <RouterLink to="/lien-he" class="btn nut-phu">
              Liên hệ tư vấn
            </RouterLink>
          </div>
        </div>

        <div class="col-12 col-lg-5">
          <div class="the-noi-dung p-4">
            <h2 class="h6 fw-bold mb-3 text-uppercase" style="color: var(--mau-xanh-thong)">
              Trạng thái kết nối nền tảng (Giai đoạn 1)
            </h2>
            <div v-if="trangThaiBackend.dangTai" class="chu-phu small">
              Đang kiểm tra kết nối tới REST API Backend...
            </div>
            <div
              v-else-if="trangThaiBackend.ketNoiDuoc"
              class="d-flex align-items-start gap-2"
              style="color: var(--mau-thanh-cong)"
            >
              <CheckCircle2 :size="20" class="flex-shrink-0 mt-1" />
              <div class="small">
                <strong>Backend Spring Boot sẵn sàng</strong>
                <div class="chu-phu">
                  Dịch vụ: {{ trangThaiBackend.thongTin?.dichVu }} · Phiên bản:
                  {{ trangThaiBackend.thongTin?.phienBan }}
                </div>
              </div>
            </div>
            <div v-else class="d-flex align-items-start gap-2" style="color: var(--mau-canh-bao)">
              <WifiOff :size="20" class="flex-shrink-0 mt-1" />
              <div class="small">
                <strong>Chưa phát hiện Backend đang chạy cục bộ</strong>
                <div class="chu-phu">
                  Khởi chạy Spring Boot tại cổng 8080 để nối API thật (không dùng dữ liệu giả mạo).
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="py-5">
    <div class="container">
      <div class="mb-4">
        <span class="nhan-nhom">Danh mục cốt lõi</span>
        <h2 class="h3 fw-bold mt-1" style="color: var(--mau-xanh-dam)">
          5 nhóm đặc sản NutriDaLat
        </h2>
      </div>

      <div class="row g-4">
        <div
          v-for="nhom in danhSachNhom"
          :key="nhom.ma"
          class="col-12 col-sm-6 col-lg-4"
        >
          <article class="the-noi-dung p-4 h-100 d-flex flex-column">
            <div class="hop-icon mb-3" aria-hidden="true">
              <component :is="nhom.bieuTuong" :size="22" />
            </div>
            <h3 class="h5 fw-bold mb-2" style="color: var(--mau-xanh-dam)">
              {{ nhom.ten }}
            </h3>
            <p class="chu-phu mb-0 small">{{ nhom.moTa }}</p>
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.khu-hero {
  background: linear-gradient(180deg, rgba(36, 79, 56, 0.08) 0%, rgba(248, 245, 236, 0) 100%);
}

.tieu-de-hero {
  color: var(--mau-xanh-dam);
  line-height: 1.2;
}

.hop-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background-color: rgba(36, 79, 56, 0.1);
  color: var(--mau-xanh-thong);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>
