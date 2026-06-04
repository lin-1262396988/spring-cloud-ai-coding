<template>
  <div class="home-container">
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <i class="el-icon-s-platform"></i>
          <span>Spring Cloud AI Coding</span>
        </div>
        <div class="user-info">
          <span class="welcome">欢迎回来，{{ nickname || username }}</span>
          <el-button type="text" @click="handleLogout" class="logout-btn">
            <i class="el-icon-switch-button"></i>
            退出登录
          </el-button>
        </div>
      </div>
    </el-header>
    <el-main class="main">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-card class="info-card">
            <div slot="header" class="card-header">
              <span>用户信息</span>
            </div>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="ID">
                {{ userInfo.id || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="用户名">
                {{ userInfo.username || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="昵称">
                {{ userInfo.nickname || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="邮箱">
                {{ userInfo.email || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="手机号">
                {{ userInfo.phone || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="注册时间">
                {{ formatDate(userInfo.createTime) }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
      <el-row :gutter="20" class="stats-row">
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon blue">
                <i class="el-icon-user"></i>
              </div>
              <div class="stat-info">
                <div class="stat-label">当前用户</div>
                <div class="stat-value">{{ nickname || username }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon green">
                <i class="el-icon-s-check"></i>
              </div>
              <div class="stat-info">
                <div class="stat-label">登录状态</div>
                <div class="stat-value success">已登录</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon orange">
                <i class="el-icon-time"></i>
              </div>
              <div class="stat-info">
                <div class="stat-label">访问时间</div>
                <div class="stat-value">{{ currentTime }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-main>
  </div>
</template>

<script>
import store from '@/store'
import { getUserInfo } from '@/api/auth'

export default {
  name: 'Home',
  data() {
    return {
      userInfo: {},
      currentTime: '',
      timer: null
    }
  },
  computed: {
    username() {
      return store.state.userInfo.username || ''
    },
    nickname() {
      return store.state.userInfo.nickname || ''
    }
  },
  created() {
    this.loadUserInfo()
    this.startTimer()
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  },
  methods: {
    loadUserInfo() {
      getUserInfo()
        .then(res => {
          this.userInfo = res.data
        })
        .catch(err => {
          console.error('获取用户信息失败', err)
        })
      this.userInfo = store.state.userInfo
    },
    startTimer() {
      this.updateTime()
      this.timer = setInterval(() => {
        this.updateTime()
      }, 1000)
    },
    updateTime() {
      const now = new Date()
      this.currentTime = now.toLocaleString('zh-CN', {
        hour12: false,
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    formatDate(date) {
      if (!date) return '-'
      return new Date(date).toLocaleString('zh-CN', {
        hour12: false,
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          store.dispatch('logout')
          this.$message.success('已退出登录')
          this.$router.push('/login')
        })
        .catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.home-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0;
  height: 60px;
  line-height: 60px;

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 30px;

    .logo {
      display: flex;
      align-items: center;
      font-size: 18px;
      font-weight: 600;
      color: #333;

      i {
        font-size: 24px;
        color: #667eea;
        margin-right: 10px;
      }
    }

    .user-info {
      display: flex;
      align-items: center;

      .welcome {
        margin-right: 20px;
        color: #666;
        font-size: 14px;
      }

      .logout-btn {
        color: #ff4d4f;
        font-size: 14px;

        i {
          margin-right: 5px;
        }
      }
    }
  }
}

.main {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.info-card {
  margin-bottom: 20px;

  .card-header {
    font-size: 16px;
    font-weight: 600;
    color: #333;
  }
}

.stats-row {
  margin-top: 20px;
}

.stat-card {
  border-radius: 8px;
  border: none;

  :deep(.el-card__body) {
    padding: 24px;
  }

  .stat-content {
    display: flex;
    align-items: center;

    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;

      i {
        font-size: 30px;
        color: #fff;
      }

      &.blue {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }

      &.green {
        background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
      }

      &.orange {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
    }

    .stat-info {
      .stat-label {
        font-size: 14px;
        color: #999;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 18px;
        font-weight: 600;
        color: #333;

        &.success {
          color: #52c41a;
        }
      }
    }
  }
}
</style>
