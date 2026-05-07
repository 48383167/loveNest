<template>
  <div class="settings-page">
    <h2 class="text-gradient-love page-title">设置</h2>

    <div class="settings-layout">
      <!-- Left Menu -->
      <div class="settings-menu">
        <div
          v-for="item in menuItems" :key="item.key"
          class="menu-item"
          :class="{ active: activeSection === item.key }"
          @click="activeSection = item.key"
        >
          <i :class="item.icon"></i>
          <span>{{ item.label }}</span>
        </div>
      </div>

      <!-- Right Content -->
      <div class="settings-content">
        <!-- Profile Section -->
        <div v-if="activeSection === 'profile'" class="section-card">
          <h3>个人信息</h3>
          <div class="profile-form">
            <div class="avatar-section">
              <el-upload
                action=""
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleAvatarChange"
                accept="image/*"
              >
                <el-avatar :size="80" :src="avatarPreview || userInfo.avatar" class="avatar-upload">
                  <i v-if="!avatarPreview && !userInfo.avatar" class="el-icon-user-solid"></i>
                </el-avatar>
                <div class="avatar-tip">点击更换头像</div>
              </el-upload>
            </div>
            <el-form label-width="80px" class="info-form">
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" placeholder="你的昵称" maxlength="20" />
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="userInfo.username" disabled />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

        <!-- Share Section -->
        <div v-if="activeSection === 'share'" class="section-card">
          <h3>分享设置</h3>

          <!-- No active share: create form -->
          <div v-if="!activeShare" class="share-create">
            <p class="share-desc">生成一个分享链接，你的伴侣可以通过链接查看你们的恋爱记录（仅限查看）。</p>
            <el-form label-width="100px" class="share-form">
              <el-form-item label="查看密码">
                <el-input v-model="shareForm.password" type="password" show-password placeholder="选填，留空则无需密码" maxlength="20" />
              </el-form-item>
              <el-form-item label="有效期">
                <el-select v-model="shareForm.expireDays" style="width:100%">
                  <el-option :value="7" label="7天" />
                  <el-option :value="30" label="30天" />
                  <el-option :value="90" label="90天" />
                  <el-option :value="0" label="永久" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="creatingShare" @click="createShare">生成分享链接</el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- Active share: show info -->
          <div v-else class="share-active">
            <div class="share-info-item">
              <span class="info-label">分享链接</span>
              <div class="share-url-row">
                <el-input :value="shareUrl" readonly class="share-url-input" />
                <el-button type="primary" size="small" @click="copyShareUrl">复制</el-button>
              </div>
            </div>
            <div class="share-info-grid">
              <div class="share-info-item">
                <span class="info-label">浏览次数</span>
                <span class="info-value">{{ activeShare.viewCount || 0 }}</span>
              </div>
              <div class="share-info-item">
                <span class="info-label">过期时间</span>
                <span class="info-value">{{ activeShare.expiresAt || '永久有效' }}</span>
              </div>
              <div class="share-info-item">
                <span class="info-label">密码保护</span>
                <span class="info-value">{{ activeShare.hasPassword ? '已设置' : '未设置' }}</span>
              </div>
            </div>
            <div class="share-action">
              <el-button type="warning" size="small" :loading="disablingShare" @click="disableShare">停用并重新生成</el-button>
            </div>
          </div>
        </div>

        <!-- Theme Section -->
        <div v-if="activeSection === 'theme'" class="section-card">
          <h3>主题设置</h3>
          <div class="theme-picker">
            <div
              v-for="theme in themes" :key="theme.color"
              class="theme-swatch"
              :class="{ active: currentTheme === theme.color }"
              :style="{ background: theme.color }"
              @click="selectTheme(theme.color)"
            >
              <i v-if="currentTheme === theme.color" class="el-icon-check"></i>
            </div>
          </div>
          <div class="theme-preview">
            <div class="preview-card" :style="{ '--theme-color': currentTheme }">
              <div class="preview-header" :style="{ background: currentTheme }">示例卡片</div>
              <div class="preview-body">
                <p>这是一段预览文本</p>
                <div class="preview-btn" :style="{ background: currentTheme }">按钮</div>
              </div>
            </div>
          </div>
          <el-button @click="resetTheme">恢复默认</el-button>
        </div>

        <!-- Account Section -->
        <div v-if="activeSection === 'account'" class="section-card">
          <h3>账号安全</h3>
          <el-form ref="passwordForm" :model="passwordForm" label-width="100px" class="password-form">
            <el-form-item label="旧密码" required>
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" required>
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" required>
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingPassword" @click="changePassword" :disabled="!canChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>

          <div class="logout-section">
            <el-button type="danger" icon="el-icon-switch-button" @click="confirmLogout">退出登录</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { shareAPI, fileAPI, userAPI } from '@/api'

export default {
  name: 'Settings',
  data() {
    return {
      activeSection: 'profile',
      menuItems: [
        { key: 'profile', label: '个人信息', icon: 'el-icon-user' },
        { key: 'share', label: '分享设置', icon: 'el-icon-share' },
        { key: 'theme', label: '主题设置', icon: 'el-icon-brush' },
        { key: 'account', label: '账号安全', icon: 'el-icon-lock' }
      ],
      themes: [
        { color: '#FF6B9D' },
        { color: '#A55EEA' },
        { color: '#45AAF2' },
        { color: '#FFA502' },
        { color: '#2ED573' }
      ],
      currentTheme: '#FF6B9D',
      // Profile
      profileForm: { nickname: '' },
      avatarFile: null,
      avatarPreview: '',
      savingProfile: false,
      // Share
      activeShare: null,
      shareForm: { password: '', expireDays: 30 },
      creatingShare: false,
      disablingShare: false,
      // Account
      passwordForm: { oldPassword: '', newPassword: '', confirmPassword: '' },
      changingPassword: false
    }
  },
  computed: {
    userInfo() {
      return this.$store.state.userInfo || {}
    },
    shareUrl() {
      if (!this.activeShare || !this.activeShare.token) return ''
      return window.location.origin + '/share/' + this.activeShare.token
    },
    canChangePassword() {
      const { oldPassword, newPassword, confirmPassword } = this.passwordForm
      return oldPassword && newPassword && confirmPassword && newPassword === confirmPassword
    }
  },
  created() {
    this.profileForm.nickname = this.userInfo.nickname || ''
    this.currentTheme = this.$store.state.themeColor || '#FF6B9D'
    this.fetchShareInfo()
  },
  methods: {
    // Profile
    handleAvatarChange(file) {
      this.avatarFile = file.raw
      this.avatarPreview = URL.createObjectURL(file.raw)
    },
    async saveProfile() {
      this.savingProfile = true
      try {
        let avatar = this.userInfo.avatar || ''
        if (this.avatarFile) {
          const uploadRes = await fileAPI.upload(this.avatarFile)
          avatar = uploadRes.data.url
        }
        const res = await userAPI.updateProfile({
          nickname: this.profileForm.nickname,
          avatar
        })
        this.$store.commit('SET_USER', res.data)
        this.avatarFile = null
        this.avatarPreview = ''
        this.$message.success('个人信息已更新')
      } catch (e) {
        this.$message.error('保存失败')
      } finally {
        this.savingProfile = false
      }
    },
    // Share
    async fetchShareInfo() {
      try {
        const res = await shareAPI.getCurrent()
        if (res.data) {
          this.activeShare = res.data
        }
      } catch (e) {
        this.activeShare = null
      }
    },
    async createShare() {
      this.creatingShare = true
      try {
        const res = await shareAPI.create({
          password: this.shareForm.password || undefined,
          expireDays: this.shareForm.expireDays
        })
        if (res.data) {
          this.activeShare = res.data
          this.$message.success('分享链接已生成')
        }
      } catch (e) {
        this.$message.error('生成分享链接失败')
      } finally {
        this.creatingShare = false
      }
    },
    async disableShare() {
      try {
        await this.$confirm('停用后旧链接将失效，确认重新生成？', '确认停用', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch (e) {
        return
      }
      this.disablingShare = true
      try {
        await shareAPI.disable()
        this.activeShare = null
        this.shareForm = { password: '', expireDays: 30 }
        this.$message.success('已停用')
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.disablingShare = false
      }
    },
    copyShareUrl() {
      navigator.clipboard.writeText(this.shareUrl).then(() => {
        this.$message.success('分享链接已复制')
      }).catch(() => {
        this.$message.info('请手动复制: ' + this.shareUrl)
      })
    },
    // Theme
    selectTheme(color) {
      this.currentTheme = color
      this.$store.commit('SET_THEME', color)
      this.$message.success('主题已更新')
    },
    resetTheme() {
      this.currentTheme = '#FF6B9D'
      this.$store.commit('SET_THEME', '#FF6B9D')
      this.$message.success('已恢复默认主题')
    },
    // Account
    async changePassword() {
      if (!this.canChangePassword) return
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.$message.warning('两次输入的新密码不一致')
        return
      }
      this.changingPassword = true
      try {
        await userAPI.changePassword({
          oldPassword: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword
        })
        this.$message.success('密码修改成功')
        this.passwordForm = { oldPassword: '', newPassword: '', confirmPassword: '' }
      } catch (e) {
        this.$message.error('修改失败')
      } finally {
        this.changingPassword = false
      }
    },
    confirmLogout() {
      this.$confirm('确定要退出登录吗？', '确认退出', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }).then(() => {
        this.$store.dispatch('logout')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$love: #FF4757;
$bg: #FFF5F7;
$border: #FEE0E6;

.settings-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  margin-bottom: 24px;
}

// Layout
.settings-layout {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

// Left Menu
.settings-menu {
  width: 180px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 8px 0;
}

.menu-item {
  padding: 14px 20px;
  cursor: pointer;
  font-size: 14px;
  color: #555;
  transition: all 0.15s;
  display: flex;
  align-items: center;
  gap: 10px;
  border-left: 3px solid transparent;
  i { font-size: 16px; }
  &:hover { background: $bg; color: $primary; }
  &.active {
    background: $bg;
    color: $primary;
    font-weight: 600;
    border-left-color: $primary;
  }
}

// Right Content
.settings-content {
  flex: 1;
}

.section-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 24px;
  h3 { font-size: 17px; margin: 0 0 20px; color: #2C3E50; }
}

// Profile
.profile-form { display: flex; gap: 32px; }
.avatar-section {
  text-align: center;
  flex-shrink: 0;
  .avatar-upload {
    cursor: pointer;
    transition: opacity 0.2s;
    &:hover { opacity: 0.8; }
  }
  .avatar-tip {
    font-size: 12px;
    color: #999;
    margin-top: 8px;
  }
}
.info-form { flex: 1; }

// Share
.share-create {
  .share-desc {
    font-size: 14px;
    color: #7F8C8D;
    margin: 0 0 20px;
    line-height: 1.6;
  }
  .share-form {
    max-width: 400px;
  }
}

.share-active {
  .share-info-item {
    margin-bottom: 16px;
    .info-label {
      display: block;
      font-size: 13px;
      color: #95A5A6;
      margin-bottom: 6px;
    }
    .info-value {
      font-size: 14px;
      color: #2C3E50;
    }
  }
  .share-url-row {
    display: flex;
    gap: 10px;
    .share-url-input { flex: 1; }
  }
  .share-info-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    padding: 16px;
    background: $bg;
    border-radius: 10px;
  }
  .share-action { margin-top: 8px; }
}

// Theme
.theme-picker { display: flex; gap: 14px; margin-bottom: 24px; }
.theme-swatch {
  width: 48px; height: 48px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s, box-shadow 0.2s;
  i { color: #fff; font-size: 20px; }
  &:hover { transform: scale(1.1); }
  &.active {
    transform: scale(1.15);
    box-shadow: 0 0 0 4px rgba(255, 107, 157, 0.25);
  }
}

.theme-preview {
  margin-bottom: 20px;
  .preview-card {
    width: 200px;
    border-radius: 12px;
    overflow: hidden;
    border: 1px solid #eee;
  }
  .preview-header {
    padding: 12px;
    color: #fff;
    font-size: 13px;
    text-align: center;
  }
  .preview-body {
    padding: 16px;
    font-size: 13px;
    p { margin: 0 0 10px; color: #888; }
  }
  .preview-btn {
    display: inline-block;
    padding: 6px 18px;
    color: #fff;
    border-radius: 20px;
    font-size: 12px;
  }
}

// Account
.password-form { max-width: 400px; }
.logout-section {
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid $border;
}
</style>
