<script setup>
import { PackageSearch, LockKeyhole, ShieldCheck, Sparkles, AlertCircle, HelpCircle } from 'lucide-vue-next'
</script>

<template>
  <section class="page-intro">
    <div class="container">
      <span class="eyebrow">
        <Sparkles :size="13" />
        HỖ TRỢ ĐƠN MUA HÀNG
      </span>
      <h1>Tra cứu hành trình đơn hàng</h1>
      <p>Kiểm tra trạng thái đóng gói, vận chuyển và thông tin đơn hàng an toàn.</p>
    </div>
  </section>

  <div class="container section-space tracking-wrap">
    <section class="tracking-panel">
      <div class="tracking-icon">
        <PackageSearch :size="38" />
      </div>

      <h2>Tra cứu đơn hàng an toàn</h2>
      
      <p>
        Để bảo vệ quyền riêng tư theo tiêu chuẩn an toàn thông tin (D-02 & D-03), 
        hệ thống không cho phép tra cứu chỉ bằng một mã đơn hàng. Quý khách cần nhập kèm 
        mã xác minh người nhận (DVC) được in trực tiếp trên bưu kiện gửi tới bạn.
      </p>

      <div class="warning">
        <LockKeyhole :size="20" />
        <div>
          <strong>Chức năng đang phát triển</strong>
          <p>
            API kiểm tra quyền truy cập và liên kết nhà vận chuyển đang trong giai đoạn xây dựng. 
            Vui lòng không nhập thông tin thật.
          </p>
        </div>
      </div>

      <fieldset disabled class="lookup-form">
        <div>
          <label for="ma-don">Mã đơn hàng</label>
          <input
            id="ma-don"
            class="form-control"
            placeholder="Ví dụ: NDL-202611-8899"
          />
        </div>

        <div>
          <label for="ma-xac-minh">
            Mã xác minh người nhận (DVC)
            <small class="text-muted fw-normal ms-1">(Mã 6 ký tự trên nhãn kiện hàng)</small>
          </label>
          <input
            id="ma-xac-minh"
            class="form-control"
            placeholder="Ví dụ: 8A4F2C"
          />
        </div>

        <button type="button" class="btn btn-brand w-100">
          <PackageSearch :size="17" /> Tra cứu hành trình
        </button>
      </fieldset>

      <div class="tracking-note">
        <ShieldCheck :size="16" />
        <span>Cơ chế DVC ngăn ngừa việc đoán mã đơn và bảo vệ danh tính khách mua hàng COD.</span>
      </div>
    </section>
  </div>
</template>
