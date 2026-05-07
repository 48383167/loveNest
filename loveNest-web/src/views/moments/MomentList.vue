<template>
  <div class="moment-list">
    <!-- Top Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-radio-group
          v-model="filterMood"
          size="small"
          @change="handleFilterChange"
        >
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="happy">😊 开心</el-radio-button>
          <el-radio-button label="touched">🥺 感动</el-radio-button>
          <el-radio-button label="miss">🌙 想念</el-radio-button>
          <el-radio-button label="love">❤️ 恋爱</el-radio-button>
          <el-radio-button label="sweet">🍬 甜蜜</el-radio-button>
          <el-radio-button label="daily">😌 日常</el-radio-button>
        </el-radio-group>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索瞬间..."
          prefix-icon="el-icon-search"
          size="small"
          clearable
          class="search-input"
          @clear="handleFilterChange"
          @keyup.enter.native="handleFilterChange"
        />
        <el-button
          type="primary"
          icon="el-icon-edit-outline"
          size="small"
          class="create-btn"
          @click="$router.push('/moments/create')"
        >
          记录瞬间
        </el-button>
      </div>
    </div>

    <!-- Empty State -->
    <div v-if="!loading && list.length === 0" class="empty-state">
      <i class="el-icon-present empty-icon heart-beat"></i>
      <p class="empty-text">还没有恋爱瞬间，快去记录吧~</p>
      <el-button type="primary" round @click="$router.push('/moments/create')">
        记录第一条瞬间
      </el-button>
    </div>

    <!-- Masonry Grid -->
    <div v-else class="moment-grid">
      <div
        v-for="item in list"
        :key="item.id"
        class="moment-card"
        :class="`mood-${item.mood || 'love'}`"
      >
        <!-- Mood Border -->
        <div class="mood-border" />

        <!-- Author Info -->
        <div class="card-header">
          <el-avatar
            :size="36"
            :src="item.authorAvatar"
            class="author-avatar"
          >
            {{ (item.authorNickname || '?')[0] }}
          </el-avatar>
          <span class="author-name">{{ item.authorNickname }}</span>
          <span class="card-date">{{ formatDate(item.createdAt) }}</span>
        </div>

        <!-- Content -->
        <div class="card-content">
          <p v-if="item.content.length <= 150 || item.expanded" class="content-text">
            {{ item.content }}
            <a
              v-if="item.content.length > 150"
              class="expand-link"
              @click="toggleExpand(item)"
            >收起</a>
          </p>
          <p v-else class="content-text">
            {{ item.content.slice(0, 150) }}...
            <a class="expand-link" @click="toggleExpand(item)">展开</a>
          </p>
        </div>

        <!-- Photo Grid -->
        <div v-if="item.photos && item.photos.length > 0" class="photo-grid">
          <div
            :class="{
              'photo-single': item.photos.length === 1,
              'photo-double': item.photos.length === 2,
              'photo-multi': item.photos.length >= 3
            }"
          >
            <div
              v-for="(photo, idx) in item.photos"
              :key="idx"
              class="photo-item"
              @click="previewPhoto(item.photos, idx)"
            >
              <el-image
                :src="photo"
                :preview-src-list="item.photos"
                :initial-index="idx"
                fit="cover"
                lazy
              />
            </div>
          </div>
        </div>

        <!-- Card Footer -->
        <div class="card-footer">
          <div class="footer-left">
            <span class="mood-tag" :class="`mood-tag-${item.mood || 'love'}`">
              {{ moodLabel(item.mood) }}
            </span>
            <span class="footer-date">{{ formatDate(item.createdAt) }}</span>
          </div>
          <div v-if="isOwner(item)" class="footer-actions">
            <el-button
              type="text"
              icon="el-icon-edit"
              size="mini"
              class="action-btn"
              @click="handleEdit(item)"
            >编辑</el-button>
            <el-button
              type="text"
              icon="el-icon-delete"
              size="mini"
              class="action-btn delete-btn"
              @click="handleDelete(item)"
            >删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Load More -->
    <div v-if="hasMore && list.length > 0" class="load-more">
      <el-button
        :loading="loadingMore"
        round
        plain
        class="load-more-btn"
        @click="loadMore"
      >
        {{ loadingMore ? '加载中...' : '加载更多' }}
      </el-button>
    </div>

    <div v-if="loading" class="loading-hint">
      <i class="el-icon-loading"></i> 加载中...
    </div>
  </div>
</template>

<script>
import { momentAPI } from '@/api'

const MOOD_CONFIG = {
  happy: { label: '😊 开心', color: '#FF6B6B' },
  touched: { label: '🥺 感动', color: '#FFB347' },
  miss: { label: '🌙 想念', color: '#74B9FF' },
  love: { label: '❤️ 恋爱', color: '#FF6B9D' },
  sweet: { label: '🍬 甜蜜', color: '#FDCB6E' },
  daily: { label: '😌 日常', color: '#A29BFE' }
}

export default {
  name: 'MomentList',

  data() {
    return {
      list: [],
      filterMood: '',
      searchKeyword: '',
      page: 1,
      pageSize: 12,
      hasMore: true,
      loading: false,
      loadingMore: false
    }
  },

  mounted() {
    this.fetchList()
  },

  methods: {
    async fetchList(append = false) {
      if (!append) {
        this.page = 1
        this.loading = true
      } else {
        this.loadingMore = true
      }

      try {
        const params = {
          page: this.page,
          size: this.pageSize
        }
        if (this.filterMood) params.mood = this.filterMood
        if (this.searchKeyword) params.keyword = this.searchKeyword

        const res = await momentAPI.list(params)
        const data = res.data

        const rows = this.normalizePage(data)
        const items = rows.map(item => ({
          ...item,
          createdAt: item.createTime || item.createdAt || item.momentDate,
          photos: this.normalizePhotos(item.photos || []),
          expanded: false
        }))

        if (append) {
          this.list = [...this.list, ...items]
        } else {
          this.list = items
        }

        this.hasMore = items.length >= this.pageSize
      } catch {
        // handled by request interceptor
      } finally {
        this.loading = false
        this.loadingMore = false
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
      this.page++
      this.fetchList(true)
    },

    handleFilterChange() {
      this.fetchList()
    },

    isOwner(item) {
      return this.$store.state.userInfo &&
        item.authorId === this.$store.state.userInfo.id
    },

    toggleExpand(item) {
      this.$set(item, 'expanded', !item.expanded)
    },

    moodLabel(mood) {
      return MOOD_CONFIG[mood] ? MOOD_CONFIG[mood].label : '❤️ 恋爱'
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${month}-${day}`
    },

    previewPhoto(photos, index) {
      // el-image with preview-src-list handles this natively
    },

    handleEdit(item) {
      this.$router.push(`/moments/create?id=${item.id}`)
    },

    handleDelete(item) {
      this.$confirm('确定要删除这条恋爱瞬间吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await momentAPI.delete(item.id)
          this.$message.success('已删除')
          this.fetchList()
        } catch {
          // handled by interceptor
        }
      }).catch(() => {})
    }
  }
}
</script>

<style scoped lang="scss">
@use "sass:color";

$primary: #FF6B9D;

@mixin mood-gradient($color) {
  background: linear-gradient(135deg, $color, color.adjust($color, $lightness: 15%));
}

.moment-list {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

// Toolbar
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(255, 107, 157, 0.06);

  .toolbar-left {
    ::v-deep .el-radio-button__inner {
      border-radius: 20px;
      padding: 6px 16px;
      font-size: 13px;
    }
    ::v-deep .el-radio-button:first-child .el-radio-button__inner {
      border-left: 1px solid #DCDFE6;
    }
  }

  .toolbar-right {
    display: flex;
    align-items: center;
    gap: 10px;

    .search-input {
      width: 200px;
      ::v-deep .el-input__inner {
        border-radius: 20px;
      }
    }

    .create-btn {
      border-radius: 20px;
      background: linear-gradient(135deg, $primary, #FF8FB3);
      border: none;
      &:hover {
        background: linear-gradient(135deg, #FF8FB3, #FF6B9D);
      }
    }
  }
}

// Empty State
.empty-state {
  text-align: center;
  padding: 80px 20px;

  .empty-icon {
    font-size: 72px;
    color: $primary;
    display: block;
    margin-bottom: 16px;
  }

  .empty-text {
    font-size: 16px;
    color: #999;
    margin-bottom: 20px;
  }
}

// Grid
.moment-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;

  @media (max-width: 1024px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 640px) {
    grid-template-columns: 1fr;
  }
}

// Card
.moment-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(255, 107, 157, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 30px rgba(255, 107, 157, 0.15);
  }

  .mood-border {
    height: 3px;
  }

  &.mood-happy .mood-border { @include mood-gradient(#FF6B6B); }
  &.mood-touched .mood-border { @include mood-gradient(#FFB347); }
  &.mood-miss .mood-border { @include mood-gradient(#74B9FF); }
  &.mood-love .mood-border { @include mood-gradient($primary); }
  &.mood-sweet .mood-border { @include mood-gradient(#FDCB6E); }
  &.mood-daily .mood-border { @include mood-gradient(#A29BFE); }

  .card-header {
    display: flex;
    align-items: center;
    padding: 14px 16px 8px;
    gap: 10px;

    .author-avatar {
      flex-shrink: 0;
    }

    .author-name {
      font-weight: 600;
      font-size: 14px;
      color: #2C3E50;
      flex: 1;
    }

    .card-date {
      font-size: 12px;
      color: #bbb;
    }
  }

  .card-content {
    padding: 0 16px 12px;

    .content-text {
      font-size: 14px;
      line-height: 1.7;
      color: #555;
      margin: 0;
      white-space: pre-wrap;
      word-break: break-word;

      .expand-link {
        color: $primary;
        cursor: pointer;
        font-size: 13px;
        margin-left: 4px;
        user-select: none;
        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
}

// Photo Grid
.photo-grid {
  padding: 0 16px 12px;

  .photo-single {
    display: grid;
    grid-template-columns: 1fr;
    gap: 4px;
    border-radius: 10px;
    overflow: hidden;

    .photo-item {
      ::v-deep .el-image {
        width: 100%;
        height: 220px;
        img { object-fit: cover; }
      }
    }
  }

  .photo-double {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 4px;
    border-radius: 10px;
    overflow: hidden;

    .photo-item {
      ::v-deep .el-image {
        width: 100%;
        height: 180px;
        img { object-fit: cover; }
      }
    }
  }

  .photo-multi {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 4px;
    border-radius: 10px;
    overflow: hidden;

    .photo-item {
      ::v-deep .el-image {
        width: 100%;
        height: 120px;
        img { object-fit: cover; }
      }
    }
  }

  .photo-item {
    cursor: pointer;
    ::v-deep .el-image {
      display: block;
      border-radius: 4px;
    }
  }
}

// Card Footer
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px 14px;
  border-top: 1px solid #FEE0E6;

  .footer-left {
    display: flex;
    align-items: center;
    gap: 8px;

    .mood-tag {
      font-size: 12px;
      padding: 2px 10px;
      border-radius: 12px;
      color: #fff;
      white-space: nowrap;

      &.mood-tag-happy { background: #FF6B6B; }
      &.mood-tag-touched { background: #FFB347; }
      &.mood-tag-miss { background: #74B9FF; }
      &.mood-tag-love { background: $primary; }
      &.mood-tag-sweet { background: #FDCB6E; color: #8B6914; }
      &.mood-tag-daily { background: #A29BFE; }
    }

    .footer-date {
      font-size: 12px;
      color: #bbb;
    }
  }

  .footer-actions {
    display: flex;
    gap: 4px;

    .action-btn {
      color: #999;
      font-size: 12px;
      padding: 2px 6px;

      &:hover {
        color: $primary;
      }

      &.delete-btn:hover {
        color: #FF4757;
      }
    }
  }
}

// Load More
.load-more {
  text-align: center;
  margin-top: 24px;
  padding-bottom: 20px;

  .load-more-btn {
    border-radius: 20px;
    padding: 10px 36px;
    color: $primary;
    border-color: #FEE0E6;

    &:hover {
      background: #FFF5F7;
      border-color: $primary;
    }
  }
}

.loading-hint {
  text-align: center;
  padding: 30px;
  color: #999;
  font-size: 14px;
}
</style>
