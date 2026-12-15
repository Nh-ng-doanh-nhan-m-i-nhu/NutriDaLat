<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'

const donHangs = ref([])
const dangTai = ref(false)
const loi = ref('')
const donDangMo = ref(null)
const chiTiet = ref(null)
const trang = ref(0)
const tongTrang = ref(0)

async function taiDanhSach(soTrang = 0) {
  dangTai.value = true
  loi.value = ''
  try {
    const res = await goiApi(`/khach-hang/don-hang?page=${soTrang}&size=10&sort=createdAt,desc`)
    donHangs.value = res?.duLieu?.content || []
    trang.value = res?.duLieu?.number || 0
    tongTrang.value = res?.duLieu?.totalPages || 0
  } catch (error) { loi.value = error.message || 'Không tải được danh sách đơn hàng.' }
  finally { dangTai.value = false }
}

async function moChiTiet(donHang) {
  if (donDangMo.value === donHang.id) {
    donDangMo.value = null
    chiTiet.value = null
    return
  }
  loi.value = ''
  donDangMo.value = donHang.id
  try {
    const res = await goiApi(`/khach-hang/don-hang/${donHang.id}`)
    chiTiet.value = res?.duLieu
  } catch (error) {
    loi.value = error.message || 'Không tải được chi tiết đơn hàng.'
    donDangMo.value = null
  }
}

onMounted(() => taiDanhSach())
</script>

<template>
  <main class="container py-5">
    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <div><p class="text-uppercase small text-success fw-semibold mb-1">Tài khoản khách hàng</p><h1 class="h2 mb-0">Đơn hàng của tôi</h1></div>
      <RouterLink class="btn btn-outline-success" to="/tai-khoan">Hồ sơ tài khoản</RouterLink>
    </div>
    <div v-if="loi" class="alert alert-danger" role="alert">{{ loi }}</div>
    <div v-if="dangTai" class="text-center py-5" role="status">Đang tải đơn hàng…</div>
    <div v-else-if="!donHangs.length" class="card border-0 shadow-sm rounded-4 p-5 text-center">
      <h2 class="h4">Chưa có đơn hàng gắn với tài khoản này</h2>
      <p class="text-muted">Nếu đã mua khi chưa đăng nhập, đơn cũ sẽ không tự gắn vào tài khoản. Bạn vẫn có thể tra cứu bằng liên kết Bill.</p>
      <RouterLink class="btn btn-success align-self-center" to="/san-pham">Khám phá sản phẩm</RouterLink>
    </div>
    <div v-else class="vstack gap-3">
      <article v-for="don in donHangs" :key="don.id" class="card border-0 shadow-sm rounded-4 p-3 p-md-4">
        <div class="d-flex flex-wrap justify-content-between gap-3">
          <div><div class="fw-semibold">{{ don.maDonHang }}</div><div class="small text-muted">{{ new Date(don.createdAt).toLocaleString('vi-VN') }}</div></div>
          <div class="text-md-end"><span class="badge text-bg-light border">{{ don.trangThaiVanChuyen || don.trangThai }}</span><div class="small text-muted mt-1">Thanh toán: {{ don.trangThaiThanhToan }}</div><div class="fw-semibold">{{ dinhDangTienVnd(don.tongThanhToan) }}</div></div>
        </div>
        <button class="btn btn-link px-0 text-start" type="button" @click="moChiTiet(don)">{{ donDangMo === don.id ? 'Ẩn chi tiết' : 'Xem chi tiết' }}</button>
        <div v-if="donDangMo === don.id && chiTiet" class="border-top pt-3">
          <div v-for="dong in chiTiet.danhSachDongHang" :key="dong.id" class="d-flex justify-content-between gap-3 py-2 border-bottom">
            <span>{{ dong.tenSanPham }} <small class="text-muted">{{ dong.quyCach }} · SL {{ dong.soLuong }}</small></span>
            <strong class="text-nowrap">{{ dinhDangTienVnd(dong.thanhTien) }}</strong>
          </div>
          <div class="small text-muted mt-2">Giảm giá: {{ dinhDangTienVnd(chiTiet.tienGiamGia) }} · Phí vận chuyển: {{ dinhDangTienVnd(chiTiet.phiVanChuyen) }}</div>
          <div class="small text-muted">Thanh toán: {{ chiTiet.phuongThucThanhToan }} ({{ chiTiet.trangThaiThanhToan }}) · Vận chuyển: {{ chiTiet.trangThaiVanChuyen }}</div>
          <div v-if="chiTiet.soNgayGiaoMin && chiTiet.soNgayGiaoMax" class="small text-muted">Dự kiến {{ chiTiet.soNgayGiaoMin }}–{{ chiTiet.soNgayGiaoMax }} ngày</div>
        </div>
      </article>
      <div v-if="tongTrang > 1" class="d-flex justify-content-center align-items-center gap-3">
        <button class="btn btn-outline-success" :disabled="trang === 0 || dangTai" @click="taiDanhSach(trang - 1)">Trước</button>
        <span>Trang {{ trang + 1 }} / {{ tongTrang }}</span>
        <button class="btn btn-outline-success" :disabled="trang + 1 >= tongTrang || dangTai" @click="taiDanhSach(trang + 1)">Sau</button>
      </div>
    </div>
  </main>
</template>
