<template>
  <div class="refinedForecast">
    <div class="title">
      <span>
        <svg t="1724838918472" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="20627" width="30" height="30">
          <path d="M512 64C264.6 64 64 264.6 64 512s200.6 448 448 448 448-200.6 448-448S759.4 64 512 64z m0 820c-205.4 0-372-166.6-372-372s166.6-372 372-372 372 166.6 372 372-166.6 372-372 372z" fill="#ffffff" p-id="20628" />
        </svg>
        &ensp;精细化预报
      </span>
      <span class="spot_title">{{ select_spot?.scenicName }}</span>
      <div>
        <el-select placeholder="24小时预报" v-model="localForecast" style="width: 120px;height:40px" size="small" @change="onForecastChange">
          <el-option v-for="item in forecastOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
        </el-select>
      </div>
    </div>

    <div class="content" v-show="localForecast === '24'">
      <div class="collectTime">
        <span>预报时间:{{ WeatherForecastCollecTime }}</span>
      </div>
      <div id="refinedContent"></div>
    </div>

    <div class="content" v-show="localForecast === '7'">
      <div class="collectTime">
        <span>预报时间:{{ WeatherForecastCollecTime }}</span>
      </div>
      <div class="day7Forecast">
        <table>
          <thead>
            <tr>
              <th>日期</th>
              <th>白天天气预报</th>
              <th>夜晚天气预报</th>
              <th>最高气温(°C)</th>
              <th>最低气温(°C)</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(day, index) in WeatherForecastTable?.date" :key="index">
              <td>{{ day }}</td>
              <td>{{ WeatherForecastTable?.weatherDay[index] }}</td>
              <td>{{ WeatherForecastTable?.weatherNight[index] }}</td>
              <td>{{ WeatherForecastTable?.temperatureHighest[index] }}</td>
              <td>{{ WeatherForecastTable?.temperatureLowest[index] }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'RefinedForecast',
  props: {
    select_spot: { type: Object, default: () => ({}) },
    forecast: { type: String, default: '24' },
    forecastOptions: { type: Array, default: () => [] },
    WeatherForecastCollecTime: { type: String, default: '缺' },
    WeatherForecastTable: { type: Object, default: () => ({}) },
    WeatherForecast: { type: Object, default: () => ({}) }
  },
  data() {
    return {
      localForecast: this.forecast,
      myChart: null,
      resizeHandler: null
    }
  },
  beforeDestroy() {
    if (this.resizeHandler) {
      window.removeEventListener('resize', this.resizeHandler)
    }
    if (this.myChart) {
      this.myChart.dispose()
      this.myChart = null
    }
  },
  watch: {
    forecast(val) {
      this.localForecast = val
    },
    WeatherForecast: {
      handler(val) {
        if (val && this.localForecast === '24') {
          this.$nextTick(() => { this.initBox1Chart('24') })
        }
      },
      deep: true
    }
  },
  methods: {
    onForecastChange(val) {
      this.$emit('update:forecast', val)
      this.$emit('getweatherForecast', this.select_spot.town)
    },
    initBox1Chart(type) {
      if (!this.WeatherForecast || !this.WeatherForecast.rainfall) return

      let rainMax = Math.max(...this.WeatherForecast.rainfall) < 10
        ? 10
        : Math.ceil(Math.max(...this.WeatherForecast.rainfall) / 10) * 10

      let tempMax = Math.max(...this.WeatherForecast.temperature) + 5
      let tempMin = Math.min(...this.WeatherForecast.temperature) >= 0
        ? 0
        : Math.min(...this.WeatherForecast.temperature) - 10

      let chartDom = document.getElementById('refinedContent')
      if (!chartDom) return

      if (!this.myChart) {
        this.myChart = echarts.init(chartDom)
      }

      let option1 = {
        grid: { top: '30px', left: '30px', right: '30px', bottom: '30px' },
        tooltip: { trigger: 'axis' },
        legend: {
          textStyle: { color: 'white' }
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: this.WeatherForecast.date,
          axisLine: { show: false, lineStyle: { color: 'white', type: 'solid' } }
        },
        yAxis: [
          {
            max: rainMax,
            name: '雨量 (mm)',
            position: 'left',
            type: 'value',
            axisLine: { show: true, lineStyle: { color: 'white', type: 'solid' } },
            splitLine: { show: true, lineStyle: { color: 'rgba(255,255,255,0.15)' } }
          },
          {
            max: tempMax,
            min: tempMin,
            name: '气温 (°C)',
            position: 'right',
            type: 'value',
            axisLine: { show: true, lineStyle: { color: 'white', type: 'solid' } },
            splitLine: { show: false }
          }
        ],
        series: [
          {
            name: '雨量',
            type: 'bar',
            data: this.WeatherForecast.rainfall,
            yAxisIndex: 0,
            itemStyle: { color: '#7fd4f5' }
          },
          {
            name: '气温',
            type: 'line',
            data: this.WeatherForecast.temperature,
            yAxisIndex: 1,
            itemStyle: { color: '#f64c4d' }
          }
        ]
      }

      if (type === '24') {
        this.myChart.clear()
        this.myChart.setOption(option1)
      }

      if (!this.resizeHandler) {
        this.resizeHandler = () => { this.myChart && this.myChart.resize() }
        window.addEventListener('resize', this.resizeHandler)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.refinedForecast {
  width: 100%;
  height: 32%;
  background: #0F1A1D;
  border: 1px solid #1A3A3F;
  border-radius: 8px;
  box-sizing: border-box;
  overflow: hidden;
  transition: border-color 0.3s;
  &:hover { border-color: rgba(0,200,150,0.4); }

  .title {
    width: 100%;
    height: 15%;
    min-height: 32px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-left: 3px solid #00C896;
    background: rgba(0,200,150,0.06);
    padding: 0 10px;
    box-sizing: border-box;

    span {
      font-size: 14px;
      color: #FFFFFF;
      letter-spacing: 1px;
      font-weight: bold;
      display: flex;
      align-items: center;
      gap: 6px;
    }
    .spot_title {
      font-size: 12px;
      color: #00C896;
      font-weight: normal;
    }
  }

  .content {
    width: 100%;
    height: 85%;
    display: flex;
    flex-wrap: wrap;

    .collectTime {
      width: 100%;
      height: 10%;
      display: flex;
      justify-content: center;
      align-items: center;
      span { color: #869698; font-size: 12px; }
    }

    #refinedContent {
      width: 100%;
      height: 90%;
      z-index: 999;
    }

    .day7Forecast {
      width: 100%;
      height: 90%;
      overflow-y: auto;
      scrollbar-width: none;
      -ms-overflow-style: none;

      table { width: 100%; border-collapse: collapse; }
      th {
        font-size: 12px;
        padding: 8px 5px;
        text-align: center;
        background: rgba(0,200,150,0.1);
        color: #00C896;
        border-bottom: 1px solid #1A3A3F;
      }
      td {
        padding: 8px 5px;
        text-align: center;
        color: #B8C5C7;
        border-bottom: 1px solid rgba(26,58,63,0.4);
        font-size: 12px;
      }
      tr:hover td { background: rgba(0,200,150,0.05); }
    }
  }
}
</style>
