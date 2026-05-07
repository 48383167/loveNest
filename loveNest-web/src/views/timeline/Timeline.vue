<template>
  <div class="timeline-page">
    <!-- Top Filter Bar -->
    <div class="filter-bar">
      <div class="mood-filters">
        <el-button
          :type="activeMood === '' ? 'primary' : 'default'"
          size="small"
          round
          @click="filterByMood('')"
        >全部</el-button>
        <el-button
          v-for="mood in moods"
          :key="mood.key"
          :type="activeMood === mood.key ? 'primary' : 'default'"
          size="small"
          round
          @click="filterByMood(mood.key)"
        >{{ mood.emoji }} {{ mood.label }}</el-button>
      </div>
      <div class="date-filter">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          value-format="yyyy-MM-dd"
          @change="onDateRangeChange"
          :picker-options="pickerOptions"
        />
      </div>
    </div>

    <!-- Timeline -->
    <div class="timeline-container" v-infinite-scroll="loadMore" :infinite-scroll-disabled="noMore">
      <div class="timeline-line"></div>

      <div
        v-for="(moment, idx) in moments"
        :key="moment.id"
        class="timeline-item"
        :class="[
          idx % 2 === 0 ? 'timeline-left' : 'timeline-right',
          isOwnMoment(moment) ? 'is-own' : 'is-partner'
        ]"
      >
        <!-- Timeline Dot -->
        <div class="timeline-dot" :style="{ background: dotColor(moment.mood) }"></div>

        <!-- Moment Card -->
        <div class="timeline-card" @click="openDetail(moment)">
          <div class="card-header">
            <el-avatar :size="32" :src="moment.authorAvatar" class="card-avatar" />
            <div class="card-meta">
              <span class="card-author">{{ moment.authorNickname }}</span>
              <span class="card-date">{{ formatDate(moment.createTime) }}</span>
            </div>
            <span class="mood-emoji">{{ moodEmoji(moment.mood) }}</span>
          </div>
          <div class="card-content">
            <p>{{ excerpt(moment.content, 100) }}</p>
          </div>
          <div class="card-photos" v-if="moment.photos && moment.photos.length">
            <img
              v-for="(photo, pi) in moment.photos.slice(0, 3)"
              :key="pi"
              :src="photo"
              class="card-thumb"
              alt="photo"
            />
            <span class="photo-more" v-if="moment.photos.length > 3">+{{ moment.photos.length - 3 }}</span>
          </div>
          <!-- Delete button for own moments -->
          <el-button
            v-if="isOwnMoment(moment)"
            type="text"
            size="mini"
            icon="el-icon-delete"
            class="card-delete-btn"
            @click.stop="confirmDelete(moment)"
          ></el-button>
        </div>
      </div>
    </div>

    <!-- Loading / No More -->
    <div class="load-more-state" v-if="loading">
      <i class="el-icon-loading"></i> 加载中...
    </div>
    <div class="load-more-state" v-else-if="noMore && moments.length">
      <span class="no-more-text">- 已经到底了 -</span>
    </div>

    <!-- Empty state -->
    <div class="empty-state" v-if="!loading && !moments.length">
      <i class="el-icon-time empty-icon"></i>
      <p>还没有时光记录</p>
    </div>

    <!-- Detail Dialog -->
    <el-dialog
      :visible.sync="dialogVisible"
      title="瞬间详情"
      width="520px"
      :close-on-click-modal="true"
      class="moment-detail-dialog"
    >
      <div class="detail-body" v-if="currentMoment">
        <div class="detail-header">
          <el-avatar :size="44" :src="currentMoment.authorAvatar" />
          <div class="detail-meta">
            <span class="detail-author">{{ currentMoment.authorNickname }}</span>
            <span class="detail-date">{{ formatFullDate(currentMoment.createTime) }}</span>
          </div>
          <el-tag
            :color="dotColor(currentMoment.mood)"
            size="small"
            effect="dark"
          >{{ moodEmoji(currentMoment.mood) }} {{ moodLabel(currentMoment.mood) }}</el-tag>
        </div>
        <div class="detail-content">
          <p>{{ currentMoment.content }}</p>
        </div>
        <div class="detail-photos" v-if="currentMoment.photos && currentMoment.photos.length">
          <img
            v-for="(photo, pi) in currentMoment.photos"
            :key="pi"
            :src="photo"
            class="detail-photo"
            alt="photo"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { momentAPI } from '@/api'
import { mapState } from 'vuex'

const MOOD_CONFIG = {
  happy:  { emoji: '\u{1F60A}', label: '开心', color: '#FF6B6B' },
  touched:{ emoji: '\u{1F972}', label: '感动', color: '#FFB347' },
  miss:   { emoji: '\u{1F494}', label: '想念', color: '#74B9FF' },
  love:   { emoji: '\u{1F496}', label: '恋爱', color: '#FF6B9D' },
  sweet:  { emoji: '\u{1F36F}', label: '甜蜜', color: '#FDCB6E' },
  normal: { emoji: '\u{1F338}', label: '日常', color: '#A29BFE' }
}

const MOODS_LIST = [
  { key: 'happy', emoji: '\u{1F60A}', label: '开心' },
  { key: 'touched', emoji: '\u{1F972}', label: '感动' },
  { key: 'miss', emoji: '\u{1F494}', label: '想念' },
  { key: 'love', emoji: '\u{1F496}', label: '恋爱' },
  { key: 'sweet', emoji: '\u{1F36F}', label: '甜蜜' }
]

export default {
  name: 'Timeline',

  data() {
    return {
      moments: [],
      page: 1,
      pageSize: 10,
      loading: false,
      noMore: false,
      activeMood: '',
      dateRange: null,
      dialogVisible: false,
      currentMoment: null,
      moods: MOODS_LIST,
      pickerOptions: {
        disabledDate(time) {
          return time.getTime() > Date.now()
        }
      }
    }
  },

  computed: {
    ...mapState(['userInfo'])
  },

  methods: {
    async fetchMoments(reset) {
      if (this.loading) return
      if (reset) {
        this.page = 1
        this.noMore = false
        this.moments = []
      }

      this.loading = true
      try {
        const params = { page: this.page, size: this.pageSize }
        if (this.activeMood) params.mood = this.activeMood
        if (this.dateRange && this.dateRange.length === 2) {
          params.startDate = this.dateRange[0]
          params.endDate = this.dateRange[1]
        }

        const res = await momentAPI.list(params)
        const data = res.data || res
        const list = this.normalizePage(data).map(item => ({
          ...item,
          photos: this.normalizePhotos(item.photos || [])
        }))

        if (!list.length || list.length < this.pageSize) {
          this.noMore = true
        }

        if (reset) {
          this.moments = list
        } else {
          this.moments = this.moments.concat(list)
        }
      } catch {
        this.noMore = true
      } finally {
        this.loading = false
      }
    },

    normalizePage(data) {
      if (!data) return []
      if (Array.isArray(data)) return data
      return data.records || data.list || data.rows || []
    },

    normalizePhotos(photos) {
      return photos.map(photo => typeof photo === 'string' ? photo : (photo && photo.url)).filter(Boolean)
    },

    loadMore() {
      if (this.loading || this.noMore) return
      this.page++
      this.fetchMoments(false)
    },

    filterByMood(mood) {
      this.activeMood = mood
      this.fetchMoments(true)
    },

    onDateRangeChange() {
      this.fetchMoments(true)
    },

    isOwnMoment(moment) {
      if (!this.userInfo) return false
      return moment.authorId === this.userInfo.id || moment.userId === this.userInfo.id
    },

    dotColor(mood) {
      const cfg = MOOD_CONFIG[mood]
      return cfg ? cfg.color : '#A29BFE'
    },

    moodEmoji(mood) {
      const cfg = MOOD_CONFIG[mood]
      return cfg ? cfg.emoji : ''
    },

    moodLabel(mood) {
      const cfg = MOOD_CONFIG[mood]
      return cfg ? cfg.label : mood
    },

    excerpt(text, maxLen) {
      if (!text) return ''
      return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const month = d.getMonth() + 1
      const day = d.getDate()
      return month + '月' + day + '日'
    },

    formatFullDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const y = d.getFullYear()
      const month = d.getMonth() + 1
      const day = d.getDate()
      const h = String(d.getHours()).padStart(2, '0')
      const m = String(d.getMinutes()).padStart(2, '0')
      return y + '年' + month + '月' + day + '日 ' + h + ':' + m
    },

    openDetail(moment) {
      this.currentMoment = moment
      this.dialogVisible = true
    },

    confirmDelete(moment) {
      this.$confirm('确定删除这条瞬间吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        roundButton: true
      }).then(() => {
        this.deleteMoment(moment)
      }).catch(() => {})
    },

    async deleteMoment(moment) {
      try {
        await momentAPI.delete(moment.id)
        this.$message.success('删除成功')
        this.moments = this.moments.filter(m => m.id !== moment.id)
        if (this.dialogVisible && this.currentMoment && this.currentMoment.id === moment.id) {
          this.dialogVisible = false
          this.currentMoment = null
        }
      } catch {
        this.$message.error('删除失败，请重试')
      }
    }
  },

  mounted() {
    this.fetchMoments(true)
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$love: #FF4757;
$bg: #FFF5F7;

// ========================
// Filter Bar
// ========================
.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 16px;
  border: 1px solid #FEE0E6;
}

.mood-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.date-filter {
  flex-shrink: 0;
}

// ========================
// Timeline Container
// ========================
.timeline-container {
  position: relative;
  padding: 24px 0;
}

.timeline-line {
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(to bottom, #FF6B9D44, #FF6B9D, #FF6B9D44);
  transform: translateX(-50%);
  border-radius: 1px;
}

// ========================
// Timeline Items
// ========================
.timeline-item {
  position: relative;
  display: flex;
  align-items: flex-start;
  margin-bottom: 24px;

  &.timeline-left {
    justify-content: flex-start;
    padding-right: calc(50% + 24px);
    flex-direction: row-reverse;

    .timeline-card {
      margin-right: 20px;
    }
  }

  &.timeline-right {
    justify-content: flex-end;
    padding-left: calc(50% + 24px);

    .timeline-card {
      margin-left: 20px;
    }
  }
}

// Timeline Dot
.timeline-dot {
  position: absolute;
  left: 50%;
  top: 16px;
  transform: translate(-50%, 0);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #FF6B9D;
  border: 3px solid #fff;
  box-shadow: 0 0 0 3px rgba(255, 107, 157, 0.25);
  z-index: 1;
}

// ========================
// Timeline Cards
// ========================
.timeline-card {
  position: relative;
  width: 100%;
  max-width: 380px;
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  border: 1px solid #FEE0E6;
  box-shadow: 0 2px 12px rgba(255, 107, 157, 0.06);
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 30px rgba(255, 107, 157, 0.14);
  }

  // Small connecting line from card to dot
  .timeline-left &::after {
    content: '';
    position: absolute;
    right: -14px;
    top: 14px;
    width: 14px;
    height: 2px;
    background: #FEE0E6;
  }

  .timeline-right &::before {
    content: '';
    position: absolute;
    left: -14px;
    top: 14px;
    width: 14px;
    height: 2px;
    background: #FEE0E6;
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.card-meta {
  flex: 1;
  min-width: 0;

  .card-author {
    display: block;
    font-size: 14px;
    font-weight: 600;
    color: #2C3E50;
  }
  .card-date {
    display: block;
    font-size: 12px;
    color: #B2BEC3;
    margin-top: 2px;
  }
}

.mood-emoji {
  font-size: 18px;
  flex-shrink: 0;
}

.card-content {
  font-size: 14px;
  color: #555;
  line-height: 1.7;
  margin-bottom: 8px;

  p {
    margin: 0;
  }
}

.card-photos {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  align-items: center;
}

.card-thumb {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 10px;
  border: 1px solid #FEE0E6;
}

.photo-more {
  font-size: 12px;
  color: #999;
  margin-left: 4px;
}

.card-delete-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  color: #ccc;
  font-size: 14px;
  padding: 4px;

  &:hover {
    color: #FF4757;
  }
}

// ========================
// Load More / Empty States
// ========================
.load-more-state {
  text-align: center;
  padding: 20px 0;
  color: #B2BEC3;
  font-size: 13px;

  .no-more-text {
    color: #D5D5D5;
  }
}

.empty-state {
  text-align: center;
  padding: 80px 16px;

  .empty-icon {
    font-size: 64px;
    color: #FDCB6E;
    display: block;
    margin-bottom: 16px;
  }

  p {
    color: #999;
    font-size: 15px;
    margin: 0;
  }
}

// ========================
// Detail Dialog
// ========================
::v-deep .moment-detail-dialog {
  .el-dialog {
    border-radius: 20px !important;
  }
}

.detail-body {
  padding: 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.detail-meta {
  flex: 1;

  .detail-author {
    display: block;
    font-size: 16px;
    font-weight: 600;
    color: #2C3E50;
  }
  .detail-date {
    display: block;
    font-size: 12px;
    color: #B2BEC3;
    margin-top: 2px;
  }
}

.detail-content {
  font-size: 15px;
  color: #444;
  line-height: 1.8;
  margin-bottom: 16px;
  white-space: pre-wrap;
  word-break: break-word;

  p {
    margin: 0;
  }
}

.detail-photos {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-photo {
  width: 100%;
  max-width: 200px;
  border-radius: 12px;
  border: 1px solid #FEE0E6;
  object-fit: cover;
}
</style>
