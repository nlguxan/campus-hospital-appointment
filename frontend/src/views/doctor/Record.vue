<template>
    <div class="container">
        <div class="card">
            <h3>接诊病人</h3>
            <p>姓名：{{ visit.patientName || '' }}　性别：{{ patient.gender }}　年龄：{{ patient.age }}</p>
            <p>过敏史：{{ patient.allergy || '无' }}</p>
            <p>就诊时间：{{ fmt(visit.visitTime) }}</p>
            <p style="margin-top:8px">既往病史：</p>
            <div v-if="history.length" style="margin-left:14px">
                <p v-for="h in history" :key="h.id" style="color:#666;font-size:13px">
                    {{ (h.visitTime || '').slice(0, 10) }}　诊断：{{ h.diagnosis || '—' }}
                    <span v-if="h.complaints">（主诉：{{ h.complaints }}）</span>
                </p>
            </div>
            <p v-else style="color:#888;font-size:13px;margin-left:14px">无既往就诊记录</p>
        </div>

        <div class="card">
            <h3>问诊与诊断</h3>
            <div class="form-group"><label>主诉/症状 *</label><textarea v-model="diagnosis.complaints" rows="2"></textarea></div>
            <div class="form-group"><label>诊断结论 *</label><textarea v-model="diagnosis.diagnosis" rows="2"></textarea></div>
            <button class="btn" @click="saveDiagnosis">保存问诊</button>
        </div>

        <div class="card">
            <h3>电子病历</h3>
            <div class="form-group"><label>现病史</label><textarea v-model="record.medicalHistory" rows="2"></textarea></div>
            <div class="form-group"><label>检查建议</label><textarea v-model="record.checkAdvice" rows="2"></textarea></div>
            <div class="form-group"><label>医嘱</label><textarea v-model="record.treatment" rows="2"></textarea></div>
            <div class="form-group"><label>病历内容</label><textarea v-model="record.content" rows="3"></textarea></div>
            <button class="btn" @click="saveRecord">保存病历</button>
        </div>

        <div class="card">
            <h3>检查项目</h3>
            <div class="inline">
                <input v-model="checkItem" placeholder="检查项目名称" style="width:200px">
                <input v-model.number="checkFee" type="number" placeholder="费用(默认100)" style="width:120px">
                <button class="btn sm" @click="openCheck">开具检查</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="checks.length">
                    <thead><tr><th>项目</th><th>状态</th><th>结果</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="r in checks" :key="r.id">
                        <td>{{ r.itemName }}</td>
                        <td><span class="badge" :class="r.status === '待出' ? 'blue' : 'green'">{{ r.status }}</span></td>
                        <td>{{ r.result }}</td>
                        <td>
                            <template v-if="r.status === '待出'">
                                <input v-model="resultInput[r.id]" placeholder="录入检查结果" style="width:160px">
                                <button class="btn sm" @click="recordResult(r.id)">录入结果</button>
                            </template>
                            <span v-else>已出</span>
                        </td>
                    </tr>
                    </tbody>
                </table>
                <p v-else class="msg" style="text-align:left">暂无检查项目</p>
            </div>
        </div>

        <div class="card">
            <h3>开具处方</h3>
            <div class="inline">
                <select v-model="selMedId">
                    <option v-for="m in medicines" :key="m.id" :value="m.id">{{ m.name }} {{ money(m.price) }}元/库存{{ m.stock }}</option>
                </select>
                <input v-model.number="qty" type="number" style="width:80px" title="数量">
                <input v-model="usage" placeholder="用法用量" style="width:200px">
                <button class="btn sm" @click="addMed">添加</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="cart.length">
                    <thead><tr><th>药品</th><th>数量</th><th>用法用量</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="(c, i) in cart" :key="i">
                        <td>{{ c.name }}</td><td>{{ c.quantity }}</td><td>{{ c.usage }}</td>
                        <td><button class="btn sm danger" @click="cart.splice(i, 1)">移除</button></td>
                    </tr>
                    </tbody>
                </table>
            </div>
            <button class="btn green" style="margin-top:12px" @click="submitPrescription">提交处方</button>
        </div>

        <div class="card" style="text-align:center">
            <button class="btn danger" @click="finish">结束本次就诊</button>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../../api'

const route = useRoute()
const router = useRouter()
const visitId = route.query.visitId

const visit = ref({})
const patient = ref({})
const history = ref([])
const medicines = ref([])
const checks = ref([])
const diagnosis = reactive({ complaints: '', diagnosis: '' })
const record = reactive({ medicalHistory: '', checkAdvice: '', treatment: '', content: '' })
const checkItem = ref('')
const checkFee = ref(null)
const resultInput = reactive({})
const selMedId = ref('')
const qty = ref(1)
const usage = ref('')
const cart = ref([])

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function fmt(s) { return s ? String(s).replace('T', ' ') : '' }

onMounted(async () => {
    if (!visitId) { alert('缺少就诊记录'); router.push('/doctor/reception'); return }
    visit.value = await api.get('/api/doctor/visit/' + visitId)
    patient.value = await api.get('/api/doctor/patient/' + visit.value.patientId)
    // 既往病史：该病人历史就诊记录(排除本次)
    const vs = await api.get('/api/doctor/patient/' + visit.value.patientId + '/visits')
    history.value = vs.filter(v => v.id !== Number(visitId))
    await loadChecks()
    medicines.value = await api.get('/api/doctor/medicines')
    selMedId.value = medicines.value[0]?.id
})

async function loadChecks() {
    checks.value = await api.get('/api/doctor/visit/' + visitId + '/reports')
}

async function saveDiagnosis() {
    try {
        await api.post('/api/doctor/visit/' + visitId + '/diagnosis', { complaints: diagnosis.complaints, diagnosis: diagnosis.diagnosis })
        alert('问诊已保存')
    } catch (e) { alert(e.message) }
}

async function saveRecord() {
    try { await api.post('/api/doctor/visit/' + visitId + '/record', record); alert('病历已保存') }
    catch (e) { alert(e.message) }
}

async function openCheck() {
    if (!checkItem.value) { alert('请填写检查项目'); return }
    try {
        await api.post('/api/doctor/visit/' + visitId + '/check', { itemName: checkItem.value, fee: checkFee.value })
        checkItem.value = ''; checkFee.value = null
        alert('检查已开具，已生成缴费单'); loadChecks()
    } catch (e) { alert(e.message) }
}

async function recordResult(id) {
    if (!resultInput[id]) { alert('请输入检查结果'); return }
    try { await api.post('/api/doctor/check/' + id + '/result', { result: resultInput[id] }); alert('结果已录入'); loadChecks() }
    catch (e) { alert(e.message) }
}

function addMed() {
    const m = medicines.value.find(x => x.id === selMedId.value)
    if (!m) { alert('请选择药品'); return }
    if (!usage.value) { alert('请填写用法用量'); return }
    if (qty.value < 1) { alert('数量需大于0'); return }
    cart.value.push({ medicineId: m.id, name: m.name, quantity: qty.value, usage: usage.value })
    usage.value = ''
}

async function submitPrescription() {
    if (!cart.value.length) { alert('处方为空，请添加药品'); return }
    try {
        await api.post('/api/prescriptions', { visitId: Number(visitId), items: cart.value })
        cart.value = []
        alert('处方已提交，已扣减库存并生成缴费单')
    } catch (e) { alert(e.message) }
}

async function finish() {
    if (!confirm('确认结束本次就诊？')) return
    try { await api.post('/api/doctor/visit/' + visitId + '/finish'); alert('本次就诊已完成'); router.push('/doctor/reception') }
    catch (e) { alert(e.message) }
}
</script>
