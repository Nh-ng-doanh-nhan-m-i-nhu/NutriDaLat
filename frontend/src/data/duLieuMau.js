// DỮ LIỆU MINH HỌA, không phải thông tin giá/tồn kho thật. Chưa kết nối API Backend.
export const danhSachDanhMuc = [
 {ma:'tra-da-lat',ten:'Trà Đà Lạt',bieuTuong:'🍃',mau:'tra',moTa:'Hương trà cao nguyên'},
 {ma:'ca-phe-cau-dat',ten:'Cà phê Cầu Đất',bieuTuong:'☕',mau:'caphe',moTa:'Đậm đà từ cao nguyên'},
 {ma:'matcha',ten:'Matcha',bieuTuong:'🍵',mau:'matcha',moTa:'Sắc xanh tinh khiết'},
 {ma:'trai-cay-say',ten:'Trái cây sấy & mứt',bieuTuong:'🍓',mau:'traicay',moTa:'Vị ngọt tự nhiên'},
 {ma:'hat-dinh-duong',ten:'Hạt dinh dưỡng',bieuTuong:'🌰',mau:'hat',moTa:'Giòn thơm, bổ dưỡng'}
]
export const danhSachSanPham = [
 {id:1,slug:'tra-atiso-da-lat',ten:'Trà atisô Đà Lạt',danhMuc:'tra-da-lat',bieuTuong:'🍃',moTa:'Thanh nhẹ mỗi ngày',noiBat:true,bienThe:[{id:101,ten:'Hộp 20 túi lọc',gia:89000},{id:102,ten:'Hộp 40 túi lọc',gia:159000}]},
 {id:2,slug:'tra-oolong-cao-nguyen',ten:'Trà Ô Long cao nguyên',danhMuc:'tra-da-lat',bieuTuong:'🍵',moTa:'Hương thơm tinh tế',noiBat:false,bienThe:[{id:201,ten:'Gói 100g',gia:119000},{id:202,ten:'Gói 250g',gia:249000}]},
 {id:3,slug:'ca-phe-arabica-cau-dat',ten:'Cà phê Arabica Cầu Đất',danhMuc:'ca-phe-cau-dat',bieuTuong:'☕',moTa:'Nốt hương trái cây',noiBat:true,bienThe:[{id:301,ten:'Hạt 250g',gia:145000},{id:302,ten:'Hạt 500g',gia:275000}]},
 {id:4,slug:'ca-phe-rang-moc',ten:'Cà phê rang mộc',danhMuc:'ca-phe-cau-dat',bieuTuong:'☕',moTa:'Thơm nồng nguyên bản',noiBat:false,bienThe:[{id:401,ten:'Bột 250g',gia:99000},{id:402,ten:'Bột 500g',gia:185000}]},
 {id:5,slug:'bot-matcha-nguyen-chat',ten:'Bột matcha nguyên chất',danhMuc:'matcha',bieuTuong:'🍵',moTa:'Xanh dịu, mịn thơm',noiBat:true,bienThe:[{id:501,ten:'Hũ 50g',gia:129000},{id:502,ten:'Hũ 100g',gia:235000}]},
 {id:6,slug:'matcha-latte',ten:'Bột matcha latte',danhMuc:'matcha',bieuTuong:'🌿',moTa:'Vị thanh, dễ pha',noiBat:false,bienThe:[{id:601,ten:'Gói 200g',gia:159000}]},
 {id:7,slug:'hong-treo-gio',ten:'Hồng treo gió Đà Lạt',danhMuc:'trai-cay-say',bieuTuong:'🍊',moTa:'Dẻo ngọt tự nhiên',noiBat:true,bienThe:[{id:701,ten:'Hộp 250g',gia:179000},{id:702,ten:'Hộp 500g',gia:329000}]},
 {id:8,slug:'dau-tay-say-deo',ten:'Dâu tây sấy dẻo',danhMuc:'trai-cay-say',bieuTuong:'🍓',moTa:'Chua ngọt hài hòa',noiBat:false,bienThe:[{id:801,ten:'Túi 150g',gia:85000},{id:802,ten:'Túi 300g',gia:159000}]},
 {id:9,slug:'hat-mac-ca-da-lat',ten:'Hạt mắc ca Đà Lạt',danhMuc:'hat-dinh-duong',bieuTuong:'🌰',moTa:'Bùi béo giòn thơm',noiBat:true,bienThe:[{id:901,ten:'Túi 250g',gia:169000},{id:902,ten:'Túi 500g',gia:315000}]},
 {id:10,slug:'hat-dieu-rang-moc',ten:'Hạt điều rang mộc',danhMuc:'hat-dinh-duong',bieuTuong:'🥜',moTa:'Vị bùi tự nhiên',noiBat:false,bienThe:[{id:1001,ten:'Hũ 250g',gia:139000},{id:1002,ten:'Hũ 500g',gia:259000}]}
]
export const laySanPhamTheoSlug = slug => danhSachSanPham.find(sanPham => sanPham.slug === slug)
export const layDanhMucTheoMa = ma => danhSachDanhMuc.find(danhMuc => danhMuc.ma === ma)
export function layBienTheTheoId(id) {
 for(const sanPham of danhSachSanPham) {
   const bienThe = sanPham.bienThe.find(item => item.id === Number(id))
   if(bienThe) return {sanPham,bienThe}
 }
 return null
}
