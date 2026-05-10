<template>
  <div id="app">
    <!-- Background decorative shapes -->
    <div class="bg-shapes" v-if="!isLoggedIn">
      <div class="bg-shape"></div>
      <div class="bg-shape"></div>
      <div class="bg-shape"></div>
      <div class="bg-shape"></div>
      <div class="bg-shape"></div>
    </div>
    
    <transition name="nav-slide">
      <nav class="nav" v-if="isLoggedIn">
        <div class="nav-inner">
          <div class="nav-brand">
            <span class="brand-icon">👤</span>
            用户管理系统
          </div>
          <div class="nav-links">
            <router-link to="/profile">
              <span class="nav-icon">🏠</span>
              个人中心
            </router-link>
            <router-link to="/audit-log">
              <span class="nav-icon">📋</span>
              审计日志
            </router-link>
            <a href="#" class="logout-btn" @click.prevent="logout">
              <span class="nav-icon">🚪</span>
              退出登录
            </a>
          </div>
        </div>
      </nav>
    </transition>
    <transition name="page-fade" mode="out-in">
      <router-view :key="$route.path" />
    </transition>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      loggedIn: !!localStorage.getItem('user')
    }
  },
  computed: {
    isLoggedIn() {
      return this.loggedIn
    }
  },
  watch: {
    '$route'() {
      this.loggedIn = !!localStorage.getItem('user')
    }
  },
  methods: {
    logout() {
      localStorage.removeItem('user')
      this.loggedIn = false
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.brand-icon {
  margin-right: 8px;
}

.nav-icon {
  margin-right: 6px;
}

/* Navigation slide animation */
.nav-slide-enter-active,
.nav-slide-leave-active {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.nav-slide-enter-from,
.nav-slide-leave-to {
  transform: translateY(-100%);
  opacity: 0;
}

/* Page transition */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
