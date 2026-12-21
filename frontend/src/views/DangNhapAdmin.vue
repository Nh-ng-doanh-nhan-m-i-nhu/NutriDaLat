<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { Eye, EyeOff, UserRound, ArrowLeft } from 'lucide-vue-next'
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { useXacThucStore } from '@/stores/xacThuc'
import { dichDenNoiBo } from '@/router'

const route = useRoute()
const router = useRouter()
const xacThuc = useXacThucStore()
const ten = ref('')
const matKhau = ref('')
const hien = ref(false)
const loi = ref('')
const oTen = ref(null)
const dangXuLy = ref(false)
onMounted(() => oTen.value?.focus({ preventScroll: true }))

async function gui() {
  if (dangXuLy.value) return
  dangXuLy.value = true
  loi.value = ''
  try {
    await xacThuc.dangNhap(ten.value.trim(), matKhau.value)
    if (!xacThuc.duongDanNoiBo) {
      await xacThuc.dangXuat()
      loi.value = 'Tài khoản chưa được cấp quyền nội bộ.'
      return
    }
    await router.replace(dichDenNoiBo(route.query.redirect, xacThuc.duongDanNoiBo))
  } catch (e) {
    loi.value = e.maTrangThai === 429 ? 'Bạn đã thử quá nhiều lần. Vui lòng thử lại sau.'
      : [400, 401, 403].includes(e.maTrangThai) ? 'Tên đăng nhập hoặc mật khẩu không đúng.'
      : 'Chưa thể kết nối. Vui lòng thử lại sau.'
  } finally {
    matKhau.value = ''
    dangXuLy.value = false
  }
}
</script>



<template>
  <main id="nd-login-app">
    <div class="nd-stage">
      <section class="nd-screen nd-login" aria-label="Đăng nhập quản trị NutriDaLat">
        <header class="nd-top">
          <LogoNutriDaLat bien-the="bieu-tuong" an-mo-ta class="nd-symbol" />
          <div>
            <div class="nd-brand">NutriDaLat</div>
            <div class="nd-tagline">Cao nguyên trong từng món quà</div>
          </div>
          <div class="nd-top-note">KHÔNG GIAN QUẢN TRỊ</div>
        </header>

        <div class="nd-login-layout">
          <form class="nd-auth" @submit.prevent="gui">
            <div class="nd-step">
              <h1>Đăng nhập quản trị</h1>
              <p class="nd-sub">Chào mừng trở lại! Vui lòng đăng nhập để tiếp tục công việc.</p>
            </div>

            <p v-if="loi" class="alert-nd-loi mt-3 p-2 rounded-2" role="alert">{{ loi }}</p>

            <div class="nd-fields">
              <div class="nd-field nd-step">
                <label for="staff-ten">Tên đăng nhập</label>
                <input ref="oTen" id="staff-ten" v-model="ten" type="text"
                  name="username" autocomplete="username" autocapitalize="none" :spellcheck="false" required />
                <UserRound class="nd-icon-inside" :size="17" aria-hidden="true" />
              </div>

              <div class="nd-field nd-step">
                <label for="staff-mat-khau">Mật khẩu</label>
                <input id="staff-mat-khau" v-model="matKhau"
                  :type="hien ? 'text' : 'password'" name="password" autocomplete="current-password" required />
                <button type="button" class="nd-eye" :aria-label="hien ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
                  :aria-pressed="hien" @click="hien = !hien">
                  <EyeOff v-if="hien" :size="17" /><Eye v-else :size="17" />
                </button>
              </div>
            </div>

            <div class="nd-step nd-actions">
              <button type="submit" class="nd-submit" :disabled="dangXuLy">
                {{ dangXuLy ? 'Đang đăng nhập…' : 'Đăng nhập' }}
              </button>
              <RouterLink class="nd-back" to="/"><ArrowLeft :size="15" aria-hidden="true" /> Về cửa hàng</RouterLink>
            </div>
          </form>

          <div class="nd-welcome">
            <div class="nd-eyebrow">NUTRIDALAT</div>
            <h2>Tinh hoa Đà Lạt<br />trong từng món quà</h2>
            <p>Chào mừng bạn trở lại với không gian làm việc NutriDaLat.</p>
            <div class="nd-welcome-rule"></div>
          </div>
        </div>

        <footer class="nd-bottom">NutriDaLat · Cao nguyên trong từng món quà</footer>
      </section>
      <div class="nd-plane" aria-hidden="true"></div>
    </div>
  </main>
</template>

<style scoped>
#nd-login-app {
  --nd-bg: #0c2118;
  --nd-ink: #f7f8ef;
  --nd-muted: #adbaad;
  color-scheme: dark;
  color: var(--nd-ink);
  font: 14px/1.55 var(--font-chinh);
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

#nd-login-app a:focus-visible,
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

.nd-symbol { --rong-logo: 44px; margin: 11px; }

.nd-brand {
  font: 26px/1.1 var(--font-chinh);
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

.nd-auth h1 {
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

.nd-field > label {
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

#nd-login-app .nd-submit {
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

.nd-welcome h2 {
  font: 38px/1.23 var(--font-chinh);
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

}

.nd-plane::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 95% 0, rgba(209, 173, 64, 0.2), transparent 65%);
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
  .nd-welcome h2 {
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
  .nd-auth h1 {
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

}

.nd-actions { margin-top: 26px; }
#nd-login-app .nd-submit { text-transform: uppercase; }
.nd-back {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  margin-top: 18px;
  color: var(--nd-muted);
  font-size: 12px;
  text-decoration: none;
}
.nd-back:hover { color: var(--nd-ink); }
.nd-field:focus-within { border-color: #eac36c; }
.nd-eye { min-width: 44px; min-height: 44px; padding: 9px 4px; }
.nd-eye:focus-visible { outline-offset: -2px !important; }
.nd-bottom { right: 7.5%; }

@keyframes nd-plane-enter {
  from { clip-path: polygon(100% 0, 100% 0, 100% 100%, 100% 100%); }
  to { clip-path: polygon(52% 0, 100% 0, 100% 100%, 88% 100%); }
}
@keyframes nd-step-enter {
  from { opacity: .72; transform: translateX(-18px); }
  to { opacity: 1; transform: translateX(0); }
}
@keyframes nd-welcome-enter {
  from { opacity: .55; transform: translateX(24px); }
  to { opacity: 1; transform: translateX(0); }
}
@media (prefers-reduced-motion: no-preference) {
  .nd-plane { animation: nd-plane-enter 550ms ease-out both; }
  .nd-step { animation: nd-step-enter 380ms cubic-bezier(.2,.7,.2,1) both; }
  .nd-fields .nd-step { animation-delay: 100ms; }
  .nd-fields .nd-step + .nd-step { animation-delay: 155ms; }
  .nd-actions { animation-delay: 210ms; }
  .nd-welcome { animation: nd-welcome-enter 520ms ease-out both; }
  .nd-field:focus-within, .nd-actions:focus-within { animation: none; }
}
@media (prefers-reduced-motion: reduce) {
  .nd-plane, .nd-step, .nd-welcome { animation: none; transition: none; }
  #nd-login-app .nd-submit { transition: none; }
}
@media (max-width: 560px) {
  .nd-plane { opacity: .4; }
  .nd-field input { min-height: 44px; }
  .nd-login-layout { padding-bottom: 70px; }
}
@media (max-height: 670px) {
  .nd-bottom { position: static; padding: 0 7.5% 17px; }
}
</style>
