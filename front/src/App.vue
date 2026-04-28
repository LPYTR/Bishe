<template>
    <div id="app">
        <router-view />
    </div>
</template>

<script>
export default {
    name: 'App',
    mounted() {
        // this.init()
    },
    methods: {
        init() {
            this.forceLandscapeScreenHandle()
            this.onWindowSizeChanged()
        },
        forceLandscapeScreenHandle() {
            const body = document.getElementsByTagName('body')[0];
            const html = document.getElementsByTagName('html')[0];
            const width = html.clientWidth;
            const height = html.clientHeight;
            const max = width > height ? width : height;
            const min = width > height ? height : width;
            body.style.width = max + "px";
            body.style.height = min + "px";
        },
        onWindowSizeChanged() {
            window.addEventListener("resize", this.forceLandscapeScreenHandle)
        }
    },
}
</script>

<style>
html,
body,
#app {

    min-width: 1800px;
    width: 100%;
    height: 100vh;
    min-height: 100vh;
    /* 根节点固定为一屏高度，避免页面级 y 轴滚动条 */
    overflow-y: hidden;
    margin: 0;
}

@media screen and (orientation: portrait) {

    /*竖屏样式*/
    body {
        transform-origin: 0 0;
        transform: scale(0.22);
        /* 等比例缩小 */

        /* transform: scaleX(0.39) scaleY(0.47) rotateZ(90deg) translateY(-100%); */
    }
}
</style>