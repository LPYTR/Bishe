<template>
  <div>
    <el-tabs v-model="activeIndex">
      <el-tab-pane
        v-for="(item, index) in Circle"
        :key="index"
        :label="item.name"
        :name="index.toString()"
      >
      </el-tab-pane>
    </el-tabs>
    <!-- 闭环率 -->
    <div class="select" v-if="activeIndex === '1'">
      <!-- 开始日期 -->
      <el-date-picker
        v-if="activeIndex === '1'"
        v-model="beginTime"
        type="datetime"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
        placeholder="请选择开始日期"
      >
      </el-date-picker>
      <!-- 结束日期 -->
      <el-date-picker
        v-if="activeIndex === '1'"
        v-model="endTime"
        type="datetime"
        format="yyyy-MM-dd"
        value-format="yyyy-MM-dd"
        placeholder="请选择结束日期"
        style="margin: 0 20px"
      >
      </el-date-picker>
      <!-- 区县 -->
      <el-select placeholder="县(区)" v-model="area" style="margin-right: 20px">
        <el-option
          v-for="item in areaOptions"
          :key="item.value"
          :label="item.value"
          :value="item.value"
        >
        </el-option>
      </el-select>
      <button @click="getHms(area, formattedBeginTime, formattedEndTime)">
        查询
      </button>
    </div>
    <!-- 表格 -->
    <div class="content" v-if="activeIndex === '1'">
      <div class="data">
        <el-table
          stripe
          ref="filterTable"
          :data="tableData"
          style="width: 100%"
          height="100%"
          :header-cell-style="headerCellStyle"
          :cell-style="cellStyle"
          :row-style="rowStyle"
        >
          <el-table-column prop="product_time" label="时间" align="center">
          </el-table-column>
          <el-table-column prop="product_area" label="地区" align="center">
          </el-table-column>
          <el-table-column prop="itt30" label="半小时回执" align="center">
          </el-table-column>
          <el-table-column prop="itt120" label="2小时回执" align="center">
          </el-table-column>
          <el-table-column prop="confirmed" label="已确认数量" align="center">
          </el-table-column>
          <el-table-column prop="total" label="回执总数" align="center">
          </el-table-column>
          <el-table-column prop="now" label="截至当前回执数" align="center">
          </el-table-column>
          <template slot="empty">
            <div>当前时间段内暂无数据</div>
          </template>
        </el-table>
      </div>
    </div>
    <!-- 回执 -->
    <div v-if="activeIndex === '0'">
      <div class="select" v-if="!clickDetail">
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
        <button @click="search(formattedBeginTime, formattedEndTime)">
          查询
        </button>
      </div>
      <div class="content" v-if="activeIndex === '0'">
        <div class="data">
          <el-table
            v-if="!clickDetail"
            stripe
            ref="filterTable"
            :data="tableData2"
            style="width: 99%"
            height="70vh"
            :header-cell-style="headerCellStyle"
            :cell-style="cellStyle"
            :row-style="rowStyle"
          >
            <el-table-column prop="productTime" label="发布时间" align="center">
            </el-table-column>
            <el-table-column prop="productType" label="类别" align="center">
            </el-table-column>
            <el-table-column
              prop="productContent"
              label="内容"
              align="center"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column prop="productNumber" label="期数" align="center">
            </el-table-column>
            <el-table-column prop="productArea" label="区域" align="center">
            </el-table-column>
            <el-table-column prop="itt" label="入库时间" align="center">
            </el-table-column>
            <el-table-column prop="productUnit" label="发布单位" align="center">
            </el-table-column>
            <el-table-column label="详情" align="center"
              ><template slot-scope="scope">
                <el-button
                  @click="
                    getDetail(
                      scope.row.productId,
                      scope.row.productClass,
                      scope.row.productArea
                    )
                  "
                  >点击获取详情</el-button
                >
              </template>
            </el-table-column>
            <template slot="empty">
              <div>当前时间段内暂无数据</div>
            </template>
          </el-table>
          <!-- 详情 -->
          <div v-if="clickDetail">
            <button class="return" @click="returnPage">返回上一页</button>
            <el-table
              stripe
              :data="tableData3"
              style="width: 100%"
              height="75vh"
              :header-cell-style="headerCellStyle"
              :cell-style="cellStyle"
              :row-style="rowStyle"
            >
              <el-table-column prop="name" label="姓名" align="center">
              </el-table-column>
              <el-table-column prop="duty" label="职责" align="center">
              </el-table-column>
              <el-table-column prop="tel" label="电话号码" align="center">
              </el-table-column>
              <el-table-column prop="town" label="区域" align="center">
              </el-table-column>
              <el-table-column prop="village" label="乡镇" align="center">
              </el-table-column>
              <el-table-column prop="type" label="类型" align="center">
              </el-table-column>
              <el-table-column prop="sgroup" label="行业" align="center">
              </el-table-column>
              <el-table-column prop="unit" label="单位" align="center">
              </el-table-column>
              <el-table-column
                prop="confirmTime"
                label="确认时间"
                align="center"
                :formatter="format" 
              >
              </el-table-column>
              <el-table-column
                prop="confirmType"
                label="确认方式"
                align="center"
                :formatter="format" 
              >
              </el-table-column>
              <template slot="empty">
                <div>当前时间段内暂无数据</div>
              </template>
            </el-table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
import axios from "axios";
export default {
  data() {
    return {
      activeIndex: 0,
      tableData: [],
      tableData2: [],
      tableData3: [],
      beginTime: null,
      endTime: null,
      Circle: [{ name: "文旅预警回执" }, { name: "闭环率统计" }],
      // 地区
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
      total: null,
      clickDetail: false,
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
    format(row, column, cellValue) {  
      if (!cellValue) {  
        return 'XXX';  
      }  
      return cellValue;  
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
        height: "50px",
      };
    },

    getHms(countyName, beginTime, endTime) {
      axios
        .get("https://small.yaqxj.com.cn/yaqxfw/productInfo/getRate", {
          params: {
            type: "文旅预警",
            countyName: countyName ? countyName : "雅安",
            beginTime: beginTime ? beginTime : this.beginDefault(),
            endTime: endTime ? endTime : this.endDefault(),
          },
        })
        .then((res) => {
          //console.log(res);
          this.tableData = res.data.data;
        })
        .catch((error) => {
          console.error("请求失败:", error);
        });
    },
    getUrl(fileName) {
      axios
        .get("https://small.yaqxj.com.cn/yaqxfw/pdf/getUrl", {
          params: {
            fileName: fileName,
          },
        })
        .then((res) => {
          //console.log(res.data.data);
          window.open(res.data.data);
        })
        .catch((error) => {
          console.error("请求失败:", error);
        });
    },
    search(beginTime, endTime) {
      const queryParams = {
        countyName: "雅安",
        type: "文旅预警",
        beginTime: beginTime ? beginTime : this.beginDefault(),
        endTime: endTime ? endTime : this.endDefault(),
      };
      //console.log("queryParams", queryParams);
      axios
        .get("https://small.yaqxj.com.cn/yaqxfw/productInfo/getList", {
          params: queryParams,
        })
        .then((res) => {
          console.log(res.data.data);
          this.tableData2 = res.data.data;
        })
        .catch((error) => {
          console.error("请求失败:", error);
        });
    },
    getDetail(id, type, area) {
      this.clickDetail = true;
      const Params = {
        productId: id,
        type: "文旅场所",
        county: area,
      };
      axios
        .post(
          "https://small.yaqxj.com.cn/yaqxfw/disaster/ground/detail",
          null,
          {
            params: Params,
          }
        )
        .then((res) => {
          //console.log(res);
          this.tableData3 = res.data.data.List;
          this.total = res.data.data.confirmedNum;
        });
    },
    returnPage(){
      this.clickDetail = false;
      this.getHms(this.area, this.formattedBeginTime, this.formattedEndTime)
    }
  },
  created() {
    this.beginTime = new Date(this.beginDefault());
    this.endTime = new Date(this.endDefault());
  },
  mounted() {
    //this.getHms();
    this.search();
  },
  watch: {  
    activeIndex(newVal) {  
      if (newVal === '0') {  
        this.getHms(this.area, this.formattedBeginTime, this.formattedEndTime);  
      }  
    }  
  }, 
};
</script>
<style lang="scss" scoped>
$primary: #00C896;
$bg-panel: #0F1A1D;
$border-base: #1A3A3F;
$text-sub: #B8C5C7;

.return {
  width: auto;
  margin-bottom: 12px;
  padding: 6px 16px;
  border-radius: 6px;
  background: rgba(0,200,150,0.12);
  border: 1px solid $primary;
  color: $primary;
  cursor: pointer;
  font-size: 13px;
  transition: background 0.2s;
  &:hover { background: rgba(0,200,150,0.25); }
}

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
    background: rgba(0,200,150,0.12);
    border: 1px solid $primary;
    border-radius: 6px;
    color: $primary;
    font-size: 13px;
    cursor: pointer;
    transition: background 0.2s;
    &:hover { background: rgba(0,200,150,0.25); }
  }
}

.content {
  width: 100%;
  .data { width: 100%; height: 69vh; }
}

::v-deep .el-tabs__item { color: $text-sub; &:hover { color: $primary; } }
::v-deep .el-tabs__active-bar { background-color: $primary; }
::v-deep .el-tabs__item.is-active { color: $primary; }
::v-deep .el-tabs__nav-wrap::after { background: $border-base; }
::v-deep .el-table { background: $bg-panel; }
::v-deep .el-table th {
  background: rgba(0,200,150,0.08) !important;
  color: $primary !important;
  font-size: 12px;
  border-bottom: 1px solid $border-base;
}
::v-deep .el-table td {
  background: $bg-panel !important;
  color: $text-sub;
  border-bottom: 1px solid rgba(26,58,63,0.5);
  font-size: 12px;
}
::v-deep .el-table tr:hover td { background: inherit !important; border-top: 1px solid #00C896 !important; border-bottom: 1px solid #00C896 !important; color: inherit !important; }
::v-deep .el-button {
  background: rgba(0,200,150,0.1);
  border-color: $primary;
  color: $primary;
  &:hover { background: rgba(0,200,150,0.2); }
}
::v-deep .el-date-editor .el-input__inner {
  background: $bg-panel !important;
  border-color: $border-base !important;
  color: $text-sub !important;
}
::v-deep .el-select .el-input__inner {
  background: $bg-panel !important;
  border-color: $border-base !important;
  color: $text-sub !important;
}
</style>
