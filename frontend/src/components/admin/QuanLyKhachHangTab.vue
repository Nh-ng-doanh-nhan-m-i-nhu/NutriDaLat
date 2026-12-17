<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import { goiApi } from '@/services/apiClient'

const danhSach = ref([])
const tuKhoa = ref('')
const trangThai = ref('ALL')
const xacMinh = ref('ALL')
const trang = ref(0)
const tongTrang = ref(0)
const tongSoKhach = ref(0)
const tongHoatDong = ref(0)
const tongBiKhoa = ref(0)
const dangTai = ref(false)
const dangCapNhatId = ref(null)
const thongBao = ref('')
let boHenTimKiem
let lanTai = 0

async function taiDanhSach() {
  const lanNay = ++lanTai
  dangTai.value = true
  thongBao.value = ''
  try {
    const query = new URLSearchParams({ trang: String(trang.value), kichThuoc: '10', trangThai: trangThai.value, xacMinh: xacMinh.value })
    if (tuKhoa.value.trim()) query.set('tuKhoa', tuKhoa.value.trim())
    const res = await goiApi(`/quan-tri/khach-hang?${query}`)
    if (lanNay !== lanTai) return
    const data = res?.duLieu
    if (!res?.thanhCong || !data) throw new Error(res?.thongDiep || 'Không tải được danh sách khách hàng.')
    danhSach.value = data.noiDung || []
    tongTrang.value = data.tongSoTrang || 0
    tongSoKhach.value = data.tongSoKhach || 0
    tongHoatDong.value = data.tongHoatDong || 0
    tongBiKhoa.value = data.tongBiKhoa || 0
    trang.value = data.trang || 0
  } catch (error) {
    if (lanNay === lanTai) thongBao.value = error.message || 'Không tải được danh sách khách hàng.'
  } finally {
    if (lanNay === lanTai) dangTai.value = false
  }
}

async function doiTrangThai(khach) {
  dangCapNhatId.value = khach.id
  thongBao.value = ''
  try {
    const res = await goiApi(`/quan-tri/khach-hang/${khach.id}/trang-thai`, {
      method: 'PUT',
      body: JSON.stringify({ dangHoatDong: !khach.dangHoatDong }),
    })
    if (!res?.thanhCong) throw new Error(res?.thongDiep || 'Không cập nhật được trạng thái.')
    await taiDanhSach()
    if (!thongBao.value) thongBao.value = `Đã ${khach.dangHoatDong ? 'khóa' : 'mở khóa'} tài khoản khách hàng.`
  } catch (error) {
    thongBao.value = error.message || 'Không cập nhật được trạng thái.'
  } finally {
    dangCapNhatId.value = null
  }
}

function doiBoLoc() {
  trang.value = 0
  taiDanhSach()
}

watch([trangThai, xacMinh], doiBoLoc)
watch(tuKhoa, () => {
  clearTimeout(boHenTimKiem)
  trang.value = 0
  boHenTimKiem = setTimeout(taiDanhSach, 300)
})
onMounted(taiDanhSach)
onBeforeUnmount(() => {
  ++lanTai
  clearTimeout(boHenTimKiem)
})
</script>

<template>
  <section class="admin-card p-3 p-md-4" aria-labelledby="tieu-de-khach-hang">
    <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
      <div>
        <h2 id="tieu-de-khach-hang" class="h5 fw-bold mb-1">Quản lý khách hàng</h2>
        <p class="text-muted small mb-0">Tìm kiếm tài khoản, xem trạng thái xác minh và quản lý quyền đăng nhập.</p>
      </div>
      <button type="button" class="admin-btn admin-btn-secondary" :disabled="dangTai" @click="taiDanhSach">Làm mới</button>
    </div>

    <div class="row g-2 mb-3">
      <div class="col-12 col-md-6"><div class="small text-muted">Tổng khách hàng <strong class="text-dark">{{ tongSoKhach }}</strong></div></div>
      <div class="col-6 col-md-3"><div class="small text-success">Đang hoạt động <strong>{{ tongHoatDong }}</strong></div></div>
      <div class="col-6 col-md-3"><div class="small text-danger">Đã khóa <strong>{{ tongBiKhoa }}</strong></div></div>
    </div>

    <div class="row g-2 mb-3">
      <div class="col-12 col-md-6"><label class="visually-hidden" for="tim-khach-hang">Tìm khách hàng</label><input id="tim-khach-hang" v-model="tuKhoa" class="admin-input" type="search" placeholder="Tìm tên, email hoặc số điện thoại"></div>
      <div class="col-6 col-md-3"><label class="visually-hidden" for="loc-trang-thai-khach">Lọc trạng thái</label><select id="loc-trang-thai-khach" v-model="trangThai" class="admin-input"><option value="ALL">Tất cả trạng thái</option><option value="ACTIVE">Đang hoạt động</option><option value="LOCKED">Đã khóa</option></select></div>
      <div class="col-6 col-md-3"><label class="visually-hidden" for="loc-xac-minh-khach">Lọc xác minh</label><select id="loc-xac-minh-khach" v-model="xacMinh" class="admin-input"><option value="ALL">Tất cả xác minh</option><option value="VERIFIED">Đã xác minh</option><option value="UNVERIFIED">Chưa xác minh</option></select></div>
    </div>

    <div v-if="thongBao" class="alert" :class="thongBao.startsWith('Đã ') ? 'alert-success' : 'alert-danger'" role="status">{{ thongBao }}</div>
    <div class="table-responsive">
      <table class="admin-table">
        <thead><tr><th>Khách hàng</th><th>Liên hệ</th><th>Xác minh</th><th>Ngày tạo</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
        <tbody>
          <tr v-if="dangTai"><td colspan="6" class="text-center py-4">Đang tải danh sách…</td></tr>
          <tr v-else-if="!danhSach.length"><td colspan="6" class="text-center text-muted py-4">Không tìm thấy khách hàng phù hợp.</td></tr>
          <tr v-for="khach in danhSach" v-else :key="khach.id">
            <td><strong>{{ khach.hoTen }}</strong><div class="small text-muted">ID {{ khach.id }}</div></td>
            <td><div>{{ khach.email || '—' }}</div><div class="small text-muted">{{ khach.soDienThoai || '—' }}</div></td>
            <td><span class="badge" :class="khach.daXacMinh ? 'text-bg-success' : 'text-bg-secondary'">{{ khach.daXacMinh ? 'Đã xác minh' : 'Chưa xác minh' }}</span></td>
            <td>{{ khach.createdAt ? new Date(khach.createdAt).toLocaleDateString('vi-VN') : '—' }}</td>
            <td><span class="badge" :class="khach.dangHoatDong ? 'text-bg-success' : 'text-bg-danger'">{{ khach.dangHoatDong ? 'Đang hoạt động' : 'Đã khóa' }}</span></td>
            <td class="text-end"><button type="button" class="btn btn-sm" :class="khach.dangHoatDong ? 'btn-outline-danger' : 'btn-outline-success'" :disabled="dangCapNhatId === khach.id" @click="doiTrangThai(khach)">{{ dangCapNhatId === khach.id ? 'Đang lưu…' : khach.dangHoatDong ? 'Khóa' : 'Mở khóa' }}</button></td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="d-flex justify-content-center align-items-center gap-3 mt-3" aria-label="Phân trang khách hàng">
      <button class="btn btn-outline-success btn-sm" :disabled="trang <= 0 || dangTai" @click="trang--; taiDanhSach()">Trước</button>
      <span class="small">Trang {{ tongTrang ? trang + 1 : 0 }} / {{ tongTrang }}</span>
      <button class="btn btn-outline-success btn-sm" :disabled="trang + 1 >= tongTrang || dangTai" @click="trang++; taiDanhSach()">Sau</button>
    </div>
  </section>
</template>
