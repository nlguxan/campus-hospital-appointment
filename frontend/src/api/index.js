import axios from 'axios'

// 后端统一返回 {code:200,msg,data}；成功则直接返回 data，失败抛出 Error(msg)
const http = axios.create({
    baseURL: '',
    withCredentials: true, // 携带会话 Cookie(后端为 HttpSession 鉴权)
    timeout: 15000
})

http.interceptors.response.use(
    (res) => {
        const r = res.data
        if (r && r.code === 200) return r.data
        return Promise.reject(new Error((r && r.msg) || '操作失败'))
    },
    (err) => {
        return Promise.reject(new Error(err?.response?.data?.msg || '网络异常，请检查后端服务'))
    }
)

export default http
