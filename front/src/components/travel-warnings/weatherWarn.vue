<template>
    <div>

        <div>
            <!-- 气象预警 -->
            <el-tabs v-if="activeIndex === 0" v-model="activeName" @tab-click="getPdf(activeName)">
                <el-tab-pane v-for="item in classMappings" :key="item.id" :label="item.name" :name="item.id.toString()">
                </el-tab-pane>
            </el-tabs>
            <div class="select">
                <!-- 开始日期 -->
                <el-date-picker v-if="activeIndex === 0" v-model="beginTime" format="yyyy-MM-dd"
                    value-format="yyyy-MM-dd" type="date" :placeholder="this.beginDefault()">
                </el-date-picker>

                <!-- 结束日期 -->
                <el-date-picker v-if="activeIndex === 0" v-model="endTime" format="yyyy-MM-dd" value-format="yyyy-MM-dd"
                    type="date" :placeholder="this.endDefault()" style="margin: 0 20px">
                </el-date-picker>
                <button @click="getPdf(activeName, beginTime, endTime)" v-if="activeIndex === 0">
                    查询
                </button>
                <!-- 发布新预警按钮 -->
                <button class="publish-btn" v-if="activeIndex === 0" @click="openPublishDialog">+ 发布新预警</button>
            </div>
            <div class="content" v-if="activeIndex === 0">
                <div class="data">
                    <el-table height="100%" :data="tableData"
                        style="width: 100%; margin-bottom: 20px; text-align: center" stripe
                        :header-cell-style="headerCellStyle" :cell-style="cellStyle" :row-style="rowStyle">
                        <el-table-column prop="id" label="期数"> </el-table-column>
                        <el-table-column prop="classification" label="种类">
                        </el-table-column>
                        <el-table-column prop="countySign" label="发布单位">雅安市气象台
                        </el-table-column>
                        <el-table-column prop="date" label="日期"> </el-table-column>
                        <el-table-column prop="content" label="操作">
                            <template slot-scope="scope">
                                <el-button @click="getUrl(scope.row.fileName)">查看详情</el-button>
                                <el-button class="del-btn" @click="confirmDelete(scope.row)">删除</el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>
            </div>
        </div>

        <!-- 发布新预警弹窗 -->
        <el-dialog title="发布新预警产品" :visible.sync="publishDialogVisible" width="520px" append-to-body custom-class="warn-admin-dialog"
            :close-on-click-modal="false">
            <el-form :model="publishForm" label-width="90px">
                <el-form-item label="预警类型">
                    <el-select v-model="publishForm.classification" placeholder="请选择预警类型" style="width:100%">
                        <el-option v-for="item in classMappings" :key="item.id" :label="item.name"
                            :value="item.id"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="发布日期">
                    <el-date-picker v-model="publishForm.date" type="date" value-format="yyyy-MM-dd" placeholder="选择日期"
                        style="width:100%"></el-date-picker>
                </el-form-item>
                <el-form-item label="预警区域">
                    <el-input v-model="publishForm.area" placeholder="如：雨城区、天全县"></el-input>
                </el-form-item>
                <el-form-item label="上传文件">
                    <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop">
                        <input ref="fileInput" type="file" accept=".pdf,.doc,.docx" style="display:none"
                            @change="handleFileChange" />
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
        <el-dialog title="确认删除" :visible.sync="deleteDialogVisible" width="380px" append-to-body custom-class="warn-admin-dialog"
            :close-on-click-modal="false">
            <div class="confirm-body">
                <span class="warn-icon">⚠</span>
                <p>确定要删除该预警产品吗？</p>
                <p class="confirm-sub" v-if="deleteTarget">《{{ deleteTarget.classification }}》{{ deleteTarget.date }}
                </p>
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
/* eslint-disable no-unused-vars */
import axios from "axios";
export default {
    data() {
        return {
            activeIndex: 0,
            activeName: "1",
            tableData: [],
            classMappings: [
                { name: "灾害性短临天气预报", id: 1 },
                { name: "地质灾害气象风险预警", id: 5 },
                { name: "山洪灾害气象风险预警", id: 8 },
                { name: "森林火险等级预报", id: 6 },
            ],
            beginTime: "",
            endTime: "",
            // 发布弹窗
            publishDialogVisible: false,
            publishForm: { classification: '', date: '', area: '', remark: '', file: null },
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
        headerCellStyle() {
            return {
                background: "#011A10",
                color: "#fff",
                opacity: 0.8,
            };
        },
        cellStyle() {
            return {
                background: '#0F1A1D',
                color: '#B8C5C7',
            };
        },
        rowStyle() {
            return {
                height: "30px",
            };
        },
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
                    //console.log(short);
                    this.tableData = short;
                })
                .catch((error) => {
                    console.error("请求失败:", error);
                });
        },
        getUrl(fileName) {
            axios
                .get("https://small.yaqxj.com.cn/yaqxfw/pdf/getUrl", { params: { fileName } })
                .then((res) => { window.open(res.data.data); })
                .catch((error) => { console.error("请求失败:", error); });
        },
        // ── 发布弹窗 ──
        openPublishDialog() {
            this.publishForm = { classification: '', date: '', area: '', remark: '', file: null };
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
            if (!this.publishForm.classification) { this.$message.warning('请选择预警类型'); return; }
            if (!this.publishForm.date) { this.$message.warning('请选择发布日期'); return; }
            if (!this.publishForm.file) { this.$message.warning('请上传预警文件'); return; }
            // TODO: 调用实际发布接口
            this.$message.success('预警产品发布成功！');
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
        this.getPdf(1);
    },
};
</script>
<style lang="scss" scoped>
.select {
    width: 100%;
    display: flex;
    justify-content: flex-start;
    align-items: center;
    gap: 10px;
    margin: 12px 0;

    button {
        height: 34px;
        padding: 0 20px;
        background: rgba(0, 200, 150, 0.12);
        border: 1px solid #00C896;
        border-radius: 6px;
        color: #00C896;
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
    height: calc(100% - 80px);
    display: flex;
    flex-wrap: wrap;

    .data {
        width: 100%;
        height: 69vh;
    }
}

::v-deep .el-tabs__item {
    color: #B8C5C7;

    &:hover {
        color: #00C896;
    }
}

::v-deep .el-tabs__active-bar {
    background-color: #00C896;
}

::v-deep .el-tabs__item.is-active {
    color: #00C896;
}

::v-deep .el-tabs__nav-wrap::after {
    background: #1A3A3F;
}

::v-deep .el-table {
    background: #0F1A1D;
}

::v-deep .el-table th {
    background: rgba(0, 200, 150, 0.08) !important;
    color: #00C896 !important;
    font-size: 12px;
    border-bottom: 1px solid #1A3A3F;
}

::v-deep .el-table td {
    background: #0F1A1D !important;
    color: #B8C5C7;
    border-bottom: 1px solid rgba(26, 58, 63, 0.5);
    font-size: 12px;
}

::v-deep .el-table tr:hover td {
    background: inherit !important;
    border-top: 1px solid #00C896 !important;
    border-bottom: 1px solid #00C896 !important;
    color: inherit !important;
}

::v-deep .el-button {
    background: rgba(0, 200, 150, 0.1);
    border-color: #00C896;
    color: #00C896;

    &:hover {
        background: rgba(0, 200, 150, 0.2);
    }
}

::v-deep .el-date-editor .el-input__inner {
    background: #0F1A1D !important;
    border-color: #1A3A3F !important;
    color: #B8C5C7 !important;
}

.publish-btn {
    margin-left: 8px;
    height: 34px;
    padding: 0 20px;
    background: rgba(0, 200, 150, 0.2);
    border: 1px solid #00C896;
    border-radius: 6px;
    color: #00C896;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.2s;

    &:hover {
        background: rgba(0, 200, 150, 0.4);
    }
}

::v-deep .del-btn {
    background: rgba(255, 59, 48, 0.08) !important;
    border-color: #FF3B30 !important;
    color: #FF3B30 !important;
    margin-left: 6px;

    &:hover {
        background: rgba(255, 59, 48, 0.18) !important;
    }
}

::v-deep .warn-admin-dialog {
    background: #0F1A1D;
    border: 1px solid #1A3A3F;
    border-radius: 10px;

    .el-dialog__header {
        border-bottom: 1px solid #1A3A3F;

        .el-dialog__title {
            color: #FFFFFF;
            font-size: 15px;
            font-weight: bold;
        }

        .el-dialog__headerbtn .el-dialog__close {
            color: #869698;
        }
    }

    .el-dialog__body {
        padding: 20px 24px 10px;
    }

    .el-form-item__label {
        color: #B8C5C7;
        font-size: 13px;
    }

    .el-input__inner,
    .el-textarea__inner {
        background: #0A1214 !important;
        border-color: #1A3A3F !important;
        color: #FFFFFF !important;
    }

    .el-select .el-input__inner {
        background: #0A1214 !important;
    }

    .el-dialog__footer {
        border-top: 1px solid #1A3A3F;
        padding: 12px 24px;
    }

    .el-button {
        background: rgba(0, 200, 150, 0.08);
        border-color: #1A3A3F;
        color: #B8C5C7;

        &:hover {
            border-color: #00C896;
            color: #00C896;
        }
    }

    .confirm-btn {
        background: rgba(0, 200, 150, 0.2);
        border-color: #00C896;
        color: #00C896;

        &:hover {
            background: rgba(0, 200, 150, 0.35);
        }
    }

    .danger-btn {
        background: rgba(255, 59, 48, 0.12);
        border-color: #FF3B30;
        color: #FF3B30;

        &:hover {
            background: rgba(255, 59, 48, 0.25);
        }
    }
}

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

    &:hover {
        border-color: #00C896;
    }

    .upload-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;

        .upload-icon {
            font-size: 28px;
        }

        p {
            margin: 4px 0 0;
            font-size: 13px;
            color: #B8C5C7;
        }

        .upload-hint {
            font-size: 11px;
            color: #869698;
        }
    }

    .upload-selected {
        display: flex;
        align-items: center;
        gap: 10px;
        color: #00C896;
        font-size: 13px;

        .remove-file {
            color: #FF3B30;
            cursor: pointer;

            &:hover {
                opacity: 0.7;
            }
        }
    }
}

.confirm-body {
    text-align: center;
    padding: 8px 0 16px;

    .warn-icon {
        font-size: 36px;
        display: block;
        margin-bottom: 10px;
    }

    p {
        margin: 6px 0;
        color: #FFFFFF;
        font-size: 14px;
    }

    .confirm-sub {
        color: #B8C5C7;
        font-size: 13px;
    }

    .confirm-warn {
        color: #FF3B30;
        font-size: 12px;
        margin-top: 10px;
    }
}
</style>
