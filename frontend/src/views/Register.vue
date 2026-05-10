<template>
  <div class="container">
    <div class="card profile-card">
      <h2>🚀 创建账户</h2>
      <p class="card-subtitle">填写以下信息完成注册</p>
      
      <transition name="message">
        <div v-if="message" :class="['message', messageType]">
          <span class="message-icon">{{ messageType === 'success' ? '✅' : '❌' }}</span>
          <span>{{ message }}</span>
        </div>
      </transition>

      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="username">用户名 <span class="required">*</span></label>
          <div class="input-wrapper">
            <input 
              id="username"
              type="text" 
              v-model="form.username" 
              placeholder="请输入用户名"
              required
              minlength="3"
              maxlength="50"
              autocomplete="username"
              :class="{ error: errors.username, success: form.username && !errors.username }"
              @blur="validateUsername"
              @input="validateUsername"
            />
            <span class="input-icon">👤</span>
          </div>
          <transition name="hint">
            <p v-if="errors.username" class="input-hint error">{{ errors.username }}</p>
            <p v-else-if="form.username && form.username.length >= 3" class="input-hint success">✓ 用户名可用</p>
          </transition>
        </div>

        <div class="form-group">
          <label for="password">密码 <span class="required">*</span></label>
          <div class="input-wrapper">
            <input 
              id="password"
              type="password" 
              v-model="form.password" 
              placeholder="请输入密码（至少6位）"
              required
              minlength="6"
              autocomplete="new-password"
              :class="{ error: errors.password }"
              @input="checkPasswordStrength"
              @blur="validatePassword"
            />
            <span class="input-icon">🔒</span>
          </div>
          <!-- Password strength indicator -->
          <div v-if="form.password" class="password-strength">
            <div class="strength-bar">
              <div :class="['strength-fill', passwordStrength]"></div>
            </div>
            <span :class="['strength-text', passwordStrength]">
              {{ passwordStrengthText }}
            </span>
          </div>
          <transition name="hint">
            <p v-if="errors.password" class="input-hint error">{{ errors.password }}</p>
          </transition>
        </div>

        <div class="form-group">
          <label for="confirmPassword">确认密码 <span class="required">*</span></label>
          <div class="input-wrapper">
            <input 
              id="confirmPassword"
              type="password" 
              v-model="confirmPassword" 
              placeholder="请再次输入密码"
              required
              autocomplete="new-password"
              :class="{ error: errors.confirmPassword, success: confirmPassword && confirmPassword === form.password }"
              @blur="validateConfirmPassword"
              @input="validateConfirmPassword"
            />
            <span class="input-icon">🔐</span>
          </div>
          <transition name="hint">
            <p v-if="errors.confirmPassword" class="input-hint error">{{ errors.confirmPassword }}</p>
            <p v-else-if="confirmPassword && confirmPassword === form.password" class="input-hint success">✓ 密码匹配</p>
          </transition>
        </div>

        <div class="form-group">
          <label for="email">邮箱 <span class="required">*</span></label>
          <div class="input-wrapper">
            <input 
              id="email"
              type="email" 
              v-model="form.email" 
              placeholder="请输入邮箱"
              required
              autocomplete="email"
              :class="{ error: errors.email, success: form.email && !errors.email && isValidEmail(form.email) }"
              @blur="validateEmail"
              @input="validateEmail"
            />
            <span class="input-icon">📧</span>
          </div>
          <transition name="hint">
            <p v-if="errors.email" class="input-hint error">{{ errors.email }}</p>
          </transition>
        </div>

        <div class="form-group">
          <label for="phone">手机号 <span class="optional">（选填）</span></label>
          <div class="input-wrapper">
            <input 
              id="phone"
              type="tel" 
              v-model="form.phone" 
              placeholder="请输入手机号"
              autocomplete="tel"
              :class="{ error: errors.phone }"
              @blur="validatePhone"
            />
            <span class="input-icon">📱</span>
          </div>
          <transition name="hint">
            <p v-if="errors.phone" class="input-hint error">{{ errors.phone }}</p>
          </transition>
        </div>

        <button type="submit" class="btn btn-primary" :disabled="loading || !isFormValid">
          <span v-if="loading" class="spinner"></span>
          <span>{{ loading ? '注册中...' : '创建账户' }}</span>
        </button>
      </form>

      <div class="link">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { register } from '../api/user'

export default {
  name: 'Register',
  data() {
    return {
      form: {
        username: '',
        password: '',
        email: '',
        phone: ''
      },
      confirmPassword: '',
      errors: {
        username: '',
        password: '',
        confirmPassword: '',
        email: '',
        phone: ''
      },
      loading: false,
      message: '',
      messageType: '',
      passwordStrength: ''
    }
  },
  computed: {
    isFormValid() {
      return this.form.username.length >= 3 &&
             this.form.password.length >= 6 &&
             this.confirmPassword === this.form.password &&
             this.isValidEmail(this.form.email) &&
             !Object.values(this.errors).some(e => e)
    },
    passwordStrengthText() {
      const texts = {
        weak: '弱 - 建议使用更复杂的密码',
        medium: '中等 - 可以更强',
        strong: '强 - 很好！'
      }
      return texts[this.passwordStrength] || ''
    }
  },
  methods: {
    isValidEmail(email) {
      return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
    },
    isValidPhone(phone) {
      return !phone || /^1[3-9]\d{9}$/.test(phone)
    },
    checkPasswordStrength() {
      const password = this.form.password
      if (!password) {
        this.passwordStrength = ''
        return
      }
      
      let score = 0
      if (password.length >= 6) score++
      if (password.length >= 10) score++
      if (/[a-z]/.test(password) && /[A-Z]/.test(password)) score++
      if (/\d/.test(password)) score++
      if (/[^a-zA-Z0-9]/.test(password)) score++
      
      if (score <= 2) this.passwordStrength = 'weak'
      else if (score <= 3) this.passwordStrength = 'medium'
      else this.passwordStrength = 'strong'
    },
    validateUsername() {
      if (!this.form.username) {
        this.errors.username = '请输入用户名'
      } else if (this.form.username.length < 3) {
        this.errors.username = '用户名至少3个字符'
      } else if (this.form.username.length > 50) {
        this.errors.username = '用户名不能超过50个字符'
      } else {
        this.errors.username = ''
      }
    },
    validatePassword() {
      if (!this.form.password) {
        this.errors.password = '请输入密码'
      } else if (this.form.password.length < 6) {
        this.errors.password = '密码至少6位'
      } else {
        this.errors.password = ''
      }
      this.checkPasswordStrength()
    },
    validateConfirmPassword() {
      if (!this.confirmPassword) {
        this.errors.confirmPassword = '请确认密码'
      } else if (this.confirmPassword !== this.form.password) {
        this.errors.confirmPassword = '两次输入的密码不一致'
      } else {
        this.errors.confirmPassword = ''
      }
    },
    validateEmail() {
      if (!this.form.email) {
        this.errors.email = '请输入邮箱'
      } else if (!this.isValidEmail(this.form.email)) {
        this.errors.email = '请输入有效的邮箱地址'
      } else {
        this.errors.email = ''
      }
    },
    validatePhone() {
      if (this.form.phone && !this.isValidPhone(this.form.phone)) {
        this.errors.phone = '请输入有效的手机号'
      } else {
        this.errors.phone = ''
      }
    },
    async handleRegister() {
      // Validate all fields
      this.validateUsername()
      this.validatePassword()
      this.validateConfirmPassword()
      this.validateEmail()
      this.validatePhone()

      if (!this.isFormValid) return

      this.loading = true
      this.message = ''
      
      try {
        const response = await register(this.form)
        if (response.data.code === 200) {
          this.message = '🎉 注册成功！即将跳转到登录页面...'
          this.messageType = 'success'
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          this.message = response.data.message || '注册失败'
          this.messageType = 'error'
        }
      } catch (error) {
        this.message = error.response?.data?.message || '注册失败，请检查网络连接'
        this.messageType = 'error'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.required {
  color: #ef4444;
}

.optional {
  color: #9ca3af;
  font-weight: 400;
  font-size: 12px;
}

/* Message transition */
.message-enter-active,
.message-leave-active {
  transition: all 0.3s ease;
}
.message-enter-from,
.message-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* Hint transition */
.hint-enter-active,
.hint-leave-active {
  transition: all 0.2s ease;
}
.hint-enter-from,
.hint-leave-to {
  opacity: 0;
  transform: translateY(-5px);
}
</style>
