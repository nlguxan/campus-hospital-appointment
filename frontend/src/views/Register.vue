<template>
    <div class="auth-wrap">
        <div class="auth-box">
            <h2>病人注册</h2>
            <form @submit.prevent="submit">
                <div class="form-group"><label>用户名 *</label><input v-model="form.username" placeholder="登录用户名"></div>
                <div class="form-group"><label>密码 *</label><input v-model="form.password" type="password" placeholder="最少6位，含字母与数字"></div>
                <div class="form-group"><label>确认密码 *</label><input v-model="form.confirmPassword" type="password"></div>
                <div class="form-group"><label>真实姓名 *</label><input v-model="form.realName" placeholder="姓名"></div>
                <div class="inline">
                    <div class="form-group" style="flex:1"><label>性别</label>
                        <select v-model="form.gender"><option>男</option><option>女</option></select></div>
                    <div class="form-group" style="flex:1"><label>年龄</label><input v-model.number="form.age" type="number"></div>
                </div>
                <div class="form-group"><label>身份证号 *</label><input v-model="form.idCard" placeholder="18位身份证号"></div>
                <div class="form-group"><label>手机号 *</label><input v-model="form.phone" placeholder="11位手机号"></div>
                <div class="form-group"><label>住址</label><input v-model="form.address"></div>
                <div class="form-group"><label>过敏史</label><input v-model="form.allergy" placeholder="无则留空"></div>
                <button class="btn" style="width:100%">注 册</button>
            </form>
            <p class="tip">注册后需管理员审核通过方可预约。<router-link to="/login">返回登录</router-link></p>
        </div>
    </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const form = reactive({
    username: '', password: '', confirmPassword: '', realName: '', gender: '男',
    age: 20, idCard: '', phone: '', address: '', allergy: ''
})

async function submit() {
    if (!form.username || !form.realName || !form.phone || !form.idCard) { alert('请填写必填项'); return }
    try {
        await api.post('/api/auth/register', form)
        alert('注册成功，请等待管理员审核')
        router.push('/login')
    } catch (e) {
        alert(e.message)
    }
}
</script>
