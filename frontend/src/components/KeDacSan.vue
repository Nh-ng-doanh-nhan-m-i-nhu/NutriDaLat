<script setup>
import { computed, nextTick, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { ArrowRight } from 'lucide-vue-next'

const props = defineProps({ danhMuc: { type: Array, required: true } })
const slugDangChon = ref('')
const nutDanhMuc = ref(null)
const cacMucTrungBay = computed(() => props.danhMuc)
const viTriDangChon = computed(() => Math.max(0,
  cacMucTrungBay.value.findIndex(muc => muc.slug === slugDangChon.value),
))
const mucDangChon = computed(() => cacMucTrungBay.value[viTriDangChon.value])

async function chonBangPhim(suKien, viTriNut) {
  const cuoi = cacMucTrungBay.value.length - 1
  const dich = {
    ArrowLeft: viTriNut > 0 ? viTriNut - 1 : cuoi,
    ArrowRight: viTriNut < cuoi ? viTriNut + 1 : 0,
    Home: 0,
    End: cuoi,
  }[suKien.key]
  if (dich === undefined) return
  suKien.preventDefault()
  slugDangChon.value = cacMucTrungBay.value[dich].slug
  await nextTick()
  nutDanhMuc.value?.querySelectorAll('button')[dich]?.focus()
}
</script>

<template>
  <section v-if="mucDangChon" class="ke-dac-san" aria-label="Khám phá theo danh mục">
    <div class="san-ke" :data-nhom="mucDangChon.slug">
      <div class="phong-canh" aria-hidden="true"></div>
      <Transition name="doi-nhom" mode="out-in">
        <div :key="mucDangChon.slug" class="thong-tin-ke">
          <h2 aria-live="polite">{{ mucDangChon.ten }}</h2>
          <RouterLink :to="{ name: 'san-pham', query: { danhMuc: mucDangChon.slug } }">Xem danh mục <ArrowRight :size="16" aria-hidden="true" /></RouterLink>
        </div>
      </Transition>
    </div>
    <div v-if="cacMucTrungBay.length > 1" ref="nutDanhMuc" class="chon-ke" role="group" aria-label="Chọn nhóm đặc sản">
      <button v-for="(muc, index) in cacMucTrungBay" :key="muc.slug" type="button" :aria-pressed="muc.slug === mucDangChon.slug"
        @click="slugDangChon = muc.slug" @keydown="chonBangPhim($event, index)">{{ muc.ten }}</button>
    </div>
  </section>
</template>

<style scoped>
.ke-dac-san { overflow: hidden; min-width: 0; border: 1px solid var(--vien-cua-hang); border-radius: 1.5rem; background: var(--nen-the); }
.san-ke {
  --diem-sang: 72%; --mau-troi: #244c38; --mau-doi: #4f7e58;
  position: relative; isolation: isolate; display: grid; align-items: end; overflow: hidden;
  min-height: clamp(215px, 28vw, 340px); padding: clamp(1.35rem, 4vw, 3.1rem); color: #fff9ea; background: var(--mau-troi);
}
.san-ke[data-nhom="ca-phe-cau-dat"] { --diem-sang: 61%; --mau-troi: #473a2c; --mau-doi: #77573d; }
.san-ke[data-nhom="bot-matcha"] { --diem-sang: 83%; --mau-troi: #33452e; --mau-doi: #527548; }
.san-ke[data-nhom="trai-cay-say-mut"] { --diem-sang: 64%; --mau-troi: #533929; --mau-doi: #875c43; }
.san-ke[data-nhom="hat-dinh-duong"] { --diem-sang: 76%; --mau-troi: #50422b; --mau-doi: #826841; }
.phong-canh {
  position: absolute; inset: 0; z-index: -1;
  background: radial-gradient(circle at var(--diem-sang) 24%, #e1be7e 0 8%, transparent 8.5%),
    radial-gradient(ellipse at 82% 114%, #142f24 0 52%, transparent 52.5%),
    radial-gradient(ellipse at 23% 114%, var(--mau-doi) 0 59%, transparent 59.5%);
}
.thong-tin-ke h2 { font: 500 clamp(2rem, 5vw, 3.9rem)/1.03 Georgia, serif; margin: 0 0 .75rem; text-wrap: balance; }
.thong-tin-ke a { display: inline-flex; align-items: center; gap: .4rem; color: inherit; text-underline-offset: .22em; }
.chon-ke { display: flex; flex-wrap: wrap; gap: .35rem; padding: .65rem; }
.chon-ke button { padding: .45rem .75rem; color: var(--mau-chu); background: transparent; border: 1px solid transparent; border-radius: 999px; font-size: .85rem; }
.chon-ke button[aria-pressed="true"] { background: var(--mau-xanh-dam, #214833); color: #fff9ea; }
.chon-ke button:focus-visible, .thong-tin-ke a:focus-visible { outline: 2px solid #c59b58; outline-offset: 2px; }
@media (prefers-reduced-motion: no-preference) {
  .san-ke { transition: background-color 300ms ease; }
  .doi-nhom-enter-active, .doi-nhom-leave-active { transition: opacity 140ms ease, transform 140ms ease; }
  .doi-nhom-enter-from, .doi-nhom-leave-to { opacity: 0; transform: translateY(.45rem); }
}
</style>
