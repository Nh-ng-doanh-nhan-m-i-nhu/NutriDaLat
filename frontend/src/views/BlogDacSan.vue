<script setup>
import { onMounted, ref } from 'vue'
import { goiApi } from '@/services/apiClient'
import { anhNoiDungHienCo } from '@/utils/noiDungWebsite'
import { RouterLink } from 'vue-router'
import { Calendar, User, ArrowRight, Tag, BookOpen, Clock } from 'lucide-vue-next'

const danhSachBaiViet = [
  {
    id: 1,
    tieuDe: 'Cách Nhận Biết Hồng Treo Gió Công Nghệ Nhật Bản và Hồng Sấy Dẻo Trung Quốc',
    slug: 'cach-nhan-biet-hong-treo-gio-da-lat',
    tomTat: 'Bí quyết quan sát tai hồng, lớp phấn trắng tự nhiên và màu sắc ruột hồng giúp người tiêu dùng chọn đúng quả hồng thơm dẻo chính gốc Đơn Dương.',
    ngayDang: '18/11/2026',
    tacGia: 'Chuyên gia Nông sản NutriDaLat',
    chuyenMuc: 'Cẩm Nang Đặc Sản',
    hinhAnh: 'https://images.unsplash.com/photo-1509358271058-acd22cc93898?auto=format&fit=crop&w=800&q=80',
    thoiGianDoc: '5 phút đọc',
  },
  {
    id: 2,
    tieuDe: 'Arabica Cầu Đất — Vì Sao Được Tôn Vinh Là Nữ Hoàng Cà Phê Cao Nguyên 1.650m?',
    slug: 'arabica-cau-dat-nu-hoang-ca-phe',
    tomTat: 'Khám phá thổ nhưỡng bazan màu mỡ và biên độ nhiệt ngày đêm lý tưởng đã tạo nên nốt hương hoa quả quyến rũ không đâu sánh bằng của Arabica Cầu Đất.',
    ngayDang: '15/11/2026',
    tacGia: 'Barista Cầu Đất',
    chuyenMuc: 'Cà Phê & Văn Hóa',
    hinhAnh: 'https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=800&q=80',
    thoiGianDoc: '4 phút đọc',
  },
  {
    id: 3,
    tieuDe: 'Trà Hoa Atiso Đà Lạt: Dược Tính Thanh Nhiệt & Cách Hãm Trà Giữ Trọn Dưỡng Chất',
    slug: 'tra-hoa-atiso-thanh-nhiet-giai-doc',
    tomTat: 'Hoạt chất cynarin quý giá trong bông atiso sấy lạnh giúp mát gan, thải độc và ngủ ngon. Hướng dẫn công thức ủ trà atiso chuẩn vị trà đạo.',
    ngayDang: '12/11/2026',
    tacGia: 'Dược sĩ Thảo mộc',
    chuyenMuc: 'Sức Khỏe & Dinh Dưỡng',
    hinhAnh: 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=800&q=80',
    thoiGianDoc: '6 phút đọc',
  },
  {
    id: 4,
    tieuDe: 'Bột Matcha Tencha Xay Cối Đá Granite: Sự Khác Biệt Giữa Matcha Hảo Hạng & Bột Trà Thường',
    slug: 'matcha-tencha-xay-coi-da-granite',
    tomTat: 'Tìm hiểu quy trình che râm 20 ngày trước thu hoạch và công đoạn nghiền chậm bằng cối đá granit để bảo lưu sắc xanh ngọc bích cùng lượng EGCG dồi dào.',
    ngayDang: '10/11/2026',
    tacGia: 'NutriDaLat Tea Master',
    chuyenMuc: 'Trà Xanh & Pha Chế',
    hinhAnh: 'https://images.unsplash.com/photo-1536256263959-770b48d82b0a?auto=format&fit=crop&w=800&q=80',
    thoiGianDoc: '4 phút đọc',
  },
  {
    id: 5,
    tieuDe: 'Hạt Mắc Ca Lâm Hà: "Nữ Hoàng Các Loại Hạt" Và Giá Trị Dinh Dưỡng Cho Mẹ Bầu',
    slug: 'hat-mac-ca-lam-ha-dinh-duong',
    tomTat: 'Hàm lượng Omega-3, Omega-6 và khoáng chất vi lượng trong hạt macca sấy nứt vỏ tự nhiên không tẩm muối, món quà sức khỏe tuyệt vời cho gia đình.',
    ngayDang: '05/11/2026',
    tacGia: 'Chuyên gia Dinh dưỡng',
    chuyenMuc: 'Sức Khỏe & Dinh Dưỡng',
    hinhAnh: 'https://images.unsplash.com/photo-1567620832903-9fc6debc209f?auto=format&fit=crop&w=800&q=80',
    thoiGianDoc: '5 phút đọc',
  },
]
const baiDaXuatBan = ref([])
const dangTai = ref(false)
const loiTaiThem = ref(false)
const trangTiepTheo = ref(0)
const conBaiViet = ref(false)
async function taiBaiViet() {
  if (dangTai.value) return
  dangTai.value = true
  loiTaiThem.value = false
  try {
    const { duLieu } = await goiApi('/cong-khai/noi-dung/bai-viet?trang=' + trangTiepTheo.value)
    baiDaXuatBan.value.push(...(duLieu?.content ?? []))
    trangTiepTheo.value++
    conBaiViet.value = trangTiepTheo.value < (duLieu?.totalPages ?? 0)
  } catch {
    loiTaiThem.value = baiDaXuatBan.value.length > 0
  } finally {
    dangTai.value = false
  }
}
onMounted(taiBaiViet)
</script>

<template>
  <main class="trang-blog py-5">
    <div class="container">
      <!-- Tiêu đề trang Blog -->
      <div class="dau-trang-noi-dung">
        <span class="badge bg-warning text-dark px-3 py-1 rounded-pill fw-bold mb-2">
          GÓC CHIA SẺ CAO NGUYÊN
        </span>
        <h1 class="tieu-de-cua-hang">Cẩm nang đặc sản Đà Lạt</h1>
        <p class="mo-ta-cua-hang">
          Khám phá những câu chuyện nông sản, bí quyết thưởng thức và kinh nghiệm lựa chọn quà biếu chuẩn vị cao nguyên.
        </p>
      </div>

      <section v-if="baiDaXuatBan.length" class="row g-4 mb-4" aria-label="Bài viết mới">
        <div v-for="bv in baiDaXuatBan" :key="bv.id" class="col-12 col-md-6 col-lg-4">
          <article class="card h-100 overflow-hidden">
            <img v-if="anhNoiDungHienCo(bv.anhDaiDienKey)" :src="anhNoiDungHienCo(bv.anhDaiDienKey)" alt="" class="anh-bai-da-xuat-ban" loading="lazy" />
            <div class="card-body p-4">
              <h2 class="h5">{{ bv.tieuDe }}</h2>
              <p v-if="bv.moTaNgan" class="text-muted small">{{ bv.moTaNgan }}</p>
              <details>
                <summary class="fw-semibold small">Đọc bài viết</summary>
                <p class="small bai-viet-day-du pt-2 mb-0">{{ bv.noiDung }}</p>
              </details>
            </div>
          </article>
        </div>
        <div v-if="conBaiViet" class="col-12">
          <p v-if="loiTaiThem" class="small text-muted" role="status">Chưa tải được bài viết tiếp theo.</p>
          <button type="button" class="btn nut-phu" :disabled="dangTai" @click="taiBaiViet">Xem thêm bài viết</button>
        </div>
      </section>

      <!-- Danh sách bài viết -->
      <div class="row g-4">
        <div v-for="bv in danhSachBaiViet" :key="bv.id" class="col-12 col-md-6 col-lg-4">
          <article class="card h-100 border-0 shadow-sm rounded-4 overflow-hidden the-bai-viet">
            <div class="khung-anh position-relative">
              <img :src="bv.hinhAnh" :alt="bv.tieuDe" class="img-fluid w-100 object-fit-cover" style="height: 220px;" />
              <span class="badge bg-success position-absolute top-0 start-0 m-3 rounded-pill px-3 py-1 small">
                {{ bv.chuyenMuc }}
              </span>
            </div>
            <div class="card-body p-4 d-flex flex-column justify-content-between">
              <div>
                <div class="d-flex align-items-center gap-3 text-muted extra-small mb-2">
                  <span class="d-inline-flex align-items-center gap-1"><Calendar :size="13" /> {{ bv.ngayDang }}</span>
                  <span class="d-inline-flex align-items-center gap-1"><Clock :size="13" /> {{ bv.thoiGianDoc }}</span>
                </div>
                <h2 class="h5 fw-bold mb-2 tieu-de-bai">
                  {{ bv.tieuDe }}
                </h2>
                <p class="text-muted small mb-3">
                  {{ bv.tomTat }}
                </p>
              </div>
              <div class="pt-2 border-top d-flex align-items-center justify-content-between">
                <span class="text-muted extra-small">{{ bv.tacGia }}</span>
                <RouterLink to="/san-pham" class="btn btn-sm btn-link text-success text-decoration-none p-0 fw-semibold d-inline-flex align-items-center gap-1">
                  <span>Khám phá sản phẩm</span>
                  <ArrowRight :size="14" />
                </RouterLink>
              </div>
            </div>
          </article>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
.anh-bai-da-xuat-ban { width: 100%; height: 220px; object-fit: cover; }
.bai-viet-day-du { white-space: pre-wrap; overflow-wrap: anywhere; }

.the-bai-viet {
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.the-bai-viet:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.1) !important;
}

.tieu-de-bai {
  color: #193B29;
  line-height: 1.4;
}

.extra-small {
  font-size: 0.78rem;
}
</style>
