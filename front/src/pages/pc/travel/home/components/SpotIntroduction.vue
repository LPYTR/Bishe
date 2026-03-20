<template>
    <div class="introduction">
        <div class="title">
            <span>
                <svg t="1724838885330" class="icon" viewBox="0 0 1024 1024" version="1.1"
                    xmlns="http://www.w3.org/2000/svg" p-id="19024" width="30" height="30">
                    <path
                        d="M478.6 271.5L599.2 457c20.2 25 55.7 27.9 79.2 6.4 0 0 96.5-109.1 119.2-109.1S900.4 453.8 901 454.5c39.8 44.5 65.9 88.4 99-48.1C1094.6 16.9 557-105.4 467.4 216c-5.3 19.3-1.1 40.3 11.2 55.5z"
                        p-id="19025" data-spm-anchor-id="a313x.search_index.0.i35.575d3a81ZcbH2B" class="selected"
                        fill="#ffffff"></path>
                    <path
                        d="M11.1 745.2l296.5-456c24.7-38.1 77.8-38 102.5 0.1L591 568.8c23.2 35.8 72.2 38.5 98.7 5.4l54-67.4c25.6-31.9 72.4-30.8 96.6 2.3L1011 742.2c31.7 43.3 2.6 106.2-49.1 106.2H62.3c-50.1 0-79.6-59.5-51.2-103.2zM848.5 992h-673c-22.2 0-40.3-18.1-40.3-40.3 0-22.2 18.1-40.3 40.3-40.3h673c22.2 0 40.3 18.1 40.3 40.3 0 22.2-18.1 40.3-40.3 40.3z"
                        p-id="19026" data-spm-anchor-id="a313x.search_index.0.i36.575d3a81ZcbH2B" class="selected"
                        fill="#ffffff"></path>
                </svg>
                &ensp;景区简介
            </span>
            <span class="spot_title">{{ select_spot?.scenicName }}</span>
        </div>

        <div class="content">
            <el-image class="img" :src="spot_introduction?.url" fit="fill"></el-image>
            <div class="text">
                <span> &ensp;&ensp;&ensp;&ensp;{{ spot_introduction?.content }} </span>
                <span @click="toggleVisible" class="more">more</span>
            </div>
        </div>

        <el-dialog :title="select_spot?.scenicName" :visible.sync="localVisible" width="800px" append-to-body custom-class="spot-dialog">
            <div class="intropopup">
                <el-image class="img" :src="spot_introduction?.url" fit="fill"></el-image>
                <div class="text">
                    <span> &ensp;&ensp;&ensp;&ensp;{{ spot_introduction?.content }} </span>
                </div>
            </div>
        </el-dialog>
    </div>
</template>

<script>
export default {
    name: 'SpotIntroduction',
    props: {
        select_spot: {
            type: Object,
            default: () => ({})
        },
        spot_introduction: {
            type: Object,
            default: () => ({})
        },
        visible: {
            type: Boolean,
            default: false
        }
    },
    data() {
        return {
            localVisible: this.visible
        }
    },
    watch: {
        visible(val) {
            this.localVisible = val
        },
        localVisible(val) {
            this.$emit('update:visible', val)
        }
    },
    methods: {
        toggleVisible() {
            this.localVisible = !this.localVisible
        }
    }
}
</script>

<style lang="scss" scoped>
// 景区简介
.introduction {
    position: relative;
    width: 100%;
    height: 32%;
    background: #0F1A1D;
    border: 1px solid #1A3A3F;
    border-radius: 8px;
    box-sizing: border-box;
    overflow: hidden;
    transition: border-color 0.3s;

    &:hover {
        border-color: rgba(0, 200, 150, 0.4);
    }

    .title {
        width: 100%;
        height: 15%;
        min-height: 32px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-left: 3px solid #00C896;
        background: rgba(0, 200, 150, 0.06);
        padding: 0 10px;
        box-sizing: border-box;

        span {
            font-size: 14px;
            color: #FFFFFF;
            letter-spacing: 1px;
            font-weight: bold;
            margin: 0 10px;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .spot_title {
            font-size: 13px;
            color: #00C896;
            letter-spacing: 2px;
            font-weight: normal;
        }
    }

    .content {
        padding: 10px;
        box-sizing: border-box;
        width: 100%;
        height: 85%;
        display: flex;
        justify-content: center;
        align-items: center;

        .carousel {
            width: 50%;
            height: 100%;
            overflow: hidden;
        }

        .img {
            width: 200px;
            height: 200px;
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            align-items: center;
            border-radius: 6px;
            overflow: hidden;
        }

        .text {
            width: 50%;
            height: 100%;
            padding: 10px;
            box-sizing: border-box;
            display: flex;
            flex-direction: column;
            justify-content: space-between;

            span {
                box-sizing: border-box;
                width: 100%;
                height: 95%;
                font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
                font-size: 13px;
                color: #B8C5C7;
                line-height: 1.8;
                letter-spacing: 0.5px;
                overflow: hidden;
                text-overflow: ellipsis;
                -webkit-line-clamp: 10;
                display: -webkit-box;
                -webkit-box-orient: vertical;
            }

            .more {
                width: 100%;
                height: auto;
                display: flex;
                justify-content: flex-end;
                align-items: center;
                cursor: pointer;
                font-size: 12px;
                font-weight: normal;
                color: #00C896;
                border: 1px solid rgba(0, 200, 150, 0.4);
                border-radius: 4px;
                padding: 2px 10px;
                width: fit-content;
                align-self: flex-end;
                transition: background 0.2s;

                &:hover {
                    background: rgba(0, 200, 150, 0.1);
                }
            }
        }
    }
}

.intropopup {
    width: 100%;
    height: 600px;
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    align-items: center;
    overflow: scroll;
    scrollbar-width: none;
    /* firefox */
    -ms-overflow-style: none;
    /* IE 10+ */
    overflow-x: hidden;
    overflow-y: scroll;

    .img {
        width: 400px;
        height: 400px;
    }

    .carousel {
        width: 450px;
        height: 500px;

        .img {
            width: 100%;
            height: 100%;
        }
    }

    .text {
        // margin-top: -200px;
        color: rgb(49, 48, 48);
        font-size: 16px;

        span {
            line-height: 20px;
        }
    }
}
</style>

<style lang="scss">
// dialog 全局样式覆盖（不加 scoped，影响 el-dialog）
.spot-dialog {
    background: #0F1A1D !important;
    border: 1px solid #1A3A3F !important;
    border-radius: 10px !important;

    .el-dialog__header {
        background: rgba(0, 200, 150, 0.06);
        border-bottom: 1px solid #1A3A3F;
        border-left: 3px solid #00C896;
        padding: 14px 20px;

        .el-dialog__title {
            color: #FFFFFF;
            font-size: 15px;
            font-weight: bold;
            letter-spacing: 2px;
        }

        .el-dialog__headerbtn .el-dialog__close {
            color: #B8C5C7;
            &:hover { color: #00C896; }
        }
    }

    .el-dialog__body {
        padding: 20px;
        background: #0F1A1D;
    }

    .intropopup {
        background: #0F1A1D;

        .img {
            border-radius: 8px;
            border: 1px solid #1A3A3F;
        }

        .text {
            color: #B8C5C7 !important;
            font-size: 14px;
            line-height: 1.8;

            span {
                color: #B8C5C7 !important;
                line-height: 1.8;
            }
        }
    }
}
</style>
