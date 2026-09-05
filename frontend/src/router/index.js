import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
    { path: '/', redirect: '/login' },
    { path: '/login', component: () => import('../views/Login.vue') },
    { path: '/register', component: () => import('../views/Register.vue') },

    // 病人端
    { path: '/patient/appointment', component: () => import('../views/patient/Appointment.vue'), meta: { role: 'patient' } },
    { path: '/patient/my', component: () => import('../views/patient/MyAppointment.vue'), meta: { role: 'patient' } },
    { path: '/patient/payment', component: () => import('../views/patient/Payment.vue'), meta: { role: 'patient' } },
    { path: '/patient/records', component: () => import('../views/patient/Records.vue'), meta: { role: 'patient' } },
    { path: '/patient/prescription', component: () => import('../views/patient/Prescription.vue'), meta: { role: 'patient' } },

    // 医生端
    { path: '/doctor/reception', component: () => import('../views/doctor/Reception.vue'), meta: { role: 'doctor' } },
    { path: '/doctor/record', component: () => import('../views/doctor/Record.vue'), meta: { role: 'doctor' } },

    // 管理端
    { path: '/admin/users', component: () => import('../views/admin/UserManage.vue'), meta: { role: 'admin' } },
    { path: '/admin/deptdoctor', component: () => import('../views/admin/DeptDoctor.vue'), meta: { role: 'admin' } },
    { path: '/admin/medicines', component: () => import('../views/admin/Medicine.vue'), meta: { role: 'admin' } },
    { path: '/admin/appointvisit', component: () => import('../views/admin/AppointVisit.vue'), meta: { role: 'admin' } }
]

function homeOf(role) {
    if (role === 'doctor') return '/doctor/reception'
    if (role === 'admin') return '/admin/users'
    if (role === 'patient') return '/patient/appointment'
    return '/login'
}

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

// 登录 / 角色守卫
router.beforeEach((to) => {
    const store = useUserStore()
    if (!store.user) {
        if (to.meta.role) return { path: '/login' }
        return true
    }
    if (to.meta.role && to.meta.role !== store.role) return homeOf(store.role)
    if (to.path === '/login' || to.path === '/register') return homeOf(store.role)
    return true
})

export default router
