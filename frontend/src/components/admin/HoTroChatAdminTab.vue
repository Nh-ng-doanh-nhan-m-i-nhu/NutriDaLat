<script setup>
import { ref, onMounted, nextTick } from 'vue'
import {
  MessageSquare,
  Send,
  User,
  Bot,
  RefreshCw,
  Clock,
  Sparkles,
  Headphones,
} from 'lucide-vue-next'
import { goiApi } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'

const xacThucStore = useXacThucStore()

const danhSachPhienChat = ref([])
const phienDuocChon = ref(null)
const danhSachTinNhan = ref([])
const dangTaiPhien = ref(false)
const dangTaiTinNhan = ref(false)
const dangGui = ref(false)
const noiDungTraLoi = ref('')
const thongBaoLoi = ref('')
const hopTinNhanRef = ref(null)

async function cuonXuongCuoi() {
  await nextTick()
  if (hopTinNhanRef.value) {
    hopTinNhanRef.value.scrollTop = hopTinNhanRef.value.scrollHeight
  }
}

async function taiDanhSachPhienChat() {
  dangTaiPhien.value = true
  thongBaoLoi.value = ''
  try {
    const res = await goiApi('/quan-tri/chat/phien-chat')
    danhSachPhienChat.value = res?.duLieu || []
    if (danhSachPhienChat.value.length > 0 && !phienDuocChon.value) {
      chonPhien(danhSachPhienChat.value[0])
    }
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách phiên chat'
  } finally {
    dangTaiPhien.value = false
  }
}

async function chonPhien(phienId) {
  phienDuocChon.value = phienId
  dangTaiTinNhan.value = true
  try {
    const res = await goiApi(`/cong-khai/chat/lich-su?phienChatId=${phienId}`)
    danhSachTinNhan.value = res?.duLieu || []
    cuonXuongCuoi()
  } catch (err) {
    alert(err.message || 'Lỗi khi tải lịch sử tin nhắn')
  } finally {
    dangTaiTinNhan.value = false
  }
}

async function guiTraLoi() {
  if (!noiDungTraLoi.value.trim() || !phienDuocChon.value || dangGui.value) return
  dangGui.value = true

  const tenNhanVien = xacThucStore.nguoiDung?.hoTen || 'Tư vấn viên NutriDaLat'

  try {
    const res = await goiApi('/quan-tri/chat/tra-loi', {
      method: 'POST',
      body: JSON.stringify({
        phienChatId: phienDuocChon.value,
        tenNhanVien: tenNhanVien,
        noiDung: noiDungTraLoi.value.trim(),
      }),
    })
    if (res?.duLieu) {
      danhSachTinNhan.value.push(res.duLieu)
      noiDungTraLoi.value = ''
      cuonXuongCuoi()
    }
  } catch (err) {
    alert(err.message || 'Lỗi gửi tin nhắn trả lời')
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
})
</script>

<template>
  <div class="ho-tro-chat-admin">
    <!-- Header -->
    <div class="card border-0 shadow-sm p-3 mb-4 rounded-3 bg-white">
      <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div class="d-flex align-items-center gap-2">
          <Headphones :size="22" class="text-success" />
          <div>
            <h5 class="fw-bold mb-0 text-success">Trung Tâm Chăm Sóc Khách Hàng Trực Tuyến</h5>
            <small class="text-muted">Theo dõi phiên chat, trợ lý ảo tự động và nhân viên phản hồi trực tiếp</small>
          </div>
        </div>

        <button
          type="button"
          class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1"
          :disabled="dangTaiPhien"
          @click="taiDanhSachPhienChat"
        >
          <RefreshCw :size="15" :class="{ 'spin-animation': dangTaiPhien }" />
          <span>Làm mới danh sách</span>
        </button>
      </div>
    </div>

    <!-- Error alert -->
    <div v-if="thongBaoLoi" class="alert alert-danger mb-3">
      {{ thongBaoLoi }}
    </div>

    <div class="row g-3">
      <!-- Cột trái: Danh sách phiên chat -->
      <div class="col-12 col-md-4 col-xl-3">
        <div class="card border-0 shadow-sm rounded-3 bg-white h-100 overflow-hidden">
          <div class="p-3 border-bottom bg-light d-flex align-items-center justify-content-between">
            <span class="fw-bold small text-muted">DANH SÁCH CUỘC TRÒ CHUYỆN</span>
            <span class="badge bg-success">{{ danhSachPhienChat.length }}</span>
          </div>

          <div class="danh-sach-phien-chat list-group list-group-flush overflow-auto">
            <button
              v-for="phien in danhSachPhienChat"
              :key="phien"
              type="button"
              class="list-group-item list-group-item-action p-3 d-flex align-items-center gap-2 border-0 border-bottom"
              :class="{ 'active-session': phienDuocChon === phien }"
              @click="chonPhien(phien)"
            >
              <div class="avatar-phien rounded-circle d-flex align-items-center justify-content-center">
                <User :size="16" />
              </div>
              <div class="text-truncate flex-grow-1 text-start">
                <div class="fw-bold text-dark font-monospace small">{{ phien }}</div>
                <div class="extra-small text-muted">Khách vãng lai tư vấn</div>
              </div>
            </button>

            <div v-if="danhSachPhienChat.length === 0 && !dangTaiPhien" class="p-4 text-center text-muted small">
              Chưa có phiên chat nào từ khách hàng
            </div>
          </div>
        </div>
      </div>

      <!-- Cột phải: Khung hội thoại & Phản hồi -->
      <div class="col-12 col-md-8 col-xl-9">
        <div class="card border-0 shadow-sm rounded-3 bg-white h-100 d-flex flex-column" style="min-height: 540px;">
          <!-- Đầu hội thoại -->
          <div class="p-3 border-bottom bg-light d-flex align-items-center justify-content-between">
            <div class="d-flex align-items-center gap-2" v-if="phienDuocChon">
              <span class="badge bg-primary-subtle text-primary font-monospace fs-6 px-2 py-1">
                {{ phienDuocChon }}
              </span>
              <span class="small text-muted">Tổng số tin nhắn: {{ danhSachTinNhan.length }}</span>
            </div>
            <div v-else class="text-muted small">Chọn một phiên chat bên trái</div>

            <button
              v-if="phienDuocChon"
              type="button"
              class="btn btn-sm btn-outline-secondary"
              :disabled="dangTaiTinNhan"
              @click="chonPhien(phienDuocChon)"
            >
              <RefreshCw :size="14" :class="{ 'spin-animation': dangTaiTinNhan }" />
            </button>
          </div>

          <!-- Nội dung tin nhắn -->
          <div ref="hopTinNhanRef" class="khung-tin-nhan p-3 flex-grow-1 overflow-auto bg-light">
            <div v-if="!phienDuocChon" class="h-100 d-flex flex-column align-items-center justify-content-center text-muted">
              <MessageSquare :size="48" class="text-muted mb-2 opacity-50" />
              <p>Chọn phiên chat để xem toàn bộ nội dung trao đổi</p>
            </div>

            <div v-else>
              <div
                v-for="tin in danhSachTinNhan"
                :key="tin.id"
                class="tin-nhan-dong mb-3"
                :class="{
                  'tin-nhan-khach': tin.vaiTroNguoiGui === 'KHACH_HANG',
                  'tin-nhan-troly': tin.vaiTroNguoiGui === 'TRO_LY_AO',
                  'tin-nhan-nhanvien': tin.vaiTroNguoiGui === 'NHAN_VIEN' || tin.vaiTroNguoiGui === 'ADMIN',
                }"
              >
                <!-- Tiêu đề người gửi -->
                <div class="d-flex align-items-center gap-1 mb-1 small text-muted">
                  <span
                    class="badge"
                    :class="{
                      'bg-secondary': tin.vaiTroNguoiGui === 'KHACH_HANG',
                      'bg-success-subtle text-success': tin.vaiTroNguoiGui === 'TRO_LY_AO',
                      'bg-primary text-white': tin.vaiTroNguoiGui === 'NHAN_VIEN' || tin.vaiTroNguoiGui === 'ADMIN',
                    }"
                  >
                    {{ tin.vaiTroNguoiGui === 'KHACH_HANG' ? 'Khách hàng' : tin.vaiTroNguoiGui === 'TRO_LY_AO' ? 'Trợ lý ảo' : 'Tư vấn viên (' + tin.tenNguoiGui + ')' }}
                  </span>
                  <span class="extra-small">{{ dinhDangThoiGian(tin.createdAt) }}</span>
                </div>

                <!-- Khối nội dung -->
                <div class="noi-dung-hop shadow-sm">
                  {{ tin.noiDung }}
                </div>
              </div>
            </div>
          </div>

          <!-- Ô nhập tin nhắn phản hồi của nhân viên -->
          <div class="p-3 border-top bg-white" v-if="phienDuocChon">
            <div class="input-group">
              <input
                v-model="noiDungTraLoi"
                type="text"
                class="form-control"
                placeholder="Nhập câu trả lời tư vấn cho khách hàng..."
                :disabled="dangGui"
                @keyup.enter="guiTraLoi"
              />
              <button
                type="button"
                class="btn btn-success d-inline-flex align-items-center gap-1 px-4"
                :disabled="!noiDungTraLoi.trim() || dangGui"
                @click="guiTraLoi"
              >
                <Send :size="16" />
                <span>Trả lời</span>
              </button>
            </div>
            <div class="extra-small text-muted mt-1">
              Phản hồi sẽ được gửi ngay đến khách hàng trong khung chat trực tuyến.
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.danh-sach-phien-chat {
  max-height: 480px;
}

.avatar-phien {
  width: 34px;
  height: 34px;
  background-color: #e9ecef;
  color: #495057;
  flex-shrink: 0;
}

.active-session {
  background-color: #e8f5e9 !important;
  border-left: 3px solid #244f38 !important;
}

.khung-tin-nhan {
  max-height: 400px;
  min-height: 360px;
  background-color: #f8f9fa;
}

.tin-nhan-dong {
  display: flex;
  flex-direction: column;
  max-width: 80%;
}

.tin-nhan-khach {
  align-self: flex-start;
}

.tin-nhan-troly {
  align-self: flex-start;
}

.tin-nhan-nhanvien {
  align-self: flex-end;
  align-items: flex-end;
}

.noi-dung-hop {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 0.9rem;
  line-height: 1.45;
  white-space: pre-wrap;
}

.tin-nhan-khach .noi-dung-hop {
  background-color: #ffffff;
  color: #212529;
  border-left: 3px solid #6c757d;
}

.tin-nhan-troly .noi-dung-hop {
  background-color: #ffffff;
  color: #193b29;
  border-left: 3px solid #2ecc71;
}

.tin-nhan-nhanvien .noi-dung-hop {
  background: linear-gradient(135deg, #244f38, #193b29);
  color: #ffffff;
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
