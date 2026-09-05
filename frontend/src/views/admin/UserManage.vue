<template>
    <div class="container">
        <div class="card">
            <h3>待审核注册</h3>
            <table v-if="pending.length">
                <thead><tr><th>用户名</th><th>姓名</th><th>手机号</th><th>角色</th><th>注册时间</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="u in pending" :key="u.id">
                    <td>{{ u.username }}</td><td>{{ u.realName }}</td><td>{{ u.phone }}</td><td>病人</td>
                    <td>{{ fmt(u.createTime) }}</td>
                    <td><span class="badge blue">{{ u.status }}</span></td>
                    <td>
                        <button class="btn sm green" @click="audit(u.id, true)">通过</button>
                        <button class="btn sm danger" @click="audit(u.id, false)">不通过</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无待审核</p>
        </div>

        <div class="card">
            <h3>全部用户</h3>
            <table v-if="users.length">
                <thead><tr><th>用户名</th><th>姓名</th><th>角色</th><th>手机号</th><th>状态</th><th>操作</th></tr></thead>
                <tbody>
                <tr v-for="u in users" :key="u.id">
                    <td>{{ u.username }}</td><td>{{ u.realName }}</td>
                    <td>{{ roleName(u.role) }}</td><td>{{ u.phone }}</td>
                    <td><span class="badge" :class="badgeClass(u.status)">{{ u.status }}</span></td>
                    <td>
                        <button v-if="u.role !== 'admin'" class="btn sm" :class="u.status === '冻结' ? 'gray' : 'danger'"
                            @click="freeze(u.id, u.status !== '冻结')">{{ u.status === '冻结' ? '解冻' : '冻结' }}</button>
                        <button class="btn sm gray" @click="resetPwd(u.id)">重置密码</button>
                    </td>
                </tr>
                </tbody>
            </table>
            <p v-else class="msg">暂无用户</p>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const pending = ref([])
const users = ref([])
function fmt(s) { return s ? String(s).replace('T', ' ') : '' }
function roleName(r) { return { patient: '病人', doctor: '医生', admin: '管理员' }[r] || r }
function badgeClass(s) { return s === '正常' ? 'green' : s === '冻结' ? 'red' : 'blue' }

async function load() {
    const [p, u] = await Promise.all([api.get('/api/admin/users/pending'), api.get('/api/admin/users')])
    pending.value = p; users.value = u
}

async function audit(id, pass) {
    if (!confirm(pass ? '确认通过该注册？' : '确认拒绝该注册？')) return
    try { await api.post('/api/admin/users/' + id + '/audit?pass=' + pass); alert('操作成功'); load() }
    catch (e) { alert(e.message) }
}

async function freeze(id, frozen) {
    if (!confirm(frozen ? '确认冻结该账户？' : '确认解冻该账户？')) return
    try { await api.post('/api/admin/users/' + id + '/freeze?frozen=' + frozen); alert('操作成功'); load() }
    catch (e) { alert(e.message) }
}

async function resetPwd(id) {
    const pwd = prompt('请输入新密码(最少6位，含字母与数字)：')
    if (!pwd) return
    try { await api.post('/api/admin/users/' + id + '/resetpwd', { password: pwd }); alert('密码已重置') }
    catch (e) { alert(e.message) }
}

onMounted(load)
</script>
