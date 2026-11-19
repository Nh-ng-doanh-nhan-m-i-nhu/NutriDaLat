<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ShieldCheck, Lock, User, AlertCircle, ArrowRight } from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'

const router = useRouter()
const xacThucStore = useXacThucStore()

const tenDangNhap = ref('')
const matKhau = ref('')
const thongBaoLoi = ref('')
const dangXuLy = ref(false)

async function xuLyDangNhap() {
  thongBaoLoi.value = ''
  if (!tenDangNhap.value.trim() || !matKhau.value) {
    thongBaoLoi.value = 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'
    return
  }

  dangXuLy.value = true
  try {
    const res = await xacThucStore.dangNhap(tenDangNhap.value.trim(), matKhau.value)
    const vaiTros = res?.vaiTros || []
    if (vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN')) {
      router.push('/admin')
    } else {
      router.push('/nv')
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Tên đăng nhập hoặc mật khẩu không chính xác.'
  } finally {
    dangXuLy.value = false
  }
}

function dienTaiKhoanMau(user, pass) {
  tenDangNhap.value = user
  matKhau.value = pass
}
</script>

<template>
  <main class="dang-nhap-admin py-5 bg-light min-vh-100 d-flex align-items-center">
    <div class="container" style="max-width: 480px;">
      <div class="card border-0 shadow-lg card-bo-goc p-4 p-md-5 bg-white">
        <!-- Logo & Header -->
        <div class="text-center mb-4">
          <div class="bieu-tuong-admin mx-auto mb-3">
            <ShieldCheck :size="32" />
          </div>
          <h1 class="h4 fw-bold text-success mb-1">Cổng Quản Trị NutriDaLat</h1>
          <p class="small text-muted mb-0">Hệ thống quản lý đơn hàng & tồn kho nội bộ</p>
        </div>

        <!-- Thông báo lỗi nếu có -->
        <div v-if="thongBaoLoi" class="alert alert-danger small d-flex align-items-center gap-2 mb-3">
          <AlertCircle :size="16" class="flex-shrink-0" />
          <div>{{ thongBaoLoi }}</div>
        </div>

        <!-- Form đăng nhập -->
        <form @submit.prevent="xuLyDangNhap">
          <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Tên đăng nhập:</label>
            <div class="input-group">
              <span class="input-group-text bg-light text-muted">
                <User :size="16" />
              </span>
              <input
                v-model="tenDangNhap"
                type="text"
                class="form-control"
                placeholder="VD: admin hoặc nv_banhang"
                required
                autocomplete="username"
              />
            </div>
          </div>

          <div class="mb-4">
            <label class="form-label small fw-bold text-muted">Mật khẩu:</label>
            <div class="input-group">
              <span class="input-group-text bg-light text-muted">
                <Lock :size="16" />
              </span>
              <input
                v-model="matKhau"
                type="password"
                class="form-control"
                placeholder="Nhập mật khẩu"
                required
                autocomplete="current-password"
              />
            </div>
          </div>

          <button
            type="submit"
            class="btn nut-chinh w-100 py-3 fw-bold d-inline-flex align-items-center justify-content-center gap-2 shadow-sm"
            :disabled="dangXuLy"
          >
            <span v-if="dangXuLy" class="spinner-border spinner-border-sm"></span>
            <span v-else>Đăng nhập hệ thống</span>
            <ArrowRight v-if="!dangXuLy" :size="18" />
          </button>
        </form>

        <!-- Tài khoản mẫu hỗ trợ chấm đồ án -->
        <div class="mt-4 pt-3 border-top">
          <small class="text-muted d-block fw-bold mb-2 text-center" style="font-size: 0.75rem;">
            Tài khoản nhân sự mẫu (Dùng thử đồ án):
          </small>
          <div class="d-flex flex-wrap gap-2 justify-content-center">
            <button
              type="button"
              class="btn btn-sm btn-outline-secondary"
              style="font-size: 0.72rem;"
              @click="dienTaiKhoanMau('admin', 'Admin@123456')"
            >
              Admin (Quản trị viên)
            </button>
            <button
              type="button"
              class="btn btn-sm btn-outline-secondary"
              style="font-size: 0.72rem;"
              @click="dienTaiKhoanMau('nv_banhang', 'BanHang@123456')"
            >
              NV Bán hàng (Xử lý đơn)
            </button>
            <button
              type="button"
              class="btn btn-sm btn-outline-secondary"
              style="font-size: 0.72rem;"
              @click="dienTaiKhoanMau('nv_kho', 'KhoHang@123456')"
            >
              NV Kho (Nhập hàng hoàn)
            </button>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-lon);
}

.bieu-tuong-admin {
  width: 60px;
  height: 60px;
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

.nut-chinh:hover:not(:disabled) {
  background-color: var(--mau-xanh-dam);
  color: var(--mau-kem-sang);
}
</style>
