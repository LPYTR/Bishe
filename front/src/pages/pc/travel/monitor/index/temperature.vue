<template>
  <div class="content">
    <div>
      <el-select placeholder="全部" v-model="area" style="width: 200px; margin-bottom: 20px;">
        <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
      </el-select>
      <span style="font-weight: bold;color: white;margin-left: 20px;">气温实况（℃）</span>
      <el-table
        :data="groupData"
        style="width: 100%"
        stripe
        :header-cell-style="headerCellStyle"
        :cell-style="cellStyle"
        :row-style="rowStyle"
        max-height="750px"
        v-loading="isLoading"
      >
        <el-table-column prop="region" label="区县" fixed="left" min-width="18%"></el-table-column>
        <el-table-column prop="station" label="景区" min-width="35%"></el-table-column>
        <el-table-column prop="dqqw" label="当前气温" min-width="25%"></el-table-column>
        <el-table-column prop="zdqw" label="整点气温" min-width="25%"></el-table-column>
        <el-table-column prop="dtzg" label="当天最高" min-width="25%"></el-table-column>
        <el-table-column prop="ztzg" label="昨天最高" min-width="25%"></el-table-column>
        <el-table-column prop="qtzg" label="前天最高" min-width="25%"></el-table-column>
        <el-table-column prop="dtzd" label="当天最低" min-width="25%"></el-table-column>
        <el-table-column prop="ztzd" label="昨天最低" min-width="25%"></el-table-column>
        <el-table-column prop="qtzd" label="前天最低" min-width="25%"></el-table-column>
        <el-table-column prop="dtpj" label="当天平均" min-width="25%"></el-table-column>
        <el-table-column prop="ztpj" label="昨天平均" min-width="25%"></el-table-column>
        <el-table-column prop="qtpj" label="前天平均" min-width="25%"></el-table-column>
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
          this.list = response.data.temperatureData.records;
          this.Name =response.data.ScenicData
          console.log(this.list)
          this.Name = response.data.ScenicData.map(item => ({
              region: item.county,
              scenicName:item.scenicName,
              wsId:item.wsId
          }));
          this.groupData = this.list.map(item => {
              const nameItem = this.Name.find(name => name.wsId === item.wsId);
              return{
              region: nameItem ? nameItem.region : item.szx, 
              wsId: item.wsId,
              station: nameItem ? nameItem.scenicName : item.zm, 
              dqqw:item.dqqw,
              dtpj:item.dtpj,
              dtzd:item.dtzd,
              dtzg:item.dtzg,
              qtpj:item.qtpj,
              qtzd:item.qtzd,
              qtzg:item.qtzg,
              ztpj:item.ztpj,
              ztzd:item.ztzd,
              ztzg:item.ztzg,
              zdqw:item.zdqw
          }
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
  
  
  const tempProps = ['dqqw', 'zdqw', 'dtzg', 'ztzg', 'qtzg', 'dtzd', 'ztzd', 'qtzd', 'dtpj', 'ztpj', 'qtpj'];

  if (tempProps.includes(column.property)) {
    const temp = row[column.property];

    if (temp > 35 && temp < 37) {
      style.color = "rgb(229, 190, 19, 0.779)";  
    } else if (temp >= 37 && temp < 40) {
      style.color = "orange";  
    } else if (temp >= 40) {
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
.el-table {
  table-layout: auto;
}
:deep(.el-select .el-input__inner) {
  background: #0F1A1D !important;
  border-color: #1A3A3F !important;
  color: #B8C5C7 !important;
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
