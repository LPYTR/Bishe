<template>
  <div class="content">
    <el-select  v-model="area" @change="handleAreaChange" style="width: 200px; margin-bottom: 20px;">
      <el-option
        v-for="item in areaOptions"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      ></el-option>
    </el-select>

  
    <div v-if="selectedImageUrl">
      <img :src="selectedImageUrl" alt="Radar Image" style="width: 100%; max-width: 750px; margin-top: 20px;" />
    </div>
  </div>
</template>

<script>
import Request from "@/api/weather/request";
import { Message } from "element-ui";

export default {
  data() {
    return {
      area: "雷达回波",
      areaOptions: [
        { label: "雷达回波", value: "雷达回波" },
        { label: "回波动图", value: "回波动图" },
        { label: "雨量分布图", value: "雨量分布图" },
      ],
      selectedImageUrl: null, 
      list: [], 
      currentPage: 1,
      pageSize: 13,
      total: 0,
    };
  },
  methods: {
    async fetchData() {
      try {
        const response = await Request.get("/weatherfacts/weatherRadarPic");

        if (response.status === 200) {
          this.list = response.data.data;
          const selectedRadar = this.list.find((item) => item.radarName === this.area);

          if (selectedRadar) {
            this.selectedImageUrl = selectedRadar.minioUrl; 
          } else {
            this.selectedImageUrl = null;
          }
        } else {
          Message.error("请求出错");
        }
      } catch (error) {
        console.error("请求失败", error);
        Message.error("请求失败");
      }
    },


    handleAreaChange(selectedArea) {
      this.area = selectedArea;
      this.fetchData(); 
    },


    handlePageChange(page) {
      this.currentPage = page;
      this.fetchData();
    },

    headerCellStyle() {
      return {
        background: "#0c2340",
        color: "#fff",
      };
    },


    cellStyle() {
      return {
        background: "#05152e",
        color: "#fff",
      };
    },

    rowStyle() {
      return {
        height: "30px",
      };
    },
  },

  watch: {
    area() {
      this.currentPage = 1;
      this.fetchData();
    },
  },

  mounted() {
    this.fetchData();
  },
};
</script>

<style scoped>
.content {
  width: 100%;
  height: 100%;
  padding: 8px;
  box-sizing: border-box;
  text-align: center;
}
:deep(.el-select .el-input__inner) {
  background: #0F1A1D !important;
  border-color: #1A3A3F !important;
  color: #B8C5C7 !important;
}
:deep(img) {
  border: 1px solid #1A3A3F;
  border-radius: 6px;
}
</style>
