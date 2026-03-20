<template>
  <div class="content">
    <div>
      <el-select placeholder="全部" v-model="area" style="width: 200px; margin-bottom: 20px;">
        <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
      </el-select>
      <span style="font-weight: bold;color: white;margin-left: 20px;">雨量实况</span>
      <el-table
        :data="groupData"
        style="width: 100%"
        stripe
        :header-cell-style="headerCellStyle"
        :cell-style="cellStyle"
        :row-style="rowStyle"
        :default-sort="{prop: 'twentyFourHourRainfall', order: 'descending'}"
        max-height="750px"
        v-loading="isLoading"
      >        
        <el-table-column prop="region" label="区县"  min-width="18%" fixed="left"></el-table-column>
        <el-table-column prop="station" label="景区" min-width="30%"></el-table-column>
        <el-table-column prop="precipitation" label="分钟降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="hourlyRainfall" label="1小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="twoHourRainfall" label="2小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="threeHourRainfall" label="3小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="sixHourRainfall" label="6小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="twelveHourRainfall" label="12小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="twentyFourHourRainfall" label="24小时降雨量" min-width="25%" sortable></el-table-column>
        <el-table-column prop="rainLevel" label="降水量级(24小时)" min-width="28%" sortable></el-table-column>
        <el-table-column prop="FortyEightHourRainfall" label="48小时降雨量" min-width="25%" sortable></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import Request from '@/api/weather/request';

export default {
  data() {
    return {
      area: '', 
      areaOptions: [
        { label: '全部', value: '' },
        { label: '宝兴', value: '宝兴' },
        { label: '汉源', value: '汉源' },
        { label: '九龙', value: '九龙' },
        { label: '芦山', value: '芦山' },
        { label: '冕宁', value: '冕宁' },
        { label: '名山', value: '名山' },
        { label: '石棉', value: '石棉' },
        { label: '天全', value: '天全' },
        { label: '荥经', value: '荥经' },
        { label: '雨城', value: '雨城' }
      ],
      groupData: [],
      list: [],
      isLoading: false,  
      Name:[]
    };
  },
  methods: {
    async fetchData() {
      this.isLoading = true; 
      this.groupData = [];
      try {
        const response = await Request.get(`/weatherfacts/actualStatistics`, {
          params: {
            county: this.area, 
            isTravel: true,
            pageNum: 1,
            pageSize: 9999,
          }
        });

        if (response.status === 200) {
          this.list = response.data.rainData.records;
          this.Name =response.data.ScenicData
          console.log(this.list)
          this.Name = response.data.ScenicData.map(item => ({
              region: item.county,
              scenicName:item.scenicName,
              wsId:item.wsId
          }));
          this.groupData = this.list.map(item => {
          const nameItem = this.Name.find(name => name.wsId === item.wsId);
          return {
            region: nameItem ? nameItem.region : item.county, 
            wsId: item.wsId,
            station: nameItem ? nameItem.scenicName : item.wsName, 
            precipitation: item.rainMinute,     // 分钟降雨量
            hourlyRainfall: item.rain1h,        // 1小时降雨量
            twoHourRainfall: item.rain2h,       // 2小时降雨量
            threeHourRainfall: item.rain3h,     // 3小时降雨量
            sixHourRainfall: item.rain6h,       // 6小时降雨量
            twelveHourRainfall: item.rain12h,   // 12小时降雨量
            twentyFourHourRainfall: item.rain24h, // 24小时降雨量
            FortyEightHourRainfall: item.rain48h,  // 48小时降雨量
            rainLevel: item.rainLevel           // 降雨量级
          };
        });
        } else {
          console.log('请求出错');
        }
      } catch (error) {
        console.error('请求失败', error);
      } finally {
        this.isLoading = false; 
      }
    },
    headerCellStyle() {
      return {
        background: "#011A10",
        color: "#fff",
        opacity: 0.8,
      };
    },
    cellStyle({ row, column, rowIndex, columnIndex }) {
  let style = {
    background: "#00371D", 
    color: "#fff",
  };
  

  const rainProps = ['precipitation', 'hourlyRainfall', 'twoHourRainfall', 'threeHourRainfall', 'sixHourRainfall', 'twelveHourRainfall', 'twentyFourHourRainfall', 'FortyEightHourRainfall'];

  if (rainProps.includes(column.property)) {
    const rain = row[column.property];

    if (rain > 0 && rain <= 10) {
      style.color = "#90EE70";  
    } else if (rain > 10 && rain < 25) {
      style.color = "#15852fc7";  
    } else if (rain >= 25 && rain < 50) {
      style.color = "#ADD8E6";  
    } else if (rain >= 50 && rain < 100) {
      style.color = "#00008B";  
    } else if (rain >= 100) {
      style.color = "red"; 
    }
  }

  return style;
},

    rowStyle() {
      return {
        height: "30px",
      };
    },
  },
  watch: {
    area() {
      this.fetchData();
    }
  },
  mounted() {
    this.fetchData();
  }
};
</script>

<style scoped>
.content {
  width: 100%;
  height: 100%;
  padding: 8px;
  box-sizing: border-box;
}

.el-select {
  margin-bottom: 10px;
}

:deep(.el-select .el-input__inner) {
  background: #0F1A1D !important;
  border-color: #1A3A3F !important;
  color: #B8C5C7 !important;
}

:deep(.el-table) {
  background: #0F1A1D;
}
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
:deep(.el-table tr:hover td) {
  background: rgba(0,200,150,0.05) !important;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar) {
  width: 4px;
}
:deep(.el-table__body-wrapper::-webkit-scrollbar-thumb) {
  background: #1A3A3F;
  border-radius: 2px;
}
:deep(.el-loading-mask) {
  background: rgba(10,18,20,0.8);
}

span[style*="color: white"] {
  color: #B8C5C7 !important;
  font-weight: bold;
  font-size: 14px;
  margin-left: 12px;
}
</style>
