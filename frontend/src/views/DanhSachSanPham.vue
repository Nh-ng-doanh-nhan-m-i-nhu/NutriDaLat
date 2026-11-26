<script setup>
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { AlertCircle, ArrowRight, Package, Search } from 'lucide-vue-next'
import { tenDanhMucNgan } from '@/utils/danhMuc'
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
    if (typeof tuKhoaDaApDung === 'string' && tuKhoaDaApDung.trim()) params.set('tuKhoa', tuKhoaDaApDung.trim())
    const { duLieu } = await goiApi('/cong-khai/san-pham?' + params)
    if (lanNay !== lanTai) return
    const moi = duLieu?.content ?? []
    danhSachSanPham.value = trang ? [...danhSachSanPham.value, ...moi] : moi
    trangDaTai.value = trang
    tongSoTrang.value = duLieu?.totalPages ?? 0
    tongSoSanPham.value = duLieu?.totalElements ?? moi.length
  } catch (err) {
    if (lanNay === lanTai) thongBaoLoi.value = err.message || 'Không thể tải sản phẩm.'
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
  return router.replace({ query })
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
              <p class="text-muted small mb-0" aria-live="polite">{{ dangTai ? 'Đang tải…' : tongSoSanPham + ' sản phẩm' }}</p>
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
              <input v-model="tuKhoa" class="form-control" type="search" placeholder="Tìm trà, cà phê, hồng treo gió…" aria-label="Tìm theo tên đặc sản" />
            </div>
            <button class="btn nut-chinh px-3" type="submit">Tìm kiếm</button>
          </form>

          <div v-if="thongBaoLoi" role="alert" class="alert alert-danger d-flex align-items-center gap-2">
            <AlertCircle :size="20" /> {{ thongBaoLoi }}
          </div>
          <div v-else-if="!dangTai && !sanPhamHienThi.length" class="khong-co-san-pham">
            <Search :size="30" class="mb-3" />
            <h3 class="h6">Không tìm thấy sản phẩm</h3>
            <p class="text-muted small">Thử từ khóa khác hoặc chọn một danh mục.</p>
            <button type="button" class="btn nut-phu btn-sm" @click="xoaBoLoc">Xóa bộ lọc</button>
          </div>

          <div v-if="sanPhamHienThi.length" class="luoi-san-pham">
            <article v-for="sp in sanPhamHienThi" :key="sp.id" class="the-dac-san">
              <RouterLink :to="'/san-pham/' + sp.slug" class="anh-the-dac-san" :aria-label="sp.ten">
                <img v-if="sp.anhDaiDien && !anhLoi.has(sp.id)" :src="sp.anhDaiDien" alt="" loading="lazy" @error="anhLoi.add(sp.id)" />
                <Package v-else :size="36" aria-hidden="true" />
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
  .bo-loc-danh-muc nav { display:flex; overflow: auto; }
  .bo-loc-danh-muc button { white-space: nowrap; }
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
</style>
