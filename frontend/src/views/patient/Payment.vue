<template>
    <div class="container">
        <div class="card">
            <h3>待缴费</h3>
            <table v-if="pending.length">
                <thead><tr><th>类型</th><th>金额</th><th>时间</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="p in pending" :key="p.id">
                    <td>{{ p.payType }}</td><td>{{ money(p.totalAmount) }}</td><td>{{ fmt(p.createTime) }}</td>
                    <td><span class="badge blue">{{ p.status }}</span></td>
                    <td>
                        <button class="btn sm gray" @click="items(p.id)">明细</button>
                        <button v-if="p.status === '待缴费'" class="btn sm green" @click="pay(p.id)">立即支付</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无待缴费</p>
        </div>

        <div class="card">
            <h3>历史缴费记录</h3>
            <table v-if="history.length">
                <thead><tr><th>类型</th><th>金额</th><th>时间</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="p in history" :key="p.id">
                    <td>{{ p.payType }}</td><td>{{ money(p.totalAmount) }}</td><td>{{ fmt(p.createTime) }}</td>
                    <td><span class="badge" :class="p.status==='已缴费'?'green':p.status==='已取消'?'gray':'blue'">{{ p.status }}</span></td>
                    <td>
                        <button class="btn sm gray" @click="items(p.id)">明细</button>
                        <button v-if="p.status === '已缴费' && p.payType === '挂号'" class="btn sm danger" @click="refund(p.id)">申请退费</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无缴费记录</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const pending = ref([])
const history = ref([])

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }
function fmt(s) { return s ? String(s).replace('T', ' ') : '' }

async function load() {
    const [p, h] = await Promise.all([api.get('/api/payments/pending'), api.get('/api/payments/my')])
    pending.value = p
    history.value = h
}

async function pay(id) {
    if (!confirm('确认支付该单据？')) return
    try { await api.post('/api/payments/' + id + '/pay'); alert('支付成功'); load() }
    catch (e) { alert(e.message) }
}

async function refund(id) {
    if (!confirm('确认申请退费？')) return
    try { await api.post('/api/payments/' + id + '/refund'); alert('退费成功'); load() }
    catch (e) { alert(e.message) }
}

async function items(id) {
    const it = await api.get('/api/payments/' + id + '/items')
    alert('收费明细：\n' + (it.map(i => `${i.itemName}　${money(i.amount)}元`).join('\n') || '无明细'))
}

onMounted(load)
</script>
