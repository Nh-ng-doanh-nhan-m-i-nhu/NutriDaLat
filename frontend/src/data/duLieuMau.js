// DỮ LIỆU MINH HỌA NUTRIDALAT (Theo SRS V2.1 REV2 - Đồ án tốt nghiệp NutriDaLat)
// Dữ liệu phục vụ kiểm thử giao diện khách hàng, chưa kết nối API Backend thật.

export const danhSachDanhMuc = [
  {
    ma: 'tra-da-lat',
    ten: 'Trà Đà Lạt',
    bieuTuong: 'leaf',
    mau: 'tra',
    tieuDePhu: 'Hương thơm cao nguyên 1.500m',
    moTa: 'Trà Atisô thanh nhiệt, trà Ô Long Tứ Quý búp non và trà ướp hoa sen tự nhiên từ vùng chè cổ Cầu Đất.',
    dacDiem: ['Thu hái thủ công 1 tôm 2 lá', 'Sấy lạnh giữ trọn hương vị', 'Vị ngọt thanh hậu sâu']
  },
  {
    ma: 'ca-phe-cau-dat',
    ten: 'Cà phê Cầu Đất',
    bieuTuong: 'coffee',
    mau: 'caphe',
    tieuDePhu: 'Thủ phủ Arabica trứ danh',
    moTa: 'Hạt cà phê Arabica và Robusta tuyển chọn từ độ cao 1.650m tại Cầu Đất, rang mộc thủ công đậm đà nguyên bản.',
    dacDiem: ['Độ cao 1.650m lý tưởng', 'Rang mộc không tẩm ướp', 'Nốt hương trái cây chín']
  },
  {
    ma: 'matcha',
    ten: 'Matcha',
    bieuTuong: 'sparkles',
    mau: 'matcha',
    tieuDePhu: 'Búp trà xanh tinh khiết',
    moTa: 'Bột trà xanh Matcha hữu cơ mịn 1000 mesh, che phủ bóng râm truyền thống, sắc ngọc bích umami ngọt lành.',
    dacDiem: ['Che mát 21 ngày trước hái', 'Xay cối đá granite mịn', 'Giàu chất chống oxy hóa EGCG']
  },
  {
    ma: 'trai-cay-say',
    ten: 'Trái cây sấy & mứt',
    bieuTuong: 'sun',
    mau: 'traicay',
    tieuDePhu: 'Vị ngọt tự nhiên xứ lạnh',
    moTa: 'Hồng treo gió Hoshigaki Nhật Bản, dâu tây sấy thăng hoa và mứt dâu tằm dẻo thơm, không phẩm màu nhân tạo.',
    dacDiem: ['Công nghệ treo gió tự nhiên', 'Không thêm đường hóa học', 'Lưu giữ trọn vẹn vitamin']
  },
  {
    ma: 'hat-dinh-duong',
    ten: 'Hạt dinh dưỡng',
    bieuTuong: 'nut',
    mau: 'hat',
    tieuDePhu: 'Nguồn năng lượng lành mạnh',
    moTa: 'Hạt mắc ca Lâm Hà nứt vỏ tự nhiên, hạt điều rang củi giòn thơm bùi béo, giàu khoáng chất cho sức khỏe gia đình.',
    dacDiem: ['Thu hoạch đúng độ chín', 'Nứt vỏ tự nhiên dễ bóc', 'Rang củi truyền thống']
  }
]

export const danhSachSanPham = [
  {
    id: 1,
    slug: 'tra-atiso-da-lat',
    ten: 'Trà atisô Đà Lạt',
    danhMuc: 'tra-da-lat',
    bieuTuong: 'leaf',
    moTa: 'Trà atisô túi lọc thanh nhẹ từ hoa và rễ atisô tươi trồng tại Trại Mát, giúp mát gan, dễ ngủ và thanh lọc cơ thể mỗi ngày.',
    noiBat: true,
    huyHieu: 'OCOP 4 Sao',
    xuatXu: 'Trại Mát, Đà Lạt, Lâm Đồng',
    doCao: '1.520m',
    quyTrinh: 'Sấy nhiệt khép kín theo tiêu chuẩn VietGAP',
    huongVi: 'Hương thảo mộc dịu nhẹ, vị ngọt hậu thanh mát đặc trưng',
    thanhPhan: '80% Hoa atisô tươi, 15% Rễ atisô, 5% Cam thảo tự nhiên',
    hanSuDung: '24 tháng kể từ ngày sản xuất',
    huongDan: 'Hãm 1 túi lọc trong 150ml nước sôi 90°C trong 3-5 phút. Có thể thêm mật ong hoặc đá tùy thích.',
    danhGia: 4.9,
    soDanhGia: 128,
    bienThe: [
      { id: 101, ten: 'Hộp 20 túi lọc (40g)', quyCach: 'Hộp giấy kraft mộc', gia: 89000 },
      { id: 102, ten: 'Hộp 40 túi lọc (80g)', quyCach: 'Hộp quà thiếc sang trọng', gia: 159000 }
    ]
  },
  {
    id: 2,
    slug: 'tra-oolong-cao-nguyen',
    ten: 'Trà Ô Long cao nguyên',
    danhMuc: 'tra-da-lat',
    bieuTuong: 'tea',
    moTa: 'Những búp trà Ô Long Tứ Quý thượng hạng hái sớm trên đỉnh đồi Cầu Đất, lên men bán phần tạo nên sắc nước vàng óng và hương hoa cỏ vấn vương.',
    noiBat: false,
    huyHieu: 'Tuyển chọn vụ xuân',
    xuatXu: 'Cầu Đất, Đà Lạt, Lâm Đồng',
    doCao: '1.600m',
    quyTrinh: 'Lên men bán phần 30%, sao thủ công',
    huongVi: 'Hương hoa mộc lan thanh thoát, tiền chát nhẹ, hậu vị béo ngậy ngọt sâu',
    thanhPhan: '100% Búp trà Ô Long thuần chủng',
    hanSuDung: '18 tháng kể từ ngày sản xuất',
    huongDan: 'Dùng 5g trà cho ấm 200ml, tráng trà nhanh, hãm ở nhiệt độ 85-90°C trong 45 giây. Hãm được 5-6 tuần nước.',
    danhGia: 4.8,
    soDanhGia: 86,
    bienThe: [
      { id: 201, ten: 'Gói hút chân không 100g', quyCach: 'Túi nhôm bảo quản kín khí', gia: 119000 },
      { id: 202, ten: 'Hũ thiếc cao cấp 250g', quyCach: 'Hũ thiếc nắp đậy kép mạ vàng', gia: 249000 }
    ]
  },
  {
    id: 3,
    slug: 'ca-phe-arabica-cau-dat',
    ten: 'Cà phê Arabica Cầu Đất',
    danhMuc: 'ca-phe-cau-dat',
    bieuTuong: 'coffee',
    moTa: 'Được mệnh danh là nữ hoàng cà phê xứ sương mù, Arabica Typica & Bourbon Cầu Đất mang nốt hương cam chanh thanh nhã cùng hậu vị chocolate đắng nhẹ quyến rũ.',
    noiBat: true,
    huyHieu: 'Bán chạy nhất',
    xuatXu: 'Xã Xuân Trường, Cầu Đất, Đà Lạt',
    doCao: '1.650m',
    quyTrinh: 'Chế biến ướt (Washed), rang mộc Medium Roast',
    huongVi: 'Chua thanh quả mọng, hương hoa nhài thoảng và hậu vị caramel ngọt ngào',
    thanhPhan: '100% Hạt Arabica Cầu Đất sàng 18',
    hanSuDung: '12 tháng kể từ ngày rang',
    huongDan: 'Phù hợp pha phin truyền thống, Pour-over V60, Cold Brew hoặc máy pha Espresso.',
    danhGia: 4.95,
    soDanhGia: 215,
    bienThe: [
      { id: 301, ten: 'Túi van 1 chiều 250g (Nguyên hạt)', quyCach: 'Túi giấy kraft có khóa zip & van khí Degassing', gia: 145000 },
      { id: 302, ten: 'Túi van 1 chiều 500g (Nguyên hạt)', quyCach: 'Túi lớn tiết kiệm cho người sành cà phê', gia: 275000 }
    ]
  },
  {
    id: 4,
    slug: 'ca-phe-rang-moc',
    ten: 'Cà phê rang mộc',
    danhMuc: 'ca-phe-cau-dat',
    bieuTuong: 'flame',
    moTa: 'Sự hòa quyện cân bằng tuyệt hảo giữa vị đượm đà của Robusta cao nguyên và hương thơm thanh tao của Arabica, rang mộc 100% không bơ không phụ gia.',
    noiBat: false,
    huyHieu: 'Thuần mộc 100%',
    xuatXu: 'Lâm Đồng, Việt Nam',
    doCao: '1.200m - 1.500m',
    quyTrinh: 'Rang Medium-Dark thủ công từng mẻ nhỏ (Micro-batch)',
    huongVi: 'Đậm đà êm dịu, không gắt họng, béo bùi hạt dẻ và khói gỗ sồi',
    thanhPhan: '70% Robusta Honey, 30% Arabica Cầu Đất',
    hanSuDung: '12 tháng kể từ ngày rang',
    huongDan: 'Xay mịn vừa phải, dùng 20-25g bột cho 1 phin cà phê thơm nức buổi sáng.',
    danhGia: 4.85,
    soDanhGia: 94,
    bienThe: [
      { id: 401, ten: 'Gói bột xay sẵn 250g', quyCach: 'Độ mịn chuẩn cho pha phin', gia: 99000 },
      { id: 402, ten: 'Gói bột xay sẵn 500g', quyCach: 'Tiết kiệm đóng túi zip tiện lợi', gia: 185000 }
    ]
  },
  {
    id: 5,
    slug: 'bot-matcha-nguyen-chat',
    ten: 'Bột matcha nguyên chất',
    danhMuc: 'matcha',
    bieuTuong: 'sparkles',
    moTa: 'Bột trà xanh Matcha nguyên chất sản xuất từ lá trà Tencha che nắng 21 ngày trên đồi chè hữu cơ Đà Lạt, xay mịn bằng cối đá giữ trọn vẹn diệp lục và dưỡng chất.',
    noiBat: true,
    huyHieu: 'Hữu cơ Organic',
    xuatXu: 'Bảo Lộc - Lạc Dương, Lâm Đồng',
    doCao: '1.200m',
    quyTrinh: 'Thu hoạch xuân, che lưới đen 21 ngày, hấp chín khử men, xay cối đá',
    huongVi: 'Màu ngọc bích rực rỡ, vị umami ngầy ngậy, không đắng chát, hậu ngọt thơm mát',
    thanhPhan: '100% Bột lá trà xanh Tencha hữu cơ',
    hanSuDung: '12 tháng kể từ ngày sản xuất (bảo quản ngăn mát)',
    huongDan: 'Dùng 2-3g bột khuấy đều cùng 60ml nước ấm 75°C bằng chổi chasen hoặc máy đánh bọt.',
    danhGia: 4.9,
    soDanhGia: 142,
    bienThe: [
      { id: 501, ten: 'Hũ thủy tinh 50g', quyCach: 'Hũ thủy tinh tối màu nắp kín', gia: 129000 },
      { id: 502, ten: 'Hũ thủy tinh 100g', quyCach: 'Dung tích nhân đôi, tiết kiệm hơn', gia: 235000 }
    ]
  },
  {
    id: 6,
    slug: 'matcha-latte',
    ten: 'Bột matcha latte',
    danhMuc: 'matcha',
    bieuTuong: 'cup',
    moTa: 'Công thức hòa quyện sẵn giữa matcha thơm ngát và sữa dừa béo bùi, tiện lợi pha nhanh cho bữa trà chiều thư thái tại văn phòng hay ở nhà.',
    noiBat: false,
    huyHieu: 'Pha nhanh 30s',
    xuatXu: 'Lâm Đồng, Việt Nam',
    doCao: '1.200m',
    quyTrinh: 'Phối trộn công thức độc quyền với bột sữa thực vật',
    huongVi: 'Ngọt béo dịu dàng, hương trà thơm mát dễ chịu, không gắt cổ',
    thanhPhan: 'Matcha Lâm Đồng 35%, bột sữa thực vật béo ngậy, đường mía phèn',
    hanSuDung: '18 tháng kể từ ngày sản xuất',
    huongDan: 'Khuấy đều 2 muỗng (20g) với 120ml nước nóng hoặc thêm đá để thưởng thức Matcha Latte mát lạnh.',
    danhGia: 4.75,
    soDanhGia: 67,
    bienThe: [
      { id: 601, ten: 'Túi zip tiện lợi 200g', quyCach: 'Túi zip khóa miệng chống ẩm', gia: 159000 }
    ]
  },
  {
    id: 7,
    slug: 'hong-treo-gio',
    ten: 'Hồng treo gió Đà Lạt',
    danhMuc: 'trai-cay-say',
    bieuTuong: 'sun',
    moTa: 'Từng quả hồng trứng lốc tuyển chọn được gọt vỏ và treo hong gió tự nhiên suốt 30 ngày trong nhà kính trên triền đồi, đượm mật dẻo quánh, ngọt lịm tan nơi đầu lưỡi.',
    noiBat: true,
    huyHieu: 'Đặc sản mùa thu',
    xuatXu: 'Xã Đạ Sar, Lạc Dương, Lâm Đồng',
    doCao: '1.500m',
    quyTrinh: 'Công nghệ Hoshigaki Nhật Bản, massage thủ công định hình',
    huongVi: 'Vỏ ngoài se dẻo, bên trong ứa mật vàng óng, vị ngọt thanh tao không khé cổ',
    thanhPhan: '100% Trái hồng trứng lốc Đà Lạt chín cây',
    hanSuDung: '6 tháng ở nhiệt độ mát (0-5°C)',
    huongDan: 'Dùng trực tiếp cùng một tách trà nóng atisô hoặc trà ô long Cầu Đất để cảm nhận trọn vẹn vị ngon.',
    danhGia: 4.98,
    soDanhGia: 310,
    bienThe: [
      { id: 701, ten: 'Hộp hút chân không 250g', quyCach: 'Hộp quà kraft ép nhiệt sang trọng', gia: 179000 },
      { id: 702, ten: 'Hộp hút chân không 500g', quyCach: 'Hộp lớn kèm túi xách biếu tặng', gia: 329000 }
    ]
  },
  {
    id: 8,
    slug: 'dau-tay-say-deo',
    ten: 'Dâu tây sấy dẻo',
    danhMuc: 'trai-cay-say',
    bieuTuong: 'heart',
    moTa: 'Những trái dâu tây giống New Zealand tươi mọng trồng thủy canh tại Đà Lạt được sấy nhiệt độ thấp, giữ nguyên màu đỏ thắm và vị chua ngọt hài hòa tự nhiên.',
    noiBat: false,
    huyHieu: 'Dâu tây thủy canh',
    xuatXu: 'Phường 7, Đà Lạt, Lâm Đồng',
    doCao: '1.500m',
    quyTrinh: 'Sấy dẻo nhiệt độ thấp (Dehydration technology)',
    huongVi: 'Chua thanh tươi tắn, ngọt dịu tự nhiên, dẻo dai ăn hoài không ngấy',
    thanhPhan: '95% Dâu tây tươi Đà Lạt, 5% Đường mía tự nhiên',
    hanSuDung: '9 tháng kể từ ngày sản xuất',
    huongDan: 'Món ăn vặt dinh dưỡng lành mạnh, ăn cùng sữa chua, ngũ cốc Granola buổi sáng.',
    danhGia: 4.8,
    soDanhGia: 78,
    bienThe: [
      { id: 801, ten: 'Túi zipper 150g', quyCach: 'Túi màng nhôm bảo quản độ dẻo', gia: 85000 },
      { id: 802, ten: 'Túi zipper 300g', quyCach: 'Hũ lớn tiện lợi mang theo dã ngoại', gia: 159000 }
    ]
  },
  {
    id: 9,
    slug: 'hat-mac-ca-da-lat',
    ten: 'Hạt mắc ca Đà Lạt',
    danhMuc: 'hat-dinh-duong',
    bieuTuong: 'nut',
    moTa: 'Mắc ca Lâm Hà nứt vỏ tự nhiên, nhân dày tròn căng mọng, vị bùi béo tự nhiên như bơ sữa, giàu Omega-3, vitamin E tốt cho tim mạch và mẹ bầu.',
    noiBat: true,
    huyHieu: 'Nứt vỏ tự nhiên',
    xuatXu: 'Lâm Hà - Di Linh, Lâm Đồng',
    doCao: '1.000m - 1.200m',
    quyTrinh: 'Sấy chín chậm 72 giờ, nứt vỏ cơ học không dùng hóa chất',
    huongVi: 'Vị béo ngậy ngọt nhẹ tự nhiên, giòn tan thơm lừng nức mũi',
    thanhPhan: '100% Hạt mắc ca nguyên vỏ nứt tự nhiên kèm dụng cụ tách vỏ',
    hanSuDung: '12 tháng kể từ ngày đóng gói',
    huongDan: 'Dùng chốt khui kèm theo để tách nhẹ vỏ gỗ. Ăn trực tiếp 10-12 hạt mỗi ngày.',
    danhGia: 4.92,
    soDanhGia: 188,
    bienThe: [
      { id: 901, ten: 'Túi zip kraft 250g', quyCach: 'Túi kraft thân thiện môi trường kèm khóa mở', gia: 169000 },
      { id: 902, ten: 'Hộp tròn sang trọng 500g', quyCach: 'Hộp thiếc cao cấp biếu tặng người thân', gia: 315000 }
    ]
  },
  {
    id: 10,
    slug: 'hat-dieu-rang-moc',
    ten: 'Hạt điều rang mộc',
    danhMuc: 'hat-dinh-duong',
    bieuTuong: 'shield',
    moTa: 'Hạt điều cùi dày cỡ lớn W240 rang mộc nguyên vị không thêm muối, giòn rụm béo ngậy, món quà sức khỏe tinh tế cho người ăn kiêng và tiểu đường.',
    noiBat: false,
    huyHieu: 'Thuần chay 100%',
    xuatXu: 'Bình Phước - Lâm Đồng',
    doCao: '800m - 1.000m',
    quyTrinh: 'Rang củi truyền thống giữ trọn lớp vỏ lụa',
    huongVi: 'Vị bùi béo nguyên bản, giòn xốp tự nhiên, hậu vị thanh tao',
    thanhPhan: '100% Hạt điều tuyển chọn loại 1',
    hanSuDung: '12 tháng kể từ ngày sản xuất',
    huongDan: 'Dùng trực tiếp như món ăn nhẹ xế chiều hoặc làm nguyên liệu làm sữa hạt tại nhà.',
    danhGia: 4.85,
    soDanhGia: 95,
    bienThe: [
      { id: 1001, ten: 'Hũ nắp nhôm 250g', quyCach: 'Hũ PET nắp nhôm chống ẩm tốt', gia: 139000 },
      { id: 1002, ten: 'Hũ nắp nhôm 500g', quyCach: 'Hũ đôi tiết kiệm cho cả gia đình', gia: 259000 }
    ]
  }
]

export const laySanPhamTheoSlug = slug => danhSachSanPham.find(sanPham => sanPham.slug === slug)
export const layDanhMucTheoMa = ma => danhSachDanhMuc.find(danhMuc => danhMuc.ma === ma)
export function layBienTheTheoId(id) {
  for (const sanPham of danhSachSanPham) {
    const bienThe = sanPham.bienThe.find(item => item.id === Number(id))
    if (bienThe) return { sanPham, bienThe }
  }
  return null
}
