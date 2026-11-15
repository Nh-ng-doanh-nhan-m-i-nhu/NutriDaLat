export function dinhDangTien(gia) {
 return new Intl.NumberFormat('vi-VN',{style:'currency',currency:'VND',maximumFractionDigits:0}).format(gia)
}
export function boDauTiengViet(chuoi='') {
 return String(chuoi).normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/đ/g,'d').replace(/Đ/g,'D').toLowerCase().trim()
}
