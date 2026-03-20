<template>
    <div class="container">
        <div class="left">
            <div>
                <span @click="setActiveContent(0)" :class="{ 'active-border': activeIndex === 0 }">
                    气象风险预警产品
                </span>
                <span @click="setActiveContent(2)" :class="{ 'active-border': activeIndex === 2 }">
                    精准靶向雨量预警
                </span>
                <span @click="setActiveContent(1)" :class="{ 'active-border': activeIndex === 1 }">文旅预警闭环管理</span>
                <span @click="setActiveContent(3)" :class="{ 'active-border': activeIndex === 3 }">气象灾害预警产品</span>

            </div>
        </div>
        <div class="right">
            <div class="table">
                <!-- 气象预警 -->
                <weatherWarn v-if="activeIndex === 0"></weatherWarn>
                <!-- 闭环管理 -->
                <closedLoop v-if="activeIndex === 1"></closedLoop>
                <!-- 靶向发布 -->
                <targeted v-if="activeIndex === 2"></targeted>
                <!-- 灾害预警 -->
                <disasterWarn v-if="activeIndex === 3"></disasterWarn>
            </div>
        </div>
    </div>
</template>

<script>
import closedLoop from "@/components/travel-warnings/closedLoop.vue";
import targeted from "@/components/travel-warnings/targeted.vue";
import weatherWarn from "@/components/travel-warnings/weatherWarn.vue";
import disasterWarn from "@/components/travel-warnings/disasterWarn.vue";
export default {
    name: "warning",
    components: {
        weatherWarn,
        closedLoop,
        targeted,
        disasterWarn,
    },
    data() {
        return {
            date: "",
            activeIndex: 0,
            selectedCity: "",
            selectedCounty: "",
            selectedTownship: "",
            search: "",
            second: false,
        };
    },
    mounted() { },
    methods: {
        setActiveContent(index) {
            this.activeIndex = index;
        }
    },
};
</script>

<style lang="scss" scoped>
$primary: #00C896;
$bg-panel: #0F1A1D;
$border-base: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;

.container {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-around;
    gap: 12px;
    padding: 8px;
    box-sizing: border-box;

    .left {
        width: 14%;
        height: 96%;
        background: $bg-panel;
        border: 1px solid $border-base;
        border-radius: 8px;
        overflow: hidden;

        a {
            text-decoration: none;
            color: $text-sub;
        }

        div {
            width: 100%;
            height: 100%;
            display: flex;
            flex-direction: column;
            align-items: stretch;

            span {
                display: flex;
                justify-content: center;
                align-items: center;
                width: 100%;
                padding: 16px 10px;
                color: $text-sub;
                font-size: 14px;
                border-left: 3px solid transparent;
                border-bottom: 1px solid $border-base;
                cursor: pointer;
                transition: all 0.2s;
                box-sizing: border-box;
                text-align: center;
                line-height: 1.4;

                &:hover {
                    color: $primary;
                    background: rgba(0, 200, 150, 0.05);
                }

                &.active-border {
                    color: $primary;
                    border-left-color: $primary;
                    background: rgba(0, 200, 150, 0.08);
                    font-weight: bold;
                }
            }
        }
    }

    .right {
        width: 84%;
        height: 96%;

        .table {
            width: 100%;
            height: 100%;
            color: $text-main;
            font-size: 14px;

            ::v-deep .el-tabs__item {
                color: $text-sub;

                &:hover {
                    color: $primary;
                }
            }

            ::v-deep .el-tabs__active-bar {
                background-color: $primary;
            }

            ::v-deep .el-tabs__item.is-active {
                color: $primary;
            }
        }
    }
}
</style>
