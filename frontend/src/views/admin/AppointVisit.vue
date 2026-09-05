<template>
    <div class="container">
        <div class="card">
            <h3>预约单查询</h3>
            <div class="inline">
                <input v-model="q.date" type="date">
                <select v-model="q.deptId">
                    <option value="">全部科室</option>
                    <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
                </select>
                <select v-model="q.doctorId">
                    <option value="">全部医生</option>
                    <option v-for="d in doctors" :key="d.id" :value="d.id">{{ d.realName || d.title }}#{{ d.id }}</option>
                </select>
                <select v-model="q.status">
                    <option value="">全部状态</option>
                    <option>已预约</option><option>就诊中</option><option>已取消</option><option>已完成</option>
                </select>
                <button class="btn sm" @click="query">查询</button>
            </div>
            <div style="margin-top:16px">
                <table v-if="list.length">
                    <thead><tr><th>病人</th><th>医生</th><th>科室</th><th>日期</th><th>时段</th><th>序号</th><th>挂号费</th><th>状态</th></tr></thead>
                    <tbody>
                    <tr v-for="a in list" :key="a.id">
                        <td>{{ a.patientName }}</td><td>{{ a.doctorName }}</td><td>{{ a.deptName }}</td>
                        <td>{{ a.appointDate }}</td><td>{{ a.timeSlot }}</td><td>{{ a.queueNo }}</td>
                        <td>{{ money(a.regFee) }}</td>
                        <td><span class="badge" :class="badgeClass(a.status)">{{ a.status }}</span></td>
                    </tr>
                    </tbody>
                </table>
                <p v-else class="msg">请选择条件后查询</p>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../api'

const q = reactive({ date: '', deptId: '', doctorId: '', status: '' })
const depts = ref([])
const doctors = ref([])
const list = ref([])

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function badgeClass(s) { return { 已预约: 'blue', 就诊中: 'green', 已完成: 'gray', 已取消: 'red' }[s] || '' }

onMounted(async () => {
    const [d, doc] = await Promise.all([api.get('/api/departments'), api.get('/api/doctors')])
    depts.value = d; doctors.value = doc
})

async function query() {
    const p = new URLSearchParams()
    if (q.date) p.set('date', q.date)
    if (q.deptId) p.set('deptId', q.deptId)
    if (q.doctorId) p.set('doctorId', q.doctorId)
    if (q.status) p.set('status', q.status)
    list.value = await api.get('/api/admin/appointments?' + p.toString())
}
</script>
