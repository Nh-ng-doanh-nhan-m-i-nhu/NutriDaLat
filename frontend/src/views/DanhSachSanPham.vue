<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { AlertCircle, ArrowLeft, ArrowRight, Search } from 'lucide-vue-next'
import { anhTrungBay, laAnhMinhHoaAI } from '@/utils/baoBi'
import { taoSlug, tenDanhMucNgan } from '@/utils/danhMuc'
import { goiApi, dinhDangTienVnd } from '@/services/apiClient'

const route = useRoute()
const router = useRouter()
const danhSachDanhMuc = ref([])
const danhSachSanPham = ref([])
const tuKhoa = ref('')
const danhMucDuocChon = ref('')
const sapXep = ref('mac-dinh')
const dangTai = ref(true)
const thongBaoLoi = ref('')
const anhLoi = ref(new Set())
const trangDaTai = ref(0)
const tongSoTrang = ref(0)
const tongSoSanPham = ref(0)
let taiDanhMuc

const danhMucHienTai = computed(() => danhSachDanhMuc.value.find(dm => dm.slug === danhMucDuocChon.value))
const sanPhamHienThi = computed(() => {
  const sanPham = [...danhSachSanPham.value]
  const gia = sp => Number(sp.giaThapNhat ?? sp.giaTu ?? 0)
  if (sapXep.value === 'gia-tang') return sanPham.sort((a, b) => gia(a) - gia(b))
  if (sapXep.value === 'gia-giam') return sanPham.sort((a, b) => gia(b) - gia(a))
  if (sapXep.value === 'ten-az') return sanPham.sort((a, b) => a.ten.localeCompare(b.ten, 'vi'))
  return sanPham
})


const daySanPham = ref(null)
const viTriDangXem = ref(0)
const cheDoDay = ref(false)
const theSanPham = computed(() => sanPhamHienThi.value.map(sp => ({
  sp, src: anhTrungBay(sp, anhLoi.value),
})))
const coAnhMinhHoaAI = computed(() => theSanPham.value.some(the => laAnhMinhHoaAI(the.src)))
const sanPhamTrongDay = computed(() => cheDoDay.value ? theSanPham.value.filter(the => the.src) : [])
watch(() => sanPhamTrongDay.value.length, soThe => {
  viTriDangXem.value = Math.min(viTriDangXem.value, Math.max(0, soThe - 1))
  khiCuon()
}, { flush: 'post' })

let manHinh
let kichThuocDay
let khungCuon

function dongBoCheDo() {
  cheDoDay.value = manHinh.matches && CSS.supports('scroll-snap-type', 'x mandatory')
}
function timTheGanGiua() {
  const day = daySanPham.value
  if (!day || !cheDoDay.value) return
  const tam = day.scrollLeft + day.clientWidth / 2
  let ganNhat = Infinity
  for (const [i, the] of Array.from(day.children).entries()) {
    const cachTam = Math.abs(the.offsetLeft + the.offsetWidth / 2 - tam)
    if (cachTam < ganNhat) {
      ganNhat = cachTam
      viTriDangXem.value = i
    }
  }
}
function khiCuon() {
  cancelAnimationFrame(khungCuon)
  khungCuon = requestAnimationFrame(timTheGanGiua)
}
function xemThe(viTri, chuyenFocus = false) {
  const day = daySanPham.value
  const i = Math.max(0, Math.min(viTri, (day?.children.length ?? 0) - 1))
  const the = day?.children[i]
  if (!the) return
  viTriDangXem.value = i
  if (chuyenFocus) the.querySelector('h3 a')?.focus({ preventScroll: true })
  day.scrollTo({ left: the.offsetLeft + the.offsetWidth / 2 - day.clientWidth / 2, behavior: 'smooth' })
}
function dieuKhienDay(e) {
  if (!cheDoDay.value || e.altKey || e.ctrlKey || e.metaKey) return
  const dich = { ArrowLeft: viTriDangXem.value - 1, ArrowRight: viTriDangXem.value + 1,
    Home: 0, End: sanPhamTrongDay.value.length - 1 }[e.key]
  if (dich === undefined) return
  e.preventDefault()
  xemThe(dich, true)
}
onMounted(() => {
  manHinh = matchMedia('(min-width: 900px) and (prefers-reduced-motion: no-preference)')
  dongBoCheDo()
  manHinh.addEventListener('change', dongBoCheDo)
  if (window.ResizeObserver) kichThuocDay = new ResizeObserver(khiCuon)
  if (daySanPham.value) kichThuocDay?.observe(daySanPham.value)
})
watch(daySanPham, (day, cu) => {
  if (cu) kichThuocDay?.unobserve(cu)
  viTriDangXem.value = 0
  if (day) kichThuocDay?.observe(day)
}, { flush: 'post' })
onUnmounted(() => {
  manHinh?.removeEventListener('change', dongBoCheDo)
  kichThuocDay?.disconnect()
  cancelAnimationFrame(khungCuon)
})

let lanTai = 0
async function taiSanPham(trang = 0) {
  const lanNay = ++lanTai
  dangTai.value = true
  thongBaoLoi.value = ''
  try {
    taiDanhMuc ??= goiApi('/cong-khai/danh-muc').then(res => {
      danhSachDanhMuc.value = res?.duLieu ?? []
    }).catch(err => {
      taiDanhMuc = null
      throw err
    })
    await taiDanhMuc
    if (lanNay !== lanTai) return
    const params = new URLSearchParams({ trang, kichThuoc: 24 })
    if (danhMucHienTai.value) params.set('danhMucId', danhMucHienTai.value.id)
    const tuKhoaDaApDung = route.query.timKiem ?? route.query.tuKhoa
    const tuKhoaThem = typeof tuKhoaDaApDung === 'string' ? tuKhoaDaApDung.trim() : ''
    if (tuKhoaThem) params.set('tuKhoa', tuKhoaThem)

    const { duLieu } = await goiApi('/cong-khai/san-pham?' + params)
    let ketQua = duLieu?.content ?? []
    let soTrang = duLieu?.totalPages ?? 0
    let tong = duLieu?.totalElements ?? ketQua.length
    const locDuPhong = !trang && !tong && Boolean(tuKhoaThem)
    const canTaiHet = !trang && (locDuPhong || sapXep.value !== 'mac-dinh')

    if (lanNay !== lanTai) return
    if (locDuPhong) {
      // Duy trì tìm tiếng Việt khi bộ lọc dấu của cơ sở dữ liệu trả về danh sách trống.
      params.delete('tuKhoa')
      const { duLieu: danhMuc } = await goiApi('/cong-khai/san-pham?' + params)
      ketQua = danhMuc?.content ?? []
      soTrang = danhMuc?.totalPages ?? 0
    }
    if (canTaiHet) {
      for (let trangTiep = 1; trangTiep < soTrang && lanNay === lanTai; trangTiep++) {
        params.set('trang', trangTiep)
        const { duLieu: trangSau } = await goiApi('/cong-khai/san-pham?' + params)
        ketQua = [...ketQua, ...(trangSau?.content ?? [])]
      }
    }
    if (locDuPhong) {
      const tuKhoaKhongDau = taoSlug(tuKhoaThem)
      ketQua = tuKhoaKhongDau ? ketQua.filter(sp =>
        taoSlug(sp.ten).includes(tuKhoaKhongDau) || taoSlug(sp.moTaNgan ?? '').includes(tuKhoaKhongDau),
      ) : []
      tong = ketQua.length
    }

    if (lanNay !== lanTai) return
    danhSachSanPham.value = trang ? [...danhSachSanPham.value, ...ketQua] : ketQua
    trangDaTai.value = canTaiHet ? Math.max(0, soTrang - 1) : trang
    tongSoTrang.value = soTrang
    tongSoSanPham.value = tong
  } catch (err) {
    if (lanNay === lanTai) thongBaoLoi.value = 'Chưa thể tải sản phẩm. Vui lòng thử lại.'
  } finally {
    if (lanNay === lanTai) dangTai.value = false
  }
}

function capNhatBoLoc() {
  const query = {}
  if (tuKhoa.value.trim()) query.timKiem = tuKhoa.value.trim()
  if (danhMucDuocChon.value) query.danhMuc = danhMucDuocChon.value
  if (sapXep.value !== 'mac-dinh') query.sapXep = sapXep.value
  if (router.resolve({ query }).fullPath === route.fullPath) return taiSanPham()
  return router.push({ query })
}

function chonDanhMuc(slug) {
  danhMucDuocChon.value = slug
  capNhatBoLoc()
}

function xoaBoLoc() {
  tuKhoa.value = ''
  danhMucDuocChon.value = ''
  sapXep.value = 'mac-dinh'
  capNhatBoLoc()
}

watch(() => route.fullPath, () => {
  if (route.path !== '/san-pham') return
  const queryTimKiem = route.query.timKiem ?? route.query.tuKhoa
  tuKhoa.value = typeof queryTimKiem === 'string' ? queryTimKiem : ''
  danhMucDuocChon.value = typeof route.query.danhMuc === 'string' ? route.query.danhMuc : ''
  sapXep.value = ['gia-tang', 'gia-giam', 'ten-az'].includes(route.query.sapXep) ? route.query.sapXep : 'mac-dinh'
  danhSachSanPham.value = []
  taiSanPham()
}, { immediate: true })
</script>

<template>
  <main class="danh-sach-san-pham py-5">
    <div class="container">
      <div class="dau-trang-noi-dung dau-muc-dac-san">
        <nav class="buoc-mua-hang" aria-label="Đường dẫn">
          <RouterLink to="/">Trang chủ</RouterLink><span aria-hidden="true">/</span><span aria-current="page">Sản phẩm</span>
        </nav>
        <h1 class="tieu-de-cua-hang mb-2">Đặc sản Đà Lạt</h1>
        <p class="mo-ta-cua-hang">Khám phá trà, cà phê Cầu Đất, matcha, trái cây sấy và hạt dinh dưỡng từ NutriDaLat.</p>
      </div>

      <div class="bo-cuc-danh-muc">
        <aside class="bo-loc-danh-muc">
          <h2 class="h6 mb-3">Danh mục sản phẩm</h2>
          <nav aria-label="Lọc sản phẩm theo danh mục">
            <button type="button" :aria-pressed="!danhMucDuocChon" @click="chonDanhMuc('')">Tất cả sản phẩm</button>
            <button v-for="dm in danhSachDanhMuc" :key="dm.id" type="button"
              :aria-pressed="danhMucDuocChon === dm.slug" @click="chonDanhMuc(dm.slug)">{{ tenDanhMucNgan(dm.slug, dm.ten) }}</button>
          </nav>
        </aside>

        <section class="vung-ket-qua" aria-labelledby="ten-nhom-san-pham" :aria-busy="dangTai">
          <div class="dau-ket-qua">
            <div>
              <h2 id="ten-nhom-san-pham" class="h5 mb-1">{{ tenDanhMucNgan(danhMucHienTai?.slug, danhMucHienTai?.ten) || 'Tất cả sản phẩm' }}</h2>
              <p class="text-muted small mb-0" aria-live="polite">{{ dangTai ? 'Đang tải…' : thongBaoLoi ? 'Tải sản phẩm thất bại' : tongSoSanPham + ' sản phẩm' }}</p>
            </div>
            <select v-model="sapXep" class="form-select sap-xep-san-pham" aria-label="Sắp xếp sản phẩm" @change="capNhatBoLoc">
              <option value="mac-dinh">Mới nhất</option>
              <option value="gia-tang">Giá thấp đến cao</option>
              <option value="gia-giam">Giá cao đến thấp</option>
              <option value="ten-az">Tên A–Z</option>
            </select>
          </div>

          <form class="tim-kiem-danh-muc" role="search" @submit.prevent="capNhatBoLoc">
            <div class="o-tim-dac-san">
              <Search :size="18" aria-hidden="true" />
              <input v-model="tuKhoa" class="form-control" type="search" placeholder="Tìm sản phẩm..." aria-label="Tìm theo tên đặc sản" />
            </div>
            <button class="btn nut-chinh px-3" type="submit">Tìm kiếm</button>
          </form>

          <div v-if="route.query.timKiem || route.query.tuKhoa" class="loc-dang-ap-dung">
            <span>Từ khóa <strong>{{ route.query.timKiem || route.query.tuKhoa }}</strong></span>
            <button type="button" class="btn nut-phu btn-sm" @click="tuKhoa = ''; capNhatBoLoc()">Bỏ từ khóa</button>
          </div>
          <div v-if="thongBaoLoi" role="alert" class="alert alert-warning d-flex flex-wrap align-items-center gap-2">
            <AlertCircle :size="20" aria-hidden="true" /> {{ thongBaoLoi }}
            <button type="button" class="btn nut-phu btn-sm" @click="taiSanPham(sanPhamHienThi.length ? trangDaTai + 1 : 0)">Thử lại</button>
          </div>
          <div v-else-if="!dangTai && !sanPhamHienThi.length" class="khong-co-san-pham">
            <Search :size="30" class="mb-3" />
            <h3 class="h6">Không tìm thấy sản phẩm</h3>
            <p class="text-muted small">Thử từ khóa khác hoặc chọn một danh mục.</p>
            <button type="button" class="btn nut-phu btn-sm" @click="xoaBoLoc">Xóa bộ lọc</button>
          </div>

          <section v-if="sanPhamTrongDay.length" class="khoi-day-trung-bay" aria-labelledby="ten-day-san-pham">
            <div class="dieu-khien-day">
              <h3 id="ten-day-san-pham" class="h6 me-auto mb-0">Xem bao bì sản phẩm</h3>
              <template v-if="sanPhamTrongDay.length > 1">
                <span>{{ viTriDangXem + 1 }} / {{ sanPhamTrongDay.length }}</span>
                <button type="button" aria-controls="day-san-pham" aria-label="Sản phẩm trước" :disabled="viTriDangXem === 0" @click="xemThe(viTriDangXem - 1)"><ArrowLeft :size="18" /></button>
                <button type="button" aria-controls="day-san-pham" aria-label="Sản phẩm tiếp theo" :disabled="viTriDangXem >= sanPhamTrongDay.length - 1" @click="xemThe(viTriDangXem + 1)"><ArrowRight :size="18" /></button>
              </template>
            </div>
            <div id="day-san-pham" ref="daySanPham" class="luoi-san-pham day-trung-bay"
              @scroll.passive="khiCuon" @keydown="dieuKhienDay">
              <article v-for="({ sp, src }, i) in sanPhamTrongDay" :key="sp.id" class="the-dac-san" :class="{ 'o-giua': i === viTriDangXem }">
                <RouterLink :to="'/san-pham/' + sp.slug" class="anh-the-dac-san" :aria-label="sp.ten">
                  <img :src="src" :alt="'Bao bì ' + sp.ten" loading="lazy" @error="anhLoi.add(src)" />
                </RouterLink>
                <div class="noi-dung-the-dac-san">
                  <h3><RouterLink :to="'/san-pham/' + sp.slug">{{ sp.ten }}</RouterLink></h3>
                  <strong class="gia-va-lien-ket">{{ dinhDangTienVnd(sp.giaThapNhat ?? sp.giaTu) }}</strong>
                </div>
              </article>
            </div>
          </section>

          <p v-if="coAnhMinhHoaAI" class="text-muted small mb-3">Ảnh sản phẩm là ảnh minh họa AI, bao bì trong ảnh chỉ mang tính minh họa.</p>
          <h3 v-if="sanPhamTrongDay.length" class="h6 mb-3">Toàn bộ kết quả</h3>
          <div v-if="sanPhamHienThi.length" class="luoi-san-pham" aria-label="Danh sách sản phẩm">
            <article v-for="{ sp, src } in theSanPham" :key="sp.id" class="the-dac-san">
              <RouterLink v-if="src" :to="'/san-pham/' + sp.slug" class="anh-the-dac-san" :aria-label="sp.ten">
                <img :src="src" :alt="'Bao bì ' + sp.ten" loading="lazy" @error="anhLoi.add(src)" />
              </RouterLink>
              <div class="noi-dung-the-dac-san">
                <div class="loai-va-ton">
                  <small>{{ tenDanhMucNgan(sp.danhMucSlug, sp.danhMucTen) || 'Đặc sản Đà Lạt' }}</small>
                  <span v-if="!sp.conHang" class="trang-thai-het">Tạm hết</span>
                </div>
                <h3 class="h6"><RouterLink :to="'/san-pham/' + sp.slug">{{ sp.ten }}</RouterLink></h3>
                <div class="gia-va-lien-ket">
                  <strong>{{ dinhDangTienVnd(sp.giaThapNhat ?? sp.giaTu) }}</strong>
                  <RouterLink :to="'/san-pham/' + sp.slug" :aria-label="'Xem chi tiết ' + sp.ten"><ArrowRight :size="19" /></RouterLink>
                </div>
              </div>
            </article>
          </div>

          <div v-if="trangDaTai + 1 < tongSoTrang && sanPhamHienThi.length" class="text-center mt-4">
            <button type="button" class="btn nut-phu" :disabled="dangTai" @click="taiSanPham(trangDaTai + 1)">
              {{ dangTai ? 'Đang tải…' : 'Xem thêm sản phẩm' }}
            </button>
          </div>
        </section>
      </div>
    </div>
  </main>
</template>

<style scoped>
.dau-muc-dac-san { padding: clamp(1.25rem, 4vw, 2.6rem); background: var(--nen-phu); border-radius: 18px; }
.bo-cuc-danh-muc { display: grid; grid-template-columns: 210px minmax(0, 1fr); gap: clamp(16px, 3vw, 34px); }
.bo-loc-danh-muc { align-self: start; background: var(--nen-the); padding: .95rem; border: 1px solid var(--vien-cua-hang); border-radius: 13px; }
.bo-loc-danh-muc nav { display: grid; gap: 4px; }
.bo-loc-danh-muc button { border: 0; text-align: left; background: transparent; color: var(--chu-phu-cua-hang); padding: .58rem .58rem; border-radius: 7px; font-size: .83rem; }
.bo-loc-danh-muc button:hover, .bo-loc-danh-muc button[aria-pressed="true"] { color: var(--chu-cua-hang); background: #e7ecdf; }
.bo-loc-danh-muc button[aria-pressed="true"] { font-weight: 700; }
.dau-ket-qua { display: flex; justify-content: space-between; align-items: center; gap: .6rem; margin-bottom: .9rem; }
.sap-xep-san-pham { width: auto; max-width: 55%; font-size: .82rem; }
.tim-kiem-danh-muc { display: grid; grid-template-columns: minmax(0, 1fr) auto; gap: .55rem; margin-bottom: 1.1rem; }
.o-tim-dac-san { position: relative; }
.o-tim-dac-san svg { position: absolute; left: 12px; top: 50%; transform: translateY(-50%); pointer-events: none; }
.o-tim-dac-san input { padding-left: 37px; height: 100%; }
.luoi-san-pham { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: clamp(10px, 1.5vw, 20px); }
.the-dac-san { min-width: 0; display: flex; flex-direction: column; overflow: clip; background: var(--nen-the); border: 1px solid var(--vien-cua-hang); border-radius: 13px; }
.anh-the-dac-san { aspect-ratio: 5 / 4; display: grid; place-items: center; overflow: hidden; color: #657268; background: #f3eee2; }
.anh-the-dac-san img { width: 100%; height: 100%; min-height: 0; object-fit: contain; }
.noi-dung-the-dac-san { flex: 1; display: flex; flex-direction: column; gap: .45rem; padding: clamp(.65rem, 1.4vw, 1rem); }
.noi-dung-the-dac-san h3 { flex: 1; font-size: .88rem; margin: 0; line-height: 1.45; }
.noi-dung-the-dac-san a { color: inherit; text-decoration: none; }
.noi-dung-the-dac-san h3 a:hover { text-decoration: underline; }
.loai-va-ton { display: flex; flex-wrap: wrap; align-items: center; gap: .2rem .4rem; font-size: .75rem; color: var(--chu-phu-cua-hang); }
.trang-thai-het { font-size: .66rem; padding: .14rem .36rem; background: #f0e2cd; color: #70431e; border-radius: 5px; }
.gia-va-lien-ket { display: flex; align-items: center; justify-content: space-between; gap: .3rem; color: var(--nhan-cua-hang); margin-top: .2rem; }
.gia-va-lien-ket a { display: grid; place-items: center; width: 34px; height: 34px; flex: none; border-radius: 50%; background: #e7ecdf; }
.gia-va-lien-ket a:hover { color: #fff; background: var(--nhan-cua-hang); }
.khong-co-san-pham { padding: 3rem 1rem; border: 1px dashed var(--vien-cua-hang); border-radius: 14px; text-align: center; }
@media (max-width: 991px) {
  .bo-cuc-danh-muc { grid-template-columns: minmax(0, 1fr); gap: 1.05rem; }
  .bo-loc-danh-muc nav { display:flex; flex-wrap: wrap; }
  .bo-loc-danh-muc button { white-space: nowrap; min-height: 44px; }
}
@media (max-width: 575px) {
  .luoi-san-pham { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .gia-va-lien-ket strong { font-size: .82rem; }
  .tim-kiem-danh-muc .btn { font-size: .78rem; padding-inline: .55rem !important; }
}
@media (prefers-reduced-motion: no-preference) {
  .anh-the-dac-san img { transition: transform .25s ease; }
  .the-dac-san:hover img { transform: scale(1.035); }
}
.loc-dang-ap-dung { display: flex; flex-wrap: wrap; align-items: center; gap: .55rem; margin-bottom: 1rem; color: var(--chu-phu-cua-hang); font-size: .84rem; overflow-wrap: anywhere; }
.sap-xep-san-pham, .tim-kiem-danh-muc .btn { min-height: 44px; }

.khoi-day-trung-bay { margin-block: .9rem 1.5rem; }
.dieu-khien-day { display: flex; gap: .45rem; align-items: center; justify-content: flex-end; margin: -.25rem 0 .65rem; }
.dieu-khien-day span { font-variant-numeric: tabular-nums; color: var(--chu-phu-cua-hang); font-size: .85rem; margin-right: .4rem; }
.dieu-khien-day button { width: 44px; height: 44px; display: grid; place-items: center; border: 1px solid var(--vien-cua-hang); border-radius: 50%; background: var(--nen-the); color: var(--chu-cua-hang); }
.dieu-khien-day button:disabled { opacity: .45; }
.dieu-khien-day button:focus-visible, .the-dac-san a:focus-visible { outline: 3px solid var(--nhan-cua-hang); outline-offset: -3px; }
.day-trung-bay {
  --rong-the: clamp(210px, 22vw, 280px);
  position: relative; grid-template-columns: none; grid-auto-flow: column; grid-auto-columns: var(--rong-the);
  padding: 1.1rem calc((100% - var(--rong-the)) / 2) 1.45rem; gap: 1rem; overflow-x: auto;
  overscroll-behavior-x: contain; scroll-snap-type: x mandatory;
  background: var(--nen-phu); border-radius: 1.2rem; scrollbar-color: #a7b49d transparent;
}
.day-trung-bay .the-dac-san { scroll-snap-align: center; transform: perspective(950px) rotateY(4deg) scale(.96); transition: transform .22s ease; }
.day-trung-bay .the-dac-san.o-giua { transform: none; box-shadow: 0 .45rem 1.25rem #25442f14; border-color: #9aac93; }
.day-trung-bay .o-giua ~ .the-dac-san { transform: perspective(950px) rotateY(-4deg) scale(.96); }
@media (prefers-reduced-motion: reduce) {
  .day-trung-bay .the-dac-san { transform: none !important; transition: none; }
}
.anh-the-dac-san { position: relative; text-decoration: none; }
.anh-the-dac-san img { padding: .8rem; }
</style>
