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
          <span class="badge text-uppercase px-3 py-2 huy-hieu-gioi-thieu mb-2">
            Về NutriDaLat
          </span>
          <h1 class="h2 fw-bold text-success mb-3">
            Tinh hoa Đà Lạt trong từng món quà
          </h1>
          <p class="lead text-muted mb-4">
            NutriDaLat ra đời từ tình yêu sâu đậm với vùng đất sương mù, nơi khí hậu ôn đới mát mẻ
            quanh năm và thổ nhưỡng bazan màu mỡ tạo nên những thức quà nông sản trác tuyệt.
          </p>
          <p class="text-muted mb-4">
            Chúng tôi tuyển chọn và đóng gói trực tiếp 5 dòng đặc sản tinh túy: từ trà Atiso thanh mát,
            cà phê Arabica Cầu Đất nức tiếng, bột matcha nguyên chất, đến các loại hồng treo gió dẻo ngọt
            và hạt dinh dưỡng giàu dưỡng chất.
          </p>
          <RouterLink to="/san-pham" class="btn nut-chinh px-4 py-3 fw-bold d-inline-flex align-items-center gap-2">
            <span>Khám phá các dòng sản phẩm</span>
            <ArrowRight :size="18" />
          </RouterLink>
        </div>
        <div class="col-12 col-lg-6">
          <div class="position-relative">
            <img
              src="https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80"
              alt="Đồi chè Đà Lạt"
              class="img-fluid rounded-4 shadow-lg w-100 object-fit-cover"
              style="max-height: 420px;"
            />
          </div>
        </div>
      </div>

      <!-- 4 Cam kết cốt lõi -->
      <div class="row g-4 py-5 border-top border-bottom my-4">
        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-3 h-100 bg-light card-bo-goc text-center">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Leaf :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2">100% Nông sản sạch</h3>
            <p class="small text-muted mb-0">Thu hoạch từ các nông trại canh tác an toàn sinh học tại Đà Lạt và Cầu Đất.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-3 h-100 bg-light card-bo-goc text-center">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Award :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2">Đóng gói chuẩn ATTP</h3>
            <p class="small text-muted mb-0">Bảo quản tự nhiên, giữ trọn vẹn hương vị và dưỡng chất ban sơ.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-3 h-100 bg-light card-bo-goc text-center">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <Heart :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2">Món quà sức khỏe</h3>
            <p class="small text-muted mb-0">Thích hợp làm quà biếu trang trọng, tinh tế cho gia đình và đối tác.</p>
          </div>
        </div>

        <div class="col-12 col-sm-6 col-lg-3">
          <div class="card border-0 p-3 h-100 bg-light card-bo-goc text-center">
            <div class="bieu-tuong-cam-ket mx-auto mb-3">
              <ShieldCheck :size="24" />
            </div>
            <h3 class="h6 fw-bold mb-2">Mua sắm COD an tâm</h3>
            <p class="small text-muted mb-0">Kiểm tra kiện hàng trước khi thanh toán, hỗ trợ đổi trả rõ ràng.</p>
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

.huy-hieu-gioi-thieu {
  background-color: var(--mau-kem-sang);
  color: var(--mau-nau-tra);
  font-weight: 600;
}

.bieu-tuong-cam-ket {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: var(--mau-kem-sang);
  color: var(--mau-xanh-thong);
  display: flex;
  align-items: center;
  justify-content: center;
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
</style>
