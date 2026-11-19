<script setup>
const danhSachNhomSanPham = [
  'Trà Đà Lạt',
  'Cà phê Cầu Đất & các dòng cà phê',
  'Bột Matcha & sản phẩm liên quan',
  'Trái cây sấy, hồng treo gió & mứt',
  'Hạt dinh dưỡng',
]
</script>

<template>
  <footer class="chan-trang mt-auto">
    <div class="container py-5">
      <div class="row g-4">
        <div class="col-12 col-md-5">
          <h2 class="h5 fw-bold mb-2">NutriDaLat</h2>
          <p class="mb-2 mo-ta-chan">
            Tinh hoa Đà Lạt trong từng món quà. Hệ thống kinh doanh đặc sản Đà Lạt
            đóng gói, hỗ trợ đặt hàng COD không cần tài khoản.
          </p>
        </div>

        <div class="col-12 col-sm-6 col-md-4">
          <h3 class="h6 fw-semibold mb-3">5 nhóm đặc sản chính</h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2">
            <li v-for="nhom in danhSachNhomSanPham" :key="nhom" class="muc-chan">
              {{ nhom }}
            </li>
          </ul>
        </div>

        <div class="col-12 col-sm-6 col-md-3">
          <h3 class="h6 fw-semibold mb-3">Cam kết vận hành</h3>
          <ul class="list-unstyled mb-0 d-flex flex-column gap-2 muc-chan">
            <li>Thanh toán COD minh bạch</li>
            <li>Xác nhận đơn trước khi giao</li>
            <li>Bảo vệ dữ liệu cá nhân khách hàng</li>
          </ul>
        </div>
      </div>

      <div class="border-top border-light border-opacity-25 mt-4 pt-3 d-flex flex-wrap justify-content-between gap-2 small mo-ta-chan">
        <span>© 2026 NutriDaLat — Đồ án tốt nghiệp nhóm 5 sinh viên.</span>
        <span>Frontend Vue 3 · Backend Spring Boot · PostgreSQL</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.chan-trang {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}

.mo-ta-chan,
.muc-chan {
  color: rgba(248, 245, 236, 0.85);
  font-size: 0.92rem;
}
</style>
