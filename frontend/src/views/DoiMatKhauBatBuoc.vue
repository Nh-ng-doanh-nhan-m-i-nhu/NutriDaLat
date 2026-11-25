<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { KeyRound, Eye, EyeOff, LogOut } from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const router = useRouter()
const xacThucStore = useXacThucStore()
const matKhauCu = ref('')
const matKhauMoi = ref('')
const xacNhanMatKhau = ref('')
const hienMatKhau = ref(false)
const dangLuu = ref(false)
const loi = ref('')

async function doiMatKhau() {
  loi.value = ''
  if (matKhauMoi.value.length < 8) {
    loi.value = 'Mật khẩu mới cần có ít nhất 8 ký tự.'
    return
  }
  if (matKhauMoi.value === matKhauCu.value) {
    loi.value = 'Mật khẩu mới phải khác mật khẩu hiện tại.'
    return
  }
  if (matKhauMoi.value !== xacNhanMatKhau.value) {
    loi.value = 'Mật khẩu xác nhận chưa khớp.'
    return
  }

  dangLuu.value = true
  try {
    await goiApi('/xac-thuc/doi-mat-khau', {
      method: 'PUT',
      body: JSON.stringify({ matKhauCu: matKhauCu.value, matKhauMoi: matKhauMoi.value }),
    })
    xacThucStore.daDoiMatKhauLanDau()
    await router.replace(xacThucStore.laAdmin ? '/admin' : '/nv')
  } catch (err) {
    loi.value = err.message || 'Không thể đổi mật khẩu. Vui lòng thử lại.'
  } finally {
    dangLuu.value = false
  }
}

function dangXuat() {
  xacThucStore.dangXuat()
  router.replace('/login')
}
</script>

<template>
  <main class="min-vh-100 d-flex align-items-center justify-content-center p-3" style="background: #f8f5ec">
    <section class="card border-0 shadow rounded-4 p-4 p-md-5" style="max-width: 480px; width: 100%">
      <div class="rounded-circle d-flex align-items-center justify-content-center mb-3" style="width: 48px; height: 48px; background: #e8efe8; color: #244f38">
        <KeyRound :size="22" />
      </div>
      <h1 class="h4 fw-bold mb-2" style="color: #193b29">Đổi mật khẩu trước khi tiếp tục</h1>
      <p class="text-secondary mb-4">Tài khoản của bạn cần có mật khẩu mới để bảo vệ quyền truy cập.</p>

      <form @submit.prevent="doiMatKhau">
        <label for="mat-khau-cu" class="form-label">Mật khẩu hiện tại</label>
        <input id="mat-khau-cu" v-model="matKhauCu" class="form-control mb-3" type="password" autocomplete="current-password" required />

        <label for="mat-khau-moi" class="form-label">Mật khẩu mới</label>
        <div class="input-group mb-1">
          <input id="mat-khau-moi" v-model="matKhauMoi" class="form-control" :type="hienMatKhau ? 'text' : 'password'" autocomplete="new-password" minlength="8" required />
          <button class="btn btn-outline-secondary" type="button" :aria-label="hienMatKhau ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'" @click="hienMatKhau = !hienMatKhau">
            <EyeOff v-if="hienMatKhau" :size="17" /><Eye v-else :size="17" />
          </button>
        </div>
        <small class="text-secondary d-block mb-3">Ít nhất 8 ký tự và khác mật khẩu hiện tại.</small>

        <label for="xac-nhan-mat-khau" class="form-label">Nhập lại mật khẩu mới</label>
        <input id="xac-nhan-mat-khau" v-model="xacNhanMatKhau" class="form-control mb-3" :type="hienMatKhau ? 'text' : 'password'" autocomplete="new-password" required />

        <div v-if="loi" class="alert alert-danger py-2" role="alert">{{ loi }}</div>
        <button class="btn btn-success w-100" type="submit" :disabled="dangLuu">
          <span v-if="dangLuu" class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
          Đổi mật khẩu
        </button>
      </form>

      <button class="btn btn-link text-secondary mt-3" type="button" @click="dangXuat"><LogOut :size="16" class="me-1" />Đăng xuất</button>
    </section>
  </main>
</template>
