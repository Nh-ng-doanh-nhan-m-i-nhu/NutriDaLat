<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  LayoutDashboard,
  Package,
  Layers,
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
  ChevronLeft,
  ChevronRight,
  Menu,
  X,
  ExternalLink,
  Sun,
  Moon,
  LogOut,
  Sliders,
  DollarSign,
  AlertTriangle,
  ArrowRight,
  Copy,
  Calendar,
  Check,
  Sparkles,
  ArrowUpRight,
  FileText,
  Boxes,
  Users,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import BaoCaoThongKeTab from '@/components/admin/BaoCaoThongKeTab.vue'
import QuanLyVoucherTab from '@/components/admin/QuanLyVoucherTab.vue'
import HoTroChatAdminTab from '@/components/admin/HoTroChatAdminTab.vue'
import QuanLyKhoSanPhamTab from '@/components/admin/QuanLyKhoSanPhamTab.vue'
import QuanLyTaiKhoanTab from '@/components/admin/QuanLyTaiKhoanTab.vue'
import QuanLyPhanQuyenTab from '@/components/admin/QuanLyPhanQuyenTab.vue'

const router = useRouter()
const route = useRoute()
const xacThucStore = useXacThucStore()
const chuyenCanhStore = useChuyenCanhStore()

const vuaChuyenVao = computed(() => chuyenCanhStore.vuaChuyenVao)

const laKenhAdmin = computed(() => {
  return route.path.startsWith('/admin') || xacThucStore.laAdmin
})

// Quản lý Tab & Bố cục Sidebar
const tabHienTai = ref('tong-quan')
const thuGonSidebar = ref(false)
const moSidebarMobile = ref(false)
const daSaoChepMa = ref('')

// Quản lý Giao diện Sáng / Tối trong Admin
const cheDoToi = ref(false)

function toggleTheme() {
  cheDoToi.value = !cheDoToi.value
  if (typeof document !== 'undefined') {
    if (cheDoToi.value) {
      document.documentElement.setAttribute('data-theme', 'dark')
      document.body.classList.add('che-do-toi')
    } else {
      document.documentElement.setAttribute('data-theme', 'light')
      document.body.classList.remove('che-do-toi')
    }
  }
}

// Menu Điều Hướng Sidebar
const menuTatCa = [
  {
    ma: 'tong-quan',
    ten: 'Tổng Quan Vận Hành',
    icon: LayoutDashboard,
    badge: null,
  },
  {
    ma: 'don-hang',
    ten: 'Quản Lý Đơn Hàng & COD',
    icon: Package,
    badge: 'orders',
  },
  {
    ma: 'kho-san-pham',
    ten: 'Kho Hàng & Biến Thể',
    icon: Layers,
    badge: null,
  },
  {
    ma: 'voucher',
    ten: 'Chính Sách Khuyến Mãi',
    icon: Tag,
    badge: null,
  },
  {
    ma: 'thong-ke',
    ten: 'Báo Cáo Doanh Thu',
    icon: TrendingUp,
    badge: null,
  },
  {
    ma: 'chat',
    ten: 'Hỗ Trợ CSKH Trực Tuyến',
    icon: MessageSquare,
    badge: null,
  },
  {
    ma: 'tai-khoan',
    ten: 'Nhân Sự & Tài Khoản',
    icon: Users,
    badge: null,
    chiAdmin: true,
  },
  {
    ma: 'phan-quyen',
    ten: 'Ma Trận Phân Quyền',
    icon: ShieldCheck,
    badge: null,
    chiAdmin: true,
  },
]

const danhSachMenu = computed(() => {
  return menuTatCa.filter((m) => {
    if (m.chiAdmin && !xacThucStore.laAdmin) return false
    return true
  })
})

function chuyenTab(maTab) {
  tabHienTai.value = maTab
  moSidebarMobile.value = false
}

function dangXuat() {
  xacThucStore.dangXuat()
  router.push('/login')
}

function inHoaDon() {
  window.print()
}

function saoChepMaDon(ma) {
  if (navigator.clipboard) {
    navigator.clipboard.writeText(ma)
    daSaoChepMa.value = ma
    setTimeout(() => {
      daSaoChepMa.value = ''
    }, 2000)
  }
}

// Dữ liệu Đơn Hàng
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

function baoThanhCong(msg) {
  thongBaoThanhCong.value = msg
  setTimeout(() => {
    thongBaoThanhCong.value = ''
  }, 3500)
}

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

// Chỉ số thống kê nhanh
const soDonChoXacNhan = computed(() => {
  return danhSachDonHang.value.filter((d) => d.trangThai === 'CHO_XAC_NHAN').length
})

const soDonDangChuanBi = computed(() => {
  return danhSachDonHang.value.filter((d) => d.trangThai === 'DANG_CHUAN_BI').length
})

const soDonDangGiao = computed(() => {
  return danhSachDonHang.value.filter((d) => d.trangThai === 'DANG_GIAO').length
})

const soDonHoanThanh = computed(() => {
  return danhSachDonHang.value.filter((d) => d.trangThai === 'GIAO_THANH_CONG').length
})

const tongDoanhThuUocTinh = computed(() => {
  return danhSachDonHang.value
    .filter((d) => d.trangThai === 'GIAO_THANH_CONG')
    .reduce((tong, d) => tong + Number(d.tongCod || 0), 0)
})

const donHangUuTien = computed(() => {
  return danhSachDonHang.value
    .filter((d) => ['CHO_XAC_NHAN', 'GIAO_THAT_BAI'].includes(d.trangThai))
    .slice(0, 5)
})

function locTheoTrangThaiNhanh(status) {
  tabHienTai.value = 'don-hang'
  trangThaiLoc.value = status
  taiDanhSachDonHang()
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
  if (!confirm('Bạn có chắc chắn đã liên hệ khách và muốn XÁC NHẬN trừ tồn kho cho đơn hàng này?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/xac-nhan`, { method: 'PUT' })
    baoThanhCong('Xác nhận đơn hàng và trừ tồn kho thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi xác nhận đơn hàng')
  }
}

async function banGiaoVanChuyen(donHangId) {
  if (!confirm('Bàn giao kiện hàng cho đơn vị vận chuyển phát COD?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/ban-giao`, { method: 'PUT' })
    baoThanhCong('Bàn giao vận chuyển bưu tá thành công!')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi bàn giao vận chuyển')
  }
}

async function ghiNhanGiaoThanhCong(donHangId) {
  if (!confirm('Xác nhận bưu tá đã giao hàng và thu tiền COD thành công?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/giao-thanh-cong`, { method: 'PUT' })
    baoThanhCong('Đã ghi nhận giao hàng thành công! Cửa sổ nhận xét 24h đã được kích hoạt cho khách.')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi ghi nhận giao thành công')
  }
}

async function ghiNhanGiaoThatBai(donHangId) {
  const lyDo = prompt('Nhập lý do giao hàng thất bại (VD: Khách không nghe máy, hẹn giao lại sau):')
  if (!lyDo || !lyDo.trim()) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/giao-that-bai`, {
      method: 'PUT',
      body: JSON.stringify({ lyDo: lyDo.trim() }),
    })
    baoThanhCong('Đã ghi nhận giao hàng thất bại.')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi ghi nhận')
  }
}

async function chuyenChoHoan(donHangId) {
  if (!confirm('Chuyển đơn hàng sang trạng thái Chờ hoàn hàng về kho Đà Lạt?')) return
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/cho-hoan`, { method: 'PUT' })
    baoThanhCong('Đã chuyển đơn hàng sang trạng thái Chờ hoàn hàng.')
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi chuyển trạng thái')
  }
}

async function moFormNhapHoan(don) {
  donHangCanHoan.value = don
  ghiChuKiemTraKho.value = 'Đã kiểm tra tem niêm phong và đóng gói tại kho'
  try {
    const res = await goiApi(`/quan-tri/don-hang/${don.id}`)
    const chiTiet = res?.duLieu
    danhSachDongHoanInput.value = (chiTiet?.danhSachDongHang || []).map((dong) => ({
      chiTietDonHangId: dong.id,
      tenSanPham: dong.tenSanPham,
      tenBienThe: dong.tenBienThe,
      soLuongDat: dong.soLuong,
      soLuongThucNhan: dong.soLuong,
      soLuongDatChuan: dong.soLuong,
      soLuongKhongDat: 0,
    }))
    moModalHoan.value = true
  } catch (err) {
    alert(err.message || 'Không thể tải chi tiết dòng hàng hoàn')
  }
}

async function thucHienNhapHoan() {
  if (!donHangCanHoan.value) return
  dangXuLyHoan.value = true
  try {
    await goiApi(`/quan-tri/don-hang/${donHangCanHoan.value.id}/nhap-hoan`, {
      method: 'POST',
      body: JSON.stringify({
        ghiChuKiemTra: ghiChuKiemTraKho.value.trim(),
        danhSachDongHoan: danhSachDongHoanInput.value.map((d) => ({
          chiTietDonHangId: d.chiTietDonHangId,
          soLuongThucNhan: d.soLuongThucNhan,
          soLuongDatChuan: d.soLuongDatChuan,
          soLuongKhongDat: d.soLuongKhongDat,
        })),
      }),
    })
    baoThanhCong('Tiếp nhận hàng hoàn và nhập kho sản phẩm đạt chuẩn thành công!')
    moModalHoan.value = false
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi tiếp nhận hàng hoàn')
  } finally {
    dangXuLyHoan.value = false
  }
}

function moFormHuy(don) {
  donHangCanHuy.value = don
  lyDoHuy.value = ''
  moModalHuy.value = true
}

async function thucHienHuyDon() {
  if (!donHangCanHuy.value) return
  if (!lyDoHuy.value.trim()) {
    alert('Vui lòng ghi rõ lý do hủy đơn (Quy tắc BR-018)')
    return
  }

  dangXuLyHuy.value = true
  try {
    await goiApi(`/quan-tri/don-hang/${donHangCanHuy.value.id}/huy`, {
      method: 'PUT',
      body: JSON.stringify({ lyDo: lyDoHuy.value.trim() }),
    })
    baoThanhCong('Hủy đơn hàng thành công! Số lượng tồn kho đã được hoàn trả an toàn.')
    moModalHuy.value = false
    taiDanhSachDonHang()
  } catch (err) {
    alert(err.message || 'Lỗi khi hủy đơn hàng')
  } finally {
    dangXuLyHuy.value = false
  }
}

function layMauTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'badge-cho-xac-nhan'
    case 'DANG_CHUAN_BI': return 'badge-dang-chuan-bi'
    case 'DANG_GIAO': return 'badge-dang-giao'
    case 'GIAO_THANH_CONG': return 'badge-giao-thanh-cong'
    case 'GIAO_THAT_BAI': return 'badge-giao-that-bai'
    case 'CHO_HOAN_HANG': return 'badge-cho-hoan-hang'
    case 'DA_HOAN_HANG': return 'badge-da-hoan-hang'
    case 'DA_HUY': return 'badge-da-huy'
    default: return 'badge-mac-dinh'
  }
}

function layTenTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN': return 'Chờ xác nhận'
    case 'DANG_CHUAN_BI': return 'Đang đóng gói'
    case 'DANG_GIAO': return 'Đang giao COD'
    case 'GIAO_THANH_CONG': return 'Giao thành công'
    case 'GIAO_THAT_BAI': return 'Giao thất bại'
    case 'CHO_HOAN_HANG': return 'Chờ hoàn về kho'
    case 'DA_HOAN_HANG': return 'Đã nhập hoàn kho'
    case 'DA_HUY': return 'Đã hủy đơn'
    default: return trangThai || 'Chưa xác định'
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
  // Đồng bộ theme
  if (typeof document !== 'undefined') {
    cheDoToi.value = document.documentElement.getAttribute('data-theme') === 'dark'
  }
  taiDanhSachDonHang()
})
</script>

<template>
  <div class="bo-cuc-quan-tri d-flex min-vh-100">
    <!-- ============================================================
         SIDEBAR ĐIỀU HÀNH CHUYÊN NGHIỆP (ENTERPRISE SIDEBAR)
         ============================================================ -->
    <aside
      class="thanh-dieu-huong-sidebar d-flex flex-column flex-shrink-0"
      :class="{
        'thu-gon': thuGonSidebar,
        'mo-mobile': moSidebarMobile,
        'chuyen-canh-hien-ra': vuaChuyenVao,
      }"
      style="--thu-tu: 0;"
    >
      <!-- Khối Thương Hiệu & Logo Portal -->
      <div class="dau-sidebar p-3 border-bottom d-flex align-items-center justify-content-between">
        <RouterLink to="/" class="d-flex align-items-center gap-2 text-decoration-none text-white overflow-hidden">
          <div class="bieu-tuong-portal p-2 rounded-3 bg-success text-white shadow-sm flex-shrink-0">
            <Sparkles :size="20" />
          </div>
          <div v-show="!thuGonSidebar" class="khoi-ten-portal">
            <strong class="d-block text-white fs-6 fw-bold lh-1">NutriDaLat</strong>
            <small class="text-white-50 extra-small tracking-wider text-uppercase">Portal Quản Trị</small>
          </div>
        </RouterLink>

        <button
          type="button"
          class="btn btn-sm btn-link text-white-50 p-1 d-none d-lg-block nut-toggle-sidebar"
          title="Thu gọn / Mở rộng Sidebar"
          @click="thuGonSidebar = !thuGonSidebar"
        >
          <component :is="thuGonSidebar ? ChevronRight : ChevronLeft" :size="18" />
        </button>

        <button
          type="button"
          class="btn btn-sm btn-link text-white-50 p-1 d-lg-none"
          @click="moSidebarMobile = false"
        >
          <X :size="20" />
        </button>
      </div>

      <!-- Thẻ Thông Tin Tài Khoản / Quyền Hạn -->
      <div v-show="!thuGonSidebar" class="the-vai-tro-sidebar px-3 py-3 mx-2 my-2 rounded-3 border">
        <div class="d-flex align-items-center gap-2 mb-2">
          <div class="avatar-vien-vang text-white rounded-circle p-1">
            <User :size="18" />
          </div>
          <div class="overflow-hidden">
            <strong class="d-block text-white small text-truncate">
              {{ xacThucStore.nguoiDung?.hoTen || 'Quản trị viên' }}
            </strong>
            <span
              class="badge px-2 py-0 extra-small fw-semibold"
              :class="laKenhAdmin ? 'bg-danger text-white' : 'bg-success text-white'"
            >
              {{ laKenhAdmin ? 'QUẢN TRỊ VIÊN' : 'NHÂN VIÊN KHO' }}
            </span>
          </div>
        </div>
        <small class="text-white-50 d-block extra-small">
          Quyền: {{ xacThucStore.nguoiDung?.vaiTros?.join(', ') || 'ADMIN' }}
        </small>
      </div>

      <!-- Danh Sách Các Phân Hệ (Navigation Menu) -->
      <nav class="danh-sach-menu-sidebar flex-grow-1 px-2 py-2 overflow-auto">
        <ul class="nav nav-pills flex-column gap-1 list-unstyled mb-0">
          <li v-for="item in danhSachMenu" :key="item.ma" class="nav-item">
            <button
              type="button"
              class="nav-link w-100 d-flex align-items-center gap-3 py-2 px-3 rounded-3 text-start border-0 position-relative"
              :class="{
                'active-menu': tabHienTai === item.ma,
                'menu-thu-gon justify-content-center px-2': thuGonSidebar,
              }"
              :title="item.ten"
              @click="chuyenTab(item.ma)"
            >
              <component :is="item.icon" :size="19" class="flex-shrink-0 icon-menu" />
              <span v-show="!thuGonSidebar" class="ten-menu fw-medium text-truncate">
                {{ item.ten }}
              </span>

              <!-- Badge số lượng đơn chờ nếu có -->
              <span
                v-if="item.badge === 'orders' && soDonChoXacNhan > 0"
                class="badge rounded-pill bg-warning text-dark ms-auto extra-small badge-pulse-warning"
                :title="`${soDonChoXacNhan} đơn chờ xác nhận`"
              >
                {{ soDonChoXacNhan }}
              </span>
            </button>
          </li>
        </ul>
      </nav>

      <!-- Khối Chân Sidebar: Dark mode, Về Website, Đăng xuất -->
      <div class="chan-sidebar p-3 border-top d-flex flex-column gap-2">
        <div class="d-flex align-items-center justify-content-between gap-2">
          <!-- Toggle Sáng / Tối -->
          <button
            type="button"
            class="btn btn-sm nut-phu-sidebar d-inline-flex align-items-center gap-2 flex-grow-1 justify-content-center"
            title="Đổi giao diện Sáng / Tối"
            @click="toggleTheme"
          >
            <component :is="cheDoToi ? Sun : Moon" :size="16" />
            <span v-show="!thuGonSidebar" class="extra-small">{{ cheDoToi ? 'Giao diện Sáng' : 'Giao diện Tối' }}</span>
          </button>

          <!-- Xem Website Cửa Hàng -->
          <RouterLink
            to="/"
            class="btn btn-sm nut-phu-sidebar p-2"
            title="Về Website Khách Hàng"
            target="_blank"
          >
            <ExternalLink :size="16" />
          </RouterLink>
        </div>

        <button
          type="button"
          class="btn btn-sm btn-outline-danger d-inline-flex align-items-center justify-content-center gap-2 w-100 py-2"
          @click="dangXuat"
        >
          <LogOut :size="16" />
          <span v-show="!thuGonSidebar">Đăng xuất ca làm</span>
        </button>
      </div>
    </aside>

    <!-- Lớp phủ màn mờ trên Mobile -->
    <div
      v-if="moSidebarMobile"
      class="lop-phu-sidebar-mobile d-lg-none"
      @click="moSidebarMobile = false"
    ></div>

    <!-- ============================================================
         VÙNG NỘI DUNG CHÍNH & TOPBAR ĐIỀU HÀNH
         ============================================================ -->
    <div class="khung-chinh-portal flex-grow-1 d-flex flex-column min-vh-100 overflow-hidden">
      <!-- TOPBAR ĐIỀU HÀNH -->
      <header
        class="topbar-portal d-flex align-items-center justify-content-between px-3 px-lg-4 py-2 border-bottom sticky-top"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 1;"
      >
        <div class="d-flex align-items-center gap-3">
          <button
            type="button"
            class="btn btn-sm btn-outline-secondary d-lg-none p-2"
            @click="moSidebarMobile = true"
          >
            <Menu :size="18" />
          </button>

          <div class="d-none d-sm-block">
            <span class="text-muted extra-small">NutriDaLat Workspace /</span>
            <strong class="d-block text-dark small text-capitalize">
              {{ danhSachMenu.find((m) => m.ma === tabHienTai)?.ten || 'Quản trị' }}
            </strong>
          </div>
        </div>

        <!-- Các huy hiệu trạng thái nhanh & Tác vụ đỉnh -->
        <div class="d-flex align-items-center gap-2 flex-wrap">
          <!-- Chip lọc nhanh đơn chờ xác nhận -->
          <button
            type="button"
            class="btn btn-sm rounded-pill chip-trang-thai d-inline-flex align-items-center gap-1 py-1 px-3"
            :class="soDonChoXacNhan > 0 ? 'chip-canh-bao' : 'chip-binh-thuong'"
            @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
          >
            <span class="cham-trang-thai bg-warning"></span>
            <span class="small">Chờ gọi điện: <strong>{{ soDonChoXacNhan }}</strong></span>
          </button>

          <!-- Chip đơn đang giao COD -->
          <button
            type="button"
            class="btn btn-sm rounded-pill chip-trang-thai d-inline-flex align-items-center gap-1 py-1 px-3 d-none d-md-inline-flex"
            @click="locTheoTrangThaiNhanh('DANG_GIAO')"
          >
            <span class="cham-trang-thai bg-primary"></span>
            <span class="small">Đang giao COD: <strong>{{ soDonDangGiao }}</strong></span>
          </button>

          <!-- Nút Làm mới -->
          <button
            type="button"
            class="btn btn-sm btn-outline-secondary d-inline-flex align-items-center gap-1 px-3 py-1-5 rounded-pill"
            title="Làm mới dữ liệu từ máy chủ"
            @click="taiDanhSachDonHang"
          >
            <RefreshCw :size="15" :class="{ 'spin-anim': dangTai }" />
            <span class="d-none d-sm-inline">Làm mới</span>
          </button>
        </div>
      </header>

      <!-- VÙNG NỘI DUNG NẰM DƯỚI TOPBAR -->
      <main
        class="vung-noi-dung-cuon flex-grow-1 p-3 p-lg-4 overflow-auto"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 2;"
      >
        <!-- Toast Thông Báo Thành Công -->
        <Transition name="fade">
          <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center gap-2 shadow-sm card-bo-goc mb-4">
            <CheckCircle2 :size="20" class="text-success flex-shrink-0" />
            <div class="fw-medium">{{ thongBaoThanhCong }}</div>
          </div>
        </Transition>

        <!-- Toast Lỗi Kết Nối -->
        <Transition name="fade">
          <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center gap-2 shadow-sm card-bo-goc mb-4">
            <AlertCircle :size="20" class="text-danger flex-shrink-0" />
            <div>{{ thongBaoLoi }}</div>
          </div>
        </Transition>

        <!-- ============================================================
             TAB 1: TỔNG QUAN VẬN HÀNH (DASHBOARD EXECUTIVE)
             ============================================================ -->
        <div v-if="tabHienTai === 'tong-quan'" class="tab-tong-quan">
          <!-- 4 Thẻ KPI Điều Hành Doanh Thu & Đơn Hàng -->
          <div class="row g-3 mb-4">
            <!-- KPI 1: Doanh thu thực nhận COD -->
            <div class="col-12 col-sm-6 col-xl-3">
              <div class="card the-kpi-dashboard border-0 shadow-sm p-3 card-bo-goc h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <span class="text-muted small fw-medium">Doanh Thu Thu Tiền COD</span>
                  <div class="icon-kpi bg-success-subtle text-success p-2 rounded-3">
                    <DollarSign :size="22" />
                  </div>
                </div>
                <div class="h3 fw-bold text-success mb-1">
                  {{ dinhDangTienVnd(tongDoanhThuUocTinh) }}
                </div>
                <div class="d-flex align-items-center gap-1 extra-small text-muted">
                  <span class="text-success fw-bold d-inline-flex align-items-center">
                    <ArrowUpRight :size="14" /> 100%
                  </span>
                  <span>Tiền mặt khi giao tận tay</span>
                </div>
              </div>
            </div>

            <!-- KPI 2: Tổng số đơn hàng -->
            <div class="col-12 col-sm-6 col-xl-3">
              <div class="card the-kpi-dashboard border-0 shadow-sm p-3 card-bo-goc h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <span class="text-muted small fw-medium">Tổng Đơn Hàng Đã Đặt</span>
                  <div class="icon-kpi bg-primary-subtle text-primary p-2 rounded-3">
                    <Package :size="22" />
                  </div>
                </div>
                <div class="h3 fw-bold text-dark mb-1">
                  {{ tongSoDon }}
                </div>
                <div class="d-flex align-items-center gap-1 extra-small text-muted">
                  <span>{{ soDonHoanThanh }} đơn đã phát thành công</span>
                </div>
              </div>
            </div>

            <!-- KPI 3: Đơn chờ gọi xác nhận -->
            <div class="col-12 col-sm-6 col-xl-3">
              <div class="card the-kpi-dashboard border-0 shadow-sm p-3 card-bo-goc h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <span class="text-muted small fw-medium">Đơn Cần Gọi Xác Nhận</span>
                  <div class="icon-kpi bg-warning-subtle text-warning-emphasis p-2 rounded-3">
                    <Phone :size="22" />
                  </div>
                </div>
                <div class="h3 fw-bold text-warning mb-1">
                  {{ soDonChoXacNhan }}
                </div>
                <div class="d-flex align-items-center gap-1 extra-small text-muted">
                  <span class="text-warning fw-bold">BR-017</span>
                  <span>Cần gọi trong 24h trước khi đóng gói</span>
                </div>
              </div>
            </div>

            <!-- KPI 4: Đang vận chuyển bưu tá -->
            <div class="col-12 col-sm-6 col-xl-3">
              <div class="card the-kpi-dashboard border-0 shadow-sm p-3 card-bo-goc h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <span class="text-muted small fw-medium">Đang Vận Chuyển COD</span>
                  <div class="icon-kpi bg-info-subtle text-info p-2 rounded-3">
                    <Truck :size="22" />
                  </div>
                </div>
                <div class="h3 fw-bold text-info mb-1">
                  {{ soDonDangGiao }}
                </div>
                <div class="d-flex align-items-center gap-1 extra-small text-muted">
                  <span>Bưu tá đang đồng kiểm với khách</span>
                </div>
              </div>
            </div>
          </div>

          <!-- QUY TRÌNH PIPELINE VẬN HÀNH ĐƠN HÀNG TRỰC QUAN (FLOW PIPELINE) -->
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4 bg-white">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <div>
                <h2 class="h6 fw-bold text-dark mb-1">Quy Trình Xử Lý Đơn Hàng & Tồn Kho (V2.1 REV2)</h2>
                <small class="text-muted">Nhấn vào từng bước để lọc danh sách đơn hàng tương ứng</small>
              </div>
              <button class="btn btn-sm btn-outline-success" @click="chuyenTab('don-hang')">
                Xem toàn bộ đơn
              </button>
            </div>

            <div class="row g-2 text-center">
              <div class="col">
                <div
                  class="the-pipeline p-3 rounded-3 border cursor-pointer"
                  :class="{ 'border-warning bg-warning-subtle': soDonChoXacNhan > 0 }"
                  @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
                >
                  <div class="extra-small text-muted text-uppercase fw-bold mb-1">Bước 1</div>
                  <strong class="d-block small text-dark mb-1">Chờ Xác Nhận</strong>
                  <span class="badge bg-warning text-dark fs-6">{{ soDonChoXacNhan }}</span>
                </div>
              </div>

              <div class="col">
                <div
                  class="the-pipeline p-3 rounded-3 border cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_CHUAN_BI')"
                >
                  <div class="extra-small text-muted text-uppercase fw-bold mb-1">Bước 2</div>
                  <strong class="d-block small text-dark mb-1">Đang Đóng Gói</strong>
                  <span class="badge bg-info text-dark fs-6">{{ soDonDangChuanBi }}</span>
                </div>
              </div>

              <div class="col">
                <div
                  class="the-pipeline p-3 rounded-3 border cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_GIAO')"
                >
                  <div class="extra-small text-muted text-uppercase fw-bold mb-1">Bước 3</div>
                  <strong class="d-block small text-dark mb-1">Đang Giao COD</strong>
                  <span class="badge bg-primary text-white fs-6">{{ soDonDangGiao }}</span>
                </div>
              </div>

              <div class="col">
                <div
                  class="the-pipeline p-3 rounded-3 border cursor-pointer"
                  @click="locTheoTrangThaiNhanh('GIAO_THANH_CONG')"
                >
                  <div class="extra-small text-muted text-uppercase fw-bold mb-1">Bước 4</div>
                  <strong class="d-block small text-dark mb-1">Giao Thành Công</strong>
                  <span class="badge bg-success text-white fs-6">{{ soDonHoanThanh }}</span>
                </div>
              </div>

              <div class="col">
                <div
                  class="the-pipeline p-3 rounded-3 border cursor-pointer"
                  @click="locTheoTrangThaiNhanh('CHO_HOAN_HANG')"
                >
                  <div class="extra-small text-muted text-uppercase fw-bold mb-1">Khép kín</div>
                  <strong class="d-block small text-dark mb-1">Hàng Hoàn Kho</strong>
                  <span class="badge bg-secondary text-white fs-6">
                    {{ danhSachDonHang.filter(d => ['CHO_HOAN_HANG', 'DA_HOAN_HANG'].includes(d.trangThai)).length }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <!-- DANH SÁCH ĐƠN HÀNG CẦN XỬ LÝ GẤP (ACTION LIST) -->
          <div class="card border-0 shadow-sm card-bo-goc p-4 mb-4 bg-white">
            <div class="d-flex align-items-center justify-content-between mb-3">
              <div class="d-flex align-items-center gap-2">
                <AlertTriangle :size="20" class="text-warning" />
                <h2 class="h6 fw-bold text-dark mb-0">Đơn Hàng Cần Liên Hệ & Xử Lý Ưu Tiên</h2>
              </div>
              <span class="badge bg-light text-dark">{{ donHangUuTien.length }} đơn cần hành động</span>
            </div>

            <div v-if="donHangUuTien.length === 0" class="text-center py-4 text-muted small">
              <CheckCircle2 :size="32" class="text-success mb-2 d-block mx-auto" />
              Tất cả đơn hàng đã được gọi xác nhận và xử lý đầy đủ! Không có đơn tồn đọng.
            </div>

            <div v-else class="table-responsive">
              <table class="table table-hover align-middle mb-0 small">
                <thead class="table-light">
                  <tr>
                    <th>Mã Đơn</th>
                    <th>Khách Hàng & SĐT</th>
                    <th>Địa Chỉ Nhận</th>
                    <th class="text-end">Thu COD</th>
                    <th class="text-center">Trạng Thái</th>
                    <th class="text-center">Hành Động Ngay</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="don in donHangUuTien" :key="don.id">
                    <td>
                      <strong class="text-success font-monospace">{{ don.maDonHang }}</strong>
                    </td>
                    <td>
                      <div class="fw-bold">{{ don.hoTenNguoiNhan }}</div>
                      <a :href="`tel:${don.soDienThoai}`" class="text-decoration-none text-success small d-inline-flex align-items-center gap-1">
                        <Phone :size="12" />
                        <span>{{ don.soDienThoai }}</span>
                      </a>
                    </td>
                    <td class="text-muted text-truncate" style="max-width: 200px;">
                      {{ don.diaChiChiTiet }}, {{ don.tenTinhThanh }}
                    </td>
                    <td class="text-end fw-bold text-dark">
                      {{ dinhDangTienVnd(don.tongCod) }}
                    </td>
                    <td class="text-center">
                      <span class="badge rounded-pill px-2 py-1" :class="layMauTrangThai(don.trangThai)">
                        {{ layTenTrangThai(don.trangThai) }}
                      </span>
                    </td>
                    <td class="text-center">
                      <div class="d-inline-flex gap-1">
                        <button
                          v-if="don.trangThai === 'CHO_XAC_NHAN'"
                          class="btn btn-sm btn-success py-1 px-2 btn-shine"
                          style="font-size: 0.72rem;"
                          @click="xacNhanDon(don.id)"
                        >
                          Xác nhận trừ tồn
                        </button>
                        <button
                          class="btn btn-sm btn-outline-secondary py-1 px-2"
                          style="font-size: 0.72rem;"
                          @click="xemChiTiet(don.id)"
                        >
                          Chi tiết
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- ============================================================
             TAB 2: QUẢN LÝ ĐƠN HÀNG & VẬN HÀNH COD (ORDERS MANAGEMENT)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'don-hang'" class="tab-don-hang">
          <!-- Thanh công cụ tìm kiếm và lọc trạng thái -->
          <div class="card border-0 shadow-sm card-bo-goc p-3 mb-4 bg-white">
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
                  <option value="">Tất cả trạng thái ({{ tongSoDon }})</option>
                  <option value="CHO_XAC_NHAN">Chờ xác nhận ({{ soDonChoXacNhan }})</option>
                  <option value="DANG_CHUAN_BI">Đang chuẩn bị ({{ soDonDangChuanBi }})</option>
                  <option value="DANG_GIAO">Đang giao COD ({{ soDonDangGiao }})</option>
                  <option value="GIAO_THANH_CONG">Giao thành công ({{ soDonHoanThanh }})</option>
                  <option value="GIAO_THAT_BAI">Giao thất bại</option>
                  <option value="CHO_HOAN_HANG">Chờ hoàn hàng</option>
                  <option value="DA_HOAN_HANG">Đã hoàn hàng</option>
                  <option value="DA_HUY">Đã hủy</option>
                </select>
              </div>
            </div>
          </div>

          <!-- Bảng danh sách đơn hàng -->
          <div class="card border-0 shadow-sm card-bo-goc overflow-hidden bg-white">
            <div class="table-responsive">
              <table class="table table-hover align-middle mb-0">
                <thead class="table-light small">
                  <tr>
                    <th>Mã đơn hàng</th>
                    <th>Người nhận & SĐT</th>
                    <th>Địa chỉ giao hàng</th>
                    <th class="text-end">Tổng thu COD</th>
                    <th class="text-center">Trạng thái</th>
                    <th class="text-center">Thời gian đặt</th>
                    <th class="text-center" style="min-width: 200px;">Thao tác nghiệp vụ</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="dangTai">
                    <td colspan="7" class="text-center py-5">
                      <div class="spinner-border spinner-border-sm text-success" role="status"></div>
                      <span class="ms-2 small text-muted">Đang tải danh sách đơn hàng...</span>
                    </td>
                  </tr>
                  <tr v-else-if="danhSachDonHang.length === 0">
                    <td colspan="7" class="text-center py-5 text-muted">
                      Không tìm thấy đơn hàng nào phù hợp với bộ lọc.
                    </td>
                  </tr>
                  <tr v-for="don in danhSachDonHang" :key="don.id">
                    <td>
                      <div class="d-flex align-items-center gap-1">
                        <strong class="text-success font-monospace">{{ don.maDonHang }}</strong>
                        <button
                          type="button"
                          class="btn btn-sm btn-link text-muted p-0"
                          title="Sao chép mã đơn"
                          @click="saoChepMaDon(don.maDonHang)"
                        >
                          <component :is="daSaoChepMa === don.maDonHang ? Check : Copy" :size="13" class="text-success" />
                        </button>
                      </div>
                    </td>
                    <td>
                      <div class="fw-bold">{{ don.hoTenNguoiNhan }}</div>
                      <a :href="`tel:${don.soDienThoai}`" class="text-decoration-none text-muted small d-inline-flex align-items-center gap-1">
                        <Phone :size="12" />
                        <span>{{ don.soDienThoai }}</span>
                      </a>
                    </td>
                    <td class="small text-muted" style="max-width: 240px;">
                      {{ don.diaChiChiTiet }}, {{ don.tenPhuongXa }}, {{ don.tenTinhThanh }}
                    </td>
                    <td class="text-end fw-bold text-dark">
                      {{ dinhDangTienVnd(don.tongCod) }}
                    </td>
                    <td class="text-center">
                      <span class="badge rounded-pill px-3 py-1-5" :class="layMauTrangThai(don.trangThai)">
                        {{ layTenTrangThai(don.trangThai) }}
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
                          class="btn btn-sm btn-success py-1 px-2 btn-shine"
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

                        <!-- Giao thất bại (DANG_GIAO -> GIAO_THAT_BAI) -->
                        <button
                          v-if="don.trangThai === 'DANG_GIAO' && xacThucStore.coQuyen('DON_HANG_XU_LY_GIAO_THAT_BAI')"
                          type="button"
                          class="btn btn-sm btn-outline-warning text-dark py-1 px-2"
                          style="font-size: 0.72rem;"
                          @click="ghiNhanGiaoThatBai(don.id)"
                        >
                          Thất bại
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

        <!-- ============================================================
             TAB 3: KHO HÀNG & BIẾN THỂ (INVENTORY & PRODUCT MANAGEMENT)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'kho-san-pham'" class="tab-kho-san-pham">
          <QuanLyKhoSanPhamTab />
        </div>

        <!-- ============================================================
             TAB 4: QUẢN LÝ VOUCHER & KHUYẾN MÃI
             ============================================================ -->
        <div v-else-if="tabHienTai === 'voucher'" class="tab-voucher">
          <QuanLyVoucherTab />
        </div>

        <!-- ============================================================
             TAB 5: BÁO CÁO DOANH THU & THỐNG KÊ
             ============================================================ -->
        <div v-else-if="tabHienTai === 'thong-ke'" class="tab-thong-ke">
          <BaoCaoThongKeTab />
        </div>

        <!-- ============================================================
             TAB 6: HỖ TRỢ CSKH TRỰC TUYẾN
             ============================================================ -->
        <div v-else-if="tabHienTai === 'chat'" class="tab-chat">
          <HoTroChatAdminTab />
        </div>

        <!-- ============================================================
             TAB 7: QUẢN LÝ TÀI KHOẢN NHÂN SỰ NỘI BỘ
             ============================================================ -->
        <div v-else-if="tabHienTai === 'tai-khoan'" class="tab-tai-khoan">
          <QuanLyTaiKhoanTab />
        </div>

        <!-- ============================================================
             TAB 8: MA TRẬN PHÂN QUYỀN RBAC (33 QUYỀN)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'phan-quyen'" class="tab-phan-quyen">
          <QuanLyPhanQuyenTab />
        </div>
      </main>
    </div>

    <!-- ============================================================
         MODAL CHI TIẾT ĐƠN HÀNG & IN PHIẾU GIAO HÀNG
         ============================================================ -->
    <div
      v-if="moModalChiTiet"
      class="modal fade show d-block"
      tabindex="-1"
      style="background-color: rgba(0, 0, 0, 0.6); backdrop-filter: blur(6px);"
    >
      <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
        <div class="modal-content card-bo-goc p-4 border-0 shadow-2xl">
          <div class="d-flex align-items-center justify-content-between pb-3 border-bottom mb-3 d-print-none">
            <div>
              <h2 class="h5 fw-bold text-success mb-0 d-flex align-items-center gap-2">
                <Package :size="20" />
                <span>Chi tiết đơn hàng: {{ donHangChiTiet?.maDonHang }}</span>
              </h2>
              <span class="badge mt-1" :class="layMauTrangThai(donHangChiTiet?.trangThai)">
                {{ layTenTrangThai(donHangChiTiet?.trangThai) }}
              </span>
            </div>
            <div class="d-flex align-items-center gap-2">
              <button
                type="button"
                class="btn btn-sm btn-outline-success d-inline-flex align-items-center gap-1"
                @click="inHoaDon()"
              >
                <Printer :size="15" />
                <span>In Phiếu COD</span>
              </button>
              <button type="button" class="btn-close" @click="moModalChiTiet = false"></button>
            </div>
          </div>

          <div v-if="dangTaiChiTiet" class="text-center py-5">
            <div class="spinner-border text-success"></div>
            <p class="text-muted small mt-2">Đang tải dữ liệu chi tiết...</p>
          </div>

          <div v-else-if="donHangChiTiet">
            <!-- Thông tin người nhận -->
            <div class="p-3 bg-light card-bo-goc mb-3 small">
              <div class="row g-2">
                <div class="col-6"><strong>Người nhận:</strong> {{ donHangChiTiet.hoTenNguoiNhan }}</div>
                <div class="col-6"><strong>Số điện thoại:</strong> {{ donHangChiTiet.soDienThoai }}</div>
                <div class="col-12"><strong>Địa chỉ giao:</strong> {{ donHangChiTiet.diaChiChiTiet }}, {{ donHangChiTiet.tenPhuongXa }}, {{ donHangChiTiet.tenTinhThanh }}</div>
                <div class="col-12" v-if="donHangChiTiet.ghiChuGiaoHang">
                  <strong>Ghi chú đơn:</strong> <span class="fst-italic">"{{ donHangChiTiet.ghiChuGiaoHang }}"</span>
                </div>
              </div>
            </div>

            <!-- Dòng sản phẩm -->
            <h3 class="h6 fw-bold mb-2">Danh sách đặc sản đóng gói:</h3>
            <table class="table table-bordered small align-middle mb-3">
              <thead class="table-light">
                <tr>
                  <th>Tên đặc sản & Biến thể</th>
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
                  <td class="text-center font-monospace">{{ item.sku }}</td>
                  <td class="text-center fw-bold">{{ item.soLuong }}</td>
                  <td class="text-end">{{ dinhDangTienVnd(item.donGia) }}</td>
                  <td class="text-end fw-bold text-success">{{ dinhDangTienVnd(item.thanhTien) }}</td>
                </tr>
              </tbody>
            </table>

            <!-- Tóm tắt chi phí & COD -->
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
                <span class="text-muted">Phí vận chuyển bưu tá:</span>
                <span class="fw-bold">{{ dinhDangTienVnd(donHangChiTiet.phiVanChuyen) }}</span>
              </div>
              <div class="d-flex justify-content-between pt-2 border-top fs-6">
                <span class="fw-bold text-dark">Tổng tiền COD thu bưu tá:</span>
                <span class="fw-bold text-success fs-5">{{ dinhDangTienVnd(donHangChiTiet.tongCod) }}</span>
              </div>
              <div class="mt-2 pt-2 border-top d-flex justify-content-between text-muted extra-small">
                <span>Hình thức: <strong>Thanh toán khi nhận hàng (COD)</strong></span>
                <span>Trạng thái tiền: <strong class="badge bg-secondary">{{ donHangChiTiet.trangThaiThanhToan || 'CHUA_THANH_TOAN' }}</strong></span>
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
                <span class="text-muted extra-small">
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
      style="background-color: rgba(0, 0, 0, 0.6); backdrop-filter: blur(6px);"
    >
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content card-bo-goc p-4 border-0 shadow-2xl">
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
      style="background-color: rgba(0, 0, 0, 0.6); backdrop-filter: blur(6px);"
    >
      <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content card-bo-goc p-4 border-0 shadow-2xl">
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

    <!-- Vùng In Phiếu Xuất Kho & Giao Hàng (Chỉ hiển thị khi in) -->
    <div v-if="donHangChiTiet" id="vung-in-hoa-don-admin" class="d-none d-print-block p-4">
      <div class="border-bottom pb-3 mb-3 d-flex justify-content-between align-items-center">
        <div>
          <h2 class="h4 fw-bold text-success mb-1">NUTRIDALAT SPECIALTIES</h2>
          <div class="small text-muted">Kho hàng: Phường 10, TP. Đà Lạt, Tỉnh Lâm Đồng</div>
          <div class="small text-muted">Hotline: 0388.880.701 | Website: nutridalat.vn</div>
        </div>
        <div class="text-end">
          <h3 class="h5 fw-bold mb-1">PHIẾU XUẤT KHO & GIAO HÀNG COD</h3>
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
            <strong>Hình thức:</strong> Thanh toán khi nhận hàng (COD)<br />
            <strong>Chính sách:</strong> Cho phép đồng kiểm 100% trước thanh toán<br />
            <strong>Ghi chú:</strong> {{ donHangChiTiet.ghiChuGiaoHang || 'Không có' }}
          </div>
        </div>
      </div>

      <table class="table table-bordered small align-middle mb-3">
        <thead class="table-light">
          <tr>
            <th style="width: 40px;">STT</th>
            <th>Tên đặc sản & Quy cách</th>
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
            <td colspan="4" class="text-end text-danger">Giảm giá voucher:</td>
            <td class="text-end text-danger">-{{ dinhDangTienVnd(donHangChiTiet.tienGiamGia) }}</td>
          </tr>
          <tr>
            <td colspan="4" class="text-end">Phí giao hàng:</td>
            <td class="text-end">{{ dinhDangTienVnd(donHangChiTiet.phiVanChuyen) }}</td>
          </tr>
          <tr class="fw-bold fs-6">
            <td colspan="4" class="text-end text-success">TỔNG THU TIỀN MẶT (COD):</td>
            <td class="text-end text-success">{{ dinhDangTienVnd(donHangChiTiet.tongCod) }}</td>
          </tr>
        </tfoot>
      </table>

      <div class="row text-center mt-4 pt-3 small">
        <div class="col-4">
          <p class="fw-bold mb-4">Người lập phiếu</p>
          <p class="text-muted">(Ký, họ tên)</p>
        </div>
        <div class="col-4">
          <p class="fw-bold mb-4">Bưu tá giao hàng</p>
          <p class="text-muted">(Ký, họ tên)</p>
        </div>
        <div class="col-4">
          <p class="fw-bold mb-4">Khách nhận hàng</p>
          <p class="text-muted">(Đã đồng kiểm đủ)</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ============================================================
   BỐ CỤC CHUẨN ENTERPRISE SIDEBAR CHO NUTRIDALAT PORTAL
   ============================================================ */
.bo-cuc-quan-tri {
  background-color: var(--mau-kem-sang);
  color: var(--mau-chu-chinh);
}

/* SIDEBAR */
.thanh-dieu-huong-sidebar {
  width: 270px;
  background-color: #15261d;
  color: #d1dfd6;
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  transition: width 0.3s cubic-bezier(0.16, 1, 0.3, 1), transform 0.3s ease;
  z-index: 1040;
}

.thanh-dieu-huong-sidebar.thu-gon {
  width: 78px;
}

.dau-sidebar {
  height: 65px;
}

.bieu-tuong-portal {
  background: linear-gradient(135deg, var(--mau-xanh-thong) 0%, var(--mau-xanh-dam) 100%);
  border: 1px solid rgba(229, 169, 60, 0.4);
}

.the-vai-tro-sidebar {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.08) !important;
}

.avatar-vien-vang {
  background-color: #244f38;
  border: 1.5px solid var(--mau-vang-da-quy);
}

/* MENU ITEMS */
.danh-sach-menu-sidebar .nav-link {
  color: #a7baaeff;
  transition: all 0.2s ease;
}

.danh-sach-menu-sidebar .nav-link:hover {
  background-color: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}

.danh-sach-menu-sidebar .nav-link.active-menu {
  background: linear-gradient(135deg, var(--mau-xanh-thong) 0%, #1a3e2b 100%);
  color: #ffffff;
  font-weight: 700;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.25);
  border: 1px solid rgba(229, 169, 60, 0.3);
}

.danh-sach-menu-sidebar .nav-link.active-menu .icon-menu {
  color: var(--mau-vang-da-quy);
}

.nut-phu-sidebar {
  background: rgba(255, 255, 255, 0.06);
  color: #d1dfd6;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--bo-goc-nho);
}

.nut-phu-sidebar:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

/* TOPBAR */
.topbar-portal {
  height: 65px;
  background-color: #ffffff;
  border-color: var(--mau-vien) !important;
  z-index: 1020;
}

/* CHIPS */
.chip-trang-thai {
  border: 1px solid var(--mau-vien);
  background-color: #ffffff;
  transition: all 0.2s ease;
}

.chip-trang-thai:hover {
  background-color: var(--mau-kem-sang);
}

.chip-canh-bao {
  border-color: rgba(229, 169, 60, 0.5);
  background-color: #fff9ed;
}

.cham-trang-thai {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

/* CARDS & THEME */
.card-bo-goc {
  border-radius: var(--bo-goc-vua);
}

.extra-small {
  font-size: 0.75rem;
}

.nut-chinh {
  background-color: var(--mau-xanh-thong);
  border-color: var(--mau-xanh-thong);
  color: #ffffff;
}

.nut-chinh:hover:not(:disabled) {
  background-color: var(--mau-xanh-dam);
  color: #ffffff;
}

/* BADGES TRẠNG THÁI CÓ ÁNH SÁNG */
.badge-cho-xac-nhan {
  background-color: #fff3cd;
  color: #856404;
  border: 1px solid #ffeeba;
}

.badge-dang-chuan-bi {
  background-color: #cff4fc;
  color: #055160;
  border: 1px solid #b6effb;
}

.badge-dang-giao {
  background-color: #cfe2ff;
  color: #084298;
  border: 1px solid #b6d4fe;
}

.badge-giao-thanh-cong {
  background-color: #d1e7dd;
  color: #0f5132;
  border: 1px solid #badbcc;
}

.badge-giao-that-bai {
  background-color: #f8d7da;
  color: #842029;
  border: 1px solid #f5c2c7;
}

.badge-cho-hoan-hang {
  background-color: #fff3cd;
  color: #664d03;
  border: 1px solid #ffecb5;
}

.badge-da-hoan-hang {
  background-color: #212529;
  color: #f8f9fa;
}

.badge-da-huy {
  background-color: #e2e3e5;
  color: #41464b;
}

.badge-mac-dinh {
  background-color: #e9ecef;
  color: #495057;
}

/* HIỆU ỨNG NHẤP NHÁY DỊU CẢNH BÁO CHO ĐƠN CHỜ */
.badge-pulse-warning {
  animation: pulseCanhBao 2s infinite ease-in-out;
}

@keyframes pulseCanhBao {
  0% { transform: scale(1); box-shadow: 0 0 0 0 rgba(229, 169, 60, 0.7); }
  50% { transform: scale(1.05); box-shadow: 0 0 0 6px rgba(229, 169, 60, 0); }
  100% { transform: scale(1); box-shadow: 0 0 0 0 rgba(229, 169, 60, 0); }
}

.spin-anim {
  animation: xoayVong 0.8s linear infinite;
}

@keyframes xoayVong {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.the-pipeline {
  background-color: #ffffff;
  transition: all 0.25s ease;
}

.the-pipeline:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.cursor-pointer {
  cursor: pointer;
}

.max-h-160 {
  max-height: 160px;
}

/* MOBILE RESPONSIVE SIDEBAR */
@media (max-width: 991.98px) {
  .thanh-dieu-huong-sidebar {
    position: fixed;
    top: 0;
    left: 0;
    bottom: 0;
    transform: translateX(-100%);
  }

  .thanh-dieu-huong-sidebar.mo-mobile {
    transform: translateX(0);
  }

  .lop-phu-sidebar-mobile {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.5);
    backdrop-filter: blur(4px);
    z-index: 1030;
  }
}

/* ============================================================
   HIỆU ỨNG TRƯỢT VÀO SO LE KHI CHUYỂN CẢNH ĐĂNG NHẬP THÀNH CÔNG
   Chuẩn mẫu đã duyệt: translateX(65px), blur(7px) -> 0, cubic-bezier(.2,.7,.2,1)
   ============================================================ */
.chuyen-canh-hien-ra {
  animation: truotVaoSoLe 0.65s cubic-bezier(0.2, 0.7, 0.2, 1) both;
  animation-delay: calc(140ms + 75ms * var(--thu-tu, 0));
}

@keyframes truotVaoSoLe {
  0% {
    opacity: 0;
    transform: translateX(65px);
    filter: blur(7px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
    filter: blur(0);
  }
}

/* ============================================================
   CHẾ ĐỘ TỐI (DARK MODE) DỊU MẮT — PHONG CÁCH ĐÊM CAO NGUYÊN ĐÀ LẠT
   ============================================================ */
:global([data-theme="dark"]) .topbar-portal {
  background-color: #1a271f !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme="dark"]) .topbar-portal .text-dark {
  color: #e6ede8 !important;
}

:global([data-theme="dark"]) .chip-trang-thai {
  background-color: #1f2c24 !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e6ede8 !important;
}

:global([data-theme="dark"]) .chip-canh-bao {
  border-color: rgba(229, 169, 60, 0.4) !important;
  background-color: rgba(229, 169, 60, 0.15) !important;
}

:global([data-theme="dark"]) .card,
:global([data-theme="dark"]) .the-kpi-dashboard,
:global([data-theme="dark"]) .the-pipeline,
:global([data-theme="dark"]) .bg-white {
  background-color: var(--mau-trang) !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: var(--mau-chu-chinh) !important;
}

:global([data-theme="dark"]) .modal-content {
  background-color: #1f2c24 !important;
  color: var(--mau-chu-chinh) !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

:global([data-theme="dark"]) .table {
  color: var(--mau-chu-chinh) !important;
}

:global([data-theme="dark"]) .table-light,
:global([data-theme="dark"]) .bg-light {
  background-color: #16221b !important;
  color: var(--mau-chu-chinh) !important;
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
