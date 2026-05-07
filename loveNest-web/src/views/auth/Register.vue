<template>
  <div class="register-page">
    <!-- Floating hearts background -->
    <div class="hearts-bg">
      <span class="heart h1">♥</span>
      <span class="heart h2">♥</span>
      <span class="heart h3">♥</span>
      <span class="heart h4">♥</span>
      <span class="heart h5">♥</span>
      <span class="heart h6">♥</span>
    </div>

    <!-- Register Card -->
    <div class="register-card">
      <div class="card-header">
        <span class="card-heart">💕</span>
        <h1 class="card-title">创建你们的恋爱小屋</h1>
      </div>

      <el-form
        ref="registerForm"
        :model="form"
        :rules="rules"
        class="register-form"
        @submit.native.prevent="handleRegister"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user-solid"
            size="medium"
          ></el-input>
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="form.nickname"
            placeholder="请输入昵称（选填）"
            prefix-icon="el-icon-edit-outline"
            size="medium"
          ></el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
            size="medium"
          ></el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请确认密码"
            prefix-icon="el-icon-lock"
            show-password
            size="medium"
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        已有账号？<router-link to="/login" class="link">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      loading: false,
      form: {
        username: '',
        password: '',
        confirmPassword: '',
        nickname: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        nickname: [
          { required: false }
        ]
      }
    }
  },
  methods: {
    handleRegister() {
      this.$refs.registerForm.validate((valid) => {
        if (!valid) return

        this.loading = true
        this.$store.dispatch('register', {
          username: this.form.username,
          password: this.form.password,
          nickname: this.form.nickname
        }).then(() => {
          this.$router.push('/home')
        }).catch(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FF6B9D 0%, #FF4757 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

/* === Floating Hearts === */
.hearts-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.heart {
  position: absolute;
  color: #fff;
  animation: floatUp 6s ease-in-out infinite;
}

.h1 {
  left: 10%;
  font-size: 24px;
  opacity: 0.15;
  animation-delay: 0s;
  animation-duration: 7s;
}

.h2 {
  left: 25%;
  font-size: 40px;
  opacity: 0.1;
  animation-delay: 1s;
  animation-duration: 8s;
}

.h3 {
  left: 45%;
  font-size: 32px;
  opacity: 0.2;
  animation-delay: 2s;
  animation-duration: 6.5s;
}

.h4 {
  left: 65%;
  font-size: 20px;
  opacity: 0.12;
  animation-delay: 3s;
  animation-duration: 7.5s;
}

.h5 {
  left: 80%;
  font-size: 36px;
  opacity: 0.18;
  animation-delay: 1.5s;
  animation-duration: 9s;
}

.h6 {
  left: 90%;
  font-size: 18px;
  opacity: 0.25;
  animation-delay: 4s;
  animation-duration: 5.5s;
}

@keyframes floatUp {
  0% {
    bottom: -60px;
    transform: translateX(0) rotate(0deg);
  }
  25% {
    transform: translateX(20px) rotate(10deg);
  }
  50% {
    transform: translateX(-15px) rotate(-5deg);
  }
  75% {
    transform: translateX(10px) rotate(5deg);
  }
  100% {
    bottom: 110%;
    transform: translateX(-5px) rotate(0deg);
    opacity: 0;
  }
}

/* === Card === */
.register-card {
  width: 420px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  padding: 48px 40px 36px;
  position: relative;
  z-index: 1;
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.card-heart {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.card-title {
  font-size: 22px;
  font-weight: 700;
  color: #2C3E50;
  margin: 0;
}

.register-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  .el-input {
    input {
      border-radius: 10px;
    }
  }
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 6px;
  border-radius: 10px;
  background: linear-gradient(135deg, #FF6B9D, #FF4757);
  border: none;

  &:hover {
    background: linear-gradient(135deg, #FF8FB3, #FF6B9D);
  }
}

.card-footer {
  text-align: center;
  font-size: 14px;
  color: #7F8C8D;
  margin-top: 20px;

  .link {
    color: #FF6B9D;
    text-decoration: none;
    font-weight: 600;

    &:hover {
      color: #FF4757;
    }
  }
}
</style>
