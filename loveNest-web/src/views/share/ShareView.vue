<template>
  <div class="share-view">
    <!-- Password Gate -->
    <div v-if="!authenticated" class="password-gate">
      <div class="gate-card">
        <div class="heart-icon">&#x1F495;</div>
        <h2>恋爱回忆录</h2>
        <p class="subtitle">TA邀请你查看恋爱记录</p>
        <el-input
          v-if="needsPassword"
          v-model="password"
          type="password"
          placeholder="请输入查看密码"
          prefix-icon="el-icon-lock"
          @keyup.enter.native="handleAccess"
        />
        <el-button type="primary" :loading="loading" @click="handleAccess" class="access-btn">
          {{ needsPassword ? '验证密码' : '点击查看' }}
        </el-button>
        <p v-if="error" class="error-msg">{{ error }}</p>
      </div>
    </div>

    <!-- Content View (read-only dashboard) -->
    <div v-else class="share-content">
      <header class="share-header">
        <h1>恋爱回忆录</h1>
        <p>在这里，记录着属于你们的甜蜜时光</p>
      </header>

      <!-- Love Tree -->
      <section class="tree-section">
        <el-card>
          <LoveTree v-if="treeState" v-bind="treeState" />
          <el-skeleton v-else :rows="4" animated />
        </el-card>
      </section>

      <!-- Moments -->
      <section class="moments-section">
        <h3>甜蜜瞬间</h3>
        <div class="moment-grid">
          <el-card v-for="m in moments" :key="m.id" class="moment-card">
            <div class="moment-header">
              <el-avatar :size="32">{{ m.authorNickname ? m.authorNickname[0] : 'TA' }}</el-avatar>
              <span class="author-name">{{ m.authorNickname }}</span>
              <el-tag :color="m.moodColor" size="mini" effect="dark">{{ m.mood }}</el-tag>
            </div>
            <p class="moment-content">{{ m.content }}</p>
            <div class="moment-photos" v-if="m.photos && m.photos.length">
              <el-image
                v-for="(p, i) in m.photos.slice(0, 4)"
                :key="i"
                :src="p"
                fit="cover"
                class="moment-thumb"
                :preview-src-list="m.photos"
              />
            </div>
            <div class="moment-footer">
              <span class="moment-date">{{ m.momentDate || m.createTime }}</span>
            </div>
          </el-card>
        </div>
        <div v-if="moments.length === 0 && !loadingMoments" class="empty-state">
          <p>还没有记录瞬间~</p>
        </div>
        <el-button v-if="hasMore" type="text" :loading="loadingMoments" @click="loadMore">
          加载更多
        </el-button>
      </section>

      <footer class="share-footer">
        <p>Made with love by Love Nest</p>
      </footer>
    </div>
  </div>
</template>

<script>
import { publicAPI } from '@/api'
import LoveTree from '@/components/love/LoveTree.vue'

export default {
  name: 'ShareView',
  components: { LoveTree },
  data() {
    return {
      authenticated: false,
      needsPassword: false,
      password: '',
      loading: false,
      error: '',
      treeState: null,
      moments: [],
      page: 1,
      hasMore: true,
      loadingMoments: false
    }
  },
  computed: {
    token() {
      return this.$route.params.token
    }
  },
  async mounted() {
    await this.handleAccess()
  },
  methods: {
    async handleAccess() {
      this.loading = true
      this.error = ''
      try {
        const res = await publicAPI.access(this.token, this.password)
        if (res.data && res.data.validated) {
          this.authenticated = true
          this.loadContent()
        }
      } catch (e) {
        if (e.message && e.message.includes('密码')) {
          this.needsPassword = true
          this.error = '密码错误，请重试'
        } else {
          this.error = e.message || '链接无效或已过期'
        }
      } finally {
        this.loading = false
      }
    },
    async loadContent() {
      try {
        const [treeRes, momentsRes] = await Promise.all([
          publicAPI.getTree(this.token),
          publicAPI.getMoments(this.token, { page: 1, size: 10 })
        ])
        this.treeState = treeRes.data
        this.moments = momentsRes.data ? momentsRes.data.records : []
        this.hasMore = momentsRes.data && momentsRes.data.current < momentsRes.data.pages
        this.page = 1
      } catch (e) {
        this.error = '加载失败'
      }
    },
    async loadMore() {
      this.loadingMoments = true
      try {
        const res = await publicAPI.getMoments(this.token, { page: this.page + 1, size: 10 })
        const records = res.data ? res.data.records : []
        this.moments.push(...records)
        this.page++
        this.hasMore = res.data && res.data.current < res.data.pages
      } finally {
        this.loadingMoments = false
      }
    }
  }
}
</script>

<style scoped lang="scss">
.share-view {
  min-height: 100vh;
  background: linear-gradient(135deg, #FFF5F7 0%, #FFE8EC 50%, #FFF0F3 100%);
}

.password-gate {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;

  .gate-card {
    background: white;
    border-radius: 24px;
    padding: 48px 40px;
    text-align: center;
    box-shadow: 0 10px 40px rgba(255, 107, 157, 0.15);
    max-width: 400px;
    width: 90%;

    .heart-icon {
      font-size: 56px;
      margin-bottom: 16px;
      animation: float 3s ease-in-out infinite;
    }

    h2 {
      font-size: 24px;
      color: #2C3E50;
      margin: 0 0 8px;
    }

    .subtitle {
      color: #95A5A6;
      font-size: 14px;
      margin-bottom: 24px;
    }

    .access-btn {
      margin-top: 16px;
      width: 100%;
    }

    .error-msg {
      color: #FF4757;
      font-size: 13px;
      margin-top: 12px;
    }
  }
}

.share-content {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;

  .share-header {
    text-align: center;
    padding: 32px 0;

    h1 {
      font-size: 28px;
      color: #2C3E50;
      margin: 0 0 8px;
    }

    p {
      color: #95A5A6;
      margin: 0;
    }
  }

  .tree-section {
    margin-bottom: 32px;
  }

  .moments-section {
    h3 {
      font-size: 20px;
      color: #2C3E50;
      margin-bottom: 16px;
    }

    .moment-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
    }

    .moment-card {
      border-radius: 16px;

      .moment-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;

        .author-name {
          font-weight: 600;
          color: #2C3E50;
          font-size: 14px;
        }
      }

      .moment-content {
        color: #555;
        line-height: 1.6;
        font-size: 14px;
      }

      .moment-photos {
        display: flex;
        gap: 6px;
        margin: 12px 0;

        .moment-thumb {
          width: 80px;
          height: 80px;
          border-radius: 8px;
          object-fit: cover;
        }
      }

      .moment-footer {
        margin-top: 8px;

        .moment-date {
          font-size: 12px;
          color: #95A5A6;
        }
      }
    }
  }

  .empty-state {
    text-align: center;
    padding: 40px;
    color: #95A5A6;
  }

  .share-footer {
    text-align: center;
    padding: 32px 0;
    color: #95A5A6;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}
</style>
