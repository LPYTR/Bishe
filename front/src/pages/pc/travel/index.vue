<template>
    <div class="container">
        <div id="blackScreen" class="black-screen">系统正在维护，请稍后再试。</div>
        <!-- 标题 -->
        <div class="header">


            <div class="left">
                <div class="item">
                    <span :class="nav_select === 'home' ? 'active' : ''" @click="changeNav('home')">首页大屏</span>
                </div>
                <div class="item">
                    <span :class="nav_select === 'safety' ? 'active' : ''" @click="changeNav('safety')">安全评分</span>
                </div>
                <div class="item">
                    <span :class="nav_select === 'analysis' ? 'active' : ''" @click="changeNav('analysis')">数据分析</span>
                </div>
             
            </div>
            <div class="title">
                <div class="logo-wrap">
                    <div class="logo-deco logo-deco--left"></div>
                    <div class="logo-text">
                        <span class="logo-main">雅安市文旅气象监管系统</span>
                        <span class="logo-sub">YAAN TOURISM WEATHER SYSTEM</span>
                    </div>
                    <div class="logo-deco logo-deco--right"></div>
                </div>
            </div>
            <div class="right">
               <div class="item">
                    <span :class="nav_select === 'agent' ? 'active' : ''" @click="changeNav('agent')">智能服务</span>
                </div>
                <template v-if="role === 'admin'">
                    <div class="item">
                        <span :class="nav_select === 'forecast' ? 'active' : ''" @click="changeNav('forecast')">天气预报</span>
                    </div>
                    <div class="item">
                        <span :class="nav_select === 'warning' ? 'active' : ''" @click="changeNav('warning')">预警信息</span>
                    </div>
                </template>
                <div class="item logout-item">
                    <span @click="handleLogout">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="14" height="14" style="margin-right:4px;vertical-align:middle"><path fill="currentColor" d="M502.6 278.6c12.5-12.5 12.5-32.8 0-45.3l-128-128c-12.5-12.5-32.8-12.5-45.3 0s-12.5 32.8 0 45.3L402.7 224 192 224c-17.7 0-32 14.3-32 32s14.3 32 32 32l210.7 0-73.4 73.4c-12.5 12.5-12.5 32.8 0 45.3s32.8 12.5 45.3 0l128-128zM160 96c17.7 0 32-14.3 32-32s-14.3-32-32-32L96 32C43 32 0 75 0 128L0 384c0 53 43 96 96 96l64 0c17.7 0 32-14.3 32-32s-14.3-32-32-32l-64 0c-17.7 0-32-14.3-32-32l0-256c0-17.7 14.3-32 32-32l64 0z"/></svg>
                        退出
                    </span>
                </div>
            </div>

        </div>

        <div class="content">
            <router-view></router-view>
        </div>

        <!-- <footer>
            <span> 总访问量：{{ views }} 次</span>
        </footer> -->


    </div>
</template>

<script>
import { getRole, clearAuth } from '@/utils/auth'
import { reqSetViews, reqGetViews } from '@/api/travel/home';

export default {
    name: 'travel',
    data() {
        return {
            nav_select: this.$route.path.split('/')[2],
            views: 0,
            role: getRole()
        }
    },
    mounted() {},
    methods: {
        triggerBlackScreen() {
            document.getElementById('blackScreen').style.display = 'flex';
            document.body.style.opacity = '1';
        },
        changeNav(nav) {
            this.nav_select = nav
            if (this.$route.path !== `/travel/${nav}`) {
                this.$router.push({ path: `/travel/${nav}` })
            }
        },
        goHome() { window.open('http://nr.yaqxj.com.cn/') },
        goWhere() { window.location.href = 'https://bdc.yaanwl.com/supervision/?ss=wss%3A%2F%2F192.168.1.22%3A18881#/main/global-overview' },
        async getPageViews() {
            await reqSetViews()
            let res = await reqGetViews()
            this.views = res.data.access_num
        },
        handleLogout() {
            clearAuth()
            this.$router.push('/login')
        }
    }
}
</script>

<style lang="scss" scoped>
$primary: #00C896;
$primary-dark: #00A87F;
$bg-base: #0A1214;
$bg-panel: #0F1A1D;
$border-base: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;

.black-screen {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.98);
    color: $text-main;
    display: none;
    justify-content: center;
    align-items: center;
    font-size: 24px;
    z-index: 9999;
}

:deep(.el-input__inner) {
    background-color: transparent !important;
    border-color: $border-base;
    color: $text-sub;
}

.container {
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, $bg-base 0%, #102023 100%);
    position: relative;

    &::before {
        content: '';
        position: absolute;
        inset: 0;
        opacity: 0.05;
        background-image:
            linear-gradient($primary 1px, transparent 1px),
            linear-gradient(90deg, $primary 1px, transparent 1px);
        background-size: 40px 40px;
        pointer-events: none;
        z-index: 0;
    }

    .header {
        position: relative;
        z-index: 1;
        width: 100%;
        height: 6%;
        background: rgba(10, 18, 20, 0.95);
        border-bottom: 1px solid $border-base;
        box-shadow: 0 2px 12px rgba(0, 200, 150, 0.1);
        display: flex;
        justify-content: center;
        align-items: center;

        .return {
            position: absolute;
            left: 20px;
            top: 50%;
            transform: translateY(-50%);
            cursor: pointer;

            span {
                display: flex;
                align-items: center;
                gap: 4px;
                color: $text-sub;
                font-size: 14px;
                transition: color 0.2s;

                &:hover {
                    color: $primary;
                }
            }
        }

        .black {
            position: absolute;
            left: 140px;
            top: 50%;
            transform: translateY(-50%);
            cursor: pointer;

            span {
                color: #FF3B30;
                font-size: 13px;
                padding: 3px 8px;
                border: 1px solid #FF3B30;
                border-radius: 4px;
                transition: background 0.2s;

                &:hover {
                    background: rgba(255, 59, 48, 0.15);
                }
            }
        }

        .left {
            width: 33%;
            height: 100%;
            display: flex;
            justify-content: space-evenly;
            align-items: center;

            .item {
                height: 100%;
                display: flex;
                align-items: center;

                span {
                    color: $text-sub;
                    font-size: 16px;
                    letter-spacing: 2px;
                    cursor: pointer;
                    padding: 0 24px;
                    height: 100%;
                    display: flex;
                    align-items: center;
                    border-bottom: 2px solid transparent;
                    transition: color 0.2s, border-color 0.2s;

                    &:hover {
                        color: $primary;
                    }

                    &.active {
                        color: $primary;
                        border-bottom-color: $primary;
                        text-shadow: 0 0 8px rgba(0, 200, 150, 0.5);
                    }
                }
            }
        }

        .title {
            width: 34%;
            height: 100%;
            display: flex;
            justify-content: center;
            align-items: center;

            .logo-wrap {
                display: flex;
                align-items: center;
                gap: 14px;

                .logo-deco {
                    width: 50px;
                    height: 1px;
                    background: linear-gradient(90deg, transparent, rgba(0, 200, 150, 0.6));

                    &--right {
                        background: linear-gradient(90deg, rgba(0, 200, 150, 0.6), transparent);
                    }
                }

                .logo-text {
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    gap: 3px;

                    .logo-main {
                        font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
                        font-size: 26px;
                        font-weight: bold;
                        // font-style: italic;
                        letter-spacing: 3px;
                        background: linear-gradient(120deg, #FFFFFF 0%, #01ac81 25%, #00C896 50%, #02e2ae 75%, #01eeb7 100%);
                        -webkit-background-clip: text;
                        -webkit-text-fill-color: transparent;
                        background-clip: text;
                        white-space: nowrap;
                        transform: skewX(-6deg);
                        display: inline-block;
                        filter: drop-shadow(0 0 8px rgba(0, 200, 150, 0.6)) drop-shadow(0 2px 4px rgba(0, 0, 0, 0.4));
                    }

                    .logo-sub {
                        font-family: 'Arial', sans-serif;
                        font-size: 10px;
                        color: rgba(0, 200, 150, 0.55);
                        letter-spacing: 4px;
                        white-space: nowrap;
                    }
                }
            }
        }

        .right {
            width: 33%;
            height: 100%;
            display: flex;
            justify-content: space-evenly;
            align-items: center;

            .item {
                height: 100%;
                display: flex;
                align-items: center;

                span {
                    color: $text-sub;
                    font-size: 16px;
                    letter-spacing: 2px;
                    cursor: pointer;
                    padding: 0 24px;
                    height: 100%;
                    display: flex;
                    align-items: center;
                    border-bottom: 2px solid transparent;
                    transition: color 0.2s, border-color 0.2s;

                    &:hover {
                        color: $primary;
                    }

                    &.active {
                        color: $primary;
                        border-bottom-color: $primary;
                        text-shadow: 0 0 8px rgba(0, 200, 150, 0.5);
                    }
                }
            }

            .logout-item span {
                color: #869698 !important;
                font-size: 13px !important;
                letter-spacing: 1px !important;
                border-bottom: none !important;
                &:hover { color: #FF3B30 !important; }
            }

            .infoManage {
                height: 100%;
                display: flex;
                align-items: center;
                padding: 0 12px;
                cursor: pointer;
                border-left: 1px solid $border-base;
                margin-left: 8px;
                transition: color 0.2s;
                gap: 6px;

                &:hover {
                    color: $primary;

                    svg path {
                        fill: $primary !important;
                    }
                }

                span {
                    color: $text-sub;
                    font-size: 14px;
                }
            }
        }
    }

    .content {
        position: relative;
        z-index: 1;
        margin-top: 0;
        width: 100%;
        height: 94%;
    }
}
</style>