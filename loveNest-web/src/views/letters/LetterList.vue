<template>
  <div class="letter-list">
    <!-- Top Bar -->
    <div class="top-bar">
      <h2 class="page-title">
        <i class="el-icon-message"></i> 情书盒子
      </h2>
      <el-button
        type="primary"
        icon="el-icon-edit-outline"
        size="small"
        class="write-btn"
        @click="$router.push('/letters/write')"
      >
        写情书
      </el-button>
    </div>

    <!-- Empty State -->
    <div v-if="!loading && list.length === 0" class="empty-state">
      <div class="empty-envelope">
        <i class="el-icon-message empty-icon"></i>
      </div>
      <p class="empty-text">还没有情书，快写一封吧~</p>
      <el-button type="primary" round @click="$router.push('/letters/write')">
        写第一封情书
      </el-button>
    </div>

    <!-- Envelope Grid -->
    <div v-else class="letter-grid">
      <div
        v-for="item in list"
        :key="item.id"
        class="envelope-card"
        :class="{ unread: !item.isRead }"
        @click="openLetter(item)"
      >
        <!-- Envelope Flap -->
        <div class="envelope-flap" :class="{ open: item.isRead }">
          <div class="flap-triangle" />
        </div>

        <!-- Envelope Body -->
        <div class="envelope-body">
          <!-- Lock icon for secret letters -->
          <i v-if="item.isSecret" class="el-icon-lock lock-icon" />

          <!-- Read indicator -->
          <div class="read-indicator">
            <i v-if="item.isRead" class="el-icon-message-opened"></i>
            <span v-else class="unread-dot"></span>
          </div>

          <!-- Sender -->
          <div class="sender-info">
            <el-avatar
              :size="32"
              :src="item.senderAvatar"
              class="sender-avatar"
            >
              {{ (item.senderNickname || '?')[0] }}
            </el-avatar>
            <span class="sender-name">{{ item.senderNickname }}</span>
          </div>

          <!-- Title -->
          <h4 class="letter-title">{{ item.title || '一封情书' }}</h4>

          <!-- Date -->
          <span class="letter-date">{{ formatDate(item.createTime) }}</span>
        </div>
      </div>
    </div>

    <!-- Load More -->
    <div v-if="hasMore && list.length > 0" class="load-more">
      <el-button
        :loading="loadingMore"
        round
        plain
        @click="loadMore"
      >
        {{ loadingMore ? '加载中...' : '加载更多' }}
      </el-button>
    </div>

    <!-- Letter Modal -->
    <el-dialog
      :visible.sync="letterVisible"
      :title="null"
      width="600px"
      top="5vh"
      custom-class="letter-modal"
      :close-on-click-modal="false"
    >
      <div v-if="currentLetter" class="letter-paper">
        <!-- Decorative Header -->
        <div class="paper-header">
          <div class="header-ornament">
            <span class="ornament-line"></span>
            <i class="el-icon-star-on ornament-star"></i>
            <span class="ornament-line"></span>
          </div>
          <p class="paper-sender">
            {{ currentLetter.senderNickname || '匿名' }}
            <span class="paper-to">呈</span>
          </p>
          <p class="paper-title">
            {{ currentLetter.title || '一封情书' }}
          </p>
          <p class="paper-date">{{ fullDate(currentLetter.createTime) }}</p>
        </div>

        <div class="paper-content">
          {{ currentLetter.content }}
        </div>

        <div class="paper-footer">
          <i class="el-icon-message-solid footer-icon"></i>
          <span>Love Nest</span>
        </div>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button
          v-if="currentLetter && !currentLetter.isRead"
          type="primary"
          round
          size="small"
          @click="markRead"
        >
          标记已读
        </el-button>
        <el-button round size="small" @click="letterVisible = false">
          关闭
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { letterAPI } from '@/api'

export default {
  name: 'LetterList',

  data() {
    return {
      list: [],
      page: 1,
      pageSize: 12,
      hasMore: true,
      loading: false,
      loadingMore: false,
      letterVisible: false,
      currentLetter: null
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
        const params = { page: this.page, size: this.pageSize }
        const res = await letterAPI.list(params)
        const data = res.data

        const items = this.normalizePage(data).map(item => ({
          ...item,
          isSecret: Number(item.isSecret || 0),
          isRead: Number(item.isRead || 0)
        }))

        if (append) {
          this.list = [...this.list, ...items]
        } else {
          this.list = items
        }

        this.hasMore = items.length >= this.pageSize
      } catch {
        // handled by interceptor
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

    loadMore() {
      this.page++
      this.fetchList(true)
    },

    async openLetter(letter) {
      try {
        const res = await letterAPI.get(letter.id)
        this.currentLetter = res.data
        this.letterVisible = true
      } catch {
        // handled by interceptor
      }
    },

    async markRead() {
      // If there's a read endpoint, call it.
      // For now, optimistically mark as read.
      this.currentLetter.isRead = true
      const idx = this.list.findIndex(l => l.id === this.currentLetter.id)
      if (idx !== -1) {
        this.$set(this.list[idx], 'isRead', true)
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${month}-${day}`
    },

    fullDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${year}年${month}月${day}日`
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$cream: #FFF9E6;
$envelope-pink: #FFF0F3;

.letter-list {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

// Top Bar
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;

  .page-title {
    margin: 0;
    font-size: 22px;
    color: #2C3E50;

    i {
      color: $primary;
      margin-right: 8px;
    }
  }

  .write-btn {
    border-radius: 20px;
    background: linear-gradient(135deg, $primary, #FF8FB3);
    border: none;

    &:hover {
      background: linear-gradient(135deg, #FF8FB3, $primary);
    }
  }
}

// Empty State
.empty-state {
  text-align: center;
  padding: 80px 20px;

  .empty-envelope {
    margin-bottom: 16px;

    .empty-icon {
      font-size: 72px;
      color: #FDCB6E;
    }
  }

  .empty-text {
    font-size: 16px;
    color: #999;
    margin-bottom: 20px;
  }
}

// Letter Grid
.letter-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;

  @media (max-width: 900px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 560px) {
    grid-template-columns: 1fr;
  }
}

// Envelope Card
.envelope-card {
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-6px);

    .envelope-flap {
      transform: rotateX(5deg);
    }
  }

  &.unread {
    .envelope-body {
      box-shadow: 0 6px 24px rgba(255, 107, 157, 0.12);
    }
  }
}

.envelope-flap {
  position: relative;
  height: 36px;
  transition: transform 0.3s;
  transform-origin: top center;

  .flap-triangle {
    width: 0;
    height: 0;
    border-left: 50% solid transparent;
    border-right: 50% solid transparent;
    border-bottom: 36px solid #FFE0E8;
    margin: 0 auto;
    position: relative;

    // Draw as a centered triangle using clip-path on a full-width div instead
    width: 100%;
    height: 100%;
    background: #FFE0E8;
    clip-path: polygon(50% 0%, 0% 100%, 100% 100%);
  }

  &.open .flap-triangle {
    background: #FFF0F5;
  }

  &.open {
    transform: rotateX(180deg);
    .flap-triangle {
      background: #FFFAFB;
    }
  }
}

.envelope-body {
  position: relative;
  background: linear-gradient(180deg, #FFFEF0 0%, #FFF9E6 100%);
  border: 2px solid #FEE0E6;
  border-radius: 6px 6px 16px 16px;
  padding: 24px 20px 22px;
  min-height: 170px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 16px rgba(255, 107, 157, 0.06);

  .lock-icon {
    position: absolute;
    top: 12px;
    right: 14px;
    font-size: 16px;
    color: #FDCB6E;
  }

  .read-indicator {
    position: absolute;
    top: 12px;
    left: 14px;

    i {
      font-size: 18px;
      color: #ccc;
    }

    .unread-dot {
      display: inline-block;
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background: $primary;
      box-shadow: 0 0 6px rgba(255, 107, 157, 0.4);
    }
  }

  .sender-info {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 6px;
    margin-bottom: 16px;

    .sender-avatar {
      flex-shrink: 0;
    }

    .sender-name {
      font-weight: 600;
      font-size: 14px;
      color: #555;
    }
  }

  .letter-title {
    margin: 0 0 auto;
    font-size: 16px;
    color: #2C3E50;
    font-weight: 600;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .letter-date {
    margin-top: 14px;
    font-size: 12px;
    color: #bbb;
    text-align: right;
  }
}

// Load More
.load-more {
  text-align: center;
  margin-top: 30px;
  padding-bottom: 20px;

  .el-button {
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
</style>

<style lang="scss">
// Global style for the letter modal (not scoped so it overrides el-dialog)
$primary: #FF6B9D;

.letter-modal {
  border-radius: 20px;
  overflow: hidden;

  .el-dialog__header {
    border-bottom: none;
    padding: 0;
  }

  .el-dialog__body {
    padding: 0;
  }

  .el-dialog__footer {
    border-top: 1px solid #FEE0E6;
    padding: 16px 24px;
    text-align: center;
  }
}

.letter-paper {
  background: linear-gradient(
    180deg,
    #FFFEF0 0%,
    #FFF9E6 30%,
    #FFFDF5 60%,
    #FFF9E6 100%
  );
  padding: 48px 40px 32px;
  position: relative;

  // Paper lines
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 40px;
    right: 40px;
    bottom: 0;
    background: repeating-linear-gradient(
      0deg,
      transparent,
      transparent 31px,
      rgba(255, 107, 157, 0.04) 31px,
      rgba(255, 107, 157, 0.04) 32px
    );
    pointer-events: none;
  }

  .paper-header {
    text-align: center;
    margin-bottom: 36px;
    position: relative;
    z-index: 1;

    .header-ornament {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      margin-bottom: 20px;

      .ornament-line {
        width: 60px;
        height: 1px;
        background: linear-gradient(
          90deg,
          transparent,
          $primary,
          transparent
        );
      }

      .ornament-star {
        color: #FDCB6E;
        font-size: 16px;
      }
    }

    .paper-sender {
      font-size: 18px;
      font-weight: 600;
      color: $primary;
      margin: 0 0 8px;

      .paper-to {
        font-size: 13px;
        color: #bbb;
        margin-left: 8px;
        font-weight: 400;
      }
    }

    .paper-title {
      font-size: 22px;
      font-weight: 700;
      color: #2C3E50;
      margin: 0 0 8px;
    }

    .paper-date {
      font-size: 13px;
      color: #ccc;
      margin: 0;
    }
  }

  .paper-content {
    position: relative;
    z-index: 1;
    font-size: 15px;
    line-height: 32px;
    color: #555;
    white-space: pre-wrap;
    word-break: break-word;
    min-height: 120px;
    font-family: 'STKaiti', 'KaiTi', '楷体', 'Noto Serif SC', serif;
  }

  .paper-footer {
    text-align: center;
    margin-top: 36px;
    padding-top: 20px;
    position: relative;
    z-index: 1;
    color: #ccc;
    font-size: 13px;

    .footer-icon {
      margin-right: 6px;
      color: $primary;
    }
  }
}
</style>
