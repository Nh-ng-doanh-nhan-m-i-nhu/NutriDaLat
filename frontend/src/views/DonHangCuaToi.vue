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
const nhanXet = ref({})
const dongDangGui = ref(null)
const thongBao = ref('')

async function guiNhanXet(don, dong) {
  const noiDung = nhanXet.value[dong.id]?.trim() || ''
  if (dongDangGui.value || noiDung.length < 10) return
  dongDangGui.value = dong.id
  loi.value = ''
  thongBao.value = ''
  try {
    await goiApi('/khach-hang/don-hang/' + don.id + '/dong-hang/' + dong.id + '/nhan-xet', {
      method: 'POST', body: JSON.stringify({ noiDung }),
    })
    dong.coTheNhanXet = false
    delete nhanXet.value[dong.id]
    thongBao.value = 'Đã gửi nhận xét. Nội dung đang chờ kiểm duyệt.'
  } catch (error) {
    loi.value = error.message
  } finally {
    dongDangGui.value = null
  }
}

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
    <div v-if="thongBao" class="alert alert-success" role="status">{{ thongBao }}</div>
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
          <div><RouterLink class="fw-semibold" :to="{ name: 'tra-cuu-don-hang', query: { donCuaToi: don.maDonHang } }">{{ don.maDonHang }}</RouterLink><div class="small text-muted">{{ new Date(don.createdAt).toLocaleString('vi-VN') }}</div></div>
          <div class="text-md-end"><span class="badge text-bg-light border">{{ don.trangThai }}</span><div class="fw-semibold mt-1">{{ dinhDangTienVnd(don.tongThanhToan) }}</div></div>
        </div>
        <button class="btn btn-link px-0 text-start" type="button" @click="moChiTiet(don)">{{ donDangMo === don.id ? 'Ẩn chi tiết' : 'Xem chi tiết' }}</button>
        <div v-if="donDangMo === don.id && chiTiet" class="border-top pt-3">
          <div v-for="dong in chiTiet.danhSachDongHang" :key="dong.id" class="py-2 border-bottom">
            <div class="d-flex justify-content-between gap-3">
              <span>{{ dong.tenSanPham }} <small class="text-muted">{{ dong.quyCach }} · SL {{ dong.soLuong }}</small></span>
            <strong class="text-nowrap">{{ dinhDangTienVnd(dong.thanhTien) }}</strong>
            </div>
            <form v-if="dong.coTheNhanXet" class="mt-2" @submit.prevent="guiNhanXet(don, dong)">
              <label class="form-label" :for="'nhan-xet-' + dong.id">Nhận xét {{ dong.tenSanPham }}</label>
              <textarea class="form-control" :id="'nhan-xet-' + dong.id" v-model="nhanXet[dong.id]"
                rows="2" minlength="10" maxlength="2000" required></textarea>
              <button class="btn btn-sm btn-outline-success mt-2" :disabled="dongDangGui !== null">Gửi nhận xét</button>
            </form>
          </div>
          <div class="small text-muted mt-2">Phí vận chuyển: {{ dinhDangTienVnd(chiTiet.phiVanChuyen) }} · {{ chiTiet.phuongThucThanhToan }}</div>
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
