<template>
  <div class="wish-page">
    <div class="page-header">
      <h2 class="text-gradient-love">心愿清单</h2>
      <el-button type="primary" icon="el-icon-plus" @click="openCreateDialog">添加心愿</el-button>
    </div>

    <!-- Progress Bar -->
    <div class="progress-section">
      <div class="progress-label">
        <span>已完成 {{ doneWishes.length }} / {{ wishes.length }} 个心愿</span>
        <span class="progress-percent">{{ progressPercent }}%</span>
      </div>
      <el-progress :percentage="progressPercent" :color="progressColor" :stroke-width="14" />
    </div>

    <!-- Kanban Board -->
    <div class="kanban-board">
      <!-- Todo Column -->
      <div class="kanban-column">
        <div class="column-header todo-header">
          <span class="column-icon">&#x1F4AD;</span> 想做的事
          <el-tag size="mini" class="column-count">{{ todoWishes.length }}</el-tag>
        </div>
        <div class="column-body" @dragover.prevent @drop="onDrop($event, 'todo')">
          <div
            v-for="wish in todoWishes" :key="wish.id"
            class="wish-card"
            draggable="true"
            @dragstart="onDragStart(wish)"
            @click="openEditDialog(wish)"
          >
            <div class="wish-title">{{ wish.title }}</div>
            <div v-if="wish.description" class="wish-desc">{{ wish.description }}</div>
            <div class="wish-meta">
              <el-tag v-if="wish.category" size="mini" type="info">{{ wish.category }}</el-tag>
              <span class="wish-priority">
                <i v-for="n in wish.priority" :key="n" class="el-icon-star-on star-filled"></i>
                <i v-for="n in (3 - wish.priority)" :key="'e' + n" class="el-icon-star-off star-empty"></i>
              </span>
              <el-dropdown trigger="click" @click.native.stop>
                <span class="status-toggle">
                  <i class="el-icon-more"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item v-if="wish.status !== 'doing'" @click.native="changeStatus(wish, 'doing')">开始进行</el-dropdown-item>
                  <el-dropdown-item v-if="wish.status !== 'done'" @click.native="changeStatus(wish, 'done')">标记完成</el-dropdown-item>
                  <el-dropdown-item v-if="wish.status !== 'todo'" @click.native="changeStatus(wish, 'todo')">重新计划</el-dropdown-item>
                  <el-dropdown-item divided @click.native="confirmDelete(wish)">删除</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
          <div v-if="!todoWishes.length" class="column-empty">拖拽心愿到此</div>
        </div>
      </div>

      <!-- Doing Column -->
      <div class="kanban-column">
        <div class="column-header doing-header">
          <span class="column-icon">&#x1F31F;</span> 进行中
          <el-tag size="mini" class="column-count" type="warning">{{ doingWishes.length }}</el-tag>
        </div>
        <div class="column-body" @dragover.prevent @drop="onDrop($event, 'doing')">
          <div
            v-for="wish in doingWishes" :key="wish.id"
            class="wish-card"
            draggable="true"
            @dragstart="onDragStart(wish)"
            @click="openEditDialog(wish)"
          >
            <div class="wish-title">{{ wish.title }}</div>
            <div v-if="wish.description" class="wish-desc">{{ wish.description }}</div>
            <div class="wish-meta">
              <el-tag v-if="wish.category" size="mini" type="info">{{ wish.category }}</el-tag>
              <span class="wish-priority">
                <i v-for="n in wish.priority" :key="n" class="el-icon-star-on star-filled"></i>
                <i v-for="n in (3 - wish.priority)" :key="'e' + n" class="el-icon-star-off star-empty"></i>
              </span>
              <el-dropdown trigger="click" @click.native.stop>
                <span class="status-toggle"><i class="el-icon-more"></i></span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item v-if="wish.status !== 'todo'" @click.native="changeStatus(wish, 'todo')">重新计划</el-dropdown-item>
                  <el-dropdown-item v-if="wish.status !== 'done'" @click.native="changeStatus(wish, 'done')">标记完成</el-dropdown-item>
                  <el-dropdown-item divided @click.native="confirmDelete(wish)">删除</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
          <div v-if="!doingWishes.length" class="column-empty">拖拽心愿到此</div>
        </div>
      </div>

      <!-- Done Column -->
      <div class="kanban-column">
        <div class="column-header done-header">
          <span class="column-icon">&#x2705;</span> 已完成
          <el-tag size="mini" class="column-count" type="success">{{ doneWishes.length }}</el-tag>
        </div>
        <div class="column-body" @dragover.prevent @drop="onDrop($event, 'done')">
          <div
            v-for="wish in doneWishes" :key="wish.id"
            class="wish-card done-card"
            @click="openEditDialog(wish)"
          >
            <div class="wish-title">{{ wish.title }}</div>
            <div v-if="wish.description" class="wish-desc">{{ wish.description }}</div>
            <div class="wish-meta">
              <el-tag v-if="wish.category" size="mini" type="info">{{ wish.category }}</el-tag>
              <span class="wish-priority">
                <i v-for="n in wish.priority" :key="n" class="el-icon-star-on star-filled"></i>
                <i v-for="n in (3 - wish.priority)" :key="'e' + n" class="el-icon-star-off star-empty"></i>
              </span>
              <el-dropdown trigger="click" @click.native.stop>
                <span class="status-toggle"><i class="el-icon-more"></i></span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item @click.native="changeStatus(wish, 'todo')">重新计划</el-dropdown-item>
                  <el-dropdown-item divided @click.native="confirmDelete(wish)">删除</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
          <div v-if="!doneWishes.length" class="column-empty">拖拽心愿到此</div>
        </div>
      </div>
    </div>

    <!-- Confetti overlay -->
    <div v-if="showConfetti" class="confetti-overlay">
      <span v-for="i in 30" :key="i" class="sparkle" :style="confettiStyle(i)"></span>
    </div>

    <!-- Create/Edit Dialog -->
    <el-dialog :title="editingWish ? '编辑心愿' : '添加心愿'" :visible.sync="dialogVisible" width="480px" :close-on-click-modal="false">
      <el-form ref="wishForm" :model="wishForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="wishForm.title" placeholder="写下你的心愿" maxlength="30" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="wishForm.description" type="textarea" :rows="3" placeholder="详细描述一下..." />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="wishForm.category" placeholder="如：旅行、美食、学习" maxlength="10" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-rate v-model="wishForm.priority" :max="3" show-text :texts="['一般', '重要', '非常重要']" :colors="['#FFA502', '#FFA502', '#FF4757']" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveWish" :disabled="!wishForm.title.trim()">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { wishAPI } from '@/api'

export default {
  name: 'WishList',
  data() {
    return {
      wishes: [],
      dialogVisible: false,
      editingWish: null,
      saving: false,
      dragWish: null,
      showConfetti: false,
      wishForm: { title: '', description: '', category: '', priority: 2, status: 'todo' }
    }
  },
  computed: {
    todoWishes() { return this.wishes.filter(w => w.status === 'todo') },
    doingWishes() { return this.wishes.filter(w => w.status === 'doing') },
    doneWishes() { return this.wishes.filter(w => w.status === 'done') },
    progressPercent() {
      if (!this.wishes.length) return 0
      return Math.round((this.doneWishes.length / this.wishes.length) * 100)
    },
    progressColor() {
      if (this.progressPercent >= 100) return '#2ED573'
      if (this.progressPercent >= 50) return '#FFA502'
      return '#FF6B9D'
    }
  },
  created() {
    this.fetchWishes()
  },
  methods: {
    async fetchWishes() {
      try {
        const res = await wishAPI.list()
        this.wishes = res.data || []
      } catch (e) {
        this.$message.error('加载心愿失败')
      }
    },
    openCreateDialog() {
      this.editingWish = null
      this.wishForm = { title: '', description: '', category: '', priority: 2, status: 'todo' }
      this.dialogVisible = true
    },
    openEditDialog(wish) {
      this.editingWish = wish
      this.wishForm = { ...wish }
      this.dialogVisible = true
    },
    async saveWish() {
      if (!this.wishForm.title.trim()) return
      this.saving = true
      try {
        if (this.editingWish) {
          await wishAPI.update(this.editingWish.id, this.wishForm)
          this.$message.success('已更新')
        } else {
          await wishAPI.create(this.wishForm)
          this.$message.success('心愿已添加')
        }
        this.dialogVisible = false
        this.fetchWishes()
      } catch (e) {
        this.$message.error('操作失败')
      } finally {
        this.saving = false
      }
    },
    async changeStatus(wish, newStatus) {
      const wasJustDone = wish.status !== 'done' && newStatus === 'done'
      try {
        await wishAPI.updateStatus(wish.id, newStatus)
        wish.status = newStatus
        if (wasJustDone) this.triggerConfetti()
      } catch (e) {
        this.$message.error('操作失败')
      }
    },
    onDragStart(wish) {
      this.dragWish = wish
    },
    async onDrop(e, status) {
      if (!this.dragWish) return
      const wasJustDone = this.dragWish.status !== 'done' && status === 'done'
      try {
        await wishAPI.updateStatus(this.dragWish.id, status)
        this.dragWish.status = status
        if (wasJustDone) this.triggerConfetti()
      } catch (e) {
        this.$message.error('操作失败')
      }
      this.dragWish = null
    },
    triggerConfetti() {
      this.showConfetti = true
      setTimeout(() => { this.showConfetti = false }, 2000)
    },
    confettiStyle(i) {
      const left = Math.random() * 100
      const delay = Math.random() * 0.8
      const color = ['#FF6B9D','#FFA502','#2ED573','#74B9FF','#FF4757'][i % 5]
      return { left: left + '%', animationDelay: delay + 's', background: color }
    },
    confirmDelete(wish) {
      this.$confirm('确定删除这个心愿吗？', '确认删除', {
        confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'
      }).then(async () => {
        try {
          await wishAPI.delete(wish.id)
          this.$message.success('已删除')
          this.fetchWishes()
        } catch (e) {
          this.$message.error('删除失败')
        }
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

.wish-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  h2 { font-size: 24px; margin: 0; }
}

// Progress
.progress-section {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  padding: 20px 24px;
  margin-bottom: 24px;
  .progress-label {
    display: flex;
    justify-content: space-between;
    margin-bottom: 10px;
    font-size: 14px;
    color: #555;
  }
  .progress-percent {
    font-weight: bold;
    color: $primary;
  }
}

// Kanban
.kanban-board {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.kanban-column {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 400px;
}

.column-header {
  padding: 14px 18px;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 8px;
  .column-icon { font-size: 18px; }
  .column-count { margin-left: auto; }
}

.todo-header { background: linear-gradient(135deg, #FF6B9D, #FF8FB3); }
.doing-header { background: linear-gradient(135deg, #FFA502, #FFBE76); }
.done-header { background: linear-gradient(135deg, #2ED573, #7BED9F); }

.column-body {
  flex: 1;
  padding: 12px;
  min-height: 200px;
}

.column-empty {
  text-align: center;
  padding: 40px 0;
  color: #ccc;
  font-size: 13px;
}

// Cards
.wish-card {
  background: $bg;
  border-radius: 12px;
  border: 1px solid $border;
  padding: 14px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: transform 0.15s, box-shadow 0.15s;
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(255, 107, 157, 0.12);
  }
  .wish-title {
    font-size: 15px;
    font-weight: 600;
    color: #2C3E50;
    margin-bottom: 6px;
  }
  .wish-desc {
    font-size: 13px;
    color: #7F8C8D;
    margin-bottom: 10px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  .wish-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    .wish-priority {
      margin-left: auto;
      font-size: 12px;
    }
    .star-filled { color: #FFA502; }
    .star-empty { color: #ddd; }
    .status-toggle {
      cursor: pointer;
      padding: 2px 6px;
      border-radius: 4px;
      color: #999;
      &:hover { background: #eee; }
    }
  }
}

.done-card {
  opacity: 0.75;
  .wish-title { text-decoration: line-through; }
}

// Confetti
.confetti-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  pointer-events: none;
  z-index: 9999;
  overflow: hidden;
}

.sparkle {
  position: absolute;
  top: -10px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  animation: sparkleFall 2s ease-out forwards;
}

@keyframes sparkleFall {
  0% { transform: translateY(0) scale(1); opacity: 1; }
  100% { transform: translateY(100vh) scale(0); opacity: 0; }
}
</style>
