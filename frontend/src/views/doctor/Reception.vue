<template>
    <div class="container">
        <div class="card">
            <h3>今日候诊队列</h3>
            <table v-if="list.length">
                <thead><tr><th>序号</th><th>病人</th><th>科室</th><th>时段</th><th>挂号费</th><th>缴费状态</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="a in list" :key="a.id">
                    <td>{{ a.queueNo }}</td><td>{{ a.patientName }}</td><td>{{ a.deptName }}</td><td>{{ a.timeSlot }}</td>
                    <td>{{ money(a.regFee) }}</td>
                    <td><span class="badge" :class="a.payStatus === '已缴费' ? 'green' : 'red'">{{ a.payStatus || '未缴费' }}</span></td>
                    <td><span class="badge blue">{{ a.status }}</span></td>
                    <td>
                        <button v-if="a.payStatus === '已缴费'" class="btn sm green" @click="call(a.id)">叫号接诊</button>
                        <button v-else class="btn sm gray" disabled title="挂号费未缴，请先缴费">未缴费·不可叫号</button>
                        <button class="btn sm danger" @click="noShow(a.id)">标记过号</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">今日暂无候诊病人</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../api'

const router = useRouter()
const list = ref([])
function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }

async function load() { list.value = await api.get('/api/doctor/queue') }

async function call(id) {
    try {
        const v = await api.post('/api/doctor/call/' + id)
        router.push('/doctor/record?visitId=' + v.id)
    } catch (e) { alert(e.message) }
}

async function noShow(id) {
    if (!confirm('确认该病人过号(取消)？')) return
    try { await api.post('/api/doctor/noshow/' + id); alert('已标记过号'); load() }
    catch (e) { alert(e.message) }
}

onMounted(load)
</script>
