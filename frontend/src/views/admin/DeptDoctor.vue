<template>
    <div class="container">
        <div class="card">
            <h3>科室管理</h3>
            <div class="inline">
                <input v-model="deptForm.name" placeholder="科室名称 *" style="width:180px">
                <input v-model="deptForm.location" placeholder="科室地址 *" style="width:160px">
                <input v-model="deptForm.description" placeholder="简介" style="width:260px">
                <button class="btn sm" @click="saveDept">新增/保存科室</button>
                <button class="btn sm gray" @click="resetDept">清空</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="depts.length">
                    <thead><tr><th>名称</th><th>位置</th><th>简介</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="d in depts" :key="d.id">
                        <td>{{ d.name }}</td><td>{{ d.location }}</td><td>{{ d.description }}</td>
                        <td>
                            <button class="btn sm gray" @click="editDept(d)">编辑</button>
                            <button class="btn sm danger" @click="deleteDept(d.id)">删除</button>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h3>医生管理</h3>
            <div class="inline" style="margin-bottom:10px">
                <select v-model="docForm.deptId">
                    <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
                </select>
                <input v-model="docForm.realName" placeholder="医生姓名" style="width:120px">
                <input v-model="docForm.title" placeholder="职称" style="width:120px">
                <input v-model="docForm.specialty" placeholder="擅长" style="width:140px">
                <input v-model="docForm.intro" placeholder="简介" style="width:140px">
            </div>
            <div class="inline">
                <input v-model.number="docForm.regFee" type="number" placeholder="挂号费 *" style="width:100px">
                <input v-model.number="docForm.dailyQuota" type="number" placeholder="日限号 *" style="width:120px">
                <input v-model="docForm.username" placeholder="登录用户名(新增)" style="width:140px">
                <input v-model="docForm.password" placeholder="登录密码(新增)" style="width:140px">
                <button class="btn sm" @click="saveDoc">新增/保存医生</button>
                <button class="btn sm gray" @click="resetDoc">清空</button>
            </div>
            <div style="margin-top:14px">
                <table v-if="doctors.length">
                    <thead><tr><th>姓名</th><th>科室</th><th>职称</th><th>挂号费</th><th>日限号</th><th>操作</th></tr></thead>
                    <tbody>
                    <tr v-for="d in doctors" :key="d.id">
                        <td>{{ d.realName || d.title }}</td><td>{{ d.deptName }}</td><td>{{ d.title }}</td>
                        <td>{{ money(d.regFee) }}</td><td>{{ d.dailyQuota }}</td>
                        <td>
                            <button class="btn sm gray" @click="editDoc(d)">编辑</button>
                            <button class="btn sm danger" @click="deleteDoc(d.id)">删除</button>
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

const depts = ref([])
const doctors = ref([])
const deptForm = reactive({ id: null, name: '', location: '', description: '' })
const docForm = reactive({ id: null, realName: '', deptId: '', title: '', specialty: '', intro: '', regFee: null, dailyQuota: 30, username: '', password: '' })

function money(n) { return n == null ? '0.00' : Number(n).toFixed(2) }

async function load() {
    const [d, doc] = await Promise.all([api.get('/api/departments'), api.get('/api/doctors')])
    depts.value = d; doctors.value = doc
    if (!docForm.deptId) docForm.deptId = d[0]?.id
}

// ---------- 科室 ----------
async function saveDept() {
    if (!deptForm.name) { alert('科室名称不能为空'); return }
    if (!deptForm.location) { alert('科室地址不能为空'); return }
    try { await api.post('/api/admin/departments', deptForm); alert('保存成功'); resetDept(); load() }
    catch (e) { alert(e.message) }
}
function resetDept() { deptForm.id = null; deptForm.name = ''; deptForm.location = ''; deptForm.description = '' }
function editDept(d) { deptForm.id = d.id; deptForm.name = d.name; deptForm.location = d.location || ''; deptForm.description = d.description || '' }
async function deleteDept(id) {
    if (!confirm('确认删除该科室？')) return
    try { await api.delete('/api/admin/departments/' + id); alert('已删除'); load() }
    catch (e) { alert(e.message) }
}

// ---------- 医生 ----------
async function saveDoc() {
    if (!docForm.deptId || !docForm.title) { alert('请填写科室与职称'); return }
    if (docForm.regFee === '' || docForm.regFee === null || !(Number(docForm.regFee) > 0)) {
        alert('请填写挂号费，且必须大于0'); return
    }
    if (docForm.dailyQuota === '' || docForm.dailyQuota === null || !(Number(docForm.dailyQuota) > 0)) {
        alert('请填写每日可约号源上限，且必须大于0'); return
    }
    try { await api.post('/api/admin/doctors', docForm); alert('保存成功'); resetDoc(); load() }
    catch (e) { alert(e.message) }
}
function resetDoc() {
    docForm.id = null; docForm.realName = ''; docForm.title = ''; docForm.specialty = ''; docForm.intro = ''
    docForm.regFee = null; docForm.dailyQuota = 30; docForm.username = ''; docForm.password = ''
}
function editDoc(d) {
    docForm.id = d.id; docForm.deptId = d.deptId; docForm.realName = d.realName || ''
    docForm.title = d.title; docForm.specialty = d.specialty || ''; docForm.intro = d.intro || ''
    docForm.regFee = d.regFee; docForm.dailyQuota = d.dailyQuota; docForm.username = ''; docForm.password = ''
}
async function deleteDoc(id) {
    if (!confirm('确认删除该医生？')) return
    try { await api.delete('/api/admin/doctors/' + id); alert('已删除'); load() }
    catch (e) { alert(e.message) }
}

onMounted(load)
</script>
