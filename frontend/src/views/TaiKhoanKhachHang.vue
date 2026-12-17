<script setup>
import { computed, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { goiApi } from '@/services/apiClient'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'

const store = useTaiKhoanKhachStore()
const router = useRouter()
const thongBao = ref('')
const loi = ref('')
const dangXuLy = ref(false)
const kenh = ref('EMAIL')
const ketQuaMa = ref(null)
const xacMinhForm = ref({ dinhDanh: '', maXacMinh: '' })
const hoSoForm = ref({ hoTen: '', email: '', soDienThoai: '' })
const donCuForm = ref({ maDonHang: '', tokenBill: '' })
const laDangNhap = computed(() => Boolean(store.token && store.taiKhoan))
const xacMinhHoSo = ref(false)
const choPhepSmsThu = import.meta.env.DEV

function dienHoSo(hoSo) {
  if (!hoSo) return
  hoSoForm.value = { hoTen: hoSo.hoTen || '', email: hoSo.email || '', soDienThoai: hoSo.soDienThoai || '' }
}

dienHoSo(store.taiKhoan)

function thongBaoLoi(error) {
  loi.value = error?.message || 'Có lỗi xảy ra. Vui lòng thử lại.'
  thongBao.value = ''
}

async function xacMinh() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await goiApi('/khach-hang/xac-minh', {
      method: 'POST', body: JSON.stringify({ ...xacMinhForm.value, kenh: kenh.value }),
    })
    // Xác minh thay đổi phiên bản tài khoản. Chỉ kết thúc phiên khi máy chủ xác nhận.
    await store.taiHoSo()
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function guiLaiMa(kenhGui) {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    const res = await goiApi(`/khach-hang/xac-minh/gui-lai?kenh=${encodeURIComponent(kenhGui)}`, { method: 'POST' })
    kenh.value = kenhGui
    xacMinhForm.value = {
      dinhDanh: kenhGui === 'EMAIL' ? store.taiKhoan.email : store.taiKhoan.soDienThoai,
      maXacMinh: '',
    }
    xacMinhHoSo.value = true
    ketQuaMa.value = res?.duLieu
    thongBao.value = res?.duLieu?.thongBao || ''
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function capNhatHoSo() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    dienHoSo(await store.capNhatHoSo(hoSoForm.value))
    thongBao.value = 'Đã cập nhật hồ sơ. Nếu đổi email hoặc điện thoại, hãy xác minh lại kênh mới.'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function nhanDonCu() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await goiApi('/khach-hang/don-hang/nhan-don-cu', {
      method: 'POST', body: JSON.stringify(donCuForm.value),
    })
    donCuForm.value = { maDonHang: '', tokenBill: '' }
    thongBao.value = 'Đã xác minh. Đơn hàng cũ đã được thêm vào tài khoản.'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function dangXuat() {
  await store.dangXuat()
  await router.replace('/login')
}
</script>

<template>
  <main class="container py-5 tai-khoan-khach">
    <div class="row justify-content-center">
      <div class="col-12 col-lg-8 col-xl-7">
        <section class="card border-0 shadow-sm rounded-4 p-3 p-md-4">
          <template v-if="laDangNhap">
            <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
              <div>
                <p class="text-uppercase small text-success fw-semibold mb-1">Tài khoản khách hàng</p>
                <h1 class="h3 mb-0">Xin chào, {{ store.taiKhoan?.hoTen }}</h1>
              </div>
              <RouterLink class="btn btn-success" to="/don-hang-cua-toi">Đơn hàng của tôi</RouterLink>
            </div>
            <form class="row g-3" @submit.prevent="capNhatHoSo">
              <div class="col-12"><label class="form-label" for="hoTen">Họ và tên</label><input id="hoTen" v-model="hoSoForm.hoTen" class="form-control" required maxlength="180"></div>
              <div class="col-md-6"><label class="form-label" for="email">Email</label><input id="email" v-model="hoSoForm.email" class="form-control" type="email" maxlength="254"><small class="text-muted">{{ store.taiKhoan?.emailDaXacMinh ? 'Đã xác minh' : 'Chưa xác minh' }}</small></div>
              <div class="col-md-6"><label class="form-label" for="phone">Số điện thoại</label><input id="phone" v-model="hoSoForm.soDienThoai" class="form-control" inputmode="tel" maxlength="30"><small class="text-muted">{{ store.taiKhoan?.soDienThoaiDaXacMinh ? 'Đã xác minh' : 'Chưa xác minh' }}</small></div>
              <div class="col-12 d-flex flex-wrap gap-2">
                <button class="btn btn-success" :disabled="dangXuLy">Lưu hồ sơ</button>
                <button v-if="!store.taiKhoan?.emailDaXacMinh && store.taiKhoan?.email" type="button" class="btn btn-outline-success" :disabled="dangXuLy" @click="guiLaiMa('EMAIL')">Gửi mã email</button>
                <button v-if="choPhepSmsThu && !store.taiKhoan?.soDienThoaiDaXacMinh && store.taiKhoan?.soDienThoai" type="button" class="btn btn-outline-success" :disabled="dangXuLy" @click="guiLaiMa('SO_DIEN_THOAI')">Gửi mã SMS thử</button>
                <button type="button" class="btn btn-outline-secondary ms-auto" @click="dangXuat">Đăng xuất</button>
              </div>
            </form>
            <form v-if="xacMinhHoSo" class="row gx-3 gy-2 align-items-end mt-3" @submit.prevent="xacMinh">
              <div class="col"><label class="form-label" for="ma-ho-so">Mã xác minh</label>
                <input id="ma-ho-so" v-model.trim="xacMinhForm.maXacMinh" class="form-control" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required>
              </div>
              <div class="col-auto"><button class="btn btn-success" :disabled="dangXuLy">Xác minh</button></div>
            </form>
            <section v-if="choPhepSmsThu || store.taiKhoan?.soDienThoaiDaXacMinh" class="border-top mt-4 pt-4" aria-labelledby="nhan-don-cu-tieu-de">
              <h2 id="nhan-don-cu-tieu-de" class="h5">Thêm đơn đã mua trước đây</h2>
              <p class="small text-muted">Cần xác minh số điện thoại trùng với đơn và cung cấp mã đơn cùng token trên Bill. Đơn chỉ được thêm sau khi máy chủ xác minh.</p>
              <form class="row g-3" @submit.prevent="nhanDonCu">
                <div class="col-md-5"><label class="form-label" for="ma-don-cu">Mã đơn hàng</label><input id="ma-don-cu" v-model.trim="donCuForm.maDonHang" class="form-control" maxlength="32" required></div>
                <div class="col-md-7"><label class="form-label" for="token-bill-cu">Token trên liên kết Bill</label><input id="token-bill-cu" v-model.trim="donCuForm.tokenBill" class="form-control" maxlength="256" autocomplete="off" required></div>
                <div class="col-12"><button class="btn btn-outline-success" :disabled="dangXuLy || !store.taiKhoan?.soDienThoaiDaXacMinh">Xác minh và thêm đơn</button><small v-if="!store.taiKhoan?.soDienThoaiDaXacMinh" class="d-block text-muted mt-2">Hãy xác minh số điện thoại trong hồ sơ trước.</small></div>
              </form>
            </section>
          </template>

          <div v-if="ketQuaMa?.maThuNghiem" class="alert alert-warning mt-4 mb-0" role="status">
            Mã thử nghiệm local: <strong>{{ ketQuaMa.maThuNghiem }}</strong>. Chỉ dùng để phát triển, không phải tin nhắn email/SMS thật.
          </div>
          <div v-if="thongBao" class="alert alert-success mt-3 mb-0" role="status">{{ thongBao }}</div>
          <div v-if="loi" class="alert alert-danger mt-3 mb-0" role="alert">{{ loi }}</div>
        </section>
      </div>
    </div>
  </main>
</template>
