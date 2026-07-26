<template>
  <div class="pos-container">
    <h2>🛒 Punto de Venta Walter Muñoz<br><br>GENERACION DE CODIGOS DE SOFTWARE CON INTELIGENCIA ARTIFICIAL</h2>

    <!-- Formulario de producto -->
    <form class="product-form" @submit.prevent="addItem">
      <input v-model="form.name"     placeholder="Producto"  required />
      <input v-model.number="form.price"    type="number" placeholder="Precio"    min="0"    step="0.01" required />
      <input v-model.number="form.quantity" type="number" placeholder="Cantidad"  min="1"    step="1"    required />
      <button type="submit">Agregar</button>
    </form>
    <p v-if="formError" class="error">{{ formError }}</p>

    <!-- Tabla del carrito -->
    <table v-if="cart.length" class="cart-table">
      <thead>
        <tr><th>Producto</th><th>Precio</th><th>Cant.</th><th>Subtotal</th><th></th></tr>
      </thead>
      <tbody>
        <tr v-for="(item, i) in cart" :key="i">
          <td>{{ item.name }}</td>
          <td>{{ fmt(item.price) }}</td>
          <td>{{ item.quantity }}</td>
          <td>{{ fmt(item.subtotal) }}</td>
          <td><button class="btn-remove" @click="removeItem(i)">✕</button></td>
        </tr>
      </tbody>
    </table>
    <p v-else class="empty">No hay productos en el carrito.</p>

    <!-- Config IVA -->
    <div class="config-row">
      <label>IVA (%):
        <input v-model.number="vatPercent" type="number" min="0" max="100" step="0.1" />
      </label>
      <button class="btn-invoice" :disabled="!cart.length" @click="showModal = true">
        Ver Factura
      </button>
    </div>

    <!-- Modal de Factura -->
    <Teleport to="body">
      <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
        <div class="modal">
          <h3>📄 Resumen de Factura</h3>
          <table class="invoice-table">
            <tr><td>Valor Original</td>    <td>{{ fmt(summary.gross) }}</td></tr>
            <tr class="discount-row">
              <td>Descuento ({{ (summary.discountRate * 100).toFixed(0) }}%)</td>
              <td>- {{ fmt(summary.discount) }}</td>
            </tr>
            <tr><td>Base Gravable</td>     <td>{{ fmt(summary.taxBase) }}</td></tr>
            <tr><td>IVA ({{ vatPercent }}%)</td><td>{{ fmt(summary.vat) }}</td></tr>
            <tr class="total-row"><td>Total Neto</td><td>{{ fmt(summary.netTotal) }}</td></tr>
          </table>
          <p v-if="summary.discountRate > 0" class="discount-badge">
            🎉 Descuento del {{ (summary.discountRate * 100).toFixed(0) }}% aplicado
          </p>
          <button class="btn-close" @click="showModal = false">Cerrar</button>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'

// ── Reglas de descuento (configurables) ──────────────────────────────────────
const DISCOUNT_RULES = [
  { minAmount: 2_000_000, rate: 0.15 },
  { minAmount: 1_000_000, rate: 0.10 },
  { minAmount:   500_000, rate: 0.05 },
]

// ── Estado ────────────────────────────────────────────────────────────────────
const cart       = ref([])
const showModal  = ref(false)
const vatPercent = ref(19)
const formError  = ref('')
const form       = reactive({ name: '', price: null, quantity: 1 })

// ── Helpers ───────────────────────────────────────────────────────────────────
const round2 = (n) => Math.round(n * 100) / 100
const fmt    = (n) => new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', minimumFractionDigits: 2 }).format(n)

// ── Lógica del carrito ────────────────────────────────────────────────────────
function addItem() {
  formError.value = ''
  if (form.price < 0)   { formError.value = 'El precio no puede ser negativo.'; return }
  if (form.quantity < 1){ formError.value = 'La cantidad debe ser al menos 1.';  return }

  cart.value.push({
    name:     form.name,
    price:    round2(form.price),
    quantity: form.quantity,
    subtotal: round2(form.price * form.quantity),
  })
  Object.assign(form, { name: '', price: null, quantity: 1 })
}

function removeItem(index) { cart.value.splice(index, 1) }

// ── Cálculo de factura ────────────────────────────────────────────────────────
const summary = computed(() => {
  const gross        = round2(cart.value.reduce((acc, i) => acc + i.subtotal, 0))
  const rule         = DISCOUNT_RULES.find(r => gross >= r.minAmount)
  const discountRate = rule?.rate ?? 0
  const discount     = round2(gross * discountRate)
  const taxBase      = round2(gross - discount)
  const vat          = round2(taxBase * (vatPercent.value / 100))
  const netTotal     = round2(taxBase + vat)

  if (netTotal < 0) throw new Error('El total neto no puede ser negativo.')

  return { gross, discountRate, discount, taxBase, vat, netTotal }
})
</script>

<style scoped>
.pos-container { max-width: 720px; margin: 2rem auto; font-family: sans-serif; padding: 1rem; }
h2 { margin-bottom: 1rem; }

.product-form { display: flex; gap: .5rem; flex-wrap: wrap; margin-bottom: .5rem; }
.product-form input { flex: 1; min-width: 120px; padding: .4rem .6rem; border: 1px solid #ccc; border-radius: 4px; }
.product-form button { padding: .4rem 1rem; background: #2563eb; color: #fff; border: none; border-radius: 4px; cursor: pointer; }
.product-form button:hover { background: #1d4ed8; }

.error  { color: #dc2626; font-size: .85rem; }
.empty  { color: #6b7280; font-style: italic; }

.cart-table { width: 100%; border-collapse: collapse; margin: 1rem 0; }
.cart-table th, .cart-table td { padding: .5rem .75rem; border-bottom: 1px solid #e5e7eb; text-align: left; }
.cart-table th { background: #f3f4f6; font-weight: 600; }
.btn-remove { background: none; border: none; color: #ef4444; cursor: pointer; font-size: 1rem; }

.config-row { display: flex; align-items: center; gap: 1rem; margin-top: .75rem; }
.config-row input { width: 60px; padding: .3rem .5rem; border: 1px solid #ccc; border-radius: 4px; }
.btn-invoice { margin-left: auto; padding: .5rem 1.25rem; background: #16a34a; color: #fff; border: none; border-radius: 4px; cursor: pointer; font-size: 1rem; }
.btn-invoice:disabled { background: #9ca3af; cursor: not-allowed; }
.btn-invoice:not(:disabled):hover { background: #15803d; }

/* Modal */
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,.45); display: flex; align-items: center; justify-content: center; z-index: 100; }
.modal { background: #fff; border-radius: 8px; padding: 2rem; min-width: 340px; box-shadow: 0 10px 30px rgba(0,0,0,.2); }
.modal h3 { margin-bottom: 1rem; }

.invoice-table { width: 100%; border-collapse: collapse; }
.invoice-table td { padding: .45rem .5rem; border-bottom: 1px solid #f3f4f6; }
.invoice-table td:last-child { text-align: right; font-weight: 500; }
.discount-row td { color: #16a34a; }
.total-row td { font-size: 1.1rem; font-weight: 700; border-top: 2px solid #111; }

.discount-badge { margin-top: .75rem; background: #dcfce7; color: #15803d; padding: .4rem .75rem; border-radius: 4px; font-size: .9rem; }
.btn-close { margin-top: 1.25rem; width: 100%; padding: .5rem; background: #6b7280; color: #fff; border: none; border-radius: 4px; cursor: pointer; }
.btn-close:hover { background: #4b5563; }
</style>
