<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { goiApi } from '@/services/apiClient'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'

const props = defineProps({ buoc: String, dinhDanh: String })
const emit = defineEmits(['quayLai'])
const store = useTaiKhoanKhachStore()
const vungNhap = ref(null)
function chonO() {
  nextTick(() => vungNhap.value?.querySelector('input:not([readonly])')?.focus({ preventScroll: true }))
}
onMounted(chonO)
const cheDo = ref(props.buoc)
const thongBao = ref('')
const loi = ref('')
const dangXuLy = ref(false)
const kenh = ref('EMAIL')
const ketQuaMa = ref(null)
const dangKyForm = ref({ hoTen: '', email: '', soDienThoai: '', matKhau: '' })
const xacMinhForm = ref({ dinhDanh: '', maXacMinh: '' })
const khoiPhucForm = ref({ dinhDanh: props.dinhDanh, maXacMinh: '', matKhauMoi: '' })
const dinhDanhGuiLai = ref(props.dinhDanh)

function moGuiLaiMa() {
  loi.value = ''
  thongBao.value = ''
  dinhDanhGuiLai.value = xacMinhForm.value.dinhDanh || dangKyForm.value.email || props.dinhDanh
  cheDo.value = 'gui-lai'
  chonO()
}

function thongBaoLoi(error) {
  loi.value = error?.message || 'Có lỗi xảy ra. Vui lòng thử lại.'
  thongBao.value = ''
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
    dangKyForm.value.matKhau = ''
    cheDo.value = 'xac-minh'
    chonO()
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
    thongBao.value = 'Xác minh thành công. Bạn có thể đăng nhập.'
    ketQuaMa.value = null
    emit('quayLai', thongBao.value, xacMinhForm.value.dinhDanh)
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function yeuCauMaXacMinhCongKhai() {
  loi.value = ''
  thongBao.value = ''
  const dinhDanh = dinhDanhGuiLai.value.trim()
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
    chonO()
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
    chonO()
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

async function datLaiMatKhau() {
  loi.value = ''
  thongBao.value = ''
  dangXuLy.value = true
  try {
    await goiApi('/khach-hang/khoi-phuc/dat-lai', { method: 'POST', body: JSON.stringify(khoiPhucForm.value) })
    thongBao.value = 'Đổi mật khẩu xong. Hãy đăng nhập bằng mật khẩu mới.'
    emit('quayLai', thongBao.value, khoiPhucForm.value.dinhDanh)
    ketQuaMa.value = null
  } catch (error) { thongBaoLoi(error) } finally { dangXuLy.value = false }
}

</script>

<template>
  <section ref="vungNhap" class="nd-auth" data-bs-theme="light">
    <h2 class="h5 mb-3">{{ cheDo === 'dang-ky' ? 'Tạo tài khoản khách hàng' : cheDo === 'khoi-phuc' ? 'Khôi phục mật khẩu' : 'Xác minh tài khoản' }}</h2>
    <form v-if="cheDo === 'gui-lai'" class="vstack gap-3" @submit.prevent="yeuCauMaXacMinhCongKhai">
      <label>Email hoặc số điện thoại<input v-model.trim="dinhDanhGuiLai" class="form-control" required></label>
      <button class="btn btn-success" :disabled="dangXuLy">Gửi lại mã xác minh</button>
      <button class="btn btn-link" type="button" @click="emit('quayLai')">Quay lại đăng nhập</button>
    </form>
    <form v-else-if="cheDo === 'dang-ky'" class="vstack gap-3" @submit.prevent="dangKy">
      <div><label class="form-label" for="ten-dang-ky">Họ và tên</label><input id="ten-dang-ky" v-model.trim="dangKyForm.hoTen" class="form-control" required maxlength="180"></div>
      <div><label class="form-label" for="email-dang-ky">Email nhận mã xác minh</label><input id="email-dang-ky" v-model.trim="dangKyForm.email" class="form-control" type="email" maxlength="254" autocomplete="email" required></div>
      <div><label class="form-label" for="sdt-dang-ky">Số điện thoại (tùy chọn)</label><input id="sdt-dang-ky" v-model.trim="dangKyForm.soDienThoai" class="form-control" inputmode="tel" maxlength="30"></div>
      <div><label class="form-label" for="mat-khau-dang-ky">Mật khẩu (ít nhất 12 ký tự, tối đa 72 byte UTF-8)</label><input id="mat-khau-dang-ky" v-model="dangKyForm.matKhau" class="form-control" type="password" minlength="12" maxlength="72" autocomplete="new-password" required></div>
      <button class="btn btn-success" :disabled="dangXuLy">{{ dangXuLy ? 'Đang tạo tài khoản…' : 'Tạo tài khoản' }}</button>
      <button class="btn btn-link p-0" type="button" :disabled="dangXuLy" @click="moGuiLaiMa">Đã đăng ký nhưng chưa xác minh?</button>
      <button class="btn btn-link" type="button" @click="emit('quayLai')">Đã có tài khoản? Đăng nhập</button>
    </form>
    <form v-else-if="cheDo === 'xac-minh'" class="vstack gap-3" @submit.prevent="xacMinh">
      <p>Nhập mã xác minh 6 chữ số<span v-if="ketQuaMa?.diemDenDaChe"> gửi tới {{ ketQuaMa.diemDenDaChe }}</span>.</p>
      <div><label class="form-label" for="ma-xac-minh">Mã xác minh</label><input id="ma-xac-minh" v-model.trim="xacMinhForm.maXacMinh" class="form-control" autocomplete="one-time-code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required></div>
      <button class="btn btn-success" :disabled="dangXuLy">Xác minh</button>
      <button class="btn btn-link p-0" type="button" :disabled="dangXuLy" @click="moGuiLaiMa">Gửi lại mã xác minh</button>
      <button class="btn btn-link" type="button" @click="emit('quayLai')">Quay lại đăng nhập</button>
    </form>
    <form v-else class="vstack gap-3" @submit.prevent="ketQuaMa ? datLaiMatKhau() : yeuCauKhoiPhuc()">
      <div><label class="form-label" for="dinh-danh-khoi-phuc">Email hoặc số điện thoại</label><input id="dinh-danh-khoi-phuc" :readonly="!!ketQuaMa" v-model.trim="khoiPhucForm.dinhDanh" class="form-control" required></div>
      <button v-if="!ketQuaMa" class="btn btn-success" :disabled="dangXuLy" type="submit">Gửi mã khôi phục</button>
      <template v-if="ketQuaMa">
        <p v-if="ketQuaMa.diemDenDaChe" class="small">Mã gửi tới {{ ketQuaMa.diemDenDaChe }}.</p>
        <div><label class="form-label" for="ma-khoi-phuc">Mã khôi phục</label><input id="ma-khoi-phuc" v-model.trim="khoiPhucForm.maXacMinh" class="form-control" autocomplete="one-time-code" inputmode="numeric" maxlength="6" required></div>
        <div><label class="form-label" for="mat-khau-moi">Mật khẩu mới (ít nhất 12 ký tự, tối đa 72 byte UTF-8)</label><input id="mat-khau-moi" autocomplete="new-password" v-model="khoiPhucForm.matKhauMoi" class="form-control" type="password" minlength="12" maxlength="72" required></div>
        <button class="btn btn-success" :disabled="dangXuLy">Đặt lại mật khẩu</button>
      </template>
      <button class="btn btn-link" type="button" @click="emit('quayLai')">Quay lại đăng nhập</button>
    </form>
    <div v-if="ketQuaMa?.maThuNghiem" class="alert alert-warning mt-4 mb-0" role="status">
      Mã thử nghiệm local: <strong>{{ ketQuaMa.maThuNghiem }}</strong>. Chỉ dùng để phát triển, không phải tin nhắn email/SMS thật.
    </div>
    <div v-if="thongBao" class="alert alert-success mt-3 mb-0" role="status">{{ thongBao }}</div>
    <div v-if="loi" class="alert alert-danger mt-3 mb-0" role="alert">{{ loi }}</div>
  </section>
</template>
