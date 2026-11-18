// NutriDaLat – giao diện bán hàng. Sản phẩm lấy từ Spring Boot: GET /api/products
let MENU = [];

const ICONS = [
  ["cà phê", "☕"],
  ["combo", "🎁"],
  ["matcha", "🍵"],
  ["chanh dây", "🟡"],
  ["bưởi", "🍋"],
  ["xoài", "🥭"],
  ["cam", "🍊"],
  ["thơm", "🍍"],
  ["ổi", "🍐"],
  ["mít", "🍈"],
  ["khoai", "🍠"],
  ["hồng", "🧡"],
  ["điều", "🥜"],
  ["macca", "🌰"],
];
const iconOf = (name) => {
  const s = String(name).toLowerCase();
  const hit = ICONS.find(([k]) => s.includes(k));
  return hit ? hit[1] : "🍃";
};
// Ảnh sản phẩm: tự đoán /image/<ten-khong-dau>.jpg từ tên sản phẩm
const slug = (s) =>
  String(s)
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .replace(/đ/g, "d")
    .replace(/Đ/g, "D")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
const imgOf = (name) => "/image/" + slug(String(name).split(" – ")[0]) + ".jpg";
const fromApi = (p) => ({
  id: p.id,
  n: String(p.name ?? ""),
  c: String(p.category ?? "Khác"),
  g: String(p.groupName ?? ""),
  p: Number(p.price) || 0,
  e: iconOf(p.name ?? ""),
  img: imgOf(p.name ?? ""),
  d: String(p.description ?? ""),
});
// Chống XSS: mọi chuỗi động đưa vào innerHTML đều phải qua esc()
const esc = (s) =>
  String(s ?? "").replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );

const $ = (s) => document.querySelector(s);
const fmt = (n) => n.toLocaleString("vi-VN") + "đ";
const store = {
  get(k, d) {
    try {
      const v = localStorage.getItem(k);
      return v ? JSON.parse(v) : d;
    } catch (e) {
      return d;
    }
  },
  set(k, v) {
    try {
      localStorage.setItem(k, JSON.stringify(v));
    } catch (e) {}
  },
};
let cart = store.get("cart", {}),
  favs = store.get("favs", []),
  cat = "Tất cả",
  favOnly = false,
  voucher = null;
const STATUS = {
  PENDING: "Chờ xác nhận",
  CONFIRMED: "Đã xác nhận",
  SHIPPING: "Đang giao",
  DELIVERED: "Đã giao",
  CANCELLED: "Đã hủy",
};
const VOUCHERS = {
  GIAM10: { label: "Giảm 10%", calc: (s) => Math.round(s * 0.1) },
  FREESHIP: { label: "Miễn phí giao hàng", ship: true },
};
const SHIP = 30000,
  FREE_FROM = 300000;

function toast(t) {
  const e = $("#toast");
  e.textContent = t;
  e.classList.add("on");
  clearTimeout(toast.h);
  toast.h = setTimeout(() => e.classList.remove("on"), 1800);
}
function save() {
  store.set("cart", cart);
  store.set("favs", favs);
}

// Menu
function buildCats() {
  const cats = ["Tất cả", ...new Set(MENU.map((m) => m.c))];
  $("#cats").innerHTML = cats
    .map(
      (c) =>
        `<button class="chip" data-c="${esc(c)}" aria-pressed="${c === cat}">${esc(c)}</button>`,
    )
    .join("");
}
$("#cats").onclick = (e) => {
  const b = e.target.closest("[data-c]");
  if (!b) return;
  cat = b.dataset.c;
  document
    .querySelectorAll("#cats .chip")
    .forEach((x) => x.setAttribute("aria-pressed", x === b));
  render();
};
$("#favOnly").onclick = (e) => {
  favOnly = !favOnly;
  e.target.setAttribute("aria-pressed", favOnly);
  render();
};
$("#q").oninput = render;
$("#sort").onchange = render;
function norm(s) {
  return s
    .normalize("NFD")
    .replace(/[̀-ͯ]/g, "")
    .replace(/đ/g, "d")
    .toLowerCase();
}
function render() {
  const q = norm($("#q").value.trim());
  let list = MENU.filter(
    (m) =>
      (cat === "Tất cả" || m.c === cat) &&
      (!favOnly || favs.includes(m.id)) &&
      (!q || norm(m.n + " " + m.d + " " + m.g).includes(q)),
  );
  const s = $("#sort").value;
  list.sort((a, b) =>
    s === "asc" ? a.p - b.p : s === "desc" ? b.p - a.p : a.id - b.id,
  );
  const base = (m) => m.n.split(" – ")[0];
  const gm = new Map();
  list.forEach((m) => {
    const k = base(m);
    if (!gm.has(k)) gm.set(k, []);
    gm.get(k).push(m);
  });
  $("#grid").innerHTML = gm.size
    ? [...gm.values()]
        .map((v, idx) => {
          const f = v[0],
            b = base(f);
          return `<article class="card" style="--i:${idx % 8}"><div class="pic" style="background:hsl(${30 + (f.id % 5) * 22} 35% 89%)"><button class="fav" data-f="${f.id}" aria-label="Yêu thích ${esc(b)}" aria-pressed="${favs.includes(f.id)}">${favs.includes(f.id) ? "♥" : "♡"}</button><img src="${esc(f.img)}" alt="${esc(b)}" loading="lazy" data-e="${f.e}"></div>
 <div class="body"><h3>${esc(b)}</h3><p>${esc(f.d)}</p><div class="meta">${esc(f.g)}</div>${v.length > 1 ? `<select class="vs" data-v="${f.id}" aria-label="Chọn loại">${v.map((x) => `<option value="${x.id}">${esc(x.n.slice(b.length + 3))}</option>`).join("")}</select>` : `<div class="meta">${esc(f.n.slice(b.length + 3))}</div>`}<div class="row"><span class="price" id="p${f.id}">${fmt(f.p)}</span><button class="btn" id="b${f.id}" data-a="${f.id}">Thêm vào giỏ</button></div></div></article>`;
        })
        .join("")
    : `<div class="empty">Không tìm thấy sản phẩm phù hợp. Thử từ khóa khác hoặc bỏ bộ lọc.</div>`;
  observeReveal();
}
// Ảnh lỗi/không có file -> hiện emoji thay thế
$("#grid").addEventListener(
  "error",
  (e) => {
    const i = e.target;
    if (i.tagName !== "IMG") return;
    const sp = document.createElement("span");
    sp.setAttribute("aria-hidden", "true");
    sp.textContent = i.dataset.e;
    i.replaceWith(sp);
  },
  true,
);
$("#grid").onclick = (e) => {
  const a = e.target.closest("[data-a]"),
    f = e.target.closest("[data-f]");
  if (a) {
    add(+a.dataset.a, 1);
    toast("✓ Đã thêm vào giỏ");
    flyToCart(a);
    a.classList.add("added");
    a.textContent = "✓ Đã thêm";
    setTimeout(() => {
      a.classList.remove("added");
      a.textContent = "Thêm vào giỏ";
    }, 1200);
  }
  if (f) {
    const id = +f.dataset.f;
    favs = favs.includes(id) ? favs.filter((x) => x !== id) : [...favs, id];
    save();
    render();
  }
};

$("#grid").onchange = (e) => {
  const x = e.target.closest(".vs");
  if (!x) return;
  const m = MENU.find((i) => i.id == x.value),
    f = x.dataset.v;
  const pe = $("#p" + f);
  pe.textContent = fmt(m.p);
  pe.classList.remove("tick");
  void pe.offsetWidth;
  pe.classList.add("tick");
  $("#b" + f).dataset.a = m.id;
};
// Cart
function add(id, d) {
  cart[id] = (cart[id] || 0) + d;
  if (cart[id] <= 0) delete cart[id];
  save();
  drawCart();
}
function totals() {
  const sub = Object.entries(cart).reduce(
    (s, [id, q]) => s + (MENU.find((m) => m.id == id)?.p || 0) * q,
    0,
  );
  let disc =
    voucher && VOUCHERS[voucher].calc ? VOUCHERS[voucher].calc(sub) : 0;
  const free = sub >= FREE_FROM || (voucher && VOUCHERS[voucher].ship);
  const ship = sub && !free ? SHIP : 0;
  return { sub, disc, ship, total: Math.max(0, sub - disc + ship) };
}
function drawCart() {
  const ids = Object.keys(cart),
    n = ids.reduce((s, i) => s + cart[i], 0);
  const cn = $("#cnt"),
    prev = +cn.dataset.n || 0;
  cn.textContent = n;
  cn.dataset.n = n;
  if (n > prev) {
    cn.classList.remove("bump");
    void cn.offsetWidth;
    cn.classList.add("bump");
  }
  $("#items").innerHTML = ids.length
    ? ids
        .map((i) => {
          const m = MENU.find((x) => x.id == i);
          if (!m) return "";
          return `<div class="item"><img class="th" src="${esc(m.img)}" alt="" data-e="${m.e}"><div><b>${esc(m.n)}</b><div class="meta">${fmt(m.p)}</div><div class="qty"><button data-d="-1" data-i="${i}" aria-label="Giảm">−</button><span>${cart[i]}</span><button data-d="1" data-i="${i}" aria-label="Tăng">+</button></div></div><b>${fmt(m.p * cart[i])}</b></div>`;
        })
        .join("")
    : `<div class="empty">Giỏ hàng trống. Chọn vài sản phẩm từ cửa hàng nhé.</div>`;
  const t = totals();
  $("#sum").innerHTML = ids.length
    ? `<div class="vc"><input id="vin" placeholder="Mã giảm giá" value="${esc(voucher || "")}" aria-label="Mã giảm giá"><button class="btn ghost" id="vbtn">Áp dụng</button></div><div class="msg ${voucher ? "ok" : ""}" id="vmsg">${voucher ? "Đã áp dụng: " + VOUCHERS[voucher].label : ""}</div>
 <div class="l"><span>Tạm tính</span><span>${fmt(t.sub)}</span></div>
 ${t.disc ? `<div class="l"><span>Giảm giá</span><span>−${fmt(t.disc)}</span></div>` : ""}
 <div class="l"><span>Phí giao hàng</span><span>${t.ship ? fmt(t.ship) : "Miễn phí"}</span></div>
 <div class="l t"><span>Tổng cộng</span><span>${fmt(t.total)}</span></div>
 <button class="btn sun" id="go" style="width:100%;margin-top:10px">Đặt hàng</button>`
    : "";
}
$("#items").onclick = (e) => {
  const b = e.target.closest("[data-i]");
  if (b) add(b.dataset.i, +b.dataset.d);
};
$("#sum").onclick = (e) => {
  if (e.target.id === "vbtn") {
    const c = $("#vin").value.trim().toUpperCase();
    if (!c) {
      voucher = null;
      drawCart();
      return;
    }
    if (VOUCHERS[c]) {
      voucher = c;
      drawCart();
    } else {
      $("#vmsg").className = "msg no";
      $("#vmsg").textContent = "Mã không hợp lệ. Thử GIAM10 hoặc FREESHIP.";
    }
  }
  if (e.target.id === "go") checkout();
};
function openCart(on) {
  $("#drawer").classList.toggle("on", on);
  $("#shade").classList.toggle("on", on);
}
$("#cartBtn").onclick = () => openCart(true);
$("#closeCart").onclick = () => openCart(false);
$("#shade").onclick = () => {
  openCart(false);
  closeM();
};

// Modal
function openM(h) {
  $("#mbox").innerHTML = h;
  $("#m").classList.add("on");
  $("#shade").classList.add("on");
}
function closeM() {
  $("#m").classList.remove("on");
  if (!$("#drawer").classList.contains("on"))
    $("#shade").classList.remove("on");
}
$("#m").onclick = (e) => {
  if (e.target.id === "m") closeM();
};
document.addEventListener("keydown", (e) => {
  if (e.key === "Escape") {
    closeM();
    openCart(false);
  }
});

// Lịch sử mã đơn (lưu trên trình duyệt này)
function saveHist(o, phone) {
  const h = store.get("orderHist", []).filter((x) => x.code !== o.code);
  h.unshift({
    code: o.code,
    phone,
    total: o.total,
    pm: o.paymentMethod,
    at: o.createdAt || new Date().toISOString(),
  });
  store.set("orderHist", h.slice(0, 30));
}

let qrTimer = null;
async function showQr(o, phone) {
  clearInterval(qrTimer);
  let cfg;
  try {
    cfg = await (await fetch("/api/payments/config")).json();
  } catch (e) {
    cfg = {};
  }
  const img = cfg.account
    ? "https://qr.sepay.vn/img?acc=" +
      encodeURIComponent(cfg.account) +
      "&bank=" +
      encodeURIComponent(cfg.bank || "MB") +
      "&amount=" +
      o.total +
      "&des=" +
      encodeURIComponent(o.code)
    : "";
  openM(`<h2>Quét mã để thanh toán</h2>
 <p class="meta">Mở app ngân hàng bất kỳ → quét QR. <b>Giữ nguyên số tiền và nội dung</b> để đơn được xác nhận tự động.</p>
 ${img ? `<img src="${img}" alt="Mã QR thanh toán" style="display:block;margin:10px auto;max-width:260px;width:100%">` : '<div class="err">Chưa cấu hình tài khoản nhận tiền.</div>'}
 <div class="ord">Ngân hàng: <b>${esc(cfg.bank || "MB")}</b> · STK: <b>${esc(cfg.account || "")}</b>${cfg.accountName ? " · " + esc(cfg.accountName) : ""}<br>Số tiền: <b>${fmt(o.total)}</b><br>Nội dung: <b>${esc(o.code)}</b></div>
 <p class="meta" id="qrSt">⏳ Đang chờ thanh toán… (mã đơn <b>${esc(o.code)}</b>)</p>
 <button class="btn" id="ok" style="width:100%">Đóng (đơn vẫn được giữ, tra cứu bằng mã đơn)</button>`);
  $("#ok").onclick = () => {
    clearInterval(qrTimer);
    closeM();
  };
  let n = 0;
  qrTimer = setInterval(async () => {
    if (++n > 300 || !$("#qrSt")) return clearInterval(qrTimer); // ~12 phút
    try {
      const r = await fetch(
        "/api/orders/track?code=" +
          encodeURIComponent(o.code) +
          "&phone=" +
          encodeURIComponent(phone),
      );
      const d = await r.json();
      if (d.paymentStatus === "PAID") {
        clearInterval(qrTimer);
        confetti();
        openM(`<div style="text-align:center">${OKMARK}
 <h2>Thanh toán thành công!</h2>
 <p>Đã nhận <b>${fmt(o.total)}</b> cho đơn <b>${esc(o.code)}</b>.</p>
 <p class="meta">NutriDaLat sẽ gọi xác nhận và giao đến ${esc(o.address)}.</p>
 <button class="btn" id="ok" style="width:100%">Tiếp tục đặt món</button></div>`);
        $("#ok").onclick = closeM;
      }
    } catch (e) {}
  }, 2500);
}

function checkout() {
  const t = totals(),
    u = store.get("user", {});
  openM(`<h2>Thông tin giao hàng</h2><form id="f" novalidate>
 <label for="nm">Họ và tên</label><input id="nm" value="${esc(u.nm || "")}" autocomplete="name">
 <label for="ph">Số điện thoại</label><input id="ph" inputmode="tel" value="${esc(u.ph || "")}" autocomplete="tel">
 <label for="ad">Địa chỉ giao hàng</label><input id="ad" value="${esc(u.ad || "")}" autocomplete="street-address">
 <label for="nt">Ghi chú (không bắt buộc)</label><textarea id="nt" rows="2" placeholder="Ví dụ: gói quà, gọi trước khi giao"></textarea>
 <label>Thanh toán</label>
 <label class="ord" style="display:block;cursor:pointer"><input type="radio" name="pm" value="COD" checked style="width:auto;display:inline-block;margin:0 8px 0 0;vertical-align:middle"> 💵 Thanh toán khi nhận hàng (COD)</label>
 <label class="ord" style="display:block;cursor:pointer;margin-top:6px"><input type="radio" name="pm" value="QR" style="width:auto;display:inline-block;margin:0 8px 0 0;vertical-align:middle"> 📱 Chuyển khoản mã QR</label>
 <div class="err" id="er"></div>
 <div class="row" style="margin-top:14px"><button type="button" class="btn ghost" id="back">Quay lại</button><button class="btn sun" type="submit">Xác nhận ${fmt(t.total)}</button></div></form>`);
  $("#back").onclick = closeM;
  $("#f").onsubmit = async (e) => {
    e.preventDefault();
    const nm = $("#nm").value.trim(),
      ph = $("#ph").value.trim(),
      ad = $("#ad").value.trim(),
      nt = $("#nt").value.trim();
    if (nm.length < 2) return ($("#er").textContent = "Vui lòng nhập họ tên.");
    if (!/^(0|\+84)\d{9}$/.test(ph.replace(/\s/g, "")))
      return ($("#er").textContent =
        "Số điện thoại cần 10 số, bắt đầu bằng 0.");
    if (ad.length < 8)
      return ($("#er").textContent =
        "Vui lòng nhập địa chỉ đầy đủ (số nhà, đường, phường).");
    store.set("user", { nm, ph, ad });
    const pm = document.querySelector('input[name="pm"]:checked').value;
    const btn = e.target.querySelector('[type="submit"]');
    btn.disabled = true;
    $("#er").textContent = "";
    try {
      const res = await fetch("/api/orders", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          name: nm,
          phone: ph.replace(/\s/g, ""),
          address: ad,
          note: nt,
          voucher,
          paymentMethod: pm,
          items: Object.entries(cart).map(([id, q]) => ({
            productId: +id,
            quantity: q,
          })),
        }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok)
        throw new Error(
          data.message || "Không đặt được hàng (" + res.status + ")",
        );
      saveHist(data, ph.replace(/\s/g, ""));
      cart = {};
      voucher = null;
      save();
      drawCart();
      openCart(false);
      if (data.paymentMethod === "QR")
        return showQr(data, ph.replace(/\s/g, ""));
      confetti();
      openM(
        `${OKMARK}<h2 style="text-align:center">Đặt hàng thành công 🎉</h2><p style="text-align:center">Mã đơn <b>${esc(data.code)}</b>. NutriDaLat sẽ gọi xác nhận đơn và giao đến ${esc(data.address)}.</p><p class="meta">Thanh toán: ${esc(data.paymentMethod)} · Tổng ${fmt(data.total)}</p><p class="meta">Hãy lưu mã đơn và số điện thoại để tra cứu về sau.</p><button class="btn" id="ok" style="width:100%">Tiếp tục đặt món</button>`,
      );
      $("#ok").onclick = closeM;
    } catch (err) {
      $("#er").textContent = err.message;
      btn.disabled = false;
    }
  };
}
$("#histBtn").onclick = () => {
  const hist = store.get("orderHist", []);
  openM(
    `<h2>Lịch sử đơn hàng</h2>${
      hist.length
        ? `<div id="hl" style="max-height:240px;overflow:auto">${hist
            .map(
              (h) =>
                `<button type="button" class="ord" data-c="${esc(h.code)}" data-p="${esc(h.phone)}" style="display:flex;justify-content:space-between;width:100%;text-align:left;cursor:pointer;margin-bottom:6px"><span><b>${esc(h.code)}</b> · ${esc(new Date(h.at).toLocaleString("vi-VN"))}</span><span>${fmt(h.total)}</span></button>`,
            )
            .join("")}</div>`
        : '<p class="meta">Bạn chưa có đơn nào trên thiết bị này.</p>'
    }<div class="err" id="le"></div><div id="lr"></div><button type="button" class="btn ghost" id="ok" style="width:100%;margin-top:14px">Đóng</button>`,
  );
  $("#ok").onclick = closeM;
  async function lookup(c, p) {
    $("#lr").innerHTML = "";
    $("#le").textContent = "";
    try {
      const res = await fetch(
        "/api/orders/track?code=" +
          encodeURIComponent(c) +
          "&phone=" +
          encodeURIComponent(p),
      );
      const o = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(o.message || "Không tra cứu được đơn.");
      const items = o.items
        .map((i) => esc(i.productName) + " ×" + i.quantity)
        .join(", ");
      const unpaid =
        o.paymentMethod === "QR" &&
        o.paymentStatus !== "PAID" &&
        o.status !== "CANCELLED";
      $("#lr").innerHTML =
        `<div class="ord" style="margin-top:12px"><b>${esc(o.code)}</b> · ${esc(new Date(o.createdAt).toLocaleString("vi-VN"))}<br>Trạng thái: <b>${esc(STATUS[o.status] || o.status)}</b><br>${items}<br>Giao đến: ${esc(o.address)}<br><b>${fmt(o.total)}</b> · ${esc(o.paymentMethod)}${o.paymentMethod === "QR" ? (o.paymentStatus === "PAID" ? " · ✅ Đã thanh toán" : " · ⏳ Chưa thanh toán") : ""}</div>${unpaid ? '<button type="button" class="btn sun" id="repay" style="width:100%;margin-top:8px">Hiện lại mã QR để thanh toán</button>' : ""}`;
      if (unpaid) $("#repay").onclick = () => showQr(o, p);
    } catch (err) {
      $("#le").textContent = err.message;
    }
  }
  if ($("#hl"))
    $("#hl").onclick = (e) => {
      const b = e.target.closest("[data-c]");
      if (b) lookup(b.dataset.c, b.dataset.p);
    };
};
$("#themeBtn").onclick = () => {
  const r = document.documentElement,
    dark = r.dataset.theme
      ? r.dataset.theme === "dark"
      : matchMedia("(prefers-color-scheme:dark)").matches;
  r.dataset.theme = dark ? "light" : "dark";
  store.set("theme", r.dataset.theme);
};
const th = store.get("theme", null);
if (th) document.documentElement.dataset.theme = th;

async function loadProducts() {
  $("#grid").innerHTML = '<div class="sk"></div>'.repeat(6);
  try {
    const res = await fetch("/api/products");
    if (!res.ok) throw new Error("HTTP " + res.status);
    const data = await res.json();
    if (!Array.isArray(data)) throw new Error("Dữ liệu không hợp lệ");
    MENU = data.map(fromApi);
  } catch (e) {
    $("#grid").innerHTML =
      '<div class="empty">Không tải được sản phẩm. Hãy kiểm tra backend đang chạy.<br><br><button class="btn ghost" id="retry">Thử lại</button></div>';
    $("#retry").onclick = loadProducts;
    return;
  }
  // bỏ khỏi giỏ/yêu thích những sản phẩm không còn trong database
  Object.keys(cart).forEach((id) => {
    if (!MENU.some((m) => m.id == id)) delete cart[id];
  });
  favs = favs.filter((id) => MENU.some((m) => m.id == id));
  save();
  buildCats();
  countUp($("#stP"), new Set(MENU.map((m) => m.n.split(" – ")[0])).size);
  countUp($("#stC"), new Set(MENU.map((m) => m.c)).size);
  if (!MENU.length) {
    $("#grid").innerHTML =
      '<div class="empty">Chưa có sản phẩm nào trong cơ sở dữ liệu.</div>';
  } else render();
  drawCart();
}
loadProducts();

/* ================= Hiệu ứng giao diện ================= */
const reduce = matchMedia("(prefers-reduced-motion: reduce)").matches;
const OKMARK =
  '<svg class="okmark" viewBox="0 0 80 80"><circle cx="40" cy="40" r="30"/><path d="M26 41l10 10 19-21"/></svg>';

// Hiện dần khi cuộn tới (thẻ sản phẩm + các khối .reveal)
const io = new IntersectionObserver(
  (es) =>
    es.forEach((e) => {
      if (e.isIntersecting) {
        e.target.classList.add("in");
        io.unobserve(e.target);
      }
    }),
  { threshold: 0.12, rootMargin: "0px 0px -40px 0px" },
);
function observeReveal() {
  document
    .querySelectorAll(".card:not(.in), .reveal:not(.in)")
    .forEach((el) => io.observe(el));
}
observeReveal();

// Đếm số tăng dần
function countUp(el, to) {
  if (!el) return;
  if (reduce || !to) return void (el.textContent = to);
  const t0 = performance.now(),
    dur = 1200;
  (function step(t) {
    const k = Math.min(1, (t - t0) / dur);
    el.textContent = Math.round(to * (1 - Math.pow(1 - k, 3)));
    if (k < 1) requestAnimationFrame(step);
  })(t0);
}

// Header đổi kiểu, thanh tiến trình, nút lên đầu trang
const topEl = $("#top"),
  toTop = $("#toTop");
let ticking = false;
function onScroll() {
  const y = scrollY,
    h = document.documentElement.scrollHeight - innerHeight;
  topEl.classList.toggle("scrolled", y > 40);
  toTop.classList.toggle("on", y > 600);
  ticking = false;
}
addEventListener(
  "scroll",
  () => {
    if (!ticking) {
      ticking = true;
      requestAnimationFrame(onScroll);
    }
  },
  { passive: true },
);
onScroll();
toTop.onclick = () => scrollTo({ top: 0, behavior: "smooth" });

// Logo nghiêng theo chuột
const tilt = $("#tilt");
if (tilt && !reduce && matchMedia("(hover:hover)").matches) {
  const hero = $("#hero");
  hero.addEventListener("mousemove", (e) => {
    const r = tilt.getBoundingClientRect(),
      x = (e.clientX - (r.left + r.width / 2)) / innerWidth,
      y = (e.clientY - (r.top + r.height / 2)) / innerHeight;
    tilt.style.setProperty("--ry", x * 16 + "deg");
    tilt.style.setProperty("--rx", -y * 16 + "deg");
  });
  hero.addEventListener("mouseleave", () => {
    tilt.style.setProperty("--ry", "0deg");
    tilt.style.setProperty("--rx", "0deg");
  });
}

// Hiệu ứng gợn sóng khi bấm nút
document.addEventListener("pointerdown", (e) => {
  const b = e.target.closest(".btn");
  if (!b || reduce) return;
  const r = b.getBoundingClientRect(),
    d = Math.max(r.width, r.height) / 2,
    s = document.createElement("span");
  s.className = "rip";
  s.style.cssText = `width:${d}px;height:${d}px;left:${e.clientX - r.left - d / 2}px;top:${e.clientY - r.top - d / 2}px`;
  b.appendChild(s);
  setTimeout(() => s.remove(), 650);
});

// Ảnh sản phẩm bay vào giỏ hàng
function flyToCart(btn) {
  if (reduce) return;
  const card = btn.closest(".card"),
    src = card && card.querySelector(".pic img, .pic span"),
    from = btn.getBoundingClientRect(),
    to = $("#cartBtn").getBoundingClientRect(),
    f = document.createElement(src && src.tagName === "IMG" ? "img" : "div");
  if (f.tagName === "IMG") f.src = src.src;
  else f.textContent = src ? src.textContent : "🍃";
  f.className = "fly";
  f.style.left = from.left + from.width / 2 - 27 + "px";
  f.style.top = from.top + "px";
  $("#fx").appendChild(f);
  requestAnimationFrame(() => {
    f.style.left = to.left + to.width / 2 - 27 + "px";
    f.style.top = to.top + to.height / 2 - 27 + "px";
    f.style.transform = "scale(0.25)";
    f.style.opacity = "0.4";
  });
  setTimeout(() => f.remove(), 850);
}

// Pháo giấy khi đặt hàng thành công
function confetti() {
  if (reduce) return;
  const cols = ["#b8763a", "#2f8f55", "#e0a062", "#8fcf95", "#c4432f", "#f3c58b"],
    fx = $("#fx");
  for (let i = 0; i < 70; i++) {
    const c = document.createElement("i");
    c.className = "conf";
    c.style.left = Math.random() * 100 + "vw";
    c.style.background = cols[i % cols.length];
    c.style.setProperty("--x", (Math.random() - 0.5) * 240 + "px");
    c.style.setProperty("--r", Math.random() * 900 - 450 + "deg");
    c.style.setProperty("--t", 1.8 + Math.random() * 1.4 + "s");
    c.style.animationDelay = Math.random() * 0.4 + "s";
    fx.appendChild(c);
    setTimeout(() => c.remove(), 3800);
  }
}

// Ảnh thumbnail trong giỏ lỗi -> emoji
$("#items").addEventListener(
  "error",
  (e) => {
    const i = e.target;
    if (i.tagName !== "IMG") return;
    const d = document.createElement("span");
    d.className = "th";
    d.textContent = i.dataset.e;
    i.replaceWith(d);
  },
  true,
);
