<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { goiApi } from '@/services/apiClient'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'

const store = useTaiKhoanKhachStore()
const route = useRoute()
const router = useRouter()
const cheDo = ref('dang-nhap')
const thongBao = ref('')
const loi = ref('')
const dangXuLy = ref(false)
const kenh = ref('EMAIL')
const ketQuaMa = ref(null)
const dangNhapForm = ref({ dinhDanh: '', matKhau: '' })
const dangKyForm = ref({ hoTen: '', email: '', soDienThoai: '', matKhau: '' })
const xacMinhForm = ref({ dinhDanh: '', maXacMinh: '' })
const khoiPhucForm = ref({ dinhDanh: '', maXacMinh: '', matKhauMoi: '' })
const hoSoForm = ref({ hoTen: '', email: '', soDienThoai: '' })
const donCuForm = ref({ maDonHang: '', tokenBill: '' })
const laDangNhap = computed(() => Boolean(store.token && store.taiKhoan))
const xacMinhHoSo = ref(false)
const choPhepSmsThu = import.meta.env.DEV

function dienHoSo(hoSo) {
  if (!hoSo) return
  hoSoForm.value = { hoTen: hoSo.hoTen || '', email: hoSo.email || '', soDienThoai: hoSo.soDienThoai || '' }
}

onMounted(async () => {
  if (store.token) {
    try { dienHoSo(await store.taiHoSo()) } catch { /* token hết hạn thì hiển thị form đăng nhập */ }
  }
})

function thongBaoLoi(error) {
  loi.value = error?.message || 'Có lỗi xảy ra. Vui lòng thử lại.'
  thongBao.value = ''
}

async function dangNhap() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await store.dangNhap(dangNhapForm.value.dinhDanh, dangNhapForm.value.matKhau)
    dienHoSo(store.taiKhoan)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/don-hang-cua-toi'
    router.replace(redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/don-hang-cua-toi')
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function dangKy() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    ketQuaMa.value = await store.dangKy(dangKyForm.value)
    xacMinhForm.value.dinhDanh = ketQuaMa.value?.kenhGui === 'EMAIL' ? dangKyForm.value.email : dangKyForm.value.soDienThoai
    kenh.value = ketQuaMa.value?.kenhGui || 'EMAIL'
    thongBao.value = ketQuaMa.value?.thongBao || 'Tài khoản đã được tạo.'
    cheDo.value = 'xac-minh'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function xacMinh() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await goiApi('/khach-hang/xac-minh', {
      method: 'POST', body: JSON.stringify({ ...xacMinhForm.value, kenh: kenh.value }),
    })
    if (xacMinhHoSo.value) store.xoaPhien()
    xacMinhHoSo.value = false
    thongBao.value = 'Xác minh thành công. Bạn có thể đăng nhập.'
    ketQuaMa.value = null
    cheDo.value = 'dang-nhap'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function yeuCauMaXacMinhCongKhai() {
  loi.value = ''
  thongBao.value = ''
  const dinhDanh = dangNhapForm.value.dinhDanh.trim()
  if (!dinhDanh) {
    loi.value = 'Nhập email hoặc số điện thoại trước.'
    return
  }
  kenh.value = dinhDanh.includes('@') ? 'EMAIL' : 'SO_DIEN_THOAI'
  xacMinhForm.value = { dinhDanh, maXacMinh: '' }
  dangXuLy.value = true
  try {
    const res = await goiApi(`/khach-hang/xac-minh/yeu-cau?dinhDanh=${encodeURIComponent(dinhDanh)}&kenh=${kenh.value}`, { method: 'POST' })
    ketQuaMa.value = res?.duLieu
    thongBao.value = res?.duLieu?.thongBao || 'Nếu tài khoản hợp lệ, mã xác minh đã được gửi.'
    cheDo.value = 'xac-minh'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function yeuCauKhoiPhuc() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    const res = await goiApi(`/khach-hang/khoi-phuc/yeu-cau?dinhDanh=${encodeURIComponent(khoiPhucForm.value.dinhDanh)}`, { method: 'POST' })
    ketQuaMa.value = res?.duLieu
    thongBao.value = res?.duLieu?.thongBao || 'Nếu tài khoản hợp lệ, mã khôi phục sẽ được gửi.'
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function datLaiMatKhau() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await goiApi('/khach-hang/khoi-phuc/dat-lai', { method: 'POST', body: JSON.stringify(khoiPhucForm.value) })
    thongBao.value = 'Đổi mật khẩu xong. Hãy đăng nhập bằng mật khẩu mới.'
    cheDo.value = 'dang-nhap'
    ketQuaMa.value = null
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
  thongBao.value = 'Bạn đã đăng xuất.'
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

          <template v-else>
            <p class="text-uppercase small text-success fw-semibold mb-1">NutriDaLat</p>
            <h1 class="h3 mb-4">{{ cheDo === 'dang-ky' ? 'Tạo tài khoản khách' : cheDo === 'xac-minh' ? 'Xác minh tài khoản' : cheDo === 'khoi-phuc' ? 'Khôi phục mật khẩu' : 'Đăng nhập' }}</h1>
            <div v-if="cheDo === 'dang-nhap'" class="d-flex gap-2 mb-4">
              <button class="btn btn-success" type="button" @click="cheDo = 'dang-nhap'">Đăng nhập</button>
              <button class="btn btn-outline-success" type="button" @click="cheDo = 'dang-ky'">Đăng ký</button>
            </div>
            <form v-if="cheDo === 'dang-nhap'" class="vstack gap-3" @submit.prevent="dangNhap">
              <div><label class="form-label" for="dinhDanh">Email hoặc số điện thoại</label><input id="dinhDanh" v-model.trim="dangNhapForm.dinhDanh" class="form-control" autocomplete="username" required></div>
              <div><label class="form-label" for="matKhau">Mật khẩu</label><input id="matKhau" v-model="dangNhapForm.matKhau" class="form-control" type="password" autocomplete="current-password" required></div>
              <button class="btn btn-success" :disabled="dangXuLy">{{ dangXuLy ? 'Đang xử lý…' : 'Đăng nhập' }}</button>
              <button class="btn btn-link" type="button" @click="cheDo = 'khoi-phuc'">Quên mật khẩu?</button>
              <button class="btn btn-link pt-0" type="button" @click="yeuCauMaXacMinhCongKhai">Chưa nhận được mã xác minh?</button>
              <p class="small text-muted mb-0">Mua hàng không cần đăng nhập. <RouterLink to="/san-pham">Tiếp tục mua sắm</RouterLink></p>
            </form>
            <form v-else-if="cheDo === 'dang-ky'" class="vstack gap-3" @submit.prevent="dangKy">
              <div><label class="form-label" for="ten-dang-ky">Họ và tên</label><input id="ten-dang-ky" v-model.trim="dangKyForm.hoTen" class="form-control" required maxlength="180"></div>
              <div><label class="form-label" for="email-dang-ky">Email nhận mã xác minh</label><input id="email-dang-ky" v-model.trim="dangKyForm.email" class="form-control" type="email" maxlength="254" autocomplete="email" required></div>
              <div><label class="form-label" for="sdt-dang-ky">Số điện thoại (tùy chọn)</label><input id="sdt-dang-ky" v-model.trim="dangKyForm.soDienThoai" class="form-control" inputmode="tel" maxlength="30"></div>
              <div><label class="form-label" for="mat-khau-dang-ky">Mật khẩu (ít nhất 12 ký tự, tối đa 72 byte UTF-8)</label><input id="mat-khau-dang-ky" v-model="dangKyForm.matKhau" class="form-control" type="password" minlength="12" maxlength="72" autocomplete="new-password" required></div>
              <button class="btn btn-success" :disabled="dangXuLy">{{ dangXuLy ? 'Đang tạo tài khoản…' : 'Tạo tài khoản' }}</button>
              <button class="btn btn-link" type="button" @click="cheDo = 'dang-nhap'">Đã có tài khoản? Đăng nhập</button>
            </form>
            <form v-else-if="cheDo === 'xac-minh'" class="vstack gap-3" @submit.prevent="xacMinh">
              <p>Nhập mã xác minh 6 chữ số<span v-if="ketQuaMa?.diemDenDaChe"> gửi tới {{ ketQuaMa.diemDenDaChe }}</span>.</p>
              <div><label class="form-label" for="ma-xac-minh">Mã xác minh</label><input id="ma-xac-minh" v-model.trim="xacMinhForm.maXacMinh" class="form-control" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required></div>
              <button class="btn btn-success" :disabled="dangXuLy">Xác minh</button>
              <button class="btn btn-link" type="button" @click="cheDo = 'dang-nhap'">Quay lại đăng nhập</button>
            </form>
            <form v-else class="vstack gap-3" @submit.prevent="khoiPhucForm.maXacMinh ? datLaiMatKhau() : yeuCauKhoiPhuc()">
              <div><label class="form-label" for="dinh-danh-khoi-phuc">Email hoặc số điện thoại</label><input id="dinh-danh-khoi-phuc" v-model.trim="khoiPhucForm.dinhDanh" class="form-control" required></div>
              <button v-if="!ketQuaMa" class="btn btn-outline-success" :disabled="dangXuLy" type="button" @click="yeuCauKhoiPhuc">Gửi mã khôi phục</button>
              <template v-if="ketQuaMa">
                <p v-if="ketQuaMa.diemDenDaChe" class="small text-muted">Mã gửi tới {{ ketQuaMa.diemDenDaChe }}.</p>
                <div><label class="form-label" for="ma-khoi-phuc">Mã khôi phục</label><input id="ma-khoi-phuc" v-model.trim="khoiPhucForm.maXacMinh" class="form-control" inputmode="numeric" maxlength="6" required></div>
                <div><label class="form-label" for="mat-khau-moi">Mật khẩu mới (ít nhất 12 ký tự, tối đa 72 byte UTF-8)</label><input id="mat-khau-moi" v-model="khoiPhucForm.matKhauMoi" class="form-control" type="password" minlength="12" maxlength="72" required></div>
                <button class="btn btn-success" :disabled="dangXuLy">Đặt lại mật khẩu</button>
              </template>
              <button class="btn btn-link" type="button" @click="cheDo = 'dang-nhap'">Quay lại đăng nhập</button>
            </form>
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
