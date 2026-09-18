import axios from 'axios'

const http = axios.create({
    baseURL: '',
    withCredentials: true,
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
