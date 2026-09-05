<template>
    <div class="container">
        <div class="card">
            <h3>我的就诊记录</h3>
            <table v-if="visits.length">
                <thead><tr><th>医生</th><th>就诊时间</th><th>症状</th><th>诊断</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="v in visits" :key="v.id">
                    <td>{{ v.doctorName }}</td><td>{{ fmt(v.visitTime) }}</td>
                    <td>{{ v.complaints }}</td><td>{{ v.diagnosis }}</td>
                    <td><button class="btn sm" @click="showDetail(v.id)">查看病历/报告</button></td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无就诊记录</p>
        </div>

        <div class="card" v-if="cur">
            <h3>就诊详情 #{{ cur }}</h3>
            <template v-if="record">
                <div class="card" style="margin:0"><strong>电子病历</strong>
                    <p style="margin-top:8px">现病史：{{ record.medicalHistory }}</p>
                    <p>检查建议：{{ record.checkAdvice }}</p>
                    <p>医嘱：{{ record.treatment }}</p>
                    <p>病历内容：{{ record.content }}</p>
                </div>
            </template>
            <p v-else class="msg">医生尚未填写病历</p>

            <div v-if="myReports.length" class="card" style="margin:16px 0 0"><strong>检查报告</strong>
                <p v-for="r in myReports" :key="r.id" style="margin-top:8px">
                    {{ r.itemName }}（{{ r.status }}）：{{ r.result || '结果待出' }}
                </p>
            </div>
            <p v-else class="msg" style="text-align:left">暂无检查报告</p>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../../api'

const visits = ref([])
const records = ref([])
const reports = ref([])
const cur = ref(null)

const record = computed(() => records.value.find(r => r.visitId === cur.value))
const myReports = computed(() => reports.value.filter(r => r.visitId === cur.value))

function fmt(s) { return s ? String(s).replace('T', ' ') : '' }

async function load() {
    const [v, r, re] = await Promise.all([
        api.get('/api/patient/visits'), api.get('/api/patient/records'), api.get('/api/patient/reports')])
    visits.value = v; records.value = r; reports.value = re
}

function showDetail(vid) { cur.value = vid }

onMounted(load)
</script>
