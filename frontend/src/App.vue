<template>
    <TopNav v-if="store.isLoggedIn" />
    <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'
import TopNav from './components/TopNav.vue'

const store = useUserStore()

// 应用启动时校验一次会话（后端重启会丢失会话）
onMounted(async () => {
    if (store.user) {
        await store.me()
    }
})
</script>
