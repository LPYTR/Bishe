import Travel from '@/pages/pc/travel/index.vue'
export default [
    {
        path: '/login',
        component: () => import('@/pages/pc/login/index.vue'),
        meta: { title: '系统登录' }
    },
    {
        path: '/',
        redirect: '/travel/home'
    },
    // 旅游平台
    {
        path: "/travel",
        component: Travel,
        children: [
            {
                path: "home", component: () => import('@/pages/pc/travel/home/index.vue'),
                meta: {
                    title: '雅安市文旅气象监管系统'
                },
            },//首页
            {
                path: "safety",
                component: () => import('@/pages/pc/travel/safety/index.vue'),
                meta: { title: '景区安全评分' }
            },//景区安全评分
            {
                path: "analysis",
                component: () => import('@/pages/pc/travel/analysis/index.vue'),
                meta: { title: '旅游气象数据分析' }
            },//数据分析
            {
                path: "agent",
                component: () => import('@/pages/pc/travel/agent/index.vue'),
                meta: { title: '智能化服务 Agent' }
            },//智能化服务
            { path: "forecast", component: () => import('@/pages/pc/travel/forecast/index.vue') },//天气预报
            { path: "warning", component: () => import('@/pages/pc/travel/warning/index.vue') },//熔断预警
            {
                path: "baseuser", component: () => import('@/pages/pc/travel/user/index.vue'),
                redirect: { path: "baseuser/disaster_manage" },
                children: [
                    { path: "disaster_manage", component: () => import('@/pages/pc/travel/user/Geological_disaster.vue'), },
                    { path: "warning_manage", component: () => import('@/pages/pc/travel/user/warning_manage.vue'), },
                ]
            },//基础信息管理
        ],
    }
]