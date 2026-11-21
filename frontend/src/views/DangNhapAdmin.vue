<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import {
  User,
  Eye,
  EyeOff,
  ShieldCheck,
  AlertCircle,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'

const router = useRouter()
const xacThucStore = useXacThucStore()
const chuyenCanhStore = useChuyenCanhStore()

// Trạng thái của stage: 'welcome' | 'login' | 'transition'
const stageState = ref('welcome')
const busy = ref(false)
const dangXuLy = ref(false)
const coLoi = ref(false)
const thongBaoLoi = ref('')

// Form state
const tenDangNhap = ref('admin')
const matKhau = ref('Admin@123456')
const hienMatKhau = ref(false)
const ghiNhoDangNhap = ref(true)
const vaiTroChon = ref('admin')

// Template refs
const rootRef = ref(null)
const stageRef = ref(null)
const loginRef = ref(null)
const planeRef = ref(null)
const introRef = ref(null)
const welcomeRef = ref(null)
const topRef = ref(null)
const bottomRef = ref(null)
const formRef = ref(null)
const liveText = ref('Chào mừng bạn đến với NutriDaLat.')

// Web Animations tracking
let activeAnimations = []

const motion = (element, frames, options) => {
  if (!element) return null
  const animation = element.animate(frames, options)
  activeAnimations.push(animation)
  return animation
}

const clearAnimations = () => {
  activeAnimations.forEach((a) => {
    try {
      a.cancel()
    } catch (e) {}
  })
  activeAnimations = []
}

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

const reduceMotion = () => {
  if (typeof window === 'undefined') return false
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches
}

const initialClip = () => {
  if (typeof window !== 'undefined' && window.innerWidth <= 560) {
    return 'polygon(82% 0%, 100% 0%, 100% 100%, 120% 100%)'
  }
  return 'polygon(52% 0%, 100% 0%, 100% 100%, 88% 100%)'
}

const offLeft = 'polygon(-50% 0%, -8% 0%, -50% 100%, -50% 100%)'
const covered = 'polygon(0% 0%, 100% 0%, 100% 100%, 0% 100%)'

// ============================================================
// HIỆU ỨNG VÀO TRANG LOGIN (QUÉT TỪ TRÁI SANG PHẢI)
// ============================================================
async function welcomeLogin() {
  if (busy.value) return
  busy.value = true
  clearAnimations()

  stageState.value = 'welcome'
  liveText.value = 'Chào mừng bạn đến với NutriDaLat.'

  if (!reduceMotion() && planeRef.value) {
    const planeAnim = motion(
      planeRef.value,
      [
        { clipPath: offLeft, offset: 0 },
        { clipPath: 'polygon(0% 0%, 74% 0%, 26% 100%, 0% 100%)', offset: 0.18 },
        { clipPath: 'polygon(0% 0%, 100% 0%, 100% 75%, 0% 100%)', offset: 0.30 },
        { clipPath: covered, offset: 0.40 },
        { clipPath: covered, offset: 0.60 },
        { clipPath: 'polygon(0% 0%, 100% 0%, 100% 100%, 54% 100%)', offset: 0.79 },
        { clipPath: initialClip(), offset: 1 }
      ],
      { duration: 2300, easing: 'linear', fill: 'forwards' }
    )

    if (introRef.value) {
      motion(
        introRef.value,
        [
          { opacity: 0, transform: 'translateX(-35px)', filter: 'blur(7px)', offset: 0 },
          { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)', offset: 0.25 },
          { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)', offset: 0.66 },
          { opacity: 0, transform: 'translateX(35px)', filter: 'blur(7px)', offset: 1 }
        ],
        { duration: 920, delay: 660, easing: 'ease-in-out', fill: 'both' }
      )
    }

    if (stageRef.value) {
      const steps = stageRef.value.querySelectorAll('.nd-step')
      steps.forEach((item, index) => {
        motion(
          item,
          [
            { opacity: 0, transform: 'translateX(-100px)', filter: 'blur(9px)' },
            { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)' }
          ],
          { duration: 440, delay: 1550 + index * 55, easing: 'cubic-bezier(.2,.7,.2,1)', fill: 'both' }
        )
      })
    }

    if (welcomeRef.value) {
      motion(
        welcomeRef.value,
        [
          { opacity: 0, transform: 'translateX(100px)', filter: 'blur(8px)' },
          { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)' }
        ],
        { duration: 520, delay: 1700, easing: 'ease-out', fill: 'both' }
      )
    }

    if (topRef.value) {
      motion(
        topRef.value,
        [
          { opacity: 0, transform: 'translateX(-30px)' },
          { opacity: 1, transform: 'translateX(0)' }
        ],
        { duration: 450, delay: 1600, easing: 'ease-out', fill: 'both' }
      )
    }

    if (bottomRef.value) {
      motion(
        bottomRef.value,
        [{ opacity: 0 }, { opacity: 1 }],
        { duration: 380, delay: 1820, fill: 'both' }
      )
    }

    if (planeAnim) {
      await planeAnim.finished
    }
  }

  stageState.value = 'login'
  clearAnimations()
  if (planeRef.value) {
    planeRef.value.style.clipPath = initialClip()
  }
  busy.value = false
  liveText.value = 'Trang đăng nhập đã sẵn sàng.'
}

// ============================================================
// CHỌN TÀI KHOẢN MẪU KIỂM THỬ NHANH
// ============================================================
function dienTaiKhoanMau(taiKhoan, matKhauMau) {
  if (busy.value) return
  tenDangNhap.value = taiKhoan
  matKhau.value = matKhauMau
  if (taiKhoan === 'admin') vaiTroChon.value = 'admin'
  else if (taiKhoan === 'nv_banhang') vaiTroChon.value = 'sales'
  else if (taiKhoan === 'nv_kho') vaiTroChon.value = 'warehouse'
}

// ============================================================
// XỬ LÝ ĐĂNG NHẬP THẬT & HIỆU ỨNG CHUYỂN CẢNH (QUÉT TỪ PHẢI SANG TRÁI)
// ============================================================
async function xuLyDangNhap() {
  if (busy.value || dangXuLy.value) return
  thongBaoLoi.value = ''
  coLoi.value = false

  if (!tenDangNhap.value.trim() || !matKhau.value) {
    baoLoi('Vui lòng nhập đầy đủ tài khoản và mật khẩu.')
    return
  }

  dangXuLy.value = true
  liveText.value = 'Đang xác thực thông tin đăng nhập…'

  try {
    // 1. Gọi API xác thực thật của Spring Boot
    const res = await xacThucStore.dangNhap(tenDangNhap.value.trim(), matKhau.value)
    const vaiTros = res?.vaiTros || []
    const dichDen = (vaiTros.includes('ADMIN') || vaiTros.includes('ROLE_ADMIN')) ? '/admin' : '/nv'

    // 2. Xác thực thành công -> Khóa tương tác và bắt đầu animation chuyển cảnh
    busy.value = true
    stageState.value = 'transition'
    liveText.value = 'Đăng nhập thành công. Đang mở không gian làm việc…'

    const reduced = reduceMotion()

    if (!reduced) {
      // Form trượt sang trái và mờ dần
      if (stageRef.value) {
        const steps = stageRef.value.querySelectorAll('.nd-step')
        steps.forEach((item, index) => {
          motion(
            item,
            [
              { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)' },
              { opacity: 0, transform: 'translateX(-100px)', filter: 'blur(9px)' }
            ],
            { duration: 420, delay: index * 55, easing: 'cubic-bezier(.45,0,.25,1)', fill: 'forwards' }
          )
        })
      }

      // Lời chào bên phải trượt sang phải và mờ dần
      if (welcomeRef.value) {
        motion(
          welcomeRef.value,
          [
            { opacity: 1, transform: 'translateX(0)', filter: 'blur(0px)' },
            { opacity: 0, transform: 'translateX(100px)', filter: 'blur(8px)' }
          ],
          { duration: 450, easing: 'ease-in', fill: 'forwards' }
        )
      }

      // Top bar & bottom bar mờ dần
      if (topRef.value) {
        motion(topRef.value, [{ opacity: 1 }, { opacity: 0 }], { duration: 350, delay: 180, fill: 'forwards' })
      }
      if (bottomRef.value) {
        motion(bottomRef.value, [{ opacity: 1 }, { opacity: 0 }], { duration: 300, fill: 'forwards' })
      }

      // Mảng nền quét từ phải sang trái phủ kín viewport
      if (planeRef.value) {
        motion(
          planeRef.value,
          [
            { clipPath: initialClip(), offset: 0 },
            { clipPath: 'polygon(0% 0%, 100% 0%, 100% 100%, 54% 100%)', offset: 0.23 },
            { clipPath: covered, offset: 0.44 },
            { clipPath: covered, offset: 0.49 },
            { clipPath: 'polygon(0% 0%, 100% 0%, 100% 75%, 0% 100%)', offset: 0.58 },
            { clipPath: 'polygon(0% 0%, 74% 0%, 26% 100%, 0% 100%)', offset: 0.77 },
            { clipPath: offLeft, offset: 1 }
          ],
          { duration: 2050, delay: 220, easing: 'linear', fill: 'forwards' }
        )
      }

      // Chờ đến mốc 1190ms (thời điểm mảng nền đang phủ kín 100% viewport)
      await wait(1190)
    }

    // 3. Tại thời điểm màn hình được che kín hoàn toàn:
    // Chuyển sang lớp phủ liên tục ở App.vue và đổi route ngầm sang trang đích
    await chuyenCanhStore.batDauQuetMo(dichDen)

  } catch (err) {
    baoLoi(err.message || 'Tên đăng nhập hoặc mật khẩu không chính xác.')
  } finally {
    dangXuLy.value = false
    busy.value = false
  }
}

function baoLoi(thongDiep) {
  thongBaoLoi.value = thongDiep
  coLoi.value = true
  liveText.value = thongDiep
  setTimeout(() => {
    coLoi.value = false
  }, 800)
}

function onWindowResize() {
  if (!busy.value && stageState.value === 'login' && planeRef.value) {
    planeRef.value.style.clipPath = initialClip()
  }
}

onMounted(() => {
  window.addEventListener('resize', onWindowResize)
  welcomeLogin()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onWindowResize)
  clearAnimations()
})
</script>

<template>
  <div id="nd-login-app" ref="rootRef">
    <div
      ref="stageRef"
      class="nd-stage"
      :data-state="stageState"
      :class="{ 'rung-lac-loi': coLoi }"
    >
      <!-- Màn hình Đăng nhập (Phủ đúng 100dvh ngay từ trạng thái đứng yên) -->
      <section
        ref="loginRef"
        class="nd-screen nd-login"
        aria-label="Đăng nhập NutriDaLat"
        :inert="busy && stageState !== 'login'"
      >
        <!-- Header đầu trang -->
        <header ref="topRef" class="nd-top">
          <div class="nd-symbol" aria-hidden="true">
            <img src="/logo-nutridalat.png" alt="NutriDaLat" class="logo-top-that" />
          </div>
          <div>
            <div class="nd-brand">NutriDaLat</div>
            <div class="nd-tagline">Tinh hoa Đà Lạt trong từng món quà</div>
          </div>
          <div class="nd-top-note">KHÔNG GIAN QUẢN TRỊ</div>
        </header>

        <!-- Bố cục đăng nhập 2 cột chuẩn tham chiếu -->
        <div class="nd-login-layout">
          <!-- Cột trái: Form xác thực -->
          <form ref="formRef" class="nd-auth" @submit.prevent="xuLyDangNhap">
            <div class="nd-step">
              <h2>Đăng nhập quản trị</h2>
              <p class="nd-sub">Chào mừng trở lại! Vui lòng đăng nhập để tiếp tục công việc.</p>
            </div>

            <!-- Báo lỗi xác thực -->
            <div
              v-if="thongBaoLoi"
              class="alert-nd-loi nd-step d-flex align-items-center gap-2 mt-3 p-2 rounded-2"
              role="alert"
            >
              <AlertCircle :size="16" class="text-danger flex-shrink-0" />
              <span>{{ thongBaoLoi }}</span>
            </div>

            <!-- Các ô nhập liệu -->
            <div class="nd-fields">
              <label class="nd-field nd-step">
                <span>Tài khoản</span>
                <input
                  v-model="tenDangNhap"
                  type="text"
                  name="username"
                  autocomplete="username"
                  aria-label="Tài khoản"
                  required
                />
                <User class="nd-icon-inside" :size="17" aria-hidden="true" />
              </label>

              <label class="nd-field nd-step">
                <span>Mật khẩu</span>
                <input
                  v-model="matKhau"
                  :type="hienMatKhau ? 'text' : 'password'"
                  name="password"
                  autocomplete="current-password"
                  aria-label="Mật khẩu"
                  required
                />
                <button
                  type="button"
                  class="nd-eye"
                  :aria-label="hienMatKhau ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
                  @click="hienMatKhau = !hienMatKhau"
                >
                  <EyeOff v-if="hienMatKhau" :size="17" />
                  <Eye v-else :size="17" />
                </button>
              </label>
            </div>

            <!-- Ghi nhớ phiên và bảo mật -->
            <div class="nd-options nd-step">
              <label class="nd-remember">
                <input v-model="ghiNhoDangNhap" type="checkbox" />
                <span>Ghi nhớ phiên làm việc</span>
              </label>
              <span class="nd-secure">
                <ShieldCheck :size="13" />
                <span>Bảo mật JWT</span>
              </span>
            </div>

            <!-- Nút gửi -->
            <div class="nd-step">
              <button
                type="submit"
                class="nd-submit"
                :disabled="dangXuLy || busy"
              >
                <span v-if="dangXuLy">ĐANG XÁC THỰC…</span>
                <span v-else>ĐĂNG NHẬP</span>
              </button>
            </div>

            <!-- Khối tài khoản kiểm thử nhanh (chuẩn tài khoản thật) -->
            <div class="nd-quick nd-step">
              <div class="nd-quick-title">TÀI KHOẢN KIỂM THỬ NHANH</div>
              <div class="nd-roles" role="group" aria-label="Chọn vai trò đăng nhập">
                <button
                  type="button"
                  class="nd-role"
                  :aria-pressed="vaiTroChon === 'admin'"
                  @click="dienTaiKhoanMau('admin', 'Admin@123456')"
                >
                  Admin
                </button>
                <button
                  type="button"
                  class="nd-role"
                  :aria-pressed="vaiTroChon === 'sales'"
                  @click="dienTaiKhoanMau('nv_banhang', 'BanHang@123456')"
                >
                  NV Bán hàng
                </button>
                <button
                  type="button"
                  class="nd-role"
                  :aria-pressed="vaiTroChon === 'warehouse'"
                  @click="dienTaiKhoanMau('nv_kho', 'KhoHang@123456')"
                >
                  Thủ kho
                </button>
              </div>
            </div>
          </form>

          <!-- Cột phải: Lời chào đón nhận diện thương hiệu -->
          <div ref="welcomeRef" class="nd-welcome" aria-hidden="true">
            <div class="nd-eyebrow">NUTRIDALAT</div>
            <h3>Tinh hoa Đà Lạt<br>trong từng món quà.</h3>
            <p>Chào mừng bạn trở lại với không gian làm việc NutriDaLat.</p>
            <div class="nd-welcome-rule"></div>
          </div>
        </div>

        <!-- Chân trang -->
        <div ref="bottomRef" class="nd-bottom">
          NutriDaLat · Từ cao nguyên, gửi trọn yêu thương
        </div>
      </section>

      <!-- Mảng nền gradient chéo (Wedge Plane) -->
      <div ref="planeRef" class="nd-plane" aria-hidden="true"></div>

      <!-- Màn hình chào mừng quét qua khi vừa vào trang (Center Intro) -->
      <div ref="introRef" class="nd-intro" aria-hidden="true">
        <div class="nd-intro-symbol">
          <img src="/logo-nutridalat.png" alt="NutriDaLat" class="logo-intro-that" />
        </div>
        <div class="nd-intro-kicker">CHÀO MỪNG BẠN ĐẾN VỚI</div>
        <div class="nd-intro-brand">NutriDaLat</div>
        <div class="nd-intro-tagline">Tinh hoa Đà Lạt trong từng món quà</div>
      </div>
    </div>

    <!-- Live announcer hỗ trợ trợ năng (Accessibility) -->
    <span
      class="nd-live"
      aria-live="polite"
      style="position:absolute;width:1px;height:1px;overflow:hidden;clip-path:inset(50%)"
    >
      {{ liveText }}
    </span>
  </div>
</template>

<style scoped>
#nd-login-app {
  --nd-bg: #0c2118;
  --nd-ink: #f7f8ef;
  --nd-muted: #adbaad;
  color-scheme: dark;
  color: var(--nd-ink);
  font: 14px/1.55 'Be Vietnam Pro', Inter, Arial, sans-serif;
  width: 100%;
  isolation: isolate;
  position: relative;
  background: var(--nd-bg);
}

#nd-login-app * {
  box-sizing: border-box;
}

#nd-login-app button,
#nd-login-app input {
  font: inherit;
}

#nd-login-app button {
  color: inherit;
  cursor: pointer;
}

#nd-login-app button:focus-visible,
#nd-login-app input:focus-visible {
  outline: 2px solid #f2cc72;
  outline-offset: 4px;
}

/* ============================================================
   KHUNG STAGE PHỦ TOÀN VIEWPORT (100DVH) NGAY TỪ ĐẦU
   ============================================================ */
.nd-stage {
  display: grid;
  position: relative;
  min-height: 100vh;
  min-height: 100dvh;
  background: var(--nd-bg);
  border: 1px solid #e8ac40;
  overflow: hidden;
  box-shadow: inset 0 0 36px rgba(193, 139, 37, 0.08);
}

.nd-screen {
  grid-area: 1/1;
  min-width: 0;
  min-height: calc(100dvh - 2px);
  position: relative;
}

.nd-login {
  z-index: 2;
  display: flex;
  flex-direction: column;
  background: radial-gradient(ellipse at 20% 100%, rgba(32, 92, 53, 0.2), transparent 55%);
}

/* Header */
.nd-top {
  padding: 28px 42px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.nd-symbol {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border: 1px solid rgba(199, 166, 98, 0.4);
  border-radius: 50%;
  color: #d1bd80;
  background: #1a3324;
  flex-shrink: 0;
  overflow: hidden;
}

.logo-top-that {
  width: 32px;
  height: 32px;
  object-fit: contain;
  filter: brightness(1.2);
}

.nd-brand {
  font: 26px/1.1 'Be Vietnam Pro', Georgia, serif;
  letter-spacing: -0.7px;
  color: #d9c693;
  font-weight: 700;
}

.nd-tagline {
  font-size: 10px;
  margin-top: 4px;
  letter-spacing: 0.3px;
  color: #b9ba97;
}

.nd-top-note {
  margin-left: auto;
  margin-right: 40px;
  color: #c4c7ae;
  font-size: 10px;
  letter-spacing: 2px;
  font-weight: 600;
}

/* Bố cục 2 cột Form + Lời chào */
.nd-login-layout {
  flex: 1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  align-items: center;
  gap: 85px;
  padding: 20px 7.5% 56px;
}

.nd-auth {
  max-width: 365px;
  width: 100%;
}

.nd-auth h2 {
  font-size: 27px;
  line-height: 1.25;
  letter-spacing: -0.7px;
  font-weight: 700;
  margin: 0;
  color: #ffffff;
}

.nd-sub {
  margin-top: 10px;
  color: var(--nd-muted);
  font-size: 13px;
  max-width: 340px;
}

.alert-nd-loi {
  background: rgba(220, 53, 69, 0.15);
  border: 1px solid rgba(220, 53, 69, 0.4);
  color: #ff858d;
  font-size: 12px;
}

.nd-fields {
  margin-top: 26px;
  display: grid;
  gap: 21px;
}

.nd-field {
  display: block;
  border-bottom: 1px solid #8a988b;
  position: relative;
}

.nd-field > span {
  font-size: 11px;
  color: #a8b7a6;
  display: block;
  margin-bottom: 3px;
}

.nd-field input {
  width: 100%;
  padding: 7px 39px 9px 0;
  background: transparent;
  color: var(--nd-ink);
  border: 0;
  border-radius: 0;
  font-size: 15px;
  min-height: 35px;
  outline: none;
}

.nd-field-icon,
.nd-icon-inside {
  position: absolute;
  right: 4px;
  bottom: 12px;
  color: #b5bea9;
  pointer-events: none;
}

.nd-eye {
  position: absolute;
  right: 0;
  bottom: 2px;
  border: 0;
  background: transparent;
  padding: 9px 4px;
  display: grid;
  place-items: center;
  color: #b5bea9;
}

.nd-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-size: 11px;
  color: #b8c2b4;
  margin: 18px 0 23px;
}

.nd-remember {
  display: flex;
  align-items: center;
  gap: 7px;
  cursor: pointer;
}

.nd-remember input {
  accent-color: #dca433;
  margin: 0;
  width: 13px;
  height: 13px;
}

.nd-secure {
  color: #dcb45f;
  display: flex;
  align-items: center;
  gap: 5px;
}

.nd-submit {
  width: 100%;
  border: 1px solid #e4ad43;
  border-radius: 24px;
  padding: 12px 18px;
  background: linear-gradient(110deg, #ecaf3b, #d58c24);
  color: #17251b;
  font-weight: 750;
  font-size: 13px;
  letter-spacing: 0.2px;
  box-shadow: 0 4px 24px rgba(235, 178, 53, 0.16);
  min-height: 45px;
  cursor: pointer;
  transition: filter 0.2s;
}

.nd-submit:hover:not(:disabled) {
  filter: brightness(1.08);
}

.nd-submit:disabled {
  opacity: 0.8;
  cursor: wait;
}

.nd-quick {
  margin-top: 25px;
  padding-top: 19px;
  border-top: 1px solid rgba(167, 176, 155, 0.16);
}

.nd-quick-title {
  font-size: 10px;
  letter-spacing: 0.9px;
  color: #a2b09d;
  margin-bottom: 10px;
  font-weight: 600;
}

.nd-roles {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.nd-role {
  border: 1px solid rgba(161, 176, 156, 0.24);
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.03);
  color: #bdc8b7;
  min-height: 32px;
  cursor: pointer;
  transition: all 0.2s;
}

.nd-role[aria-pressed='true'] {
  border-color: #e6b44f;
  color: #f3c870;
  background: rgba(209, 166, 59, 0.1);
}

/* Lời chào bên phải */
.nd-welcome {
  position: relative;
  align-self: center;
  text-align: right;
  padding: 0 0 26px 10px;
  z-index: 1;
}

.nd-eyebrow {
  font-size: 10px;
  letter-spacing: 2.5px;
  color: #d7c897;
  margin-bottom: 17px;
}

.nd-welcome h3 {
  font: 38px/1.23 Georgia, serif;
  font-weight: 400;
  letter-spacing: -0.4px;
  text-wrap: balance;
  margin: 0;
  color: #ffffff;
}

.nd-welcome p {
  font-size: 12px;
  color: #ced0b1;
  margin: 17px 0 0 auto;
  max-width: 220px;
}

.nd-welcome-rule {
  width: 45px;
  height: 1px;
  background: #d4b364;
  margin: 25px 0 0 auto;
}

.nd-bottom {
  position: absolute;
  bottom: 17px;
  left: 7.5%;
  font-size: 10px;
  color: #7e9680;
  letter-spacing: 0.4px;
}

/* ============================================================
   MẢNG NỀN CHÉO GRADIENT (ND-PLANE)
   ============================================================ */
.nd-plane {
  grid-area: 1/1;
  position: relative;
  z-index: 1;
  pointer-events: none;
  min-height: calc(100dvh - 2px);
  background: linear-gradient(119deg, #103c2b 10%, #426139 52%, #8d7b35 100%);
  clip-path: polygon(52% 0, 100% 0, 100% 100%, 88% 100%);
  will-change: clip-path;
}

.nd-plane::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 95% 0, rgba(209, 173, 64, 0.2), transparent 65%);
}

/* ============================================================
   MÀN HÌNH CHÀO MỪNG TRUNG TÂM (ND-INTRO)
   ============================================================ */
.nd-intro {
  position: relative;
  grid-area: 1/1;
  z-index: 6;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 40px 25px;
  pointer-events: none;
  text-align: center;
  opacity: 0;
  visibility: hidden;
}

.nd-intro-symbol {
  width: 58px;
  height: 58px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(233, 210, 156, 0.45);
  border-radius: 50%;
  color: #e8d6a5;
  margin-bottom: 6px;
  background: #1a3324;
}

.logo-intro-that {
  width: 42px;
  height: 42px;
  object-fit: contain;
  filter: brightness(1.25);
}

.nd-intro-kicker {
  font-size: 11px;
  letter-spacing: 2.5px;
  color: #e0d6ab;
}

.nd-intro-brand {
  font: 48px/1.15 Georgia, serif;
  color: #faf5df;
  letter-spacing: -1px;
}

.nd-intro-tagline {
  font-size: 12px;
  color: #e0debc;
}

/* Trạng thái welcome */
.nd-stage[data-state='welcome'] .nd-intro {
  visibility: visible;
}

.nd-stage[data-state='welcome'] .nd-plane {
  z-index: 5;
  clip-path: polygon(-50% 0%, -8% 0%, -50% 100%, -50% 100%);
}

.nd-stage[data-state='welcome'] .nd-step,
.nd-stage[data-state='welcome'] .nd-top,
.nd-stage[data-state='welcome'] .nd-welcome,
.nd-stage[data-state='welcome'] .nd-bottom {
  opacity: 0;
}

.nd-stage[data-state='transition'] .nd-plane {
  z-index: 5;
}

/* Hiệu ứng rung lắc khi có lỗi */
.rung-lac-loi {
  animation: rung-lac 0.6s cubic-bezier(0.36, 0.07, 0.19, 0.97) both;
}

@keyframes rung-lac {
  10%, 90% { transform: translate3d(-2px, 0, 0); }
  20%, 80% { transform: translate3d(3px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-5px, 0, 0); }
  40%, 60% { transform: translate3d(5px, 0, 0); }
}

/* Responsive */
@media (max-width: 750px) {
  .nd-login-layout {
    gap: 36px;
    padding-left: 6%;
    padding-right: 6%;
  }
  .nd-top {
    padding: 26px 6%;
  }
  .nd-welcome h3 {
    font-size: 30px;
  }
  .nd-top-note {
    display: none;
  }
}

@media (max-width: 560px) {
  .nd-login-layout {
    grid-template-columns: 1fr;
    padding: 24px 7% 60px;
    gap: 0;
  }
  .nd-auth {
    max-width: none;
  }
  .nd-welcome {
    display: none;
  }
  .nd-login,
  .nd-stage,
  .nd-plane,
  .nd-screen {
    min-height: max(660px, 100dvh);
  }
  .nd-auth h2 {
    font-size: 25px;
  }
  .nd-top {
    padding: 26px 7% 12px;
  }
  .nd-fields {
    margin-top: 25px;
  }
  .nd-field input {
    font-size: 16px;
  }
  .nd-bottom {
    left: 7%;
    font-size: 9px;
  }
  .nd-intro-brand {
    font-size: 38px;
  }
}
</style>
