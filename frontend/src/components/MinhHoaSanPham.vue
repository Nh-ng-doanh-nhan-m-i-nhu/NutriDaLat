<script setup>
import { computed } from 'vue'
import { layDanhMucTheoMa } from '../data/duLieuMau.js'

const props = defineProps({
  sanPham: { type: Object, required: true },
  lon: { type: Boolean, default: false },
  kichThuoc: { type: String, default: 'card' } // 'thumb', 'card', 'large'
})

const danhMuc = computed(() => layDanhMucTheoMa(props.sanPham.danhMuc))

// Bảng màu chủ đạo cho từng nhóm đặc sản
const themeColors = computed(() => {
  switch (props.sanPham.danhMuc) {
    case 'tra-da-lat':
      return {
        bg: '#F0F6EE',
        accent: '#2D6A4F',
        border: '#CBE0C8',
        tag: 'Trà Cầu Đất',
        tagBg: '#E2EFE0',
        tagColor: '#1B4332'
      }
    case 'ca-phe-cau-dat':
      return {
        bg: '#F9F4EE',
        accent: '#8C532A',
        border: '#E8D4BE',
        tag: 'Arabica 1.650m',
        tagBg: '#EFE2D3',
        tagColor: '#583216'
      }
    case 'matcha':
      return {
        bg: '#F2F8ED',
        accent: '#407B37',
        border: '#D0E6C4',
        tag: 'Matcha Lâm Đồng',
        tagBg: '#E3F2D9',
        tagColor: '#26541F'
      }
    case 'trai-cay-say':
      return {
        bg: '#FBF2EE',
        accent: '#B85D3B',
        border: '#EED3C5',
        tag: 'Đặc sản xứ sương',
        tagBg: '#F6E1D7',
        tagColor: '#7C361D'
      }
    case 'hat-dinh-duong':
      return {
        bg: '#F9F5EA',
        accent: '#9A7836',
        border: '#E8DDBE',
        tag: 'Mắc ca Lâm Hà',
        tagBg: '#EDE4CC',
        tagColor: '#5C4318'
      }
    default:
      return {
        bg: '#F5F7F3',
        accent: '#244F38',
        border: '#DFE7DC',
        tag: 'Đặc sản Đà Lạt',
        tagBg: '#E5EFE2',
        tagColor: '#193B29'
      }
  }
})
</script>

<template>
  <div
    class="product-art-canvas"
    :class="[
      'art-' + (danhMuc?.mau || 'tra'),
      { 'is-large': lon, 'is-thumb': kichThuoc === 'thumb' }
    ]"
    role="img"
    :aria-label="'Hình ảnh đặc sản ' + sanPham.ten"
    :style="{ backgroundColor: themeColors.bg }"
  >
    <!-- Background Highland Mist & Pine Silhouette -->
    <svg class="art-bg-svg" viewBox="0 0 400 320" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <defs>
        <linearGradient :id="'grad-sky-' + sanPham.id" x1="0%" y1="0%" x2="0%" y2="100%">
          <stop offset="0%" stop-color="#ffffff" stop-opacity="0.8" />
          <stop offset="100%" :stop-color="themeColors.bg" stop-opacity="0.2" />
        </linearGradient>
        <radialGradient :id="'glow-' + sanPham.id" cx="50%" cy="40%" r="50%">
          <stop offset="0%" stop-color="#ffffff" stop-opacity="0.9" />
          <stop offset="100%" stop-color="#ffffff" stop-opacity="0" />
        </radialGradient>
      </defs>

      <!-- Soft Sun & Aura -->
      <circle cx="200" cy="110" r="105" :fill="'url(#glow-' + sanPham.id + ')'" opacity="0.8" />
      <circle cx="200" cy="110" r="75" fill="#FFFDF8" opacity="0.6" />

      <!-- Distant Pine Hills in LangBiang Mist -->
      <path d="M-20 230 C 80 180, 160 210, 260 170 C 320 145, 380 175, 430 160 L 430 330 L -20 330 Z" fill="#244F38" opacity="0.06" />
      <path d="M-30 260 C 90 220, 180 240, 280 210 C 350 190, 400 220, 440 210 L 440 330 L -30 330 Z" fill="#244F38" opacity="0.08" />

      <!-- Stylized Pine Tree Silhouettes -->
      <g opacity="0.12" fill="#193B29">
        <path d="M45 235 L40 245 L43 245 L38 255 L42 255 L35 268 L42 268 L42 278 L48 278 L48 268 L55 268 L48 255 L52 255 L47 245 L50 245 Z" />
        <path d="M355 215 L351 224 L353 224 L349 233 L353 233 L346 244 L352 244 L352 253 L357 253 L357 244 L363 244 L357 233 L360 233 L356 224 L359 224 Z" />
      </g>
    </svg>

    <!-- Main Botanical & Artisanal Packaging Illustration -->
    <div class="art-visual-wrapper">
      <!-- 1. Trà atisô Đà Lạt -->
      <svg v-if="sanPham.slug === 'tra-atiso-da-lat'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Packaging Box -->
        <rect x="55" y="45" width="130" height="150" rx="12" fill="#F4EFE6" stroke="#C2D6BF" stroke-width="2.5" />
        <rect x="65" y="55" width="110" height="130" rx="8" fill="#FFFFFF" stroke="#E1EBDD" stroke-width="1.5" />
        <!-- Top Green Seal Banner -->
        <path d="M65 55 H175 V88 C175 88, 120 95, 65 88 Z" fill="#244F38" />
        <text x="120" y="73" fill="#F8F5EC" font-size="9" font-weight="700" letter-spacing="2" text-anchor="middle">ATISÔ ĐÀ LẠT</text>
        <text x="120" y="82" fill="#D6C49A" font-size="6.5" font-weight="600" letter-spacing="1" text-anchor="middle">TRẠI MÁT · 1.500M</text>
        <!-- Artichoke Flower Graphic -->
        <g transform="translate(120, 130)">
          <!-- Petals Layer -->
          <ellipse cx="0" cy="8" rx="28" ry="18" fill="#75A66B" opacity="0.3" />
          <path d="M0 -30 C-18 -15, -24 10, 0 25 C24 10, 18 -15, 0 -30 Z" fill="#3D7A4A" />
          <path d="M-12 -22 C-26 -8, -25 12, -4 24" fill="none" stroke="#2D6038" stroke-width="2" />
          <path d="M12 -22 C26 -8, 25 12, 4 24" fill="none" stroke="#2D6038" stroke-width="2" />
          <path d="M0 -25 C-12 -10, -12 8, 0 18 C12 8, 12 -10, 0 -25 Z" fill="#589B66" />
          <path d="M0 -18 C-6 -8, -6 4, 0 12 C6 4, 6 -8, 0 -18 Z" fill="#A8D59D" />
          <circle cx="0" cy="27" r="4" fill="#A97A48" />
        </g>
        <!-- Tea Bag String & Tag -->
        <path d="M160 145 C185 140, 195 160, 185 185" fill="none" stroke="#A97A48" stroke-width="1.5" stroke-dasharray="3 2" />
        <rect x="175" y="175" width="22" height="26" rx="3" fill="#244F38" stroke="#D6C49A" stroke-width="1" />
        <text x="186" y="191" fill="#F8F5EC" font-size="8" font-weight="bold" text-anchor="middle">NDL</text>
      </svg>

      <!-- 2. Trà Ô Long cao nguyên -->
      <svg v-else-if="sanPham.slug === 'tra-oolong-cao-nguyen'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Vacuum Sealed Bag Silhouette -->
        <path d="M68 50 L172 50 L166 185 L74 185 Z" fill="#FAF7F2" stroke="#B8CCA6" stroke-width="2.5" />
        <!-- Top Heat Seal Crimps -->
        <rect x="64" y="44" width="112" height="12" rx="2" fill="#244F38" />
        <line x1="72" y1="50" x2="168" y2="50" stroke="#A97A48" stroke-width="1" stroke-dasharray="2 2" />
        <!-- Inner Label -->
        <rect x="80" y="70" width="80" height="96" rx="6" fill="#FFFFFF" stroke="#D3E2CA" stroke-width="1.5" />
        <circle cx="120" cy="100" r="18" fill="#F1F7EE" stroke="#3D7A4A" stroke-width="1.5" />
        <!-- Two Tea Leaves Illustration -->
        <path d="M112 105 C112 95, 120 90, 126 88 C124 96, 120 102, 112 105 Z" fill="#2D6038" />
        <path d="M120 106 C122 98, 128 94, 134 93 C131 100, 126 104, 120 106 Z" fill="#589B66" />
        <text x="120" y="130" fill="#193B29" font-size="9" font-weight="800" text-anchor="middle">Ô LONG</text>
        <text x="120" y="141" fill="#A97A48" font-size="6.5" font-weight="700" letter-spacing="1" text-anchor="middle">CẦU ĐẤT · VỤ XUÂN</text>
        <!-- Tea Drops -->
        <circle cx="120" cy="152" r="3" fill="#D6C49A" />
      </svg>

      <!-- 3. Cà phê Arabica Cầu Đất -->
      <svg v-else-if="sanPham.slug === 'ca-phe-arabica-cau-dat'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Coffee Bag with Gusset -->
        <path d="M65 48 L175 48 L170 190 L70 190 Z" fill="#F7F1E7" stroke="#C9A887" stroke-width="2.5" />
        <path d="M60 42 L180 42 L176 54 L64 54 Z" fill="#5A341A" />
        <!-- One-way Degassing Valve -->
        <circle cx="120" cy="74" r="7" fill="#E8D9C8" stroke="#8C532A" stroke-width="1.5" />
        <circle cx="120" cy="74" r="2.5" fill="#5A341A" />
        <!-- Premium Coffee Label -->
        <rect x="76" y="92" width="88" height="84" rx="6" fill="#FFFFFF" stroke="#E5D2BE" stroke-width="1.5" />
        <rect x="82" y="98" width="76" height="24" rx="3" fill="#8C532A" />
        <text x="120" y="113" fill="#FFFFFF" font-size="8" font-weight="800" letter-spacing="1.5" text-anchor="middle">ARABICA</text>
        <text x="120" y="135" fill="#5A341A" font-size="8" font-weight="700" text-anchor="middle">CẦU ĐẤT 1.650M</text>
        <text x="120" y="146" fill="#A97A48" font-size="6.5" font-weight="600" text-anchor="middle">Washed · Rang Mộc</text>
        <!-- Two Coffee Beans Branch -->
        <g transform="translate(120, 162)">
          <ellipse cx="-6" cy="0" rx="6" ry="8" fill="#6A3B1C" transform="rotate(-25)" />
          <path d="M-9 -5 Q -6 0, -3 5" fill="none" stroke="#F7F1E7" stroke-width="1" />
          <ellipse cx="6" cy="2" rx="6" ry="8" fill="#8C532A" transform="rotate(30)" />
          <path d="M3 -3 Q 6 2, 9 7" fill="none" stroke="#F7F1E7" stroke-width="1" />
        </g>
      </svg>

      <!-- 4. Cà phê rang mộc -->
      <svg v-else-if="sanPham.slug === 'ca-phe-rang-moc'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Roaster Craft Bag -->
        <rect x="66" y="48" width="108" height="142" rx="10" fill="#F4EFE6" stroke="#9C7A58" stroke-width="2.5" />
        <path d="M66 48 H174 V72 H66 Z" fill="#3D2516" />
        <circle cx="120" cy="60" r="4" fill="#D6A46E" />
        <!-- Vintage Stamp Seal -->
        <rect x="78" y="85" width="84" height="92" rx="4" fill="#FFFFFF" stroke="#D1BEA9" stroke-width="1.5" />
        <text x="120" y="104" fill="#3D2516" font-size="9" font-weight="800" letter-spacing="1" text-anchor="middle">RANG MỘC</text>
        <line x1="90" y1="110" x2="150" y2="110" stroke="#D6A46E" stroke-width="1" />
        <text x="120" y="122" fill="#6A462D" font-size="7" font-weight="600" text-anchor="middle">Không Tẩm Ướp 100%</text>
        <text x="120" y="132" fill="#8C532A" font-size="6.5" font-weight="600" text-anchor="middle">Robusta & Arabica</text>
        <!-- Flame & Bean Icon -->
        <circle cx="120" cy="154" r="14" fill="#FAF3EA" stroke="#A97A48" stroke-width="1.2" />
        <path d="M120 144 C116 148, 114 152, 117 158 C120 162, 125 158, 124 154 C123 151, 124 148, 120 144 Z" fill="#A97A48" />
      </svg>

      <!-- 5. Bột matcha nguyên chất -->
      <svg v-else-if="sanPham.slug === 'bot-matcha-nguyen-chat'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Frosted Dark Glass Jar with Cork Lid -->
        <rect x="70" y="70" width="100" height="115" rx="16" fill="#1C3822" stroke="#2B5935" stroke-width="2" />
        <rect x="76" y="52" width="88" height="20" rx="4" fill="#D4BA88" stroke="#8C6F3D" stroke-width="2" />
        <!-- Jar Reflections -->
        <path d="M78 80 L78 175" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round" opacity="0.25" />
        <path d="M85 85 L85 160" stroke="#FFFFFF" stroke-width="1.5" stroke-linecap="round" opacity="0.15" />
        <!-- Label on Jar -->
        <rect x="85" y="92" width="70" height="74" rx="4" fill="#FAFCF7" stroke="#C3DDB8" stroke-width="1.5" />
        <circle cx="120" cy="115" r="14" fill="#E8F4DF" stroke="#48873C" stroke-width="1.5" />
        <!-- Bamboo Chasen Whisk Icon -->
        <path d="M120 106 L120 114 M116 122 C116 117, 124 117, 124 122 M118 122 C118 119, 122 119, 122 122" stroke="#48873C" stroke-width="1.2" fill="none" />
        <text x="120" y="140" fill="#1C3822" font-size="8" font-weight="800" text-anchor="middle">MATCHA</text>
        <text x="120" y="151" fill="#48873C" font-size="6" font-weight="700" letter-spacing="1" text-anchor="middle">HỮU CƠ 1000 MESH</text>
      </svg>

      <!-- 6. Bột matcha latte -->
      <svg v-else-if="sanPham.slug === 'matcha-latte'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Pouch for Matcha Latte -->
        <path d="M70 48 L170 48 L165 186 L75 186 Z" fill="#F4F9EE" stroke="#A8CF95" stroke-width="2.5" />
        <rect x="66" y="42" width="108" height="14" rx="3" fill="#3D7A4A" />
        <!-- Label & Latte Cup -->
        <rect x="82" y="75" width="76" height="92" rx="6" fill="#FFFFFF" stroke="#CFE4C2" stroke-width="1.5" />
        <text x="120" y="98" fill="#1B4332" font-size="8.5" font-weight="800" text-anchor="middle">MATCHA LATTE</text>
        <text x="120" y="108" fill="#407B37" font-size="6" font-weight="600" text-anchor="middle">Vị Sữa Dừa Thanh Mát</text>
        <!-- Latte Art Cup -->
        <circle cx="120" cy="135" r="18" fill="#589B66" />
        <circle cx="120" cy="135" r="14" fill="#E8F5E1" />
        <!-- Leaf Latte Foam -->
        <path d="M120 125 C116 130, 116 140, 120 145 C124 140, 124 130, 120 125 Z" fill="#589B66" />
        <line x1="120" y1="126" x2="120" y2="144" stroke="#E8F5E1" stroke-width="1" />
      </svg>

      <!-- 7. Hồng treo gió Đà Lạt -->
      <svg v-else-if="sanPham.slug === 'hong-treo-gio'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Hanging Twines & Hoshigaki Persimmons -->
        <line x1="85" y1="15" x2="85" y2="70" stroke="#8C6239" stroke-width="1.8" />
        <line x1="155" y1="15" x2="155" y2="85" stroke="#8C6239" stroke-width="1.8" />

        <!-- Top Hanging Persimmon 1 -->
        <g transform="translate(85, 75)">
          <path d="M-6 -6 L0 -2 L6 -6 L3 -1 L8 2 L1 2 L0 6 L-1 2 L-8 2 L-3 -1 Z" fill="#3F6B38" />
          <path d="M0 0 C-18 6, -20 28, 0 38 C20 28, 18 6, 0 0 Z" fill="#D95C22" stroke="#B8420D" stroke-width="1.5" />
          <ellipse cx="-4" cy="15" rx="3" ry="8" fill="#F8A066" opacity="0.6" transform="rotate(-15)" />
          <circle cx="2" cy="30" r="2.5" fill="#FFE0B2" opacity="0.8" />
        </g>

        <!-- Top Hanging Persimmon 2 -->
        <g transform="translate(155, 90)">
          <path d="M-6 -6 L0 -2 L6 -6 L3 -1 L8 2 L1 2 L0 6 L-1 2 L-8 2 L-3 -1 Z" fill="#3F6B38" />
          <path d="M0 0 C-17 5, -19 26, 0 36 C19 26, 17 5, 0 0 Z" fill="#E66B27" stroke="#B8420D" stroke-width="1.5" />
          <ellipse cx="-3" cy="14" rx="3" ry="7" fill="#F8A066" opacity="0.6" transform="rotate(-15)" />
        </g>

        <!-- Premium Kraft Gift Box Tray below -->
        <rect x="52" y="130" width="136" height="65" rx="8" fill="#F4EADB" stroke="#C9A378" stroke-width="2.5" />
        <rect x="60" y="138" width="120" height="49" rx="5" fill="#FFFFFF" stroke="#E5CEB4" stroke-width="1.2" />
        <text x="120" y="157" fill="#8C3A16" font-size="9" font-weight="800" text-anchor="middle">HỒNG TREO GIÓ</text>
        <text x="120" y="170" fill="#A97A48" font-size="6.5" font-weight="700" letter-spacing="1" text-anchor="middle">HOSHIGAKI NHẬT BẢN · ĐÀ LẠT</text>
      </svg>

      <!-- 8. Dâu tây sấy dẻo -->
      <svg v-else-if="sanPham.slug === 'dau-tay-say-deo'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Stand-up Pouch with Clear Window -->
        <rect x="66" y="46" width="108" height="144" rx="12" fill="#FBF3EE" stroke="#E8AFA0" stroke-width="2.5" />
        <rect x="62" y="40" width="116" height="14" rx="3" fill="#B83A3A" />
        <circle cx="120" cy="47" r="2.5" fill="#FFFFFF" />
        <!-- Pouch Window with dried strawberries -->
        <rect x="78" y="70" width="84" height="65" rx="8" fill="#F7E6DF" stroke="#D98A77" stroke-width="1.5" />
        <!-- Strawberry Icons inside window -->
        <g transform="translate(100, 100)">
          <path d="M0 -12 C-10 -10, -12 6, 0 14 C12 6, 10 -10, 0 -12 Z" fill="#C92A2A" />
          <path d="M-4 -14 L0 -11 L4 -14 L2 -9 L-2 -9 Z" fill="#2F9E44" />
          <circle cx="-3" cy="-3" r="0.8" fill="#FFD43B" />
          <circle cx="3" cy="-1" r="0.8" fill="#FFD43B" />
          <circle cx="0" cy="5" r="0.8" fill="#FFD43B" />
        </g>
        <g transform="translate(136, 104) scale(0.85)">
          <path d="M0 -12 C-10 -10, -12 6, 0 14 C12 6, 10 -10, 0 -12 Z" fill="#E03131" />
          <path d="M-4 -14 L0 -11 L4 -14 L2 -9 L-2 -9 Z" fill="#2F9E44" />
        </g>
        <!-- Label Badge -->
        <rect x="80" y="145" width="80" height="34" rx="4" fill="#FFFFFF" stroke="#E8AFA0" stroke-width="1" />
        <text x="120" y="160" fill="#9C2727" font-size="8" font-weight="800" text-anchor="middle">DÂU TÂY SẤY DẺO</text>
        <text x="120" y="171" fill="#495057" font-size="6" font-weight="600" text-anchor="middle">Đà Lạt · Thủy Canh</text>
      </svg>

      <!-- 9. Hạt mắc ca Đà Lạt -->
      <svg v-else-if="sanPham.slug === 'hat-mac-ca-da-lat'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Kraft Box Container -->
        <rect x="64" y="52" width="112" height="140" rx="10" fill="#F7F2E8" stroke="#D4BE98" stroke-width="2.5" />
        <rect x="74" y="62" width="92" height="60" rx="6" fill="#FFFFFF" stroke="#E3D1B5" stroke-width="1.5" />
        <text x="120" y="84" fill="#5C4217" font-size="9" font-weight="800" text-anchor="middle">HẠT MẮC CA</text>
        <text x="120" y="96" fill="#8C6A2E" font-size="6.5" font-weight="700" letter-spacing="1" text-anchor="middle">LÂM HÀ · NỨT VỎ TỰ NHIÊN</text>
        <line x1="90" y1="104" x2="150" y2="104" stroke="#D4BE98" stroke-width="1" />

        <!-- Two Cracked Macadamia Nuts in Center Foreground -->
        <g transform="translate(100, 155)">
          <!-- Outer Shell (Brown Wood) -->
          <circle cx="0" cy="0" r="22" fill="#5C381E" stroke="#3D2411" stroke-width="1.8" />
          <!-- Inner Crack -->
          <path d="M-8 -18 Q 4 0, 16 12" stroke="#251408" stroke-width="2.5" fill="none" />
          <!-- Nut Meat (Cream) -->
          <circle cx="2" cy="0" r="14" fill="#FFF8E7" stroke="#EAD7AC" stroke-width="1.2" />
        </g>
        <g transform="translate(142, 148) scale(0.85)">
          <circle cx="0" cy="0" r="20" fill="#6A4225" stroke="#3D2411" stroke-width="1.8" />
          <circle cx="-1" cy="0" r="13" fill="#FFF4D8" stroke="#E0C99B" stroke-width="1.2" />
        </g>
        <!-- Opening Key Tool Icon -->
        <g transform="translate(150, 175) rotate(45)">
          <rect x="-2" y="-12" width="4" height="24" rx="2" fill="#ADB5BD" stroke="#495057" stroke-width="0.8" />
          <circle cx="0" cy="12" r="5" fill="#CED4DA" stroke="#495057" stroke-width="0.8" />
        </g>
      </svg>

      <!-- 10. Hạt điều rang mộc -->
      <svg v-else-if="sanPham.slug === 'hat-dieu-rang-moc'" viewBox="0 0 240 220" class="product-vector-svg">
        <!-- Clear Canister with Bronze Lid -->
        <rect x="70" y="68" width="100" height="120" rx="14" fill="#FFFFFF" stroke="#D9C7AE" stroke-width="2.5" />
        <rect x="74" y="50" width="92" height="20" rx="4" fill="#A87948" stroke="#684725" stroke-width="1.8" />
        <!-- Label Band -->
        <rect x="70" y="100" width="100" height="52" fill="#FBF7EE" stroke="#E5D6C1" stroke-width="1" />
        <text x="120" y="122" fill="#4A3419" font-size="8.5" font-weight="800" text-anchor="middle">HẠT ĐIỀU RANG MỘC</text>
        <text x="120" y="133" fill="#8C6637" font-size="6.5" font-weight="600" text-anchor="middle">Rang Củi Vỏ Lụa W240</text>
        <!-- Cashew Nut Graphic -->
        <g transform="translate(120, 84)">
          <path d="M-8 -6 C-12 -2, -12 8, -4 12 C4 16, 12 12, 12 4 C12 -4, 4 -2, 0 2 C-4 6, -6 0, -8 -6 Z" fill="#DDBB8A" stroke="#8C6637" stroke-width="1.2" />
        </g>
        <g transform="translate(120, 168) scale(0.9)">
          <path d="M-8 -6 C-12 -2, -12 8, -4 12 C4 16, 12 12, 12 4 C12 -4, 4 -2, 0 2 C-4 6, -6 0, -8 -6 Z" fill="#C99E6B" stroke="#7A562B" stroke-width="1.2" />
        </g>
      </svg>

      <!-- Fallback Default Category Illustration -->
      <svg v-else viewBox="0 0 240 220" class="product-vector-svg">
        <rect x="65" y="50" width="110" height="140" rx="12" fill="#FFFFFF" stroke="#CCDBC6" stroke-width="2" />
        <circle cx="120" cy="110" r="28" fill="#F0F7EE" stroke="#244F38" stroke-width="1.5" />
        <text x="120" y="116" font-size="28" text-anchor="middle" fill="#244F38">🌿</text>
        <text x="120" y="160" fill="#244F38" font-size="8.5" font-weight="800" text-anchor="middle">ĐẶC SẢN ĐÀ LẠT</text>
      </svg>
    </div>

    <!-- Floating Origin & Highlands Seal -->
    <div v-if="kichThuoc !== 'thumb'" class="art-origin-seal" :style="{ backgroundColor: themeColors.tagBg, color: themeColors.tagColor }">
      <span class="seal-icon">✦</span>
      <span class="seal-text">{{ sanPham.doCao || themeColors.tag }}</span>
    </div>

    <!-- Highland Watermark -->
    <div v-if="lon" class="art-highland-watermark">
      <span>NUTRIDALAT · CAO NGUYÊN LÂM VIÊN</span>
    </div>
  </div>
</template>

<style scoped>
.product-art-canvas {
  position: relative;
  width: 100%;
  aspect-ratio: 4 / 3.4;
  border-radius: 14px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  isolation: isolate;
  transition: transform 0.35s cubic-bezier(0.16, 1, 0.3, 1), box-shadow 0.35s ease;
}

.product-art-canvas.is-large {
  aspect-ratio: 16 / 11;
  min-height: 380px;
  border-radius: 20px;
}

.product-art-canvas.is-thumb {
  width: 90px;
  height: 90px;
  aspect-ratio: 1;
  border-radius: 10px;
}

.art-bg-svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  pointer-events: none;
  z-index: 1;
}

.art-visual-wrapper {
  position: relative;
  z-index: 2;
  width: 78%;
  height: 78%;
  display: flex;
  align-items: center;
  justify-content: center;
  filter: drop-shadow(0 14px 22px rgba(25, 59, 41, 0.12));
  transition: transform 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}

.product-art-canvas:hover .art-visual-wrapper {
  transform: translateY(-4px) scale(1.02);
}

.product-vector-svg {
  width: 100%;
  height: 100%;
  display: block;
}

.art-origin-seal {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 3;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border-radius: 30px;
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.02em;
  backdrop-filter: blur(8px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
}

.seal-icon {
  font-size: 8px;
  color: #A97A48;
}

.art-highland-watermark {
  position: absolute;
  bottom: 12px;
  left: 16px;
  z-index: 3;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 0.22em;
  color: rgba(36, 79, 56, 0.45);
}

@media (max-width: 640px) {
  .product-art-canvas.is-large {
    min-height: 290px;
  }
}
</style>
