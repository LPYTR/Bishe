<template>
  <div class="content">
    <div>
      <el-select placeholder="全部" v-model="area" style="width: 200px; margin-bottom: 20px;">
        <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
      </el-select>
      <span style="font-weight: bold;color: white;margin-left: 20px;">风速实况（m/s）</span>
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
        <el-table-column prop="dqfs" label="当前风速" min-width="25%"></el-table-column>
        <el-table-column prop="zdfs" label="整点风速" min-width="25%"></el-table-column>
        <el-table-column prop="zdjdfs" label="整点极大风速" min-width="25%"></el-table-column>
        <el-table-column prop="dtjdfs" label="当天极大风速" min-width="25%"></el-table-column>
        <el-table-column prop="ztjdfs" label="昨天极大风速" min-width="25%"></el-table-column>
        <el-table-column prop="dtzd" label="前天极大风速" min-width="25%"></el-table-column>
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
      Name: [],
      isLoading: false
    };
  },
  methods: {
    async fetchData() {
      this.isLoading = true;
      this.groupData = [];
      try {
        const response = await Request.get('/weatherfacts/actualStatistics', {
          params: {
            county: this.area,
            isTravel: true,
            pageNum: 1,
            pageSize: 9999
          }
        });
        if (response.status === 200) {
          this.list = response.data.WindData.records;
          this.Name = response.data.ScenicData.map(item => ({
            region: item.county,
            scenicName: item.scenicName,
            wsId: item.wsId
          }));
          this.groupData = this.list.map(item => {
            const nameItem = this.Name.find(name => name.wsId === item.wsId);
            return {
              region: nameItem ? nameItem.region : item.szx,
              wsId: item.wsId,
              station: nameItem ? nameItem.scenicName : item.zm,
              dqfs: item.dqfs,
              zdfs: item.zdfs,
              zdjdfs: item.zdjdfs,
              dtjdfs: item.dtjdfs,
              ztjdfs: item.ztjdfs,
              dtzd: item.dtzd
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
      return { background: '#011A10', color: '#fff', opacity: 0.8 };
    },
    cellStyle({ row, column }) {
      let style = { background: '#00371D', color: '#fff' };
      const windProps = ['dqfs', 'zdfs', 'zdjdfs', 'dtjdfs', 'ztjdfs', 'dtzd'];
      if (windProps.includes(column.property)) {
        const ws = row[column.property];
        if (ws >= 0 && ws <= 0.2) { style.color = '#ADD8E6'; }
        else if (ws > 0.2 && ws <= 1.5) { style.color = '#90EE90'; }
        else if (ws > 1.5 && ws <= 5.4) { style.color = 'rgb(218,214,13)'; }
        else if (ws > 5.4 && ws <= 7.9) { style.color = '#FFA500'; }
        else if (ws > 7.9 && ws <= 10.7) { style.color = '#FF4500'; }
        else if (ws > 10.7 && ws <= 13.8) { style.color = '#B22222'; }
        else if (ws > 13.8) { style.color = '#800080'; }
      }
      return style;
    },
    rowStyle() {
      return { height: '30px' };
    }
  },
  watch: {
    area() { this.fetchData(); }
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
