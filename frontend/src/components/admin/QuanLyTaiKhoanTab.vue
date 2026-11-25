<template>
  <div class="quan-ly-tai-khoan">
    <!-- 1. Header & Actions phong cách NutriDaLat Xem Thử -->
    <div class="admin-heading mb-4">
      <div>
        <div class="d-flex align-items-center gap-2 mb-1">
          <span class="cat-overline">HỆ THỐNG NỘI BỘ</span>
          <span class="live-tag">● TÀI KHOẢN NHÂN VIÊN</span>
        </div>
        <h1>Quản lý tài khoản nội bộ</h1>
        <p>Kiểm soát truy cập, phân bổ vai trò và bảo mật đăng nhập cho nhân sự nội bộ NutriDaLat (AUTH-015 / FR-034).</p>
      </div>

      <div class="d-flex align-items-center gap-2">
        <button
          @click="moModalTaoTaiKhoan"
          class="admin-btn admin-btn-primary btn-shine admin-btn-sm"
        >
          <UserPlus :size="15" />
          <span>Thêm nhân viên</span>
        </button>
        <button
          @click="taiDuLieuTaiKhoan"
          class="admin-btn admin-btn-secondary admin-btn-sm"
          :disabled="dangTai"
          title="Tải lại dữ liệu"
        >
          <RotateCw :size="14" :class="{ 'spin-anim': dangTai }" />
          <span class="d-none d-sm-inline">Làm mới</span>
        </button>
      </div>
    </div>

    <!-- 2. Thống kê nhanh Metric Cards chuẩn NutriDaLat Xem Thử -->
    <div class="admin-kpis">
      <div class="kpi">
        <div class="kpi-top">
          <span>Tổng nhân sự</span>
          <span class="kpi-icon" style="background-color: var(--ad-primary-subtle); color: var(--ad-primary);">
            <Users :size="18" />
          </span>
        </div>
        <strong>{{ tongSoTaiKhoan }}</strong>
        <small>Hệ thống nội bộ NutriDaLat</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Đang hoạt động</span>
          <span class="kpi-icon" style="background-color: var(--ad-success-bg); color: var(--ad-success-text);">
            <UserCheck :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-success-text);">{{ soTaiKhoanHoatDong }}</strong>
        <small>Sẵn sàng nhận nhiệm vụ</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Tài khoản tạm khóa</span>
          <span class="kpi-icon" style="background-color: var(--ad-danger-bg); color: var(--ad-danger-text);">
            <UserX :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-danger-text);">{{ soTaiKhoanBiKhoa }}</strong>
        <small>Bị đình chỉ đăng nhập</small>
      </div>

      <div class="kpi">
        <div class="kpi-top">
          <span>Quản trị viên</span>
          <span class="kpi-icon" style="background-color: var(--ad-warning-bg); color: var(--ad-warning-text);">
            <ShieldAlert :size="18" />
          </span>
        </div>
        <strong style="color: var(--ad-warning-text);">{{ soQuanTriVien }}</strong>
        <small>Có thẩm quyền cao nhất</small>
      </div>
    </div>

    <!-- 3. Bộ lọc & Tìm kiếm -->
    <div class="admin-card p-3 mb-4">
      <div class="row g-2 align-items-center">
        <div class="col-12 col-md-5">
          <div class="position-relative">
            <Search :size="15" class="position-absolute text-muted" style="left: 12px; top: 12px;" />
            <input
              v-model="boLoc.tuKhoa"
              type="text"
              class="admin-input ps-5"
              placeholder="Tìm theo tên đăng nhập, họ tên, email, SĐT..."
            />
            <button
              v-if="boLoc.tuKhoa"
              @click="boLoc.tuKhoa = ''"
              class="btn btn-sm btn-link position-absolute text-muted p-0 text-decoration-none"
              style="right: 12px; top: 10px;"
              type="button"
            >
              <X :size="14" />
            </button>
          </div>
        </div>

        <div class="col-6 col-md-3">
          <select v-model="boLoc.vaiTro" class="admin-input">
            <option value="">-- Tất cả vai trò --</option>
            <option v-for="vt in danhSachVaiTro" :key="vt.id" :value="vt.ma">
              {{ vt.ten }} ({{ vt.ma }})
            </option>
          </select>
        </div>

        <div class="col-6 col-md-2">
          <select v-model="boLoc.trangThai" class="admin-input">
            <option value="ALL">-- Tất cả trạng thái --</option>
            <option value="ACTIVE">Đang hoạt động</option>
            <option value="LOCKED">Đã khóa</option>
          </select>
        </div>

        <div class="col-12 col-md-2 text-md-end text-muted small">
          <span>Kết quả <strong>{{ tongSoKetQua }}</strong> / {{ tongSoTaiKhoan }}</span>
        </div>
      </div>
    </div>

    <!-- 4. Thông báo Toast / Feedback -->
    <div v-if="thongBao.noiDung" class="alert alert-dismissible fade show rounded-3 p-3 mb-4 shadow-sm" :class="thongBao.loai === 'success' ? 'alert-success border-success' : 'alert-danger border-danger'">
      <div class="d-flex align-items-center gap-2">
        <CheckCircle2 v-if="thongBao.loai === 'success'" :size="18" />
        <AlertTriangle v-else :size="18" />
        <span>{{ thongBao.noiDung }}</span>
      </div>
      <button type="button" class="btn-close" @click="thongBao.noiDung = ''"></button>
    </div>

    <!-- 5. Bảng Dữ Liệu Nhân Sự -->
    <div class="admin-table-container mb-4">
      <table class="admin-table">
        <thead>
          <tr>
            <th scope="col" style="width: 50px;">#</th>
            <th scope="col">Nhân Sự</th>
            <th scope="col">Thông Tin Liên Hệ</th>
            <th scope="col">Vai Trò Đảm Nhiệm</th>
            <th scope="col">Đăng Nhập Gần Nhất</th>
            <th scope="col" class="text-center" style="width: 140px;">Trạng Thái</th>
            <th scope="col" class="text-end" style="width: 140px;">Thao Tác</th>
          </tr>
        </thead>
          <tbody>
            <!-- Loading Skeleton -->
            <tr v-if="dangTai" v-for="n in 4" :key="n">
              <td colspan="7" class="py-4 text-center text-muted">
                <div class="placeholder-glow">
                  <span class="placeholder col-12 rounded"></span>
                </div>
              </td>
            </tr>

            <!-- Empty State -->
            <tr v-else-if="tongSoKetQua === 0">
              <td colspan="7" class="py-5 text-center text-muted">
                <Users :size="40" class="text-secondary opacity-50 mb-2" />
                <p class="mb-1 fw-medium">Không tìm thấy tài khoản nhân sự phù hợp</p>
                <p class="x-small text-secondary mb-0">Thử thay đổi từ khóa hoặc bộ lọc vai trò/trạng thái</p>
              </td>
            </tr>

            <!-- Row Item -->
            <tr v-else v-for="(tk, idx) in danhSachTaiKhoan" :key="tk.id">
              <td class="ps-3 text-muted small fw-semibold">{{ batDauTaiKhoan + idx }}</td>
              <td>
                <div class="d-flex align-items-center gap-2.5">
                  <div
                    class="avatar-circle rounded-circle d-flex align-items-center justify-content-center fw-bold shadow-xs"
                    :class="getAvatarClass(tk)"
                  >
                    {{ layChuCaiDau(tk.hoTen) }}
                  </div>
                  <div>
                    <div class="fw-semibold text-pine text-truncate" style="max-width: 200px;">
                      {{ tk.hoTen }}
                    </div>
                    <div class="d-flex align-items-center gap-1.5 mt-0.5">
                      <span class="badge bg-light text-secondary border px-1.5 py-0.5 x-small font-monospace">
                        @{{ tk.tenDangNhap }}
                      </span>
                      <span v-if="tk.doiMatKhauLanDau" class="badge bg-warning-subtle text-warning x-small" title="Cần đổi mật khẩu khi đăng nhập lần đầu">
                        Mật khẩu tạm
                      </span>
                    </div>
                  </div>
                </div>
              </td>
              <td>
                <div class="small">
                  <div class="text-dark d-flex align-items-center gap-1 text-truncate" style="max-width: 220px;">
                    <Mail :size="13" class="text-muted" />
                    <span>{{ tk.email || '—' }}</span>
                  </div>
                  <div class="text-muted d-flex align-items-center gap-1 mt-0.5">
                    <Phone :size="13" class="text-muted" />
                    <span>{{ tk.soDienThoai || '—' }}</span>
                  </div>
                </div>
              </td>
              <td>
                <div class="d-flex flex-wrap gap-1">
                  <span
                    v-for="vt in tk.vaiTros"
                    :key="vt.id"
                    class="badge rounded-pill px-2 py-1 x-small fw-semibold"
                    :class="getBadgeRoleClass(vt.ma)"
                  >
                    {{ vt.ten }}
                  </span>
                  <span v-if="!tk.vaiTros || tk.vaiTros.length === 0" class="badge bg-secondary-subtle text-secondary x-small">
                    Chưa gán vai trò
                  </span>
                </div>
              </td>
              <td>
                <div class="small">
                  <div v-if="tk.lanDangNhapCuoi" class="text-dark">
                    {{ dinhDangNgay(tk.lanDangNhapCuoi) }}
                  </div>
                  <div v-else class="text-muted fst-italic">
                    Chưa từng đăng nhập
                  </div>
                  <div class="x-small text-muted mt-0.5">
                    Tạo: {{ dinhDangNgayNgan(tk.createdAt) }}
                  </div>
                </div>
              </td>
              <td class="text-center">
                <div class="form-check form-switch d-inline-block">
                  <input
                    class="form-check-input switch-status"
                    type="checkbox"
                    role="switch"
                    :checked="tk.dangHoatDong"
                    :disabled="laAdminGoc(tk) || laChinhMinh(tk) || dangCapNhatId === tk.id"
                    @change="xacNhanDoiTrangThai(tk)"
                    :title="laAdminGoc(tk) ? 'Không thể khóa tài khoản root admin' : (laChinhMinh(tk) ? 'Không thể tự khóa chính mình' : (tk.dangHoatDong ? 'Bấm để tạm khóa' : 'Bấm để kích hoạt'))"
                  />
                </div>
                <div class="x-small fw-semibold mt-0.5" :class="tk.dangHoatDong ? 'text-success' : 'text-danger'">
                  {{ tk.dangHoatDong ? 'Hoạt động' : 'Đã khóa' }}
                </div>
              </td>
              <td class="pe-3 text-end">
                <div class="dropdown d-inline-block">
                  <button
                    class="btn btn-light btn-sm rounded-circle p-1.5 border shadow-2xs"
                    type="button"
                    data-bs-toggle="dropdown"
                    aria-expanded="false"
                  >
                    <MoreVertical :size="16" />
                  </button>
                  <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0 rounded-3 p-1">
                    <li>
                      <button class="dropdown-item d-flex align-items-center gap-2 small py-2 rounded-2" @click="moModalCapNhatThongTin(tk)">
                        <Pencil :size="15" class="text-primary" />
                        <span>Sửa thông tin</span>
                      </button>
                    </li>
                    <li>
                      <button
                        class="dropdown-item d-flex align-items-center gap-2 small py-2 rounded-2"
                        :disabled="laAdminGoc(tk) || laChinhMinh(tk)"
                        :title="laAdminGoc(tk) ? 'Không thể thay đổi vai trò tài khoản quản trị viên gốc' : (laChinhMinh(tk) ? 'Không thể tự thay đổi vai trò' : 'Phân bổ vai trò')"
                        @click="moModalSuaVaiTro(tk)"
                      >
                        <ShieldCheck :size="15" class="text-primary" />
                        <span>Phân bổ vai trò</span>
                      </button>
                    </li>
                    <li>
                      <button class="dropdown-item d-flex align-items-center gap-2 small py-2 rounded-2" @click="moModalDatLaiMatKhau(tk)">
                        <KeyRound :size="15" class="text-warning" />
                        <span>Đặt lại mật khẩu</span>
                      </button>
                    </li>
                    <li v-if="!laAdminGoc(tk) && !laChinhMinh(tk)">
                      <hr class="dropdown-divider my-1" />
                    </li>
                    <li v-if="!laAdminGoc(tk) && !laChinhMinh(tk)">
                      <button
                        class="dropdown-item d-flex align-items-center gap-2 small py-2 rounded-2"
                        :class="tk.dangHoatDong ? 'text-danger' : 'text-success'"
                        @click="xacNhanDoiTrangThai(tk)"
                      >
                        <Lock v-if="tk.dangHoatDong" :size="15" />
                        <Unlock v-else :size="15" />
                        <span>{{ tk.dangHoatDong ? 'Tạm khóa tài khoản' : 'Mở khóa tài khoản' }}</span>
                      </button>
                    </li>
                  </ul>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
    </div>

    <div class="d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-2 mb-4">
      <div class="small text-muted" aria-live="polite">
        Đang hiển thị {{ batDauTaiKhoan }}–{{ ketThucTaiKhoan }} / {{ tongSoKetQua }} tài khoản
      </div>
      <div class="d-flex align-items-center justify-content-between justify-content-sm-end gap-3">
        <div class="d-flex align-items-center gap-2">
          <label for="so-tai-khoan-moi-trang" class="small text-muted text-nowrap">Mỗi trang</label>
          <select id="so-tai-khoan-moi-trang" v-model.number="kichThuocTrang" class="form-select form-select-sm" style="width: 76px">
            <option :value="10">10</option>
            <option :value="25">25</option>
            <option :value="50">50</option>
          </select>
        </div>
        <nav class="d-flex align-items-center gap-2" aria-label="Phân trang tài khoản">
          <button
            type="button"
            class="btn btn-outline-secondary btn-sm"
            aria-label="Trang trước"
            :disabled="trangHienTai <= 1"
            @click="trangHienTai -= 1"
          >
            Trước
          </button>
          <span class="small text-nowrap" aria-live="polite">{{ trangHienTai }} / {{ tongSoTrang }}</span>
          <button
            type="button"
            class="btn btn-outline-secondary btn-sm"
            aria-label="Trang sau"
            :disabled="trangHienTai >= tongSoTrang"
            @click="trangHienTai += 1"
          >
            Sau
          </button>
        </nav>
      </div>
    </div>

    <!-- 6. Modal Thêm Nhân Sự Mới -->
    <div v-if="hienModalTao" class="modal-backdrop-custom d-flex align-items-center justify-content-center p-3">
      <div class="card border-0 shadow-lg rounded-4 modal-box overflow-hidden" style="max-width: 540px; width: 100%;">
        <div class="modal-header bg-pine text-white p-3.5 d-flex align-items-center justify-content-between">
          <div class="d-flex align-items-center gap-2">
            <UserPlus :size="20" class="text-accent" />
            <h5 class="modal-title h6 fw-bold mb-0">Thêm Nhân Sự Mới</h5>
          </div>
          <button type="button" class="btn-close btn-close-white" @click="hienModalTao = false"></button>
        </div>

        <form @submit.prevent="xuLyTaoTaiKhoan" class="card-body p-4">
          <div class="row g-3">
            <div class="col-12 col-md-6">
              <label class="form-label small fw-semibold text-pine">Tên đăng nhập <span class="text-danger">*</span></label>
              <input
                v-model="formTao.tenDangNhap"
                type="text"
                class="form-control form-control-sm"
                placeholder="vd: nv_kho02"
                required
              />
              <div class="form-text x-small">Dùng chữ thường, số, dấu gạch dưới</div>
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-semibold text-pine">Mật khẩu khởi tạo <span class="text-danger">*</span></label>
              <div class="input-group input-group-sm">
                <input
                  v-model="formTao.matKhau"
                  :type="hienMatKhau ? 'text' : 'password'"
                  class="form-control"
                  placeholder="Tối thiểu 6 ký tự"
                  required
                />
                <button
                  type="button"
                  class="btn btn-outline-secondary"
                  @click="hienMatKhau = !hienMatKhau"
                >
                  <Eye v-if="!hienMatKhau" :size="14" />
                  <EyeOff v-else :size="14" />
                </button>
              </div>
            </div>

            <div class="col-12">
              <label class="form-label small fw-semibold text-pine">Họ và tên đầy đủ <span class="text-danger">*</span></label>
              <input
                v-model="formTao.hoTen"
                type="text"
                class="form-control form-control-sm"
                placeholder="vd: Nguyễn Văn An"
                required
              />
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-semibold text-pine">Email nội bộ</label>
              <input
                v-model="formTao.email"
                type="email"
                class="form-control form-control-sm"
                placeholder="an.nguyen@nutridalat.vn"
              />
            </div>

            <div class="col-12 col-md-6">
              <label class="form-label small fw-semibold text-pine">Số điện thoại</label>
              <input
                v-model="formTao.soDienThoai"
                type="tel"
                class="form-control form-control-sm"
                placeholder="0901234567"
              />
            </div>

            <div class="col-12">
              <label class="form-label small fw-semibold text-pine d-flex align-items-center justify-content-between">
                <span>Phân bổ vai trò <span class="text-danger">*</span></span>
                <span class="text-muted x-small">Ít nhất 1 vai trò</span>
              </label>
              <div class="border rounded-3 p-2.5 bg-light">
                <div v-for="vt in danhSachVaiTro" :key="vt.id" class="form-check mb-2">
                  <input
                    class="form-check-input"
                    type="checkbox"
                    :value="vt.id"
                    v-model="formTao.vaiTroIds"
                    :id="'vt-tao-' + vt.id"
                  />
                  <label class="form-check-label small fw-medium" :for="'vt-tao-' + vt.id">
                    <span class="text-dark">{{ vt.ten }}</span>
                    <span class="badge bg-secondary-subtle text-secondary ms-1 x-small font-monospace">{{ vt.ma }}</span>
                    <span v-if="vt.moTa" class="d-block x-small text-muted">{{ vt.moTa }}</span>
                  </label>
                </div>
              </div>
            </div>
          </div>

          <div v-if="loiModal" class="alert alert-danger py-2 px-3 small mt-3 mb-0">
            {{ loiModal }}
          </div>

          <div class="d-flex justify-content-end gap-2 mt-4 pt-2 border-top">
            <button type="button" class="btn btn-outline-secondary btn-sm px-3 rounded-3" @click="hienModalTao = false">
              Hủy bỏ
            </button>
            <button type="submit" class="btn btn-nutridalat btn-sm px-4 rounded-3 fw-semibold" :disabled="dangLuu">
              <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
              <span>Tạo Tài Khoản</span>
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Modal Cập nhật thông tin tài khoản -->
    <div v-if="hienModalCapNhatThongTin" class="modal-backdrop-custom d-flex align-items-center justify-content-center p-3">
      <div class="card border-0 shadow-lg rounded-4 modal-box overflow-hidden" style="max-width: 540px; width: 100%;">
        <div class="modal-header bg-pine text-white p-3.5 d-flex align-items-center justify-content-between">
          <div class="d-flex align-items-center gap-2">
            <Pencil :size="20" class="text-accent" />
            <h5 class="modal-title h6 fw-bold mb-0">Cập nhật thông tin tài khoản</h5>
          </div>
          <button type="button" class="btn-close btn-close-white" aria-label="Đóng" @click="hienModalCapNhatThongTin = false"></button>
        </div>

        <form @submit.prevent="xuLyCapNhatThongTin" class="card-body p-4">
          <p class="small text-muted mb-3">
            Chỉnh sửa hồ sơ của <strong>@{{ taiKhoanDangChon?.tenDangNhap }}</strong>. Tên đăng nhập và vai trò được quản lý riêng.
          </p>
          <div class="mb-3">
            <label for="cap-nhat-ho-ten" class="form-label small fw-semibold text-pine">Họ và tên <span class="text-danger">*</span></label>
            <input id="cap-nhat-ho-ten" v-model.trim="formCapNhat.hoTen" class="form-control form-control-sm"
              type="text" maxlength="180" autocomplete="name" required />
          </div>
          <div class="row g-3">
            <div class="col-12 col-md-6">
              <label for="cap-nhat-email" class="form-label small fw-semibold text-pine">Email</label>
              <input id="cap-nhat-email" v-model.trim="formCapNhat.email" class="form-control form-control-sm"
                type="email" maxlength="254" autocomplete="email" />
            </div>
            <div class="col-12 col-md-6">
              <label for="cap-nhat-dien-thoai" class="form-label small fw-semibold text-pine">Số điện thoại</label>
              <input id="cap-nhat-dien-thoai" v-model.trim="formCapNhat.soDienThoai" class="form-control form-control-sm"
                type="tel" maxlength="30" autocomplete="tel" />
            </div>
          </div>
          <div v-if="loiModal" class="alert alert-danger py-2 px-3 small mt-3 mb-0" role="alert">
            {{ loiModal }}
          </div>
          <div class="d-flex justify-content-end gap-2 mt-4 pt-2 border-top">
            <button type="button" class="btn btn-outline-secondary btn-sm px-3 rounded-3"
              @click="hienModalCapNhatThongTin = false">Hủy</button>
            <button type="submit" class="btn btn-nutridalat btn-sm px-4 rounded-3 fw-semibold" :disabled="dangLuu">
              <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
              <span>Lưu thay đổi</span>
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 7. Modal Đặt Lại Mật Khẩu -->
    <div v-if="hienModalMatKhau" class="modal-backdrop-custom d-flex align-items-center justify-content-center p-3">
      <div class="card border-0 shadow-lg rounded-4 modal-box overflow-hidden" style="max-width: 440px; width: 100%;">
        <div class="modal-header bg-warning-subtle text-dark p-3.5 d-flex align-items-center justify-content-between border-bottom">
          <div class="d-flex align-items-center gap-2">
            <KeyRound :size="20" class="text-warning" />
            <h5 class="modal-title h6 fw-bold mb-0">Đặt Lại Mật Khẩu</h5>
          </div>
          <button type="button" class="btn-close" @click="hienModalMatKhau = false"></button>
        </div>

        <form @submit.prevent="xuLyDatLaiMatKhau" class="card-body p-4">
          <p class="small text-muted mb-3">
            Đặt lại mật khẩu cho tài khoản <strong>@{{ taiKhoanDangChon?.tenDangNhap }}</strong> ({{ taiKhoanDangChon?.hoTen }}).
            Người dùng sẽ được yêu cầu đổi mật khẩu sau khi đăng nhập.
          </p>

          <div class="mb-3">
            <label class="form-label small fw-semibold text-pine">Mật khẩu mới <span class="text-danger">*</span></label>
            <div class="input-group input-group-sm">
              <input
                v-model="formMatKhau.matKhauMoi"
                :type="hienMatKhauMoi ? 'text' : 'password'"
                class="form-control"
                placeholder="Tối thiểu 6 ký tự"
                required
              />
              <button
                type="button"
                class="btn btn-outline-secondary"
                @click="hienMatKhauMoi = !hienMatKhauMoi"
              >
                <Eye v-if="!hienMatKhauMoi" :size="14" />
                <EyeOff v-else :size="14" />
              </button>
            </div>
            <div class="mt-2">
              <button
                type="button"
                @click="taoMatKhauNgauNhien"
                class="btn btn-link btn-sm p-0 x-small text-decoration-none text-accent"
              >
                + Tự sinh mật khẩu ngẫu nhiên an toàn
              </button>
            </div>
          </div>

          <div v-if="loiModal" class="alert alert-danger py-2 px-3 small mt-3 mb-0">
            {{ loiModal }}
          </div>

          <div class="d-flex justify-content-end gap-2 mt-4 pt-2 border-top">
            <button type="button" class="btn btn-outline-secondary btn-sm px-3 rounded-3" @click="hienModalMatKhau = false">
              Hủy
            </button>
            <button type="submit" class="btn btn-warning btn-sm px-4 rounded-3 fw-semibold text-dark" :disabled="dangLuu">
              <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
              <span>Cập Nhật Mật Khẩu</span>
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 8. Modal Phân Bổ Vai Trò -->
    <div v-if="hienModalVaiTro" class="modal-backdrop-custom d-flex align-items-center justify-content-center p-3">
      <div class="card border-0 shadow-lg rounded-4 modal-box overflow-hidden" style="max-width: 480px; width: 100%;">
        <div class="modal-header bg-pine text-white p-3.5 d-flex align-items-center justify-content-between">
          <div class="d-flex align-items-center gap-2">
            <ShieldCheck :size="20" class="text-accent" />
            <h5 class="modal-title h6 fw-bold mb-0">Phân Bổ Vai Trò</h5>
          </div>
          <button type="button" class="btn-close btn-close-white" @click="hienModalVaiTro = false"></button>
        </div>

        <form @submit.prevent="xuLyCapNhatVaiTro" class="card-body p-4">
          <p class="small text-muted mb-3">
            Cập nhật các quyền hạn đảm nhiệm cho <strong>{{ taiKhoanDangChon?.hoTen }}</strong> (@{{ taiKhoanDangChon?.tenDangNhap }}).
          </p>

          <div class="border rounded-3 p-3 bg-light">
            <div v-for="vt in danhSachVaiTro" :key="vt.id" class="form-check mb-2.5">
              <input
                class="form-check-input"
                type="checkbox"
                :value="vt.id"
                v-model="formVaiTro.vaiTroIds"
                :id="'vt-edit-' + vt.id"
              />
              <label class="form-check-label small fw-medium" :for="'vt-edit-' + vt.id">
                <span class="text-dark">{{ vt.ten }}</span>
                <span class="badge bg-secondary-subtle text-secondary ms-1 x-small font-monospace">{{ vt.ma }}</span>
                <span v-if="vt.moTa" class="d-block x-small text-muted">{{ vt.moTa }}</span>
              </label>
            </div>
          </div>

          <div v-if="loiModal" class="alert alert-danger py-2 px-3 small mt-3 mb-0">
            {{ loiModal }}
          </div>

          <div class="d-flex justify-content-end gap-2 mt-4 pt-2 border-top">
            <button type="button" class="btn btn-outline-secondary btn-sm px-3 rounded-3" @click="hienModalVaiTro = false">
              Hủy
            </button>
            <button type="submit" class="btn btn-nutridalat btn-sm px-4 rounded-3 fw-semibold" :disabled="dangLuu">
              <span v-if="dangLuu" class="spinner-border spinner-border-sm me-1"></span>
              <span>Lưu Vai Trò</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import {
  Users,
  UserPlus,
  UserCheck,
  UserX,
  ShieldAlert,
  ShieldCheck,
  Search,
  X,
  RotateCw,
  MoreVertical,
  Pencil,
  Mail,
  Phone,
  KeyRound,
  Lock,
  Unlock,
  CheckCircle2,
  AlertTriangle,
  Eye,
  EyeOff,
} from 'lucide-vue-next'
import { useXacThucStore } from '@/stores/xacThuc'
import { goiApi } from '@/services/apiClient'

const xacThucStore = useXacThucStore()

// State dữ liệu
const danhSachTaiKhoan = ref([])
const danhSachVaiTro = ref([])
const dangTai = ref(false)
const dangLuu = ref(false)
const dangCapNhatId = ref(null)
const kichThuocTrang = ref(10)
const trangHienTai = ref(1)
const tongSoKetQua = ref(0)
const tongSoTrangApi = ref(0)
const thongKeTaiKhoan = ref({
  tongSoTaiKhoan: 0,
  soTaiKhoanHoatDong: 0,
  soTaiKhoanBiKhoa: 0,
  soQuanTriVien: 0,
})

// Bộ lọc
const boLoc = reactive({
  tuKhoa: '',
  vaiTro: '',
  trangThai: 'ALL',
})

// Thông báo
const thongBao = reactive({
  noiDung: '',
  loai: 'success',
})

// Modals
const hienModalTao = ref(false)
const hienModalCapNhatThongTin = ref(false)
const hienModalMatKhau = ref(false)
const hienModalVaiTro = ref(false)
const taiKhoanDangChon = ref(null)
const loiModal = ref('')
const hienMatKhau = ref(false)
const hienMatKhauMoi = ref(false)

const formTao = reactive({
  tenDangNhap: '',
  matKhau: '',
  hoTen: '',
  email: '',
  soDienThoai: '',
  vaiTroIds: [],
})

const formCapNhat = reactive({
  hoTen: '',
  email: '',
  soDienThoai: '',
})

const formMatKhau = reactive({
  matKhauMoi: '',
})

const formVaiTro = reactive({
  vaiTroIds: [],
})

// Metrics
const soTaiKhoanHoatDong = computed(() => {
  return thongKeTaiKhoan.value.soTaiKhoanHoatDong
})

const soTaiKhoanBiKhoa = computed(() => {
  return thongKeTaiKhoan.value.soTaiKhoanBiKhoa
})

const soQuanTriVien = computed(() => {
  return thongKeTaiKhoan.value.soQuanTriVien
})

const tongSoTaiKhoan = computed(() => thongKeTaiKhoan.value.tongSoTaiKhoan)
const tongSoTrang = computed(() => Math.max(1, tongSoTrangApi.value))
const batDauTaiKhoan = computed(() => {
  if (tongSoKetQua.value === 0) return 0
  return (trangHienTai.value - 1) * kichThuocTrang.value + 1
})
const ketThucTaiKhoan = computed(() => Math.min(trangHienTai.value * kichThuocTrang.value, tongSoKetQua.value))

let boDemTaiLaiTaiKhoan = null
let lanTaiTaiKhoan = 0

function henTaiLaiTaiKhoan() {
  if (boDemTaiLaiTaiKhoan) clearTimeout(boDemTaiLaiTaiKhoan)
  boDemTaiLaiTaiKhoan = setTimeout(() => {
    boDemTaiLaiTaiKhoan = null
    taiDuLieuTaiKhoan()
  }, 250)
}

watch(
  [() => boLoc.tuKhoa, () => boLoc.vaiTro, () => boLoc.trangThai, kichThuocTrang],
  () => {
    if (trangHienTai.value !== 1) {
      trangHienTai.value = 1
      return
    }
    henTaiLaiTaiKhoan()
  }
)

watch(trangHienTai, () => henTaiLaiTaiKhoan())

// Helper checks
function laAdminGoc(tk) {
  return tk.tenDangNhap?.toLowerCase() === 'admin'
}

function laChinhMinh(tk) {
  return xacThucStore.nguoiDung?.id === tk.id
}

function layChuCaiDau(hoTen) {
  if (!hoTen) return 'U'
  const parts = hoTen.trim().split(' ')
  return parts[parts.length - 1].charAt(0).toUpperCase()
}

function getAvatarClass(tk) {
  if (!tk.dangHoatDong) return 'bg-secondary text-white'
  const hasAdmin = tk.vaiTros?.some((vt) => vt.ma === 'ADMIN')
  if (hasAdmin) return 'bg-purple-subtle text-purple'
  const hasKho = tk.vaiTros?.some((vt) => vt.ma.includes('KHO'))
  if (hasKho) return 'bg-amber-subtle text-amber'
  return 'bg-pine-subtle text-pine'
}

function getBadgeRoleClass(ma) {
  switch (ma) {
    case 'ADMIN':
      return 'bg-purple text-white'
    case 'NHAN_VIEN_BAN_HANG':
      return 'bg-pine text-white'
    case 'NHAN_VIEN_KHO':
      return 'bg-amber text-dark'
    case 'NHAN_VIEN_GIAO_HANG':
      return 'bg-info text-white'
    default:
      return 'bg-secondary text-white'
  }
}

function dinhDangNgay(dateStr) {
  if (!dateStr) return '—'
  const d = new Date(dateStr)
  return d.toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function dinhDangNgayNgan(dateStr) {
  if (!dateStr) return '—'
  const d = new Date(dateStr)
  return d.toLocaleDateString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  })
}

// API Calls
async function taiDuLieuTaiKhoan() {
  const lanTaiHienTai = ++lanTaiTaiKhoan
  dangTai.value = true
  try {
    const thamSo = new URLSearchParams({
      trang: String(trangHienTai.value - 1),
      kichThuoc: String(kichThuocTrang.value),
    })
    if (boLoc.tuKhoa.trim()) thamSo.set('tuKhoa', boLoc.tuKhoa.trim())
    if (boLoc.vaiTro) thamSo.set('vaiTro', boLoc.vaiTro)
    if (boLoc.trangThai !== 'ALL') thamSo.set('dangHoatDong', String(boLoc.trangThai === 'ACTIVE'))

    const [resUsers, resRoles] = await Promise.all([
      goiApi(`/quan-tri/tai-khoan?${thamSo.toString()}`),
      goiApi('/quan-tri/vai-tro'),
    ])
    if (lanTaiHienTai !== lanTaiTaiKhoan) return

    if (resUsers.thanhCong && resUsers.duLieu) {
      const duLieuTrang = resUsers.duLieu
      danhSachTaiKhoan.value = duLieuTrang.content || []
      tongSoKetQua.value = duLieuTrang.totalElements || 0
      tongSoTrangApi.value = duLieuTrang.totalPages || 0
      thongKeTaiKhoan.value = {
        tongSoTaiKhoan: duLieuTrang.tongSoTaiKhoan || 0,
        soTaiKhoanHoatDong: duLieuTrang.soTaiKhoanHoatDong || 0,
        soTaiKhoanBiKhoa: duLieuTrang.soTaiKhoanBiKhoa || 0,
        soQuanTriVien: duLieuTrang.soQuanTriVien || 0,
      }
      if (trangHienTai.value > tongSoTrang.value) {
        trangHienTai.value = tongSoTrang.value
        return
      }
    }

    if (resRoles.thanhCong && resRoles.duLieu) {
      danhSachVaiTro.value = resRoles.duLieu
    }
  } catch (err) {
    if (lanTaiHienTai === lanTaiTaiKhoan) {
      thongBao.noiDung = 'Không thể tải danh sách tài khoản: ' + (err.message || 'Lỗi kết nối')
      thongBao.loai = 'danger'
    }
  } finally {
    if (lanTaiHienTai === lanTaiTaiKhoan) dangTai.value = false
  }
}

function moModalTaoTaiKhoan() {
  formTao.tenDangNhap = ''
  formTao.matKhau = ''
  formTao.hoTen = ''
  formTao.email = ''
  formTao.soDienThoai = ''
  formTao.vaiTroIds = danhSachVaiTro.value.length > 0 ? [danhSachVaiTro.value[0].id] : []
  loiModal.value = ''
  hienModalTao.value = true
}

async function xuLyTaoTaiKhoan() {
  if (formTao.vaiTroIds.length === 0) {
    loiModal.value = 'Vui lòng chọn ít nhất một vai trò'
    return
  }

  dangLuu.value = true
  loiModal.value = ''
  try {
    const res = await goiApi('/quan-tri/tai-khoan', {
      method: 'POST',
      body: JSON.stringify(formTao),
    })

    if (res.thanhCong) {
      hienModalTao.value = false
      thongBao.noiDung = 'Đã tạo tài khoản ' + formTao.tenDangNhap + ' thành công!'
      thongBao.loai = 'success'
      await taiDuLieuTaiKhoan()
    } else {
      loiModal.value = res.thongDiep || 'Tạo tài khoản thất bại'
    }
  } catch (err) {
    loiModal.value = err.message || 'Lỗi xử lý hệ thống'
  } finally {
    dangLuu.value = false
  }
}

async function xacNhanDoiTrangThai(tk) {
  if (laAdminGoc(tk)) {
    thongBao.noiDung = 'Không thể khóa tài khoản quản trị viên gốc (admin)'
    thongBao.loai = 'danger'
    return
  }
  if (laChinhMinh(tk)) {
    thongBao.noiDung = 'Bạn không thể tự khóa tài khoản của chính mình'
    thongBao.loai = 'danger'
    return
  }

  const hanhDong = tk.dangHoatDong ? 'tạm khóa' : 'mở khóa'
  dangCapNhatId.value = tk.id
  try {
    const res = await goiApi(`/quan-tri/tai-khoan/${tk.id}/trang-thai`, {
      method: 'PUT',
      body: JSON.stringify({ dangHoatDong: !tk.dangHoatDong }),
    })

    if (res.thanhCong) {
      thongBao.noiDung = `Đã ${hanhDong} tài khoản @${tk.tenDangNhap} thành công!`
      thongBao.loai = 'success'
      await taiDuLieuTaiKhoan()
    } else {
      thongBao.noiDung = res.thongDiep || 'Cập nhật thất bại'
      thongBao.loai = 'danger'
    }
  } catch (err) {
    thongBao.noiDung = err.message || 'Lỗi khi cập nhật trạng thái'
    thongBao.loai = 'danger'
  } finally {
    dangCapNhatId.value = null
  }
}

function moModalCapNhatThongTin(tk) {
  taiKhoanDangChon.value = tk
  formCapNhat.hoTen = tk.hoTen || ''
  formCapNhat.email = tk.email || ''
  formCapNhat.soDienThoai = tk.soDienThoai || ''
  loiModal.value = ''
  hienModalCapNhatThongTin.value = true
}

async function xuLyCapNhatThongTin() {
  if (!formCapNhat.hoTen.trim()) {
    loiModal.value = 'Họ tên không được để trống'
    return
  }

  dangLuu.value = true
  loiModal.value = ''
  try {
    const res = await goiApi(`/quan-tri/tai-khoan/${taiKhoanDangChon.value.id}`, {
      method: 'PUT',
      body: JSON.stringify({
        hoTen: formCapNhat.hoTen.trim(),
        email: formCapNhat.email.trim() || null,
        soDienThoai: formCapNhat.soDienThoai.trim() || null,
      }),
    })

    if (res.thanhCong) {
      Object.assign(taiKhoanDangChon.value, {
        hoTen: formCapNhat.hoTen.trim(),
        email: formCapNhat.email.trim() || null,
        soDienThoai: formCapNhat.soDienThoai.trim() || null,
      })
      hienModalCapNhatThongTin.value = false
      thongBao.noiDung = 'Đã cập nhật thông tin tài khoản thành công!'
      thongBao.loai = 'success'
    } else {
      loiModal.value = res.thongDiep || 'Cập nhật thông tin thất bại'
    }
  } catch (err) {
    loiModal.value = err.message || 'Lỗi khi cập nhật thông tin'
  } finally {
    dangLuu.value = false
  }
}

function moModalDatLaiMatKhau(tk) {
  taiKhoanDangChon.value = tk
  formMatKhau.matKhauMoi = ''
  loiModal.value = ''
  hienModalMatKhau.value = true
}

function taoMatKhauNgauNhien() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%^&*'
  const byteNgauNhien = new Uint8Array(16)
  crypto.getRandomValues(byteNgauNhien)
  const pass = Array.from(byteNgauNhien, (byte) => chars.charAt(byte % chars.length)).join('')
  formMatKhau.matKhauMoi = pass
  hienMatKhauMoi.value = true
}

async function xuLyDatLaiMatKhau() {
  if (!formMatKhau.matKhauMoi || formMatKhau.matKhauMoi.length < 6) {
    loiModal.value = 'Mật khẩu mới tối thiểu 6 ký tự'
    return
  }

  dangLuu.value = true
  loiModal.value = ''
  try {
    const res = await goiApi(`/quan-tri/tai-khoan/${taiKhoanDangChon.value.id}/dat-lai-mat-khau`, {
      method: 'PUT',
      body: JSON.stringify(formMatKhau),
    })

    if (res.thanhCong) {
      hienModalMatKhau.value = false
      thongBao.noiDung = `Đã đặt lại mật khẩu cho @${taiKhoanDangChon.value.tenDangNhap} thành công!`
      thongBao.loai = 'success'
    } else {
      loiModal.value = res.thongDiep || 'Đặt lại mật khẩu thất bại'
    }
  } catch (err) {
    loiModal.value = err.message || 'Lỗi hệ thống'
  } finally {
    dangLuu.value = false
  }
}

function moModalSuaVaiTro(tk) {
  taiKhoanDangChon.value = tk
  formVaiTro.vaiTroIds = tk.vaiTros ? tk.vaiTros.map((v) => v.id) : []
  loiModal.value = ''
  hienModalVaiTro.value = true
}

async function xuLyCapNhatVaiTro() {
  if (formVaiTro.vaiTroIds.length === 0) {
    loiModal.value = 'Tài khoản cần có ít nhất một vai trò'
    return
  }

  dangLuu.value = true
  loiModal.value = ''
  try {
    const res = await goiApi(`/quan-tri/tai-khoan/${taiKhoanDangChon.value.id}/vai-tro`, {
      method: 'PUT',
      body: JSON.stringify(formVaiTro),
    })

    if (res.thanhCong) {
      hienModalVaiTro.value = false
      thongBao.noiDung = `Đã cập nhật vai trò cho @${taiKhoanDangChon.value.tenDangNhap} thành công!`
      thongBao.loai = 'success'
      await taiDuLieuTaiKhoan()
    } else {
      loiModal.value = res.thongDiep || 'Cập nhật vai trò thất bại'
    }
  } catch (err) {
    loiModal.value = err.message || 'Lỗi hệ thống'
  } finally {
    dangLuu.value = false
  }
}

onMounted(() => {
  taiDuLieuTaiKhoan()
})
</script>

<style scoped>
.quan-ly-tai-khoan {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.text-pine {
  color: #244F38;
}

.text-accent {
  color: #E5A93C;
}

.bg-pine {
  background-color: #244F38 !important;
}

.bg-pine-subtle {
  background-color: rgba(36, 79, 56, 0.12) !important;
}

.bg-purple {
  background-color: #7C3AED !important;
}

.bg-purple-subtle {
  background-color: rgba(124, 58, 237, 0.12) !important;
}

.text-purple {
  color: #7C3AED !important;
}

.bg-amber {
  background-color: #F59E0B !important;
}

.bg-amber-subtle {
  background-color: rgba(245, 158, 11, 0.15) !important;
}

.text-amber {
  color: #B45309 !important;
}

.header-icon-box {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background-color: var(--ad-primary-light);
  color: var(--ad-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.btn-nutridalat {
  background-color: #244F38;
  color: #ffffff;
  border: none;
  transition: all 0.2s ease;
}

.btn-nutridalat:hover {
  background-color: #1b3d2b;
  color: #ffffff;
}

.card-kpi {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card-kpi:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.06) !important;
}

.avatar-circle {
  width: 38px;
  height: 38px;
  font-size: 0.95rem;
  flex-shrink: 0;
}

.spin-anim {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.x-small {
  font-size: 0.75rem;
}

.modal-backdrop-custom {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(4px);
  z-index: 1050;
  animation: fadeIn 0.2s ease;
}

.modal-box {
  animation: scaleUp 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes scaleUp {
  from {
    opacity: 0;
    transform: scale(0.96);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.switch-status {
  cursor: pointer;
  width: 2.2em;
  height: 1.15em;
}

.switch-status:checked {
  background-color: #10B981;
  border-color: #10B981;
}

/* ==========================================================================
   DARK MODE ADAPTATION (BẢO VỆ TƯƠNG PHẢN & TRẢI NGHIỆM NGƯỜI DÙNG)
   ========================================================================== */
:global([data-theme='dark']) .text-pine,
:global(.che-do-toi) .text-pine {
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .bg-pine-subtle,
:global(.che-do-toi) .bg-pine-subtle {
  background-color: rgba(52, 211, 153, 0.15) !important;
  color: #6ee7b7 !important;
}

:global([data-theme='dark']) .card,
:global(.che-do-toi) .card {
  background-color: #172a1f !important;
  border-color: rgba(255, 255, 255, 0.08) !important;
  color: #f1f5f9 !important;
}

:global([data-theme='dark']) .table,
:global(.che-do-toi) .table {
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .table thead,
:global(.che-do-toi) .table thead,
:global([data-theme='dark']) .table thead th,
:global(.che-do-toi) .table thead th {
  background-color: #111d15 !important;
  color: #94a3b8 !important;
  border-bottom-color: rgba(255, 255, 255, 0.08) !important;
}

:global([data-theme='dark']) .table tbody td,
:global(.che-do-toi) .table tbody td {
  border-bottom-color: rgba(255, 255, 255, 0.05) !important;
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .table-hover > tbody > tr:hover,
:global(.che-do-toi) .table-hover > tbody > tr:hover {
  background-color: rgba(255, 255, 255, 0.03) !important;
}

:global([data-theme='dark']) .form-control,
:global([data-theme='dark']) .form-select,
:global(.che-do-toi) .form-control,
:global(.che-do-toi) .form-select {
  background-color: #111d15 !important;
  border-color: #244f38 !important;
  color: #f8fafc !important;
}

:global([data-theme='dark']) .bg-light,
:global(.che-do-toi) .bg-light {
  background-color: #111d15 !important;
  color: #e2e8f0 !important;
}

:global([data-theme='dark']) .modal-box,
:global(.che-do-toi) .modal-box {
  background-color: #172a1f !important;
  color: #f1f5f9 !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}
</style>
