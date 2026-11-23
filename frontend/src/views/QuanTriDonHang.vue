<script setup>
import LogoNutriDaLat from '@/components/LogoNutriDaLat.vue'
import { ref, computed, nextTick, onMounted } from 'vue'
import { RouterLink, useRouter, useRoute } from 'vue-router'
import {
  LayoutDashboard,
  MapPin,
  Package,
  Layers,
  Search,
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
  TrendingUp,
  Tag,
  MessageSquare,
  Printer,
  ChevronLeft,
  ChevronRight,
  Menu,
  X,
  Sun,
  Moon,
  LogOut,
  Sliders,
  DollarSign,
  ArrowRight,
  Copy,
  Check,
  Sparkles,
  ArrowUpRight,
  FileText,
  Users,
  ChevronDown,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { useChuyenCanhStore } from '@/stores/chuyenCanh'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'
import BieuPhiVanChuyenTab from '@/components/admin/BieuPhiVanChuyenTab.vue'
import TongQuanBaoCao from '@/components/admin/TongQuanBaoCao.vue'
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

const nhanVaiTro = computed(() => xacThucStore.laAdmin ? 'Quản trị viên' : 'Nhân viên')
const coBaoCaoTongQuan = computed(() => xacThucStore.laAdmin ||
  xacThucStore.nguoiDung?.vaiTros?.some(vaiTro => ['NHAN_VIEN_BAN_HANG', 'QUAN_LY_KHO'].includes(vaiTro)))
const lanLamMoiBaoCao = ref(0)

// Quản lý Tab & Bố cục Sidebar
const tabHienTai = ref('tong-quan')
const thuGonSidebar = ref(false)
const moMenuDiDong = ref(false)
const daSaoChepMa = ref('')

// Quản lý Giao diện Sáng / Tối trong Admin
const cheDoToi = ref(false)

function toggleTheme() {
  apDungThemeQuanTri(!cheDoToi.value)
  sessionStorage.setItem('nutridalat_theme_quan_tri', cheDoToi.value ? 'dark' : 'light')
}

function apDungThemeQuanTri(laToi) {
  cheDoToi.value = laToi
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
      tieuDe: 'Bán hàng',
      items: [
        {
          ma: 'tong-quan',
          ten: 'Tổng quan',
          icon: LayoutDashboard,
          badge: null,
        },
        {
          ma: 'don-hang',
          ten: 'Đơn hàng',
          icon: Package,
          badge: 'orders',
        },
        {
          ma: 'kho-san-pham',
          ten: 'Sản phẩm & tồn kho',
          icon: Layers,
          badge: null,
        },
      ],
    },
    {
      tieuDe: 'Khách hàng & báo cáo',
      items: [
        {
          ma: 'voucher',
          ten: 'Khuyến mãi',
          icon: Tag,
          badge: null,
        },
        {
          ma: 'thong-ke',
          ten: 'Thống kê & báo cáo',
          icon: TrendingUp,
          badge: null,
        },
        {
          ma: 'chat',
          ten: 'Hỗ trợ khách hàng',
          icon: MessageSquare,
          badge: null,
        },
      ],
    },
    ...(xacThucStore.coQuyen('PHI_VAN_CHUYEN_XEM') || xacThucStore.coQuyen('PHI_VAN_CHUYEN_CAU_HINH') ? [{
      tieuDe: 'Vận chuyển', items: [{ ma: 'phi-van-chuyen', ten: 'Biểu phí giao hàng', icon: Truck }]
    }] : []),
    ...(xacThucStore.laAdmin
      ? [
          {
            tieuDe: 'Hệ thống',
            items: [
              {
                ma: 'tai-khoan',
                ten: 'Tài khoản nội bộ',
                icon: Users,
                badge: null,
              },
              {
                ma: 'phan-quyen',
                ten: 'Phân quyền',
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
  moModalChiTiet.value = false
  tabHienTai.value = maTab
  moMenuDiDong.value = false
  if (maTab === 'tong-quan') {
    trangThaiLoc.value = ''
    tuKhoa.value = ''
    taiDanhSachDonHang()
  }
}

function lamMoiQuanTri() {
  taiDanhSachDonHang()
  lanLamMoiBaoCao.value++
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
let lanTaiDonHang = 0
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
  const lanNay = ++lanTaiDonHang
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    const params = new URLSearchParams()
    if (trangThaiLoc.value) params.append('trangThai', trangThaiLoc.value)
    if (tuKhoa.value.trim()) params.append('tuKhoa', tuKhoa.value.trim())

    const query = params.toString() ? `?${params.toString()}` : ''
    const res = await goiApi(`/quan-tri/don-hang${query}`)
    if (lanNay !== lanTaiDonHang) return
    danhSachDonHang.value = res?.duLieu?.content || []
    tongSoDon.value = res?.duLieu?.totalElements || 0
  } catch (err) {
    if (lanNay === lanTaiDonHang) thongBaoLoi.value = err.message || 'Không thể tải danh sách đơn hàng.'
  } finally {
    if (lanNay === lanTaiDonHang) dangTai.value = false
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

const donHangGanDay = computed(() => danhSachDonHang.value.slice(0, 5))

const chiSoTongQuan = computed(() => [
  { ten: 'COD đã giao', giaTri: dinhDangTienVnd(tongDoanhThuUocTinh.value), moTa: 'Theo danh sách đơn gần nhất', icon: DollarSign, mau: 'mau-la' },
  { ten: 'Tổng đơn hàng', giaTri: tongSoDon.value, moTa: soDonHoanThanh.value + ' đơn gần đây đã giao', icon: Package, mau: 'mau-da' },
  { ten: 'Chờ xác nhận', giaTri: soDonChoXacNhan.value, moTa: 'Cần liên hệ người nhận', icon: Phone, mau: 'mau-tra' },
  { ten: 'Đang giao', giaTri: soDonDangGiao.value, moTa: 'Đã bàn giao vận chuyển', icon: Truck, mau: 'mau-suong' },
])

const trangThaiDonHang = [
  ['CHO_XAC_NHAN', 'Chờ xác nhận'], ['DANG_CHUAN_BI', 'Đang chuẩn bị'],
  ['DANG_GIAO', 'Đang giao COD'], ['GIAO_THANH_CONG', 'Giao thành công'],
  ['GIAO_THAT_BAI', 'Giao thất bại'], ['CHO_HOAN_HANG', 'Chờ hoàn hàng'],
  ['DA_HOAN_HANG', 'Đã hoàn hàng'], ['DA_HUY', 'Đã hủy'],
]

function locTheoTrangThaiNhanh(status) {
  if (trangThaiLoc.value !== status) moModalChiTiet.value = false
  tabHienTai.value = 'don-hang'
  trangThaiLoc.value = status
  taiDanhSachDonHang()
}

const nutDongChiTiet = ref(null)
let nutMoChiTiet = null
let lanXemChiTiet = 0

function giuTieuDiemChiTiet(event) {
  if (!window.matchMedia('(max-width: 1199px)').matches) return
  const cacNut = Array.from(event.currentTarget.querySelectorAll('button:not(:disabled), a[href]'))
  const dau = cacNut[0]
  const cuoi = cacNut.at(-1)
  if (event.shiftKey && document.activeElement === dau) {
    event.preventDefault()
    cuoi?.focus()
  } else if (!event.shiftKey && document.activeElement === cuoi) {
    event.preventDefault()
    dau?.focus()
  }
}

function dongChiTiet() {
  moModalChiTiet.value = false
  const nut = nutMoChiTiet
  nutMoChiTiet = null
  nextTick(() => nut?.focus())
}
async function xemChiTiet(donHangId) {
  const lanNay = ++lanXemChiTiet
  const dangMo = moModalChiTiet.value
  if (!dangMo) nutMoChiTiet = document.activeElement
  tabHienTai.value = 'don-hang'
  donHangChiTiet.value = null
  dangTaiChiTiet.value = true
  moModalChiTiet.value = true
  if (!dangMo && window.matchMedia('(max-width: 1199px)').matches) {
    nextTick(() => nutDongChiTiet.value?.focus())
  }
  try {
    const res = await goiApi(`/quan-tri/don-hang/${donHangId}`)
    if (lanNay === lanXemChiTiet) donHangChiTiet.value = res?.duLieu || null
  } catch (err) {
    if (lanNay === lanXemChiTiet) {
      thongBaoLoi.value = err.message || 'Không thể tải chi tiết đơn hàng'
      dongChiTiet()
    }
  } finally {
    if (lanNay === lanXemChiTiet) dangTaiChiTiet.value = false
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
        if (moModalChiTiet.value && donHangChiTiet.value?.id === donHangId) xemChiTiet(donHangId)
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
  const cacTu = hoTen.replace(/\s*\([^)]*\)\s*$/, '').trim().split(/\s+/)
  const tuCuoi = cacTu.at(-1) || 'A'
  return tuCuoi.charAt(0).toUpperCase()
}

onMounted(async () => {
  if (xacThucStore.token && !xacThucStore.nguoiDung) await xacThucStore.layThongTinHienTai()
  if (!xacThucStore.daDangNhap) {
    router.push('/login')
    return
  }
  if (typeof document !== 'undefined') {
    apDungThemeQuanTri(sessionStorage.getItem('nutridalat_theme_quan_tri') === 'dark')
  }
  if (danhSachMenu.value.some(item => item.ma === route.query.tab)) chuyenTab(route.query.tab)
  taiDanhSachDonHang()
})
</script>

<template>
  <div class="bo-cuc-quan-tri">
    <!-- ============================================================
         SIDEBAR ĐIỀU HÀNH CHUYÊN NGHIỆP (ENTERPRISE SIDEBAR)
         ============================================================ -->
    <div class="cot-sidebar-quan-tri">
    <aside class="thanh-dieu-huong-sidebar" :class="{ 'thu-gon': thuGonSidebar }">
      <div class="dau-sidebar">
        <RouterLink to="/" class="thuong-hieu-quan-tri" aria-label="NutriDaLat — Trở lại cửa hàng">
          <LogoNutriDaLat bien-the="bieu-tuong" an-mo-ta class="dau-hieu-quan-tri" />
          <span class="ten-thuong-hieu-quan-tri">
            <strong>NutriDaLat</strong>
            <small>Quà tặng &amp; Đặc sản Đà Lạt</small>
          </span>
        </RouterLink>

        <button
          type="button"
          class="nut-thu-gon d-none d-lg-inline-flex"
          :aria-label="thuGonSidebar ? 'Mở rộng menu quản trị' : 'Thu gọn menu quản trị'"
          :aria-expanded="!thuGonSidebar"
          aria-controls="menu-quan-tri"
          @click="thuGonSidebar = !thuGonSidebar"
        >
          <component :is="thuGonSidebar ? ChevronRight : ChevronLeft" :size="16" />
        </button>
        <button type="button" class="nut-menu-di-dong d-lg-none" :aria-expanded="moMenuDiDong" aria-controls="menu-quan-tri"
          @click="moMenuDiDong = !moMenuDiDong">
          <component :is="moMenuDiDong ? X : Menu" :size="17" /> Menu
        </button>
      </div>

      <nav id="menu-quan-tri" class="danh-sach-menu-sidebar" :class="{ 'menu-dang-mo': moMenuDiDong }" aria-label="Điều hướng quản trị">
        <div v-for="nhom in nhomMenu" :key="nhom.tieuDe" class="khoi-nhom-menu">
          <div class="adm-nav-cap">{{ nhom.tieuDe }}</div>
          <ul class="list-unstyled mb-0">
            <li v-for="item in nhom.items" :key="item.ma">
              <button
                type="button"
                class="nav-link-item"
                :class="{ 'active-menu': tabHienTai === item.ma }"
                :aria-label="item.ten"
                :aria-current="tabHienTai === item.ma ? 'page' : undefined"
                :title="item.ten"
                @click="chuyenTab(item.ma)"
              >
                <component :is="item.icon" :size="17" class="flex-shrink-0" />
                <span class="ten-menu">{{ item.ten }}</span>
                <span v-if="item.badge === 'orders' && soDonChoXacNhan > 0" class="badge-counter">{{ soDonChoXacNhan }}</span>
              </button>
            </li>
          </ul>
        </div>
      </nav>

      <RouterLink to="/" class="ve-cua-hang" aria-label="Trở lại cửa hàng">
        <ArrowUpRight :size="16" />
        <span>Trở lại cửa hàng</span>
      </RouterLink>
    </aside>
    </div>

    <div class="khung-chinh-portal">
      <header class="topbar-portal">
        <span class="duong-dan-quan-tri">Quản trị <span aria-hidden="true">/</span> <strong>{{ layTenTabHienTai() }}</strong></span>
        <div class="tai-khoan-quan-tri">
          <span class="avatar-quan-tri" aria-hidden="true">{{ layChuCaiDau(xacThucStore.nguoiDung?.hoTen) }}</span>
          <span class="ten-tai-khoan-quan-tri">{{ xacThucStore.nguoiDung?.hoTen || nhanVaiTro }}<small>{{ nhanVaiTro }}</small></span>
          <button type="button" class="nut-tai-khoan"
            :aria-label="cheDoToi ? 'Chuyển sang giao diện sáng' : 'Chuyển sang giao diện tối'"
            @click="toggleTheme">
            <component :is="cheDoToi ? Sun : Moon" :size="17" />
          </button>
          <button type="button" class="nut-tai-khoan" aria-label="Đăng xuất" @click="dangXuat">
            <LogOut :size="17" />
          </button>
        </div>
      </header>

      <!-- VÙNG NỘI DUNG NẰM DƯỚI TOPBAR -->
      <main
        class="vung-noi-dung-cuon flex-grow-1"
        :class="{ 'chuyen-canh-hien-ra': vuaChuyenVao }"
        style="--thu-tu: 2;"
      >
        <div v-if="tabHienTai === 'tong-quan'" class="mo-dau-quan-tri">
          <div class="mo-dau-noi-dung">
            <h1>Tổng quan</h1>
            <p>Đơn hàng, giá trị bán hàng và sản phẩm trong tuần.</p>
            <button type="button" class="nut-lam-moi-tong-quan" :disabled="dangTai" @click="lamMoiQuanTri">
              <RefreshCw :size="15" :class="{ 'spin-anim': dangTai }" /> Làm mới
            </button>
          </div>
          <div class="viec-can-lam">
            <span class="viec-can-lam-icon"><Clock :size="20" /></span>
            <div>
              <strong>{{ dangTai ? 'Đang tải đơn hàng' : thongBaoLoi ? 'Chưa tải được đơn hàng' : soDonChoXacNhan + ' đơn chờ xác nhận' }}</strong>
              <button type="button" :disabled="dangTai" @click="locTheoTrangThaiNhanh(soDonChoXacNhan ? 'CHO_XAC_NHAN' : '')">
                {{ soDonChoXacNhan ? 'Xem đơn cần xử lý' : 'Mở danh sách đơn' }} <ArrowRight :size="16" />
              </button>
            </div>
          </div>
        </div>
        <div v-else class="tieu-de-trang-quan-tri">
          <h1>{{ layTenTabHienTai() }}</h1>
          <button v-if="tabHienTai === 'don-hang'" type="button" class="admin-btn admin-btn-secondary"
            :disabled="dangTai" @click="lamMoiQuanTri">
            <RefreshCw :size="15" :class="{ 'spin-anim': dangTai }" /> Làm mới
          </button>
        </div>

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
        <div v-if="tabHienTai === 'tong-quan'" class="tab-tong-quan">
          <div class="tong-quan-chi-so" aria-label="Chỉ số đơn hàng">
            <article v-for="muc in chiSoTongQuan" :key="muc.ten" class="admin-card the-chi-so">
              <div class="d-flex justify-content-between align-items-center gap-2">
                <span class="nhan-chi-so">{{ muc.ten }}</span>
                <span class="dau-chi-so" :class="muc.mau"><component :is="muc.icon" :size="18" /></span>
              </div>
              <strong>{{ dangTai && !danhSachDonHang.length ? '…' : muc.giaTri }}</strong>
              <small>{{ muc.moTa }}</small>
            </article>
          </div>

          <TongQuanBaoCao
            v-if="coBaoCaoTongQuan"
            :lan-lam-moi="lanLamMoiBaoCao"
            @mo-bao-cao="chuyenTab('thong-ke')"
          />

          <!-- Đơn hàng gần đây -->
          <div class="admin-card p-4 mb-4">
            <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
              <h2 class="h6 fw-semibold text-heading mb-0">Đơn hàng gần đây</h2>
              <button type="button" class="admin-btn admin-btn-secondary admin-btn-sm" @click="chuyenTab('don-hang')">
                Xem tất cả <ArrowRight :size="14" />
              </button>
            </div>

            <p v-if="dangTai && !donHangGanDay.length" class="text-muted small mb-0" role="status">Đang tải đơn hàng…</p>
            <p v-else-if="!donHangGanDay.length" class="text-muted small mb-0">Chưa có đơn hàng.</p>
            <div v-else class="admin-table-container">
              <div class="table-responsive">
                <table class="admin-table">
                  <thead>
                    <tr>
                      <th style="width: 130px;">Mã Đơn</th>
                      <th>Khách Hàng & SĐT</th>
                      <th>Địa Chỉ Nhận</th>
                      <th class="text-end" style="width: 140px;">Thu COD</th>
                      <th class="text-center" style="width: 140px;">Trạng Thái</th>
                      <th class="text-center" style="width: 180px;">Thao Tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="don in donHangGanDay" :key="don.id">
                      <td>
                        <button type="button" class="btn btn-link p-0 text-success font-monospace small ma-don-lien-ket" @click="xemChiTiet(don.id)">{{ don.maDonHang }}</button>
                      </td>
                      <td>
                        <div class="fw-semibold text-heading">{{ don.hoTenNguoiNhan }}</div>
                        <a :href="`tel:${don.soDienThoai}`" class="text-decoration-none text-muted extra-small d-inline-flex align-items-center gap-1 mt-0.5">
                          <Phone :size="12" class="text-success" />
                          <span>{{ don.soDienThoai }}</span>
                        </a>
                      </td>
                      <td class="text-muted small text-truncate" style="max-width: 220px;">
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
                      <td class="text-center">
                        <div class="d-inline-flex gap-1.5">
                          <button
                            v-if="don.trangThai === 'CHO_XAC_NHAN' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN')"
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
            </div>
          </div>
          <!-- QUY TRÌNH PIPELINE VẬN HÀNH ĐƠN HÀNG TRỰC QUAN (FLOW PIPELINE) -->
          <div class="admin-card p-4 mb-4">
            <div class="d-flex align-items-center justify-content-between mb-3.5">
              <div>
                <h2 class="h6 fw-bold text-heading mb-0.5">Quy trình xử lý đơn hàng & tồn kho</h2>
                <span class="text-muted small">Nhấn vào từng bước để lọc danh sách đơn hàng tương ứng</span>
              </div>
              <button class="admin-btn admin-btn-secondary admin-btn-sm" @click="chuyenTab('don-hang')">
                <span>Xem toàn bộ đơn</span>
                <ArrowRight :size="14" />
              </button>
            </div>

            <div class="row g-2.5 text-center">
              <div class="col-12 col-sm-6 col-md">
                <button type="button"
                  class="step-pipeline-card w-100 h-100 p-3 rounded-3 border text-start cursor-pointer"
                  :class="{ 'step-active-warning': soDonChoXacNhan > 0 }"
                  @click="locTheoTrangThaiNhanh('CHO_XAC_NHAN')"
                >
                  <span class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 1</span>
                    <span class="badge rounded-pill bg-warning text-dark px-2 py-0.5 fw-bold">{{ soDonChoXacNhan }}</span>
                  </span>
                  <strong class="d-block small text-heading">Chờ Xác Nhận</strong>
                  <span class="extra-small text-muted">Gọi điện khách trong 24h</span>
                </button>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <button type="button"
                  class="step-pipeline-card w-100 h-100 p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_CHUAN_BI')"
                >
                  <span class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 2</span>
                    <span class="badge rounded-pill bg-info text-white px-2 py-0.5 fw-bold">{{ soDonDangChuanBi }}</span>
                  </span>
                  <strong class="d-block small text-heading">Đang Đóng Gói</strong>
                  <span class="extra-small text-muted">Thủ kho xuất tem & thùng</span>
                </button>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <button type="button"
                  class="step-pipeline-card w-100 h-100 p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('DANG_GIAO')"
                >
                  <span class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 3</span>
                    <span class="badge rounded-pill bg-primary text-white px-2 py-0.5 fw-bold">{{ soDonDangGiao }}</span>
                  </span>
                  <strong class="d-block small text-heading">Đang Giao COD</strong>
                  <span class="extra-small text-muted">Bưu tá phát đồng kiểm</span>
                </button>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <button type="button"
                  class="step-pipeline-card w-100 h-100 p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('GIAO_THANH_CONG')"
                >
                  <span class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Bước 4</span>
                    <span class="badge rounded-pill bg-success text-white px-2 py-0.5 fw-bold">{{ soDonHoanThanh }}</span>
                  </span>
                  <strong class="d-block small text-heading">Giao Thành Công</strong>
                  <span class="extra-small text-muted">Thu tiền COD hoàn tất</span>
                </button>
              </div>

              <div class="col-12 col-sm-6 col-md">
                <button type="button"
                  class="step-pipeline-card w-100 h-100 p-3 rounded-3 border text-start cursor-pointer"
                  @click="locTheoTrangThaiNhanh('CHO_HOAN_HANG')"
                >
                  <span class="d-flex align-items-center justify-content-between mb-1.5">
                    <span class="extra-small text-muted text-uppercase fw-bold">Khép kín</span>
                    <span class="badge rounded-pill bg-secondary text-white px-2 py-0.5 fw-bold">
                      {{ danhSachDonHang.filter(d => ['CHO_HOAN_HANG', 'DA_HOAN_HANG'].includes(d.trangThai)).length }}
                    </span>
                  </span>
                  <strong class="d-block small text-heading">Hàng Hoàn Kho</strong>
                  <span class="extra-small text-muted">Kiểm định chuẩn D-06</span>
                </button>
              </div>
            </div>
          </div>

        </div>

        <!-- ============================================================
             TAB 2: QUẢN LÝ ĐƠN HÀNG & VẬN HÀNH COD (ORDERS MANAGEMENT)
             ============================================================ -->
        <div v-else-if="tabHienTai === 'don-hang'" class="tab-don-hang" :class="{ 'co-chi-tiet': moModalChiTiet }">
          <div class="bo-loc-don admin-card">
            <div class="thanh-loc-nhanh" role="group" aria-label="Lọc nhanh theo trạng thái">
              <button
                v-for="[ma, ten] in [['', 'Tất cả'], ['CHO_XAC_NHAN', 'Chờ xác nhận'], ['DANG_GIAO', 'Đang giao'], ['GIAO_THANH_CONG', 'Đã giao']]"
                :key="ma" type="button" :aria-pressed="trangThaiLoc === ma" @click="locTheoTrangThaiNhanh(ma)"
              >{{ ten }}</button>
            </div>

            <form class="tim-va-loc-don" role="search" @submit.prevent="taiDanhSachDonHang">
              <div class="o-tim-don">
                <Search :size="17" aria-hidden="true" />
                <input v-model="tuKhoa" type="text" class="admin-input" autocomplete="off"
                  aria-label="Tìm đơn hàng" placeholder="Mã đơn, số điện thoại hoặc người nhận" />
                <button v-if="tuKhoa" type="button" class="nut-xoa-tim" aria-label="Xóa từ khóa"
                  @click="tuKhoa = ''; taiDanhSachDonHang()"><X :size="16" /></button>
              </div>
              <select v-model="trangThaiLoc" class="admin-select" aria-label="Trạng thái đơn hàng" @change="taiDanhSachDonHang">
                <option value="">Tất cả trạng thái</option>
                <option v-for="[ma, ten] in trangThaiDonHang" :key="ma" :value="ma">{{ ten }}</option>
              </select>
              <button class="admin-btn admin-btn-primary" type="submit">Tìm kiếm</button>
            </form>
          </div>

          <!-- Bảng danh sách đơn hàng -->
          <div class="admin-table-container bang-don-hang" :aria-busy="dangTai">
            <div class="so-ket-qua-don"><strong>Danh sách đơn</strong><span aria-live="polite">{{ dangTai ? 'Đang tải…' : tongSoDon + ' kết quả' }}</span></div>
            <div class="table-responsive">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th style="width: 140px;">Mã Đơn Hàng</th>
                    <th>Người Nhận & SĐT</th>
                    <th>Địa Chỉ Giao Hàng</th>
                    <th class="text-end" style="width: 130px;">Thu COD</th>
                    <th class="text-center" style="width: 150px;">Trạng Thái</th>
                    <th class="text-center" style="width: 140px;">Thời Gian</th>
                    <th class="text-center" style="min-width: 180px;">Thao Tác Nghiệp Vụ</th>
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
                  <tr v-for="don in (dangTai ? [] : danhSachDonHang)" :key="don.id" :class="{ 'don-dang-chon': moModalChiTiet && donHangChiTiet?.id === don.id }">
                    <td>
                      <div class="d-flex align-items-center gap-1.5">
                        <button type="button" class="btn btn-link p-0 text-success font-monospace small ma-don-lien-ket" @click="xemChiTiet(don.id)">{{ don.maDonHang }}</button>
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
          </div>
          <div v-if="moModalChiTiet" class="admin-modal-backdrop chi-tiet-ben" @click.self="dongChiTiet" @keydown.esc.stop="dongChiTiet">
            <section class="admin-modal-card" aria-labelledby="tieu-de-chi-tiet-don" @keydown.tab="giuTieuDiemChiTiet" style="max-width: 780px;">
              <div class="admin-modal-header">
                <div class="d-flex align-items-center gap-2">
                  <Package :size="20" class="text-success" />
                  <h2 id="tieu-de-chi-tiet-don" class="h6 fw-bold text-heading mb-0">{{ donHangChiTiet?.maDonHang || 'Chi tiết đơn hàng' }}</h2>
                  <span class="admin-badge" :class="layMauTrangThai(donHangChiTiet?.trangThai)">
                    {{ layTenTrangThai(donHangChiTiet?.trangThai) }}
                  </span>
                </div>
                <div class="d-flex align-items-center gap-2">
                  <button
                    type="button"
                    class="admin-btn admin-btn-secondary admin-btn-sm"
                    :disabled="!donHangChiTiet"
                    @click="inHoaDon()"
                  >
                    <Printer :size="14" />
                    <span>In Phiếu COD</span>
                  </button>
                  <button ref="nutDongChiTiet" type="button" class="nut-tai-khoan" aria-label="Đóng chi tiết đơn hàng" @click="dongChiTiet"><X :size="19" /></button>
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
                      <div class="col-12" v-if="donHangChiTiet.createdAt"><strong>Ngày đặt:</strong> {{ new Date(donHangChiTiet.createdAt).toLocaleString('vi-VN') }}</div>
                      <div class="col-12"><strong>Địa chỉ giao:</strong> {{ donHangChiTiet.diaChiChiTiet }}, {{ donHangChiTiet.tenPhuongXa }}, {{ donHangChiTiet.tenTinhThanh }}</div>
                      <div class="col-12" v-if="donHangChiTiet.ghiChuGiaoHang">
                        <strong>Ghi chú:</strong> <span class="fst-italic text-muted">"{{ donHangChiTiet.ghiChuGiaoHang }}"</span>
                      </div>

                      <div class="col-12 mt-2">
                        <a
                          :href="'https://www.google.com/maps/search/?api=1&query=' + encodeURIComponent(
                            [donHangChiTiet.diaChiChiTiet, donHangChiTiet.tenPhuongXa, donHangChiTiet.tenTinhThanh].filter(Boolean).join(', ')
                          )"
                          target="_blank"
                          rel="noopener noreferrer"
                          class="d-inline-flex align-items-center gap-1 text-success fw-semibold"
                        >
                          <MapPin :size="14" /> Xem địa chỉ trên Google Maps <ArrowUpRight :size="13" />
                        </a>
                      </div>
                    </div>
                  </div>

                  <h6 class="fw-semibold text-heading mb-2">Sản phẩm</h6>
                  <ul class="danh-sach-dong-don list-unstyled mb-3">
                    <li v-for="dong in donHangChiTiet.danhSachDongHang" :key="dong.id">
                      <div>
                        <div class="fw-semibold">{{ dong.tenSanPham }}</div>
                        <div class="extra-small text-muted">{{ dong.tenBienThe }} · {{ dong.sku }}</div>
                        <div class="extra-small text-muted">{{ dong.soLuong }} × {{ dinhDangTienVnd(dong.donGia) }}</div>
                      </div>
                      <strong class="text-nowrap">{{ dinhDangTienVnd(dong.thanhTien) }}</strong>
                    </li>
                  </ul>

                  <!-- Bảng tổng hợp chi phí COD -->
                  <div class="d-flex justify-content-end">
                    <div class="p-3 rounded-3" style="width: 100%; background-color: var(--ad-surface-subtle); border: 1px solid var(--ad-border);">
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
                  <button
                    v-if="donHangChiTiet.trangThai === 'CHO_XAC_NHAN' && xacThucStore.coQuyen('DON_HANG_XAC_NHAN')"
                    type="button"
                    class="admin-btn admin-btn-primary w-100 justify-content-center mt-3"
                    @click="yeuCauXacNhanDon(donHangChiTiet.id)"
                  >
                    <Check :size="16" /> Xác nhận đơn
                  </button>
                </div>
              </div>
            </section>
          </div>

        </div>

        <!-- ============================================================
             TAB 3: KHO HÀNG & BIẾN THỂ (INVENTORY & PRODUCT MANAGEMENT)
             ============================================================ -->
        <BieuPhiVanChuyenTab v-else-if="tabHienTai === 'phi-van-chuyen'" />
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
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  --ad-sidebar-bg: #102f23;
  --ad-sidebar-text: #bed0be;
  --ad-sidebar-hover: #ffffff12;
  --ad-sidebar-active-bg: #cae6c929;
}

:global(:root:not([data-theme="dark"])) .bo-cuc-quan-tri {
  --ad-bg: #f4f6f3;
  --ad-surface-subtle: #f4f7f1;
  --ad-border: #dfe7dc;
  --ad-border-subtle: #e9eee6;
  --ad-text-heading: #253e31;
  --ad-text-body: #344a3d;
  --ad-text-muted: #536a59;
  --ad-primary-subtle: #e4ede1;
  --ad-shadow-sm: 0 1px 2px #173e2b08;
  --ad-radius-lg: 15px;
  --ad-radius-md: 10px;
}

.cot-sidebar-quan-tri { background: var(--ad-sidebar-bg); }

.thanh-dieu-huong-sidebar {
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  height: 100dvh;
  width: 235px;
  padding: 24px 14px 18px;
  background: var(--ad-sidebar-bg);
  color: var(--ad-sidebar-text);
  z-index: 20;
}

.dau-sidebar { display: flex; align-items: center; justify-content: space-between; gap: 4px; padding-inline: 4px; }
.thuong-hieu-quan-tri { display: flex; align-items: center; gap: 9px; min-width: 0; color: #f3e6c0; text-decoration: none; }
.thuong-hieu-quan-tri:hover { color: #fff7df; }
.ten-thuong-hieu-quan-tri { display: grid; gap: 2px; }
.ten-thuong-hieu-quan-tri strong { font: 600 1.35rem/1.1 Georgia, serif; }
.ten-thuong-hieu-quan-tri small { font-size: .59rem; color: #c3d4bf; white-space: nowrap; }

.nut-thu-gon, .nut-tai-khoan {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  min-height: 32px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: inherit;
}

.nut-thu-gon { min-width: 22px; min-height: 28px; padding: 3px; }
.nut-thu-gon:hover { background: var(--ad-sidebar-hover); }
.nut-tai-khoan:hover { background: var(--ad-surface-subtle); }
.thanh-dieu-huong-sidebar.thu-gon { width: 78px; padding-inline: 10px; }
.thu-gon .dau-sidebar { flex-direction: column; gap: .4rem; }
.thu-gon :is(.ten-thuong-hieu-quan-tri, .adm-nav-cap, .ten-menu, .ve-cua-hang span, .badge-counter) { display: none; }
.thu-gon .nav-link-item, .thu-gon .ve-cua-hang { justify-content: center; }

.danh-sach-menu-sidebar { flex: 1; overflow: auto; margin-top: 25px; }
.khoi-nhom-menu + .khoi-nhom-menu { margin-top: .7rem; }
.danh-sach-menu-sidebar .adm-nav-cap { color: #b0c3af; opacity: 1; margin: 0 0 .3rem; padding-left: .65rem; letter-spacing: .08em; font-size: .64rem; }
.nav-link-item, .ve-cua-hang {
  display: flex;
  width: 100%;
  align-items: center;
  gap: .6rem;
  text-align: left;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: var(--ad-sidebar-text);
  font-size: .8rem;
  padding: .63rem .65rem;
  text-decoration: none;
}

.nav-link-item:hover, .ve-cua-hang:hover { color: #fff; background: var(--ad-sidebar-hover); }
.nav-link-item.active-menu { color: #fff; background: var(--ad-sidebar-active-bg); font-weight: 600; }
.badge-counter { margin-left: auto; font-size: .67rem; padding: .08rem .4rem; border-radius: 999px; background: #e7c487; color: #193b29; }
.ve-cua-hang { margin-top: .75rem; }

.khung-chinh-portal { min-width: 0; min-height: 100dvh; padding: 22px clamp(16px, 3.2vw, 45px) 50px; }
.topbar-portal {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: .6rem 1rem;
  min-height: 39px;
  margin-bottom: 1.8rem;
  color: var(--ad-text-muted);
  font-size: .78rem;
}

.duong-dan-quan-tri span { margin-inline: .35rem; opacity: .75; }
.tai-khoan-quan-tri { display: flex; align-items: center; gap: .45rem; }
.avatar-quan-tri { display: grid; place-items: center; width: 33px; height: 33px; border-radius: 50%; background: var(--ad-primary-subtle); color: var(--ad-text-heading); font-weight: 600; }
.ten-tai-khoan-quan-tri { color: var(--ad-text-body); margin-right: .35rem; }
.tieu-de-trang-quan-tri { display: flex; justify-content: space-between; align-items: flex-start; gap: .65rem; margin-bottom: 1.35rem; }
.tieu-de-trang-quan-tri h1 { color: var(--ad-text-heading); font-size: clamp(1.4rem, 2.35vw, 2rem); letter-spacing: -.035em; margin: 0; }
.tieu-de-trang-quan-tri p { color: var(--ad-text-muted); margin: .35rem 0 0; font-size: .84rem; }
.tieu-de-trang-quan-tri .admin-btn { flex: none; }
.vung-noi-dung-cuon { min-width: 0; }

.bo-cuc-quan-tri :deep(.admin-kpi-card) { box-shadow: none; }
.bo-cuc-quan-tri :deep(.admin-kpi-card::before) { display: none; }
.bo-cuc-quan-tri :deep(.admin-kpi-icon) { width: 33px; height: 33px; background: var(--ad-primary-subtle) !important; color: var(--ad-text-heading) !important; }
.bo-cuc-quan-tri :deep(.admin-table thead th) { text-transform: none; letter-spacing: 0; font-weight: 600; }

@media (max-width: 1199px) {
  .thanh-dieu-huong-sidebar { width: 208px; padding-inline: 12px; }
}

@media (max-width: 991.98px) {
  .bo-cuc-quan-tri { grid-template-columns: minmax(0, 1fr); }
  .thanh-dieu-huong-sidebar, .thanh-dieu-huong-sidebar.thu-gon { position: static; height: auto; width: 100%; padding: 13px 14px 9px; }
  .thu-gon .dau-sidebar { flex-direction: row; }
  .thu-gon :is(.ten-thuong-hieu-quan-tri, .ten-menu) { display: grid; }
  .danh-sach-menu-sidebar { display: none; }
  .danh-sach-menu-sidebar.menu-dang-mo { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1rem; margin-top: 1rem; }
  .khoi-nhom-menu + .khoi-nhom-menu { margin-top: 0; }
  .ve-cua-hang { display: none; }
  .topbar-portal { margin-bottom: 1.25rem; }
}

@media (max-width: 575px) {
  .ten-tai-khoan-quan-tri { display: none; }
  .topbar-portal { font-size: .71rem; }
}

.text-heading {
  color: var(--ad-text-heading);
}

.text-subtle {
  color: var(--ad-text-subtle);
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

.tab-don-hang { min-width:0; }
.don-dang-chon > td { background:var(--ad-primary-subtle); }
@media (min-width: 1200px) {
  .tab-don-hang.co-chi-tiet { display:grid; grid-template-columns:minmax(0,1.5fr) minmax(330px,1fr); gap:1rem; align-items:start; }
  .tab-don-hang.co-chi-tiet .bo-loc-don { grid-column: 1 / -1; }
  .tab-don-hang .chi-tiet-ben { position:sticky; top:5rem; inset-inline:auto; bottom:auto; width:100%; height:auto; display:block; padding:0; background:transparent; backdrop-filter:none; z-index:1; }
  .chi-tiet-ben .admin-modal-card { width:100%; max-height:80vh; border:1px solid var(--ad-border); box-shadow:none; }
  .chi-tiet-ben .admin-modal-header { flex-wrap:wrap; gap:.5rem; }
  .tab-don-hang.co-chi-tiet .bang-don-hang :is(td, th):is(:nth-child(3), :nth-child(6)) { display: none; }
  .tab-don-hang.co-chi-tiet .bang-don-hang :is(td, th) { padding-inline: .65rem; }
  .tab-don-hang.co-chi-tiet .bang-don-hang th:last-child { min-width: 8rem !important; }
  .tab-don-hang.co-chi-tiet .bang-don-hang td:nth-child(4) { white-space: nowrap; }
}
@media (prefers-reduced-motion: no-preference) {
  .thanh-loc-nhanh button, .nav-link-item, .admin-card { transition: background-color .18s, box-shadow .2s; }
  .admin-card:hover { box-shadow:0 5px 20px #244f3814; }
  .chi-tiet-ben .admin-modal-card { animation: mo-chi-tiet .22s ease-out; }
}
@keyframes mo-chi-tiet { from { opacity:0; transform:translateX(14px); } to { opacity:1; transform:none; } }
@media (prefers-reduced-motion: no-preference) {
  .tab-tong-quan > * { animation: hien-khoi-quan-tri .4s ease-out both; }
  .tab-tong-quan > :nth-child(2) { animation-delay: 60ms; }
  .tab-tong-quan > :nth-child(3) { animation-delay: 120ms; }
}

@keyframes hien-khoi-quan-tri {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: none; }
}

@media (prefers-reduced-motion: reduce) {
  .chuyen-canh-hien-ra, .spin-anim { animation: none; }
  .step-pipeline-card, .nav-link-item { transition: none; }
  .step-pipeline-card:hover { transform: none; }
}


.ma-don-lien-ket { white-space: nowrap; }
.danh-sach-dong-don li { display: flex; justify-content: space-between; gap: .75rem; padding-block: .65rem; font-size: .83rem; border-block-end: 1px solid var(--ad-border-subtle); }


.topbar-portal { padding-block: .25rem .85rem; border-bottom: 1px solid var(--ad-border); margin-bottom: 1.35rem; }
.duong-dan-quan-tri strong { font-weight: 600; color: var(--ad-text-heading); }
.ten-tai-khoan-quan-tri small { display: block; color: var(--ad-text-muted); font-size: .68rem; }
.avatar-quan-tri { width: 36px; height: 36px; }
.nut-tai-khoan, .nut-menu-di-dong { min-height: 36px; padding: .4rem .55rem; }
.nut-menu-di-dong { display: inline-flex; align-items: center; gap: .35rem; border-radius: 8px; border: 1px solid #c3d4bf44; color: #fff; background: #ffffff0e; font-size: .78rem; }
.bo-cuc-quan-tri :is(button, select, input, a):focus-visible { outline: 2px solid #ad8548; outline-offset: 3px; }
.danh-sach-menu-sidebar .nav-link-item { min-height: 39px; }
.nav-link-item.active-menu { box-shadow: inset 3px 0 #bad5a8; }
.mo-dau-quan-tri { position: relative; overflow: hidden; isolation: isolate; display: grid; align-items: center; grid-template-columns: minmax(0,1fr) minmax(235px, .48fr); gap: 1.6rem; padding: clamp(1.15rem, 3vw, 2.15rem); border-radius: 19px; margin-bottom: 1.2rem; background: linear-gradient(115deg,#133c2c,#225642 82%); color: #fffdf7; }
.mo-dau-quan-tri::before { content: ''; position: absolute; z-index: -1; inset: 0; background: repeating-radial-gradient(ellipse at 100% 120%,transparent 0 20px,#ebf0da14 21px 22px,transparent 23px 29px); mask-image: linear-gradient(90deg,transparent 36%,black); }
.mo-dau-noi-dung h1 { font: 500 clamp(1.85rem, 3vw, 2.85rem)/1.08 Georgia, serif; letter-spacing: -.035em; margin: 0; }
.mo-dau-noi-dung p { color: #e0ebdc; margin-block: .6rem .95rem; font-size: .85rem; }
.nut-lam-moi-tong-quan, .viec-can-lam button { display: inline-flex; align-items: center; gap: .45rem; border: 0; color: inherit; background: transparent; font-size: .76rem; font-weight: 600; min-height: 34px; }
.nut-lam-moi-tong-quan { border: 1px solid #e1eddb59; padding: .24rem .65rem; border-radius: 7px; }
.nut-lam-moi-tong-quan:hover, .viec-can-lam button:hover { background: #ffffff18; }
.viec-can-lam { display: flex; align-items: center; gap: .7rem; border: 1px solid #d2efd454; border-radius: 12px; padding: .8rem; background: #ffffff0c; }
.viec-can-lam strong { display: block; font-size: .92rem; }
.viec-can-lam-icon, .dau-chi-so { flex: none; display: grid; place-items: center; width: 36px; height: 36px; border-radius: 9px; }
.viec-can-lam-icon { background: #f0d69d; color: #422f18; }
.viec-can-lam button { margin-top: .15rem; padding: .25rem 0; color: #f7e1b1; }
.tong-quan-chi-so { display: grid; grid-template-columns: repeat(4,minmax(0,1fr)); gap: .85rem; margin-bottom: 1.2rem; }
.the-chi-so { padding: 1rem; display: grid; gap: .6rem; box-shadow: none; }
.nhan-chi-so, .the-chi-so small { color: var(--ad-text-muted); font-size: .75rem; }
.the-chi-so strong { font-variant-numeric: tabular-nums; color: var(--ad-text-heading); font-size: clamp(1.3rem, 1.85vw, 1.8rem); line-height: 1.1; letter-spacing: -.035em; }
.mau-la { background: var(--ad-primary-subtle); color: var(--ad-text-heading); }
.mau-da { background: var(--ad-surface-subtle); color: var(--ad-text-heading); }
.mau-tra { background: var(--ad-warning-bg); color: var(--ad-warning-text); }
.mau-suong { background: var(--ad-info-bg); color: var(--ad-info-text); }
.bo-loc-don { padding: .9rem; margin-bottom: 1rem; }
.thanh-loc-nhanh { display: flex; gap: .2rem; overflow: auto; border-bottom: 1px solid var(--ad-border); margin: -.45rem -.9rem .8rem; padding-inline: .7rem; }
.thanh-loc-nhanh button { white-space: nowrap; border: 0; border-bottom: 2px solid transparent; background: transparent; padding: .65rem .75rem; color: var(--ad-text-muted); font-size: .82rem; font-weight: 600; }
.thanh-loc-nhanh button[aria-pressed="true"] { border-color: var(--ad-primary); color: var(--ad-text-heading); }
.thanh-loc-nhanh button:hover { background: var(--ad-surface-subtle); }
.thanh-loc-nhanh button:focus-visible { outline-offset: -3px !important; }
.tim-va-loc-don { display: grid; grid-template-columns: minmax(0,1fr) minmax(145px, .38fr) auto; align-items: stretch; gap: .6rem; }
.o-tim-don { position: relative; }
.o-tim-don > svg { position: absolute; inset: 50% auto auto .72rem; transform: translateY(-50%); color: var(--ad-text-muted); pointer-events: none; }
.o-tim-don .admin-input { padding-inline: 2.3rem; height: 100%; }
.nut-xoa-tim { position: absolute; top: 50%; right: .3rem; transform: translateY(-50%); display: grid; place-items: center; width: 32px; height: 32px; background: transparent; color: var(--ad-text-muted); border-radius: 5px; border: 0; }
.so-ket-qua-don { display: flex; align-items: center; justify-content: space-between; padding: .9rem 1rem; }
.so-ket-qua-don strong { font-size: .92rem; color: var(--ad-text-heading); }
.so-ket-qua-don span { color: var(--ad-text-muted); font-size: .75rem; }
.bang-don-hang .admin-table tbody td { vertical-align: middle; padding-block: .85rem; }
.ma-don-lien-ket { text-decoration: none; font-size: .78rem; }
.ma-don-lien-ket:hover { text-decoration: underline; }
.chi-tiet-ben .admin-modal-header { padding: .8rem 1rem; background: var(--ad-surface-subtle); }
.chi-tiet-ben .admin-modal-body { padding: 1rem; }
.step-pipeline-card:focus-visible { border-color: var(--ad-primary) !important; }
@media (max-width: 1199px) { .tong-quan-chi-so { grid-template-columns: repeat(2,minmax(0,1fr)); } }
@media (max-width: 767px) {
  .mo-dau-quan-tri { grid-template-columns: minmax(0,1fr); gap: .85rem; border-radius: 14px; }
  .tim-va-loc-don { grid-template-columns: minmax(0,1fr) auto; }
  .o-tim-don { grid-column: 1 / -1; }
  .bang-don-hang :is(td,th):is(:nth-child(3),:nth-child(6)) { display: none; }
  .bang-don-hang td:nth-child(4) { white-space: nowrap; }
  .bang-don-hang :is(td,th) { padding-inline: .65rem; }
}
@media (max-width: 575px) {
  .the-chi-so { padding: .72rem; gap: .45rem; }
  .the-chi-so strong { overflow-wrap: anywhere; }
  .dau-chi-so { width: 31px; height: 31px; }
  .thanh-loc-nhanh button { padding-inline: .54rem; font-size: .73rem; }
}

@media print {
  .bo-cuc-quan-tri:has(#vung-in-hoa-don-admin) { display: block; background: #fff; color: #111; }
  .bo-cuc-quan-tri:has(#vung-in-hoa-don-admin) > :not(#vung-in-hoa-don-admin) { display: none !important; }
}

.dau-hieu-quan-tri { --rong-logo: 40px; }
.logo-phieu-in { margin: 9.5px; }
</style>
