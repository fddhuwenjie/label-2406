<template>
  <div class="container">
    <div class="card profile-card">
      <div class="profile-header">
        <div class="profile-avatar">
          🔐
        </div>
        <h2>欢迎回来</h2>
        <p class="card-subtitle">登录您的账户以继续</p>
      </div>
      
      <transition name="message">
        <div v-if="message" :class="['message', messageType]">
          <span class="message-icon">{{ messageType === 'success' ? '✅' : '❌' }}</span>
          <span>{{ message }}</span>
        </div>
      </transition>

      <form @submit.prevent="handleLogin" class="profile-info">
        <div class="form-item">
          <div class="profile-icon">👤</div>
          <div class="form-item-content">
            <label for="username" class="profile-label">用户名</label>
            <input 
              id="username"
              type="text" 
              v-model="form.username" 
              placeholder="请输入用户名"
              required
              autocomplete="username"
              :class="{ error: errors.username }"
              @blur="validateUsername"
            />
          </div>
        </div>
        <transition name="hint">
          <p v-if="errors.username" class="input-hint error" style="margin-left: 56px;">{{ errors.username }}</p>
        </transition>

        <div class="form-item">
          <div class="profile-icon">🔒</div>
          <div class="form-item-content">
            <label for="password" class="profile-label">密码</label>
            <input 
              id="password"
              :type="showPassword ? 'text' : 'password'" 
              v-model="form.password" 
              placeholder="请输入密码"
              required
              autocomplete="current-password"
              :class="{ error: errors.password }"
              @blur="validatePassword"
            />
          </div>
          <button type="button" class="toggle-password" @click="showPassword = !showPassword">
            {{ showPassword ? '🙈' : '👁️' }}
          </button>
        </div>
        <transition name="hint">
          <p v-if="errors.password" class="input-hint error" style="margin-left: 56px;">{{ errors.password }}</p>
        </transition>

        <button type="submit" class="btn btn-primary" :disabled="loading || !isFormValid" style="margin-top: 24px;">
          <span v-if="loading" class="spinner"></span>
          <span>{{ loading ? '登录中...' : '🚀 登录' }}</span>
        </button>
      </form>

      <div class="link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>

      <div class="divider"><span>开发工具</span></div>

      <!-- 跨域测试区域 -->
      <div class="cors-test">
        <h3>🔗 跨域访问测试</h3>
        <button class="btn btn-secondary" @click="testCors" :disabled="corsLoading">
          <span v-if="corsLoading" class="spinner"></span>
          <span>{{ corsLoading ? '测试中...' : '测试跨域请求' }}</span>
        </button>
        <transition name="result">
          <div v-if="corsResult" class="cors-result">
            <strong>响应结果：</strong><br/>
            {{ corsResult }}
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script>
import { login, healthCheck } from '../api/user'

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      errors: {
        username: '',
        password: ''
      },
      loading: false,
      message: '',
      messageType: '',
      showPassword: false,
      corsLoading: false,
      corsResult: ''
    }
  },
  computed: {
    isFormValid() {
      return this.form.username.length >= 3 && 
             this.form.password.length >= 6 &&
             !this.errors.username &&
             !this.errors.password
    }
  },
  methods: {
    validateUsername() {
      if (!this.form.username) {
        this.errors.username = '请输入用户名'
      } else if (this.form.username.length < 3) {
        this.errors.username = '用户名至少3个字符'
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
    },
    async handleLogin() {
      this.validateUsername()
      this.validatePassword()
      
      if (!this.isFormValid) return

      this.loading = true
      this.message = ''
      
      try {
        const response = await login(this.form)
        if (response.data.code === 200) {
          this.message = '登录成功！正在跳转...'
          this.messageType = 'success'
          localStorage.setItem('user', JSON.stringify(response.data.data))
          setTimeout(() => {
            this.$router.push('/profile')
          }, 800)
        } else {
          this.message = response.data.message || '登录失败'
          this.messageType = 'error'
        }
      } catch (error) {
        this.message = error.response?.data?.message || '登录失败，请检查网络连接'
        this.messageType = 'error'
      } finally {
        this.loading = false
      }
    },
    async testCors() {
      this.corsLoading = true
      this.corsResult = ''
      
      try {
        const response = await healthCheck()
        this.corsResult = JSON.stringify(response.data, null, 2)
      } catch (error) {
        this.corsResult = `跨域请求失败: ${error.message}\n\n可能原因：\n1. 后端服务未启动\n2. CORS配置不正确\n3. 网络连接问题`
      } finally {
        this.corsLoading = false
      }
    }
  }
}
</script>

<style scoped>
.form-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--border-color);
  transition: background var(--transition-fast);
}

.form-item:hover {
  background: var(--bg-light);
  margin: 0 -20px;
  padding-left: 20px;
  padding-right: 20px;
  border-radius: var(--border-radius-sm);
}

.form-item-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.form-item-content label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
}

.form-item-content input {
  border: none;
  background: transparent;
  font-size: 15px;
  color: var(--text-primary);
  padding: 4px 0;
  outline: none;
  width: 100%;
}

.form-item-content input::placeholder {
  color: var(--text-muted);
}

.form-item-content input.error {
  color: var(--error-color);
}

.toggle-password {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 18px;
  padding: 4px 8px;
  opacity: 0.6;
  transition: opacity var(--transition-fast);
}

.toggle-password:hover {
  opacity: 1;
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

/* Result transition */
.result-enter-active,
.result-leave-active {
  transition: all 0.3s ease;
}
.result-enter-from,
.result-leave-to {
  opacity: 0;
  max-height: 0;
}
</style>
