<template>
  <div>
    <el-tabs v-model="activetab" @tab-click="handleClick">
      <el-tab-pane
        v-for="(item, index) in many"
        :key="index"
        :label="item.type"
        :name="item.type"
      ></el-tab-pane>
    </el-tabs>
    <span id="time">预报时间:  {{ landscapeData[0].tt }}</span>
    <el-table
      height="73vh"
      :data="landscapeData"
      style="width: 100%"
      :header-cell-style="headerCellStyle"
      :cell-style="cellStyle"
      :row-style="rowStyle"
    >
      <el-table-column prop="scenicName" label="景区名称"> </el-table-column>
      <el-table-column
        :label="dates[0][index] + ' 出现概率'"
        v-for="(percent, index) in percents[0]"
        :key="index"
        >{{ percent }}%
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { reqLandscape } from "@/api/travel/home.js";
export default {
  data() {
    return {
      activetab: "日出",
      many: [
        { type: "日出", id: 1 },
        { type: "日落", id: 2 },
        { type: "云海", id: 3 },
        { type: "星空", id: 4 },
        { type: "雪景", id: 5 },
      ],
      landscapeData: [],
      percents: [],
      dates: [],
    };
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
        background: "#00371D",
        color: "#fff",
      };
    },
    rowStyle() {
      return {
        height: "30px",
      };
    },
    handleClick(tab) {
      this.activetab = tab.name;
      this.getLandscape(this.activetab);
    },
    // 获取气象景观数据
    async getLandscape(type) {
      let res = await reqLandscape({
        jsid: "", //景区编号
        label: this.area, //景区名称
        type: type ? type : this.activetab,
      });

      this.landscapeData = res.list;

      this.percents = res.list.map((item) => {
        const firstPercentItem = item.percentList[0];

        return [
          firstPercentItem.percent1,
          firstPercentItem.percent2,
          firstPercentItem.percent3,
        ];
      });
      this.dates = res.list.map((item) => {
        return item.dateList.map((dateStr) => {
          return dateStr.split(" ")[0];
        });
      });
      console.log(this.dates);
    },
  },
  mounted() {
    this.getLandscape();
  },
};
</script>
<style scoped lang="scss">
::v-deep .el-tabs__item {
  color: #fff;
}
::v-deep .el-tabs__item.is-active {
  color: #7ec580;
}
::v-deep .el-tabs__item:hover {
  color: #7ec580;
  cursor: pointer;
}
::v-deep .el-tabs__active-bar {
  background-color: #7ec580;
}
#landscapeChart {
  margin: 0 auto;
}
#time {
  color: #fff;
  font-size: 20px;
  margin-bottom: 20px;
  display: inline-block;
}
</style>
