<template>
  <div class="letter-write">
    <div class="write-card">
      <!-- Header -->
      <div class="card-title">
        <span class="title-emoji">💌</span>
        <span>写一封情书</span>
      </div>

      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-position="top"
        class="write-form"
      >
        <!-- Title -->
        <el-form-item label="情书标题（可选）">
          <el-input
            v-model="form.title"
            placeholder="给我的挚爱..."
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <!-- Emoji Picker -->
        <el-form-item label="添加心意">
          <div class="emoji-bar">
            <span
              v-for="emoji in emojis"
              :key="emoji"
              class="emoji-chip"
              @click="insertEmoji(emoji)"
            >{{ emoji }}</span>
          </div>
        </el-form-item>

        <!-- Content -->
        <el-form-item label="心里的话" prop="content">
          <el-input
            ref="contentInput"
            v-model="form.content"
            type="textarea"
            :rows="8"
            maxlength="5000"
            show-word-limit
            placeholder="写下你想对TA说的话..."
          />
        </el-form-item>

        <!-- Secret Toggle -->
        <el-form-item>
          <div class="secret-row">
            <el-switch
              v-model="form.isSecret"
              active-color="#FF6B9D"
              inactive-color="#ddd"
            />
            <span class="secret-label">
              <i class="el-icon-lock"></i>
              秘密信件 - 仅对方可见
            </span>
          </div>
        </el-form-item>

        <!-- Actions -->
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :loading="submitting"
            @click="handleSubmit"
          >
            <i class="el-icon-message"></i> 发送情书
          </el-button>
          <el-button
            size="large"
            plain
            class="cancel-btn"
            @click="$router.back()"
          >
            取消
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { letterAPI } from '@/api'

export default {
  name: 'LetterWrite',

  data() {
    return {
      emojis: ['❤️', '😊', '😘', '💕', '🌹', '🥰', '💝', '✨', '💖', '🌙', '🍀', '💌'],
      form: {
        title: '',
        content: '',
        isSecret: false
      },
      submitting: false,
      rules: {
        content: [
          { required: true, message: '写下你想对TA说的话吧~', trigger: 'blur' },
          { min: 2, message: '内容太短啦，多写一些吧', trigger: 'blur' }
        ]
      }
    }
  },

  methods: {
    insertEmoji(emoji) {
      const input = this.$refs.contentInput
      if (input) {
        const textarea = input.$el.querySelector('textarea') || input.$el
        const start = textarea.selectionStart
        const end = textarea.selectionEnd
        const before = this.form.content.substring(0, start)
        const after = this.form.content.substring(end)
        this.form.content = before + emoji + after

        this.$nextTick(() => {
          textarea.focus()
          const pos = start + emoji.length
          textarea.setSelectionRange(pos, pos)
        })
      } else {
        this.form.content += emoji
      }
    },

    async handleSubmit() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }

      this.submitting = true
      try {
        await letterAPI.create({
          title: this.form.title || undefined,
          content: this.form.content,
          isSecret: Boolean(this.form.isSecret)
        })
        this.$message.success('情书已发送~')
        this.$router.push('/letters')
      } catch {
        // handled by interceptor
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;

.letter-write {
  min-height: 100%;
  padding: 30px 20px;
  display: flex;
  justify-content: center;
}

.write-card {
  width: 100%;
  max-width: 700px;
  background: linear-gradient(
    180deg,
    #FFFEF0 0%,
    #FFFDF5 40%,
    #FFF9E6 100%
  );
  border-radius: 20px;
  padding: 36px 40px;
  box-shadow: 0 8px 40px rgba(255, 107, 157, 0.1);
  border: 1px solid #FEE0E6;

  // Subtle paper lines
  background-image: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 30px,
    rgba(255, 107, 157, 0.03) 30px,
    rgba(255, 107, 157, 0.03) 31px
  );

  .card-title {
    text-align: center;
    margin-bottom: 32px;
    font-size: 22px;
    font-weight: 700;
    color: $primary;

    .title-emoji {
      margin-right: 8px;
      font-size: 26px;
      animation: float 3s ease-in-out infinite;
    }

    span {
      background: linear-gradient(135deg, $primary, #FF8FB3);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.write-form {
  ::v-deep .el-form-item__label {
    font-weight: 600;
    font-size: 14px;
    color: #777;
  }

  ::v-deep .el-input__inner {
    border-radius: 12px;
    border-color: #FEE0E6;
    background: rgba(255, 255, 255, 0.7);

    &:focus {
      border-color: $primary;
      background: #fff;
    }
  }

  ::v-deep .el-textarea__inner {
    border-radius: 12px;
    border-color: #FEE0E6;
    font-size: 15px;
    line-height: 2;
    background: rgba(255, 255, 255, 0.7);

    &:focus {
      border-color: $primary;
      background: #fff;
    }

    &::placeholder {
      color: #ddd;
      font-style: italic;
    }
  }
}

// Emoji Bar
.emoji-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .emoji-chip {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    background: rgba(255, 255, 255, 0.7);
    border: 1px solid #FEE0E6;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s;
    user-select: none;

    &:hover {
      border-color: $primary;
      background: #FFF5F7;
      transform: scale(1.15);
    }
  }
}

// Secret Toggle
.secret-row {
  display: flex;
  align-items: center;
  gap: 12px;

  .secret-label {
    font-size: 14px;
    color: #999;

    i {
      color: #FDCB6E;
      margin-right: 4px;
    }
  }
}

// Buttons
.submit-btn {
  width: 100%;
  border-radius: 28px;
  background: linear-gradient(135deg, $primary, #FF8FB3);
  border: none;
  font-size: 16px;
  height: 48px;

  &:hover {
    background: linear-gradient(135deg, #FF8FB3, $primary);
  }
}

.cancel-btn {
  width: 100%;
  border-radius: 28px;
  margin-top: 10px;
  margin-left: 0 !important;
  height: 44px;
  border-color: #FEE0E6;
  color: #999;

  &:hover {
    color: $primary;
    border-color: $primary;
  }
}
</style>
