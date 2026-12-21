import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useXacThucStore } from '../src/stores/xacThuc'
import {
  chuanHoaDanhSachNhanSu,
  layDanhSachNhanSu,
  laLienHeDaKhoa,
  choPhepChonTrangThaiLienHe,
} from '../src/services/lienHeService'

describe('Quản trị Liên hệ - Phân quyền & Nghiệp vụ (FR-041)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    if (typeof localStorage !== 'undefined' && typeof localStorage.clear === 'function') {
      localStorage.clear()
    }
  })

  it('nhân viên có quyền LIEN_HE_XEM được xem danh sách và chi tiết liên hệ', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 2,
      tenDangNhap: 'nv_banhang',
      vaiTros: ['NHAN_VIEN_BAN_HANG'],
      quyens: ['LIEN_HE_XEM'],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(false)
  })

  it('nhân viên có cả LIEN_HE_XEM và LIEN_HE_XU_LY được quyền xử lý liên hệ', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 2,
      tenDangNhap: 'nv_banhang',
      vaiTros: ['NHAN_VIEN_BAN_HANG'],
      quyens: ['LIEN_HE_XEM', 'LIEN_HE_XU_LY'],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(true)
  })

  it('admin luôn có đầy đủ quyền xem và xử lý liên hệ kể cả khi mảng quyens rỗng', () => {
    const store = useXacThucStore()
    store.nguoiDung = {
      id: 1,
      tenDangNhap: 'admin',
      vaiTros: ['ADMIN'],
      quyens: [],
    }

    expect(store.coQuyen('LIEN_HE_XEM')).toBe(true)
    expect(store.coQuyen('LIEN_HE_XU_LY')).toBe(true)
    expect(store.laAdmin).toBe(true)
  })

  it('kiểm tra phạm vi xử lý liên hệ cho nhân viên và admin', () => {
    const userId = 2

    // Helper mô phỏng hàm coTheXuLyLienHe trong QuanLyLienHeTab.vue
    function coTheXuLy(lh, laAdmin, quyenXuLy, currentUserId) {
      if (!quyenXuLy) return false
      if (laAdmin) return true
      return !lh.assignedTo || lh.assignedTo === currentUserId
    }

    const lhChuaGan = { id: 1, trangThai: 'CHO_XU_LY', assignedTo: null }
    const lhCuaToi = { id: 2, trangThai: 'DANG_XU_LY', assignedTo: 2 }
    const lhCuaNguoiKhac = { id: 3, trangThai: 'DANG_XU_LY', assignedTo: 5 }

    // Nhân viên có quyền xử lý:
    expect(coTheXuLy(lhChuaGan, false, true, userId)).toBe(true)
    expect(coTheXuLy(lhCuaToi, false, true, userId)).toBe(true)
    expect(coTheXuLy(lhCuaNguoiKhac, false, true, userId)).toBe(false) // Không được xử lý của người khác

    // Nhân viên chỉ có quyền xem (không có LIEN_HE_XU_LY):
    expect(coTheXuLy(lhChuaGan, false, false, userId)).toBe(false)

    // Quản trị viên (Admin):
    expect(coTheXuLy(lhCuaNguoiKhac, true, true, 1)).toBe(true)
  })

  it('chuyển trạng thái một chiều và khóa hoàn toàn khi đã hoàn tất (DA_XU_LY)', () => {
    // Hiện tại là CHO_XU_LY: giữ nguyên hoặc tiến lên DANG_XU_LY / DA_XU_LY
    expect(choPhepChonTrangThaiLienHe('CHO_XU_LY', 'CHO_XU_LY')).toBe(true)
    expect(choPhepChonTrangThaiLienHe('CHO_XU_LY', 'DANG_XU_LY')).toBe(true)
    expect(choPhepChonTrangThaiLienHe('CHO_XU_LY', 'DA_XU_LY')).toBe(true)

    // Hiện tại là DANG_XU_LY: cấm lùi về CHO_XU_LY
    expect(choPhepChonTrangThaiLienHe('DANG_XU_LY', 'CHO_XU_LY')).toBe(false)
    expect(choPhepChonTrangThaiLienHe('DANG_XU_LY', 'DANG_XU_LY')).toBe(true)
    expect(choPhepChonTrangThaiLienHe('DANG_XU_LY', 'DA_XU_LY')).toBe(true)

    // Hiện tại là DA_XU_LY: khóa hoàn toàn, không thể lùi hoặc sửa
    expect(choPhepChonTrangThaiLienHe('DA_XU_LY', 'CHO_XU_LY')).toBe(false)
    expect(choPhepChonTrangThaiLienHe('DA_XU_LY', 'DANG_XU_LY')).toBe(false)
    expect(choPhepChonTrangThaiLienHe('DA_XU_LY', 'DA_XU_LY')).toBe(true)

    expect(laLienHeDaKhoa({ trangThai: 'CHO_XU_LY' })).toBe(false)
    expect(laLienHeDaKhoa({ trangThai: 'DANG_XU_LY' })).toBe(false)
    expect(laLienHeDaKhoa({ trangThai: 'DA_XU_LY' })).toBe(true)
  })

  it('ánh xạ đúng danh sách nhân sự từ TrangTaiKhoanQuanTriDto (duLieu.content), fallback trường và lọc tài khoản nội bộ', async () => {
    const danhSach = chuanHoaDanhSachNhanSu({
      content: [
        {
          id: 1,
          hoTen: 'Quản Trị Viên',
          tenDangNhap: 'admin',
          dangHoatDong: true,
          vaiTros: [{ id: 1, ma: 'ADMIN', ten: 'Quản trị viên' }],
        },
        {
          id: 2,
          tenHienThi: 'Nhân Viên Bán Hàng',
          username: 'nv_banhang',
          dangHoatDong: true,
          vaiTros: [{ id: 2, ma: 'NHAN_VIEN_BAN_HANG', ten: 'Nhân viên bán hàng' }],
        },
        {
          id: 3,
          fullName: 'Nhân Viên Kho',
          email: 'kho@nutridalat.vn',
          dangHoatDong: true,
          vaiTros: [{ id: 3, ma: 'NHAN_VIEN_KHO', ten: 'Nhân viên kho' }],
        },
        {
          id: 4,
          hoTen: 'Tài khoản bị khóa',
          tenDangNhap: 'locked_staff',
          dangHoatDong: false,
          vaiTros: [{ id: 2, ma: 'NHAN_VIEN_BAN_HANG', ten: 'Nhân viên bán hàng' }],
        },
        {
          id: 5,
          hoTen: 'Khách hàng thành viên',
          tenDangNhap: 'khach_1',
          dangHoatDong: true,
          vaiTros: [{ id: 9, ma: 'KHACH_HANG', ten: 'Khách hàng' }],
        },
      ],
      totalElements: 5,
    })

    expect(danhSach).toHaveLength(3)
    expect(danhSach[0].nhanHienThi).toBe('Quản Trị Viên (admin)')
    expect(danhSach[1].nhanHienThi).toBe('Nhân Viên Bán Hàng (nv_banhang)')
    expect(danhSach[2].nhanHienThi).toBe('Nhân Viên Kho (kho@nutridalat.vn)')

    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        headers: { get: () => 'application/json' },
        json: async () => ({
          thanhCong: true,
          duLieu: {
            content: [
              {
                id: 10,
                hoTen: 'Vũ Quốc Cường',
                tenDangNhap: 'cuongvq',
                dangHoatDong: true,
                vaiTros: [{ id: 1, ma: 'ADMIN', ten: 'Quản trị viên' }],
              },
            ],
          },
        }),
      })
    )

    const tuApi = await layDanhSachNhanSu()
    expect(tuApi).toHaveLength(1)
    expect(tuApi[0].nhanHienThi).toBe('Vũ Quốc Cường (cuongvq)')
    vi.unstubAllGlobals()
  })
})
