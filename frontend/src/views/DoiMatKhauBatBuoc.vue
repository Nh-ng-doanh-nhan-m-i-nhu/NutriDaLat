<template>
  <main class="container min-vh-100 d-flex align-items-center justify-content-center py-5">
    <section class="card border-0 shadow-sm rounded-4 p-4 p-md-5 w-100" style="max-width: 520px">
      <div class="mb-4">
        <p class="text-uppercase small fw-bold text-success mb-2">Bảo mật tài khoản</p>
        <h1 class="h3 fw-bold">Đổi mật khẩu lần đầu</h1>
        <p class="text-secondary mb-0">Quản trị viên đã cấp mật khẩu tạm. Hãy tạo mật khẩu mới để tiếp tục.</p>
      </div>

      <div v-if="thongBaoLoi" class="alert alert-danger" role="alert">{{ thongBaoLoi }}</div>

      <form class="d-grid gap-3" @submit.prevent="xuLyDoiMatKhau">
        <label class="form-label mb-0">
          Mật khẩu hiện tại
          <input v-model="matKhauCu" class="form-control mt-1" type="password" autocomplete="current-password" required />
        </label>
        <label class="form-label mb-0">
          Mật khẩu mới
          <input v-model="matKhauMoi" class="form-control mt-1" type="password" autocomplete="new-password" minlength="8" required />
          <small class="text-secondary">Tối thiểu 8 ký tự.</small>
        </label>
        <label class="form-label mb-0">
          Nhập lại mật khẩu mới
          <input v-model="xacNhanMatKhau" class="form-control mt-1" type="password" autocomplete="new-password" minlength="8" required />
        </label>
        <button class="btn btn-success py-2" type="submit" :disabled="dangXuLy">
          {{ dangXuLy ? 'Đang cập nhật…' : 'Đổi mật khẩu và tiếp tục' }}
        </button>
      </form>
    </section>
  </main>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useXacThucStore } from '@/stores/xacThuc'
import { goiApi } from '@/services/apiClient'

const router = useRouter()
const xacThuc = useXacThucStore()
const matKhauCu = ref('')
const matKhauMoi = ref('')
const xacNhanMatKhau = ref('')
const thongBaoLoi = ref('')
const dangXuLy = ref(false)

async function xuLyDoiMatKhau() {
  thongBaoLoi.value = ''
  if (matKhauMoi.value.length < 8) {
    thongBaoLoi.value = 'Mật khẩu mới cần có ít nhất 8 ký tự.'
    return
  }
  if (matKhauMoi.value !== xacNhanMatKhau.value) {
    thongBaoLoi.value = 'Hai lần nhập mật khẩu mới chưa khớp.'
    return
  }
  if (matKhauMoi.value === matKhauCu.value) {
    thongBaoLoi.value = 'Mật khẩu mới phải khác mật khẩu hiện tại.'
    return
  }

  dangXuLy.value = true
  try {
    const res = await goiApi('/xac-thuc/doi-mat-khau', {
      method: 'PUT',
      body: JSON.stringify({ matKhauCu: matKhauCu.value, matKhauMoi: matKhauMoi.value }),
    })
    xacThuc.danhDauDaDoiMatKhauLanDau(res?.duLieu?.token)
    const vaiTros = xacThuc.nguoiDung?.vaiTros || []
    const dichDen = vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN') ? '/admin' : '/nv'
    await router.replace(dichDen)
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể đổi mật khẩu. Vui lòng thử lại.'
  } finally {
    dangXuLy.value = false
  }
}
</script>
