import { readFileSync } from 'node:fs'
import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

// Cho phép dùng ảnh minh họa AI (tạo bằng tools/product-images) ở cả bản build, không chỉ khi chạy dev.
// Ảnh AI luôn được đánh dấu laAnhAI để giao diện ghi chú "Ảnh minh họa AI".
// Đặt false để bản build chỉ nhận ảnh thật đã xác minh (photoType, rights, sourceUrl).
const choPhepAnhMinhHoaAI = true

const tenModule = 'virtual:thu-vien-anh-san-pham'
const moduleNoiBo = '\0' + tenModule

function thuVienAnhSanPham(hienAnhDemo) {
  const manifest = fileURLToPath(new URL('./public/products/manifest.json', import.meta.url))

  return {
    name: 'thu-vien-anh-san-pham',
    resolveId(id) {
      if (id === tenModule) return moduleNoiBo
    },
    load(id) {
      if (id !== moduleNoiBo) return
      this.addWatchFile(manifest)
      const { images } = JSON.parse(readFileSync(manifest, 'utf8'))
      const anhCongKhai = images
        .filter(anh => anh.dataStatus === 'existing' && anh.variant?.sku && anh.files?.webp
          && ((anh.verification?.photoType === 'actual-product'
            && anh.verification?.rights === 'approved'
            && /^https:\/\//i.test(anh.verification?.sourceUrl ?? ''))
            || (hienAnhDemo && anh.files.webp.startsWith('/products/')
              && typeof anh.generationMethod === 'string'
              && anh.generationMethod.length > 0)))
        .map(({ slug, name, type, variant, files, verification }) => ({
          slug, sku: variant.sku, loai: type,
          laAnhAI: !(verification?.photoType === 'actual-product' && verification?.rights === 'approved'),
          src: files.webp, srcNho: files.thumbnail, srcTachNen: files.cutout,
          ...(type === 'hero' ? { tenNgan: name } : {}),
        }))
      return 'export default ' + JSON.stringify(anhCongKhai)
    },
  }
}

export default defineConfig(({ command, mode }) => ({
  plugins: [vue(), thuVienAnhSanPham(choPhepAnhMinhHoaAI)],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id === moduleNoiBo) return 'thu-vien-anh-san-pham'
        },
      },
    },
  },
  server: {
    port: 1573,
    proxy: {
      '/api': {
        target: loadEnv(mode, process.cwd(), 'NUTRI_').NUTRI_API_TARGET || 'http://localhost:8085',
        changeOrigin: true,
      },
    },
  },
}))
