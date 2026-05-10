<template>
  <div class="page-container">
    <div class="page-content">
      <div class="page-header">
        <div class="header-content">
          <div class="header-text">
            <p class="greeting">📋 操作审计</p>
            <h1>审计日志</h1>
          </div>
        </div>
      </div>

      <div class="profile-section">
        <div class="section-header">
          <h2>🔍 筛选条件</h2>
          <div class="filter-actions">
            <button class="refresh-btn" @click="resetFilters">
              🔄 重置
            </button>
            <button class="btn btn-primary search-btn" @click="handleSearch" :disabled="loading">
              <span v-if="loading" class="spinner small"></span>
              <span>{{ loading ? '查询中...' : '查询' }}</span>
            </button>
          </div>
        </div>

        <div class="filter-grid">
          <div class="filter-item">
            <label class="filter-label">操作类型</label>
            <select v-model="filters.operationType" class="filter-select">
              <option value="">全部</option>
              <option value="用户注册">用户注册</option>
              <option value="用户登录">用户登录</option>
              <option value="修改个人信息">修改个人信息</option>
            </select>
          </div>

          <div class="filter-item">
            <label class="filter-label">用户名</label>
            <input
              type="text"
              v-model="filters.username"
              placeholder="输入用户名"
              class="filter-input"
            />
          </div>

          <div class="filter-item">
            <label class="filter-label">开始时间</label>
            <input
              type="datetime-local"
              v-model="filters.startTime"
              class="filter-input"
            />
          </div>

          <div class="filter-item">
            <label class="filter-label">结束时间</label>
            <input
              type="datetime-local"
              v-model="filters.endTime"
              class="filter-input"
            />
          </div>
        </div>
      </div>

      <div class="profile-section">
        <div class="section-header">
          <h2>📊 日志列表</h2>
          <span class="total-count">共 {{ totalElements }} 条记录</span>
        </div>

        <transition name="message">
          <div v-if="message" :class="['message', messageType]">
            <span class="message-icon">{{ messageType === 'success' ? '✅' : '❌' }}</span>
            <span>{{ message }}</span>
          </div>
        </transition>

        <div v-if="logs.length === 0 && !loading" class="empty-state">
          <div class="empty-icon">📭</div>
          <p>暂无审计日志记录</p>
        </div>

        <div v-else class="log-table-wrapper">
          <table class="log-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>操作类型</th>
                <th>操作者</th>
                <th>IP 地址</th>
                <th>操作时间</th>
                <th>结果</th>
                <th>详情</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="log in logs" :key="log.id">
                <td>{{ log.id }}</td>
                <td>
                  <span :class="['op-tag', getOpClass(log.operationType)]">
                    {{ log.operationType }}
                  </span>
                </td>
                <td>{{ log.operatorUsername || '-' }}</td>
                <td class="ip-cell">{{ log.ipAddress || '-' }}</td>
                <td class="time-cell">{{ formatTime(log.operationTime) }}</td>
                <td>
                  <span :class="['result-badge', log.result === 'SUCCESS' ? 'success' : 'fail']">
                    {{ log.result === 'SUCCESS' ? '成功' : '失败' }}
                  </span>
                </td>
                <td>
                  <button class="detail-btn" @click="showDetail(log)">查看</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-if="totalPages > 1" class="pagination">
          <button
            class="page-btn"
            :disabled="currentPage === 0"
            @click="goToPage(0)"
          >首页</button>
          <button
            class="page-btn"
            :disabled="currentPage === 0"
            @click="goToPage(currentPage - 1)"
          >上一页</button>
          <span class="page-info">第 {{ currentPage + 1 }} / {{ totalPages }} 页</span>
          <button
            class="page-btn"
            :disabled="currentPage >= totalPages - 1"
            @click="goToPage(currentPage + 1)"
          >下一页</button>
          <button
            class="page-btn"
            :disabled="currentPage >= totalPages - 1"
            @click="goToPage(totalPages - 1)"
          >末页</button>
        </div>
      </div>

      <transition name="modal">
        <div v-if="detailVisible" class="modal-overlay" @click.self="detailVisible = false">
          <div class="modal-content">
            <div class="modal-header">
              <h3>日志详情 #{{ detailLog.id }}</h3>
              <button class="modal-close" @click="detailVisible = false">✕</button>
            </div>
            <div class="modal-body">
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">操作类型</span>
                  <span class="detail-value">{{ detailLog.operationType }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">操作者</span>
                  <span class="detail-value">{{ detailLog.operatorUsername || '-' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">IP 地址</span>
                  <span class="detail-value">{{ detailLog.ipAddress || '-' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">操作时间</span>
                  <span class="detail-value">{{ formatTime(detailLog.operationTime) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">操作结果</span>
                  <span :class="['detail-value', detailLog.result === 'SUCCESS' ? 'text-success' : 'text-error']">
                    {{ detailLog.result === 'SUCCESS' ? '成功' : '失败' }}
                  </span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">请求路径</span>
                  <span class="detail-value">{{ detailLog.requestUrl || '-' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">方法名</span>
                  <span class="detail-value code-text">{{ detailLog.methodName || '-' }}</span>
                </div>
                <div class="detail-item full-width" v-if="detailLog.errorMessage">
                  <span class="detail-label">错误信息</span>
                  <span class="detail-value text-error">{{ detailLog.errorMessage }}</span>
                </div>
                <div class="detail-item full-width" v-if="detailLog.requestParams">
                  <span class="detail-label">请求参数</span>
                  <pre class="detail-value code-text params-text">{{ formatParams(detailLog.requestParams) }}</pre>
                </div>
              </div>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script>
import { searchAuditLogs } from '../api/auditLog'

export default {
  name: 'AuditLogView',
  data() {
    return {
      filters: {
        operationType: '',
        username: '',
        startTime: '',
        endTime: ''
      },
      logs: [],
      loading: false,
      message: '',
      messageType: '',
      currentPage: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
      detailVisible: false,
      detailLog: {}
    }
  },
  mounted() {
    this.fetchLogs()
  },
  methods: {
    async fetchLogs() {
      this.loading = true
      this.message = ''
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        }
        if (this.filters.operationType) params.operationType = this.filters.operationType
        if (this.filters.username) params.username = this.filters.username
        if (this.filters.startTime) params.startTime = this.formatDateTimeLocal(this.filters.startTime)
        if (this.filters.endTime) params.endTime = this.formatDateTimeLocal(this.filters.endTime)

        const response = await searchAuditLogs(params)
        if (response.data.code === 200) {
          const data = response.data.data
          this.logs = data.content
          this.totalElements = data.totalElements
          this.totalPages = data.totalPages
          this.currentPage = data.pageNumber
        } else {
          this.message = response.data.message || '查询失败'
          this.messageType = 'error'
        }
      } catch (error) {
        this.message = error.response?.data?.message || '查询失败，请检查网络连接'
        this.messageType = 'error'
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.currentPage = 0
      this.fetchLogs()
    },
    resetFilters() {
      this.filters = {
        operationType: '',
        username: '',
        startTime: '',
        endTime: ''
      }
      this.currentPage = 0
      this.fetchLogs()
    },
    goToPage(page) {
      this.currentPage = page
      this.fetchLogs()
    },
    showDetail(log) {
      this.detailLog = log
      this.detailVisible = true
    },
    formatTime(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    formatDateTimeLocal(val) {
      if (!val) return ''
      return val.replace('T', ' ') + ':00'
    },
    formatParams(str) {
      if (!str) return '-'
      try {
        const parsed = JSON.parse(str)
        return JSON.stringify(parsed, null, 2)
      } catch {
        return str
      }
    },
    getOpClass(type) {
      const map = {
        '用户注册': 'op-register',
        '用户登录': 'op-login',
        '修改个人信息': 'op-update'
      }
      return map[type] || 'op-default'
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

.profile-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  margin-bottom: 24px;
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

.filter-actions {
  display: flex;
  gap: 8px;
  align-items: center;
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

.refresh-btn:hover {
  background: white;
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.search-btn {
  width: auto;
  padding: 8px 20px;
  font-size: 14px;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.filter-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-weight: 600;
}

.filter-input,
.filter-select {
  padding: 10px 14px;
  border: 2px solid var(--border-color);
  border-radius: 8px;
  font-size: 14px;
  background: var(--bg-light);
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.filter-input:focus,
.filter-select:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.15);
  background: white;
}

.total-count {
  font-size: 13px;
  color: var(--text-muted);
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.log-table-wrapper {
  overflow-x: auto;
}

.log-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.log-table thead {
  background: var(--bg-light);
}

.log-table th {
  padding: 12px 16px;
  text-align: left;
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-weight: 600;
  border-bottom: 2px solid var(--border-color);
  white-space: nowrap;
}

.log-table td {
  padding: 14px 16px;
  border-bottom: 1px solid var(--border-color);
  color: var(--text-primary);
  vertical-align: middle;
}

.log-table tbody tr:hover {
  background: rgba(102, 126, 234, 0.04);
}

.op-tag {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.op-register {
  background: #ecfdf5;
  color: #065f46;
}

.op-login {
  background: #eff6ff;
  color: #1e40af;
}

.op-update {
  background: #fef3c7;
  color: #92400e;
}

.op-default {
  background: var(--bg-light);
  color: var(--text-secondary);
}

.result-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.result-badge.success {
  background: #ecfdf5;
  color: #065f46;
}

.result-badge.fail {
  background: #fef2f2;
  color: #991b1b;
}

.ip-cell {
  font-family: 'SF Mono', 'Fira Code', monospace;
  font-size: 13px;
  color: var(--text-secondary);
}

.time-cell {
  white-space: nowrap;
  font-size: 13px;
  color: var(--text-secondary);
}

.detail-btn {
  padding: 6px 12px;
  background: rgba(102, 126, 234, 0.1);
  color: var(--primary-color);
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.detail-btn:hover {
  background: rgba(102, 126, 234, 0.2);
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.page-btn {
  padding: 8px 16px;
  background: var(--bg-light);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.page-btn:hover:not(:disabled) {
  background: white;
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: var(--text-secondary);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal-content {
  background: white;
  border-radius: 16px;
  width: 90%;
  max-width: 700px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h3 {
  font-size: 18px;
  color: var(--text-primary);
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 20px;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all var(--transition-fast);
}

.modal-close:hover {
  background: var(--bg-light);
  color: var(--text-primary);
}

.modal-body {
  padding: 24px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-label {
  font-size: 12px;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-weight: 600;
}

.detail-value {
  font-size: 14px;
  color: var(--text-primary);
}

.text-success {
  color: var(--success-color);
  font-weight: 600;
}

.text-error {
  color: var(--error-color);
  font-weight: 600;
}

.code-text {
  font-family: 'SF Mono', 'Fira Code', monospace;
  font-size: 12px;
  background: var(--bg-light);
  padding: 8px 12px;
  border-radius: 6px;
  word-break: break-all;
}

.params-text {
  white-space: pre-wrap;
  max-height: 200px;
  overflow-y: auto;
}

.message {
  padding: 14px 18px;
  border-radius: var(--border-radius-sm);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.message.success {
  background: #ecfdf5;
  color: #065f46;
  border: 1px solid #a7f3d0;
}

.message.error {
  background: #fef2f2;
  color: #991b1b;
  border: 1px solid #fecaca;
}

.message-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.spinner.small {
  width: 14px;
  height: 14px;
  border-width: 2px;
  border: 2px solid transparent;
  border-top-color: currentColor;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  display: inline-block;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .page-content {
    padding: 20px 16px;
  }

  .filter-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .header-text h1 {
    font-size: 26px;
  }
}
</style>
