<!-- eslint-disable vue/multi-word-component-names -->
<template>
    <div class="login-page">
        <div class="bg-grid"></div>
        <div class="left-panel">
            <div class="brand-logo">
                <div class="logo-icon">
                    <svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" width="22" height="22">
                        <path
                            d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z"
                            fill="#fff" />
                        <path d="M512 464m-48 0a48 48 0 1 0 96 0 48 48 0 1 0-96 0z" fill="#fff" />
                        <path d="M448 678c0 35.3 28.7 64 64 64s64-28.7 64-64v-96H448v96z" fill="#fff" />
                    </svg>
                </div>
                <span class="brand-name">{{ T.brandName }}</span>
            </div>
            <div class="brand-main">
                <div class="brand-headline">
                    <h2 v-html="T.headline"></h2>
                    <p class="brand-sub">{{ T.subline }}</p>
                </div>
                <div class="feature-grid">
                    <div class="feature-card" v-for="f in T.features" :key="f.title">
                        <div class="feature-icon" v-html="f.icon"></div>
                        <h3>{{ f.title }}</h3>
                        <p>{{ f.desc }}</p>
                    </div>
                </div>
            </div>
            <div class="brand-footer">
                <p class="brand-slogan">{{ T.slogan }}</p>
                <p class="brand-copy">{{ T.copy }}</p>
            </div>
        </div>
        <div class="right-panel">
            <div class="login-card">
                <!-- Tab切换 -->
                <div class="tab-bar">
                    <span :class="['tab-item', mode === 'login' ? 'active' : '']" @click="switchMode('login')">登录</span>
                    <span :class="['tab-item', mode === 'register' ? 'active' : '']" @click="switchMode('register')">注册</span>
                    <div class="tab-line" :style="{ left: mode === 'login' ? '0' : '50%' }"></div>
                </div>

                <!-- 登录表单 -->
                <div v-if="mode === 'login'" class="panel-body">
                    <div class="form-header">
                        <p class="form-sub">{{ T.loginSub }}</p>
                    </div>
                    <div class="form-body">
                        <div class="input-group"
                            :class="{ focused: focusField === 'username', 'is-error': errorField === 'username' }">
                            <span class="input-prefix" v-html="icons.user"></span>
                            <input v-model="username" type="text" :placeholder="T.phUser" class="form-input"
                                autocomplete="off" @focus="focusField = 'username'" @blur="focusField = ''"
                                @keyup.enter="handleLogin" />
                        </div>
                        <div class="input-group"
                            :class="{ focused: focusField === 'password', 'is-error': errorField === 'password' }">
                            <span class="input-prefix" v-html="icons.lock"></span>
                            <input v-model="password" :type="showPassword ? 'text' : 'password'" :placeholder="T.phPass"
                                class="form-input" autocomplete="off" @focus="focusField = 'password'"
                                @blur="focusField = ''" @keyup.enter="handleLogin" />
                            <span class="eye-toggle" @click="showPassword = !showPassword">
                                <span v-if="!showPassword" v-html="icons.eye"></span>
                                <span v-else v-html="icons.eyeOff"></span>
                            </span>
                        </div>
                        <div class="error-tip" :class="{ visible: !!errorMsg }">
                            <span v-html="icons.err"></span>
                            &nbsp;{{ errorMsg }}
                        </div>
                        <button class="login-btn" :disabled="isLoading" @click="handleLogin">
                            <span v-if="!isLoading">{{ T.loginBtn }}</span>
                            <span v-else class="loading-text">{{ T.loggingIn }}<span class="dot dot1">.</span><span
                                    class="dot dot2">.</span><span class="dot dot3">.</span></span>
                        </button>
                        <p class="switch-tip">还没有账号？<span class="switch-link" @click="switchMode('register')">立即注册</span></p>
                    </div>
                </div>

                <!-- 注册表单 -->
                <div v-if="mode === 'register'" class="panel-body">
                    <div class="form-header">
                        <p class="form-sub">填写以下信息完成注册，注册后即可登录系统</p>
                    </div>
                    <div class="form-body">
                        <div class="input-group"
                            :class="{ focused: focusField === 'reg_username', 'is-error': regErrorField === 'reg_username' }">
                            <span class="input-prefix" v-html="icons.user"></span>
                            <input v-model="regUsername" type="text" placeholder="请设置您的账号"
                                class="form-input" autocomplete="off"
                                @focus="focusField = 'reg_username'" @blur="focusField = ''" />
                        </div>
                        <div class="input-group"
                            :class="{ focused: focusField === 'reg_password', 'is-error': regErrorField === 'reg_password' }">
                            <span class="input-prefix" v-html="icons.lock"></span>
                            <input v-model="regPassword" :type="showRegPassword ? 'text' : 'password'"
                                placeholder="请设置密码（至少6位）" class="form-input" autocomplete="off"
                                @focus="focusField = 'reg_password'" @blur="focusField = ''" />
                            <span class="eye-toggle" @click="showRegPassword = !showRegPassword">
                                <span v-if="!showRegPassword" v-html="icons.eye"></span>
                                <span v-else v-html="icons.eyeOff"></span>
                            </span>
                        </div>
                        <div class="input-group"
                            :class="{ focused: focusField === 'reg_confirm', 'is-error': regErrorField === 'reg_confirm' }">
                            <span class="input-prefix" v-html="icons.lock"></span>
                            <input v-model="regConfirm" :type="showRegPassword ? 'text' : 'password'"
                                placeholder="请再次输入密码" class="form-input" autocomplete="off"
                                @focus="focusField = 'reg_confirm'" @blur="focusField = ''"
                                @keyup.enter="handleRegister" />
                        </div>
                        <div class="error-tip" :class="{ visible: !!regErrorMsg }">
                            <span v-html="icons.err"></span>
                            &nbsp;{{ regErrorMsg }}
                        </div>
                        <div class="success-tip" :class="{ visible: !!regSuccessMsg }">
                            <span v-html="icons.ok"></span>
                            &nbsp;{{ regSuccessMsg }}
                        </div>
                        <button class="login-btn" :disabled="isRegLoading" @click="handleRegister">
                            <span v-if="!isRegLoading">立即注册</span>
                            <span v-else class="loading-text">注册中<span class="dot dot1">.</span><span
                                    class="dot dot2">.</span><span class="dot dot3">.</span></span>
                        </button>
                        <p class="switch-tip">已有账号？<span class="switch-link" @click="switchMode('login')">返回登录</span></p>
                    </div>
                </div>

                <p class="form-bottom-tip">{{ T.bottomTip }}</p>
            </div>
        </div>
    </div>
</template>

<script>
/* eslint-disable no-unused-vars */
import { saveAuth } from '@/utils/auth'

const ICO_USER = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 448 512" width="16" height="16"><path fill="#00C896" d="M224 256A128 128 0 1 0 224 0a128 128 0 1 0 0 256zm-45.7 48C79.8 304 0 383.8 0 482.3C0 498.7 13.3 512 29.7 512l388.6 0c16.4 0 29.7-13.3 29.7-29.7C448 383.8 368.2 304 269.7 304l-91.4 0z"/></svg>';
const ICO_LOCK = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 448 512" width="16" height="16"><path fill="#00C896" d="M144 144l0 48 160 0 0-48c0-44.2-35.8-80-80-80s-80 35.8-80 80zM80 192l0-48C80 64.5 144.5 0 224 0s144 64.5 144 144l0 48 16 0c35.3 0 64 28.7 64 64l0 192c0 35.3-28.7 64-64 64L64 512c-35.3 0-64-28.7-64-64L0 256c0-35.3 28.7-64 64-64l16 0z"/></svg>';
const ICO_EYE = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 576 512" width="16" height="16"><path fill="#00C896" d="M288 80c-65.2 0-118.8 29.6-159.9 67.7C89.6 183.5 63 226 49.4 256c13.6 30 40.2 72.5 78.6 108.3C169.2 402.4 222.8 432 288 432s118.8-29.6 159.9-67.7C486.4 328.5 513 286 526.6 256c-13.6-30-40.2-72.5-78.6-108.3C406.8 109.6 353.2 80 288 80zm0 256a80 80 0 1 1 0-160 80 80 0 0 1 0 160z"/></svg>';
const ICO_EYEOFF = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 512" width="16" height="16"><path fill="#00C896" d="M38.8 5.1C28.4-3.1 13.3-1.2 5.1 9.2S-1.2 34.7 9.2 42.9l592 464c10.4 8.2 25.5 6.3 33.7-4.1s6.3-25.5-4.1-33.7L525.6 386.7c39.6-40.6 66.4-86.1 79.9-118.4c3.3-7.9 3.3-16.7 0-24.6c-14.9-35.7-46.2-87.7-93-131.1C465.5 68.8 400.8 32 320 32c-68.2 0-125 26.3-169.3 60.8L38.8 5.1zM223.1 149.5C248.6 126.2 282.7 112 320 112c79.5 0 144 64.5 144 144c0 24.9-6.3 48.3-17.4 68.7L408 294.5c5.2-11.8 8-24.8 8-38.5c0-53-43-96-96-96c-2.8 0-5.6.1-8.4.4L223.1 149.5zM320 400c-67.1 0-121.5-45.1-138-106.8L83.1 161.5C50.3 199.2 29.4 236.8 17.4 268c-3.3 7.9-3.3 16.7 0 24.6c14.9 35.7 46.2 87.7 93 131.1C157.5 443.2 222.2 480 320 480c34.3 0 65.4-7.1 93.2-19.5l-43.1-33.8C357.8 396.7 339.6 400 320 400z"/></svg>';
const ICO_ERR = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="13" height="13"><path fill="#FF3B30" d="M256 512A256 256 0 1 0 256 0a256 256 0 1 0 0 512zm0-384c13.3 0 24 10.7 24 24l0 112c0 13.3-10.7 24-24 24s-24-10.7-24-24l0-112c0-13.3 10.7-24 24-24zm-32 224a32 32 0 1 1 64 0 32 32 0 1 1-64 0z"/></svg>';
const ICO_OK = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="13" height="13"><path fill="#00C896" d="M256 512A256 256 0 1 0 256 0a256 256 0 1 0 0 512zM369 209L241 337c-9.4 9.4-24.6 9.4-33.9 0l-64-64c-9.4-9.4-9.4-24.6 0-33.9s24.6-9.4 33.9 0l47 47L335 175c9.4-9.4 24.6-9.4 33.9 0s9.4 24.6 0 33.9z"/></svg>';

const REG_USERS_KEY = 'yaqx_registered_users'

function getRegisteredUsers() {
    try { return JSON.parse(localStorage.getItem(REG_USERS_KEY) || '[]') } catch (e) { return [] }
}
function saveRegisteredUser(username, password) {
    const users = getRegisteredUsers()
    users.push({ username, password })
    localStorage.setItem(REG_USERS_KEY, JSON.stringify(users))
}
function findUser(username, password) {
    return getRegisteredUsers().find(u => u.username === username && u.password === password)
}

export default {
    name: 'LoginPage',
    data() {
        return {
            mode: 'login',
            // 登录
            username: '',
            password: '',
            showPassword: false,
            focusField: '',
            errorField: '',
            errorMsg: '',
            isLoading: false,
            // 注册
            regUsername: '',
            regPassword: '',
            regConfirm: '',
            showRegPassword: false,
            regErrorField: '',
            regErrorMsg: '',
            regSuccessMsg: '',
            isRegLoading: false,
            icons: { user: ICO_USER, lock: ICO_LOCK, eye: ICO_EYE, eyeOff: ICO_EYEOFF, err: ICO_ERR, ok: ICO_OK },
            T: {
                brandName: '\u96c5\u5b89\u5e02\u6587\u65c5\u6c14\u8c61\u76d1\u7ba1\u7cfb\u7edf',
                headline: '\u96c5\u5b89\u5e02\u6587\u65c5\u6c14\u8c61<br>\u76d1\u7ba1\u7cfb\u7edf',
                subline: '\u667a\u6167\u6587\u65c5\u8d4b\u80fd \u7cbe\u51c6\u6c14\u8c61\u62a4\u822a \u5168\u57df\u667a\u80fd\u76d1\u7ba1',
                slogan: '\u5b88\u62a4\u96c5\u5b89\u6587\u65c5\u5b89\u5168 \u5171\u5efa\u667a\u6167\u6c14\u8c61\u751f\u6001',
                copy: '\u00a9 2026 \u96c5\u5b89\u5e02\u6587\u5316\u5e7f\u64ad\u7535\u89c6\u548c\u65c5\u6e38\u5c40 \u00b7 \u96c5\u5b89\u5e02\u6c14\u8c61\u5c40',
                loginTitle: '\u7cfb\u7edf\u767b\u5f55',
                loginSub: '\u8bf7\u8f93\u5165\u8d26\u53f7\u5bc6\u7801\u5b8c\u6210\u8eab\u4efd\u9a8c\u8bc1',
                phUser: '\u8bf7\u8f93\u5165\u60a8\u7684\u8d26\u53f7',
                phPass: '\u8bf7\u8f93\u5165\u60a8\u7684\u5bc6\u7801',
                loginBtn: '\u767b\u5f55\u7cfb\u7edf',
                loggingIn: '\u767b\u5f55\u4e2d',
                errUser: '\u8bf7\u8f93\u5165\u8d26\u53f7',
                errPass: '\u8bf7\u8f93\u5165\u5bc6\u7801',
                errWrong: '\u8d26\u53f7\u6216\u5bc6\u7801\u9519\u8bef\uff0c\u8bf7\u91cd\u8bd5',
                bottomTip: '\u672c\u7cfb\u7edf\u5df2\u901a\u8fc7\u7f51\u7edc\u5b89\u5168\u7b49\u7ea7\u4fdd\u62a4\u8ba4\u8bc1\uff0c\u8bf7\u52ff\u6cc4\u9732\u8d26\u53f7\u5bc6\u7801',
                features: [
                    { icon: '<svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" width="20" height="20"><path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z" fill="#00C896"/><path d="M512 304c-4.4 0-8 3.6-8 8v272c0 4.4 3.6 8 8 8h272c4.4 0 8-3.6 8-8v-48c0-4.4-3.6-8-8-8H560V312c0-4.4-3.6-8-8-8h-40z" fill="#00C896"/></svg>', title: '\u5168\u57df\u5b9e\u65f6\u76d1\u6d4b', desc: '\u8986\u76d6\u96c5\u5b89\u5168\u57df\u666f\u533a\uff0c\u6c14\u8c61\u6587\u65c5\u6570\u636e\u5b9e\u65f6\u540c\u6b65' },
                    { icon: '<svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" width="20" height="20"><path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64zm-32 232c0-4.4 3.6-8 8-8h48c4.4 0 8 3.6 8 8v272c0 4.4-3.6 8-8 8h-48c-4.4 0-8-3.6-8-8V296zm32 440a48.01 48.01 0 0 1 0-96 48.01 48.01 0 0 1 0 96z" fill="#00C896"/></svg>', title: '\u667a\u80fd\u9884\u8b66\u9884\u62a5', desc: '\u7cbe\u7ec6\u5316\u6c14\u8c61\u9884\u62a5\uff0c\u707e\u5bb3\u98ce\u9669\u63d0\u524d\u9884\u8b66' },
                    { icon: '<svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" width="20" height="20"><path d="M832 64H192c-17.7 0-32 14.3-32 32v832c0 17.7 14.3 32 32 32h640c17.7 0 32-14.3 32-32V96c0-17.7-14.3-32-32-32zm-40 824H232V136h560v752zM360 416h304c4.4 0 8-3.6 8-8v-48c0-4.4-3.6-8-8-8H360c-4.4 0-8 3.6-8 8v48c0 4.4 3.6 8 8 8z" fill="#00C896"/></svg>', title: '\u751f\u6001\u6570\u636e\u76d1\u7ba1', desc: '\u666f\u533a\u751f\u6001\u73af\u5883\u6570\u636e\u53ef\u89c6\u5316\uff0c\u5168\u7ef4\u5ea6\u76d1\u7ba1' },
                    { icon: '<svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" width="20" height="20"><path d="M858.5 763.6a374 374 0 0 0-80.6-119.5 375.63 375.63 0 0 0-119.5-80.6c-.4-.2-.8-.3-1.2-.5C719.5 518 752 456.7 752 388c0-130.5-105.5-236-236-236S280 257.5 280 388c0 68.7 32.5 130 83.6 168.1-.4.2-.8.3-1.2.5a375.63 375.63 0 0 0-119.5 80.6 374 374 0 0 0-80.6 119.5A371.7 371.7 0 0 0 136 901.8a8 8 0 0 0 8 8.2h60c4.4 0 7.9-3.5 8-7.8 2-77.2 33-149.5 87.8-204.3 56.7-56.7 132-87.9 212.2-87.9s155.5 31.2 212.2 87.9C779 752.7 810 825 812 902.2c.1 4.4 3.6 7.8 8 7.8h60a8 8 0 0 0 8-8.2c-1-47.8-10.9-94.3-29.5-138.2z" fill="#00C896"/></svg>', title: '\u51fa\u884c\u667a\u80fd\u670d\u52a1', desc: '\u65c5\u6e38\u6307\u6570\u667a\u80fd\u63a8\u8350\uff0c\u8d4b\u80fd\u6e38\u5ba2\u51fa\u884c\u51b3\u7b56' }
                ]
            }
        }
    },
    methods: {
        switchMode(m) {
            this.mode = m
            this.errorMsg = ''
            this.errorField = ''
            this.regErrorMsg = ''
            this.regErrorField = ''
            this.regSuccessMsg = ''
            this.focusField = ''
        },
        handleLogin() {
            this.errorMsg = ''
            this.errorField = ''
            if (!this.username.trim()) { this.errorMsg = this.T.errUser; this.errorField = 'username'; return }
            if (!this.password) { this.errorMsg = this.T.errPass; this.errorField = 'password'; return }
            this.isLoading = true
            setTimeout(() => {
                // 优先匹配管理员账号
                if (this.username.trim() === 'admin' && this.password === '123456') {
                    saveAuth('admin', this.username.trim())
                    this.$router.push('/travel/home')
                } else if (findUser(this.username.trim(), this.password)) {
                    // 注册用户以 guest 角色登录
                    saveAuth('guest', this.username.trim())
                    this.$router.push('/travel/home')
                } else {
                    this.errorMsg = this.T.errWrong
                    this.errorField = 'password'
                    this.password = ''
                }
                this.isLoading = false
            }, 600)
        },
        handleRegister() {
            this.regErrorMsg = ''
            this.regErrorField = ''
            this.regSuccessMsg = ''
            const name = this.regUsername.trim()
            if (!name) { this.regErrorMsg = '请输入账号'; this.regErrorField = 'reg_username'; return }
            if (name.length < 3) { this.regErrorMsg = '账号至少3个字符'; this.regErrorField = 'reg_username'; return }
            if (name === 'admin') { this.regErrorMsg = '该账号名已被占用'; this.regErrorField = 'reg_username'; return }
            const exists = getRegisteredUsers().find(u => u.username === name)
            if (exists) { this.regErrorMsg = '该账号已注册，请直接登录'; this.regErrorField = 'reg_username'; return }
            if (!this.regPassword) { this.regErrorMsg = '请输入密码'; this.regErrorField = 'reg_password'; return }
            if (this.regPassword.length < 6) { this.regErrorMsg = '密码至少6位'; this.regErrorField = 'reg_password'; return }
            if (this.regConfirm !== this.regPassword) { this.regErrorMsg = '两次密码输入不一致'; this.regErrorField = 'reg_confirm'; return }
            this.isRegLoading = true
            setTimeout(() => {
                saveRegisteredUser(name, this.regPassword)
                this.regSuccessMsg = '注册成功！即将跳转登录...'
                this.isRegLoading = false
                setTimeout(() => {
                    this.username = name
                    this.password = ''
                    this.regUsername = ''
                    this.regPassword = ''
                    this.regConfirm = ''
                    this.regSuccessMsg = ''
                    this.switchMode('login')
                }, 1200)
            }, 600)
        }
    }
}
</script>

<style lang="scss" scoped>
$primary: #00C896;
$primary-dark: #00A87F;
$bg-dark: #0A1214;
$bg-card: #0F1A1D;
$border: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;
$text-weak: #869698;
$warning: #FF3B30;

.login-page {
    position: relative;
    width: 100%;
    height: 100%;
    min-height: 100vh;
    background: linear-gradient(135deg, #0A1214 0%, #102023 100%);
    display: flex;
    overflow: hidden;
}

.bg-grid {
    position: absolute;
    inset: 0;
    opacity: 0.08;
    background-image: linear-gradient($primary 1px, transparent 1px), linear-gradient(90deg, $primary 1px, transparent 1px);
    background-size: 40px 40px;
    pointer-events: none;
    z-index: 0;
}

.left-panel {
    position: relative;
    z-index: 1;
    width: 58%;
    height: 100vh;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 40px 64px;
    box-sizing: border-box;
}

.brand-logo {
    display: flex;
    align-items: center;
    gap: 12px;
    .logo-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: linear-gradient(90deg, $primary 0%, $primary-dark 100%);
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
    }
    .brand-name {
        font-size: 30px;
        font-weight: bold;
        color: $text-main;
        text-shadow: 0 0 8px rgba(0, 200, 150, 0.7);
    }
}

.brand-main {
    display: flex;
    flex-direction: column;
    gap: 36px;
    margin: auto 0;
}

.brand-headline {
    h2 {
        font-size: clamp(30px, 3vw, 34px);
        font-weight: bold;
        color: $text-main;
        line-height: 1.3;
        text-shadow: 0 0 8px rgba(0, 200, 150, 0.7);
        margin: 0 0 10px;
    }
    .brand-sub {
        font-size: clamp(20px, 1.4vw, 17px);
        color: $text-sub;
        margin: 0;
    }
}

.feature-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 30px;
    max-width: 800px;
}

.feature-card {
    background: $bg-card;
    border: 1px solid $border;
    border-radius: 8px;
    padding: 18px;
    transition: border-color 0.3s, box-shadow 0.3s;
    height: 150px;
    &:hover {
        border-color: $primary;
        box-shadow: 0 0 6px rgba(0, 200, 150, 0.4);
    }
    .feature-icon {
        width: 40px;
        height: 40px;
        border-radius: 8px;
        background: rgba(0, 200, 150, 0.1);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 8px;
    }
    h3 { font-size: 20px; font-weight: 600; color: $text-main; margin: 0 0 5px; }
    p  { font-size: 18px; color: $text-weak; margin: 0; line-height: 1.5; }
}

.brand-footer {
    .brand-slogan { font-size: 18px; color: $text-sub; margin: 0 0 5px; }
    .brand-copy   { font-size: 14px; color: $text-weak; margin: 0; }
}

.right-panel {
    position: relative;
    z-index: 1;
    width: 42%;
    height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    box-sizing: border-box;
}

.login-card {
    width: 100%;
    max-width: 420px;
    background: $bg-card;
    border: 1px solid rgba(0, 200, 150, 0.3);
    border-radius: 12px;
    padding: 32px 44px 36px;
    box-sizing: border-box;
    box-shadow: 0 0 0 1px rgba(0, 200, 150, 0.2), 0 0 20px rgba(0, 200, 150, 0.15), 0 4px 24px rgba(0, 0, 0, 0.4);
    animation: cardIn 0.5s ease both;
}

@keyframes cardIn {
    from { opacity: 0; transform: translateY(20px); }
    to   { opacity: 1; transform: translateY(0); }
}

// ── Tab 切换栏 ────────────────────────────────
.tab-bar {
    position: relative;
    display: flex;
    margin-bottom: 24px;
    border-bottom: 1px solid $border;
}

.tab-item {
    flex: 1;
    text-align: center;
    padding: 10px 0;
    font-size: 16px;
    font-weight: 600;
    color: $text-weak;
    cursor: pointer;
    transition: color 0.2s;
    letter-spacing: 2px;
    &.active { color: $primary; }
    &:hover  { color: $text-sub; }
}

.tab-line {
    position: absolute;
    bottom: -1px;
    width: 50%;
    height: 2px;
    background: $primary;
    box-shadow: 0 0 8px rgba(0, 200, 150, 0.6);
    transition: left 0.25s cubic-bezier(.4,0,.2,1);
}

// ── 面板主体 ──────────────────────────────────
.panel-body { /* 无额外样式，留作扩展 */ }

.form-header {
    text-align: center;
    margin-bottom: 20px;
    .form-sub {
        font-size: 13px;
        color: $text-sub;
        margin: 0;
    }
}

.form-body {
    display: flex;
    flex-direction: column;
    gap: 14px;
}

.input-group {
    display: flex;
    align-items: center;
    height: 48px;
    background: $bg-dark;
    border: 1px solid $border;
    border-radius: 8px;
    padding: 0 14px;
    box-sizing: border-box;
    transition: border-color 0.2s, box-shadow 0.2s;
    &.focused  { border-color: $primary; box-shadow: 0 0 8px rgba(0, 200, 150, 0.35); }
    &.is-error { border-color: $warning; box-shadow: 0 0 6px rgba(255, 59, 48, 0.3); }
}

.input-prefix {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-right: 10px;
}

.form-input {
    flex: 1;
    height: 100%;
    background: transparent;
    border: none;
    outline: none;
    color: $text-main;
    font-size: 15px;
    &::placeholder { color: $text-weak; }
}

.eye-toggle {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-left: 10px;
    cursor: pointer;
    opacity: 0.7;
    transition: opacity 0.2s;
    &:hover { opacity: 1; }
}

.error-tip {
    display: flex;
    align-items: center;
    gap: 4px;
    min-height: 16px;
    font-size: 13px;
    color: $warning;
    opacity: 0;
    transition: opacity 0.2s;
    margin-top: -6px;
    &.visible { opacity: 1; }
}

.success-tip {
    display: flex;
    align-items: center;
    gap: 4px;
    min-height: 16px;
    font-size: 13px;
    color: $primary;
    opacity: 0;
    transition: opacity 0.2s;
    margin-top: -6px;
    &.visible { opacity: 1; }
}

.login-btn {
    width: 100%;
    height: 48px;
    background: linear-gradient(90deg, $primary 0%, $primary-dark 100%);
    color: #fff;
    font-size: 15px;
    font-weight: 600;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    box-shadow: 0 0 12px rgba(0, 200, 150, 0.5);
    transition: filter 0.2s, box-shadow 0.2s;
    margin-top: 4px;
    &:hover:not(:disabled) {
        filter: brightness(1.1);
        box-shadow: 0 0 18px rgba(0, 200, 150, 0.65);
    }
    &:disabled { opacity: 0.65; cursor: not-allowed; }
}

// ── 底部提示 / 跳转链接 ───────────────────────
.switch-tip {
    text-align: center;
    font-size: 13px;
    color: $text-weak;
    margin: 4px 0 0;
}

.switch-link {
    color: $primary;
    cursor: pointer;
    text-decoration: underline;
    text-underline-offset: 2px;
    transition: opacity 0.2s;
    &:hover { opacity: 0.8; }
}

.form-bottom-tip {
    text-align: center;
    font-size: 12px;
    color: $text-weak;
    margin: 20px 0 0;
}

// ── 加载动画 ──────────────────────────────────
.loading-text { display: inline-flex; align-items: center; }

.dot {
    animation: blink 1.2s infinite;
    &.dot1 { animation-delay: 0s; }
    &.dot2 { animation-delay: 0.2s; }
    &.dot3 { animation-delay: 0.4s; }
}

@keyframes blink {
    0%, 80%, 100% { opacity: 0; }
    40%           { opacity: 1; }
}
</style>
