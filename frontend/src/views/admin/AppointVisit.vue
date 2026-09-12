<template>
    <div class="container">
        <div class="card">
            <h3>预约与就诊记录管理</h3>
            <div class="inline" style="margin-bottom:14px">
                <button class="btn sm" :class="tab !== 'appoint' ? 'gray' : ''" @click="tab = 'appoint'">预约单查询</button>
                <button class="btn sm" :class="tab !== 'visit' ? 'gray' : ''" @click="tab = 'visit'; queryVisits()">就诊记录查询</button>
                <button class="btn sm" :class="tab !== 'stat' ? 'gray' : ''" @click="tab = 'stat'; loadStat()">统计报表</button>
            </div>

            <!-- 预约单查询 -->
            <template v-if="tab === 'appoint'">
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
                        <thead><tr><th>病人</th><th>医生</th><th>科室</th><th>日期</th><th>时段</th><th>序号</th><th>挂号费</th><th>缴费状态</th><th>状态</th></tr></thead>
                        <tbody>
                        <tr v-for="a in list" :key="a.id">
                            <td>{{ a.patientName }}</td><td>{{ a.doctorName }}</td><td>{{ a.deptName }}</td>
                            <td>{{ a.appointDate }}</td><td>{{ a.timeSlot }}</td><td>{{ a.queueNo }}</td>
                            <td>{{ money(a.regFee) }}</td>
                            <td><span class="badge" :class="a.payStatus === '已缴费' ? 'green' : 'gray'">{{ a.payStatus || '—' }}</span></td>
                            <td><span class="badge" :class="badgeClass(a.status)">{{ a.status }}</span></td>
                        </tr>
                        </tbody>
                    </table>
                    <p v-else class="msg">请选择条件后查询</p>
                </div>
            </template>

            <!-- 就诊记录查询 -->
            <template v-if="tab === 'visit'">
                <div class="inline">
                    <input v-model="vq.date" type="date">
                    <select v-model="vq.doctorId">
                        <option value="">全部医生</option>
                        <option v-for="d in doctors" :key="d.id" :value="d.id">{{ d.realName || d.title }}#{{ d.id }}</option>
                    </select>
                    <select v-model="vq.status">
                        <option value="">全部状态</option>
                        <option>就诊中</option><option>已完成</option>
                    </select>
                    <button class="btn sm" @click="queryVisits">查询</button>
                </div>
                <div style="margin-top:16px">
                    <table v-if="visits.length">
                        <thead><tr><th>病人</th><th>医生</th><th>就诊时间</th><th>症状</th><th>诊断</th><th>状态</th></tr></thead>
                        <tbody>
                        <tr v-for="v in visits" :key="v.id">
                            <td>{{ v.patientName }}</td><td>{{ v.doctorName }}</td><td>{{ fmt(v.visitTime) }}</td>
                            <td>{{ v.complaints }}</td><td>{{ v.diagnosis }}</td>
                            <td><span class="badge" :class="v.status === '已完成' ? 'gray' : 'green'">{{ v.status }}</span></td>
                        </tr>
                        </tbody>
                    </table>
                    <p v-else class="msg">暂无就诊记录</p>
                </div>
            </template>

            <!-- 统计报表 -->
            <template v-if="tab === 'stat'">
                <div class="cards" style="margin-top:6px">
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">预约单总数</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.appointTotal || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">已预约</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.appointBooked || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">就诊中</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.appointVisiting || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">已完成</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.appointFinished || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">已取消</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.appointCanceled || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">就诊记录数</div>
                        <div style="font-size:24px;font-weight:700">{{ stat.visitTotal || 0 }}</div></div>
                    <div class="card" style="margin:0"><div style="color:#888;font-size:13px">已缴费金额合计</div>
                        <div style="font-size:24px;font-weight:700">{{ money(stat.paidAmount) }} 元</div></div>
                </div>
                <h3 style="margin-top:20px">各科室预约量</h3>
                <table v-if="stat.deptAppointStats && stat.deptAppointStats.length">
                    <thead><tr><th>科室</th><th>预约量</th></tr></thead>
                    <tbody>
                    <tr v-for="d in stat.deptAppointStats" :key="d.deptName">
                        <td>{{ d.deptName }}</td><td>{{ d.cnt }}</td>
                    </tr>
                    </tbody>
                </table>
            </template>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../api'

const tab = ref('appoint')
const q = reactive({ date: '', deptId: '', doctorId: '', status: '' })
const vq = reactive({ date: '', doctorId: '', status: '' })
const depts = ref([])
const doctors = ref([])
const list = ref([])
const visits = ref([])
const stat = ref({})

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function fmt(s) { return s ? String(s).replace('T', ' ') : '' }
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

async function queryVisits() {
    const p = new URLSearchParams()
    if (vq.date) p.set('date', vq.date)
    if (vq.doctorId) p.set('doctorId', vq.doctorId)
    if (vq.status) p.set('status', vq.status)
    visits.value = await api.get('/api/admin/visits?' + p.toString())
}

async function loadStat() {
    stat.value = await api.get('/api/admin/statistics')
}
</script>
