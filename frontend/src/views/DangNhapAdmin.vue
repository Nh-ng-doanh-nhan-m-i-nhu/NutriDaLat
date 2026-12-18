<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { Eye, EyeOff } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import DangKyVaKhoiPhuc from '@/components/DangKyVaKhoiPhuc.vue'
import { dichDenKhach } from '@/router'
import { useTaiKhoanKhachStore } from '@/stores/taiKhoanKhach'
import { useXacThucStore } from '@/stores/xacThuc'

const props = defineProps({ redirect: String })
const emit = defineEmits(['dong'])
const router = useRouter()
const khach = useTaiKhoanKhachStore()
const noiBo = useXacThucStore()
const ten = ref('')
const matKhau = ref('')
const hien = ref(false)
const buoc = ref('dang-nhap')
const loi = ref('')
const thongBao = ref('')
const banDangXuLy = ref(false)
const oTen = ref(null)
const conPhien = computed(() => Boolean(khach.token || noiBo.token))

onMounted(() => oTen.value?.focus({ preventScroll: true }))

async function quayLai(tin = '', dinhDanh = '') {
  buoc.value = 'dang-nhap'
  loi.value = ''
  thongBao.value = tin
  if (dinhDanh) ten.value = dinhDanh
  await nextTick()
  oTen.value?.focus({ preventScroll: true })
}

async function gui() {
  if (banDangXuLy.value || conPhien.value) return
  loi.value = ''
  banDangXuLy.value = true
  try {
    const loai = await noiBo.dangNhap(ten.value.trim(), matKhau.value)
    const dich = loai === 'KHACH_HANG' ? dichDenKhach(props.redirect) : noiBo.duongDanNoiBo
    if (dich) {
      emit('dong', false)
      await router.replace(dich)
    }
  } catch (err) {
    loi.value = err.maTrangThai === 429 ? 'Bạn đã thử quá nhiều lần. Vui lòng thử lại sau.'
      : [400, 401, 403].includes(err.maTrangThai) ? 'Thông tin đăng nhập không chính xác.'
      : 'Chưa thể kết nối. Vui lòng thử lại sau.'
  } finally {
    matKhau.value = ''
    banDangXuLy.value = false
  }
}

async function dangXuat() {
  if (khach.token) await khach.dangXuat()
  if (noiBo.token) await noiBo.dangXuat()
  await quayLai()
}
</script>

<template>
  <section id="bang-dang-nhap" aria-label="Tài khoản NutriDaLat" class="bang-dang-nhap p-3"
    @keydown.esc.stop.prevent="emit('dong')">
    <div class="d-flex align-items-center justify-content-between gap-3 mb-3">
      <h2 v-if="buoc === 'dang-nhap'" class="h5 m-0">Đăng nhập</h2>
      <button type="button" class="btn-close ms-auto" aria-label="Đóng đăng nhập" @click="emit('dong')"></button>
    </div>
    <template v-if="conPhien && !banDangXuLy">
      <p role="status">{{ noiBo.daDangNhap ? 'Tài khoản chưa được cấp quyền vào khu vực làm việc.' : 'Phiên vẫn được giữ. Hãy kiểm tra kết nối rồi thử lại.' }}</p>
      <button type="button" class="btn btn-outline-success me-2" @click="router.go(0)">Thử lại</button>
      <button type="button" class="btn btn-outline-secondary" @click="dangXuat">Đăng xuất</button>
    </template>
    <DangKyVaKhoiPhuc v-else-if="buoc !== 'dang-nhap'" :buoc="buoc" :dinh-danh="ten" @quay-lai="quayLai" />
    <form v-else class="vstack gap-2" @submit.prevent="gui">
      <p v-if="thongBao" class="small mb-0" role="status">{{ thongBao }}</p>
      <p v-if="loi" class="alert alert-danger py-2 mb-0" role="alert">{{ loi }}</p>
      <div>
        <label for="dang-nhap-ten" class="form-label small mb-1">Email, số điện thoại hoặc tên đăng nhập</label>
        <input id="dang-nhap-ten" ref="oTen" v-model="ten" class="form-control" name="username" autocomplete="username"
          autocapitalize="none" :spellcheck="false" maxlength="254" required />
      </div>
      <div>
        <label for="dang-nhap-mat-khau" class="form-label small mb-1">Mật khẩu</label>
        <div class="input-group">
          <input id="dang-nhap-mat-khau" v-model="matKhau" class="form-control" name="password"
            :type="hien ? 'text' : 'password'" autocomplete="current-password" required />
          <button type="button" class="btn btn-outline-secondary" :aria-label="hien ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
            :aria-pressed="hien" @click="hien = !hien">
            <EyeOff v-if="hien" :size="16" aria-hidden="true" /><Eye v-else :size="16" aria-hidden="true" />
          </button>
        </div>
      </div>
      <button type="submit" class="btn nut-chinh" :disabled="banDangXuLy">{{ banDangXuLy ? 'Đang đăng nhập…' : 'Đăng nhập' }}</button>
      <div class="d-flex flex-wrap justify-content-between gap-2 small">
        <button type="button" class="btn btn-link p-0 text-success" @click="buoc = 'dang-ky'">Đăng ký</button>
        <button type="button" class="btn btn-link p-0 text-success" @click="buoc = 'khoi-phuc'">Quên mật khẩu?</button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.bang-dang-nhap {
  background: var(--mau-trang);
  border: 1px solid var(--mau-vien);
  border-radius: var(--bo-goc-vua);
  box-shadow: var(--do-bong-the);
  max-height: calc(100dvh - 6.5rem);
  overflow-y: auto;
  overscroll-behavior: contain;
  scroll-padding: .75rem;
}
.bang-dang-nhap :deep(:focus-visible) {
  outline: 2px solid var(--mau-xanh-thong);
  outline-offset: 2px;
}
</style>
