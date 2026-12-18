<script setup>
import { computed, ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { MessageSquare, X, Send, Bot, User, Sparkles, HelpCircle } from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'
import { docMocChat, luuMocChat } from '@/services/chatTrucTiep'

const dangMo = ref(false)
const dangGui = ref(false)
const tinNhanNhap = ref('')
const danhSachTinNhan = ref([])
const khungTinNhanRef = ref(null)

const khoaDoc = 'nutri-chat-khach-da-doc'
const daDoc = ref(docMocChat(khoaDoc))
let kenh
let lanTai = 0
const chuaDoc = computed(() => danhSachTinNhan.value.filter(tin =>
  tin.vaiTroNguoiGui === 'TU_VAN_VIEN' && tin.id > (daDoc.value[tin.phienChatId] || 0)).length)

function danhDauDaDoc() {
  if (!dangMo.value || document.hidden) return
  for (const tin of danhSachTinNhan.value) {
    if (tin.vaiTroNguoiGui === 'TU_VAN_VIEN') {
      daDoc.value[tin.phienChatId] = Math.max(daDoc.value[tin.phienChatId] || 0, tin.id)
    }
  }
  luuMocChat(khoaDoc, daDoc.value)
}

function moKenh() {
  kenh?.close()
  const base = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/+$/, '')
  kenh = new EventSource(base + '/cong-khai/chat/truc-tiep', { withCredentials: true })
  kenh.addEventListener('san-sang', taiLichSuChat)
  kenh.addEventListener('co-tin-moi', taiLichSuChat)
}

const cauHoiGoiY = [
  '☕ Tư vấn cà phê Cầu Đất',
  '🍵 Bột Matcha & Trà Atiso',
  '🍑 Hồng treo gió & Mứt sấy',
  '🌰 Hạt Macca & Hạt dẻ',
  '🚚 Thời gian & Phí giao hàng',
  '🎟️ Đang có mã giảm giá nào?',
]

async function cuonXuongCuoi() {
  await nextTick()
  if (khungTinNhanRef.value) {
    khungTinNhanRef.value.scrollTop = khungTinNhanRef.value.scrollHeight
  }
}

async function taiLichSuChat() {
  const lanNay = ++lanTai
  try {
    const res = await goiApi('/cong-khai/chat/lich-su')
    if (lanNay === lanTai && Array.isArray(res?.duLieu)) {
      danhSachTinNhan.value = res.duLieu
      danhDauDaDoc()
      if (dangMo.value) cuonXuongCuoi()
    }
  } catch (e) {
    console.error('Không thể tải lịch sử chat', e)
  }
}

async function guiTinNhan(noiDungTuyChon = null) {
  const noiDung = (noiDungTuyChon || tinNhanNhap.value).trim()
  if (!noiDung || dangGui.value) return

  tinNhanNhap.value = ''
  dangGui.value = true

  try {
    const res = await goiApi('/cong-khai/chat/gui-tin-nhan', {
      method: 'POST',
      body: JSON.stringify({
        tenNguoiGui: 'Khách hàng',
        noiDung: noiDung,
      }),
    })
    if (Array.isArray(res?.duLieu)) {
      ++lanTai
      danhSachTinNhan.value = res.duLieu
      danhDauDaDoc()
      moKenh()
    }
  } catch (err) {
    danhSachTinNhan.value.push({
      id: Date.now() + 1,
      tenNguoiGui: 'Hệ thống',
      vaiTroNguoiGui: 'TRO_LY_AO',
      noiDung: 'Xin lỗi, kết nối tới tư vấn viên bị gián đoạn. Bạn vui lòng thử lại sau ít giây nhé!',
      createdAt: new Date().toISOString(),
    })
  } finally {
    dangGui.value = false
    cuonXuongCuoi()
  }
}

function chonGoiY(cauHoi) {
  guiTinNhan(cauHoi)
}

function batTatChat() {
  dangMo.value = !dangMo.value
  if (dangMo.value) {
    danhDauDaDoc()
    taiLichSuChat()
    cuonXuongCuoi()
  }
}

function dinhDangGio(isoString) {
  if (!isoString) return ''
  try {
    const d = new Date(isoString)
    return d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
  } catch (e) {
    return ''
  }
}

onMounted(() => {
  moKenh()
  document.addEventListener('visibilitychange', danhDauDaDoc)
})
onBeforeUnmount(() => {
  ++lanTai
  kenh?.close()
  document.removeEventListener('visibilitychange', danhDauDaDoc)
})
</script>

<template>
  <div class="ho-tro-chat-wrapper">
    <!-- Nút Chat nổi -->
    <button
      v-if="!dangMo"
      type="button"
      class="nut-bong-chat d-flex align-items-center gap-2"
      @click="batTatChat"
      :aria-label="chuaDoc ? 'Tư vấn, có tin chưa đọc' : 'Tư vấn'"
    >
      <div class="bieu-tuong-chat position-relative">
        <MessageSquare :size="24" />
        <span v-if="chuaDoc" class="position-absolute top-0 start-100 translate-middle badge rounded-pill text-bg-danger" role="status">{{ chuaDoc }}</span>
      </div>
      <span class="chu-goi-y d-none d-sm-inline">Tư vấn</span>
    </button>

    <!-- Hộp Chat mở rộng -->
    <div v-else class="hop-chat-box shadow-lg animate__animated animate__fadeInUp">
      <!-- Đầu hộp chat -->
      <div class="dau-hop-chat d-flex align-items-center justify-content-between p-3 text-white">
        <div class="d-flex align-items-center gap-2">
          <div class="avatar-bot bg-white text-success rounded-circle p-2 d-flex align-items-center justify-content-center shadow-sm">
            <Bot :size="20" class="text-success" />
          </div>
          <div>
            <div class="fw-bold small d-flex align-items-center gap-1">
              Trợ lý NutriDaLat
              <span class="badge bg-light text-success badge-cham">Online</span>
            </div>
            <div class="text-white-50 extra-small">Tư vấn đặc sản Đà Lạt 24/7</div>
          </div>
        </div>
        <button type="button" class="btn btn-sm btn-link text-white p-1 text-decoration-none" aria-label="Đóng tư vấn" @click="dangMo = false">
          <X :size="20" />
        </button>
      </div>

      <!-- Thân tin nhắn -->
      <div ref="khungTinNhanRef" class="than-hop-chat p-3">
        <!-- Lời chào đầu tiên -->
        <div class="tin-nhan tin-nhan-bot mb-3">
          <div class="noi-dung-tin-nhan">
            <p class="mb-1"><strong>Chào bạn! 🌿</strong></p>
            <p class="mb-0">
              Tôi là Trợ lý Đặc sản NutriDaLat. Tôi có thể giải đáp thông tin về Cà phê Cầu Đất, Trà Ô long, Bột Matcha, Hồng treo gió hay chính sách giao hàng và khuyến mãi. Bạn cần hỗ trợ gì ạ?
            </p>
          </div>
          <span class="thoi-gian">Hôm nay</span>
        </div>

        <!-- Danh sách tin nhắn trao đổi -->
        <div
          v-for="tin in danhSachTinNhan"
          :key="tin.id"
          class="tin-nhan mb-3"
          :class="tin.vaiTroNguoiGui === 'KHACH_HANG' ? 'tin-nhan-khach' : 'tin-nhan-bot'"
        >
          <div class="nhan-nguoi-gui small text-muted mb-1" v-if="tin.vaiTroNguoiGui !== 'KHACH_HANG'">
            <span v-if="tin.vaiTroNguoiGui === 'NHAN_VIEN' || tin.vaiTroNguoiGui === 'ADMIN'" class="badge bg-primary text-white me-1">CSKH NutriDaLat</span>
            <span v-else class="badge bg-success-subtle text-success me-1">Trợ lý ảo</span>
            {{ tin.tenNguoiGui }}
          </div>
          <div class="noi-dung-tin-nhan">
            {{ tin.noiDung }}
          </div>
          <span class="thoi-gian">{{ dinhDangGio(tin.createdAt) }}</span>
        </div>

        <!-- Đang gõ -->
        <div v-if="dangGui" class="tin-nhan tin-nhan-bot mb-2">
          <div class="noi-dung-tin-nhan dang-go">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>

      <!-- Thanh gợi ý câu hỏi nhanh -->
      <div class="danh-sach-goi-y px-3 py-2 border-top bg-light">
        <div class="small text-muted mb-1 d-flex align-items-center gap-1">
          <Sparkles :size="13" class="text-warning" />
          <span>Hỏi nhanh:</span>
        </div>
        <div class="d-flex gap-1 flex-wrap noi-goi-y">
          <button
            v-for="ch in cauHoiGoiY"
            :key="ch"
            type="button"
            class="badge nut-chip border-0 text-start"
            :disabled="dangGui"
            @click="chonGoiY(ch)"
          >
            {{ ch }}
          </button>
        </div>
      </div>

      <!-- Chân nhập tin nhắn -->
      <div class="chan-hop-chat p-2 border-top bg-white d-flex align-items-center gap-2">
        <input
          v-model="tinNhanNhap"
          type="text"
          class="form-control form-control-sm border-0 bg-light rounded-pill px-3"
          placeholder="Nhập câu hỏi của bạn..."
          :disabled="dangGui"
          @keyup.enter="guiTinNhan()"
        />
        <button
          type="button"
          aria-label="Gửi tin nhắn" class="btn btn-sm btn-success rounded-circle nut-gui-tin d-flex align-items-center justify-content-center shadow-sm"
          :disabled="!tinNhanNhap.trim() || dangGui"
          @click="guiTinNhan()"
        >
          <Send :size="15" />
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ho-tro-chat-wrapper {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 1050;
  font-family: inherit;
}

.nut-bong-chat {
  background: linear-gradient(135deg, #244f38, #193b29);
  color: #fff;
  border: none;
  padding: 12px 20px;
  border-radius: 50px;
  box-shadow: 0 8px 24px rgba(25, 59, 41, 0.35);
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.nut-bong-chat:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 12px 28px rgba(25, 59, 41, 0.45);
}

.cham-xanh {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 10px;
  height: 10px;
  background-color: #2ecc71;
  border: 2px solid #fff;
  border-radius: 50%;
}

.hop-chat-box {
  width: 360px;
  max-width: calc(100vw - 32px);
  height: 520px;
  background-color: #ffffff;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.dau-hop-chat {
  background: linear-gradient(135deg, #244f38, #193b29);
}

.badge-cham {
  font-size: 0.65rem;
  padding: 2px 6px;
  border-radius: 10px;
}

.extra-small {
  font-size: 0.75rem;
}

.than-hop-chat {
  flex: 1;
  overflow-y: auto;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
}

.tin-nhan {
  display: flex;
  flex-direction: column;
  max-width: 82%;
}

.tin-nhan-bot {
  align-self: flex-start;
}

.tin-nhan-khach {
  align-self: flex-end;
}

.noi-dung-tin-nhan {
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 0.88rem;
  line-height: 1.45;
  white-space: pre-wrap;
  word-break: break-word;
}

.tin-nhan-bot .noi-dung-tin-nhan {
  background-color: #ffffff;
  color: #212529;
  border-bottom-left-radius: 2px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.tin-nhan-khach .noi-dung-tin-nhan {
  background: linear-gradient(135deg, #244f38, #2e6648);
  color: #ffffff;
  border-bottom-right-radius: 2px;
}

.thoi-gian {
  font-size: 0.68rem;
  color: #8c98a4;
  margin-top: 2px;
  padding: 0 4px;
}

.tin-nhan-khach .thoi-gian {
  text-align: right;
}

.danh-sach-goi-y {
  max-height: 110px;
  overflow-y: auto;
}

.nut-chip {
  background-color: #e8f5e9;
  color: #1b5e20;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.73rem;
  cursor: pointer;
  transition: all 0.15s ease;
}

.nut-chip:hover {
  background-color: #c8e6c9;
  transform: translateY(-1px);
}

.nut-gui-tin {
  width: 34px;
  height: 34px;
  background-color: #244f38;
  border: none;
  flex-shrink: 0;
}

.nut-gui-tin:hover {
  background-color: #193b29;
}

.dang-go {
  display: flex;
  gap: 4px;
  padding: 10px 14px;
  background-color: #fff;
}

.dang-go span {
  width: 6px;
  height: 6px;
  background-color: #244f38;
  border-radius: 50%;
  animation: typing 1s infinite alternate;
}

.dang-go span:nth-child(2) {
  animation-delay: 0.2s;
}

.dang-go span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  from {
    opacity: 0.3;
    transform: translateY(0);
  }
  to {
    opacity: 1;
    transform: translateY(-4px);
  }
}
</style>
