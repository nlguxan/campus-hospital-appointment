<template>
    <div class="auth-wrap">
        <div class="auth-box">
            <h2>校医院预约管理系统</h2>
            <form @submit.prevent="submit">
                <div class="form-group">
                    <label>用户名</label>
                    <input v-model="username" placeholder="请输入用户名">
                </div>
                <div class="form-group">
                    <label>密码</label>
                    <input v-model="password" type="password" placeholder="请输入密码">
                </div>
                <button class="btn" style="width:100%">登 录</button>
            </form>
            <p class="tip">还没有账号？<router-link to="/register">病人注册</router-link><br>
                演示：管理员 admin/admin123　医生 doctor1/doctor123　病人 lisi/patient123</p>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()
const route = useRoute()

const username = ref('')
const password = ref('')

function homeOf(role) {
    if (role === 'doctor') return '/doctor/reception'
    if (role === 'admin') return '/admin/users'
    return '/patient/appointment'
}

async function submit() {
    if (!username.value || !password.value) { alert('请输入用户名和密码'); return }
    try {
        const u = await store.login(username.value, password.value)
        router.push(route.query.redirect || homeOf(u.role))
    } catch (e) {
        alert(e.message)
    }
}
</script>
