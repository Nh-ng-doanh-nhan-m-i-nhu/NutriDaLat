import { defineStore } from 'pinia'
import { ref } from 'vue'
import router from '@/router'

export const useChuyenCanhStore = defineStore('chuyenCanh', () => {
  // Trạng thái hiển thị lớp phủ chuyển cảnh toàn màn hình
  const dangChuyenCanh = ref(false)
  
  // Giai đoạn chuyển cảnh:
  // 'san-sang' -> 'quet-phu' (0 -> 750ms) -> 'phu-kin' (750 -> 850ms) -> 'quet-mo' (850 -> 1650ms) -> 'hoan-tat'
  const giaiDoan = ref('san-sang')
  
  // Cờ báo hiệu trang đích vừa được mở sau chuyển cảnh thành công (để chạy animation xuất hiện so le)
  const vuaChuyenVao = ref(false)

  // Kích hoạt chuỗi chuyển cảnh điện ảnh sau khi đăng nhập thành công
  async function kichHoatChuyenCanh(duongDanDich) {
    if (dangChuyenCanh.value) return
    const dichDen = duongDanDich || '/admin'

    dangChuyenCanh.value = true
    giaiDoan.value = 'quet-phu'

    // Nhịp 1: Mảng nền gradient có đường biên chéo quét qua màn hình từ phải sang trái (0 -> 750ms)
    await new Promise((resolve) => setTimeout(resolve, 750))

    // Nhịp 2: Tại thời điểm màn hình được che kín 100%, thực hiện chuyển route phân quyền (750 -> 850ms)
    giaiDoan.value = 'phu-kin'
    vuaChuyenVao.value = true
    await router.push(dichDen)

    // Nhịp dừng nhỏ để trang đích kịp render ngầm phía sau lớp phủ
    await new Promise((resolve) => setTimeout(resolve, 100))

    // Nhịp 3: Mảng nền tiếp tục đổi góc nghiêng và rút khỏi màn hình về bên trái, mở ra trang đích (850 -> 1650ms)
    giaiDoan.value = 'quet-mo'
    await new Promise((resolve) => setTimeout(resolve, 800))

    // Nhịp 4: Kết thúc chuyển cảnh, gỡ bỏ lớp phủ toàn màn hình
    giaiDoan.value = 'hoan-tat'
    dangChuyenCanh.value = false

    // Tự động tắt cờ sau khi trang đích xuất hiện hoàn toàn
    setTimeout(() => {
      vuaChuyenVao.value = false
    }, 1000)
  }

  return {
    dangChuyenCanh,
    giaiDoan,
    vuaChuyenVao,
    kichHoatChuyenCanh,
  }
})
