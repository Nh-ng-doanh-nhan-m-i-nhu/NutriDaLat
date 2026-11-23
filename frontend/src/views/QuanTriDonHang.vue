<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  LayoutDashboard,
  Package,
  Layers,
  Tag,
  TrendingUp,
  MessageSquare,
  Users,
  ShieldCheck,
  Search,
  Eye,
  Check,
  CheckCircle2,
  AlertCircle,
  AlertTriangle,
  RefreshCw,
  Clock,
  Printer,
  ChevronLeft,
  ChevronRight,
  Menu,
  X,
  ExternalLink,
  Sun,
  Moon,
  LogOut,
  DollarSign,
  Truck,
  Phone,
  RotateCcw,
  XCircle,
  Copy,
  ArrowRight,
  ArrowUpRight,
  Bell,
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

// Cấu trúc Menu Phân Nhóm Rõ Ràng (Design System)
const nhomMenu = computed(() => {
  return [
    {
      tieuDe: 'Vận Hành & Bán Hàng',
      items: [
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
      ],
    },
    {
      tieuDe: 'Tiếp Thị & Khách Hàng',
      items: [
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
      ],
    },
    ...(xacThucStore.laAdmin
      ? [
          {
            tieuDe: 'Quản Trị Hệ Thống',
            items: [
              {
                ma: 'tai-khoan',
                ten: 'Nhân Sự & Tài Khoản',
                icon: Users,
                badge: null,
              },
              {
                ma: 'phan-quyen',
                ten: 'Ma Trận Phân Quyền',
                icon: ShieldCheck,
                badge: null,
              },
            ],
          },
        ]
      : []),
  ]
})

// Danh sách phẳng để tra cứu tên tab
const danhSachMenu = computed(() => {
  return nhomMenu.value.flatMap((g) => g.items)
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

// Modal xác nhận thao tác nhanh
const moModalXacNhanThaoTac = ref(false)
const tieuDeXacNhan = ref('')
const noiDungXacNhan = ref('')
const hanhDongXacNhan = ref(null)

function moHopThoaiXacNhan(tieuDe, noiDung, callback) {
  tieuDeXacNhan.value = tieuDe
  noiDungXacNhan.value = noiDung
  hanhDongXacNhan.value = callback
  moModalXacNhanThaoTac.value = true
}

function thucThiXacNhan() {
  if (hanhDongXacNhan.value) {
    hanhDongXacNhan.value()
  }
  moModalXacNhanThaoTac.value = false
}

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
    thongBaoLoi.value = err.message || 'Không thể tải chi tiết đơn hàng'
  } finally {
    dangTaiChiTiet.value = false
  }
}

function yeuCauXacNhanDon(donHangId) {
  moHopThoaiXacNhan(
    'Xác Nhận Gọi Điện & Trừ Tồn Kho',
    'Bạn xác nhận đã gọi điện cho khách hàng và muốn tiến hành trừ tồn kho theo quy tắc BR-017 (khóa bi quan DB-T01)?',
    async () => {
      try {
        await goiApi(`/quan-tri/don-hang/${donHangId}/xac-nhan`, { method: 'PUT' })
        baoThanhCong('Xác nhận đơn hàng và trừ tồn kho thành công!')
        taiDanhSachDonHang()
      } catch (err) {
        thongBaoLoi.value = err.message || 'Lỗi khi xác nhận đơn hàng'
      }
    }
  )
}

function yeuCauBanGiaoShipper(donHangId) {
  moHopThoaiXacNhan(
    'Bàn Giao Vận Chuyển',
    'Xác nhận đã đóng gói đủ tem niêm phong và bàn giao kiện hàng cho đối tác vận chuyển phát COD?',
    async () => {
      try {
        await goiApi(`/quan-tri/don-hang/${donHangId}/ban-giao`, { method: 'PUT' })
        baoThanhCong('Bàn giao vận chuyển bưu tá thành công!')
        taiDanhSachDonHang()
      } catch (err) {
        thongBaoLoi.value = err.message || 'Lỗi khi bàn giao vận chuyển'
      }
    }
  )
}

function yeuCauGiaoThanhCong(donHangId) {
  moHopThoaiXacNhan(
    'Giao Hàng Thành Công',
    'Xác nhận bưu tá đã giao hàng thành công và thu đủ tiền mặt COD từ khách?',
    async () => {
      try {
        await goiApi(`/quan-tri/don-hang/${donHangId}/giao-thanh-cong`, { method: 'PUT' })
        baoThanhCong('Đã ghi nhận giao hàng thành công! Cửa sổ nhận xét 24h đã được kích hoạt cho khách.')
        taiDanhSachDonHang()
      } catch (err) {
        thongBaoLoi.value = err.message || 'Lỗi khi ghi nhận giao thành công'
      }
    }
  )
}

async function ghiNhanGiaoThatBai(donHangId) {
  const lyDo = 'Khách không nghe máy / Hẹn giao lại sau'
  try {
    await goiApi(`/quan-tri/don-hang/${donHangId}/giao-that-bai`, {
      method: 'PUT',
      body: JSON.stringify({ lyDo }),
    })
    baoThanhCong('Đã ghi nhận lần giao thất bại.')
    taiDanhSachDonHang()
  } catch (err) {
    thongBaoLoi.value = err.message || 'Lỗi khi ghi nhận'
  }
}

function yeuCauChuyenChoHoan(donHangId) {
  moHopThoaiXacNhan(
    'Chuyển Chờ Hoàn Hàng',
    'Chuyển đơn hàng sang trạng thái Chờ hoàn hàng về kho Đà Lạt sau các lần phát thất bại?',
    async () => {
      try {
        await goiApi(`/quan-tri/don-hang/${donHangId}/cho-hoan`, { method: 'PUT' })
        baoThanhCong('Đã chuyển đơn hàng sang trạng thái Chờ hoàn hàng.')
        taiDanhSachDonHang()
      } catch (err) {
        thongBaoLoi.value = err.message || 'Lỗi khi chuyển trạng thái'
      }
    }
  )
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
    thongBaoLoi.value = err.message || 'Không thể tải chi tiết dòng hàng hoàn'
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
    thongBaoLoi.value = err.message || 'Lỗi khi tiếp nhận hàng hoàn'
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
    thongBaoLoi.value = 'Vui lòng ghi rõ lý do hủy đơn (Quy tắc BR-018)'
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
    thongBaoLoi.value = err.message || 'Lỗi khi hủy đơn hàng'
  } finally {
    dangXuLyHuy.value = false
  }
}

// Styling Trạng Thái Theo Design System
function layMauTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN':
      return 'admin-badge-warning'
    case 'DANG_CHUAN_BI':
      return 'admin-badge-info'
    case 'DANG_GIAO':
      return 'admin-badge-purple'
    case 'GIAO_THANH_CONG':
      return 'admin-badge-success'
    case 'GIAO_THAT_BAI':
      return 'admin-badge-danger'
    case 'CHO_HOAN_HANG':
      return 'admin-badge-warning'
    case 'DA_HOAN_HANG':
      return 'admin-badge-neutral'
    case 'DA_HUY':
      return 'admin-badge-neutral'
    default:
      return 'admin-badge-neutral'
  }
}

function layMauDotTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN':
      return '#d97706'
    case 'DANG_CHUAN_BI':
      return '#0284c7'
    case 'DANG_GIAO':
      return '#7c3aed'
    case 'GIAO_THANH_CONG':
      return '#16a34a'
    case 'GIAO_THAT_BAI':
      return '#dc2626'
    case 'CHO_HOAN_HANG':
      return '#ea580c'
    case 'DA_HOAN_HANG':
      return '#64748b'
    case 'DA_HUY':
      return '#94a3b8'
    default:
      return '#94a3b8'
  }
}

function layTenTrangThai(trangThai) {
  switch (trangThai) {
    case 'CHO_XAC_NHAN':
      return 'Chờ xác nhận'
    case 'DANG_CHUAN_BI':
      return 'Đang đóng gói'
    case 'DANG_GIAO':
      return 'Đang giao COD'
    case 'GIAO_THANH_CONG':
      return 'Giao thành công'
    case 'GIAO_THAT_BAI':
      return 'Giao thất bại'
    case 'CHO_HOAN_HANG':
      return 'Chờ hoàn về kho'
    case 'DA_HOAN_HANG':
      return 'Đã nhập hoàn kho'
    case 'DA_HUY':
      return 'Đã hủy đơn'
    default:
      return trangThai || 'Chưa xác định'
  }
}

function layTenTabHienTai() {
  const m = danhSachMenu.value.find((item) => item.ma === tabHienTai.value)
  return m ? m.ten : 'Tổng Quan Vận Hành'
}

function layChuCaiDau(hoTen) {
  if (!hoTen) return 'A'
  const p = hoTen.trim().split(' ')
  return p[p.length - 1].charAt(0).toUpperCase()
}

onMounted(async () => {
  if (!xacThucStore.daDangNhap) {
    if (xacThucStore.token) {
      await xacThucStore.layThongTinHienTai()
    }
    if (!xacThucStore.daDangNhap) {
      router.push('/login')
      return
    }
  }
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
      <!-- Khối Thương Hiệu & Logo Portal (Logo chính thức NutriDaLat) -->
      <div class="dau-sidebar px-3 d-flex align-items-center justify-content-between">
        <RouterLink
          to="/"
          aria-label="NutriDaLat – Trang chủ"
          class="d-flex align-items-center gap-2.5 text-decoration-none text-white overflow-hidden"
        >
          <LogoNutriDaLat bien-the="bieu-tuong" an-mo-ta class="dau-hieu-quan-tri" />
          <div v-show="!thuGonSidebar" class="khoi-ten-portal">
            <div class="d-flex align-items-center gap-1.5">
              <strong class="text-white fs-6 fw-bold lh-1 font-brand">NutriDaLat</strong>
              <span class="badge-portal-pro">ADMIN PANEL</span>
            </div>
            <span class="text-emerald-subtle extra-small tracking-wider text-uppercase">Đặc sản Đà Lạt</span>
          </div>
        </RouterLink>

        <button
          type="button"
          class="btn btn-sm btn-link text-white-50 p-1 d-none d-lg-block nut-toggle-sidebar"
          title="Thu gọn / Mở rộng Sidebar"
          @click="thuGonSidebar = !thuGonSidebar"
        >
          <component :is="thuGonSidebar ? ChevronRight : ChevronLeft" :size="16" />
        </button>

        <button
          type="button"
          class="btn btn-sm btn-link text-white-50 p-1 d-lg-none"
          @click="moSidebarMobile = false"
        >
          <X :size="18" />
        </button>
      </div>

      <!-- Danh Sách Các Phân Hệ Có Nhóm Menu (Navigation Groups) -->
      <nav class="danh-sach-menu-sidebar flex-grow-1 px-2.5 py-3 overflow-auto">
        <div v-for="(nhom, nIdx) in nhomMenu" :key="nIdx" class="khoi-nhom-menu mb-3">
          <div v-show="!thuGonSidebar" class="adm-nav-cap">
            {{ nhom.tieuDe }}
          </div>
          <ul class="nav flex-column gap-1 list-unstyled mb-0">
            <li v-for="item in nhom.items" :key="item.ma" class="nav-item">
              <button
                type="button"
                class="nav-link-item w-100 d-flex align-items-center gap-2.5 py-2 px-3 rounded-3 text-start border-0 position-relative"
                :class="{
                  'active-menu adm-nav-on': tabHienTai === item.ma,
                  'menu-thu-gon justify-content-center px-1': thuGonSidebar,
                }"
                :title="item.ten"
                @click="chuyenTab(item.ma)"
              >
                <component :is="item.icon" :size="18" class="flex-shrink-0 icon-menu" />
                <span v-show="!thuGonSidebar" class="ten-menu fw-medium text-truncate">
                  {{ item.ten }}
                </span>

                <!-- Badge số lượng đơn chờ nếu có -->
                <span
                  v-if="item.badge === 'orders' && soDonChoXacNhan > 0"
                  class="badge-counter ms-auto"
                  :title="`${soDonChoXacNhan} đơn chờ xác nhận`"
                >
                  {{ soDonChoXacNhan }}
                </span>
              </button>
            </li>
          </ul>
        </div>
      </nav>

      <!-- Ghi chú không gian nội bộ theo chuẩn NutriDaLat_GiaoDien_XemThu.html -->
      <div v-show="!thuGonSidebar" class="admin-sidebar-note mx-3 mb-2">
        <strong>KHÔNG GIAN NỘI BỘ</strong>
        <span>Giao diện & số liệu vận hành thời gian thực</span>
        <RouterLink to="/" class="d-flex align-items-center gap-1.5 mt-2">
          <ArrowRight :size="13" />
          <span>Trở lại cửa hàng</span>
        </RouterLink>
      </div>

      <!-- Khối Chân Sidebar: User Profile & Quick Actions -->
      <div class="chan-sidebar p-3 border-top d-flex flex-column gap-2">
        <!-- User Info Card -->
        <div class="the-user-footer d-flex align-items-center justify-content-between p-2 rounded-3">
          <div class="d-flex align-items-center gap-2 overflow-hidden">
            <div class="avatar-user-sm rounded-circle d-flex align-items-center justify-content-center fw-bold">
              {{ layChuCaiDau(xacThucStore.nguoiDung?.hoTen) }}
            </div>
            <div v-show="!thuGonSidebar" class="overflow-hidden">
              <strong class="d-block text-white small text-truncate" style="max-width: 130px;">
                {{ xacThucStore.nguoiDung?.hoTen || 'Quản trị viên' }}
              </strong>
              <span class="badge-role-user">
                {{ laKenhAdmin ? 'ADMIN' : 'NHÂN VIÊN' }}
              </span>
            </div>
          </div>

          <div v-show="!thuGonSidebar" class="d-flex align-items-center gap-1">
            <button
              type="button"
              class="btn-icon-footer"
              :title="cheDoToi ? 'Chuyển sang giao diện Sáng' : 'Chuyển sang giao diện Tối'"
              @click="toggleTheme"
            >
              <component :is="cheDoToi ? Sun : Moon" :size="15" />
            </button>
            <button
              type="button"
              class="btn-icon-footer text-danger"
              title="Đăng xuất ca làm"
              @click="dangXuat"
            >
              <LogOut :size="15" />
            </button>
          </div>
        </div>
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
      <!-- TOPBAR ĐIỀU HÀNH HIỆN ĐẠI -->
      <header
        class="topbar-portal d-flex align-items-center justify-content-between px-3 px-lg-4 border-bottom sticky-top"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 1;"
      >
        <div class="d-flex align-items-center gap-3">
          <button
            type="button"
            class="btn btn-sm btn-outline-secondary d-lg-none p-2 rounded-3"
            @click="moSidebarMobile = true"
          >
            <Menu :size="18" />
          </button>

          <div>
            <div class="breadcrumb-topbar d-flex align-items-center gap-1.5 small text-muted">
              <span>NutriDaLat</span>
              <span class="text-subtle">/</span>
              <span class="fw-semibold text-heading">{{ layTenTabHienTai() }}</span>
            </div>
          </div>
        </div>

        <!-- Các huy hiệu trạng thái nhanh & Tác vụ đỉnh -->
        <div class="d-flex align-items-center gap-2.5">
          <!-- Chip lọc nhanh đơn chờ xác nhận -->
          <button
            type="button"
            class="topbar-status-chip"
            :class="soDonChoXacNhan > 0 ? 'topbar-chip-warning' : 'topbar-chip-neutral'"
            @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
            title="Đơn chờ gọi điện xác nhận trong 24h"
          >
            <span class="dot-indicator bg-warning"></span>
            <span>Chờ gọi điện: <strong>{{ soDonChoXacNhan }}</strong></span>
          </button>

          <!-- Chip đơn đang giao COD -->
          <button
            type="button"
            class="topbar-status-chip topbar-chip-info d-none d-md-inline-flex"
            @click="locTheoTrangThaiNhanh('DANG_GIAO')"
            title="Đơn bưu tá đang đồng kiểm giao COD"
          >
            <span class="dot-indicator bg-primary"></span>
            <span>Đang giao COD: <strong>{{ soDonDangGiao }}</strong></span>
          </button>

          <!-- Date Pill (Chu kỳ vận hành) -->
          <div class="topbar-date-pill d-none d-xl-flex align-items-center gap-1.5 px-2.5 py-1.5 rounded-pill">
            <Clock :size="13" style="color: var(--ad-accent);" />
            <span>Tháng 11/2026</span>
          </div>

          <!-- Chuông thông báo vận hành -->
          <div
            class="topbar-bell-btn"
            title="Thông báo đơn hàng & vận hành"
            @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
          >
            <Bell :size="16" />
            <span v-if="soDonChoXacNhan > 0" class="topbar-bell-dot"></span>
          </div>

          <!-- Nút Làm mới -->
          <button
            type="button"
            class="admin-btn admin-btn-secondary admin-btn-sm"
            title="Làm mới dữ liệu từ máy chủ"
            :disabled="dangTai"
            @click="taiDanhSachDonHang"
          >
            <RefreshCw :size="14" :class="{ 'spin-anim': dangTai }" />
            <span class="d-none d-sm-inline">Làm mới</span>
          </button>

          <!-- Xem Website Cửa Hàng -->
          <RouterLink
            to="/"
            class="admin-btn admin-btn-subtle admin-btn-sm d-none d-sm-inline-flex text-decoration-none"
            title="Mở giao diện khách hàng"
            target="_blank"
          >
            <ExternalLink :size="14" />
            <span>Cửa Hàng</span>
          </RouterLink>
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
          <div v-if="thongBaoThanhCong" class="alert alert-success d-flex align-items-center justify-content-between p-3 rounded-3 shadow-sm mb-4">
            <div class="d-flex align-items-center gap-2">
              <CheckCircle2 :size="18" class="text-success flex-shrink-0" />
              <span class="fw-medium small">{{ thongBaoThanhCong }}</span>
            </div>
            <button type="button" class="btn-close btn-close-sm" @click="thongBaoThanhCong = ''"></button>
          </div>
        </Transition>

        <!-- Toast Lỗi Kết Nối -->
        <Transition name="fade">
          <div v-if="thongBaoLoi" class="alert alert-danger d-flex align-items-center justify-content-between p-3 rounded-3 shadow-sm mb-4">
            <div class="d-flex align-items-center gap-2">
              <AlertCircle :size="18" class="text-danger flex-shrink-0" />
              <span class="small">{{ thongBaoLoi }}</span>
            </div>
            <button type="button" class="btn-close btn-close-sm" @click="thongBaoLoi = ''"></button>
          </div>
        </Transition>

        <!-- ============================================================
             TAB 1: TỔNG QUAN VẬN HÀNH (DASHBOARD EXECUTIVE)
             ============================================================ -->
        <div v-if="tabHienTai === 'tong-quan'" class="tab-tong-quan admin-page-enter">
          <!-- Tiêu đề trang phong cách NutriDaLat Xem Thử & Fitfood -->
          <div class="admin-heading">
            <div>
              <div class="d-flex align-items-center gap-2 mb-1">
                <span class="live-tag">● VẬN HÀNH THỜI GIAN THỰC</span>
                <span class="text-muted extra-small">Cập nhật liên tục</span>
              </div>
              <h1>Một ngày tốt lành, {{ xacThucStore.nguoiDung?.hoTen || 'Quản trị viên' }}.</h1>
              <p>Cùng theo dõi tiến độ kinh doanh và vận hành COD hôm nay của NutriDaLat.</p>
            </div>
            <div class="d-flex align-items-center gap-2">
              <button
                type="button"
                class="admin-btn admin-btn-secondary admin-btn-sm"
                @click="chuyenTab('bao-cao')"
              >
                <TrendingUp :size="14" />
                <span>Xem báo cáo</span>
              </button>
              <button
                type="button"
                class="admin-btn admin-btn-primary btn-shine admin-btn-sm"
                @click="chuyenTab('don-hang')"
              >
                <Package :size="14" />
                <span>Xử lý đơn hàng</span>
              </button>
            </div>
          </div>

          <!-- 4 Thẻ KPI Điều Hành Vận Hành (NutriDaLat Xem Thử kpi style) -->
          <div class="admin-kpis">
            <!-- KPI 1: Doanh thu thu tiền COD -->
            <div class="kpi">
              <div class="kpi-top">
                <span>Doanh thu thu COD</span>
                <span class="kpi-icon" style="background-color: var(--ad-success-bg); color: var(--ad-success-text);">
                  <DollarSign :size="19" />
                </span>
              </div>
              <strong style="color: var(--ad-success-text);">{{ dinhDangTienVnd(tongDoanhThuUocTinh) }}</strong>
              <small><b>↗ 100% COD</b> · Thu tiền mặt khi đồng kiểm</small>
            </div>

            <!-- KPI 2: Tổng đơn hàng -->
            <div class="kpi">
              <div class="kpi-top">
                <span>Tổng đơn hàng</span>
                <span class="kpi-icon" style="background-color: var(--ad-warning-bg); color: var(--ad-warning-text);">
                  <Package :size="19" />
                </span>
              </div>
              <strong>{{ tongSoDon }}</strong>
              <small><b>{{ soDonChoXacNhan }}</b> đơn đang chờ xác nhận</small>
            </div>

            <!-- KPI 3: Cảnh báo tồn kho -->
            <div class="kpi">
              <div class="kpi-top">
                <span>Lô hàng cảnh báo</span>
                <span class="kpi-icon" style="background-color: var(--ad-danger-bg); color: var(--ad-danger-text);">
                  <Layers :size="19" />
                </span>
              </div>
              <strong :style="{ color: soLoSapHetHan > 0 ? 'var(--ad-danger-text)' : 'var(--ad-text-heading)' }">
                {{ soLoSapHetHan }}
              </strong>
              <small>Lô hàng cận date &lt; 30 ngày hoặc sắp hết</small>
            </div>

            <!-- KPI 4: Tỷ lệ giao thành công -->
            <div class="kpi">
              <div class="kpi-top">
                <span>Tỷ lệ hoàn thành</span>
                <span class="kpi-icon" style="background-color: var(--ad-primary-subtle); color: var(--ad-primary);">
                  <CheckCircle2 :size="19" />
                </span>
              </div>
              <strong style="color: var(--ad-primary);">{{ tyLeGiaoThanhCong }}%</strong>
              <small><b>{{ soDonHoanThanh }} / {{ tongSoDon }}</b> đơn đã phát thành công</small>
            </div>
          </div>

          <!-- KHỐI PHÂN TÍCH ANALYTICS: Biểu đồ SVG sóng + Tỷ trọng danh mục đặc sản -->
          <div class="admin-analytics">
            <!-- Panel Trái: Nhịp Bán Hàng 7 Ngày SVG Chart -->
            <section class="admin-panel">
              <div class="panel-title">
                <h2>
                  <TrendingUp :size="16" style="color: var(--ad-primary);" />
                  <span>Nhịp bán hàng trong tuần</span>
                </h2>
                <small>7 ngày vận hành gần nhất</small>
              </div>
              <svg class="chart" viewBox="0 0 600 210" preserveAspectRatio="none" role="img" aria-label="Biểu đồ doanh thu 7 ngày">
                <defs>
                  <linearGradient id="chartFill" x1="0" y1="0" x2="0" y2="1">
                    <stop stop-color="#244f38" stop-opacity=".22" />
                    <stop offset="1" stop-color="#244f38" stop-opacity="0" />
                  </linearGradient>
                </defs>
                <g stroke="#e0e8dc" stroke-dasharray="4 5">
                  <path d="M0 40h600M0 90h600M0 140h600M0 190h600" />
                </g>
                <path d="M0 165C30 160 65 178 100 135S165 125 200 143S265 63 300 87S360 122 400 73S465 95 500 52S560 67 600 25V210H0Z" fill="url(#chartFill)" />
                <path class="chart-line" d="M0 165C30 160 65 178 100 135S165 125 200 143S265 63 300 87S360 122 400 73S465 95 500 52S560 67 600 25" stroke="#244f38" stroke-width="3" fill="none" />
              </svg>
              <div class="chart-labels">
                <span>Thứ 2</span>
                <span>Thứ 3</span>
                <span>Thứ 4</span>
                <span>Thứ 5</span>
                <span>Thứ 6</span>
                <span>Thứ 7</span>
                <span>Chủ nhật</span>
              </div>
            </section>

            <!-- Panel Phải: Tỷ Trọng Nhóm Đặc Sản (Progress Bar Animation) -->
            <section class="admin-panel">
              <div class="panel-title">
                <h2>
                  <Layers :size="16" style="color: var(--ad-primary);" />
                  <span>Nhóm đặc sản bán chạy</span>
                </h2>
                <small>Tỷ trọng doanh số</small>
              </div>
              <div class="category-bars">
                <div>
                  <div class="bar-label">
                    <span>Trái cây sấy dẻo & Mứt hoa hồng</span>
                    <span>38%</span>
                  </div>
                  <div class="bar-track">
                    <div class="bar-fill" style="width: 38%;"></div>
                  </div>
                </div>
                <div>
                  <div class="bar-label">
                    <span>Cà phê Cầu Đất Arabica mộc</span>
                    <span>26%</span>
                  </div>
                  <div class="bar-track">
                    <div class="bar-fill" style="width: 26%;"></div>
                  </div>
                </div>
                <div>
                  <div class="bar-label">
                    <span>Hạt dinh dưỡng Macca & Hạt điều</span>
                    <span>18%</span>
                  </div>
                  <div class="bar-track">
                    <div class="bar-fill" style="width: 18%;"></div>
                  </div>
                </div>
                <div>
                  <div class="bar-label">
                    <span>Trà Oolong Cầu Đất & Trà Atiso</span>
                    <span>18%</span>
                  </div>
                  <div class="bar-track">
                    <div class="bar-fill" style="width: 18%;"></div>
                  </div>
                </div>
              </div>
            </section>
          </div>

          <!-- QUY TRÌNH PIPELINE VẬN HÀNH ĐƠN HÀNG TRỰC QUAN (FLOW PIPELINE) -->
          <div class="admin-card p-4 mb-4">
            <div class="d-flex align-items-center justify-content-between mb-3.5">
              <div>
                <h2 class="h6 fw-bold text-heading mb-0.5">Quy Trình Xử Lý Đơn Hàng & Tồn Kho (V2.1 REV2)</h2>
                <span class="text-muted small">Nhấn vào từng bước để lọc danh sách đơn hàng tương ứng</span>
              </div>
              <button class="admin-btn admin-btn-secondary admin-btn-sm" @click="chuyenTab('don-hang')">
                <span>Xem toàn bộ đơn</span>
                <ArrowRight :size="14" />
              </button>
            </div>

            <div class="row g-2.5 text-center">
              <div class="col-12 col-sm-6 col-md">
                <div
                  class="step-pipeline-card p-3 rounded-3 border text-start cursor-pointer"
                  :class="{ 'step-active-warning': soDonChoXacNhan > 0 }"
                  @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
                >
                  <div class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 1</span>
                    <span class="badge rounded-pill bg-warning text-dark px-2 py-0.5 fw-bold">{{ soDonChoXacNhan }}</span>
                  </div>
                  <strong class="d-block small text-heading">Chờ Xác Nhận</strong>
                  <span class="extra-small text-muted">Gọi điện khách trong 24h</span>
                </div>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <div
                  class="step-pipeline-card p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_CHUAN_BI')"
                >
                  <div class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 2</span>
                    <span class="badge rounded-pill bg-info text-white px-2 py-0.5 fw-bold">{{ soDonDangChuanBi }}</span>
                  </div>
                  <strong class="d-block small text-heading">Đang Đóng Gói</strong>
                  <span class="extra-small text-muted">Thủ kho xuất tem & thùng</span>
                </div>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <div
                  class="step-pipeline-card p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_GIAO')"
                >
                  <div class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 3</span>
                    <span class="badge rounded-pill bg-primary text-white px-2 py-0.5 fw-bold">{{ soDonDangGiao }}</span>
                  </div>
                  <strong class="d-block small text-heading">Đang Giao COD</strong>
                  <span class="extra-small text-muted">Bưu tá phát đồng kiểm</span>
                </div>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <div
                  class="step-pipeline-card p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('GIAO_THANH_CONG')"
                >
                  <div class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 4</span>
                    <span class="badge rounded-pill bg-success text-white px-2 py-0.5 fw-bold">{{ soDonHoanThanh }}</span>
                  </div>
                  <strong class="d-block small text-heading">Giao Thành Công</strong>
                  <span class="extra-small text-muted">Thu tiền COD hoàn tất</span>
                </div>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <div
                  class="step-pipeline-card p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('CHO_HOAN_HANG')"
                >
                  <div class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Khép kín</span>
                    <span class="badge rounded-pill bg-secondary text-white px-2 py-0.5 fw-bold">
                      {{ danhSachDonHang.filter(d => ['CHO_HOAN_HANG', 'DA_HOAN_HANG'].includes(d.trangThai)).length }}
                    </span>
                  </div>
                  <strong class="d-block small text-heading">Hàng Hoàn Kho</strong>
                  <span class="extra-small text-muted">Kiểm định chuẩn D-06</span>
                </div>
              </div>
            </div>
          </div>

          <!-- DANH SÁCH ĐƠN HÀNG CẦN XỬ LÝ GẤP (FITFOOD CAT-CARD STYLE) -->
          <section class="cat-card mb-4">
            <div class="cat-card-header d-flex align-items-center justify-content-between flex-wrap gap-2">
              <div class="d-flex align-items-center gap-2">
                <div class="p-1.5 rounded-3 bg-warning-subtle text-warning">
                  <AlertTriangle :size="18" />
                </div>
                <div>
                  <h2 class="h6 fw-bold text-heading mb-0">Đơn Hàng Cần Liên Hệ & Xử Lý Ưu Tiên</h2>
                  <p class="text-muted extra-small mb-0">Cần nhân viên bán hàng gọi điện xác nhận trong 24h</p>
                </div>
              </div>
              <span class="cat-pill cat-pill-off">
                {{ donHangUuTien.length }} đơn cần gọi
              </span>
            </div>

            <div v-if="donHangUuTien.length === 0" class="text-center py-5 text-muted small">
              <CheckCircle2 :size="36" class="text-success mb-2 d-block mx-auto opacity-75" />
              <div class="fw-medium text-heading">Tuyệt vời! Không có đơn hàng nào tồn đọng</div>
              <p class="text-muted extra-small mb-0">Tất cả đơn hàng đều đã được gọi điện và bàn giao đóng gói.</p>
            </div>

            <div v-else class="cat-table-wrap">
              <table class="cat-table">
                <thead>
                  <tr>
                    <th style="width: 140px;">MÃ ĐƠN</th>
                    <th>KHÁCH HÀNG & SĐT</th>
                    <th>ĐỊA CHỈ NHẬN HÀNG</th>
                    <th class="text-end" style="width: 140px;">THU COD</th>
                    <th class="text-center" style="width: 140px;">TRẠNG THÁI</th>
                    <th class="text-center" style="width: 180px;">THAO TÁC</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="don in donHangUuTien" :key="don.id">
                    <td>
                      <strong class="cat-id font-monospace small">{{ don.maDonHang }}</strong>
                    </td>
                    <td>
                      <div class="fw-semibold text-heading">{{ don.hoTenNguoiNhan }}</div>
                      <a :href="`tel:${don.soDienThoai}`" class="text-decoration-none text-muted extra-small d-inline-flex align-items-center gap-1 mt-0.5">
                        <Phone :size="12" class="text-success" />
                        <span>{{ don.soDienThoai }}</span>
                      </a>
                    </td>
                    <td class="text-muted small text-truncate" style="max-width: 240px;">
                      {{ don.diaChiChiTiet }}, {{ don.tenTinhThanh }}
                    </td>
                    <td class="text-end fw-bold text-heading">
                      {{ dinhDangTienVnd(don.tongCod) }}
                    </td>
                    <td class="text-center">
                      <span class="cat-pill" :class="don.trangThai === 'CHO_XAC_NHAN' ? 'cat-pill-off' : 'cat-pill-on'">
                        {{ layTenTrangThai(don.trangThai) }}
                      </span>
                    </td>
                    <td class="text-center">
                      <div class="d-inline-flex gap-1.5">
                        <button
                          v-if="don.trangThai === 'CHO_XAC_NHAN'"
                          class="admin-btn admin-btn-primary admin-btn-sm"
                          @click="yeuCauXacNhanDon(don.id)"
                          title="Xác nhận gọi điện và trừ kho"
                        >
                          <Check :size="13" />
                          <span>Xác nhận</span>
                        </button>
                        <button
                          class="admin-btn admin-btn-secondary admin-btn-sm"
                          @click="xemChiTiet(don.id)"
                          title="Xem chi tiết đơn"
                        >
                          <Eye :size="13" />
                          <span>Chi tiết</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </section>
        </div>

        <!-- ============================================================
             TAB 2: QUẢN LÝ ĐƠN HÀNG & VẬN HÀNH COD (ORDERS MANAGEMENT)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'don-hang'" class="tab-don-hang admin-page-enter">
          <!-- Page Heading NutriDaLat Phong Cách Chuẩn -->
          <div class="admin-heading mb-4">
            <div>
              <div class="d-flex align-items-center gap-2 mb-1">
                <span class="cat-overline">NUTRIDALAT / ĐƠN HÀNG COD</span>
                <span class="live-tag">● HỆ THỐNG TRỰC TUYẾN</span>
              </div>
              <h1>Quản lý đơn hàng</h1>
              <p>Theo dõi từ lúc tiếp nhận, gọi xác nhận đến khi bưu tá giao COD tận tay khách hàng (Quy trình V2.1 REV2).</p>
            </div>
          </div>

          <section class="cat-card mb-4">
            <div class="cat-card-header">
              <div class="d-flex align-items-center justify-content-between w-100 flex-wrap gap-2">
                <div>
                  <h2 class="h5 fw-bold text-heading mb-0">Danh sách đơn hàng</h2>
                  <p class="text-muted small mb-0">Tìm thấy {{ danhSachDonHang.length }} đơn hàng trên hệ thống.</p>
                </div>
              </div>
            </div>

            <!-- Fitfood style Filter Form -->
            <div class="cat-filters">
              <label class="cat-search-label" for="tuKhoaTimKiem">Tìm kiếm</label>
              <input
                id="tuKhoaTimKiem"
                v-model="tuKhoa"
                type="search"
                placeholder="Mã đơn (NDL-...), số điện thoại, người nhận…"
                @keyup.enter="taiDanhSachDonHang"
              />

              <label class="cat-search-label" for="locTrangThai">Trạng thái</label>
              <select
                id="locTrangThai"
                v-model="trangThaiLoc"
                @change="taiDanhSachDonHang"
              >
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

              <button
                type="button"
                class="cat-filter-btn"
                :disabled="dangTai"
                @click="taiDanhSachDonHang"
              >
                <Search :size="14" class="me-1" />
                <span>Tìm kiếm</span>
              </button>

              <button
                type="button"
                class="cat-clear btn btn-link p-0 text-decoration-none"
                @click="tuKhoa = ''; trangThaiLoc = ''; taiDanhSachDonHang()"
              >
                Xóa lọc
              </button>
            </div>

            <!-- Fitfood Table Wrap -->
            <div class="cat-table-wrap">
              <table class="cat-table">
                <thead>
                  <tr>
                    <th style="width: 140px;">MÃ ĐƠN HÀNG</th>
                    <th>NGƯỜI NHẬN & SĐT</th>
                    <th>ĐỊA CHỈ GIAO HÀNG</th>
                    <th class="text-end" style="width: 130px;">THU COD</th>
                    <th class="text-center" style="width: 150px;">TRẠNG THÁI</th>
                    <th class="text-center" style="width: 130px;">NGÀY ĐẶT</th>
                    <th class="text-center" style="min-width: 180px;">THAO TÁC</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="dangTai">
                    <td colspan="7" class="text-center py-5 text-muted">
                      <div class="spinner-border spinner-border-sm text-success" role="status"></div>
                      <span class="ms-2 small">Đang tải danh sách đơn hàng...</span>
                    </td>
                  </tr>
                  <tr v-else-if="danhSachDonHang.length === 0">
                    <td colspan="7" class="text-center py-5 text-muted">
                      <Package :size="36" class="text-secondary opacity-50 mb-2 d-block mx-auto" />
                      <div class="fw-medium text-heading">Không tìm thấy đơn hàng nào phù hợp</div>
                      <p class="extra-small text-muted mb-0">Thử thay đổi từ khóa hoặc bộ lọc trạng thái</p>
                    </td>
                  </tr>
                  <tr v-for="don in danhSachDonHang" :key="don.id">
                    <td>
                      <div class="d-flex align-items-center gap-1.5">
                        <strong class="text-success font-monospace small">{{ don.maDonHang }}</strong>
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
                      <div class="fw-semibold text-heading">{{ don.hoTenNguoiNhan }}</div>
                      <a :href="`tel:${don.soDienThoai}`" class="text-decoration-none text-muted extra-small d-inline-flex align-items-center gap-1 mt-0.5">
                        <Phone :size="12" class="text-success" />
                        <span>{{ don.soDienThoai }}</span>
                      </a>
                    </td>
                    <td class="small text-muted text-truncate" style="max-width: 240px;" :title="`${don.diaChiChiTiet}, ${don.tenPhuongXa}, ${don.tenTinhThanh}`">
                      {{ don.diaChiChiTiet }}, {{ don.tenTinhThanh }}
                    </td>
                    <td class="text-end fw-bold text-heading">
                      {{ dinhDangTienVnd(don.tongCod) }}
                    </td>
                    <td class="text-center">
                      <span class="admin-badge" :class="layMauTrangThai(don.trangThai)">
                        <span class="admin-dot" :style="{ backgroundColor: layMauDotTrangThai(don.trangThai) }"></span>
                        <span>{{ layTenTrangThai(don.trangThai) }}</span>
                      </span>
                    </td>
                    <td class="text-center extra-small text-muted">
                      {{ new Date(don.createdAt).toLocaleDateString('vi-VN') }}
                    </td>
                    <td class="text-center">
                      <div class="d-inline-flex gap-1 flex-wrap justify-content-center">
                        <!-- Nút xem chi tiết -->
                        <button
                          type="button"
                          class="admin-btn admin-btn-secondary admin-btn-sm p-1.5"
                          title="Xem chi tiết đơn"
                          @click="xemChiTiet(don.id)"
                        >
                          <Eye :size="14" />
                        </button>

                        <!-- Xác nhận đơn (CHO_XAC_NHAN -> DANG_CHUAN_BI) -->
                        <button
                          v-if="don.trangThai === 'CHO_XAC_NHAN' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN')"
                          type="button"
                          class="admin-btn admin-btn-primary admin-btn-sm"
                          @click="yeuCauXacNhanDon(don.id)"
                        >
                          <span>Xác nhận</span>
                        </button>

                        <!-- Bàn giao vận chuyển (DANG_CHUAN_BI -> DANG_GIAO) -->
                        <button
                          v-if="don.trangThai === 'DANG_CHUAN_BI' && xacThucStore.coQuyen('DON_HANG_CAP_NHAT_TRANG_THAI')"
                          type="button"
                          class="admin-btn admin-btn-subtle admin-btn-sm"
                          @click="yeuCauBanGiaoShipper(don.id)"
                        >
                          <Truck :size="13" />
                          <span>Bàn giao</span>
                        </button>

                        <!-- Giao thành công (DANG_GIAO -> GIAO_THANH_CONG) -->
                        <button
                          v-if="don.trangThai === 'DANG_GIAO' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN_GIAO')"
                          type="button"
                          class="admin-btn admin-btn-primary admin-btn-sm"
                          @click="yeuCauGiaoThanhCong(don.id)"
                        >
                          <Check :size="13" />
                          <span>Đã giao</span>
                        </button>

                        <!-- Giao thất bại (DANG_GIAO -> GIAO_THAT_BAI) -->
                        <button
                          v-if="don.trangThai === 'DANG_GIAO' && xacThucStore.coQuyen('DON_HANG_XU_LY_GIAO_THAT_BAI')"
                          type="button"
                          class="admin-btn admin-btn-danger-subtle admin-btn-sm"
                          @click="ghiNhanGiaoThatBai(don.id)"
                        >
                          <span>Thất bại</span>
                        </button>

                        <!-- Chuyển chờ hoàn (GIAO_THAT_BAI -> CHO_HOAN_HANG) -->
                        <button
                          v-if="don.trangThai === 'GIAO_THAT_BAI' && xacThucStore.coQuyen('DON_HANG_XU_LY_GIAO_THAT_BAI')"
                          type="button"
                          class="admin-btn admin-btn-secondary admin-btn-sm"
                          @click="yeuCauChuyenChoHoan(don.id)"
                        >
                          <RotateCcw :size="13" />
                          <span>Chờ hoàn</span>
                        </button>

                        <!-- Tiếp nhận hàng hoàn kho (CHO_HOAN_HANG -> DA_HOAN_HANG) -->
                        <button
                          v-if="don.trangThai === 'CHO_HOAN_HANG' && xacThucStore.coQuyen('DON_HANG_XU_LY_HOAN')"
                          type="button"
                          class="admin-btn admin-btn-secondary admin-btn-sm"
                          @click="moFormNhapHoan(don)"
                        >
                          <span>Nhập hoàn</span>
                        </button>

                        <!-- Hủy đơn (CHO_XAC_NHAN, DANG_CHUAN_BI) -->
                        <button
                          v-if="['CHO_XAC_NHAN', 'DANG_CHUAN_BI'].includes(don.trangThai) && xacThucStore.coQuyen('DON_HANG_HUY')"
                          type="button"
                          class="admin-btn admin-btn-danger-subtle admin-btn-sm"
                          @click="moFormHuy(don)"
                        >
                          <span>Hủy</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </section>
        </div>

        <!-- ============================================================
             TAB 3: KHO HÀNG & BIẾN THỂ (INVENTORY & PRODUCT MANAGEMENT)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'kho-san-pham'" class="tab-kho-san-pham admin-page-enter">
          <QuanLyKhoSanPhamTab />
        </div>

        <!-- ============================================================
             TAB 4: QUẢN LÝ VOUCHER & KHUYẾN MÃI
             ============================================================ -->
        <div v-else-if="tabHienTai === 'voucher'" class="tab-voucher admin-page-enter">
          <QuanLyVoucherTab />
        </div>

        <!-- ============================================================
             TAB 5: BÁO CÁO DOANH THU & THỐNG KÊ
             ============================================================ -->
        <div v-else-if="tabHienTai === 'thong-ke'" class="tab-thong-ke admin-page-enter">
          <BaoCaoThongKeTab />
        </div>

        <!-- ============================================================
             TAB 6: HỖ TRỢ CSKH TRỰC TUYẾN
             ============================================================ -->
        <div v-else-if="tabHienTai === 'chat'" class="tab-chat admin-page-enter">
          <HoTroChatAdminTab />
        </div>

        <!-- ============================================================
             TAB 7: QUẢN LÝ TÀI KHOẢN NHÂN SỰ NỘI BỘ
             ============================================================ -->
        <div v-else-if="tabHienTai === 'tai-khoan'" class="tab-tai-khoan admin-page-enter">
          <QuanLyTaiKhoanTab />
        </div>

        <!-- ============================================================
             TAB 8: MA TRẬN PHÂN QUYỀN RBAC (33 QUYỀN)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'phan-quyen'" class="tab-phan-quyen admin-page-enter">
          <QuanLyPhanQuyenTab />
        </div>
      </main>
    </div>

    <!-- ============================================================
         MODAL XÁC NHẬN THAO TÁC NHANH (NON-BLOCKING)
         ============================================================ -->
    <div v-if="moModalXacNhanThaoTac" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 440px;">
        <div class="admin-modal-header">
          <h5 class="h6 fw-bold mb-0 text-heading">{{ tieuDeXacNhan }}</h5>
          <button type="button" class="btn-close" @click="moModalXacNhanThaoTac = false"></button>
        </div>
        <div class="admin-modal-body">
          <p class="small text-muted mb-0">{{ noiDungXacNhan }}</p>
        </div>
        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="moModalXacNhanThaoTac = false">
            Hủy bỏ
          </button>
          <button type="button" class="admin-btn admin-btn-primary admin-btn-sm" @click="thucThiXacNhan">
            Đồng ý
          </button>
        </div>
      </div>
    </div>

    <!-- ============================================================
         MODAL CHI TIẾT ĐƠN HÀNG & IN PHIẾU GIAO HÀNG
         ============================================================ -->
    <div v-if="moModalChiTiet" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 780px;">
        <div class="admin-modal-header">
          <div class="d-flex align-items-center gap-2">
            <Package :size="20" class="text-success" />
            <h5 class="h6 fw-bold text-heading mb-0">Đơn hàng: {{ donHangChiTiet?.maDonHang }}</h5>
            <span class="admin-badge" :class="layMauTrangThai(donHangChiTiet?.trangThai)">
              {{ layTenTrangThai(donHangChiTiet?.trangThai) }}
            </span>
          </div>
          <div class="d-flex align-items-center gap-2">
            <button
              type="button"
              class="admin-btn admin-btn-secondary admin-btn-sm"
              @click="inHoaDon()"
            >
              <Printer :size="14" />
              <span>In Phiếu COD</span>
            </button>
            <button type="button" class="btn-close" @click="moModalChiTiet = false"></button>
          </div>
        </div>

        <div class="admin-modal-body">
          <div v-if="dangTaiChiTiet" class="text-center py-5">
            <div class="spinner-border spinner-border-sm text-success"></div>
            <p class="text-muted small mt-2">Đang tải dữ liệu chi tiết...</p>
          </div>

          <div v-else-if="donHangChiTiet">
            <!-- Thông tin người nhận -->
            <div class="p-3 rounded-3 mb-3 small" style="background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
              <div class="row g-2">
                <div class="col-6"><strong>Người nhận:</strong> {{ donHangChiTiet.hoTenNguoiNhan }}</div>
                <div class="col-6"><strong>Số điện thoại:</strong> {{ donHangChiTiet.soDienThoai }}</div>
                <div class="col-12"><strong>Địa chỉ giao:</strong> {{ donHangChiTiet.diaChiChiTiet }}, {{ donHangChiTiet.tenPhuongXa }}, {{ donHangChiTiet.tenTinhThanh }}</div>
                <div class="col-12" v-if="donHangChiTiet.ghiChuGiaoHang">
                  <strong>Ghi chú:</strong> <span class="fst-italic text-muted">"{{ donHangChiTiet.ghiChuGiaoHang }}"</span>
                </div>

                <!-- Bản đồ định vị giao nhận COD (Maps API theo mẫu FitFood) -->
                <div class="col-12 mt-2">
                  <div class="d-flex align-items-center justify-content-between mb-1 extra-small text-muted">
                    <span class="d-flex align-items-center gap-1">
                      <Truck :size="13" class="text-success" />
                      <strong>Bản đồ số định vị giao nhận COD:</strong>
                    </span>
                    <a
                      :href="`https://maps.google.com/?q=${encodeURIComponent(donHangChiTiet.diaChiChiTiet + ', ' + (donHangChiTiet.tenPhuongXa || '') + ', ' + (donHangChiTiet.tenTinhThanh || ''))}`"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="text-success text-decoration-none fw-semibold"
                    >
                      Mở Google Maps lớn ↗
                    </a>
                  </div>
                  <div class="rounded-2 overflow-hidden border" style="height: 150px;">
                    <iframe
                      :src="`https://www.google.com/maps?q=${encodeURIComponent(donHangChiTiet.diaChiChiTiet + ', ' + (donHangChiTiet.tenPhuongXa || '') + ', ' + (donHangChiTiet.tenTinhThanh || ''))}&hl=vi&z=15&output=embed`"
                      width="100%"
                      height="150"
                      style="border:0; display: block;"
                      loading="lazy"
                      referrerpolicy="no-referrer-when-downgrade"
                    ></iframe>
                  </div>
                </div>
              </div>
            </div>

            <!-- Dòng sản phẩm -->
            <h6 class="fw-bold text-heading mb-2">Danh sách đặc sản đóng gói:</h6>
            <div class="admin-table-container mb-3">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th>Đặc Sản & Biến Thể</th>
                    <th class="text-center" style="width: 100px;">SKU</th>
                    <th class="text-center" style="width: 70px;">SL</th>
                    <th class="text-end" style="width: 120px;">Đơn Giá</th>
                    <th class="text-end" style="width: 130px;">Thành Tiền</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="dong in donHangChiTiet.danhSachDongHang" :key="dong.id">
                    <td>
                      <div class="fw-semibold text-heading">{{ dong.tenSanPham }}</div>
                      <div class="extra-small text-muted">{{ dong.tenBienThe }}</div>
                    </td>
                    <td class="text-center font-monospace extra-small text-muted">{{ dong.sku }}</td>
                    <td class="text-center fw-bold">{{ dong.soLuong }}</td>
                    <td class="text-end text-muted">{{ dinhDangTienVnd(dong.donGia) }}</td>
                    <td class="text-end fw-bold text-heading">{{ dinhDangTienVnd(dong.thanhTien) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- Bảng tổng hợp chi phí COD -->
            <div class="d-flex justify-content-end">
              <div class="p-3 rounded-3" style="min-width: 300px; background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
                <div class="d-flex justify-content-between small text-muted mb-1">
                  <span>Tiền hàng:</span>
                  <span>{{ dinhDangTienVnd(donHangChiTiet.tienHang) }}</span>
                </div>
                <div class="d-flex justify-content-between small text-danger mb-1" v-if="donHangChiTiet.tienGiamGia">
                  <span>Giảm giá:</span>
                  <span>-{{ dinhDangTienVnd(donHangChiTiet.tienGiamGia) }}</span>
                </div>
                <div class="d-flex justify-content-between small text-muted mb-2">
                  <span>Phí ship COD:</span>
                  <span>{{ dinhDangTienVnd(donHangChiTiet.phiVanChuyen) }}</span>
                </div>
                <div class="d-flex justify-content-between fw-bold border-top pt-2" style="color: var(--ad-success-text); font-size: 1.05rem;">
                  <span>Tổng Thu COD:</span>
                  <span>{{ dinhDangTienVnd(donHangChiTiet.tongCod) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- MODAL HỦY ĐƠN HÀNG (BR-018) -->
    <div v-if="moModalHuy" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 480px;">
        <div class="admin-modal-header bg-danger-subtle text-danger">
          <h5 class="h6 fw-bold mb-0">Hủy Đơn Hàng: {{ donHangCanHuy?.maDonHang }}</h5>
          <button type="button" class="btn-close" @click="moModalHuy = false"></button>
        </div>
        <div class="admin-modal-body">
          <p class="small text-muted mb-3">
            Theo quy tắc BR-018: Hủy đơn hàng sẽ tự động hoàn trả số lượng tồn kho cho các biến thể sản phẩm.
          </p>
          <div class="mb-3">
            <label class="admin-label">Lý do hủy đơn <span class="text-danger">*</span></label>
            <textarea
              v-model="lyDoHuy"
              class="admin-input"
              rows="3"
              placeholder="VD: Khách gọi điện báo hủy vì bận công tác..."
              required
            ></textarea>
          </div>
        </div>
        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="moModalHuy = false">Bỏ qua</button>
          <button
            type="button"
            class="admin-btn admin-btn-danger-subtle admin-btn-sm"
            :disabled="dangXuLyHuy"
            @click="thucHienHuyDon"
          >
            <span v-if="dangXuLyHuy" class="spinner-border spinner-border-sm me-1"></span>
            <span>Xác nhận Hủy Đơn</span>
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL NHẬP HÀNG HOÀN KHO (D-06, BLOCK-01) -->
    <div v-if="moModalHoan" class="admin-modal-backdrop">
      <div class="admin-modal-card" style="max-width: 720px;">
        <div class="admin-modal-header">
          <h5 class="h6 fw-bold mb-0 text-heading">Tiếp nhận hàng hoàn kho: {{ donHangCanHoan?.maDonHang }}</h5>
          <button type="button" class="btn-close" @click="moModalHoan = false"></button>
        </div>
        <div class="admin-modal-body">
          <p class="small text-muted mb-3">
            Thống nhất thiết kế D-06: Phân loại chất lượng hàng hoàn.
            <strong>Chỉ số lượng đạt chuẩn mới được nhập lại kho</strong>. Hàng móp méo / hỏng sẽ không tăng tồn kho.
          </p>

          <div class="admin-table-container mb-3">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>Sản phẩm</th>
                  <th class="text-center" style="width: 70px;">Đặt</th>
                  <th class="text-center" style="width: 90px;">Thực nhận</th>
                  <th class="text-center" style="width: 90px;">Đạt chuẩn</th>
                  <th class="text-center" style="width: 90px;">Không đạt</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="d in danhSachDongHoanInput" :key="d.chiTietDonHangId">
                  <td>
                    <div class="fw-semibold text-heading">{{ d.tenSanPham }}</div>
                    <div class="extra-small text-muted">{{ d.tenBienThe }}</div>
                  </td>
                  <td class="text-center text-muted">{{ d.soLuongDat }}</td>
                  <td>
                    <input v-model.number="d.soLuongThucNhan" type="number" class="admin-input text-center p-1" min="0" />
                  </td>
                  <td>
                    <input v-model.number="d.soLuongDatChuan" type="number" class="admin-input text-center text-success fw-bold p-1" min="0" />
                  </td>
                  <td>
                    <input v-model.number="d.soLuongKhongDat" type="number" class="admin-input text-center text-danger fw-bold p-1" min="0" />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="mb-2">
            <label class="admin-label">Ghi chú kiểm tra của thủ kho: *</label>
            <input v-model="ghiChuKiemTraKho" type="text" class="admin-input" />
          </div>
        </div>
        <div class="admin-modal-footer">
          <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="moModalHoan = false">Hủy</button>
          <button
            type="button"
            class="admin-btn admin-btn-primary admin-btn-sm"
            :disabled="dangXuLyHoan"
            @click="thucHienNhapHoan"
          >
            <span v-if="dangXuLyHoan" class="spinner-border spinner-border-sm me-1"></span>
            <span>Xác nhận nhập kho</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Vùng In Phiếu Xuất Kho & Giao Hàng (Chỉ hiển thị khi in) -->
    <div v-if="donHangChiTiet" id="vung-in-hoa-don-admin" class="d-none d-print-block p-4">
      <div class="border-bottom pb-3 mb-3 d-flex justify-content-between align-items-center">
        <div>
          <LogoNutriDaLat bien-the="in" class="logo-phieu-in" />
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
    </div>
  </div>
</template>

<style scoped>
/* =============================================================================
   BỐ CỤC CHUẨN MODERN ENTERPRISE SIDEBAR CHO NUTRIDALAT PORTAL
   ============================================================================= */
.bo-cuc-quan-tri {
  background-color: var(--ad-bg);
  color: var(--ad-text-body);
}

/* SIDEBAR ĐIỀU HƯỚNG */
.thanh-dieu-huong-sidebar {
  width: 260px;
  background-color: var(--ad-sidebar-bg);
  color: var(--ad-sidebar-text);
  border-right: 1px solid var(--ad-sidebar-border);
  transition: width 0.25s cubic-bezier(0.16, 1, 0.3, 1), transform 0.25s ease;
  z-index: 1040;
}

.thanh-dieu-huong-sidebar.thu-gon {
  width: 72px;
}

.dau-sidebar {
  height: 64px;
  border-bottom: 1px solid var(--ad-sidebar-border);
}

.bieu-tuong-portal {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #244f38 0%, #15261d 100%);
  border: 1px solid rgba(229, 169, 60, 0.4);
  border-radius: 8px;
}

.badge-portal-pro {
  font-size: 0.65rem;
  font-weight: 700;
  background: rgba(229, 169, 60, 0.2);
  color: #e5a93c;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  border: 1px solid rgba(229, 169, 60, 0.3);
}

.text-emerald-subtle {
  color: #728c7c;
}

.font-brand {
  letter-spacing: -0.02em;
}

/* NHÓM MENU & ITEMS */
.tieu-de-nhom-menu {
  font-size: 0.68rem;
  font-weight: 700;
  color: #5c7465;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  padding-left: 0.75rem;
  margin-bottom: 0.4rem;
}

.nav-link-item {
  color: var(--ad-sidebar-text);
  background: transparent;
  font-size: 0.835rem;
  transition: all 0.15s ease;
}

.nav-link-item:hover {
  background-color: var(--ad-sidebar-hover);
  color: #ffffff;
}

.nav-link-item.active-menu {
  background-color: var(--ad-sidebar-active-bg);
  color: var(--ad-sidebar-active-text);
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);
}

.nav-link-item.active-menu .icon-menu {
  color: #e5a93c;
}

.badge-counter {
  font-size: 0.7rem;
  font-weight: 700;
  background-color: #e5a93c;
  color: #15261d;
  padding: 0.15rem 0.5rem;
  border-radius: 9999px;
}

/* USER FOOTER CARD */
.the-user-footer {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.avatar-user-sm {
  width: 32px;
  height: 32px;
  background-color: #244f38;
  color: #ffffff;
  font-size: 0.8rem;
  border: 1.5px solid #e5a93c;
  flex-shrink: 0;
}

.badge-role-user {
  font-size: 0.65rem;
  font-weight: 600;
  color: #9cb1a5;
  display: block;
}

.btn-icon-footer {
  background: transparent;
  border: none;
  color: #9cb1a5;
  padding: 0.35rem;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-icon-footer:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

/* TOPBAR */
.topbar-portal {
  height: 64px;
  background-color: var(--ad-surface);
  border-color: var(--ad-border) !important;
  z-index: 1020;
}

.text-heading {
  color: var(--ad-text-heading);
}

.text-subtle {
  color: var(--ad-text-subtle);
}

/* TOPBAR CHIPS */
.topbar-status-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.35rem 0.85rem;
  font-size: 0.78rem;
  border-radius: 9999px;
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  transition: all 0.15s ease;
}

.topbar-chip-warning {
  background-color: var(--ad-warning-bg);
  color: var(--ad-warning-text);
  border-color: var(--ad-warning-border);
}

.topbar-chip-info {
  background-color: var(--ad-info-bg);
  color: var(--ad-info-text);
  border-color: var(--ad-info-border);
}

.topbar-chip-neutral {
  background-color: var(--ad-surface-subtle);
  color: var(--ad-text-muted);
  border-color: var(--ad-border);
}

.dot-indicator {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  display: inline-block;
}

/* STEP PIPELINE CARD */
.step-pipeline-card {
  background-color: var(--ad-surface);
  border-color: var(--ad-border) !important;
  transition: all 0.2s ease;
}

.step-pipeline-card:hover {
  border-color: #244f38 !important;
  transform: translateY(-2px);
  box-shadow: var(--ad-shadow-sm);
}

.step-active-warning {
  border-color: var(--ad-warning-border) !important;
  background-color: var(--ad-warning-bg) !important;
}

.cursor-pointer {
  cursor: pointer;
}

.extra-small {
  font-size: 0.75rem;
}

.spin-anim {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* RESPONSIVE MOBILE */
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

/* CHUYỂN CẢNH */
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

.dau-hieu-quan-tri { --rong-logo: 40px; }
.logo-phieu-in { margin: 9.5px; }
@media print {
  .bo-cuc-quan-tri:has(#vung-in-hoa-don-admin) { display: block !important; background: #fff; color: #111; }
  .bo-cuc-quan-tri:has(#vung-in-hoa-don-admin) > :not(#vung-in-hoa-don-admin) { display: none !important; }
}
</style>
