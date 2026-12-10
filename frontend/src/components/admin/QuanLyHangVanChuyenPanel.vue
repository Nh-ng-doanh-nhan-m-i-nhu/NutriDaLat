<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CheckCircle2, AlertCircle, RefreshCw, Save, Send, ShieldCheck, Truck } from 'lucide-vue-next'
import { dinhDangTienVnd, goiApi } from '@/services/apiClient'
import { useXacThucStore } from '@/stores/xacThuc'
import { layDanhSachDichVuHang, layTenDichVuTheoMa } from '@/utils/hangVanChuyen'

const props = defineProps({
  cacTinh: {
    type: Array,
    default: () => [],
  },
})

const xacThuc = useXacThucStore()
const coQuyenCapNhat = computed(() => xacThuc.coQuyen('DON_HANG_CAP_NHAT_TRANG_THAI'))

const danhSachHang = ref([])
const banNhapTheoHang = reactive({})
const dangTaiHang = ref(true)
const hangDangLuu = ref('')
const loiHang = ref('')
const thongBaoHang = ref('')

// Kiểm thử báo giá đa hãng (không tạo đơn thật)
const tinhThuId = ref('')
const xaThuId = ref('')
const cacXaThu = ref([])
const dangTaiXaThu = ref(false)
const diaChiThu = ref('12 Lê Đại Hành')
const phuongThucThu = ref('COD')
const dangBaoGiaThu = ref(false)
const ketQuaBaoGiaThu = ref(null)
const loiBaoGiaThu = ref('')

function dongBoBanNhap(ds) {
  for (const h of ds) {
    banNhapTheoHang[h.maHang] = {
      dangHoatDong: Boolean(h.dangBat),
      macDinh: Boolean(h.macDinh),
      maDichVuMacDinh: h.maDichVuMacDinh || layDanhSachDichVuHang(h.maHang)[0]?.ma || '',
      thuTuUuTien: Number(h.thuTu ?? 0),
      ghiChu: h.ghiChuCauHinh || '',
    }
  }
}

async function taiDanhSachHang() {
  dangTaiHang.value = true
  loiHang.value = ''
  try {
    const res = await goiApi('/quan-tri/van-chuyen/hang')
    const ds = res?.duLieu || []
    dongBoBanNhap(ds)
    danhSachHang.value = ds
  } catch (err) {
    loiHang.value = err.message || 'Không thể tải danh sách hãng vận chuyển.'
  } finally {
    dangTaiHang.value = false
  }
}

async function luuCauHinhHang(hang) {
  const form = banNhapTheoHang[hang.maHang]
  if (!form) return
  hangDangLuu.value = hang.maHang
  loiHang.value = ''
  thongBaoHang.value = ''
  try {
    const tenDichVu = layTenDichVuTheoMa(hang.maHang, form.maDichVuMacDinh, hang.tenDichVuMacDinh)
    await goiApi(`/quan-tri/van-chuyen/hang/${hang.maHang}`, {
      method: 'PUT',
      body: JSON.stringify({
        dangHoatDong: Boolean(form.dangHoatDong),
        macDinh: Boolean(form.dangHoatDong && form.macDinh),
        maDichVuMacDinh: form.maDichVuMacDinh,
        tenDichVuMacDinh: tenDichVu,
        thuTuUuTien: Number(form.thuTuUuTien ?? 0),
        ghiChu: form.ghiChu?.trim() || '',
      }),
    })
    await taiDanhSachHang()
    thongBaoHang.value = `Đã cập nhật cấu hình hãng ${hang.tenHang}.`
  } catch (err) {
    loiHang.value = err.message || `Không thể cập nhật hãng ${hang.maHang}.`
  } finally {
    hangDangLuu.value = ''
  }
}

watch(tinhThuId, async (id) => {
  xaThuId.value = ''
  cacXaThu.value = []
  ketQuaBaoGiaThu.value = null
  loiBaoGiaThu.value = ''
  if (!id) return
  dangTaiXaThu.value = true
  try {
    const res = await goiApi(`/cong-khai/van-chuyen/phuong-xa?tinhThanhId=${id}`)
    cacXaThu.value = res?.duLieu || []
    if (cacXaThu.value.length > 0) {
      xaThuId.value = cacXaThu.value[0].id
    }
  } catch (err) {
    loiBaoGiaThu.value = err.message || 'Không tải được phường/xã để thử báo giá.'
  } finally {
    dangTaiXaThu.value = false
  }
})

async function chayBaoGiaThu() {
  if (!tinhThuId.value || !xaThuId.value) return
  dangBaoGiaThu.value = true
  loiBaoGiaThu.value = ''
  ketQuaBaoGiaThu.value = null
  try {
    const res = await goiApi('/cong-khai/van-chuyen/bao-gia', {
      method: 'POST',
      body: JSON.stringify({
        tinhThanhId: Number(tinhThuId.value),
        phuongXaId: Number(xaThuId.value),
        diaChiChiTiet: diaChiThu.value.trim() || '12 Lê Đại Hành',
        phuongThucThanhToan: phuongThucThu.value,
      }),
    })
    ketQuaBaoGiaThu.value = res?.duLieu || null
  } catch (err) {
    loiBaoGiaThu.value = err.message || 'Không thể chạy báo giá thử đa hãng.'
  } finally {
    dangBaoGiaThu.value = false
  }
}

onMounted(() => {
  taiDanhSachHang()
})
</script>

<template>
  <section class="khung-hang-van-chuyen mb-4" aria-labelledby="tieu-de-hang-van-chuyen">
    <div class="admin-card p-4 mb-3">
      <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <div class="d-flex align-items-center gap-2">
          <span class="icon-hang-vc" aria-hidden="true"><Truck :size="19" /></span>
          <div>
            <h2 id="tieu-de-hang-van-chuyen" class="h6 fw-semibold mb-0 text-heading">
              Cấu hình hãng vận chuyển đa kênh
            </h2>
            <p class="small text-muted mb-0">
              Bật/tắt hãng, chọn gói dịch vụ mặc định và thứ tự ưu tiên hiển thị tại thanh toán.
            </p>
          </div>
        </div>
        <button
          type="button"
          class="admin-btn admin-btn-secondary admin-btn-sm"
          :disabled="dangTaiHang"
          @click="taiDanhSachHang"
        >
          <RefreshCw :size="14" :class="{ 'spin-anim': dangTaiHang }" />
          <span>Làm mới</span>
        </button>
      </div>

      <div v-if="thongBaoHang" class="admin-notice d-flex align-items-center gap-2 mb-3" role="status">
        <CheckCircle2 :size="16" class="flex-shrink-0" />
        <span>{{ thongBaoHang }}</span>
      </div>
      <div v-if="loiHang" class="admin-notice admin-notice-error d-flex align-items-center gap-2 mb-3" role="alert">
        <AlertCircle :size="16" class="flex-shrink-0" />
        <span>{{ loiHang }}</span>
      </div>

      <div v-if="dangTaiHang" class="text-muted small py-3">Đang tải danh sách hãng vận chuyển…</div>
      <div v-else class="danh-sach-the-hang">
        <article
          v-for="hang in danhSachHang"
          :key="hang.maHang"
          class="the-hang-van-chuyen"
          :class="{ 'hang-dang-bat': banNhapTheoHang[hang.maHang]?.dangHoatDong }"
        >
          <div class="dau-the-hang">
            <div>
              <div class="d-flex flex-wrap align-items-center gap-2">
                <strong class="text-heading">{{ hang.tenHang }}</strong>
                <span class="admin-badge admin-badge-neutral">{{ hang.maHang }}</span>
                <span v-if="hang.macDinh" class="admin-badge admin-badge-success">Mặc định</span>
                <span
                  class="admin-badge"
                  :class="hang.cheDoSandbox ? 'admin-badge-warning' : 'admin-badge-info'"
                >
                  {{ hang.maHang === 'NOI_BO' ? 'Nội bộ' : hang.cheDoSandbox ? 'Sandbox' : 'Production' }}
                </span>
              </div>
              <small class="text-muted d-block mt-1">
                <span v-if="!hang.daCauHinh">Chưa cấu hình API · </span>COD: {{ hang.hoTroCod ? 'Có hỗ trợ' : 'Không hỗ trợ' }}
              </small>
            </div>

            <label class="nut-bat-tat-hang">
              <input
                v-model="banNhapTheoHang[hang.maHang].dangHoatDong"
                type="checkbox"
                class="form-check-input"
                :disabled="!coQuyenCapNhat || hangDangLuu === hang.maHang || (!hang.daCauHinh && !hang.dangBat)"
              />
              <span>{{ banNhapTheoHang[hang.maHang].dangHoatDong ? 'Đang bật' : 'Đang tắt' }}</span>
            </label>
          </div>

          <div class="than-the-hang">
            <label>
              Dịch vụ mặc định
              <select
                v-model="banNhapTheoHang[hang.maHang].maDichVuMacDinh"
                class="admin-select"
                :disabled="!coQuyenCapNhat || hangDangLuu === hang.maHang"
              >
                <option
                  v-for="dv in layDanhSachDichVuHang(hang.maHang, hang.maDichVuMacDinh, hang.tenDichVuMacDinh)"
                  :key="dv.ma"
                  :value="dv.ma"
                >
                  {{ dv.ten }} ({{ dv.ma }})
                </option>
              </select>
            </label>

            <label>
              Thứ tự ưu tiên
              <input
                v-model.number="banNhapTheoHang[hang.maHang].thuTuUuTien"
                type="number"
                min="0"
                max="99"
                class="admin-input"
                :disabled="!coQuyenCapNhat || hangDangLuu === hang.maHang"
              />
            </label>

            <label class="d-flex align-items-center gap-2">
              <input v-model="banNhapTheoHang[hang.maHang].macDinh" type="checkbox" class="form-check-input"
                :disabled="!coQuyenCapNhat || !banNhapTheoHang[hang.maHang].dangHoatDong || hangDangLuu === hang.maHang" />
              Ưu tiên tại thanh toán
            </label>

            <label class="ghi-chu-hang">
              Ghi chú cấu hình
              <input
                v-model="banNhapTheoHang[hang.maHang].ghiChu"
                type="text"
                class="admin-input"
                placeholder="Ghi chú vận hành / điều kiện môi trường"
                :disabled="!coQuyenCapNhat || hangDangLuu === hang.maHang"
              />
            </label>
          </div>

          <div v-if="coQuyenCapNhat" class="d-flex justify-content-end mt-2">
            <button
              type="button"
              class="admin-btn admin-btn-primary admin-btn-sm"
              :disabled="hangDangLuu === hang.maHang"
              @click="luuCauHinhHang(hang)"
            >
              <Save :size="14" />
              <span>{{ hangDangLuu === hang.maHang ? 'Đang lưu…' : 'Lưu cấu hình hãng' }}</span>
            </button>
          </div>
        </article>
      </div>
    </div>

    <!-- Khối kiểm thử báo giá đa hãng -->
    <div class="admin-card p-4">
      <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <div>
          <h3 class="h6 fw-semibold mb-1 text-heading d-flex align-items-center gap-2">
            <ShieldCheck :size="17" class="text-success" />
            <span>Thử báo giá đa hãng theo tuyến</span>
          </h3>
          <p class="small text-muted mb-0">
            Kiểm tra nhanh phương án khả dụng và lý do không khả dụng (chưa cấu hình ENV hoặc đang tắt) mà không tạo đơn hàng.
          </p>
        </div>
      </div>

      <form class="luoi-bao-gia-thu" @submit.prevent="chayBaoGiaThu">
        <label>
          Tỉnh / thành phố
          <select v-model="tinhThuId" class="admin-select" required>
            <option value="">Chọn tỉnh / thành phố</option>
            <option v-for="t in cacTinh" :key="t.id" :value="t.id">{{ t.ten }}</option>
          </select>
        </label>
        <label>
          Phường / xã
          <select v-model="xaThuId" class="admin-select" :disabled="!tinhThuId || dangTaiXaThu" required>
            <option value="">{{ dangTaiXaThu ? 'Đang tải…' : 'Chọn phường / xã' }}</option>
            <option v-for="x in cacXaThu" :key="x.id" :value="x.id">{{ x.ten }}</option>
          </select>
        </label>
        <label>
          Địa chỉ chi tiết
          <input v-model="diaChiThu" type="text" class="admin-input" placeholder="12 Lê Đại Hành" />
        </label>
        <label>
          Thanh toán
          <select v-model="phuongThucThu" class="admin-select">
            <option value="COD">COD</option>
            <option value="ONLINE">ONLINE / VietQR</option>
          </select>
        </label>
        <div class="d-flex align-items-end">
          <button
            type="submit"
            class="admin-btn admin-btn-subtle w-100"
            :disabled="!tinhThuId || !xaThuId || dangBaoGiaThu"
          >
            <Send :size="14" />
            <span>{{ dangBaoGiaThu ? 'Đang báo giá…' : 'Báo giá thử' }}</span>
          </button>
        </div>
      </form>

      <div v-if="loiBaoGiaThu" class="admin-notice admin-notice-error mt-3" role="alert">{{ loiBaoGiaThu }}</div>

      <div v-if="ketQuaBaoGiaThu" class="mt-3 row g-3">
        <div class="col-12 col-lg-7">
          <div class="small fw-semibold text-heading mb-2">
            Phương án khả dụng ({{ ketQuaBaoGiaThu.danhSachLuaChon?.length || 0 }})
          </div>
          <div class="table-responsive border rounded-3">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>Hãng &amp; Dịch vụ</th>
                  <th class="text-end">Phí</th>
                  <th class="text-end">ETA (ngày)</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="lc in ketQuaBaoGiaThu.danhSachLuaChon" :key="lc.maHangVanChuyen + ':' + lc.maDichVuVanChuyen">
                  <td>
                    <div class="fw-semibold text-heading">{{ lc.tenHangVanChuyen }}</div>
                    <div class="extra-small text-muted">{{ lc.tenDichVuVanChuyen }} ({{ lc.phuongThucTinhPhi }})</div>
                  </td>
                  <td class="text-end fw-semibold text-nowrap">{{ dinhDangTienVnd(lc.phiVanChuyen) }}</td>
                  <td class="text-end text-nowrap">{{ lc.soNgayMin }}–{{ lc.soNgayMax }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
        <div class="col-12 col-lg-5">
          <div class="small fw-semibold text-heading mb-2">
            Hãng không khả dụng ({{ ketQuaBaoGiaThu.hangKhongKhaDung?.length || 0 }})
          </div>
          <div v-if="!ketQuaBaoGiaThu.hangKhongKhaDung?.length" class="small text-muted border rounded-3 p-3">
            Tất cả hãng đều đang khả dụng cho tuyến này.
          </div>
          <ul v-else class="list-unstyled mb-0 d-grid gap-2">
            <li
              v-for="item in ketQuaBaoGiaThu.hangKhongKhaDung"
              :key="item.maHang"
              class="p-2 border rounded-3 small"
            >
              <div class="d-flex justify-content-between gap-2">
                <strong class="text-heading">{{ item.tenHang }}</strong>
                <span class="admin-badge admin-badge-neutral">{{ item.maLyDo }}</span>
              </div>
              <div class="text-muted mt-1">{{ item.lyDo }}</div>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.icon-hang-vc {
  flex: none;
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  background: var(--ad-primary-subtle);
  color: var(--ad-text-heading);
  border-radius: 10px;
}

.danh-sach-the-hang {
  display: grid;
  gap: 0.85rem;
}

.the-hang-van-chuyen {
  border: 1px solid var(--ad-border);
  border-radius: 12px;
  padding: 0.95rem 1rem;
  background: var(--ad-surface-subtle);
}

.the-hang-van-chuyen.hang-dang-bat {
  background: var(--ad-surface);
  border-color: var(--ad-primary-border);
}

.dau-the-hang {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: flex-start;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.nut-bat-tat-hang {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  font-size: 0.82rem;
  font-weight: 600;
  color: var(--ad-text-heading);
  cursor: pointer;
}

.than-the-hang {
  display: grid;
  grid-template-columns: minmax(180px, 1fr) minmax(110px, 0.45fr) minmax(200px, 1.4fr);
  gap: 0.75rem;
}

.than-the-hang label,
.luoi-bao-gia-thu label {
  display: grid;
  gap: 0.32rem;
  font-size: 0.78rem;
  font-weight: 600;
  color: var(--ad-text-heading);
}

.luoi-bao-gia-thu {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 0.75rem;
}

@media (max-width: 1199px) {
  .than-the-hang {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .ghi-chu-hang {
    grid-column: 1 / -1;
  }
  .luoi-bao-gia-thu {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 575px) {
  .than-the-hang,
  .luoi-bao-gia-thu {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
