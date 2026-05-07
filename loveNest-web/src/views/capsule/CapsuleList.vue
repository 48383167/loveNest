<template>
  <div class="capsule-page">
    <div class="page-header">
      <h2 class="text-gradient-love">时间胶囊</h2>
      <el-button type="primary" icon="el-icon-plus" @click="openCreateDialog">埋下时间胶囊</el-button>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="capsule-tabs">
      <el-tab-pane label="已解锁" name="unlocked">
        <div v-if="unlockedCapsules.length" class="capsule-grid">
          <div v-for="capsule in unlockedCapsules" :key="capsule.id" class="capsule-card unlocked-card">
            <div class="card-badge-open">
              <i class="el-icon-unlock"></i> 已解锁
            </div>
            <div class="capsule-glow" v-if="viewingCapsule === capsule.id"></div>
            <div class="card-content" @click="viewCapsule(capsule)">
              <div class="capsule-icon open-icon">&#x1F4E6;</div>
              <h3>{{ capsule.title }}</h3>
              <p class="capsule-text">{{ capsule.content }}</p>
              <div v-if="capsule.photoUrl" class="capsule-photo">
                <el-image :src="capsule.photoUrl" fit="cover" :preview-src-list="[capsule.photoUrl]" />
              </div>
              <div class="capsule-meta">
                <span>{{ capsule.author }}</span>
                <span>{{ capsule.createDate }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <i class="el-icon-unlock"></i>
          <p>还没有解锁的时间胶囊</p>
        </div>
      </el-tab-pane>

      <el-tab-pane label="未解锁" name="locked">
        <div v-if="lockedCapsules.length" class="capsule-grid">
          <div v-for="capsule in lockedCapsules" :key="capsule.id" class="capsule-card locked-card">
            <div class="card-badge-locked">
              <i class="el-icon-lock"></i> 锁定中
            </div>
            <div class="locked-content">
              <div class="capsule-icon lock-icon">
                <i class="el-icon-lock"></i>
              </div>
              <h3 v-if="capsule.showTitle" class="locked-title">{{ capsule.title }}</h3>
              <h3 v-else class="locked-title blurred">?????</h3>
              <div class="unlock-date">
                <i class="el-icon-timer"></i>
                {{ capsule.unlockDate }}
              </div>
              <div class="countdown">
                还有 <span class="countdown-days">{{ daysUntil(capsule.unlockDate) }}</span> 天解锁
              </div>
              <div v-if="capsule.content" class="preview-blur">
                {{ capsule.content.slice(0, 30) }}...
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <i class="el-icon-lock"></i>
          <p>还没有未解锁的时间胶囊</p>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- Create Dialog -->
    <el-dialog title="埋下时间胶囊" :visible.sync="createDialogVisible" width="520px" :close-on-click-modal="false">
      <el-form ref="capsuleForm" :model="capsuleForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="capsuleForm.title" placeholder="给未来的胶囊取个名字" maxlength="30" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="capsuleForm.content" type="textarea" :rows="4" placeholder="写下你想封存的话..." />
        </el-form-item>
        <el-form-item label="照片">
          <el-upload
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handlePhotoChange"
            accept="image/*"
          >
            <div class="photo-upload-box">
              <img v-if="photoPreviewUrl" :src="photoPreviewUrl" class="photo-preview" />
              <i v-else class="el-icon-plus upload-icon"></i>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="解锁日期" required>
          <el-date-picker
            v-model="capsuleForm.unlockDate"
            type="date"
            placeholder="选择未来的某一天"
            :picker-options="{ disabledDate: disablePastDates }"
            value-format="yyyy-MM-dd"
            style="width:100%"
          />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="createCapsule" :disabled="!canCreate">埋下胶囊</el-button>
      </span>
    </el-dialog>

    <!-- View Dialog (unlocked capsule detail) -->
    <el-dialog title="时间胶囊" :visible.sync="viewDialogVisible" width="560px">
      <div v-if="viewingCapsuleData" class="capsule-detail" :class="{ 'pulse-anim': pulseAnim }">
        <div class="detail-celebration">&#x1F389; 胶囊已解锁 &#x1F389;</div>
        <h2>{{ viewingCapsuleData.title }}</h2>
        <p class="detail-content">{{ viewingCapsuleData.content }}</p>
        <div v-if="viewingCapsuleData.photoUrl" class="detail-photo">
          <el-image :src="viewingCapsuleData.photoUrl" fit="contain" :preview-src-list="[viewingCapsuleData.photoUrl]" />
        </div>
        <div class="detail-meta">
          <span>作者：{{ viewingCapsuleData.author }}</span>
          <span>创建时间：{{ viewingCapsuleData.createDate }}</span>
          <span>解锁时间：{{ viewingCapsuleData.unlockDate }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { capsuleAPI, fileAPI } from '@/api'

export default {
  name: 'CapsuleList',
  data() {
    return {
      capsules: [],
      activeTab: 'unlocked',
      createDialogVisible: false,
      viewDialogVisible: false,
      creating: false,
      viewingCapsule: null,
      viewingCapsuleData: null,
      pulseAnim: false,
      photoFile: null,
      photoPreviewUrl: '',
      capsuleForm: { title: '', content: '', unlockDate: '' }
    }
  },
  computed: {
    unlockedCapsules() {
      const now = this.todayStr()
      return this.capsules.filter(c => c.isUnlocked === 1 || c.unlockDate <= now)
    },
    lockedCapsules() {
      const now = this.todayStr()
      return this.capsules.filter(c => c.isUnlocked !== 1 && c.unlockDate > now)
    },
    canCreate() {
      return this.capsuleForm.title.trim() && this.capsuleForm.content.trim() && this.capsuleForm.unlockDate
    }
  },
  created() {
    this.fetchCapsules()
  },
  methods: {
    todayStr() {
      return new Date().toISOString().slice(0, 10)
    },
    async fetchCapsules() {
      try {
        const res = await capsuleAPI.list()
        this.capsules = (res.data || []).map(this.normalizeCapsule)
      } catch (e) {
        this.$message.error('加载胶囊失败')
      }
    },
    daysUntil(dateStr) {
      if (!dateStr) return 0
      const target = new Date(dateStr)
      const now = new Date()
      const diff = Math.ceil((target - now) / (1000 * 60 * 60 * 24))
      return Math.max(0, diff)
    },
    disablePastDates(date) {
      return date.getTime() < Date.now() - 86400000
    },
    handlePhotoChange(file) {
      this.photoFile = file.raw
      this.photoPreviewUrl = URL.createObjectURL(file.raw)
    },
    openCreateDialog() {
      this.capsuleForm = { title: '', content: '', unlockDate: '' }
      this.photoFile = null
      this.photoPreviewUrl = ''
      this.createDialogVisible = true
    },
    async createCapsule() {
      if (!this.canCreate) return
      this.creating = true
      try {
        let photoUrl = ''
        if (this.photoFile) {
          const res = await fileAPI.upload(this.photoFile)
          photoUrl = res.data.url
        }
        await capsuleAPI.create({
          ...this.capsuleForm,
          photoUrl
        })
        this.$message.success('胶囊已埋下，等待未来解锁~')
        this.createDialogVisible = false
        this.fetchCapsules()
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.creating = false
      }
    },
    viewCapsule(capsule) {
      this.viewingCapsuleData = capsule
      this.viewingCapsule = capsule.id
      this.viewDialogVisible = true
      this.pulseAnim = true
      setTimeout(() => {
        this.pulseAnim = false
        this.viewingCapsule = null
      }, 1800)
    },
    normalizeCapsule(capsule) {
      return {
        ...capsule,
        author: capsule.author || capsule.authorNickname || '匿名',
        createDate: this.formatDate(capsule.createDate || capsule.createTime),
        isUnlocked: Number(capsule.isUnlocked || 0),
        showTitle: true
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$love: #FF4757;
$bg: #FFF5F7;
$border: #FEE0E6;

.capsule-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  h2 { font-size: 24px; margin: 0; }
}

// Tabs
.capsule-tabs {
  ::v-deep .el-tabs__header {
    margin-bottom: 24px;
  }
  ::v-deep .el-tabs__item {
    font-size: 15px;
    &.is-active { color: $primary; }
  }
  ::v-deep .el-tabs__active-bar { background: $primary; }
}

// Grid
.capsule-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

// Cards
.capsule-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  position: relative;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 24px rgba(255, 107, 157, 0.12);
  }
}

.card-badge-open, .card-badge-locked {
  position: absolute;
  top: 0;
  right: 0;
  padding: 4px 12px;
  font-size: 12px;
  border-radius: 0 16px 0 12px;
  color: #fff;
}
.card-badge-open { background: #2ED573; }
.card-badge-locked { background: #FDCB6E; color: #7B5B00; }

.capsule-glow {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: radial-gradient(circle at center, rgba(255,107,157,0.12), transparent 70%);
  animation: glowPulse 1.8s ease-out;
  pointer-events: none;
}

@keyframes glowPulse {
  0% { opacity: 0; transform: scale(0.8); }
  30% { opacity: 1; transform: scale(1); }
  100% { opacity: 0; transform: scale(1.1); }
}

.card-content {
  padding: 24px 20px;
  cursor: pointer;
}

.unlocked-card .card-content { padding-top: 36px; }

.capsule-icon {
  text-align: center;
  margin-bottom: 12px;
  .open-icon & { font-size: 40px; }
}

.lock-icon {
  width: 56px; height: 56px;
  margin: 0 auto 12px;
  background: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  i { font-size: 24px; color: #999; }
}

.card-content h3 {
  font-size: 16px;
  color: #2C3E50;
  margin: 0 0 10px;
  text-align: center;
}

.capsule-text {
  font-size: 13px;
  color: #7F8C8D;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  margin-bottom: 6px;
}

.capsule-photo {
  margin: 10px 0;
  border-radius: 8px;
  overflow: hidden;
  .el-image { width: 100%; height: 120px; }
}

.capsule-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #bbb;
  margin-top: 12px;
}

// Locked
.locked-content {
  padding: 24px 20px;
  text-align: center;
  padding-top: 36px;
}

.locked-title {
  font-size: 16px;
  margin: 0 0 10px;
  color: #2C3E50;
  &.blurred {
    filter: blur(4px);
    user-select: none;
  }
}

.unlock-date {
  font-size: 13px;
  color: #FDCB6E;
  margin: 8px 0;
  i { margin-right: 4px; }
}

.countdown {
  font-size: 15px;
  color: #2C3E50;
  margin: 6px 0;
  .countdown-days {
    font-size: 22px;
    font-weight: bold;
    color: $love;
  }
}

.preview-blur {
  margin-top: 10px;
  padding: 10px;
  background: #f8f8f8;
  border-radius: 8px;
  font-size: 12px;
  color: #ccc;
  filter: blur(3px);
}

// Detail
.capsule-detail {
  text-align: center;
  &.pulse-anim {
    animation: glowPulse 1.8s ease-out;
  }
}

.detail-celebration {
  font-size: 18px;
  color: $primary;
  margin-bottom: 16px;
}

.capsule-detail h2 {
  color: #2C3E50;
  margin-bottom: 16px;
}

.detail-content {
  font-size: 15px;
  color: #555;
  line-height: 1.8;
  text-align: left;
  white-space: pre-wrap;
}

.detail-photo {
  margin: 16px 0;
  border-radius: 12px;
  overflow: hidden;
  .el-image { max-width: 100%; max-height: 300px; }
}

.detail-meta {
  margin-top: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  justify-content: center;
  font-size: 13px;
  color: #999;
}

// Photo upload
.photo-upload-box {
  width: 100px;
  height: 100px;
  border: 2px dashed $border;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  &:hover { border-color: $primary; }
  .photo-preview { width: 100%; height: 100%; object-fit: cover; }
  .upload-icon { font-size: 28px; color: #ccc; }
}

// Empty
.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #ccc;
  i { font-size: 64px; display: block; margin-bottom: 16px; }
  p { font-size: 15px; }
}
</style>
