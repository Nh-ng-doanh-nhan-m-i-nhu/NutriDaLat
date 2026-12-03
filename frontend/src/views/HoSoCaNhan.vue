<script setup>
import { onMounted, ref } from 'vue'
import { useXacThucStore } from '@/stores/xacThuc'
import { goiApi } from '@/services/apiClient'

const xacThuc = useXacThucStore()
const dangTai = ref(false)
const dangLuu = ref(false)
const thongBao = ref('')
const loi = ref('')
const loiMatKhau = ref('')
const thongBaoMatKhau = ref('')
const dangDoiMatKhau = ref(false)
const matKhau = ref({ hienTai: '', moi: '', xacNhan: '' })
const hoSo = ref({ hoTen: '', email: '', soDienThoai: '' })

async function taiHoSo() {
  dangTai.value = true
  loi.value = ''
  try {
    const res = await goiApi('/xac-thuc/thong-tin-ca-nhan')
    const duLieu = res?.duLieu
    if (!duLieu) throw new Error('Không tải được hồ sơ tài khoản.')
    xacThuc.nguoiDung = duLieu
    hoSo.value = {
      hoTen: duLieu.hoTen || '',
      email: duLieu.email || '',
      soDienThoai: duLieu.soDienThoai || '',
    }
  } catch (err) {
    loi.value = err.message || 'Không tải được hồ sơ tài khoản.'
  } finally {
    dangTai.value = false
  }
}

async function capNhatHoSo() {
  loi.value = ''
  thongBao.value = ''
  dangLuu.value = true
  try {
    const res = await goiApi('/xac-thuc/thong-tin-ca-nhan', {
      method: 'PUT',
      body: JSON.stringify({
        hoTen: hoSo.value.hoTen.trim(),
        email: hoSo.value.email.trim() || null,
        soDienThoai: hoSo.value.soDienThoai.trim() || null,
      }),
    })
    if (!res?.duLieu) throw new Error('Không nhận được hồ sơ đã cập nhật.')
    xacThuc.nguoiDung = res.duLieu
    hoSo.value = {
      hoTen: res.duLieu.hoTen || '',
      email: res.duLieu.email || '',
      soDienThoai: res.duLieu.soDienThoai || '',
    }
    thongBao.value = 'Đã cập nhật hồ sơ của bạn.'
  } catch (err) {
    loi.value = err.message || 'Không thể cập nhật hồ sơ. Vui lòng thử lại.'
  } finally {
    dangLuu.value = false
  }
}

async function doiMatKhau() {
  loiMatKhau.value = ''
  thongBaoMatKhau.value = ''
  if (matKhau.value.moi.length < 8) {
    loiMatKhau.value = 'Mật khẩu mới cần có ít nhất 8 ký tự.'
    return
  }
  if (matKhau.value.moi !== matKhau.value.xacNhan) {
    loiMatKhau.value = 'Hai lần nhập mật khẩu mới chưa khớp.'
    return
  }
  if (matKhau.value.moi === matKhau.value.hienTai) {
    loiMatKhau.value = 'Mật khẩu mới phải khác mật khẩu hiện tại.'
    return
  }
  dangDoiMatKhau.value = true
  try {
    const res = await goiApi('/xac-thuc/doi-mat-khau', {
      method: 'PUT',
      body: JSON.stringify({ matKhauCu: matKhau.value.hienTai, matKhauMoi: matKhau.value.moi }),
    })
    xacThuc.danhDauDaDoiMatKhauLanDau(res?.duLieu?.token)
    matKhau.value = { hienTai: '', moi: '', xacNhan: '' }
    thongBaoMatKhau.value = 'Đã đổi mật khẩu và làm mới phiên đăng nhập hiện tại.'
  } catch (err) {
    loiMatKhau.value = err.message || 'Không thể đổi mật khẩu. Vui lòng thử lại.'
  } finally {
    dangDoiMatKhau.value = false
  }
}

onMounted(taiHoSo)
</script>

<template>
  <main class="container py-5" style="max-width: 820px">
    <section class="card border-0 shadow-sm rounded-4 p-4 p-md-5">
      <div class="mb-4">
        <p class="text-uppercase small fw-bold text-success mb-2">Tài khoản nội bộ</p>
        <h1 class="h3 fw-bold">Hồ sơ cá nhân</h1>
        <p class="text-secondary mb-0">Bạn có thể cập nhật họ tên, email và số điện thoại của chính mình.</p>
      </div>

      <div v-if="loi" class="alert alert-danger" role="alert">{{ loi }}</div>
      <div v-if="thongBao" class="alert alert-success" role="status">{{ thongBao }}</div>

      <form v-if="!dangTai" class="d-grid gap-3" @submit.prevent="capNhatHoSo">
        <label class="form-label mb-0">
          Tên đăng nhập
          <input class="form-control mt-1" :value="xacThuc.nguoiDung?.tenDangNhap" disabled />
        </label>
        <label class="form-label mb-0">
          Họ và tên
          <input v-model="hoSo.hoTen" class="form-control mt-1" maxlength="180" autocomplete="name" required />
        </label>
        <label class="form-label mb-0">
          Email
          <input v-model="hoSo.email" class="form-control mt-1" type="email" maxlength="254" autocomplete="email" />
        </label>
        <label class="form-label mb-0">
          Số điện thoại
          <input v-model="hoSo.soDienThoai" class="form-control mt-1" type="tel" maxlength="30" autocomplete="tel" />
        </label>
        <label class="form-label mb-0">
          Vai trò
          <input class="form-control mt-1" :value="(xacThuc.nguoiDung?.vaiTros || []).join(', ')" disabled />
          <small class="text-secondary">Vai trò chỉ do quản trị viên quản lý.</small>
        </label>
        <div>
          <button class="btn btn-success px-4" type="submit" :disabled="dangLuu">
            {{ dangLuu ? 'Đang lưu…' : 'Lưu hồ sơ' }}
          </button>
        </div>
      </form>
      <p v-else class="text-secondary mb-0" role="status">Đang tải hồ sơ…</p>

      <hr class="my-4" />
      <section aria-labelledby="doi-mat-khau-tieu-de">
        <h2 id="doi-mat-khau-tieu-de" class="h5 fw-bold">Đổi mật khẩu</h2>
        <p class="text-secondary">Nhập mật khẩu hiện tại để xác nhận trước khi đổi.</p>
        <div v-if="loiMatKhau" class="alert alert-danger" role="alert">{{ loiMatKhau }}</div>
        <div v-if="thongBaoMatKhau" class="alert alert-success" role="status">{{ thongBaoMatKhau }}</div>
        <form class="d-grid gap-3" @submit.prevent="doiMatKhau">
          <label class="form-label mb-0">Mật khẩu hiện tại
            <input v-model="matKhau.hienTai" class="form-control mt-1" type="password" autocomplete="current-password" required />
          </label>
          <label class="form-label mb-0">Mật khẩu mới
            <input v-model="matKhau.moi" class="form-control mt-1" type="password" autocomplete="new-password" minlength="8" required />
          </label>
          <label class="form-label mb-0">Nhập lại mật khẩu mới
            <input v-model="matKhau.xacNhan" class="form-control mt-1" type="password" autocomplete="new-password" minlength="8" required />
          </label>
          <div><button class="btn btn-outline-success px-4" type="submit" :disabled="dangDoiMatKhau">
            {{ dangDoiMatKhau ? 'Đang cập nhật…' : 'Đổi mật khẩu' }}
          </button></div>
        </form>
      </section>
    </section>
  </main>
</template>
