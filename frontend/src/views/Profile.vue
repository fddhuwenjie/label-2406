<template>
  <div class="page-container">
    <div class="page-content">
      <div class="page-header">
        <div class="header-content">
          <div class="header-text">
            <p class="greeting">👋 欢迎回来</p>
            <h1>{{ user?.username || '用户' }}</h1>
          </div>
          <div class="header-stats">
            <div class="stat-item">
              <span class="stat-value">1</span>
              <span class="stat-label">登录设备</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ getDaysSinceRegister() }}</span>
              <span class="stat-label">注册天数</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value status-dot">●</span>
              <span class="stat-label">账户正常</span>
            </div>
          </div>
        </div>
      </div>

      <div class="profile-grid">
        <div class="profile-section">
          <div class="section-header">
            <h2>📋 基本信息</h2>
            <div class="section-actions">
              <button v-if="!editing" class="refresh-btn" @click="startEdit">
                ✏️ 编辑
              </button>
              <button class="refresh-btn" @click="refreshUserInfo" :disabled="loading">
                <span v-if="loading" class="spinner small"></span>
                <span v-else>🔄</span>
                {{ loading ? '刷新中...' : '刷新' }}
              </button>
            </div>
          </div>
          
          <transition name="message">
            <div v-if="message" :class="['message', messageType]">
              <span class="message-icon">{{ messageType === 'success' ? '✅' : '❌' }}</span>
              <span>{{ message }}</span>
            </div>
          </transition>

          <div v-if="user && !editing" class="info-grid">
            <div class="info-card">
              <div class="info-icon">🆔</div>
              <div class="info-content">
                <span class="info-label">用户ID</span>
                <span class="info-value">{{ user.id }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">👤</div>
              <div class="info-content">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ user.username }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">📧</div>
              <div class="info-content">
                <span class="info-label">邮箱</span>
                <span class="info-value">{{ user.email }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">📱</div>
              <div class="info-content">
                <span class="info-label">手机号</span>
                <span class="info-value">{{ user.phone || '未设置' }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">📅</div>
              <div class="info-content">
                <span class="info-label">注册时间</span>
                <span class="info-value">{{ formatDate(user.createdAt) }}</span>
              </div>
            </div>
            <div class="info-card">
              <div class="info-icon">🔐</div>
              <div class="info-content">
                <span class="info-label">账户状态</span>
                <span class="info-value status-active">正常</span>
              </div>
            </div>
          </div>

          <div v-if="user && editing" class="edit-form">
            <div class="edit-item">
              <label class="edit-label">📧 邮箱</label>
              <input type="email" v-model="editForm.email" class="edit-input" placeholder="请输入邮箱" />
            </div>
            <div class="edit-item">
              <label class="edit-label">📱 手机号</label>
              <input type="tel" v-model="editForm.phone" class="edit-input" placeholder="请输入手机号" />
            </div>
            <div class="edit-item">
              <label class="edit-label">🔒 新密码</label>
              <input type="password" v-model="editForm.password" class="edit-input" placeholder="留空则不修改密码" />
            </div>
            <div class="edit-actions">
              <button class="btn btn-primary edit-save-btn" @click="saveEdit" :disabled="loading">
                <span v-if="loading" class="spinner"></span>
                {{ loading ? '保存中...' : '💾 保存修改' }}
              </button>
              <button class="btn btn-secondary" @click="cancelEdit">取消</button>
            </div>
          </div>
        </div>

        <div class="profile-section dev-section">
          <div class="section-header">
            <h2>🔧 开发工具</h2>
            <span class="badge">DEV</span>
          </div>
          <div class="dev-content">
            <p class="dev-desc">测试后端API跨域访问</p>
            <button class="btn btn-secondary" @click="refreshUserInfo" :disabled="loading">
              <span v-if="loading" class="spinner"></span>
              <span>{{ loading ? '请求中...' : '🔗 测试跨域请求' }}</span>
            </button>
            <transition name="result">
              <div v-if="corsResult" class="cors-result">
                <strong>API响应：</strong><br/>
                {{ corsResult }}
              </div>
            </transition>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getUserById, updateUser } from '../api/user'

export default {
  name: 'Profile',
  data() {
    return {
      user: null,
      loading: false,
      message: '',
      messageType: '',
      corsResult: '',
      editing: false,
      editForm: {
        email: '',
        phone: '',
        password: ''
      }
    }
  },
  mounted() {
    this.loadUser()
  },
  methods: {
    loadUser() {
      const userData = localStorage.getItem('user')
      if (userData) {
        this.user = JSON.parse(userData)
      } else {
        this.$router.push('/login')
      }
    },
    startEdit() {
      this.editForm.email = this.user.email || ''
      this.editForm.phone = this.user.phone || ''
      this.editForm.password = ''
      this.editing = true
      this.message = ''
    },
    cancelEdit() {
      this.editing = false
      this.message = ''
    },
    async saveEdit() {
      this.loading = true
      this.message = ''
      try {
        const data = {}
        if (this.editForm.email) data.email = this.editForm.email
        if (this.editForm.phone) data.phone = this.editForm.phone
        if (this.editForm.password) data.password = this.editForm.password

        const response = await updateUser(this.user.id, data)
        if (response.data.code === 200) {
          this.user = response.data.data
          localStorage.setItem('user', JSON.stringify(this.user))
          this.message = '个人信息修改成功'
          this.messageType = 'success'
          this.editing = false
        } else {
          this.message = response.data.message || '修改失败'
          this.messageType = 'error'
        }
      } catch (error) {
        this.message = error.response?.data?.message || '修改失败，请检查网络连接'
        this.messageType = 'error'
      } finally {
        this.loading = false
      }
    },
    async refreshUserInfo() {
      if (!this.user) return
      this.loading = true
      this.corsResult = ''
      this.message = ''
      try {
        const response = await getUserById(this.user.id)
        if (response.data.code === 200) {
          this.user = response.data.data
          localStorage.setItem('user', JSON.stringify(this.user))
          this.corsResult = JSON.stringify(response.data, null, 2)
          this.message = '用户信息已刷新'
          this.messageType = 'success'
        } else {
          this.corsResult = JSON.stringify(response.data, null, 2)
          this.message = response.data.message
          this.messageType = 'error'
        }
      } catch (error) {
        this.corsResult = `跨域请求失败: ${error.message}`
        this.message = '获取用户信息失败'
        this.messageType = 'error'
      } finally {
        this.loading = false
      }
    },
    logout() {
      localStorage.removeItem('user')
      this.$router.push('/login')
    },
    formatDate(dateStr) {
      if (!dateStr) return '未知'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    getDaysSinceRegister() {
      if (!this.user?.createdAt) return '0'
      const created = new Date(this.user.createdAt)
      const now = new Date()
      const days = Math.floor((now - created) / (1000 * 60 * 60 * 24))
      return days || '1'
    }
  }
}
</script>

<style scoped>
.page-container {
  min-height: calc(100vh - 70px);
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
}

.page-header {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-text .greeting {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.header-text h1 {
  font-size: 32px;
  color: var(--text-primary);
  margin-bottom: 4px;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-text .subtitle {
  color: var(--text-secondary);
  font-size: 15px;
}

.header-stats {
  display: flex;
  align-items: center;
  gap: 24px;
  background: var(--bg-light);
  padding: 20px 28px;
  border-radius: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-value.status-dot {
  color: var(--success-color);
  font-size: 16px;
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: var(--border-color);
}

.profile-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
}

.profile-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.profile-section.dev-section {
  grid-column: 1 / -1;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
}

.section-header h2 {
  font-size: 18px;
  color: var(--text-primary);
  margin: 0;
}

.section-actions {
  display: flex;
  gap: 8px;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: var(--bg-light);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.refresh-btn:hover:not(:disabled) {
  background: white;
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.refresh-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.spinner.small {
  width: 14px;
  height: 14px;
  border-width: 2px;
}

.badge {
  background: var(--primary-gradient);
  color: white;
  font-size: 10px;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 4px;
  letter-spacing: 0.5px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: var(--bg-light);
  border-radius: 12px;
  transition: all var(--transition-fast);
}

.info-card:hover {
  background: #f1f5f9;
  transform: translateY(-2px);
}

.info-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.info-content {
  display: flex;
  flex-direction: column;
}

.info-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 15px;
  color: var(--text-primary);
  font-weight: 500;
  margin-top: 2px;
}

.info-value.status-active {
  color: var(--success-color);
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.edit-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.edit-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.edit-input {
  padding: 12px 16px;
  border: 2px solid var(--border-color);
  border-radius: 8px;
  font-size: 15px;
  background: var(--bg-light);
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.edit-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.15);
  background: white;
}

.edit-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.edit-save-btn {
  width: auto;
  padding: 12px 28px;
}

.dev-content {
  text-align: center;
}

.dev-desc {
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.dev-content .btn {
  width: auto;
  display: inline-flex;
}

.message-enter-active,
.message-leave-active {
  transition: all 0.3s ease;
}

.message-enter-from,
.message-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.result-enter-active,
.result-leave-active {
  transition: all 0.3s ease;
}

.result-enter-from,
.result-leave-to {
  opacity: 0;
  max-height: 0;
}

@media (max-width: 768px) {
  .page-content {
    padding: 20px 16px;
  }

  .profile-grid {
    grid-template-columns: 1fr;
  }

  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .header-content {
    flex-direction: column;
    gap: 24px;
    text-align: center;
  }

  .header-text h1 {
    font-size: 26px;
  }

  .header-stats {
    width: 100%;
    justify-content: center;
  }

  .edit-actions {
    flex-direction: column;
  }
}
</style>
