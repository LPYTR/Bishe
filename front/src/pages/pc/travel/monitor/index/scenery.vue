<template>
    <div class="container">
        <div v-for="(url, index) in limitedPlayUrl" :key="index" class="video-container">
            <video ref="videoPlayer" :id="'video_' + index" controls></video>
            <div class="video-name">{{ citChannelname[index] }}</div>
        </div>
    </div>
</template>

<script>
import axios from "axios";
import flvjs from "flv.js";

export default {
    data() {
        return {
            Data: [],
            orgIds: [],
            playUrl: [],
            citChannelname: [],
            maxVideos: 9
        };
    },
    computed: {
        limitedPlayUrl() {
            return this.playUrl.slice(0, this.maxVideos);
        }
    },
    mounted() {
        this.fetchData();
        console.error = function () { };
    },
    methods: {
        fetchData() {
            axios({
                method: "get",
                url: "https://small.yaqxj.com.cn/yaqxfw/api/v3/channel/listByOrgId",
            })
                .then((res) => {
                    this.Data = res.data.data;
                    this.orgIds = this.Data.map(item => item.citId);
                    console.log(this.Data);

                    this.Data.forEach(item => {
                        this.getData(item.citId, item.natType, item.transType);
                    });
                })
                .catch((error) => {
                    console.error(error);
                });
        },
        getData(orgId, natType, transType) {
            axios({
                method: "get",
                url: "https://small.yaqxj.com.cn/yaqxfw/api/v3/channel/RealTimeVideo",
                params: {
                    natType: 1,
                    transType: 4,
                    orgId: orgId,
                }
            })
                .then((res) => {
                    const url = res.data.data.playUrl;
                    const name = res.data.data.citChannelname;
                    this.playUrl.push(url);
                    this.citChannelname.push(name);
                    this.$nextTick(() => {
                        this.initFlvPlayer(url, this.playUrl.length - 1);
                    });
                })
                .catch((error) => {
                    console.error(error);
                });
        },
        initFlvPlayer(url, index) {
            if (flvjs.isSupported()) {
                const videoElement = this.$refs.videoPlayer[index];
                const flvPlayer = flvjs.createPlayer({
                    type: 'flv',
                    url: url
                });
                flvPlayer.attachMediaElement(videoElement);
                flvPlayer.load();
                flvPlayer.on(flvjs.Events.ERROR, (errType, errDetail) => {
                    if (errType === 'demuxError' && errDetail === 'CodecUnsupported') {
                        return;
                    }
                    console.error(`Error type: ${errType}, Details: ${errDetail}`);
                });
            } else {
                console.error('FLV.js is not supported in this browser.');
            }
        }

    }
};
</script>

<style lang="scss" scoped>
.container {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    max-height: 100vh;
    overflow-y: auto;
    padding: 12px;
    background: #0A1214;
    &::-webkit-scrollbar { width: 4px; }
    &::-webkit-scrollbar-thumb { background: #1A3A3F; border-radius: 2px; }
}

.video-container {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    background: #0F1A1D;
    border: 1px solid #1A3A3F;
    border-radius: 8px;
    overflow: hidden;
    transition: border-color 0.3s;
    &:hover { border-color: rgba(0,200,150,0.4); }
}

video {
    width: 100%;
    max-width: 100%;
}

.video-name {
    margin-top: 6px;
    padding: 6px 0;
    font-size: 13px;
    color: #B8C5C7;
    text-align: center;
    border-top: 1px solid #1A3A3F;
    width: 100%;
}
</style>