<script setup>
import { ref } from 'vue'
import {
  ShieldCheck,
  Truck,
  RotateCcw,
  Percent,
  CheckCircle2,
  Sparkles,
  Phone,
  Mail,
  Send,
  Building2,
  Users,
  Award,
} from 'lucide-vue-next'

const hoTen = ref('')
const soDienThoai = ref('')
const email = ref('')
const khuVuc = ref('')

const cacTinhThanh = [
  'An Giang',
  'Bắc Ninh',
  'Cà Mau',
  'Cao Bằng',
  'Cần Thơ',
  'Đà Nẵng',
  'Đắk Lắk',
  'Điện Biên',
  'Đồng Nai',
  'Đồng Tháp',
  'Gia Lai',
  'Hà Nội',
  'Hà Tĩnh',
  'Hải Phòng',
  'Huế',
  'Hưng Yên',
  'Khánh Hòa',
  'Lai Châu',
  'Lâm Đồng',
  'Lạng Sơn',
  'Lào Cai',
  'Nghệ An',
  'Ninh Bình',
  'Phú Thọ',
  'Quảng Ngãi',
  'Quảng Ninh',
  'Quảng Trị',
  'Sơn La',
  'Tây Ninh',
  'Thái Nguyên',
  'Thanh Hóa',
  'TP. Hồ Chí Minh',
  'Tuyên Quang',
  'Vĩnh Long',
]
const loaiHinh = ref('CUA_HANG')
const ghiChu = ref('')
const daGui = ref(false)
const dangGui = ref(false)

function guiDangKy() {
  if (!hoTen.value.trim() || !soDienThoai.value.trim()) return

  dangGui.value = true
  setTimeout(() => {
    dangGui.value = false
    daGui.value = true
  }, 800)
}

const quyenLoiDaiLy = [
  {
    tieuDe: 'Chiết Khấu Đến 35%',
    moTa: 'Tỷ lệ chiết khấu linh hoạt theo doanh số, thanh toán minh bạch, thưởng quý hấp dẫn cho đại lý đạt chỉ tiêu.',
    icon: Percent,
  },
  {
    tieuDe: '100% Chính Gốc Đà Lạt',
    moTa: 'Chứng nhận VSATTP, nguồn gốc rõ ràng từ Cầu Đất, Đơn Dương, Lạc Dương. Đạt chuẩn OCOP cao cấp.',
    icon: Award,
  },
  {
    tieuDe: 'Hỗ Trợ Đổi Hàng & Hạn Dùng',
    moTa: 'Chính sách thu hồi/đổi hàng cận date linh hoạt, giúp đối tác đại lý an tâm về tồn kho và chất lượng tươi mới.',
    icon: RotateCcw,
  },
  {
    tieuDe: 'Tư Liệu Marketing & Mẫu Thử',
    moTa: 'Cung cấp trọn bộ ảnh chụp chuyên nghiệp, video quy trình, chứng nhận kiểm nghiệm và bộ mẫu thử cho khách dùng thử.',
    icon: Sparkles,
  },
]

const cacCapDo = [
  {
    ten: 'Đại Lý Cấp 1 (Nhà Phân Phối Tỉnh)',
    chietKhau: '30% - 35%',
    yeuCau: 'Doanh số từ 50 triệu/tháng',
    quyenLoi: [
      'Độc quyền phân phối theo khu vực',
      'Hỗ trợ chi phí biển hiệu & kệ trưng bày',
      'Đổi trả 100% nếu hàng cận date',
      'Hỗ trợ đào tạo kiến thức đặc sản',
    ],
  },
  {
    ten: 'Đại Lý Cấp 2 (Cửa Hàng / Tiệm Trà)',
    chietKhau: '20% - 28%',
    yeuCau: 'Đơn hàng từ 5 triệu đồng',
    quyenLoi: [
      'Giao hàng nhanh toàn quốc',
      'Tặng kèm mẫu thử và standee trưng bày',
      'Chính sách công nợ linh hoạt sau 3 đơn',
    ],
  },
  {
    ten: 'Cộng Tác Viên (Dropshipping Online)',
    chietKhau: '15% - 20%',
    yeuCau: 'Không cần bỏ vốn ôm hàng',
    quyenLoi: [
      'NutriDaLat đóng gói & ship thẳng cho khách',
      'Cung cấp hình ảnh & bài viết mẫu bán hàng',
      'Hoa hồng chi trả định kỳ vào mùng 5 hàng tháng',
    ],
  },
]
</script>

<template>
  <main class="trang-dai-ly">
    <!-- Hero Banner Đại Lý mang phong cách DaLaVi -->
    <section class="banner-dai-ly text-white py-5 position-relative overflow-hidden">
      <div class="lop-phu-nen"></div>
      <div class="container position-relative z-2 py-4">
        <div class="row align-items-center g-4">
          <div class="col-12 col-lg-8">
            <span class="badge bg-warning text-dark px-3 py-2 rounded-pill fw-bold mb-3">
              HỢP TÁC PHÁT TRIỂN NÔNG SẢN ĐÀ LẠT
            </span>
            <h1 class="display-5 fw-semibold mb-3">
              Chính Sách Hợp Tác Đại Lý & Nhà Phân Phối
            </h1>
            <p class="lead mb-4 text-white-50" style="max-width: 650px;">
              Cùng NutriDaLat lan tỏa tinh hoa nông sản cao nguyên sạch đến hàng triệu người tiêu dùng Việt Nam. Chiết khấu hấp dẫn, hỗ trợ toàn diện và đồng hành bền vững.
            </p>
            <div class="d-flex flex-wrap gap-3">
              <a href="#form-dang-ky" class="btn nut-da-quy py-3 px-4 fw-bold">
                Đăng ký làm Đại lý ngay
              </a>
              <a href="tel:0388880701" class="btn btn-outline-light py-3 px-4 fw-semibold d-inline-flex align-items-center gap-2">
                <Phone :size="18" />
                <span>Hotline: 0388.880.701</span>
              </a>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 4 Quyền Lợi Hợp Tác Cốt Lõi -->
    <section class="py-5 bg-light-subtle">
      <div class="container">
        <div class="text-center mb-5">
          <span class="text-warning fw-bold text-uppercase small" style="letter-spacing: 1px;">
            Lợi Thế Cạnh Tranh
          </span>
          <h2 class="h3 fw-bold text-success mt-1">Tại Sao Nên Đồng Hành Cùng NutriDaLat?</h2>
        </div>

        <div class="row g-4">
          <div v-for="ql in quyenLoiDaiLy" :key="ql.tieuDe" class="col-12 col-md-6 col-lg-3">
            <div class="card h-100 border-0 shadow-sm p-4 rounded-4 the-quyen-loi text-center">
              <div class="icon-hop mx-auto mb-3 text-success">
                <component :is="ql.icon" :size="32" />
              </div>
              <h3 class="h5 fw-bold mb-2">{{ ql.tieuDe }}</h3>
              <p class="text-muted small mb-0">{{ ql.moTa }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Các Cấp Độ Đại Lý -->
    <section class="py-5">
      <div class="container">
        <div class="text-center mb-5">
          <span class="text-warning fw-bold text-uppercase small" style="letter-spacing: 1px;">
            Mô Hình Hợp Tác
          </span>
          <h2 class="h3 fw-bold text-success mt-1">Các Cấp Độ Phân Phối Linh Hoạt</h2>
        </div>

        <div class="row g-4">
          <div v-for="cap in cacCapDo" :key="cap.ten" class="col-12 col-lg-4">
            <div class="card h-100 border-0 shadow-sm p-4 rounded-4 the-cap-do">
              <h3 class="h5 fw-bold mb-2 text-dark">{{ cap.ten }}</h3>
              <div class="my-3 p-3 bg-light rounded-3">
                <div class="small text-muted">Mức chiết khấu:</div>
                <div class="display-6 fw-bold text-warning">{{ cap.chietKhau }}</div>
                <div class="extra-small text-muted mt-1">{{ cap.yeuCau }}</div>
              </div>
              <ul class="list-unstyled mb-0 d-flex flex-column gap-2 small">
                <li v-for="item in cap.quyenLoi" :key="item" class="d-flex align-items-start gap-2">
                  <CheckCircle2 :size="16" class="text-success mt-1 flex-shrink-0" />
                  <span>{{ item }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Form Đăng Ký Đại Lý -->
    <section id="form-dang-ky" class="py-5 bg-light">
      <div class="container">
        <div class="row justify-content-center">
          <div class="col-12 col-lg-8">
            <div class="card border-0 shadow-lg p-4 p-md-5 rounded-4">
              <div class="text-center mb-4">
                <span class="badge bg-success-subtle text-success px-3 py-1 rounded-pill fw-bold mb-2">
                  ĐĂNG KÝ HỢP TÁC
                </span>
                <h2 class="h3 fw-bold text-dark">Gửi Thông Tin Tư Vấn Đại Lý</h2>
                <p class="text-muted small">
                  Chuyên viên quản lý đại lý sẽ liên hệ gửi bảng báo giá sỉ và mẫu hợp đồng trong vòng 24 giờ làm việc.
                </p>
              </div>

              <div v-if="daGui" class="alert alert-success text-center p-4 rounded-3">
                <CheckCircle2 :size="40" class="text-success mb-2" />
                <h4 class="h5 fw-bold text-success">Đã Gửi Đăng Ký Thành Công!</h4>
                <p class="small mb-0 text-muted">
                  Cảm ơn Quý đối tác. Bộ phận phát triển đại lý của NutriDaLat sẽ liên hệ qua số điện thoại <strong>{{ soDienThoai }}</strong> trong thời gian sớm nhất!
                </p>
              </div>

              <form v-else @submit.prevent="guiDangKy" class="d-flex flex-column gap-3">
                <div class="row g-3">
                  <div class="col-12 col-md-6">
                    <label class="form-label small fw-semibold">Họ và tên Quý đối tác *</label>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label small fw-semibold">Số điện thoại liên hệ *</label>
                  </div>
                </div>

                <div class="row g-3">
                  <div class="col-12 col-md-6">
                    <label class="form-label small fw-semibold">Email</label>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label small fw-semibold">Tỉnh / Thành phố dự kiến kinh doanh</label>
                    <select v-model="khuVuc" class="form-select">
                    <option value="">Chọn tỉnh / thành phố</option>
                    <option
                      v-for="tinhThanh in cacTinhThanh"
                      :key="tinhThanh"
                      :value="tinhThanh"
                    >
                      {{ tinhThanh }}
                    </option>
                  </select>
                  </div>
                </div>

                <div>
                  <label class="form-label small fw-semibold">Hình thức hợp tác quan tâm</label>
                  <select v-model="loaiHinh" class="form-select">
                    <option value="CUA_HANG">Đại lý Cửa hàng / Siêu thị đặc sản</option>
                    <option value="NHA_PHAN_PHOI">Nhà phân phối độc quyền cấp tỉnh</option>
                    <option value="DROPSHIP">Cộng tác viên bán hàng Online (Dropship)</option>
                    <option value="DOANH_NGHIEP">Đơn hàng quà tặng sự kiện doanh nghiệp</option>
                  </select>
                </div>

                <div>
                  <label class="form-label small fw-semibold">Nhu cầu hoặc câu hỏi cụ thể</label>
                  <textarea v-model="ghiChu" class="form-control" rows="3" placeholder="Nhập câu hỏi hoặc nhu cầu cần tư vấn..."></textarea>
                </div>

                <button type="submit" class="btn btn-success py-3 fw-bold mt-2 d-flex align-items-center justify-content-center gap-2" :disabled="dangGui">
                  <Send :size="18" />
                  <span>{{ dangGui ? 'Đang gửi thông tin...' : 'GỬI ĐĂNG KÝ HỢP TÁC ĐẠI LÝ' }}</span>
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.banner-dai-ly {
  background: radial-gradient(circle at 70% 30%, #244F38 0%, #193B29 100%);
}

.the-quyen-loi {
  transition: transform 0.25s, box-shadow 0.25s;
}

.the-quyen-loi:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1) !important;
}

.the-cap-do {
  border: 1px solid rgba(0, 0, 0, 0.08) !important;
  transition: transform 0.25s;
}

.the-cap-do:hover {
  transform: translateY(-4px);
  border-color: #e5a93c !important;
}

.nut-da-quy {
  background: linear-gradient(135deg, #e5a93c 0%, #c9881a 100%);
  color: #1a2e22;
  border: none;
}

.nut-da-quy:hover {
  background: linear-gradient(135deg, #f0b84f 0%, #d89625 100%);
}
</style>
