<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Package,
  Search,
  Filter,
  CheckCircle2,
  Truck,
  RotateCcw,
  XCircle,
  Eye,
  AlertCircle,
  RefreshCw,
  Phone,
  Clock,
  ShieldCheck,
  User,
  TrendingUp,
  Tag,
  MessageSquare,
  Printer,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import BaoCaoThongKeTab from '@/components/admin/BaoCaoThongKeTab.vue'
import QuanLyVoucherTab from '@/components/admin/QuanLyVoucherTab.vue'
import HoTroChatAdminTab from '@/components/admin/HoTroChatAdminTab.vue'

const router = useRouter()
const route = useRoute()
const xacThucStore = useXacThucStore()
const chuyenCanhStore = useChuyenCanhStore()

const vuaChuyenVao = computed(() => chuyenCanhStore.vuaChuyenVao)

const laKenhAdmin = computed(() => {
  return route.path.startsWith('/admin') || xacThucStore.laAdmin
})

const tabHienTai = ref('don-hang')

function inHoaDon() {
  window.print()
}

const danhSachDonHang = ref([])
const tongSoDon = ref(0)
const dangTai = ref(false)
const thongBaoLoi = ref('')
const thongBaoThanhCong = ref('')

const tuKhoa = ref('')
const trangThaiLoc = ref('')

// Modal chi tiết đơn hàng
const moModalChiTiet = ref(false)
const donHangChiTiet = ref(null)
const dangTaiChiTiet = ref(false)

// Modal hủy đơn hàng (BR-018)
const moModalHuy = ref(false)
const donHangCanHuy = ref(null)
const lyDoHuy = ref('')
const dangXuLyHuy = ref(false)

// Modal nhập hàng hoàn kho (FR-050, D-06, BLOCK-01)
const moModalHoan = ref(false)
const donHangCanHoan = ref(null)
const danhSachDongHoanInput = ref([])
const ghiChuKiemTraKho = ref('')
const dangXuLyHoan = ref(false)

async function taiDanhSachDonHang() {
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const params = new URLSearchParams()
    if (trangThaiLoc.value) params.append('trangThai', trangThaiLoc.value)
    if (tuKhoa.value.trim()) params.append('tuKhoa', tuKhoa.value.trim())

    const query = params.toString() ? `?${params.toString()}` : ''
    const res = await goiApi(`/quan-tri/don-hang${query}`)
    danhSachDonHang.value = res?.duLieu?.content || []
    tongSoDon.value = res?.duLieu?.totalElements || 0
  } catch (err) {
    thongBaoLoi.value = err.message || 'Không thể tải danh sách đơn hàng.'
  } finally {
    dangTai.value = false
  }
}

async function xemChiTiet(donHangId) {
  dangTaiChiTiet.value = true
  moModalChiTiet.value = true
  try {
    const res = await goiApi(`/quan-tri/don-hang/${donHangId}`)
    donHangChiTiet.value = res?.duLieu || null
  } catch (err) {
    alert(err.message || 'Không thể tải chi tiết đơn hàng')
  } finally {
    dangTaiChiTiet.value = false
  }
}

async function xacNhanDon(donHangId) {
  if (!confirm('Bạn có chắc chắn muốn gọi điện xác nhận và TRỪ TỒN KHO cho đơn hàng này?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/xac-nhan`, { method: 'PUT' })
    baoThanhCong('Xác nhận đơn hàng và trừ tồn kho thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi xác nhận đơn hàng')
  }
}

async function banGiaoVanChuyen(donHangId) {
  if (!confirm('Bàn giao kiện hàng cho đơn vị vận chuyển?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/ban-giao`, { method: 'PUT' })
    baoThanhCong('Bàn giao vận chuyển thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi bàn giao vận chuyển')
  }
}

async function ghiNhanGiaoThanhCong(donHangId) {
  if (!confirm('Ghi nhận giao hàng thành công (kích hoạt quyền đánh giá 24h)?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/giao-thanh-cong`, { method: 'PUT' })
    baoThanhCong('Ghi nhận giao thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi ghi nhận giao thành công')
  }
}

async function chuyenChoHoan(donHangId) {
  if (!confirm('Chuyển đơn hàng sang trạng thái Chờ hoàn hàng?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/cho-hoan`, { method: 'PUT' })
    baoThanhCong('Chuyển sang chờ hoàn hàng thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi chuyển hoàn')
  }
}

function moFormHuy(don) {
  donHangCanHuy.value = don
  lyDoHuy.value = ''
  moModalHuy.value = true
}

async function thucHienHuyDon() {
  if (!lyDoHuy.value.trim()) {
    alert('Lý do hủy đơn là bắt buộc (BR-018)!')
    return
  }
  dangXuLyHuy.value = true
  try {
    await goiApi(`/quan-tri/don-hang/${donHangCanHuy.value.id}/huy`, {
      method: 'PUT',
      body: JSON.stringify({ lyDo: lyDoHuy.value.trim() }),
    })
    moModalHuy.value = false
    baoThanhCong('Hủy đơn hàng thành công (tồn kho đã được hoàn lại nếu đơn đang chuẩn bị)!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi hủy đơn hàng')
  } finally {
    dangXuLyHuy.value = false
  }
}

async function moFormNhapHoan(don) {
  donHangCanHoan.value = don
  dangTaiChiTiet.value = true
  try {
    const res = await goiApi(`/quan-tri/don-hang/${don.id}`)
    const chiTiet = res?.duLieu
    danhSachDongHoanInput.value = (chiTiet.danhSachDongHang || []).map((d) => ({
      chiTietDonHangId: d.id,
      bienTheId: d.bienTheId,
      tenSanPham: d.tenSanPham,
      tenBienThe: d.tenBienThe,
      soLuongDat: d.soLuong,
      soLuongThucNhan: d.soLuong,
      soLuongDatChuan: d.soLuong,
      soLuongKhongDat: 0,
      lyDoPhanLoai: 'Hàng nguyên vẹn, bao bì chuẩn',
    }))
    ghiChuKiemTraKho.value = 'Đã kiểm tra chất lượng tại kho Đà Lạt'
    moModalHoan.value = true
  } catch (err) {
    alert(err.message || 'Lỗi khi tải dòng hàng hoàn')
  } finally {
    dangTaiChiTiet.value = false
  }
}

async function thucHienNhapHoan() {
  for (const item of danhSachDongHoanInput.value) {
    if (item.soLuongThucNhan !== item.soLuongDatChuan + item.soLuongKhongDat) {
      alert(`Dòng [${item.tenSanPham}] có số thực nhận không bằng chuẩn + không đạt!`)
      return
    }
  }

  dangXuLyHoan.value = true
  try {
    await goiApi(`/quan-tri/don-hang/${donHangCanHoan.value.id}/nhap-hoan`, {
      method: 'POST',
      body: JSON.stringify({
        danhSachDongHoan: danhSachDongHoanInput.value.map((d) => ({
          chiTietDonHangId: d.chiTietDonHangId,
          bienTheId: d.bienTheId,
          soLuongThucNhan: d.soLuongThucNhan,
          soLuongDatChuan: d.soLuongDatChuan,
          soLuongKhongDat: d.soLuongKhongDat,
          lyDoPhanLoai: d.lyDoPhanLoai,
        })),
        ghiChuKiemTra: ghiChuKiemTraKho.value,
      }),
    })
    moModalHoan.value = false
    baoThanhCong('Tiếp nhận hàng hoàn và nhập lại kho hàng đạt chuẩn thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi nhập hàng hoàn')
  } finally {
    dangXuLyHoan.value = false
  }
}

function baoThanhCong(thongDiep) {
  thongBaoThanhCong.value = thongDiep
  setTimeout(() => {
    thongBaoThanhCong.value = ''
  }, 4000)
}

function layMauTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'bg-secondary'
    case 'DANG_CHUAN_BI': return 'bg-info text-dark'
    case 'DANG_GIAO': return 'bg-primary'
    case 'GIAO_THANH_CONG': return 'bg-success'
    case 'GIAO_THAT_BAI': return 'bg-warning text-dark'
    case 'CHO_HOAN_HANG': return 'bg-warning text-dark'
    case 'DA_HOAN_HANG': return 'bg-dark'
    case 'DA_HUY': return 'bg-danger'
    default: return 'bg-secondary'
  }
}

onMounted(async () => {
  if (!xacThucStore.daDangNhap) {
    const user = await xacThucStore.layThongTinHienTai()
    if (!user) {
      router.replace('/login')
      return
    }
  }
  taiDanhSachDonHang()
})
</script>

<template>
  <main class="quan-tri-don-hang py-4 bg-light min-vh-100">
    <div class="container-fluid px-4">
      <!-- Header bàn làm việc -->
      <div
        class="d-flex align-items-center justify-content-between mb-4 flex-wrap gap-3"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 0;"
      >
        <div>
          <div class="d-flex align-items-center gap-2 mb-1">
            <h1 class="h3 fw-bold text-success mb-0">
              {{ laKenhAdmin ? 'Cổng Quản Trị Hệ Thống (Admin)' : 'Cổng Nghiệp Vụ Nhân Viên' }}
            </h1>
            <span class="badge px-3 py-1" :class="laKenhAdmin ? 'bg-danger text-white' : 'bg-success text-white'">
              {{ laKenhAdmin ? 'QUẢN TRỊ VIÊN' : 'NHÂN VIÊN NGHIỆP VỤ' }}
            </span>
          </div>
          <p class="text-muted small mb-0">
            Xin chào <strong>{{ xacThucStore.nguoiDung?.hoTen }}</strong> • Vai trò: {{ xacThucStore.nguoiDung?.vaiTros?.join(', ') }}
          </p>
        </div>

        <button
          type="button"
          class="btn nut-phu btn-sm d-inline-flex align-items-center gap-1"
          @click="taiDanhSachDonHang"
        >
          <RefreshCw :size="16" />
          <span>Làm mới</span>
        </button>
      </div>

      <!-- Toast thông báo thành công -->
      <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 mb-3">
        <CheckCircle2 :size="18" />
        <div>{{ thongBaoThanhCong }}</div>
      </div>

      <!-- Lỗi tải dữ liệu -->
      <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 mb-3">
        <AlertCircle :size="18" />
        <div>{{ thongBaoLoi }}</div>
      </div>

      <!-- Navigation Tabs: Đơn hàng / Báo cáo Thống kê / Voucher / CSKH Live Chat -->
      <div
        class="mb-4 d-print-none"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 1;"
      >
        <ul class="nav nav-pills p-1 bg-white rounded-3 shadow-sm d-inline-flex flex-wrap gap-1">
          <li class="nav-item">
            <button
              class="nav-link d-inline-flex align-items-center gap-2 py-2 px-3 fw-bold rounded-2 border-0"
              :class="tabHienTai === 'don-hang' ? 'bg-success text-white' : 'text-dark bg-transparent'"
              @click="tabHienTai = 'don-hang'"
            >
              <Package :size="17" />
              <span>Quản lý Đơn hàng</span>
              <span class="badge bg-light text-dark ms-1" v-if="tongSoDon">{{ tongSoDon }}</span>
            </button>
          </li>
          <li class="nav-item">
            <button
              class="nav-link d-inline-flex align-items-center gap-2 py-2 px-3 fw-bold rounded-2 border-0"
              :class="tabHienTai === 'thong-ke' ? 'bg-success text-white' : 'text-dark bg-transparent'"
              @click="tabHienTai = 'thong-ke'"
            >
              <TrendingUp :size="17" />
              <span>Báo cáo & Thống kê</span>
            </button>
          </li>
          <li class="nav-item">
            <button
              class="nav-link d-inline-flex align-items-center gap-2 py-2 px-3 fw-bold rounded-2 border-0"
              :class="tabHienTai === 'voucher' ? 'bg-success text-white' : 'text-dark bg-transparent'"
              @click="tabHienTai = 'voucher'"
            >
              <Tag :size="17" />
              <span>Quản lý Voucher</span>
            </button>
          </li>
          <li class="nav-item">
            <button
              class="nav-link d-inline-flex align-items-center gap-2 py-2 px-3 fw-bold rounded-2 border-0"
              :class="tabHienTai === 'chat' ? 'bg-success text-white' : 'text-dark bg-transparent'"
              @click="tabHienTai = 'chat'"
            >
              <MessageSquare :size="17" />
              <span>Hỗ trợ CSKH Trực tuyến</span>
            </button>
          </li>
        </ul>
      </div>

      <!-- Tab 1: Quản lý đơn hàng -->
      <div v-if="tabHienTai === 'don-hang'">

      <!-- Thanh công cụ tìm kiếm và lọc trạng thái -->
      <div
        class="card border-0 shadow-sm card-bo-goc p-3 mb-4"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 2;"
      >
        <div class="row g-3 align-items-center">
          <div class="col-12 col-md-5">
            <div class="input-group">
              <span class="input-group-text bg-white text-muted">
                <Search :size="16" />
              </span>
              <input
                v-model="tuKhoa"
                type="text"
                class="form-control"
                placeholder="Tìm mã đơn (NDL-...), số điện thoại, người nhận..."
                @keyup.enter="taiDanhSachDonHang"
              />
              <button class="btn nut-chinh px-3" @click="taiDanhSachDonHang">Tìm</button>
            </div>
          </div>

          <div class="col-12 col-md-7 d-flex align-items-center justify-content-md-end gap-2 flex-wrap">
            <span class="small text-muted">Trạng thái:</span>
            <select v-model="trangThaiLoc" class="form-select form-select-sm w-auto" @change="taiDanhSachDonHang">
              <option value="">Tất cả trạng thái</option>
              <option value="CHO_XAC_NHAN">Chờ xác nhận</option>
              <option value="DANG_CHUAN_BI">Đang chuẩn bị</option>
              <option value="DANG_GIAO">Đang giao</option>
              <option value="GIAO_THANH_CONG">Giao thành công</option>
              <option value="GIAO_THAT_BAI">Giao thất bại</option>
              <option value="CHO_HOAN_HANG">Chờ hoàn hàng</option>
              <option value="DA_HOAN_HANG">Đã hoàn hàng</option>
              <option value="DA_HUY">Đã hủy</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Bảng danh sách đơn hàng -->
      <div
        class="card border-0 shadow-sm card-bo-goc overflow-hidden"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 3;"
      >
        <div class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="table-light small">
              <tr>
                <th>Mã đơn hàng</th>
                <th>Người nhận & SĐT</th>
                <th>Địa chỉ giao hàng</th>
                <th class="text-end">Tổng COD</th>
                <th class="text-center">Trạng thái</th>
                <th class="text-center">Thời gian đặt</th>
                <th class="text-center" style="min-width: 180px;">Thao tác nghiệp vụ</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="dangTai">
                <td colspan="7" class="text-center py-4">
                  <div class="spinner-border spinner-border-sm text-success" role="status"></div>
                  <span class="ms-2 small text-muted">Đang tải dữ liệu...</span>
                </td>
              </tr>
              <tr v-else-if="danhSachDonHang.length === 0">
                <td colspan="7" class="text-center py-4 text-muted">
                  Không tìm thấy đơn hàng nào.
                </td>
              </tr>
              <tr v-for="don in danhSachDonHang" :key="don.id">
                <td>
                  <strong class="text-success">{{ don.maDonHang }}</strong>
                </td>
                <td>
                  <div class="fw-bold">{{ don.hoTenNguoiNhan }}</div>
                  <small class="text-muted">{{ don.soDienThoai }}</small>
                </td>
                <td class="small text-muted" style="max-width: 250px;">
                  {{ don.diaChiChiTiet }}, {{ don.tenPhuongXa }}, {{ don.tenTinhThanh }}
                </td>
                <td class="text-end fw-bold text-dark">
                  {{ dinhDangTienVnd(don.tongCod) }}
                </td>
                <td class="text-center">
                  <span class="badge rounded-pill px-2 py-1" :class="layMauTrangThai(don.trangThai)">
                    {{ don.trangThai }}
                  </span>
                </td>
                <td class="text-center small text-muted">
                  {{ new Date(don.createdAt).toLocaleString('vi-VN') }}
                </td>
                <td class="text-center">
                  <div class="d-inline-flex gap-1 flex-wrap justify-content-center">
                    <!-- Nút xem chi tiết -->
                    <button
                      type="button"
                      class="btn btn-sm btn-outline-secondary p-1"
                      title="Xem chi tiết đơn"
                      @click="xemChiTiet(don.id)"
                    >
                      <Eye :size="15" />
                    </button>

                    <!-- Xác nhận đơn (CHO_XAC_NHAN -> DANG_CHUAN_BI) -->
                    <button
                      v-if="don.trangThai === 'CHO_XAC_NHAN' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN')"
                      type="button"
                      class="btn btn-sm btn-success py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="xacNhanDon(don.id)"
                    >
                      Xác nhận trừ tồn
                    </button>

                    <!-- Bàn giao vận chuyển (DANG_CHUAN_BI -> DANG_GIAO) -->
                    <button
                      v-if="don.trangThai === 'DANG_CHUAN_BI' && xacThucStore.coQuyen('DON_HANG_CAP_NHAT_TRANG_THAI')"
                      type="button"
                      class="btn btn-sm btn-primary py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="banGiaoVanChuyen(don.id)"
                    >
                      Bàn giao shipper
                    </button>

                    <!-- Giao thành công (DANG_GIAO -> GIAO_THANH_CONG) -->
                    <button
                      v-if="don.trangThai === 'DANG_GIAO' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN_GIAO')"
                      type="button"
                      class="btn btn-sm btn-success py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="ghiNhanGiaoThanhCong(don.id)"
                    >
                      Giao thành công
                    </button>

                    <!-- Chuyển chờ hoàn (GIAO_THAT_BAI -> CHO_HOAN_HANG) -->
                    <button
                      v-if="don.trangThai === 'GIAO_THAT_BAI' && xacThucStore.coQuyen('DON_HANG_XU_LY_GIAO_THAT_BAI')"
                      type="button"
                      class="btn btn-sm btn-warning text-dark py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="chuyenChoHoan(don.id)"
                    >
                      Chờ hoàn hàng
                    </button>

                    <!-- Tiếp nhận hàng hoàn kho (CHO_HOAN_HANG -> DA_HOAN_HANG) -->
                    <button
                      v-if="don.trangThai === 'CHO_HOAN_HANG' && xacThucStore.coQuyen('DON_HANG_XU_LY_HOAN')"
                      type="button"
                      class="btn btn-sm btn-dark py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="moFormNhapHoan(don)"
                    >
                      Nhập hoàn kho
                    </button>

                    <!-- Hủy đơn (CHO_XAC_NHAN, DANG_CHUAN_BI) -->
                    <button
                      v-if="['CHO_XAC_NHAN', 'DANG_CHUAN_BI'].includes(don.trangThai) && xacThucStore.coQuyen('DON_HANG_HUY')"
                      type="button"
                      class="btn btn-sm btn-outline-danger py-1 px-2"
                      style="font-size: 0.72rem;"
                      @click="moFormHuy(don)"
                    >
                      Hủy đơn
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
      </div>

      <!-- Tab 2: Báo cáo & Thống kê -->
      <div v-else-if="tabHienTai === 'thong-ke'">
        <BaoCaoThongKeTab />
      </div>

      <!-- Tab 3: Quản lý Voucher -->
      <div v-else-if="tabHienTai === 'voucher'">
        <QuanLyVoucherTab />
      </div>

      <!-- Tab 4: Hỗ trợ CSKH Trực tuyến -->
      <div v-else-if="tabHienTai === 'chat'">
        <HoTroChatAdminTab />
      </div>

      <!-- Modal Chi Tiết Đơn Hàng -->
      <div
        v-if="moModalChiTiet"
        class="modal fade show d-block"
        tabindex="-1"
        style="background-color: rgba(0, 0, 0, 0.5);"
      >
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
          <div class="modal-content card-bo-goc p-4">
            <div class="d-flex align-items-center justify-content-between pb-3 border-bottom mb-3 d-print-none">
              <h2 class="h5 fw-bold text-success mb-0">
                Chi tiết đơn hàng: {{ donHangChiTiet?.maDonHang }}
              </h2>
              <div class="d-flex align-items-center gap-2">
                <button
                  type="button"
                  class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1"
                  @click="inHoaDon()"
                >
                  <Printer :size="15" />
                  <span>In Hóa Đơn</span>
                </button>
                <button type="button" class="btn-close" @click="moModalChiTiet = false"></button>
              </div>
            </div>

            <div v-if="dangTaiChiTiet" class="text-center py-4">
              <div class="spinner-border text-success"></div>
            </div>

            <div v-else-if="donHangChiTiet">
              <!-- Thông tin người nhận -->
              <div class="p-3 bg-light card-bo-goc mb-3 small">
                <div class="row g-2">
                  <div class="col-6"><strong>Người nhận:</strong> {{ donHangChiTiet.hoTenNguoiNhan }}</div>
                  <div class="col-6"><strong>SĐT:</strong> {{ donHangChiTiet.soDienThoai }}</div>
                  <div class="col-12"><strong>Địa chỉ:</strong> {{ donHangChiTiet.diaChiChiTiet }}, {{ donHangChiTiet.tenPhuongXa }}, {{ donHangChiTiet.tenTinhThanh }}</div>
                  <div class="col-12" v-if="donHangChiTiet.ghiChuGiaoHang"><strong>Ghi chú:</strong> "{{ donHangChiTiet.ghiChuGiaoHang }}"</div>
                </div>
              </div>

              <!-- Dòng sản phẩm -->
              <h3 class="h6 fw-bold mb-2">Các sản phẩm trong đơn:</h3>
              <table class="table table-bordered small align-middle mb-3">
                <thead class="table-light">
                  <tr>
                    <th>Tên sản phẩm / Biến thể</th>
                    <th class="text-center">SKU</th>
                    <th class="text-center">Số lượng</th>
                    <th class="text-end">Đơn giá</th>
                    <th class="text-end">Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in donHangChiTiet.danhSachDongHang" :key="item.id">
                    <td>
                      <strong>{{ item.tenSanPham }}</strong>
                      <div class="text-muted">{{ item.tenBienThe }} ({{ item.quyCach }})</div>
                    </td>
                    <td class="text-center">{{ item.sku }}</td>
                    <td class="text-center fw-bold">{{ item.soLuong }}</td>
                    <td class="text-end">{{ dinhDangTienVnd(item.donGia) }}</td>
                    <td class="text-end fw-bold">{{ dinhDangTienVnd(item.thanhTien) }}</td>
                  </tr>
                </tbody>
              </table>

              <!-- Tóm tắt chi phí & Phương thức thanh toán -->
              <div class="p-3 bg-light card-bo-goc mb-3 small">
                <div class="d-flex justify-content-between mb-1">
                  <span class="text-muted">Tổng tiền hàng:</span>
                  <span class="fw-bold">{{ dinhDangTienVnd(donHangChiTiet.tongTienHang) }}</span>
                </div>
                <div v-if="donHangChiTiet.tienGiamGia && donHangChiTiet.tienGiamGia > 0" class="d-flex justify-content-between mb-1 text-danger">
                  <span>Mã giảm giá ({{ donHangChiTiet.maKhuyenMai || 'Ưu đãi' }}):</span>
                  <span class="fw-bold">-{{ dinhDangTienVnd(donHangChiTiet.tienGiamGia) }}</span>
                </div>
                <div class="d-flex justify-content-between mb-1">
                  <span class="text-muted">Phí vận chuyển:</span>
                  <span class="fw-bold">{{ dinhDangTienVnd(donHangChiTiet.phiVanChuyen) }}</span>
                </div>
                <div class="d-flex justify-content-between pt-2 border-top fs-6">
                  <span class="fw-bold text-dark">Tổng thu COD / Thanh toán:</span>
                  <span class="fw-bold text-success">{{ dinhDangTienVnd(donHangChiTiet.tongCod) }}</span>
                </div>
                <div class="mt-2 pt-2 border-top d-flex justify-content-between text-muted" style="font-size: 0.75rem;">
                  <span>Phương thức: <strong>{{ donHangChiTiet.phuongThucThanhToan || 'COD' }}</strong></span>
                  <span>Thanh toán: <strong class="badge bg-secondary-subtle text-dark">{{ donHangChiTiet.trangThaiThanhToan || 'CHUA_THANH_TOAN' }}</strong></span>
                </div>
              </div>

              <!-- Sổ cái lịch sử trạng thái -->
              <h3 class="h6 fw-bold mb-2">Nhật ký lịch sử thao tác:</h3>
              <div class="p-2 border rounded bg-white small max-h-160 overflow-auto">
                <div
                  v-for="ls in donHangChiTiet.lichSuThaoTac"
                  :key="ls.id"
                  class="py-1 border-bottom d-flex justify-content-between"
                >
                  <div>
                    <span class="badge bg-secondary-subtle text-dark me-1">{{ ls.hanhDong }}</span>
                    <span>{{ ls.lyDo || '—' }}</span>
                  </div>
                  <span class="text-muted" style="font-size: 0.72rem;">
                    {{ new Date(ls.createdAt).toLocaleString('vi-VN') }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Hủy Đơn Hàng (BR-018) -->
      <div
        v-if="moModalHuy"
        class="modal fade show d-block"
        tabindex="-1"
        style="background-color: rgba(0, 0, 0, 0.5);"
      >
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content card-bo-goc p-4">
            <h3 class="h5 fw-bold text-danger mb-3">Hủy đơn hàng: {{ donHangCanHuy?.maDonHang }}</h3>
            <p class="small text-muted mb-3">
              Quy tắc nghiệp vụ BR-018: Hủy đơn hàng bắt buộc phải ghi rõ lý do. Nếu đơn đang ở trạng thái
              <strong>Đang chuẩn bị</strong>, toàn bộ số lượng tồn kho sẽ tự động hoàn trả vào kho hàng.
            </p>

            <div class="mb-3">
              <label class="form-label small fw-bold text-muted">Lý do hủy đơn: *</label>
              <textarea
                v-model="lyDoHuy"
                class="form-control"
                rows="3"
                placeholder="VD: Khách gọi điện báo hủy vì bận công tác..."
                required
              ></textarea>
            </div>

            <div class="d-flex justify-content-end gap-2">
              <button type="button" class="btn btn-outline-secondary" @click="moModalHuy = false">Bỏ qua</button>
              <button
                type="button"
                class="btn btn-danger px-4"
                :disabled="dangXuLyHuy"
                @click="thucHienHuyDon"
              >
                <span v-if="dangXuLyHuy" class="spinner-border spinner-border-sm me-1"></span>
                <span>Xác nhận Hủy</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal Nhập Hàng Hoàn Kho (D-06, BLOCK-01) -->
      <div
        v-if="moModalHoan"
        class="modal fade show d-block"
        tabindex="-1"
        style="background-color: rgba(0, 0, 0, 0.5);"
      >
        <div class="modal-dialog modal-lg modal-dialog-centered">
          <div class="modal-content card-bo-goc p-4">
            <h3 class="h5 fw-bold text-dark mb-2">Tiếp nhận hàng hoàn kho: {{ donHangCanHoan?.maDonHang }}</h3>
            <p class="small text-muted mb-3">
              Thống nhất thiết kế D-06: Phân loại chất lượng hàng hoàn.
              <strong>Chỉ số lượng đạt chuẩn mới được nhập lại kho</strong>. Hàng móp méo / hỏng sẽ không tăng tồn kho.
            </p>

            <table class="table table-bordered small align-middle mb-3">
              <thead class="table-light">
                <tr>
                  <th>Sản phẩm</th>
                  <th class="text-center" style="width: 70px;">Đặt</th>
                  <th class="text-center" style="width: 80px;">Thực nhận</th>
                  <th class="text-center" style="width: 80px;">Đạt chuẩn</th>
                  <th class="text-center" style="width: 80px;">Không đạt</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="d in danhSachDongHoanInput" :key="d.chiTietDonHangId">
                  <td>{{ d.tenSanPham }} ({{ d.tenBienThe }})</td>
                  <td class="text-center">{{ d.soLuongDat }}</td>
                  <td>
                    <input v-model.number="d.soLuongThucNhan" type="number" class="form-control form-control-sm text-center" min="0" />
                  </td>
                  <td>
                    <input v-model.number="d.soLuongDatChuan" type="number" class="form-control form-control-sm text-center text-success fw-bold" min="0" />
                  </td>
                  <td>
                    <input v-model.number="d.soLuongKhongDat" type="number" class="form-control form-control-sm text-center text-danger fw-bold" min="0" />
                  </td>
                </tr>
              </tbody>
            </table>

            <div class="mb-3">
              <label class="form-label small fw-bold text-muted">Ghi chú kiểm tra của thủ kho: *</label>
              <input v-model="ghiChuKiemTraKho" type="text" class="form-control" />
            </div>

            <div class="d-flex justify-content-end gap-2">
              <button type="button" class="btn btn-outline-secondary" @click="moModalHoan = false">Hủy</button>
              <button
                type="button"
                class="btn nut-chinh px-4"
                :disabled="dangXuLyHoan"
                @click="thucHienNhapHoan"
              >
                <span v-if="dangXuLyHoan" class="spinner-border spinner-border-sm me-1"></span>
                <span>Xác nhận nhập kho</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Vùng In Hóa Đơn / Phiếu Giao Hàng (Chỉ hiển thị khi in) -->
      <div v-if="donHangChiTiet" id="vung-in-hoa-don-admin" class="d-none d-print-block p-4">
        <div class="border-bottom pb-3 mb-3 d-flex justify-content-between align-items-center">
          <div>
            <h2 class="h4 fw-bold text-success mb-1">NUTRIDALAT SPECIALTIES</h2>
            <div class="small text-muted">Kho hàng: Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng</div>
            <div class="small text-muted">Hotline: 1900 6868 | Website: nutridalat.vn</div>
          </div>
          <div class="text-end">
            <h3 class="h5 fw-bold mb-1">PHIẾU XUẤT KHO & GIAO HÀNG</h3>
            <div class="small text-muted">Mã đơn: <strong>{{ donHangChiTiet.maDonHang }}</strong></div>
            <div class="small text-muted">Ngày: {{ new Date(donHangChiTiet.createdAt).toLocaleDateString('vi-VN') }}</div>
          </div>
        </div>

        <div class="row g-3 mb-3 small">
          <div class="col-6">
            <div class="p-2 border rounded">
              <strong>Khách nhận hàng:</strong> {{ donHangChiTiet.hoTenNguoiNhan }}<br />
              <strong>SĐT:</strong> {{ donHangChiTiet.soDienThoai }}<br />
              <strong>Địa chỉ:</strong> {{ donHangChiTiet.diaChiChiTiet }}, {{ donHangChiTiet.tenPhuongXa }}, {{ donHangChiTiet.tenTinhThanh }}
            </div>
          </div>
          <div class="col-6">
            <div class="p-2 border rounded">
              <strong>Trạng thái:</strong> {{ donHangChiTiet.trangThai }}<br />
              <strong>Hình thức thanh toán:</strong> {{ donHangChiTiet.phuongThucThanhToan || 'COD' }}<br />
              <strong>Ghi chú:</strong> {{ donHangChiTiet.ghiChuGiaoHang || 'Không' }}
            </div>
          </div>
        </div>

        <table class="table table-bordered small align-middle mb-3">
          <thead class="table-light">
            <tr>
              <th style="width: 40px;">STT</th>
              <th>Tên sản phẩm & Quy cách</th>
              <th class="text-center" style="width: 70px;">SL</th>
              <th class="text-end" style="width: 110px;">Đơn giá</th>
              <th class="text-end" style="width: 120px;">Thành tiền</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, idx) in donHangChiTiet.danhSachDongHang" :key="item.id">
              <td class="text-center">{{ idx + 1 }}</td>
              <td>{{ item.tenSanPham }} ({{ item.tenBienThe }})</td>
              <td class="text-center fw-bold">{{ item.soLuong }}</td>
              <td class="text-end">{{ dinhDangTienVnd(item.donGia) }}</td>
              <td class="text-end fw-bold">{{ dinhDangTienVnd(item.thanhTien) }}</td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
              <td colspan="4" class="text-end">Tổng tiền hàng:</td>
              <td class="text-end">{{ dinhDangTienVnd(donHangChiTiet.tongTienHang) }}</td>
            </tr>
            <tr v-if="donHangChiTiet.tienGiamGia && donHangChiTiet.tienGiamGia > 0">
              <td colspan="4" class="text-end text-danger">Giảm giá voucher ({{ donHangChiTiet.maKhuyenMai }}):</td>
              <td class="text-end text-danger">-{{ dinhDangTienVnd(donHangChiTiet.tienGiamGia) }}</td>
            </tr>
            <tr>
              <td colspan="4" class="text-end">Phí giao hàng:</td>
              <td class="text-end">{{ dinhDangTienVnd(donHangChiTiet.phiVanChuyen) }}</td>
            </tr>
            <tr class="fw-bold fs-6">
              <td colspan="4" class="text-end text-success">TỔNG THU (COD):</td>
              <td class="text-end text-success">{{ dinhDangTienVnd(donHangChiTiet.tongCod) }}</td>
            </tr>
          </tfoot>
        </table>

        <div class="row text-center mt-4 pt-3 small">
          <div class="col-4">
            <p class="fw-bold mb-4">Người lập phiếu</p>
            <p class="text-muted">(Ký, ghi rõ họ tên)</p>
          </div>
          <div class="col-4">
            <p class="fw-bold mb-4">Nhân viên giao hàng</p>
            <p class="text-muted">(Ký, ghi rõ họ tên)</p>
          </div>
          <div class="col-4">
            <p class="fw-bold mb-4">Người nhận hàng</p>
            <p class="text-muted">(Xác nhận đã nhận đủ)</p>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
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

.nut-phu {
  background-color: var(--mau-kem-sang);
  border-color: var(--mau-vien);
  color: var(--mau-chu-chinh);
}

.max-h-160 {
  max-height: 160px;
}

/* ============================================================
   HIỆU ỨNG TRƯỢT VÀO SO LE KHI CHUYỂN CẢNH ĐĂNG NHẬP THÀNH CÔNG
   Tiêu đề xuất hiện trước, các thành phần bên dưới theo sau một nhịp nhỏ
   ============================================================ */
.chuyen-canh-hien-ra {
  animation: truotVaoSoLe 0.75s cubic-bezier(0.22, 1, 0.36, 1) both;
  animation-delay: calc(0.12s * var(--thu-tu, 0));
}

@keyframes truotVaoSoLe {
  0% {
    opacity: 0;
    transform: translateY(28px) scale(0.985);
    filter: blur(8px);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
    filter: blur(0);
  }
}

@media print {
  body * {
    visibility: hidden;
  }
  #vung-in-hoa-don-admin,
  #vung-in-hoa-don-admin * {
    visibility: visible;
  }
  #vung-in-hoa-don-admin {
    display: block !important;
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    margin: 0;
    padding: 24px;
    background: #fff;
  }
  .modal-backdrop,
  .modal {
    display: none !important;
  }
}
</style>
