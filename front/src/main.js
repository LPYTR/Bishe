import Vue from 'vue'
import App from './App.vue'

// 引入自适应
import 'amfe-flexible'

// 引入清除默认样式
import '@/style/reset.scss'

// 引入ElementUI
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';

// 使用ElementUI
Vue.use(ElementUI);


// 使用vue-iframe
import VueIframe from 'vue-iframes'

Vue.use(VueIframe)

// 引入路由
import router from './router/index'


// 引入echarts
import echarts from 'echarts'
Vue.prototype.$echarts = echarts;


// 引入路由守卫
import './permission.js'

Vue.config.productionTip = false

new Vue({
    router,
    render: h => h(App),
}).$mount('#app')