import router from './router'
import { isAuthenticated, getRole } from './utils/auth'

// 只有 admin 才能访问的路由
const ADMIN_ONLY = ['/travel/forecast', '/travel/warning', '/travel/baseuser']

router.beforeEach((to, from, next) => {
    const loggedIn = isAuthenticated()
    const role = getRole()

    if (to.path === '/login') {
        if (loggedIn) {
            next('/travel/home')
        } else {
            next()
        }
        return
    }

    if (!loggedIn) {
        next('/login')
        return
    }

    // 游客访问 admin 专属页面，跳回首页
    if (role === 'guest' && ADMIN_ONLY.some(p => to.path.startsWith(p))) {
        next('/travel/home')
        return
    }

    next()
})
