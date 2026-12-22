<script setup>
import { computed, ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import {
  MessageSquare,
  Send,
  User,
  Bot,
  RefreshCw,
  Clock,
  Sparkles,
  Headphones,
  CheckCircle2,
  AlertCircle,
} from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'
import { theoDoiHopThuChat, docMocChat, luuMocChat } from '@/services/chatTrucTiep'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const props = defineProps({ dangHien: Boolean })
const emit = defineEmits(['chuaDoc'])
const danhSachPhienChat = ref([])
const mocTin = ref({})
const khoaDoc = 'nutri-chat-noi-bo-' + xacThucStore.nguoiDung?.id
const daDoc = ref(docMocChat(khoaDoc))
const chuaDoc = computed(() => danhSachPhienChat.value.filter(p => (mocTin.value[p] || 0) > (daDoc.value[p] || 0)))
watch(chuaDoc, (danhSach) => emit('chuaDoc', danhSach.length))
let dongKenh
let lanTai = 0
let lanTaiHopThu = 0

function danhDauDaDoc(phien) {
  if (!props.dangHien || document.hidden || phien !== phienDuocChon.value) return
  const moiNhat = Math.max(0, ...danhSachTinNhan.value.filter(t => t.vaiTroNguoiGui === 'KHACH_HANG').map(t => t.id))
  daDoc.value[phien] = Math.max(moiNhat, daDoc.value[phien] || 0)
  luuMocChat(khoaDoc, daDoc.value)
}

function dongBoTinDangMo() {
  if (props.dangHien && !document.hidden && phienDuocChon.value) chonPhien(phienDuocChon.value, false)
}
watch(() => props.dangHien, dongBoTinDangMo)

const phienDuocChon = ref(null)
const danhSachTinNhan = ref([])
const dangTaiPhien = ref(false)
const dangTaiTinNhan = ref(false)
const dangGui = ref(false)
const noiDungTraLoi = ref('')
const thongBaoLoi = ref('')
const thongBaoLoiChat = ref('')
const hopTinNhanRef = ref(null)

async function cuonXuongCuoi() {
  await nextTick()
  if (hopTinNhanRef.value) {
    hopTinNhanRef.value.scrollTop = hopTinNhanRef.value.scrollHeight
  }
}

async function taiDanhSachPhienChat() {
  const lanNay = ++lanTaiHopThu
  dangTaiPhien.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi('/quan-tri/chat/moc-tin-khach')
    if (lanNay !== lanTaiHopThu) return
    danhSachPhienChat.value = (res.duLieu || []).map(muc => muc.phienChatId)
    mocTin.value = Object.fromEntries((res.duLieu || []).map(muc => [muc.phienChatId, muc.tinMoiNhat]))
    dongBoTinDangMo()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách phiên chat'
  } finally {
    dangTaiPhien.value = false
  }
}

async function chonPhien(phienId, bangTay = true) {
  const lanNay = ++lanTai
  if (phienDuocChon.value !== phienId) danhSachTinNhan.value = []
  phienDuocChon.value = phienId
  dangTaiTinNhan.value = bangTay
  thongBaoLoiChat.value = ''
  try {
    const res = await goiApi(`/quan-tri/chat/lich-su?phienChatId=${encodeURIComponent(phienId)}`)
    if (lanNay !== lanTai) return
    danhSachTinNhan.value = res?.duLieu || []
    danhDauDaDoc(phienId)
    await cuonXuongCuoi()
  } catch (err) {
    thongBaoLoiChat.value = err.message || 'Lỗi khi tải lịch sử tin nhắn'
  } finally {
    dangTaiTinNhan.value = false
  }
}

async function guiTraLoi() {
  if (!noiDungTraLoi.value.trim() || !phienDuocChon.value || dangGui.value) return
  dangGui.value = true
  thongBaoLoiChat.value = ''

  const phienDaGui = phienDuocChon.value

  try {
    const res = await goiApi('/quan-tri/chat/tra-loi', {
      method: 'POST',
      body: JSON.stringify({
        phienChatId: phienDaGui,
        noiDung: noiDungTraLoi.value.trim(),
      }),
    })
    if (res?.duLieu && phienDaGui === phienDuocChon.value) {
      noiDungTraLoi.value = ''
      await chonPhien(phienDaGui, false)
    }
  } catch (err) {
    thongBaoLoiChat.value = err.message || 'Lỗi gửi tin nhắn trả lời'
  } finally {
    dangGui.value = false
  }
}

function dinhDangThoiGian(isoString) {
  if (!isoString) return ''
  try {
    const d = new Date(isoString)
    return d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' }) + ' ' + d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit' })
  } catch (e) {
    return isoString
  }
}

onMounted(() => {
  taiDanhSachPhienChat()
  dongKenh = theoDoiHopThuChat(() => xacThucStore.token, taiDanhSachPhienChat)
  document.addEventListener('visibilitychange', dongBoTinDangMo)
})
onBeforeUnmount(() => {
  dongKenh?.()
  document.removeEventListener('visibilitychange', dongBoTinDangMo)
})
</script>

<template>
  <div class="ho-tro-chat-admin">
    <!-- Header -->
    <div class="admin-card p-3 p-md-4 mb-4">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-3">
          <div class="chat-icon-header">
            <Headphones :size="24" />
          </div>
          <div>
            <h5 class="fw-bold mb-1" style="color: var(--ad-primary);">Trung Tâm Chăm Sóc Khách Hàng Trực Tuyến</h5>
            <div class="text-muted small">Quản lý phiên hội thoại thời gian thực, trợ lý ảo AI và tư vấn viên trực tiếp</div>
          </div>
        </div>

        <button
          type="button"
          class="admin-btn admin-btn-secondary"
          :disabled="dangTaiPhien"
          @click="taiDanhSachPhienChat"
          title="Làm mới danh sách phiên"
        >
          <RefreshCw :size="15" :class="{ 'spin-animation': dangTaiPhien }" />
          <span class="d-none d-sm-inline">Làm mới danh sách</span>
        </button>
      </div>
    </div>

    <!-- Error alert -->
    <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-4 border-0 shadow-sm rounded-3">
      <AlertCircle :size="18" class="text-danger flex-shrink-0" />
      <span class="small fw-semibold">{{ thongBaoLoi }}</span>
    </div>

    <div class="row g-3">
      <!-- Cột trái: Danh sách phiên chat -->
      <div class="col-12 col-md-5 col-xl-4">
        <div class="admin-card overflow-hidden khung-cot-chat d-flex flex-column">
          <div class="p-3 border-bottom d-flex align-items-center justify-content-between flex-shrink-0" style="background-color: var(--ad-bg);">
            <div class="d-flex align-items-center gap-2">
              <MessageSquare :size="16" class="text-muted" />
              <span class="fw-bold small" style="color: var(--ad-text-heading);">CUỘC TRÒ CHUYỆN</span>
            </div>
            <span class="admin-badge admin-badge-success">
              {{ danhSachPhienChat.length }} phiên
            </span>
          </div>

          <div class="danh-sach-phien-chat overflow-auto flex-grow-1">
            <button
              v-for="phien in danhSachPhienChat"
              :key="phien"
              type="button"
              class="item-phien-chat w-100 text-start border-0 border-bottom p-3 d-flex align-items-center gap-3 transition-all"
              :class="{ 'item-phien-active': phienDuocChon === phien }"
              @click="chonPhien(phien)"
            >
              <div class="avatar-phien-chat">
                <User :size="16" />
              </div>
              <div class="text-truncate flex-grow-1">
                <div class="fw-bold small" :style="{ color: phienDuocChon === phien ? 'var(--ad-primary)' : 'var(--ad-text-heading)' }">
                  {{ phien }}
                </div>
                <div class="extra-small text-muted mt-0.5">Khách vãng lai quan tâm sản phẩm</div>
              </div>
              <span v-if="chuaDoc.includes(phien)" class="admin-badge admin-badge-warning" role="status">Chưa đọc</span>
              <div v-else-if="phienDuocChon === phien" class="active-dot"></div>
            </button>

            <div v-if="danhSachPhienChat.length === 0 && !dangTaiPhien" class="p-5 text-center text-muted small">
              <MessageSquare :size="32" class="opacity-50 mb-2" />
              <div>Chưa có phiên chat nào từ khách hàng</div>
            </div>
          </div>
        </div>
      </div>

      <!-- Cột phải: Khung hội thoại & Phản hồi -->
      <div class="col-12 col-md-7 col-xl-8">
        <div class="admin-card overflow-hidden khung-cot-chat d-flex flex-column">
          <!-- Đầu hội thoại -->
          <div class="p-3 border-bottom d-flex align-items-center justify-content-between flex-shrink-0" style="background-color: var(--ad-bg);">
            <div class="d-flex align-items-center gap-2" v-if="phienDuocChon">
              <div class="d-flex align-items-center gap-2">
                <span class="status-dot status-dot-success"></span>
                <span class="fw-bold small" style="color: var(--ad-text-heading);">
                  Phiên: {{ phienDuocChon }}
                </span>
              </div>
              <span class="text-muted small">• {{ danhSachTinNhan.length }} tin nhắn</span>
            </div>
            <div v-else class="text-muted small">Chọn một phiên chat bên trái</div>

            <button
              v-if="phienDuocChon"
              type="button"
              class="admin-btn admin-btn-secondary btn-sm p-1.5"
              :disabled="dangTaiTinNhan"
              @click="chonPhien(phienDuocChon)"
              title="Tải lại nội dung trò chuyện"
            >
              <RefreshCw :size="14" :class="{ 'spin-animation': dangTaiTinNhan }" />
            </button>
          </div>

          <!-- Lỗi tin nhắn nếu có -->
          <div v-if="thongBaoLoiChat" class="alert alert-warning py-2 px-3 m-3 mb-0 small rounded-3 flex-shrink-0">
            {{ thongBaoLoiChat }}
          </div>

          <!-- Nội dung tin nhắn -->
          <div ref="hopTinNhanRef" class="khung-tin-nhan p-3 p-md-4 flex-grow-1">
            <div v-if="!phienDuocChon" class="h-100 d-flex flex-column align-items-center justify-content-center text-muted py-5">
              <MessageSquare :size="48" class="text-muted opacity-40 mb-3" />
              <div class="fw-semibold">Chọn một phiên chat bên trái</div>
              <div class="extra-small text-muted mt-1">Toàn bộ lịch sử trò chuyện và tư vấn sẽ hiển thị tại đây</div>
            </div>

            <div v-else class="d-flex flex-column gap-3">
              <div
                v-for="tin in danhSachTinNhan"
                :key="tin.id"
                class="dong-tin-nhan"
                :class="{
                  'dong-khach': tin.vaiTroNguoiGui === 'KHACH_HANG',
                  'dong-troly': tin.vaiTroNguoiGui === 'TRO_LY_AO',
                  'dong-nhanvien': tin.vaiTroNguoiGui === 'NHAN_VIEN' || tin.vaiTroNguoiGui === 'ADMIN',
                }"
              >
                <!-- Tiêu đề người gửi -->
                <div class="d-flex align-items-center gap-1.5 mb-1 extra-small text-muted">
                  <span
                    class="sender-badge"
                    :class="{
                      'sender-khach': tin.vaiTroNguoiGui === 'KHACH_HANG',
                      'sender-troly': tin.vaiTroNguoiGui === 'TRO_LY_AO',
                      'sender-nhanvien': tin.vaiTroNguoiGui === 'NHAN_VIEN' || tin.vaiTroNguoiGui === 'ADMIN',
                    }"
                  >
                    <User v-if="tin.vaiTroNguoiGui === 'KHACH_HANG'" :size="11" />
                    <Sparkles v-else-if="tin.vaiTroNguoiGui === 'TRO_LY_AO'" :size="11" />
                    <Headphones v-else :size="11" />
                    <span>{{ tin.vaiTroNguoiGui === 'KHACH_HANG' ? 'Khách hàng' : tin.vaiTroNguoiGui === 'TRO_LY_AO' ? 'Trợ lý AI' : 'Tư vấn viên (' + tin.tenNguoiGui + ')' }}</span>
                  </span>
                  <span>{{ dinhDangThoiGian(tin.createdAt) }}</span>
                </div>

                <!-- Khối nội dung bong bóng chat -->
                <div class="bong-bong-chat">
                  {{ tin.noiDung }}
                </div>
              </div>
            </div>
          </div>

          <!-- Ô nhập tin nhắn phản hồi của nhân viên -->
          <div class="p-3 border-top bg-white flex-shrink-0" v-if="phienDuocChon">
            <div class="d-flex align-items-center gap-2">
              <input
                v-model="noiDungTraLoi"
                type="text"
                class="admin-input flex-grow-1"
                placeholder="Nhập câu trả lời tư vấn cho khách hàng..."
                :disabled="dangGui"
                @keyup.enter="guiTraLoi"
              />
              <button
                type="button"
                class="admin-btn admin-btn-primary px-3 py-2 flex-shrink-0"
                :disabled="!noiDungTraLoi.trim() || dangGui"
                @click="guiTraLoi"
              >
                <span v-if="dangGui" class="spinner-border spinner-border-sm me-1"></span>
                <Send v-else :size="15" />
                <span class="d-none d-sm-inline">Gửi</span>
              </button>
            </div>
            <div class="extra-small text-muted mt-1.5">
              Tin nhắn sẽ được đẩy trực tiếp đến cửa sổ chat của khách hàng trên website.
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-icon-header {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background-color: var(--ad-primary-subtle);
  color: var(--ad-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.khung-cot-chat {
  height: clamp(460px, calc(100vh - 280px), 640px);
}

.danh-sach-phien-chat {
  min-height: 0;
  overflow-y: auto;
}

.item-phien-chat {
  background-color: var(--ad-surface);
  cursor: pointer;
}

.item-phien-chat:hover {
  background-color: var(--ad-bg);
}

.item-phien-active {
  background-color: var(--ad-primary-subtle) !important;
  border-left: 3px solid var(--ad-primary) !important;
}

.avatar-phien-chat {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: var(--ad-bg);
  color: var(--ad-text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid var(--ad-border);
}

.active-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: var(--ad-primary);
  flex-shrink: 0;
}

.khung-tin-nhan {
  background-color: var(--ad-bg);
  min-height: 0;
  overflow-y: auto;
}

.dong-tin-nhan {
  display: flex;
  flex-direction: column;
  max-width: 78%;
}

.dong-khach {
  align-self: flex-start;
}

.dong-troly {
  align-self: flex-start;
}

.dong-nhanvien {
  align-self: flex-end;
  align-items: flex-end;
}

.sender-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 7px;
  border-radius: 4px;
  font-weight: 600;
  font-size: 0.7rem;
}

.sender-khach {
  background-color: #e2e8f0;
  color: #334155;
}

.sender-troly {
  background-color: #d1fae5;
  color: #065f46;
}

.sender-nhanvien {
  background-color: var(--ad-primary-subtle);
  color: var(--ad-primary);
}

.bong-bong-chat {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 0.88rem;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}

.dong-khach .bong-bong-chat {
  background-color: var(--ad-surface);
  color: var(--ad-text-heading);
  border: 1px solid var(--ad-border);
  border-top-left-radius: 2px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.dong-troly .bong-bong-chat {
  background-color: #ecfdf5;
  color: #064e3b;
  border: 1px solid #a7f3d0;
  border-top-left-radius: 2px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.dong-nhanvien .bong-bong-chat {
  background-color: var(--ad-primary);
  color: #ffffff;
  border-top-right-radius: 2px;
  box-shadow: 0 2px 5px rgba(21, 38, 29, 0.15);
}

.extra-small {
  font-size: 0.72rem;
}

.spin-animation {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  100% {
    transform: rotate(360deg);
  }
}
</style>
