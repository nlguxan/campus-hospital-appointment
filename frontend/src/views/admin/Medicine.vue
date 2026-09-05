<template>
    <div class="container">
        <div class="card">
            <h3>药品管理</h3>
            <div class="inline">
                <input v-model="medForm.name" placeholder="药品名称" style="width:160px">
                <input v-model="medForm.spec" placeholder="规格" style="width:140px">
                <input v-model="medForm.unit" placeholder="单位" style="width:80px">
                <input v-model.number="medForm.price" type="number" placeholder="单价" style="width:100px">
                <input v-model.number="medForm.stock" type="number" placeholder="库存" style="width:100px">
                <select v-model="medForm.status"><option>在用</option><option>停用</option></select>
                <button class="btn sm" @click="saveMed">新增/保存</button>
                <button class="btn sm gray" @click="resetMed">清空</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="medicines.length">
                    <thead><tr><th>名称</th><th>规格</th><th>单位</th><th>单价</th><th>库存</th><th>状态</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="m in medicines" :key="m.id">
                        <td>{{ m.name }}</td><td>{{ m.spec }}</td><td>{{ m.unit }}</td><td>{{ money(m.price) }}</td>
                        <td>{{ m.stock }}</td>
                        <td><span class="badge" :class="m.status === '在用' ? 'green' : 'gray'">{{ m.status }}</span></td>
                        <td>
                            <button class="btn sm gray" @click="editMed(m)">编辑</button>
                            <button class="btn sm blue" @click="addStock(m.id)">入库</button>
                            <button class="btn sm danger" @click="deleteMed(m.id)">删除</button>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h3>物资管理</h3>
            <div class="inline">
                <input v-model="matForm.name" placeholder="物资名称" style="width:160px">
                <select v-model="matForm.category"><option value="耗材">耗材</option><option value="设备">设备</option></select>
                <input v-model="matForm.spec" placeholder="规格" style="width:140px">
                <input v-model="matForm.unit" placeholder="单位" style="width:80px">
                <input v-model.number="matForm.quantity" type="number" placeholder="数量" style="width:100px">
                <input v-model.number="matForm.price" type="number" placeholder="单价" style="width:100px">
                <button class="btn sm" @click="saveMat">新增/保存</button>
                <button class="btn sm gray" @click="resetMat">清空</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="materials.length">
                    <thead><tr><th>名称</th><th>类别</th><th>规格</th><th>单位</th><th>数量</th><th>单价</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="t in materials" :key="t.id">
                        <td>{{ t.name }}</td><td>{{ t.category }}</td><td>{{ t.spec }}</td><td>{{ t.unit }}</td>
                        <td>{{ t.quantity }}</td><td>{{ money(t.price) }}</td>
                        <td>
                            <button class="btn sm gray" @click="editMat(t)">编辑</button>
                            <button class="btn sm danger" @click="deleteMat(t.id)">删除</button>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../api'

const medicines = ref([])
const materials = ref([])
const medForm = reactive({ id: null, name: '', spec: '', unit: '', price: null, stock: null, status: '在用' })
const matForm = reactive({ id: null, name: '', category: '耗材', spec: '', unit: '', quantity: null, price: null })

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }

async function load() {
    const [m, t] = await Promise.all([api.get('/api/medicines'), api.get('/api/materials')])
    medicines.value = m; materials.value = t
}

// ---------- 药品 ----------
async function saveMed() {
    if (!medForm.name) { alert('药品名称不能为空'); return }
    try { await api.post('/api/admin/medicines', medForm); alert('保存成功'); resetMed(); load() }
    catch (e) { alert(e.message) }
}
function resetMed() { medForm.id = null; medForm.name = ''; medForm.spec = ''; medForm.unit = ''; medForm.price = null; medForm.stock = null; medForm.status = '在用' }
function editMed(m) { Object.assign(medForm, m) }
async function deleteMed(id) {
    if (!confirm('确认删除该药品？')) return
    try { await api.delete('/api/admin/medicines/' + id); alert('已删除'); load() }
    catch (e) { alert(e.message) }
}
async function addStock(id) {
    const qty = prompt('请输入入库数量：')
    if (!qty) return
    try { await api.post('/api/admin/medicines/' + id + '/stock', { quantity: Number(qty) }); alert('已入库'); load() }
    catch (e) { alert(e.message) }
}

// ---------- 物资 ----------
async function saveMat() {
    if (!matForm.name) { alert('物资名称不能为空'); return }
    try { await api.post('/api/admin/materials', matForm); alert('保存成功'); resetMat(); load() }
    catch (e) { alert(e.message) }
}
function resetMat() { matForm.id = null; matForm.name = ''; matForm.category = '耗材'; matForm.spec = ''; matForm.unit = ''; matForm.quantity = null; matForm.price = null }
function editMat(t) { Object.assign(matForm, t) }
async function deleteMat(id) {
    if (!confirm('确认删除该物资？')) return
    try { await api.delete('/api/admin/materials/' + id); alert('已删除'); load() }
    catch (e) { alert(e.message) }
}

onMounted(load)
</script>
