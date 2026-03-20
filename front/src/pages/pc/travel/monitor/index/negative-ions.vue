<template>
    <div class="content">
        <el-table :data="tableData" style="width: 100%" stripe :header-cell-style="headerCellStyle"
            :cell-style="cellStyle" :row-style="rowStyle" v-loading="loading">
            <el-table-column prop="tourismName" label="文旅场所" min-width="18%" align="center">
            </el-table-column>
            <el-table-column prop="devicename" label="监测站点" min-width="40%" align="center">
            </el-table-column>
            <el-table-column prop="asa" label="实时负（氧）离子浓度(个/cm³)" min-width="30%" align="center">
            </el-table-column>
            <el-table-column prop="updatedate" label="日期" min-width="30%" align="center">
            </el-table-column>
            <el-table-column prop="degree" label="清新程度" min-width="20%" align="center">
            </el-table-column>
        </el-table>
    </div>
</template>

<script>
import axios from "axios";
import { reqNegToken } from "@/api/pc-index";
import { NEGATIVE_ION_MAPPINGS } from "@/pages/pc/travel/home/config/constants";

export default {
    data() {
        return {
            tableData: [],
            loading: false,
        };
    },
    mounted() {
        this.getNegToken();
    },
    methods: {
        async getNegToken() {
            this.loading = true;
            // 修复：统一使用 sessionStorage 存取 token
            if (!sessionStorage.getItem("indexToken")) {
                const res = await reqNegToken("yaanshi");
                sessionStorage.setItem("indexToken", res.data.token);
            }
            this.fetchNegData();
        },
        fetchNegData() {
            axios({
                method: "get",
                url: "http://api.epext.com/api/v2.0/Devices/GetDevicelist?page=1&size=10&devicetype=ynai&sortfield=observetime2&sorttype=desc",
                headers: {
                    Authorization: "Bearer " + sessionStorage.getItem("indexToken"),
                },
            })
                .then((res) => {
                    const data = JSON.parse(res.data.data);
                    data.forEach((item) => {
                        let { asa, devicename, updatedate } = item;
                        // 过滤无效数据
                        if (asa > 9000 || asa < 100) return;

                        let tourismName;
                        // 使用统一常量映射，替代重复 if-else
                        if (NEGATIVE_ION_MAPPINGS[devicename]) {
                            tourismName = NEGATIVE_ION_MAPPINGS[devicename].tourismName;
                            devicename = NEGATIVE_ION_MAPPINGS[devicename].devicename;
                        }

                        updatedate = this.formatDateToHourString(updatedate);

                        let degree = "";
                        if (asa >= 1200) {
                            degree = "空气清新";
                        } else if (asa >= 500) {
                            degree = "空气较清新";
                        } else if (asa >= 100) {
                            degree = "空气一般";
                        } else {
                            degree = "空气不够清新";
                        }
                        this.tableData.push({ tourismName, asa, devicename, updatedate, degree });
                    });
                })
                .finally(() => {
                    this.loading = false;
                });
        },
        formatDateToHourString(dateString) {
            const datePart = dateString.split("T")[0];
            const hourPart = dateString.split("T")[1].split(":")[0] + "时";
            return datePart + " " + hourPart;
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
    },
};
</script>

<style scoped>
.content {
    width: 100%;
    height: 100%;
    padding: 8px;
    box-sizing: border-box;
}
:deep(.el-table) { background: #0F1A1D; }
:deep(.el-table th) {
    background: rgba(0,200,150,0.08) !important;
    color: #00C896 !important;
    font-size: 12px;
    border-bottom: 1px solid #1A3A3F;
}
:deep(.el-table td) {
    background: #0F1A1D !important;
    color: #B8C5C7;
    border-bottom: 1px solid rgba(26,58,63,0.5);
    font-size: 12px;
}
:deep(.el-table tr:hover td) { background: rgba(0,200,150,0.05) !important; }
</style>
