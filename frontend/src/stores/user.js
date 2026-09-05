import { defineStore } from 'pinia'
import api from '../api'

const STORAGE_KEY = 'hospital_user'

export const useUserStore = defineStore('user', {
    state: () => ({
        user: JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
    }),
    getters: {
        isLoggedIn: (s) => !!s.user,
        role: (s) => s.user?.role || ''
    },
    actions: {
        setUser(u) {
            this.user = u
            u ? localStorage.setItem(STORAGE_KEY, JSON.stringify(u))
              : localStorage.removeItem(STORAGE_KEY)
        },
        async login(username, password) {
            const u = await api.post('/api/auth/login', { username, password })
            this.setUser(u)
            return u
        },
        // 校验会话：后端会话失效则清空本地用户
        async me() {
            try {
                const u = await api.get('/api/auth/me')
                this.setUser(u)
                return u
            } catch (e) {
                this.setUser(null)
                return null
            }
        },
        async logout() {
            try { await api.post('/api/auth/logout') } catch (e) { /* ignore */ }
            this.setUser(null)
        }
    }
})
