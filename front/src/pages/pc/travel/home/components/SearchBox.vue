<template>
  <div class="search">
    <!-- 区县 -->
    <el-select placeholder="县(区)" v-model="localArea" @change="areaChange">
      <el-option
        v-for="item in areaOptions"
        :key="item.value"
        :label="item.value"
        :value="item.value"
      >
      </el-option>
    </el-select>
    <!-- 景区名称 -->
    <el-select
      slot="prepend"
      placeholder="景区名称"
      style="margin: 0 20px;"
      v-model="localSpot"
      @change="spotChange"
    >
      <el-option
        v-for="item in spotOptions"
        :key="item.scenicName"
        :label="item.scenicName"
        :value="item.scenicName"
      >
      </el-option>
    </el-select>
    <!-- 搜索 -->
    <el-input placeholder="请输入关键词" class="input-with-select" v-model="localSearch">
      <el-button
        slot="append"
        icon="el-icon-search"
        style="color:#208fa1;background-color:transparent"
        @click="searchSpot"
      ></el-button>
    </el-input>
  </div>
</template>

<script>
export default {
  name: 'SearchBox',
  props: {
    area: {
      type: String,
      default: ''
    },
    areaOptions: {
      type: Array,
      default: () => []
    },
    spot: {
      type: String,
      default: ''
    },
    spotOptions: {
      type: Array,
      default: () => []
    },
    search: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      localArea: this.area,
      localSpot: this.spot,
      localSearch: this.search
    }
  },
  watch: {
    area(val) {
      this.localArea = val
    },
    spot(val) {
      this.localSpot = val
    },
    search(val) {
      this.localSearch = val
    }
  },
  methods: {
    areaChange(val) {
      this.$emit('update:area', val)
      this.$emit('areaChange', val)
    },
    spotChange(val) {
      this.$emit('update:spot', val)
      this.$emit('spotChange', val)
    },
    searchSpot() {
      this.$emit('update:search', this.localSearch)
      this.$emit('searchSpot', this.localSearch)
    }
  }
}
</script>

<style lang="scss" scoped>
$primary: #00C896;
$border-base: #1A3A3F;
$text-sub: #B8C5C7;

.search {
  margin: 0 auto;
  width: 100%;
  height: 5%;
  min-height: 36px;
  display: flex;
  justify-content: center;
  align-items: center;
  box-sizing: border-box;
  padding: 0 4px;
  gap: 8px;
}

:deep(.el-input__inner) {
  background-color: rgba(15,26,29,0.9) !important;
  border-color: $border-base !important;
  color: $text-sub !important;
  border-radius: 6px;
  &:focus {
    border-color: $primary !important;
    box-shadow: 0 0 6px rgba(0,200,150,0.25);
  }
}

:deep(.el-input-group__append) {
  background-color: rgba(0,200,150,0.15) !important;
  border-color: $border-base !important;
  &:hover { background-color: rgba(0,200,150,0.3) !important; }
}

:deep(.el-select .el-input__inner) {
  border-radius: 6px;
}
</style>
