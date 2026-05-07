<template>
  <div class="main-layout">
    <aside class="sidebar" :class="{ open: mobileMenuOpen }">
      <div class="logo-area">
        <div class="logo-mark">LN</div>
        <div>
          <span class="logo-text">Love Nest</span>
          <span class="logo-sub">Memory Studio</span>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="nav-menu"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#fff"
        router
        @select="mobileMenuOpen = false"
      >
        <el-menu-item index="/home">
          <i class="el-icon-s-home"></i>
          <span>恋爱小屋</span>
        </el-menu-item>
        <el-menu-item index="/timeline">
          <i class="el-icon-video-play"></i>
          <span>时光轴</span>
        </el-menu-item>
        <el-menu-item index="/moments">
          <i class="el-icon-star-on"></i>
          <span>恋爱瞬间</span>
        </el-menu-item>
        <el-menu-item index="/letters">
          <i class="el-icon-message"></i>
          <span>情书</span>
        </el-menu-item>
        <el-menu-item index="/album">
          <i class="el-icon-picture"></i>
          <span>相册</span>
        </el-menu-item>
        <el-menu-item index="/map">
          <i class="el-icon-location"></i>
          <span>恋爱地图</span>
        </el-menu-item>
        <el-menu-item index="/wishes">
          <i class="el-icon-circle-check"></i>
          <span>心愿清单</span>
        </el-menu-item>
        <el-menu-item index="/capsule">
          <i class="el-icon-timer"></i>
          <span>时间胶囊</span>
        </el-menu-item>
        <el-menu-item index="/diary">
          <i class="el-icon-notebook-2"></i>
          <span>恋爱日记</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-note">
        <span class="note-label">今日小签</span>
        <p>{{ dailyNote }}</p>
      </div>
    </aside>

    <div class="main-area">
      <header class="header-bar">
        <div class="header-left">
          <el-button class="mobile-menu-btn" icon="el-icon-menu" circle @click="mobileMenuOpen = true" />
          <div>
            <h2 class="page-title">{{ currentRoute }}</h2>
            <p class="page-subtitle">{{ routeSubtitle }}</p>
          </div>
        </div>
        <div class="user-area">
          <el-button type="primary" size="small" icon="el-icon-edit-outline" round @click="$router.push('/moments/create')">
            记录
          </el-button>
          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="profile-chip">
              <el-avatar :size="34" :src="avatarUrl" icon="el-icon-user-solid"></el-avatar>
              <span class="nickname">{{ nickname }}</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="settings" icon="el-icon-setting">设置</el-dropdown-item>
              <el-dropdown-item command="logout" icon="el-icon-switch-button">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </header>

      <main class="main-content">
        <router-view />
      </main>
    </div>

    <div v-if="mobileMenuOpen" class="mobile-mask" @click="mobileMenuOpen = false"></div>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'MainLayout',
  data() {
    return {
      mobileMenuOpen: false,
      notes: [
        '把今天最想留住的一秒写下来。',
        '给一张普通照片起一个只属于你们的名字。',
        '记录一次微小但真实的心动。',
        '把今天的心情变成一封短短信。',
        '选一个地方，给它贴上你们的回忆标签。'
      ]
    }
  },
  computed: {
    ...mapState(['userInfo']),
    activeMenu() {
      const path = this.$route.path
      return '/' + path.split('/')[1]
    },
    currentRoute() {
      return this.$route.meta.title || 'Love Nest'
    },
    avatarUrl() {
      return (this.userInfo && this.userInfo.avatar) || ''
    },
    nickname() {
      return (this.userInfo && this.userInfo.nickname) || '小可爱'
    },
    routeSubtitle() {
      const map = {
        '/home': '今天也有新的故事可以收进来',
        '/timeline': '把零散日子连成一条发光的线',
        '/moments': '照片、地点、心情，都在这里汇合',
        '/letters': '慢一点说，也算郑重',
        '/album': '把画面整理成章节',
        '/map': '给回忆一个坐标',
        '/wishes': '一起期待下一件小事',
        '/capsule': '把现在寄给未来',
        '/diary': '认真过日子的证据',
        '/settings': '让小屋更像你们'
      }
      return map[this.activeMenu] || 'Love Nest'
    },
    dailyNote() {
      const dateKey = new Date().toISOString().slice(0, 10)
      const seed = dateKey.split('').reduce((sum, ch) => sum + ch.charCodeAt(0), 0)
      return this.notes[seed % this.notes.length]
    }
  },
  methods: {
    handleUserCommand(command) {
      if (command === 'settings') {
        this.$router.push('/settings')
      }
      if (command === 'logout') {
        this.$store.dispatch('logout')
        this.$router.push('/login')
      }
    }
  },
  mounted() {
    this.$store.dispatch('fetchProfile').catch(() => {
      // Request interceptor already shows the message; keep the shell usable.
    })
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 236px;
  min-width: 236px;
  background:
    linear-gradient(180deg, rgba(32, 30, 41, 0.96) 0%, rgba(75, 54, 78, 0.96) 52%, rgba(255, 107, 157, 0.95) 100%),
    linear-gradient(135deg, #FF6B9D, #FF4757);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  position: relative;
  z-index: 30;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  margin-bottom: 8px;
}

.logo-mark {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  color: #fff;
  font-size: 14px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.26);
}

.logo-text {
  display: block;
  font-size: 19px;
  font-weight: 700;
  color: #fff;
}

.logo-sub {
  display: block;
  margin-top: 2px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.64);
}

.nav-menu {
  flex: 1;
  border-right: none;

  .el-menu-item {
    height: 48px;
    line-height: 48px;
    margin: 3px 12px;
    border-radius: 12px;
    font-size: 14px;
    color: rgba(255, 255, 255, 0.85);

    i {
      margin-right: 8px;
      font-size: 16px;
    }

    &:hover {
      background: rgba(255, 255, 255, 0.15) !important;
      color: #fff !important;
    }

    &.is-active {
      background: rgba(255, 255, 255, 0.2) !important;
      color: #fff !important;
      font-weight: 600;
      box-shadow: inset 3px 0 0 rgba(255, 255, 255, 0.7);
    }
  }
}

.sidebar-note {
  margin: 14px;
  padding: 14px;
  border-radius: 14px;
  color: #fff;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.16);

  .note-label {
    display: block;
    font-size: 12px;
    opacity: 0.7;
    margin-bottom: 6px;
  }

  p {
    margin: 0;
    font-size: 13px;
    line-height: 1.6;
  }
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: linear-gradient(180deg, #FFF9FB 0%, #FFF2F5 100%);
}

.header-bar {
  min-height: 68px;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 28px;
  box-shadow: 0 1px 8px rgba(255, 107, 157, 0.08);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #2C3E50;
  margin: 0;
}

.page-subtitle {
  margin: 4px 0 0;
  font-size: 12px;
  color: #98A1A9;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;

  .nickname {
    font-size: 14px;
    color: #2C3E50;
  }
}

.profile-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 8px 5px 5px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid #FEE0E6;
}

.mobile-menu-btn {
  display: none;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 22px;
}

.mobile-mask {
  display: none;
}

@media (max-width: 820px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    bottom: 0;
    transform: translateX(-100%);
    transition: transform 0.25s ease;

    &.open {
      transform: translateX(0);
    }
  }

  .mobile-mask {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 20;
    background: rgba(44, 62, 80, 0.28);
  }

  .mobile-menu-btn {
    display: inline-flex;
    flex-shrink: 0;
  }

  .header-bar {
    padding: 10px 14px;
  }

  .page-subtitle {
    display: none;
  }

  .user-area .nickname {
    display: none;
  }

  .main-content {
    padding: 14px;
  }
}
</style>
