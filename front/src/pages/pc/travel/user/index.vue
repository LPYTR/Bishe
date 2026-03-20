<template>
    <div class="main">
      <div class="head">
        <el-select v-model="change" placeholder="地质灾害隐患点管理" @change="handleChange">
          <el-option label="地质灾害隐患点管理" value="disaster_manage"></el-option>
          <el-option label="地灾预警回执管理" value="warning_manage"></el-option>
        </el-select>
      </div>
  
      <div>
        <router-view></router-view>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    data() {
      return {
        change: 'disaster_manage'
      };
    },
    methods: {
      handleChange(value) {
        if (value === 'disaster_manage') {
          this.$router.push({ path: 'disaster_manage' });
        } else if (value === 'warning_manage') {
          this.$router.push({ path: 'warning_manage' });
        }
      }
    }
  };
  </script>
  
  <style lang="less" scoped>
.main {
  padding: 16px;
  height: 100%;
  box-sizing: border-box;
}
.head {
  margin-bottom: 16px;
  text-align: center;

  :deep(.el-select .el-input__inner) {
    background: #0F1A1D !important;
    border-color: #1A3A3F !important;
    color: #B8C5C7 !important;
  }
}
</style>
  