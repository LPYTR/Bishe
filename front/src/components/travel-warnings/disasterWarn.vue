<template>
  <div>
    <!-- 气象预警 -->
    <div v-if="!clickDetail">
      <el-tabs
        v-model="activeName"
        @tab-click="getWarn(activeName)"
        class="warnTab"
      >
        <el-tab-pane
          v-for="item in tabClass"
          :key="item.id"
          :label="item.name"
          :name="item.name"
        >
        </el-tab-pane>
      </el-tabs>
      <!-- 开始日期 -->
      <el-date-picker
        v-model="beginTime"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
        type="date"
        :placeholder="this.beginDefault()"
      >
      </el-date-picker>
      <!-- 结束日期 -->
      <el-date-picker
        v-model="endTime"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
        type="date"
        :placeholder="this.endDefault()"
        style="margin: 0 20px"
      >
      </el-date-picker>
             <!-- 区县 -->
             <el-select
          placeholder="县(区)"
          v-model="area"
          style="margin-right: 20px"
        >
          <el-option
            v-for="item in areaOptions"
            :key="item.value"
            :label="item.value"
            :value="item.value"
          >
          </el-option>
        </el-select>
      <button
        @click="getWarn(activeName, area,formattedBeginTime, formattedEndTime)"
        class="search"
      >
        查询
      </button>
      <el-table
        height="72vh"
        :data="tableData"
        style="width: 100%; margin-top: 15px; text-align: center"
        stripe
        :header-cell-style="headerCellStyle"
        :cell-style="cellStyle"
        :row-style="rowStyle"
      >
        <el-table-column prop="" label="图标" v-if="hasImg">
          <!-- 图标 -->
          <template slot-scope="scope">
            <img :src="scope.row.url" style="height: 100px" />
          </template>
        </el-table-column>
        <el-table-column prop="actionName" label="状态">
          <template slot-scope="scope">
            <span
              :style="{ color: scope.row.actionName === '预警中' ? 'red' : '' }"
            >
              {{ scope.row.actionName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="alarmName" label="气象灾害类别"> </el-table-column>
        <el-table-column prop="fileId" label="期数"> </el-table-column>
        <el-table-column prop="fullName" label="产品名称"> </el-table-column>
        <el-table-column prop="countySign" label="发布单位"
          >雅安市气象台
        </el-table-column>
        <el-table-column prop="fileTime" label="发布时间"> </el-table-column>
        <el-table-column prop="content" label="查看更多"
          ><template slot-scope="scope">
            <el-button @click="getDetail(scope.row.id)">点击获取详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!-- 详情 -->
    <div v-if="clickDetail">
      <button class="returnButton" @click="returnPage">返回上一页</button>
      <el-table
        height="80vh"
        :data="detailData"
        style="width: 100%; margin-bottom: 20px; text-align: center"
        stripe
        :header-cell-style="headerCellStyle"
        :cell-style="cellStyle"
        :row-style="rowStyle"
      >
      <el-table-column prop="actionName" label="状态">
          <template slot-scope="scope">
            <span
              :style="{ color: scope.row.actionName === '预警中' ? 'red' : '' }"
            >
              {{ scope.row.actionName }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="产品id"> </el-table-column>
        <el-table-column prop="fileFtpName" label="文件名"> </el-table-column>
        <el-table-column prop="fullName" label="预警名称"> </el-table-column>
        <el-table-column prop="countySign" label="发布单位"
          >雅安市气象台
        </el-table-column>
        <el-table-column prop="insertTime" label="时间"> </el-table-column>
        <el-table-column label="访问链接" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-button
              ><a :href="scope.row.minioUrl" target="_blank"
                >点击查看</a
              ></el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script>
import axios from "axios";
export default {
  data() {
    return {
      activeName: "气象灾害预警",
      tabClass: [{ name: "气象灾害预警" }, { name: "气象灾害预警信号" }],
      tableData: [],
      detailData: [],
      clickDetail: false,
      beginTime: "",
      endTime: "",
      hasImg: true,
      area: "雅安",
      // 地区选择器
      areaOptions: [
        {
          value: "雅安",
        },
        {
          value: "雨城",
        },
        {
          value: "经开",
        },
        {
          value: "名山",
        },
        {
          value: "天全",
        },
        {
          value: "芦山",
        },
        {
          value: "宝兴",
        },
        {
          value: "荥经",
        },
        {
          value: "汉源",
        },
        {
          value: "石棉",
        },
      ],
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
    headerCellStyle() {
      return {
        background: "#011A10",
        color: "#00C896",
        opacity: 0.8,
      };
    },
    cellStyle() {
      return {
        background: "#0F1A1D",
        color: "#B8C5C7",
      };
    },
    rowStyle() {
      return {
        height: "30px",
      };
    },
    returnPage() {
      this.clickDetail = false;
      this.getWarn(this.activeName);
    },
    getWarn(name,county, beginTime, endTime) {
      axios
        .get("https://small.yaqxj.com.cn/yaqxfw/alarmList/getAlarmList", {
          params: {
            name: name,
            county: county ? county : "雅安",
            beginTime: beginTime ? beginTime : this.beginDefault(),
            endTime: endTime ? endTime : this.endDefault(),
          },
        })
        .then((res) => {
          this.tableData = res.data.data;
          if (name === "预警") {
            this.hasImg = false;
          } else {
            this.hasImg = true;
          }
          //console.log(this.tableData);
        });
    },
    getDetail(id) {
      this.clickDetail = true;
      axios
        .get("https://small.yaqxj.com.cn/yaqxfw/alarmList/getAlarmFileList", {
          params: {
            id: id,
          },
        })
        .then((res) => {
          this.detailData = Object.keys(res.data.data).map((key) => ({
            key,
            value: res.data.data[key],
          }));
          this.detailData = [res.data.data];
          //console.log(this.detailData);
        });
    },
  },
  mounted() {
    this.getWarn("预警");
  },
};
</script>
<style>
a {
  text-decoration: none;
  color: #00C896;
}
.returnButton {
  width: auto;
  margin-bottom: 12px;
  padding: 6px 16px;
  border-radius: 6px;
  background: rgba(0,200,150,0.12);
  border: 1px solid #00C896;
  color: #00C896;
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
}
.returnButton:hover { background: rgba(0,200,150,0.25); }
.search {
  height: 34px;
  padding: 0 20px;
  background: rgba(0,200,150,0.12);
  border: 1px solid #00C896;
  border-radius: 6px;
  color: #00C896;
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
}
.search:hover { background: rgba(0,200,150,0.25); }
.el-table { background: #0F1A1D; }
.el-table th {
  background: rgba(0,200,150,0.08) !important;
  color: #00C896 !important;
  font-size: 12px;
  border-bottom: 1px solid #1A3A3F;
}
.el-table td {
  background: #0F1A1D !important;
  color: #B8C5C7;
  border-bottom: 1px solid rgba(26,58,63,0.5);
  font-size: 12px;
}
</style>