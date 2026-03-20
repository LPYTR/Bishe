<template>
    <div class="container">
        <div class="left">
            <div>
                <span v-for="item in classMappings" :key="item.id" @click="setActive(item.id)"
                    :class="{ 'active-border': isActive === item.id }">
                    {{ item.name }}
                </span>
                <span @click="changeLandScape" :class="{ 'active-border': showLand === true }">气象景观三天预报</span>
            </div>
        </div>
        <div class="right">
            <div class="table" v-if="!showLand">
                <div class="select">
                    <!-- 开始日期 -->
                    <el-date-picker v-model="beginTime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" type="date"
                        :placeholder="this.beginDefault()">
                    </el-date-picker>

                    <!-- 结束日期 -->
                    <el-date-picker v-model="endTime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" type="date"
                        :placeholder="this.endDefault()" style="margin: 0 20px">
                    </el-date-picker>
                    <button @click="getPdf(isActive, beginTime, endTime)">查询</button>
                    <!-- 发布新预报按钮 -->
                    <button class="publish-btn" @click="openPublishDialog">+ 发布新预报</button>
                </div>
                <div class="content">
                    <div class="data">
                        <el-table height="100%" :data="tableData"
                            style="width: 100%; margin-bottom: 20px; text-align: center" stripe
                            :header-cell-style="headerCellStyle" :cell-style="cellStyle" :row-style="rowStyle">
                            <el-table-column prop="classification" label="产品名称">
                            </el-table-column>
                            <el-table-column prop="id" label="期数"> </el-table-column>
                            <el-table-column prop="countySign" label="发布单位">雅安市气象台
                            </el-table-column>
                            <el-table-column prop="date" label="日期"> </el-table-column>
                            <el-table-column label="操作" width="200">
                                <template slot-scope="scope">
                                    <el-button @click="getUrl(scope.row.fileName)">查看详情</el-button>
                                    <el-button class="del-btn" @click="confirmDelete(scope.row)">删除</el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </div>
                </div>
            </div>
            <landScape v-if="showLand"></landScape>
        </div>

        <!-- 发布新预报弹窗 -->
        <el-dialog title="发布新天气预报" :visible.sync="publishDialogVisible" width="520px"
            append-to-body custom-class="admin-dialog" :close-on-click-modal="false">
            <el-form :model="publishForm" label-width="90px" class="publish-form">
                <el-form-item label="预报类型">
                    <el-select v-model="publishForm.classification" placeholder="请选择预报类型" style="width:100%">
                        <el-option v-for="item in classMappings" :key="item.id" :label="item.name" :value="item.id"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="预报日期">
                    <el-date-picker v-model="publishForm.date" type="date" value-format="yyyy-MM-dd"
                        placeholder="选择日期" style="width:100%"></el-date-picker>
                </el-form-item>
                <el-form-item label="发布单位">
                    <el-input v-model="publishForm.unit" placeholder="请输入发布单位"></el-input>
                </el-form-item>
                <el-form-item label="上传文件">
                    <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop">
                        <input ref="fileInput" type="file" accept=".pdf,.doc,.docx" style="display:none" @change="handleFileChange" />
                        <div v-if="!publishForm.file" class="upload-placeholder">
                            <span class="upload-icon">📄</span>
                            <p>点击或拖拽文件到此处上传</p>
                            <span class="upload-hint">支持 PDF、DOC、DOCX 格式</span>
                        </div>
                        <div v-else class="upload-selected">
                            <span>📎 {{ publishForm.file.name }}</span>
                            <span class="remove-file" @click.stop="publishForm.file = null">✕</span>
                        </div>
                    </div>
                </el-form-item>
                <el-form-item label="备注">
                    <el-input v-model="publishForm.remark" type="textarea" :rows="2" placeholder="可选填写备注"></el-input>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="publishDialogVisible = false">取 消</el-button>
                <el-button class="confirm-btn" @click="handlePublish">确认发布</el-button>
            </div>
        </el-dialog>

        <!-- 删除确认弹窗 -->
        <el-dialog title="确认删除" :visible.sync="deleteDialogVisible" width="380px"
            append-to-body custom-class="admin-dialog confirm-dialog" :close-on-click-modal="false">
            <div class="confirm-body">
                <span class="warn-icon">⚠</span>
                <p>确定要删除该预报文件吗？</p>
                <p class="confirm-sub" v-if="deleteTarget">《{{ deleteTarget.classification }}》{{ deleteTarget.date }}</p>
                <p class="confirm-warn">此操作不可恢复，请谨慎操作。</p>
            </div>
            <div slot="footer" class="dialog-footer">
                <el-button @click="deleteDialogVisible = false">取 消</el-button>
                <el-button class="danger-btn" @click="handleDelete">确认删除</el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
import axios from "axios";
import landScape from "@/components/landscape.vue";
export default {
    name: "forecast",
    components: {
        landScape,
    },
    data() {
        return {
            date: "",
            isActive: 9,
            beginTime: "",
            endTime: "",
            selectedCity: "",
            selectedCounty: "",
            selectedTownship: "",
            search: "",
            tableData: [],
            classMappings: [
                { name: "72小时天气预报", id: 9 },
                { name: "气象信息快报", id: 2 },
                { name: "每旬天气预报", id: 10 },
                { name: "每月天气预报", id: 33 },
                { name: "重大气象信息", id: 4 },
                { name: "专题天气预报", id: 140 },
                { name: "物候期专项预报", id: 73 },
            ],
            showLand: false,
            // 发布弹窗
            publishDialogVisible: false,
            publishForm: { classification: '', date: '', unit: '雅安市气象台', remark: '', file: null },
            // 删除弹窗
            deleteDialogVisible: false,
            deleteTarget: null,
        };
    },
    computed: {
        formattedBeginTime() {
            if (this.beginTime instanceof Date) {
                return this.beginTime.toISOString().split("T")[0];
            } else return this.beginTime;
        },
        formattedEndTime() {
            if (this.endTime instanceof Date) {
                return this.endTime.toISOString().split("T")[0];
            } else return this.endTime;
        },
    },
    methods: {
        // 计算开始时间（一年前的日期）
        beginDefault() {
            const now = new Date();
            const oneYearAgo = new Date(now);
            oneYearAgo.setFullYear(oneYearAgo.getFullYear() - 1);
            return oneYearAgo.toISOString().substring(0, 10);
        },

        // 计算结束时间（今天的23:59:59.999）
        endDefault() {
            const now = new Date();
            const endOfDay = new Date(now);
            endOfDay.setHours(23, 59, 59, 999);
            return endOfDay.toISOString().substring(0, 10);
        },
        changeLandScape() {
            this.isActive = null;
            this.showLand = true;
        },
        headerCellStyle() {
            return {
                background: "#011A10",
                color: "#fff",
                opacity: 0.8,
            };
        },
        cellStyle() {
            return {
                background: "#00371D",
                color: "#fff",
            };
        },
        rowStyle() {
            return {
                height: "30px",
            };
        },
        setActive(id) {
            this.showLand = false;
            this.isActive = id;
            this.getPdf(id, this.beginTime, this.endTime);
        },
        getPdf(classification, beginTime, endTime) {
            axios
                .get("https://small.yaqxj.com.cn/yaqxfw/pdf/getPdf", {
                    params: {
                        countSign: "BFYM",
                        classification: classification,
                        beginTime: beginTime ? beginTime : this.beginDefault(),
                        endTime: endTime ? endTime : this.endDefault(),
                    },
                })
                .then((res) => {
                    let short = res.data.data;
                    short.forEach((item) => {
                        const mapping = this.classMappings.find(
                            (mapping) => mapping.id === item.classification
                        );
                        if (mapping) {
                            item.classification = mapping.name;
                        }
                    });
                    this.tableData = short;
                })
                .catch((error) => {
                    console.error("请求失败:", error);
                });
        },
        getUrl(fileName) {
            axios
                .get("https://small.yaqxj.com.cn/yaqxfw/pdf/getUrl", {
                    params: { fileName: fileName },
                })
                .then((res) => { window.open(res.data.data); })
                .catch((error) => { console.error("请求失败:", error); });
        },
        // ── 发布弹窗 ──
        openPublishDialog() {
            this.publishForm = { classification: '', date: '', unit: '雅安市气象台', remark: '', file: null };
            this.publishDialogVisible = true;
        },
        triggerFileInput() { this.$refs.fileInput.click(); },
        handleFileChange(e) {
            const file = e.target.files[0];
            if (file) this.publishForm.file = file;
        },
        handleDrop(e) {
            const file = e.dataTransfer.files[0];
            if (file) this.publishForm.file = file;
        },
        handlePublish() {
            if (!this.publishForm.classification) { this.$message.warning('请选择预报类型'); return; }
            if (!this.publishForm.date) { this.$message.warning('请选择预报日期'); return; }
            if (!this.publishForm.file) { this.$message.warning('请上传预报文件'); return; }
            // TODO: 调用实际发布接口
            this.$message.success('预报发布成功！');
            this.publishDialogVisible = false;
        },
        // ── 删除弹窗 ──
        confirmDelete(row) {
            this.deleteTarget = row;
            this.deleteDialogVisible = true;
        },
        handleDelete() {
            // TODO: 调用实际删除接口
            this.tableData = this.tableData.filter(item => item !== this.deleteTarget);
            this.$message.success('删除成功');
            this.deleteDialogVisible = false;
            this.deleteTarget = null;
        },
    },
    mounted() {
        this.getPdf(9);
    },
};
</script>

<style lang="scss" scoped>
$primary: #00C896;
$primary-dark: #00A87F;
$bg-panel: #0F1A1D;
$bg-card: #112022;
$border-base: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;
$text-weak: #869698;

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

        div {
            width: 100%;
            height: 100%;
            display: flex;
            flex-direction: column;
            align-items: stretch;

            span {
                cursor: pointer;
                display: flex;
                justify-content: center;
                align-items: center;
                width: 100%;
                padding: 14px 8px;
                color: $text-sub;
                font-size: 13px;
                border-left: 3px solid transparent;
                border-bottom: 1px solid $border-base;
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
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            align-items: flex-start;
            padding: 8px;
            box-sizing: border-box;

            .select {
                width: 100%;
                height: 48px;
                display: flex;
                justify-content: flex-start;
                align-items: center;
                gap: 12px;
                margin-bottom: 8px;

                button {
                    height: 34px;
                    padding: 0 20px;
                    background: rgba(0, 200, 150, 0.12);
                    border: 1px solid $primary;
                    border-radius: 6px;
                    color: $primary;
                    font-size: 13px;
                    cursor: pointer;
                    transition: background 0.2s;

                    &:hover {
                        background: rgba(0, 200, 150, 0.25);
                    }
                }
            }

            .content {
                width: 100%;
                height: calc(100% - 56px);
                display: flex;
                flex-wrap: wrap;

                .data {
                    width: 100%;
                    height: 100%;

                    ::v-deep .el-table {
                        background: $bg-card;

                        &::before {
                            background: $border-base;
                        }
                    }

                    ::v-deep .el-table th {
                        background: rgba(0, 200, 150, 0.08) !important;
                        color: $primary;
                        font-size: 13px;
                        border-bottom: 1px solid $border-base;
                    }

                    ::v-deep .el-table td {
                        background: $bg-card !important;
                        color: $text-sub;
                        border-bottom: 1px solid rgba(26, 58, 63, 0.5);
                    }

                    ::v-deep .el-table tr:hover td { background: inherit !important; border-top: 1px solid #00C896 !important; border-bottom: 1px solid #00C896 !important; color: inherit !important; }

                    ::v-deep .el-button {
                        background: rgba(0, 200, 150, 0.1);
                        border-color: $primary;
                        color: $primary;
                        font-size: 12px;

                        &:hover {
                            background: rgba(0, 200, 150, 0.2);
                        }
                    }
                }
            }
        }
    }
}

::v-deep .el-date-editor .el-input__inner {
    background: $bg-panel !important;
    border-color: $border-base !important;
    color: $text-sub !important;
}

::v-deep .el-input__prefix,
::v-deep .el-input__suffix {
    color: $text-weak;
}

// ── 发布按钮 ──────────────────────────────────
.publish-btn {
    margin-left: auto;
    background: rgba(0, 200, 150, 0.2) !important;
    border-color: $primary !important;
    color: $primary !important;
    font-weight: 600;
    letter-spacing: 1px;
    &:hover { background: rgba(0, 200, 150, 0.4) !important; }
}

// ── 删除按钮 ──────────────────────────────────
::v-deep .del-btn {
    background: rgba(255, 59, 48, 0.08) !important;
    border-color: #FF3B30 !important;
    color: #FF3B30 !important;
    margin-left: 6px;
    &:hover { background: rgba(255, 59, 48, 0.18) !important; }
}

// ── 弹窗样式（全局穿透）─────────────────────────
::v-deep .admin-dialog {
    background: #0F1A1D;
    border: 1px solid #1A3A3F;
    border-radius: 10px;

    .el-dialog__header {
        border-bottom: 1px solid #1A3A3F;
        .el-dialog__title { color: #FFFFFF; font-size: 15px; font-weight: bold; }
        .el-dialog__headerbtn .el-dialog__close { color: #869698; }
    }

    .el-dialog__body {
        padding: 20px 24px 10px;
    }

    .el-form-item__label { color: #B8C5C7; font-size: 13px; }

    .el-input__inner, .el-textarea__inner {
        background: #0A1214 !important;
        border-color: #1A3A3F !important;
        color: #FFFFFF !important;
    }

    .el-select .el-input__inner { background: #0A1214 !important; }

    .el-dialog__footer {
        border-top: 1px solid #1A3A3F;
        padding: 12px 24px;
    }

    .el-button {
        background: rgba(0,200,150,0.08);
        border-color: #1A3A3F;
        color: #B8C5C7;
        &:hover { border-color: $primary; color: $primary; }
    }

    .confirm-btn {
        background: rgba(0,200,150,0.2);
        border-color: $primary;
        color: $primary;
        &:hover { background: rgba(0,200,150,0.35); }
    }

    .danger-btn {
        background: rgba(255,59,48,0.12);
        border-color: #FF3B30;
        color: #FF3B30;
        &:hover { background: rgba(255,59,48,0.25); }
    }
}

// ── 上传区域 ──────────────────────────────────
.upload-area {
    width: 100%;
    min-height: 90px;
    border: 2px dashed #1A3A3F;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: border-color 0.2s;
    padding: 12px;
    box-sizing: border-box;
    &:hover { border-color: $primary; }

    .upload-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;
        color: #869698;
        .upload-icon { font-size: 28px; }
        p { margin: 4px 0 0; font-size: 13px; color: #B8C5C7; }
        .upload-hint { font-size: 11px; color: #869698; }
    }

    .upload-selected {
        display: flex;
        align-items: center;
        gap: 10px;
        color: $primary;
        font-size: 13px;
        .remove-file {
            color: #FF3B30;
            cursor: pointer;
            font-size: 14px;
            &:hover { opacity: 0.7; }
        }
    }
}

// ── 删除确认弹窗主体 ──────────────────────────
.confirm-body {
    text-align: center;
    padding: 8px 0 16px;
    .warn-icon { font-size: 36px; display: block; margin-bottom: 10px; }
    p { margin: 6px 0; color: #FFFFFF; font-size: 14px; }
    .confirm-sub { color: #B8C5C7; font-size: 13px; }
    .confirm-warn { color: #FF3B30; font-size: 12px; margin-top: 10px; }
}
</style>
