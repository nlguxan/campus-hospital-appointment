<template>
    <div class="container">
        <div class="card">
            <h3>我的处方</h3>
            <table v-if="list.length">
                <thead><tr><th>医生</th><th>总金额</th><th>状态</th><th>创建时间</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="p in list" :key="p.id">
                    <td>{{ p.doctorName }}</td><td>{{ money(p.totalAmount) }}</td>
                    <td><span class="badge" :class="p.status==='待缴费'?'blue':'green'">{{ p.status }}</span></td>
                    <td>{{ fmt(p.createTime) }}</td>
                    <td><button class="btn sm gray" @click="showItems(p.id)">查看明细</button></td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无处方</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const list = ref([])
function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function fmt(s) { return s ? String(s).replace('T', ' ') : '' }

async function load() { list.value = await api.get('/api/patient/prescriptions') }

async function showItems(id) {
    const it = await api.get('/api/prescriptions/' + id + '/items')
    alert('处方明细：\n' + (it.map(i => `${i.medicineName} ×${i.quantity}　${i.usage}　${money(i.amount)}元`).join('\n') || '无明细'))
}

onMounted(load)
</script>
