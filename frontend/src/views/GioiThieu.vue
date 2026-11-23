<script setup>
import { RouterLink } from 'vue-router'
import { Leaf, Award, Heart, ShieldCheck, CheckCircle2, ArrowRight } from 'lucide-vue-next'
</script>

<template>
  <main class="gioi-thieu py-5">
    <div class="container">
      <!-- Hero giới thiệu -->
      <div class="row align-items-center g-5 mb-5">
        <div class="col-12 col-lg-6">
          <span class="badge text-uppercase px-3 py-2 badge-dac-san mb-3">
            Cao nguyên trong từng món quà
          </span>
          <h1 class="display-5 fw-bold mb-3 tieu-de-serif text-xanh-thong">
            Câu chuyện thương hiệu NutriDaLat
          </h1>
          <p class="lead text-muted mb-4" style="line-height: 1.6;">
            NutriDaLat ra đời từ tình yêu sâu đậm với vùng đất sương mù, nơi khí hậu ôn đới mát mẻ
            quanh năm và thổ nhưỡng bazan màu mỡ ở độ cao trên 1.500m tạo nên những thức quà nông sản trác tuyệt.
          </p>
          <p class="text-muted mb-4" style="line-height: 1.6;">
            Chúng tôi tuyển chọn và đóng gói trực tiếp các dòng đặc sản tinh túy: từ trà Atisô thảo mộc thanh lọc,
            cà phê Arabica Cầu Đất hương hoa trái nức tiếng, hồng treo gió dẻo mật công nghệ Nhật Bản, dâu tây sấy dẻo
            đến hạt mắc ca dinh dưỡng cao cấp.
          </p>
          <div class="d-flex flex-wrap gap-3">
            <RouterLink to="/san-pham" class="btn nut-vang-nang-shine px-4 py-3 fw-bold d-inline-flex align-items-center gap-2 shadow btn-shine">
              <span>Khám phá đặc sản cao nguyên</span>
              <ArrowRight :size="18" />
            </RouterLink>
            <RouterLink to="/dai-ly" class="btn btn-outline-success px-4 py-3 fw-bold d-inline-flex align-items-center gap-2">
              <span>Chính sách đại lý</span>
            </RouterLink>
          </div>
        </div>
        <div class="col-12 col-lg-6">
          <div class="position-relative">
            <div class="khung-anh-gioi-thieu rounded-4 overflow-hidden shadow-lg border">
              <img
                src="https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80"
                alt="Đồi chè Đà Lạt"
                class="img-fluid w-100 object-fit-cover"
                style="height: 420px;"
              />
            </div>
            <div class="the-noi-bat position-absolute bottom-0 start-0 m-3 p-3 rounded-3 shadow bg-white border" style="max-width: 260px;">
              <div class="d-flex align-items-center gap-2 mb-1">
                <CheckCircle2 :size="18" class="text-success" />
                <span class="fw-bold small text-dark">Nông sản sạch 100%</span>
              </div>
              <div class="extra-small text-muted">Chứng nhận an toàn sinh học từ nông trại Cầu Đất & Đơn Dương.</div>
            </div>
          </div>
        </div>
      </div>

      <picture class="khung-logo-gioi-thieu">
        <source
          media="(prefers-color-scheme: dark)"
          srcset="/thuong-hieu/nutridalat-stacked-reverse.svg"
        />
        <img
          src="/thuong-hieu/nutridalat-stacked-color.svg"
          alt="NutriDaLat – Quà tặng &amp; Đặc sản Đà Lạt. Cao nguyên trong từng món quà."
          width="480"
          height="312"
        />
      </picture>

      <!-- 4 Cam kết cốt lõi -->
      <div class="row g-4 py-5 border-top border-bottom my-4">
        <div class="col-12 text-center mb-3">
          <span class="badge badge-xanh-doi px-3 py-1 text-uppercase fw-bold mb-2">Giá trị cốt lõi</span>
          <h2 class="h3 fw-bold tieu-de-serif text-xanh-thong">4 Cam Kết Vàng Của NutriDaLat</h2>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-4 h-100 card-bo-goc the-san-pham-pro text-center bg-white shadow-2xs">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Leaf :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2 tieu-de-serif">100% Nông sản sạch</h3>
            <p class="small text-muted mb-0">Thu hoạch từ các nông trại canh tác an toàn sinh học tại Đà Lạt, Đơn Dương và Cầu Đất.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-4 h-100 card-bo-goc the-san-pham-pro text-center bg-white shadow-2xs">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Award :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2 tieu-de-serif">Đóng gói chuẩn OCOP</h3>
            <p class="small text-muted mb-0">Công nghệ sấy lạnh giữ trọn vẹn hương vị, màu sắc và dược tính tự nhiên quý giá.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-4 h-100 card-bo-goc the-san-pham-pro text-center bg-white shadow-2xs">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Heart :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2 tieu-de-serif">Món quà sức khỏe</h3>
            <p class="small text-muted mb-0">Hộp quà trang trọng, thanh nhã, phù hợp biếu tặng người thân, đối tác doanh nghiệp.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-4 h-100 card-bo-goc the-san-pham-pro text-center bg-white shadow-2xs">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <ShieldCheck :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2 tieu-de-serif">Đồng kiểm COD 100%</h3>
            <p class="small text-muted mb-0">Khách hàng được mở kiện hàng kiểm tra tận tay trước khi thanh toán, đổi trả miễn phí.</p>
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

.text-xanh-thong {
  color: var(--mau-xanh-thong);
}

.khung-logo-gioi-thieu {
  display: grid;
  justify-items: center;
  padding: 0.5rem;
  border-radius: var(--bo-goc-vua);
  background-color: var(--mau-kem-sang);
}

.khung-logo-gioi-thieu img {
  display: block;
  width: min(100%, 360px);
  height: auto;
}

@media (min-width: 576px) {
  .khung-logo-gioi-thieu {
    padding: 3rem;
  }
}

.bieu-tuong-cam-ket {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: rgba(85, 113, 92, 0.12);
  color: var(--mau-xanh-thong);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.card:hover .bieu-tuong-cam-ket {
  background-color: var(--mau-xanh-thong);
  color: var(--mau-kem-sang);
  transform: scale(1.08);
}

.khung-anh-gioi-thieu img {
  transition: transform 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

.khung-anh-gioi-thieu:hover img {
  transform: scale(1.04);
}
</style>
