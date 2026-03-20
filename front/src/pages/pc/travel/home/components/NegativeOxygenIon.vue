<template>
  <div class="negativeOxygenIon">
    <div class="title">
      <span>
        <svg
          t="1724838651828"
          class="icon"
          viewBox="0 0 1024 1024"
          version="1.1"
          xmlns="http://www.w3.org/2000/svg"
          p-id="7139"
          width="30"
          height="30"
        >
          <path
            d="M112.813559 251.661017m-112.813559 0a112.813559 112.813559 0 1 0 225.627119 0 112.813559 112.813559 0 1 0-225.627119 0Z"
            fill="#ffffff"
            p-id="7140"
            data-spm-anchor-id="a313x.search_index.0.i18.575d3a81ZcbH2B"
            class="selected"
          ></path>
          <path
            d="M277.694915 607.457627m-52.067796 0a52.067797 52.067797 0 1 0 104.135593 0 52.067797 52.067797 0 1 0-104.135593 0Z"
            fill="#ffffff"
            p-id="7141"
            data-spm-anchor-id="a313x.search_index.0.i19.575d3a81ZcbH2B"
            class="selected"
          ></path>
          <path
            d="M685.559322 885.152542m-138.847458 0a138.847458 138.847458 0 1 0 277.694916 0 138.847458 138.847458 0 1 0-277.694916 0Z"
            fill="#ffffff"
            p-id="7142"
            data-spm-anchor-id="a313x.search_index.0.i16.575d3a81ZcbH2B"
            class="selected"
          ></path>
          <path
            d="M590.101695 216.949153a234.305085 234.305085 0 1 0 234.305085 234.305084 234.305085 234.305085 0 0 0-234.305085-234.305084z m147.525424 269.016949H442.576271v-69.423729h295.050848zM216.949153 694.237288a121.491525 121.491525 0 1 0 121.491525 121.491526 121.491525 121.491525 0 0 0-121.491525-121.491526z m69.423728 138.847458H147.525424v-34.711865h138.847457zM954.576271 624.813559a69.423729 69.423729 0 1 0 69.423729 69.423729 69.423729 69.423729 0 0 0-69.423729-69.423729z m34.711865 78.101695h-69.423729v-17.355932h69.423729zM798.372881 0a86.779661 86.779661 0 1 0 86.779661 86.779661A86.779661 86.779661 0 0 0 798.372881 0z m52.067797 104.135593H746.305085V69.423729h104.135593z"
            fill="#ffffff"
            p-id="7143"
            data-spm-anchor-id="a313x.search_index.0.i17.575d3a81ZcbH2B"
            class="selected"
          ></path>
        </svg>
        &ensp;负(氧)离子
      </span>
    </div>
    <div class="content">
      <el-table
        :data="tableData"
        ref="table"
        style="width: 100%"
        height="100%"
        :header-cell-style="headerCellStyle"
        :cell-style="cellStyle"
        :row-style="rowStyle"
      >
        <el-table-column prop="tourismName" label="文旅场所" min-width="18%" align="center">
        </el-table-column>
        <el-table-column prop="devicename" label="监测站点" min-width="20%" align="center">
        </el-table-column>
        <el-table-column prop="asa" label="浓度(个/cm³)" min-width="25%" align="center">
        </el-table-column>
        <el-table-column prop="updatedate" label="日期" min-width="28%" align="center">
        </el-table-column>
        <el-table-column prop="degree" label="清新程度" min-width="19%" align="center">
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NegativeOxygenIon',
  props: {
    tableData: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      timer: null
    }
  },
  mounted() {
    this.autoCycle()
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    // 自动滚动
    autoCycle() {
      if (!this.$refs.table) return
      const wrapper = this.$refs.table.bodyWrapper
      this.timer = setInterval(() => {
        // 元素自增距离顶部1像素
        wrapper.scrollTop += 1
        // 判断元素是否滚动到底部(可视高度+距离顶部=整个高度)
        if (wrapper.clientHeight + wrapper.scrollTop == wrapper.scrollHeight) {
          // 重置table距离顶部距离。值=(滚动到底部时，距离顶部的大小) - 整个高度/2
          wrapper.scrollTop = wrapper.scrollTop - wrapper.scrollHeight / 2
        }
      }, 50)
    },
    headerCellStyle() {
      return {
        background: '#000000',
        color: '#fff',
        // opacity: 0.8,
        fontSize: '12px'
      }
    },
    cellStyle() {
      return {
        fontSize: '12px',
        color: '#fff',
        // opacity: 0.8,
        background: '#000000'
      }
    },
    rowStyle() {
      return {
        height: '30px',
        color: '#000'
      }
    }
  }
}
</script>

<style lang="scss" scoped>
$primary: #00C896;
$bg-panel: #0F1A1D;
$border-base: #1A3A3F;
$text-main: #FFFFFF;
$text-sub: #B8C5C7;

.negativeOxygenIon {
  width: 100%;
  height: 32%;
  background: $bg-panel;
  border: 1px solid $border-base;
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
    border-left: 3px solid $primary;
    background: rgba(0,200,150,0.06);
    padding: 0 10px;
    box-sizing: border-box;

    span {
      font-size: 14px;
      color: $text-main;
      letter-spacing: 1px;
      font-weight: bold;
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }

  .content {
    width: 100%;
    height: 85%;
    display: flex;
    flex-wrap: wrap;
  }
}

.el-table {
  width: 100%;

  .el-table__header-wrapper table,
  .el-table__body-wrapper table {
    width: 100% !important;
  }

  .el-table__body,
  .el-table__footer,
  .el-table__header {
    table-layout: auto;
  }
}

::v-deep.el-table__body-wrapper::-webkit-scrollbar {
  width: 0;
  border: none;
}

::v-deep .el-table__body-wrapper {
  // 整个滚动条
  &::-webkit-scrollbar {
    width: 0px; // 纵向滚动条的宽度
    background: rgba(213, 215, 220, 0.3);
    border: none;
  }

  // 滚动条轨道
  &::-webkit-scrollbar-track {
    border: none;
  }
}

// --------------------隐藏table gutter列和内容区右侧的空白 start
::v-deep .el-table th.gutter {
  display: none;
  width: 0;
}

::v-deep .el-table colgroup col[name='gutter'] {
  display: none;
  width: 0;
}

// 这个样式不加的话内容哪里会缺一点，估计是因为滚动条哪里缺的没有补上
::v-deep .el-table__body {
  width: 100% !important;
}

// --------------------隐藏table gutter列和内容区右侧的空白 end
</style>
