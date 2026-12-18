import { defineStore } from 'pinia'
import { ref } from 'vue'
import router from '@/router'

export const useChuyenCanhStore = defineStore('chuyenCanh', () => {
  // Trạng thái hiển thị lớp phủ chuyển cảnh toàn màn hình ở App.vue
  const dangChuyenCanh = ref(false)

  // Cờ báo hiệu trang đích vừa được mở sau chuyển cảnh thành công
  // để kích hoạt chuỗi xuất hiện trượt từ phải sang (translateX(65px) -> 0)
  const vuaChuyenVao = ref(false)

  // Hàm kích hoạt nửa sau của chuyển cảnh (Quét mở trang đích từ covered -> offLeft)
  // Được gọi tại mốc 1190ms khi mảng nền ở trang login đã che kín 100% màn hình
  async function batDauQuetMo(duongDanDich) {
    const dichDen = duongDanDich || '/admin'
    dangChuyenCanh.value = true
    vuaChuyenVao.value = true

    // Điều hướng sang trang đích ngay khi màn hình đang được che kín
    await router.replace(dichDen)

    // Chờ thời lượng quét mở hoàn tất (~1100ms)
    await new Promise((resolve) => setTimeout(resolve, 270))

    // Kết thúc chuyển cảnh, gỡ bỏ lớp phủ
    dangChuyenCanh.value = false

    // Sau khi trang đích hiện rõ hoàn toàn, gỡ bỏ cờ
    setTimeout(() => {
      vuaChuyenVao.value = false
    }, 800)
  }

  return {
    dangChuyenCanh,
    vuaChuyenVao,
    batDauQuetMo,
  }
})
