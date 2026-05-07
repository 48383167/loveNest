<template>
  <div class="diary-page">
    <div class="page-header">
      <h2 class="text-gradient-love">情侣日记</h2>
    </div>

    <!-- Mood Trend Chart -->
    <div class="mood-trend" v-if="moodStats.length">
      <h4>本月心情趋势</h4>
      <div class="mood-bars">
        <div v-for="stat in moodStats" :key="stat.mood" class="mood-bar-item">
          <div class="bar-emoji">{{ moodEmoji(stat.mood) }}</div>
          <div class="bar-track">
            <div class="bar-fill" :style="{ width: stat.percent + '%', background: moodColor(stat.mood) }"></div>
          </div>
          <span class="bar-count">{{ stat.count }}</span>
        </div>
      </div>
    </div>

    <!-- Main Layout -->
    <div class="diary-layout">
      <!-- Left Panel: Calendar -->
      <div class="calendar-panel">
        <div class="calendar-nav">
          <el-button type="text" icon="el-icon-arrow-left" @click="prevMonth" />
          <span class="month-label">{{ currentYear }}年 {{ currentMonth }}月</span>
          <el-button type="text" icon="el-icon-arrow-right" @click="nextMonth" />
        </div>

        <div class="weekday-row">
          <span v-for="d in weekDays" :key="d">{{ d }}</span>
        </div>

        <div class="day-grid">
          <div
            v-for="(day, idx) in calendarDays"
            :key="idx"
            class="day-cell"
            :class="{
              'is-today': day.isToday,
              'is-selected': day.dateStr === selectedDate,
              'has-entry': day.hasEntry,
              'is-other-month': !day.isCurrentMonth
            }"
            @click="selectDate(day)"
          >
            <span class="day-num">{{ day.day }}</span>
            <span v-if="day.hasEntry" class="day-dot" :style="{ background: moodColor(day.mood) }"></span>
          </div>
        </div>

        <!-- Mood Legend -->
        <div class="mood-legend">
          <h4>心情图例</h4>
          <div class="legend-items">
            <span v-for="m in moods" :key="m.value" class="legend-item">
              <span class="legend-dot" :style="{ background: m.color }"></span>
              {{ m.emoji }} {{ m.label }}
            </span>
          </div>
        </div>
      </div>

      <!-- Right Panel: Entry -->
      <div class="entry-panel">
        <div v-if="selectedDate" class="entry-area">
          <div class="entry-date-header">
            <span>{{ selectedDate }}</span>
            <el-button v-if="!currentEntry && !editing" type="primary" size="small" icon="el-icon-edit" @click="startCreate">
              创建日记
            </el-button>
          </div>

          <!-- View Mode -->
          <div v-if="currentEntry && !editing" class="entry-view">
            <div class="entry-author">
              <div class="author-info">
                <el-avatar :size="36" :src="currentEntry.authorAvatar" />
                <span class="author-name">{{ currentEntry.author }}</span>
              </div>
              <div class="entry-tags">
                <span class="mood-tag">{{ moodEmoji(currentEntry.mood) }} {{ moodLabel(currentEntry.mood) }}</span>
                <span class="weather-tag">{{ weatherIcon(currentEntry.weather) }} {{ weatherLabel(currentEntry.weather) }}</span>
              </div>
            </div>
            <div class="entry-content">{{ currentEntry.content }}</div>
            <div v-if="isOwnEntry" class="entry-actions">
              <el-button type="text" icon="el-icon-edit" @click="startEdit">编辑</el-button>
              <el-button type="text" icon="el-icon-delete" class="delete-btn" @click="confirmDelete">删除</el-button>
            </div>
          </div>

          <!-- Edit/Create Mode -->
          <div v-if="editing" class="entry-form">
            <el-form ref="diaryForm" :model="diaryForm" label-width="70px">
              <el-form-item label="内容" required>
                <el-input v-model="diaryForm.content" type="textarea" :rows="6" placeholder="写下今天的故事..." />
              </el-form-item>
              <el-form-item label="心情">
                <div class="mood-selector">
                  <span
                    v-for="m in moods" :key="m.value"
                    class="mood-option"
                    :class="{ selected: diaryForm.mood === m.value }"
                    @click="diaryForm.mood = m.value"
                  >
                    {{ m.emoji }}
                  </span>
                </div>
              </el-form-item>
              <el-form-item label="天气">
                <div class="weather-selector">
                  <span
                    v-for="w in weathers" :key="w.value"
                    class="weather-option"
                    :class="{ selected: diaryForm.weather === w.value }"
                    @click="diaryForm.weather = w.value"
                  >
                    {{ w.icon }} {{ w.label }}
                  </span>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button @click="cancelEdit">取消</el-button>
                <el-button type="primary" :loading="saving" @click="saveDiary" :disabled="!diaryForm.content.trim()">
                  {{ currentEntry ? '保存修改' : '创建日记' }}
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-if="!currentEntry && !editing" class="no-entry">
            <i class="el-icon-document"></i>
            <p>这天还没有日记，快来记录吧~</p>
          </div>
        </div>

        <div v-if="!selectedDate" class="no-date">
          <i class="el-icon-date"></i>
          <p>选择左侧日历中的一天</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { diaryAPI } from '@/api'

const MOODS = [
  { value: 'happy', emoji: '\u{1F60A}', label: '开心', color: '#FF6B9D' },
  { value: 'sweet', emoji: '\u{1F970}', label: '甜蜜', color: '#FF4757' },
  { value: 'miss', emoji: '\u{1F494}', label: '思念', color: '#74B9FF' },
  { value: 'excited', emoji: '\u{1F929}', label: '激动', color: '#FFA502' },
  { value: 'calm', emoji: '\u{1F60C}', label: '平静', color: '#2ED573' },
  { value: 'sad', emoji: '\u{1F622}', label: '难过', color: '#888' }
]

const WEATHERS = [
  { value: 'sunny', icon: '☀️', label: '晴天' },
  { value: 'cloudy', icon: '\u{1F324}️', label: '多云' },
  { value: 'rainy', icon: '\u{1F327}️', label: '下雨' },
  { value: 'snowy', icon: '❄️', label: '下雪' },
  { value: 'rainbow', icon: '\u{1F308}', label: '彩虹' }
]

export default {
  name: 'DiaryList',
  data() {
    const now = new Date()
    return {
      entries: [],
      calendarEntries: {},
      selectedDate: null,
      currentEntry: null,
      editing: false,
      saving: false,
      currentYear: now.getFullYear(),
      currentMonth: now.getMonth() + 1,
      weekDays: ['日', '一', '二', '三', '四', '五', '六'],
      moods: MOODS,
      weathers: WEATHERS,
      diaryForm: { content: '', mood: 'happy', weather: 'sunny' },
      moodStats: []
    }
  },
  computed: {
    calendarDays() {
      const year = this.currentYear
      const month = this.currentMonth
      const firstDay = new Date(year, month - 1, 1)
      const lastDay = new Date(year, month, 0)
      const startWeekDay = firstDay.getDay()
      const totalDays = lastDay.getDate()

      const todayStr = this.formatDateStr(new Date())
      const days = []

      // Previous month padding
      const prevLast = new Date(year, month - 1, 0).getDate()
      for (let i = startWeekDay - 1; i >= 0; i--) {
        const d = prevLast - i
        const dateStr = this.formatDateStr(new Date(year, month - 2, d))
        days.push({ day: d, dateStr, isCurrentMonth: false, isToday: false, hasEntry: !!this.calendarEntries[dateStr], mood: this.calendarEntries[dateStr]?.mood })
      }

      // Current month
      for (let d = 1; d <= totalDays; d++) {
        const dateStr = this.formatDateStr(new Date(year, month - 1, d))
        days.push({
          day: d,
          dateStr,
          isCurrentMonth: true,
          isToday: dateStr === todayStr,
          hasEntry: !!this.calendarEntries[dateStr],
          mood: this.calendarEntries[dateStr]?.mood
        })
      }

      // Next month padding
      const remaining = 7 - (days.length % 7)
      if (remaining < 7) {
        for (let d = 1; d <= remaining; d++) {
          const dateStr = this.formatDateStr(new Date(year, month, d))
          days.push({ day: d, dateStr, isCurrentMonth: false, isToday: false, hasEntry: !!this.calendarEntries[dateStr], mood: this.calendarEntries[dateStr]?.mood })
        }
      }

      return days
    },
    isOwnEntry() {
      if (!this.currentEntry) return false
      const uid = this.$store.state.userInfo?.id
      return this.currentEntry.authorId === uid
    }
  },
  created() {
    this.fetchCalendar()
  },
  methods: {
    hexColor(val) {
      return val
    },
    formatDateStr(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}-${m}-${d}`
    },
    async fetchCalendar() {
      try {
        const year = this.currentYear
        const month = this.currentMonth
        const res = await diaryAPI.calendar({ year, month })
        const list = this.normalizeList(res.data)
        const map = {}
        list.forEach(e => { map[e.diaryDate] = e })
        this.calendarEntries = map
        this.entries = list
        this.computeMoodStats(list)
      } catch (e) {
        this.$message.error('加载日记日历失败')
      }
    },
    computeMoodStats(list) {
      const counts = {}
      list.forEach(e => {
        counts[e.mood] = (counts[e.mood] || 0) + 1
      })
      const total = list.length || 1
      this.moodStats = this.moods
        .map(m => ({ mood: m.value, count: counts[m.value] || 0, percent: Math.round(((counts[m.value] || 0) / total) * 100) }))
        .filter(s => s.count > 0)
        .sort((a, b) => b.count - a.count)
    },
    async selectDate(day) {
      if (!day.isCurrentMonth) return
      this.selectedDate = day.dateStr
      this.editing = false
      // Check for existing entry
      try {
        const res = await diaryAPI.list({ date: day.dateStr })
        const list = this.normalizeList(res.data)
        this.currentEntry = list.length ? this.normalizeEntry(list[0]) : null
      } catch (e) {
        this.currentEntry = null
      }
    },
    startCreate() {
      this.editing = true
      this.diaryForm = { content: '', mood: 'happy', weather: 'sunny' }
    },
    startEdit() {
      this.editing = true
      this.diaryForm = {
        content: this.currentEntry.content,
        mood: this.currentEntry.mood || 'happy',
        weather: this.currentEntry.weather || 'sunny'
      }
    },
    cancelEdit() {
      this.editing = false
    },
    async saveDiary() {
      if (!this.diaryForm.content.trim()) return
      this.saving = true
      try {
        const data = { ...this.diaryForm, diaryDate: this.selectedDate }
        if (this.currentEntry) {
          await diaryAPI.update(this.currentEntry.id, data)
          this.$message.success('日记已更新')
        } else {
          await diaryAPI.create(data)
          this.$message.success('日记已创建')
        }
        this.editing = false
        this.fetchCalendar()
        // Refresh current entry
        const res = await diaryAPI.list({ date: this.selectedDate })
        const list = this.normalizeList(res.data)
        this.currentEntry = list.length ? this.normalizeEntry(list[0]) : null
      } catch (e) {
        this.$message.error('保存失败')
      } finally {
        this.saving = false
      }
    },
    confirmDelete() {
      this.$confirm('确定删除这篇日记吗？', '确认删除', {
        confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'
      }).then(async () => {
        try {
          await diaryAPI.delete(this.currentEntry.id)
          this.$message.success('已删除')
          this.currentEntry = null
          this.fetchCalendar()
        } catch (e) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    prevMonth() {
      if (this.currentMonth === 1) {
        this.currentYear--
        this.currentMonth = 12
      } else {
        this.currentMonth--
      }
      this.fetchCalendar()
    },
    nextMonth() {
      if (this.currentMonth === 12) {
        this.currentYear++
        this.currentMonth = 1
      } else {
        this.currentMonth++
      }
      this.fetchCalendar()
    },
    moodEmoji(mood) {
      const m = this.moods.find(x => x.value === mood)
      return m ? m.emoji : ''
    },
    moodLabel(mood) {
      const m = this.moods.find(x => x.value === mood)
      return m ? m.label : ''
    },
    moodColor(mood) {
      const m = this.moods.find(x => x.value === mood)
      return m ? m.color : '#ccc'
    },
    weatherIcon(w) {
      const wt = this.weathers.find(x => x.value === w)
      return wt ? wt.icon : ''
    },
    weatherLabel(w) {
      const wt = this.weathers.find(x => x.value === w)
      return wt ? wt.label : ''
    },
    normalizeList(data) {
      if (Array.isArray(data)) return data.map(this.normalizeEntry)
      if (data && Array.isArray(data.records)) return data.records.map(this.normalizeEntry)
      return []
    },
    normalizeEntry(entry) {
      if (!entry) return entry
      return {
        ...entry,
        diaryDate: entry.diaryDate || entry.date,
        author: entry.author || entry.authorNickname
      }
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$love: #FF4757;
$bg: #FFF5F7;
$border: #FEE0E6;

.diary-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  h2 { font-size: 24px; margin: 0; }
}

// Mood Trend
.mood-trend {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 20px 24px;
  margin-bottom: 24px;
  h4 { margin: 0 0 14px; font-size: 15px; color: #555; }
}

.mood-bars { display: flex; flex-direction: column; gap: 10px; }
.mood-bar-item {
  display: flex;
  align-items: center;
  gap: 10px;
  .bar-emoji { font-size: 18px; width: 32px; text-align: center; }
  .bar-track {
    flex: 1;
    height: 14px;
    background: #f0f0f0;
    border-radius: 7px;
    overflow: hidden;
  }
  .bar-fill { height: 100%; border-radius: 7px; transition: width 0.5s ease; min-width: 0; }
  .bar-count { font-size: 12px; color: #999; width: 24px; text-align: right; }
}

// Layout
.diary-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

// Calendar Panel
.calendar-panel {
  width: 300px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 18px;
}

.calendar-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  .month-label { font-size: 15px; font-weight: 600; color: #2C3E50; }
}

.weekday-row {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-bottom: 6px;
  padding: 0 2px;
}

.day-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}

.day-cell {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  position: relative;
  transition: background 0.15s;
  &:hover { background: $bg; }
  &.is-today {
    background: $bg;
    .day-num { color: $primary; font-weight: bold; }
  }
  &.is-selected {
    background: $primary;
    .day-num { color: #fff; font-weight: bold; }
    .day-dot { background: #fff !important; }
  }
  &.is-other-month .day-num { color: #ddd; }
}

.day-num { color: #555; }
.day-dot {
  width: 5px; height: 5px;
  border-radius: 50%;
  margin-top: 2px;
}

// Mood Legend
.mood-legend {
  margin-top: 18px;
  padding-top: 14px;
  border-top: 1px solid $border;
  h4 { font-size: 13px; color: #888; margin: 0 0 8px; }
  .legend-items {
    display: flex;
    flex-wrap: wrap;
    gap: 6px 12px;
  }
  .legend-item { font-size: 12px; color: #777; }
  .legend-dot {
    display: inline-block;
    width: 8px; height: 8px;
    border-radius: 50%;
    margin-right: 2px;
    vertical-align: middle;
  }
}

// Entry Panel
.entry-panel {
  flex: 1;
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 24px;
  min-height: 400px;
}

.entry-date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid $border;
  > span { font-size: 17px; font-weight: 600; color: #2C3E50; }
}

// Entry View
.entry-author {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  .author-info {
    display: flex;
    align-items: center;
    gap: 10px;
    .author-name { font-size: 15px; font-weight: 500; }
  }
  .entry-tags {
    display: flex;
    gap: 10px;
    .mood-tag, .weather-tag {
      font-size: 14px;
      color: #888;
    }
  }
}

.entry-content {
  font-size: 15px;
  color: #444;
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 20px;
}

.entry-actions {
  display: flex;
  gap: 12px;
  .delete-btn { color: $love; }
}

// Entry Form
.entry-form { margin-top: 8px; }

.mood-selector, .weather-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.mood-option {
  font-size: 28px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 10px;
  border: 2px solid transparent;
  transition: border-color 0.2s;
  &.selected { border-color: $primary; background: $bg; }
}

.weather-option {
  font-size: 14px;
  cursor: pointer;
  padding: 5px 12px;
  border-radius: 20px;
  border: 1px solid #eee;
  transition: all 0.2s;
  &:hover { border-color: $primary; }
  &.selected { background: $primary; color: #fff; border-color: $primary; }
}

.no-entry, .no-date {
  text-align: center;
  padding: 80px 0;
  color: #ccc;
  i { font-size: 56px; display: block; margin-bottom: 16px; }
  p { font-size: 14px; }
}
</style>
