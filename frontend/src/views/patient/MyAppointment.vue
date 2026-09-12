<template>
    <div class="container">
        <div class="card">
            <h3>我的预约</h3>
            <table v-if="list.length">
                <thead><tr><th>医生</th><th>科室</th><th>日期</th><th>时段</th><th>序号</th><th>挂号费</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="a in list" :key="a.id">
                    <td>{{ a.doctorName }}</td>
                    <td>{{ a.deptName }}</td>
                    <td>{{ a.appointDate }}</td>
                    <td>{{ a.timeSlot }}</td>
                    <td>{{ a.queueNo }}</td>
                    <td>{{ money(a.regFee) }}</td>
                    <td><span class="badge" :class="stClass(a.status)">{{ a.status }}</span></td>
                    <td>
                        <router-link v-if="a.payStatus === '待缴费'" class="btn sm" to="/patient/payment">去缴费</router-link>
                        <button v-if="a.status === '已预约'" class="btn sm danger" @click="cancel(a.id)">取消</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无预约记录</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const list = ref([])
function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function stClass(s) { return { 已预约: 'blue', 就诊中: 'green', 已完成: 'gray', 已取消: 'red' }[s] || '' }

async function load() { list.value = await api.get('/api/appointments/my') }

async function cancel(id) {
    if (!confirm('确认取消该预约？')) return
    try { await api.post('/api/appointments/' + id + '/cancel'); alert('已取消'); load() }
    catch (e) { alert(e.message) }
}

onMounted(load)
</script>
