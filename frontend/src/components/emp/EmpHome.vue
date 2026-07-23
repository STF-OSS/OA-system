<template>
  <div class="emp-home">
    <el-container>
      <!-- 头部 -->
      <el-header>
        <div class="header-content">
          <h2>员工办公系统</h2>
          <div class="user-info">
            <span>欢迎，{{ userInfo.name || '员工' }}</span>
            <el-button @click="logout" type="primary" plain size="small">退出登录</el-button>
          </div>
        </div>
      </el-header>
      
      <el-container>
        <!-- 侧边栏 -->
        <el-aside width="200px">
          <el-menu
            :default-active="$route.path"
            router
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
          >
            <el-menu-item index="/emp-home/info">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="/emp-home/sign-in">
              <el-icon><Clock /></el-icon>
              <span>员工签到</span>
            </el-menu-item>
            <el-menu-item index="/emp-home/sign-message">
              <el-icon><Document /></el-icon>
              <span>签到记录</span>
            </el-menu-item>
            <el-menu-item index="/emp-home/update-pwd">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </el-menu-item>
            <el-menu-item index="/emp-home/ai-chat">
              <el-icon><Service /></el-icon>
              <span>AI 客服</span>
            </el-menu-item>
            <el-menu-item index="/emp-home/leave-apply">
              <el-icon><Calendar /></el-icon>
              <span>请假申请</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <!-- 主内容区 -->
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>

    <el-dialog
      v-model="noticeDialogVisible"
      :title="`新公告 (${unreadNotices.length})`"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="unreadNotices.length > 0" class="notice-list">
        <el-timeline>
          <el-timeline-item
            v-for="(notice, index) in unreadNotices"
            :key="notice.id"
            :type="getNoticeType(notice.type)"
            :icon="Bell"
          >
            <div class="notice-item">
              <div class="notice-header">
                <span class="notice-title">{{ notice.title }}</span>
                <el-tag :type="getNoticeTagType(notice.type)" size="small">
                  {{ getNoticeLabel(notice.type) }}
                </el-tag>
              </div>
              <p class="notice-content">{{ notice.content }}</p>
              <span class="notice-time">{{ formatTime(notice.publishTime) }}</span>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <div v-else class="empty-notice">
        <el-icon class="empty-icon"><Bell /></el-icon>
        <p>暂无新公告</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="closeNoticeDialog">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Clock, Document, Lock, Service, Calendar, Bell } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const userInfo = ref<any>({})
const empName = ref<string>('')

const noticeDialogVisible = ref(false)
const unreadNotices = ref<any[]>([])

const getNoticeType = (type: string) => {
  const types: Record<string, string> = {
    normal: '',
    important: 'warning',
    urgent: 'danger'
  }
  return types[type] || ''
}

const getNoticeTagType = (type: string) => {
  const types: Record<string, string> = {
    normal: '',
    important: 'warning',
    urgent: 'danger'
  }
  return types[type] || ''
}

const getNoticeLabel = (type: string) => {
  const labels: Record<string, string> = {
    normal: '普通',
    important: '重要',
    urgent: '紧急'
  }
  return labels[type] || type
}

const formatTime = (time: string) => {
  if (!time) return ''
  try {
    return new Date(time).toLocaleString('zh-CN')
  } catch {
    return time
  }
}

const loadUnreadNotices = async () => {
  try {
    const response = await axios.get('/api/v1/employee/notices/unread')
    if (response.data && response.data.data) {
      unreadNotices.value = response.data.data
      if (unreadNotices.value.length > 0) {
        noticeDialogVisible.value = true
      }
    }
  } catch (error) {
    console.error('获取未读公告失败:', error)
  }
}

const closeNoticeDialog = async () => {
  noticeDialogVisible.value = false
  for (const notice of unreadNotices.value) {
    try {
      await axios.post(`/api/v1/employee/notices/${notice.id}/read`)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

onMounted(async () => {
  try {
    const response = await axios.get('/api/v1/employee/profile')
    if (response.data && response.data.data) {
      userInfo.value = response.data.data
      await loadUnreadNotices()
    }
  } catch (error) {
    console.error('获取员工信息失败:', error)
  }
})

const logout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '退出确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    // 用户确认后执行logout
    try {
      const response = await axios.post('/api/v1/employee/logout')
      ElMessage.success('退出登录成功')
    } catch (error) {
      console.error('退出登录失败:', error)
      ElMessage.warning('退出登录失败，但将跳转到登录页')
    } finally {
      // 无论API调用是否成功，都清除本地状态并跳转
      userInfo.value = {}
      router.push('/emp-login')
    }
  } catch {
    // 用户取消了退出操作
    ElMessage.info('已取消退出')
  }
}

const getEmpName = async () => {
  try {
    const response = await axios.get('/api/v1/employee/profile')
    if (response.data && response.data.data && response.data.data.name) {
      empName.value = response.data.data.name
    }
  } catch (error) {
    console.error('获取员工信息失败:', error)
  }
}
</script>

<style scoped>
.emp-home {
  height: 100vh;
  background-color: #1f1f20;
  overflow: hidden;
}

.emp-home .el-container {
  height: 100vh;
}

.emp-home .el-container:nth-child(2) {
  height: calc(100vh - 60px);
}

.el-header {
  background-color: #033363;
  color: white;
  line-height: 60px;
  height: 60px !important;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info .el-button {
  background-color: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
  color: white;
}

.user-info .el-button:hover {
  background-color: rgba(255, 255, 255, 0.3);
  border-color: white;
  color: white;
}

.el-aside {
  background-color: #052042;
  width: 200px !important;
  height: 100%;
}

.el-menu {
  border-right: none;
  height: 100%;
}

.el-main {
  background-color: #f5f5f5;
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.notice-list {
  max-height: 500px;
  overflow-y: auto;
}

.notice-item {
  margin-bottom: 20px;
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notice-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.notice-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 10px 0;
}

.notice-time {
  font-size: 12px;
  color: #909399;
}

.empty-notice {
  text-align: center;
  padding: 40px;
}

.empty-icon {
  font-size: 48px;
  color: #C0C4CC;
  margin-bottom: 16px;
}
</style> 