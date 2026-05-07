<template>
  <div class="dashboard">
    <section class="hero-panel">
      <div class="hero-copy">
        <span class="eyebrow">{{ todayLabel }}</span>
        <h1>{{ greetingText }}，{{ user.nickname || user.username || '小可爱' }}</h1>
        <p>{{ relationshipWeather.text }}</p>
        <div class="hero-actions">
          <el-button type="primary" icon="el-icon-edit-outline" round @click="startMoment">
            记录今天
          </el-button>
          <el-button icon="el-icon-magic-stick" round @click="refreshPrompt">
            换个灵感
          </el-button>
        </div>
      </div>

      <div class="ritual-card">
        <div class="ritual-top">
          <span>今日小仪式</span>
          <el-tag size="mini" :type="ritualDone ? 'success' : 'warning'">
            {{ ritualDone ? '已完成' : '待收集' }}
          </el-tag>
        </div>
        <p>{{ dailyPrompt }}</p>
        <div class="ritual-actions">
          <el-button size="mini" type="text" @click="usePrompt">写进瞬间</el-button>
          <el-button size="mini" type="text" @click="toggleRitualDone">
            {{ ritualDone ? '取消完成' : '标记完成' }}
          </el-button>
        </div>
      </div>
    </section>

    <section class="studio-grid">
      <div class="tree-lab">
        <div class="section-head">
          <div>
            <span class="section-kicker">Love Tree</span>
            <h3>爱情树实验室</h3>
          </div>
          <el-tag effect="plain">{{ treeStageLabel }}</el-tag>
        </div>

        <div class="tree-stage-wrap" :class="'stage-' + treeStage">
          <div class="soil"></div>
          <div class="tree-visual">
            <div class="trunk"></div>
            <div class="crown">
              <span v-for="i in blossomCount" :key="i" class="leaf" :style="leafStyle(i)"></span>
            </div>
            <span v-if="treeStage === 'fruit'" class="fruit f1"></span>
            <span v-if="treeStage === 'fruit'" class="fruit f2"></span>
            <span v-if="treeStage === 'fruit'" class="fruit f3"></span>
          </div>
        </div>

        <div class="growth-row">
          <div class="growth-copy">
            <strong>{{ growthTitle }}</strong>
            <span>{{ growthSubtitle }}</span>
          </div>
          <div class="growth-number">{{ milestoneProgress }}%</div>
        </div>
        <el-progress :percentage="milestoneProgress" :stroke-width="9" :show-text="false" color="#FF6B9D" />
      </div>

      <div class="signal-panel">
        <div class="section-head compact">
          <div>
            <span class="section-kicker">Signal</span>
            <h3>恋爱频率</h3>
          </div>
          <div class="signal-score">{{ relationshipWeather.score }}</div>
        </div>

        <div class="signal-meter">
          <span
            v-for="bar in 18"
            :key="bar"
            :class="{ active: bar <= activeBars }"
            :style="{ transitionDelay: bar * 18 + 'ms' }"
          ></span>
        </div>

        <div class="stat-grid">
          <div v-for="stat in stats" :key="stat.label" class="stat-card">
            <i :class="stat.icon"></i>
            <strong>{{ stat.value }}</strong>
            <span>{{ stat.label }}</span>
          </div>
        </div>
      </div>
    </section>

    <section class="quick-lane">
      <button v-for="action in quickActions" :key="action.title" class="quick-card" @click="go(action.to)">
        <i :class="action.icon"></i>
        <span>{{ action.title }}</span>
        <small>{{ action.desc }}</small>
      </button>
    </section>

    <section class="recent-section">
      <div class="section-head">
        <div>
          <span class="section-kicker">Memory Feed</span>
          <h3>最近收进来的瞬间</h3>
        </div>
        <el-button type="text" @click="$router.push('/moments')">全部瞬间 <i class="el-icon-arrow-right"></i></el-button>
      </div>

      <div v-if="recentMoments.length" class="memory-feed">
        <article v-for="moment in recentMoments" :key="moment.id" class="memory-card" @click="editMoment(moment)">
          <div class="memory-thumb" :style="thumbStyle(moment)">
            <img v-if="firstPhoto(moment)" :src="firstPhoto(moment)" alt="moment photo">
            <span v-else>{{ moodEmoji(moment.mood) }}</span>
          </div>
          <div class="memory-body">
            <div class="memory-meta">
              <strong>{{ moment.authorNickname || 'Love Nest' }}</strong>
              <span>{{ formatDate(moment.createTime || moment.momentDate) }}</span>
            </div>
            <p>{{ moment.content }}</p>
            <small v-if="moment.location"><i class="el-icon-location-outline"></i>{{ moment.location }}</small>
          </div>
        </article>
      </div>

      <div v-else class="empty-moments">
        <i class="el-icon-camera"></i>
        <p>今天还没有被收进相册的一秒。</p>
        <el-button type="primary" size="small" round @click="startMoment">记录第一条瞬间</el-button>
      </div>
    </section>
  </div>
</template>

<script>
import { dashboardAPI, treeAPI, momentAPI } from '@/api'
import { mapState } from 'vuex'

const PROMPTS = [
  { mood: 'love', text: '写下今天最想对对方说的一句短话。' },
  { mood: 'sweet', text: '选一个今天的小画面，给它起个名字。' },
  { mood: 'happy', text: '记录一次你们一起笑出来的瞬间。' },
  { mood: 'miss', text: '写一个“如果现在见面，我想……”的句子。' },
  { mood: 'touched', text: '记录一件被照顾到的小事。' },
  { mood: 'daily', text: '把今天普通但舒服的一刻写下来。' }
]

const STAGE_MAP = {
  0: 'seed',
  1: 'sprout',
  2: 'growing',
  3: 'blooming',
  4: 'fruit',
  seed: 'seed',
  sprout: 'sprout',
  growing: 'growing',
  blooming: 'blooming',
  fruit: 'fruit'
}

const STAGE_LABELS = {
  seed: '种子期',
  sprout: '萌芽期',
  growing: '生长期',
  blooming: '花期',
  fruit: '结果期'
}

const MOOD_EMOJI = {
  happy: '😊',
  touched: '🥺',
  miss: '🌙',
  love: '❤️',
  sweet: '🍬',
  daily: '😌',
  normal: '🌸'
}

export default {
  name: 'Dashboard',
  data() {
    return {
      promptIndex: 0,
      ritualDone: false,
      treeStage: 'seed',
      treeStats: {
        moments: 0,
        letters: 0,
        photos: 0,
        wishesTotal: 0,
        wishesDone: 0,
        togetherDays: 0,
        nextMilestone: 1,
        nextMilestoneName: '萌芽'
      },
      recentMoments: [],
      quickActions: [
        { icon: 'el-icon-edit-outline', title: '写瞬间', desc: '把今天放进时间线', to: '/moments/create' },
        { icon: 'el-icon-message', title: '写情书', desc: '慢慢说一件事', to: '/letters/write' },
        { icon: 'el-icon-location-outline', title: '标地点', desc: '给回忆一个坐标', to: '/map' },
        { icon: 'el-icon-magic-stick', title: '许心愿', desc: '一起等它实现', to: '/wishes' }
      ]
    }
  },
  computed: {
    ...mapState(['userInfo']),
    user() {
      return this.userInfo || {}
    },
    todayLabel() {
      return new Intl.DateTimeFormat('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }).format(new Date())
    },
    greetingText() {
      const hour = new Date().getHours()
      if (hour < 11) return '早安'
      if (hour < 18) return '下午好'
      return '晚上好'
    },
    dailyPrompt() {
      return PROMPTS[this.promptIndex].text
    },
    currentPromptMood() {
      return PROMPTS[this.promptIndex].mood
    },
    treeStageLabel() {
      return STAGE_LABELS[this.treeStage] || '生长中'
    },
    blossomCount() {
      return {
        seed: 1,
        sprout: 3,
        growing: 6,
        blooming: 11,
        fruit: 12
      }[this.treeStage] || 5
    },
    milestoneProgress() {
      const next = Number(this.treeStats.nextMilestone || 0)
      const moments = Number(this.treeStats.moments || 0)
      if (!next) return 100
      const previous = Math.max(moments - next, 0)
      const total = previous + next
      return Math.min(100, Math.max(0, Math.round((previous / total) * 100)))
    },
    growthTitle() {
      if (this.treeStage === 'fruit') return '你们已经养出一棵成熟的回忆树'
      return `距离「${this.treeStats.nextMilestoneName || '下一阶段'}」还差 ${this.treeStats.nextMilestone || 0} 条瞬间`
    },
    growthSubtitle() {
      return this.treeStats.togetherDays > 0
        ? `这棵树已经陪你们走过 ${this.treeStats.togetherDays} 天`
        : '第一条瞬间会成为这棵树的根'
    },
    stats() {
      return [
        { icon: 'el-icon-camera-solid', value: this.treeStats.moments || 0, label: '瞬间' },
        { icon: 'el-icon-message-solid', value: this.treeStats.letters || 0, label: '情书' },
        { icon: 'el-icon-picture', value: this.treeStats.photos || 0, label: '照片' },
        { icon: 'el-icon-circle-check', value: `${this.treeStats.wishesDone || 0}/${this.treeStats.wishesTotal || 0}`, label: '心愿' }
      ]
    },
    relationshipWeather() {
      const score = Math.min(99, 38 + (this.treeStats.moments || 0) * 5 + (this.treeStats.letters || 0) * 4 + (this.treeStats.wishesDone || 0) * 8)
      if (score >= 82) return { score, text: '恋爱频率很亮，最近的回忆正在高密度发生。' }
      if (score >= 60) return { score, text: '恋爱频率稳定，适合补一张照片或一段日常。' }
      return { score, text: '今天很适合从一个小小的瞬间开始。' }
    },
    activeBars() {
      return Math.ceil(this.relationshipWeather.score / 100 * 18)
    }
  },
  created() {
    this.seedPrompt()
    this.ritualDone = localStorage.getItem(this.ritualKey()) === 'done'
  },
  mounted() {
    this.loadDashboard()
  },
  methods: {
    seedPrompt() {
      const key = new Date().toISOString().slice(0, 10)
      this.promptIndex = key.split('').reduce((sum, ch) => sum + ch.charCodeAt(0), 0) % PROMPTS.length
    },
    ritualKey() {
      return `love-nest-ritual-${new Date().toISOString().slice(0, 10)}`
    },
    async loadDashboard() {
      try {
        const res = await dashboardAPI.get()
        const data = res.data || {}
        this.applyTreeState(data.treeState || data)
        this.recentMoments = data.recentMoments || []
      } catch {
        this.loadTreeState()
        this.loadMoments()
      }
    },
    async loadTreeState() {
      try {
        const res = await treeAPI.getState()
        this.applyTreeState(res.data || {})
      } catch {
        // keep local defaults
      }
    },
    async loadMoments() {
      try {
        const res = await momentAPI.list({ page: 1, size: 5 })
        const data = res.data || {}
        this.recentMoments = data.records || data.list || data || []
      } catch {
        this.recentMoments = []
      }
    },
    applyTreeState(state) {
      this.treeStage = STAGE_MAP[state.stage] || STAGE_MAP[state.treeStage] || this.treeStage
      this.treeStats = {
        moments: state.totalMoments || state.moments || 0,
        letters: state.totalLetters || state.letters || 0,
        photos: state.totalPhotos || state.photos || 0,
        wishesTotal: state.totalWishes || state.wishesTotal || 0,
        wishesDone: state.wishDoneCount || state.wishesDone || 0,
        togetherDays: state.togetherDays || 0,
        nextMilestone: state.nextMilestone || 0,
        nextMilestoneName: state.nextMilestoneName || ''
      }
    },
    refreshPrompt() {
      this.promptIndex = (this.promptIndex + 1) % PROMPTS.length
    },
    usePrompt() {
      this.$router.push({
        path: '/moments/create',
        query: { prompt: this.dailyPrompt, mood: this.currentPromptMood }
      })
    },
    startMoment() {
      this.$router.push('/moments/create')
    },
    toggleRitualDone() {
      this.ritualDone = !this.ritualDone
      if (this.ritualDone) {
        localStorage.setItem(this.ritualKey(), 'done')
      } else {
        localStorage.removeItem(this.ritualKey())
      }
    },
    go(path) {
      this.$router.push(path)
    },
    editMoment(moment) {
      this.$router.push({ path: '/moments/create', query: { id: moment.id } })
    },
    firstPhoto(moment) {
      if (!moment.photos || !moment.photos.length) return ''
      const first = moment.photos[0]
      return typeof first === 'string' ? first : first.url
    },
    thumbStyle(moment) {
      if (this.firstPhoto(moment)) return {}
      return { background: `linear-gradient(135deg, ${this.moodColor(moment.mood)}, #FFE7EF)` }
    },
    moodColor(mood) {
      return {
        happy: '#FF6B6B',
        touched: '#FFB347',
        miss: '#74B9FF',
        love: '#FF6B9D',
        sweet: '#FDCB6E',
        daily: '#A29BFE',
        normal: '#A29BFE'
      }[mood] || '#FF6B9D'
    },
    moodEmoji(mood) {
      return MOOD_EMOJI[mood] || '🌸'
    },
    leafStyle(i) {
      const angle = (i / this.blossomCount) * 360
      const radius = this.treeStage === 'sprout' ? 18 : 36
      return {
        transform: `rotate(${angle}deg) translate(${radius}px) rotate(-${angle}deg)`,
        animationDelay: `${i * 0.08}s`
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      return `${d.getMonth() + 1}月${d.getDate()}日`
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$ink: #26313D;
$soft: #FFF5F7;
$line: #FEE0E6;

.dashboard {
  max-width: 1180px;
  margin: 0 auto;
}

.hero-panel {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 18px;
  min-height: 260px;
  margin-bottom: 18px;
}

.hero-copy,
.ritual-card,
.tree-lab,
.signal-panel,
.recent-section {
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid $line;
  border-radius: 18px;
  box-shadow: 0 10px 30px rgba(255, 107, 157, 0.08);
}

.hero-copy {
  position: relative;
  overflow: hidden;
  padding: 34px;
  color: #fff;
  background:
    linear-gradient(135deg, rgba(38, 49, 61, 0.86), rgba(116, 80, 99, 0.76)),
    radial-gradient(circle at 84% 22%, rgba(255, 255, 255, 0.24), transparent 26%),
    linear-gradient(135deg, #FF6B9D, #FFA502);

  &::after {
    content: '';
    position: absolute;
    right: 26px;
    bottom: -36px;
    width: 210px;
    height: 210px;
    border: 1px solid rgba(255, 255, 255, 0.22);
    border-radius: 50%;
  }

  .eyebrow {
    display: inline-block;
    margin-bottom: 18px;
    font-size: 13px;
    opacity: 0.82;
  }

  h1 {
    max-width: 520px;
    font-size: 34px;
    line-height: 1.22;
    margin: 0 0 12px;
  }

  p {
    max-width: 520px;
    margin: 0;
    font-size: 15px;
    line-height: 1.8;
    opacity: 0.9;
  }
}

.hero-actions {
  margin-top: 26px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.ritual-card {
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;

  p {
    margin: 24px 0;
    font-size: 20px;
    line-height: 1.7;
    color: $ink;
    font-weight: 650;
  }
}

.ritual-top,
.ritual-actions,
.section-head,
.growth-row,
.memory-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.ritual-top span:first-child,
.section-kicker {
  font-size: 12px;
  color: #9AA2AA;
  text-transform: uppercase;
}

.studio-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 18px;
  margin-bottom: 18px;
}

.tree-lab,
.signal-panel,
.recent-section {
  padding: 22px;
}

.section-head {
  margin-bottom: 18px;

  h3 {
    margin: 4px 0 0;
    color: $ink;
    font-size: 19px;
  }

  &.compact {
    margin-bottom: 12px;
  }
}

.tree-stage-wrap {
  position: relative;
  height: 260px;
  border-radius: 16px;
  overflow: hidden;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.55), rgba(255, 245, 247, 0.96)),
    repeating-linear-gradient(90deg, rgba(255, 107, 157, 0.08) 0 1px, transparent 1px 42px);
}

.soil {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 62px;
  background: linear-gradient(180deg, #FFE4EC, #FFD1DC);
}

.tree-visual {
  position: absolute;
  left: 50%;
  bottom: 40px;
  width: 170px;
  height: 170px;
  transform: translateX(-50%);
}

.trunk {
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 18px;
  height: 92px;
  transform: translateX(-50%);
  border-radius: 999px;
  background: linear-gradient(180deg, #9C6644, #6F3E2E);
}

.crown {
  position: absolute;
  left: 50%;
  top: 18px;
  width: 1px;
  height: 1px;
}

.leaf {
  position: absolute;
  width: 42px;
  height: 30px;
  margin: -15px 0 0 -21px;
  border-radius: 60% 40% 60% 40%;
  background: linear-gradient(135deg, #7BD88F, #FF9BC0);
  animation: leafPulse 2.8s ease-in-out infinite;
}

.stage-seed .trunk { height: 22px; width: 22px; border-radius: 50%; }
.stage-seed .leaf { width: 18px; height: 18px; border-radius: 50%; background: #8D6E63; }
.stage-sprout .trunk { height: 58px; width: 10px; background: #76B852; }
.stage-growing .leaf { background: linear-gradient(135deg, #65C18C, #B8F2C2); }
.stage-blooming .leaf { background: linear-gradient(135deg, #FF8FB3, #FFD1E0); }
.stage-fruit .leaf { background: linear-gradient(135deg, #5EC78C, #B7E4C7); }

.fruit {
  position: absolute;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #FF4757;
  box-shadow: 0 0 0 5px rgba(255, 71, 87, 0.12);

  &.f1 { left: 64px; top: 32px; }
  &.f2 { left: 96px; top: 54px; }
  &.f3 { left: 46px; top: 70px; }
}

@keyframes leafPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.08); }
}

.growth-row {
  margin: 18px 0 10px;
}

.growth-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;

  strong { color: $ink; }
  span { color: #9AA2AA; font-size: 13px; }
}

.growth-number {
  font-size: 24px;
  font-weight: 800;
  color: $primary;
}

.signal-score {
  font-size: 36px;
  font-weight: 800;
  color: $primary;
}

.signal-meter {
  display: grid;
  grid-template-columns: repeat(18, 1fr);
  gap: 5px;
  margin-bottom: 18px;

  span {
    height: 70px;
    border-radius: 999px;
    background: #F4DDE4;
    transform-origin: bottom;
    transform: scaleY(0.5);
    transition: all 0.4s ease;

    &.active {
      background: linear-gradient(180deg, #FF6B9D, #FFA502);
      transform: scaleY(1);
    }
  }
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-card {
  min-height: 96px;
  padding: 15px;
  border-radius: 14px;
  background: $soft;

  i {
    color: $primary;
    font-size: 20px;
  }

  strong {
    display: block;
    margin-top: 8px;
    color: $ink;
    font-size: 24px;
  }

  span {
    color: #8E9AA3;
    font-size: 12px;
  }
}

.quick-lane {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 18px;
}

.quick-card {
  text-align: left;
  padding: 18px;
  border: 1px solid $line;
  border-radius: 16px;
  background: #fff;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;

  i {
    display: inline-grid;
    place-items: center;
    width: 36px;
    height: 36px;
    border-radius: 12px;
    background: $soft;
    color: $primary;
    font-size: 18px;
  }

  span,
  small {
    display: block;
  }

  span {
    margin-top: 12px;
    color: $ink;
    font-weight: 700;
  }

  small {
    margin-top: 4px;
    color: #9AA2AA;
  }

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 10px 26px rgba(255, 107, 157, 0.12);
  }
}

.memory-feed {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.memory-card {
  display: grid;
  grid-template-columns: 120px minmax(0, 1fr);
  gap: 14px;
  padding: 12px;
  border-radius: 16px;
  border: 1px solid $line;
  cursor: pointer;
  transition: background 0.2s ease, transform 0.2s ease;

  &:hover {
    background: #FFF9FB;
    transform: translateY(-2px);
  }
}

.memory-thumb {
  height: 112px;
  border-radius: 13px;
  overflow: hidden;
  display: grid;
  place-items: center;
  color: #fff;
  font-size: 34px;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.memory-body {
  min-width: 0;

  p {
    margin: 8px 0;
    color: #58636E;
    line-height: 1.7;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  small {
    color: #9AA2AA;

    i { margin-right: 3px; }
  }
}

.memory-meta {
  strong {
    color: $ink;
  }

  span {
    color: #A7AFB7;
    font-size: 12px;
  }
}

.empty-moments {
  text-align: center;
  padding: 46px 16px;
  color: #9AA2AA;

  i {
    font-size: 44px;
    color: $primary;
    margin-bottom: 10px;
  }

  p {
    margin: 0 0 14px;
  }
}

@media (max-width: 980px) {
  .hero-panel,
  .studio-grid {
    grid-template-columns: 1fr;
  }

  .quick-lane,
  .memory-feed {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 620px) {
  .hero-copy {
    padding: 24px;

    h1 {
      font-size: 26px;
    }
  }

  .quick-lane,
  .memory-feed {
    grid-template-columns: 1fr;
  }

  .memory-card {
    grid-template-columns: 92px minmax(0, 1fr);
  }

  .memory-thumb {
    height: 92px;
  }

  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
