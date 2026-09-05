<template>
    <div class="container">
        <div class="card">
            <h3>选择科室与医生</h3>
            <div class="inline">
                <select v-model="deptId" @change="loadDoctors">
                    <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
                </select>
            </div>
            <div class="cards" style="margin-top:16px">
                <div class="card" style="margin:0;cursor:pointer" v-for="d in doctors" :key="d.id" @click="selectDoctor(d)">
                    <div><strong>{{ d.realName || d.title }}</strong>　{{ d.title }}　{{ d.specialty }}</div>
                    <div style="color:#888;font-size:13px;margin-top:6px">挂号费：{{ money(d.regFee) }} 元</div>
                    <div style="color:#888;font-size:13px">日限号：{{ d.dailyQuota }}</div>
                </div>
            </div>
            <p v-if="!doctors.length" class="msg">该科室暂无医生</p>
        </div>

        <div class="card" v-if="selected">
            <h3>确认挂号</h3>
            <p style="margin-bottom:8px">
                <strong>{{ selected.realName || selected.title }}（{{ selected.title }}）</strong>
                {{ selected.deptName }}　挂号费 {{ money(selected.regFee) }} 元
            </p>
            <div class="inline">
                <div class="form-group">
                    <label>就诊日期</label>
                    <input v-model="appointDate" type="date">
                </div>
                <div class="form-group">
                    <label>时段</label>
                    <select v-model="timeSlot">
                        <option v-for="s in slots" :key="s">{{ s }}</option>
                    </select>
                </div>
                <button class="btn" @click="book">确认预约挂号</button>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../api'

const router = useRouter()
const depts = ref([])
const doctors = ref([])
const deptId = ref('')
const selected = ref(null)
const appointDate = ref('')
const timeSlot = ref('上午09:00-10:00')
const slots = ['上午08:00-09:00', '上午09:00-10:00', '上午10:00-11:00', '下午14:00-15:00', '下午15:00-16:00']

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }

onMounted(async () => {
    depts.value = await api.get('/api/departments')
    deptId.value = depts.value[0]?.id
    await loadDoctors()
})

async function loadDoctors() {
    doctors.value = await api.get('/api/departments/' + deptId.value + '/doctors')
}

function selectDoctor(d) { selected.value = d }

async function book() {
    if (!appointDate.value) { alert('请选择就诊日期'); return }
    try {
        await api.post('/api/appointments', {
            doctorId: selected.value.id,
            appointDate: appointDate.value,
            timeSlot: timeSlot.value
        })
        alert('预约成功，已生成挂号费待缴单')
        router.push('/patient/my')
    } catch (e) { alert(e.message) }
}
</script>
