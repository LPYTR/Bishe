<template>
  <div class="container">
    <div class="left">
      <div>
        <span
          v-for="item in menuItems"
          :key="item.path"
          @click="navigateTo(item.path)"
          :class="{ 'active-border': isActiveRoute(item.path) }"
        >
          {{ item.name }}
        </span>
      </div>
    </div>
    <div class="right">
      <transition name="fade" mode="out-in">
        <router-view></router-view>
      </transition>
    </div>
  </div>
</template>

<script>
export default {
  name: 'monitor',
  data() {
    return {
      menuItems: [
        { name: '雨量', path: 'precipitation' },
        { name: '气温', path: 'temperature' },
        { name: '相对湿度', path: 'humidity' },
        { name: '风向风速', path: 'wind' },
        { name: '负氧离子', path: 'negative-ions' },
        { name: '雷达回波', path: 'radar' },
        { name: '景区实景', path: 'scenery' }
      ]
    }
  },
  methods: {
    navigateTo(route) {
      this.$router.push({ path: route })
    },
    isActiveRoute(route) {
      return this.$route.path.includes(route)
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

.container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-around;
  gap: 12px;
  padding: 8px;
  box-sizing: border-box;

  .left {
    width: 14%;
    height: 96%;
    background: $bg-panel;
    border: 1px solid $border-base;
    border-radius: 8px;
    overflow: hidden;

    div {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: stretch;

      span {
        cursor: pointer;
        display: flex;
        justify-content: center;
        align-items: center;
        width: 100%;
        padding: 14px 10px;
        color: $text-sub;
        font-size: 14px;
        border-left: 3px solid transparent;
        border-bottom: 1px solid $border-base;
        transition: all 0.2s;
        box-sizing: border-box;
        letter-spacing: 1px;

        &:hover {
          color: $primary;
          background: rgba(0,200,150,0.05);
        }

        &.active-border {
          color: $primary;
          border-left-color: $primary;
          background: rgba(0,200,150,0.08);
          font-weight: bold;
        }
      }
    }
  }

  .right {
    width: 84%;
    height: 96%;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter,
.fade-leave-to {
  opacity: 0;
}
</style>
