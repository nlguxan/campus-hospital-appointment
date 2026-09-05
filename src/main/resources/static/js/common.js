/* 公共工具：AJAX 请求、会话、导航渲染 */
const API_BASE = '';

/* 统一请求封装：约定后端返回 {code:200, msg, data} */
async function api(url, method = 'GET', body = null) {
    const opts = {
        method,
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' }
    };
    if (body !== null && body !== undefined) {
        opts.body = JSON.stringify(body);
    }
    let resp;
    try {
        resp = await fetch(API_BASE + url, opts);
    } catch (e) {
        throw new Error('网络异常，请检查服务是否启动');
    }
    let json;
    try {
        json = await resp.json();
    } catch (e) {
        json = { code: resp.status, msg: '服务响应异常' };
    }
    if (json.code !== 200) {
        throw new Error(json.msg || '操作失败');
    }
    return json.data;
}

let _me = null;

function getUser() {
    return _me;
}

async function login(username, password) {
    _me = await api('/api/auth/login', 'POST', { username, password });
    return _me;
}

async function getMe() {
    if (_me) return _me;
    _me = await api('/api/auth/me');
    return _me;
}

async function logout() {
    try { await api('/api/auth/logout', 'POST'); } catch (e) { /* ignore */ }
    localStorage.removeItem('hospital_user');
    location.href = 'login.html';
}

function cacheUser(me) {
    try { localStorage.setItem('hospital_user', JSON.stringify(me)); } catch (e) { }
}

/* 角色对应的主页 */
function homeOf(role) {
    if (role === 'doctor') return 'doctorReception.html';
    if (role === 'admin') return 'adminUserManage.html';
    return 'patientAppointment.html';
}

/* 需要在登录后访问的页面统一调用：未登录则跳登录页，角色不符合则回退到本人主页 */
async function requireUser(role) {
    let me;
    try { me = await getMe(); } catch (e) { location.href = 'login.html'; return null; }
    if (role && me.role !== role) { location.href = homeOf(me.role); return null; }
    _me = me;
    cacheUser(me);
    return me;
}

/* 渲染顶部导航 */
function renderNav(me) {
    const link = (href, text) => `<a href="${href}">${text}</a>`;
    let links = '';
    if (me.role === 'patient') {
        links = link('patientAppointment.html', '预约挂号')
            + link('patientMyAppointment.html', '我的预约')
            + link('patientPayment.html', '在线缴费')
            + link('patientRecords.html', '病历与报告')
            + link('patientPrescription.html', '我的处方');
    } else if (me.role === 'doctor') {
        links = link('doctorReception.html', '接诊叫号');
    } else if (me.role === 'admin') {
        links = link('adminUserManage.html', '用户管理')
            + link('adminDeptDoctor.html', '科室医生')
            + link('adminMedicine.html', '药品物资')
            + link('adminAppointVisit.html', '预约就诊');
    }
    document.body.insertAdjacentHTML('afterbegin',
        `<nav class="topnav">
            <div class="brand">校医院预约管理系统</div>
            <div class="menu">${links}</div>
            <div class="userinfo">
                <span>${esc(me.realName || me.username)}(${me.role === 'patient' ? '病人' : me.role === 'doctor' ? '医生' : '管理员'})</span>
                <button class="link-btn" onclick="logout()">退出</button>
            </div>
        </nav>`);
}

/* 工具函数 */
function esc(s) {
    if (s === null || s === undefined) return '';
    return String(s).replace(/[&<>"']/g, c =>
        ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function fmtDate(s) {
    if (!s) return '';
    return String(s).replace('T', ' ');
}

function money(n) {
    return n === null || n === undefined ? '0.00' : Number(n).toFixed(2);
}

/* 轻量提示 */
function showToast(msg, ok = true) {
    let t = document.getElementById('toast');
    if (!t) {
        t = document.createElement('div');
        t.id = 'toast';
        document.body.appendChild(t);
    }
    t.textContent = msg;
    t.className = 'toast show ' + (ok ? 'ok' : 'err');
    setTimeout(() => { t.className = 'toast'; }, 2600);
}
