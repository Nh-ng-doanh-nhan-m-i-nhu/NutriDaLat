<script setup>
import { ref } from 'vue'
import { useXacThucStore } from '@/stores/xacThuc'
import QuanLyKhachHangTab from './QuanLyKhachHangTab.vue'
import QuanLyTaiKhoanTab from './QuanLyTaiKhoanTab.vue'

const auth = useXacThucStore()
const nhom = ref(auth.coQuyen('KHACH_HANG_QUAN_LY') ? 'khach' : 'nhan-vien')
</script>

<template>
  <div role="group" aria-label="Loại người dùng" class="d-flex gap-2 mb-3">
    <button v-if="auth.coQuyen('KHACH_HANG_QUAN_LY')" type="button" class="admin-btn"
      :class="nhom === 'khach' ? 'admin-btn-primary' : 'admin-btn-secondary'" :aria-pressed="nhom === 'khach'"
      @click="nhom = 'khach'">Khách hàng</button>
    <button v-if="auth.coQuyen('TAI_KHOAN_QUAN_LY')" type="button" class="admin-btn"
      :class="nhom === 'nhan-vien' ? 'admin-btn-primary' : 'admin-btn-secondary'" :aria-pressed="nhom === 'nhan-vien'"
      @click="nhom = 'nhan-vien'">Nhân viên</button>
  </div>
  <QuanLyKhachHangTab v-if="nhom === 'khach' && auth.coQuyen('KHACH_HANG_QUAN_LY')" />
  <QuanLyTaiKhoanTab v-else-if="auth.coQuyen('TAI_KHOAN_QUAN_LY')" />
</template>
