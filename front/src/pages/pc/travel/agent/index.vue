<template>
  <div class="agent-page">
    <aside>
      <h2>智能化服务 Agent</h2>
      <p>将景区识别、天气查询、预警查询、安全评分和提示生成封装为 Agent 工具集。</p>
      <div class="tabs">
        <button :class="{on:mode==='tourist'}" @click="setMode('tourist')">游客问答</button>
        <button :class="{on:mode==='admin'}" @click="setMode('admin')">管理辅助</button>
      </div>
      <h3>推荐问题</h3>
      <button v-for="q in questions" :key="q" class="quick" @click="quickAsk(q)">{{ q }}</button>
    </aside>

    <main>
      <header>
        <div><b>{{ mode==='tourist'?'游客智能问答':'管理员辅助研判' }}</b><span>{{ mode==='tourist'?'结果仅作出行参考':'草稿需人工审核后发布' }}</span></div>
        <button @click="resetChat">清空</button>
      </header>
      <section ref="list">
        <div v-for="m in messages" :key="m.id" class="msg" :class="m.role">
          <label>{{ m.role==='user'?'用户':'Agent' }}</label>
          <div v-html="nl2br(m.text)"></div>
          <p v-if="m.trace && m.trace.length"><em v-for="t in m.trace" :key="t">{{ t }}</em></p>
        </div>
      </section>
      <footer>
        <textarea v-model="input" :placeholder="placeholder" @keydown.enter.exact.prevent="ask"></textarea>
        <button :disabled="!input.trim()||loading" @click="ask">{{ loading?'生成中':'发送' }}</button>
      </footer>
    </main>

    <aside>
      <h3>数据上下文</h3>
      <div class="card"><b>{{ allSpots.length }}</b><span>景区样本</span></div>
      <div class="card warn"><b>{{ warnings.length }}</b><span>生效预警</span></div>
      <div class="card"><b>{{ lowRisk.length }}</b><span>低风险景区</span></div>
      <h3>生效预警</h3>
      <div v-if="!warnings.length" class="empty">暂无预警</div>
      <div v-for="w in warnings" :key="w.id" class="item"><b>{{ w.countyName||w.county }}</b> {{ w.alarmName }}</div>
      <h3>低风险 Top5</h3>
      <div v-for="s in lowRisk.slice(0,5)" :key="s.dsid" class="item row"><span>{{ s.scenicName }}</span><em>{{ s.scores.total }}分</em></div>
    </aside>
  </div>
</template>

<script>
import spots from '@/mock/getAllScenicSpot.json'
import warns from '@/mock/getList.json'
import disasters from '@/mock/disasterPoints.json'
import landscape from '@/mock/LandscapeProbabilityForecast24h.json'

const COUNTIES = ['雨城', '经开', '名山', '天全', '芦山', '宝兴', '荥经', '汉源', '石棉']
const LEVEL_SCORE = { 红色: 5, 橙色: 25, 黄色: 60, 蓝色: 80 }

export default {
  name: 'AgentService',
  data() {
    return { mode: 'tourist', input: '', loading: false, messages: [], allSpots: [], warnings: [], disasters: [], scored: [] }
  },
  computed: {
    placeholder() { return this.mode === 'tourist' ? '例如：周末适不适合去碧峰峡？雨城附近哪些景区风险较低？' : '例如：生成当前预警影响景区摘要；给出荥经预警处置提示草稿' },
    questions() { return this.mode === 'tourist' ? ['周末适不适合去碧峰峡？', '雨城附近哪些景区风险较低？', '今天有预警的区县还能去玩吗？', '推荐适合看云海的景区'] : ['生成当前预警影响景区摘要', '给出荥经预警处置提示草稿', '列出当前需要重点关注的景区', '生成游客端预警服务提示语'] },
    lowRisk() { return this.scored.filter(s => s.scores.total >= 75) }
  },
  mounted() { this.init(); this.resetChat() },
  methods: {
    init() {
      this.allSpots = spots.data || []
      this.warnings = (warns.data || []).filter(w => w.status === '0')
      this.disasters = disasters?.data?.list || []
      this.scored = this.allSpots.filter(s => s.lon && s.lat).map(s => ({ ...s, scores: this.score(s) })).sort((a, b) => b.scores.total - a.scores.total)
    },
    setMode(mode) { this.mode = mode; this.resetChat() },
    resetChat() { this.messages = [{ id: Date.now(), role: 'agent', text: this.mode === 'tourist' ? '您好，我可以根据景区天气、预警、安全评分和旅游指数回答出行参考问题。' : '您好，我可以生成预警影响摘要、处置建议和游客提示语草稿。', trace: [] }] },
    quickAsk(q) { this.input = q; this.ask() },
    ask() {
      const text = this.input.trim(); if (!text || this.loading) return
      this.messages.push({ id: Date.now(), role: 'user', text, trace: [] }); this.input = ''; this.loading = true
      const res = this.mode === 'tourist' ? this.answerTourist(text) : this.answerAdmin(text)
      setTimeout(() => { this.messages.push({ id: Date.now() + 1, role: 'agent', ...res }); this.loading = false; this.$nextTick(this.bottom) }, 180)
    },
    answerTourist(text) {
      const spot = this.findSpot(text); const county = this.findCounty(text) || spot?.county
      if (text.includes('云海') || text.includes('星空') || text.includes('日出') || text.includes('日落')) return { text: this.landscape(text, spot), trace: ['景观概率查询', '提示生成'] }
      if (text.includes('风险较低') || text.includes('推荐') || text.includes('哪些景区')) {
        const list = this.scored.filter(s => (!county || s.county === county) && s.scores.total >= 65).slice(0, 5)
        return { text: list.length ? `${county ? county + '附近' : '雅安市'}风险相对较低的景区：\n${list.map((s, i) => `${i + 1}. ${s.scenicName}（${s.county}，${s.scores.total}分，${this.label(s.scores.total)}）`).join('\n')}\n建议优先选择无预警影响且评分较高的景区。` : `暂未在${county || '当前范围'}匹配到低风险景区。`, trace: ['景区识别', '预警查询', '安全评分'] }
      }
      if (text.includes('预警')) {
        const ws = county ? this.warnByCounty(county) : this.warnings
        return { text: ws.length ? `${county || '雅安市'}当前有${ws.length}条生效预警：${ws.map(w => w.alarmName).join('、')}。建议避开山洪、滑坡、临水临崖等风险区域。` : `${county || '雅安市'}当前样本中暂无生效预警。`, trace: ['预警查询'] }
      }
      if (spot) return { text: this.spotAnswer(spot), trace: ['景区识别', '天气查询', '预警查询', '安全评分', '提示生成'] }
      return { text: `我暂未识别到具体景区。当前综合评分较高的景区有：${this.lowRisk.slice(0, 3).map(s => `${s.scenicName}（${s.scores.total}分）`).join('、')}。`, trace: ['安全评分'] }
    },
    answerAdmin(text) {
      const county = this.findCounty(text); const ws = county ? this.warnByCounty(county) : this.warnings
      const affected = this.scored.filter(s => (!county || s.county === county) && (ws.some(w => w.county === s.county || w.countyName === s.county) || s.scores.total < 65)).sort((a, b) => a.scores.total - b.scores.total).slice(0, 8)
      if (text.includes('处置') || text.includes('草稿') || text.includes('提示')) return { text: `【服务提示草稿】\n${county || '雅安市'}当前需关注${ws.length}条预警${ws.length ? '，包括' + ws.map(w => w.alarmName).join('、') : ''}。建议相关景区加强巡查值守，重点检查临水临崖道路、地灾隐患点、游步道和高海拔观景平台；通过电子屏、广播、公众号等渠道提示游客减少高风险区域停留。该内容为系统辅助生成，发布前请以正式预警和现场研判为准。`, trace: ['预警查询', '提示生成'] }
      return { text: `【预警影响摘要】\n生效预警：${ws.length ? ws.map(w => `${w.countyName || w.county}${w.alarmName}`).join('；') : '暂无'}。\n重点关注景区：${affected.length ? affected.map(s => `${s.scenicName}（${s.county}，${s.scores.total}分，${this.label(s.scores.total)}）`).join('、') : '暂无明显高风险景区'}。\n建议对低分景区和预警覆盖区县优先开展提醒、巡查和闭环反馈记录。`, trace: ['预警查询', '安全评分', '摘要生成'] }
    },
    spotAnswer(spot) {
      const rain = spot.rainLiveWithCoordinate?.rain24h || 0; const temp = spot.temperatureLiveWithCoordinate?.dqqw; const tourism = spot.travelIndexList?.find(i => i.name === '旅游指数'); const ws = this.warnByCounty(spot.county); const sc = this.score(spot)
      return `${spot.scenicName}位于${spot.county}，${temp == null ? '气温缺测' : '当前气温约' + temp + '℃'}，24小时降水${rain}mm，旅游指数为“${tourism?.content || '暂无'}”。\n综合安全评分${sc.total}分，属于“${this.label(sc.total)}”。${ws.length ? '所在区县有' + ws.map(w => w.alarmName).join('、') + '。' : '所在区县暂无生效预警。'}\n${this.advice(sc.total, rain, ws.length)}`
    },
    landscape(text, spot) {
      const data = landscape.data?.[0] || {}; const map = [{ k: '云海', f: 'seacloudsPercent' }, { k: '星空', f: 'starPercent' }, { k: '日出', f: 'sunrisePercent' }, { k: '日落', f: 'sunsetPercent' }]; const it = map.find(i => text.includes(i.k)) || map[0]; const vals = (data[it.f] || []).map(Number); const max = vals.length ? Math.max(...vals) : 0; const idx = vals.indexOf(max)
      return `${spot?.scenicName || data.name || '碧峰峡'}${it.k}观赏概率样本中最高约${max}%，出现在${idx >= 0 ? data.date[idx] : '暂无'}前后。建议结合实时天气、景区开放信息和道路状况综合判断。`
    },
    score(spot) {
      const rain = spot.rainLiveWithCoordinate?.rain24h || 0; const rainScore = rain > 100 ? 10 : rain > 50 ? 30 : rain > 25 ? 55 : rain > 10 ? 75 : rain > 5 ? 88 : 100; const idx = spot.travelIndexList?.find(t => t.name === '旅游指数'); const idxScore = idx ? [100, 82, 62, 35, 15][Math.min((idx.level || 1) - 1, 4)] : 72; const weatherScore = Math.round(rainScore * 0.6 + idxScore * 0.4); const lv = { 高: 15, 较高: 38, 中: 62, 低: 82 }; const disasterScore = this.disasters.filter(d => d.county === spot.county).reduce((m, d) => Math.min(m, lv[d.level] || 82), 100); const warn = this.warnByCounty(spot.county)[0]; const alarmScore = warn ? (LEVEL_SCORE[warn.levelName] || 70) : 100
      return { weatherScore, disasterScore, alarmScore, total: Math.round(weatherScore * 0.4 + disasterScore * 0.35 + alarmScore * 0.25) }
    },
    advice(score, rain, n) { return n || score < 50 || rain >= 25 ? '建议暂缓高山、峡谷、涉水类游览。' : score < 75 || rain >= 10 ? '可谨慎短途游览，准备雨具并避开临水临崖区域。' : '整体条件较好，可正常安排出行，但仍需关注临近预报。' },
    label(s) { return s >= 80 ? '安全' : s >= 65 ? '良好' : s >= 50 ? '注意' : s >= 35 ? '警告' : '危险' },
    findSpot(t) { return this.allSpots.find(s => t.includes(s.scenicName)) },
    findCounty(t) { return COUNTIES.find(c => t.includes(c)) },
    warnByCounty(c) { return this.warnings.filter(w => w.county === c || w.countyName === c || w.countySign === c) },
    nl2br(t) { return t.replace(/\n/g, '<br>') },
    bottom() { if (this.$refs.list) this.$refs.list.scrollTop = this.$refs.list.scrollHeight }
  }
}
</script>

<style lang="scss" scoped>
$primary:#00C896;$border:#1A3A3F;$sub:#B8C5C7;$warn:#F6BD16;
.agent-page{height:100%;padding:12px;box-sizing:border-box;display:grid;grid-template-columns:24% 50% 24%;gap:12px;color:#fff;background:radial-gradient(circle at top,rgba(0,200,150,.08),transparent 38%)}
aside,main{min-height:0;background:rgba(15,26,29,.94);border:1px solid $border;border-radius:10px;box-shadow:0 0 18px rgba(0,200,150,.08)}aside{padding:16px;overflow:auto}h2{margin:0 0 8px;color:#2BE6B7}h3{margin:18px 0 10px;color:$primary;font-size:15px}p{color:$sub;line-height:1.7}.tabs{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin:14px 0}button{cursor:pointer}.tabs button,.quick{border:1px solid $border;background:rgba(255,255,255,.03);color:$sub;border-radius:6px}.tabs button{height:36px}.tabs .on,.tabs button:hover,.quick:hover{color:$primary;border-color:$primary;background:rgba(0,200,150,.08)}.quick{width:100%;padding:10px;margin-bottom:8px;text-align:left;line-height:1.5}main{display:flex;flex-direction:column;overflow:hidden}header{height:64px;padding:0 16px;border-bottom:1px solid $border;display:flex;align-items:center;justify-content:space-between}header b{display:block;color:#2BE6B7;font-size:18px}header span{display:block;margin-top:5px;color:$sub;font-size:12px}header button{border:1px solid $border;background:transparent;color:$sub;border-radius:4px;padding:6px 12px}section{flex:1;overflow:auto;padding:16px}.msg{max-width:88%;margin-bottom:16px}.msg.user{margin-left:auto}.msg label{display:block;margin-bottom:6px;color:$sub;font-size:12px}.msg.user label{text-align:right}.msg>div{padding:12px 14px;border-radius:8px;border:1px solid rgba(255,255,255,.08);background:rgba(255,255,255,.04);line-height:1.8}.user>div{background:rgba(0,200,150,.16);border-color:rgba(0,200,150,.35)}.msg p{margin:6px 0 0}.msg em{display:inline-block;margin:4px 4px 0 0;padding:2px 6px;border-radius:10px;color:$primary;background:rgba(0,200,150,.08);font-style:normal;font-size:12px}footer{padding:12px;border-top:1px solid $border;display:flex;gap:10px}textarea{flex:1;height:70px;resize:none;padding:10px;border-radius:8px;color:#fff;background:rgba(0,0,0,.22);border:1px solid $border;outline:none}footer button{width:96px;border:0;border-radius:8px;background:linear-gradient(135deg,$primary,#2BE6B7);color:#06201A;font-weight:bold}footer button:disabled{opacity:.45;cursor:not-allowed}.card{padding:14px;margin-bottom:10px;border:1px solid rgba(0,200,150,.22);border-radius:8px;background:rgba(0,200,150,.06)}.card b{display:block;font-size:30px;color:#2BE6B7}.card span,.empty{color:$sub}.card.warn b{color:$warn}.item{padding:10px;margin-bottom:8px;border-radius:6px;border:1px solid rgba(255,255,255,.06);background:rgba(255,255,255,.03)}.item>b{margin-right:8px;color:$warn}.row{display:flex;justify-content:space-between}.row em{color:$primary;font-style:normal}
</style>
