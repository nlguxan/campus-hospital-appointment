<template>
    <nav class="topnav">
        <div class="brand">校医院预约管理系统</div>
        <div class="menu">
            <template v-if="role === 'patient'">
                <router-link to="/patient/appointment">预约挂号</router-link>
                <router-link to="/patient/my">我的预约</router-link>
                <router-link to="/patient/payment">在线缴费</router-link>
                <router-link to="/patient/records">病历与报告</router-link>
                <router-link to="/patient/prescription">我的处方</router-link>
            </template>
            <template v-else-if="role === 'doctor'">
                <router-link to="/doctor/reception">接诊叫号</router-link>
            </template>
            <template v-else-if="role === 'admin'">
                <router-link to="/admin/users">用户管理</router-link>
                <router-link to="/admin/deptdoctor">科室医生</router-link>
                <router-link to="/admin/medicines">药品物资</router-link>
                <router-link to="/admin/appointvisit">预约就诊</router-link>
            </template>
        </div>
        <div class="userinfo">
            <span>{{ user.realName || user.username }}（{{ roleName }}）</span>
            <button class="link-btn" @click="logout">退出</button>
        </div>
    </nav>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()

const user = computed(() => store.user || {})
const role = computed(() => store.role)
const roleName = computed(() => ({ patient: '病人', doctor: '医生', admin: '管理员' }[role.value] || ''))

async function logout() {
    await store.logout()
    router.push('/login')
}
</script>
