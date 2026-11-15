import test from 'node:test'
import assert from 'node:assert/strict'
import {danhSachDanhMuc,danhSachSanPham,laySanPhamTheoSlug,layBienTheTheoId} from '../src/data/duLieuMau.js'
import {dinhDangTien,boDauTiengViet} from '../src/utils/dinhDang.js'
test('Năm danh mục đúng phạm vi, không có hộp quà',()=>{
 assert.equal(danhSachDanhMuc.length,5)
 assert.equal(danhSachDanhMuc.some(dm=>dm.ma.includes('hop-qua')),false)
 assert.equal(new Set(danhSachDanhMuc.map(dm=>dm.ma)).size,5)
})
test('Slug duy nhất và sản phẩm thuộc danh mục hợp lệ',()=>{
 assert.equal(new Set(danhSachSanPham.map(sp=>sp.slug)).size,danhSachSanPham.length)
 for(const sp of danhSachSanPham){
 assert.ok(danhSachDanhMuc.some(dm=>dm.ma===sp.danhMuc))
 assert.ok(laySanPhamTheoSlug(sp.slug))
 }
})
test('Biến thể duy nhất và giá mẫu > 0',()=>{
 const danhSachId=danhSachSanPham.flatMap(sp=>sp.bienThe.map(bt=>bt.id))
 assert.equal(new Set(danhSachId).size,danhSachId.length)
 for(const id of danhSachId)assert.ok(layBienTheTheoId(id).bienThe.gia>0)
})
test('Định dạng tiền và tìm kiếm bỏ dấu tiếng Việt',()=>{
 assert.ok(dinhDangTien(129000).includes('129'))
 assert.equal(boDauTiengViet('Cà Phê Cầu Đất'),'ca phe cau dat')
})
