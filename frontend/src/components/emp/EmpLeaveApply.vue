<template>
  <div class="emp-leave-apply">
    <el-card>
      <template #header>
        <span>请假申请</span>
      </template>
      
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="formData.leaveType" placeholder="请选择请假类型" style="width: 100%;">
            <el-option label="事假" value="事假" />
            <el-option label="病假" value="病假" />
            <el-option label="年假" value="年假" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker 
            v-model="formData.startDate" 
            type="date" 
            placeholder="选择开始日期"
            style="width: 100%;"
          />
        </el-form-item>
        
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker 
            v-model="formData.endDate" 
            type="date" 
            placeholder="选择结束日期"
            style="width: 100%;"
            :disabled-date="disabledDateEnd"
          />
        </el-form-item>
        
        <el-form-item label="请假天数">
          <el-input :value="days" disabled style="width: 100%;" />
        </el-form-item>
        
        <el-form-item label="请假原因" prop="reason">
          <el-input 
            v-model="formData.reason" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入请假原因" 
            style="width: 100%; min-height: 100px;"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">提交申请</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-top: 20px;">
      <template #header>
        <span>我的请假记录</span>
      </template>
      
      <el-table :data="leaveList" v-loading="listLoading">
        <el-table-column label="序号" type="index" />
        <el-table-column label="请假类型" prop="leaveType" />
        <el-table-column label="开始日期" prop="startDate" />
        <el-table-column label="结束日期" prop="endDate" />
        <el-table-column label="天数" prop="days" />
        <el-table-column label="原因" prop="reason" show-overflow-tooltip />
        <el-table-column label="状态" prop="status">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" prop="createTime" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import axios from 'axios'

const formRef = ref<FormInstance>()
const loading = ref(false)
const listLoading = ref(false)

const formData = reactive({
  leaveType: '',
  startDate: '',
  endDate: '',
  reason: ''
})

const leaveList = ref<any[]>([])

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const days = computed(() => {
  if (!formData.startDate || !formData.endDate) return ''
  const start = new Date(formData.startDate)
  const end = new Date(formData.endDate)
  const diff = end.getTime() - start.getTime()
  return (diff / (1000 * 60 * 60 * 24) + 1).toFixed(1)
})

const disabledDateEnd = (time: any) => {
  if (!formData.startDate) {
    return time.getTime() < new Date().setHours(0, 0, 0, 0)
  }
  return time.getTime() < new Date(formData.startDate).setHours(0, 0, 0, 0)
}

const getStatusType = (status: string) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status: string) => {
  switch (status) {
    case 'pending': return '待审批'
    case 'approved': return '已批准'
    case 'rejected': return '已拒绝'
    default: return status
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const profileResponse = await axios.get('/api/v1/employee/profile')
        const empInfo = profileResponse.data?.data || {}
        const number = empInfo.number || 0
        const name = empInfo.name || ''
        
        const formatDate = (date: any) => {
          if (typeof date === 'string') {
            if (date.includes('T')) {
              const d = new Date(date)
              const year = d.getFullYear()
              const month = String(d.getMonth() + 1).padStart(2, '0')
              const day = String(d.getDate()).padStart(2, '0')
              return `${year}-${month}-${day}`
            }
            return date
          } else if (date && typeof date === 'object') {
            if (date.format) {
              return date.format('YYYY-MM-DD')
            }
            const d = new Date(date)
            const year = d.getFullYear()
            const month = String(d.getMonth() + 1).padStart(2, '0')
            const day = String(d.getDate()).padStart(2, '0')
            return `${year}-${month}-${day}`
          }
          return date
        }
        
        const startDateStr = formatDate(formData.startDate)
        const endDateStr = formatDate(formData.endDate)
        
        const response = await axios.post('/api/v1/employee/leave-apply', {
          number,
          name,
          leaveType: formData.leaveType,
          startDate: startDateStr,
          endDate: endDateStr,
          days: parseFloat(days.value),
          reason: formData.reason
        })
        
        if (response.data.code === 200) {
          ElMessage.success('提交成功')
          resetForm()
          loadMyLeaveList()
        } else {
          ElMessage.error(response.data.message || '提交失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const resetForm = () => {
  formData.leaveType = ''
  formData.startDate = ''
  formData.endDate = ''
  formData.reason = ''
  formRef.value?.resetFields()
}

const loadMyLeaveList = async () => {
  listLoading.value = true
  try {
    const profileResponse = await axios.get('/api/v1/employee/profile')
    const empInfo = profileResponse.data?.data || {}
    const number = empInfo.number || 0
    
    const response = await axios.get('/api/v1/employee/leave-apply/my-leave', {
      params: { number }
    })
    
    if (response.data.code === 200 && response.data.data) {
      leaveList.value = response.data.data
    }
  } catch (error) {
    console.error('获取请假记录失败:', error)
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  loadMyLeaveList()
})
</script>

<style scoped>
.emp-leave-apply {
  padding: 20px;
}

.emp-leave-apply :deep(.el-form-item) {
  margin-bottom: 20px;
}

.emp-leave-apply :deep(.el-select),
.emp-leave-apply :deep(.el-date-picker),
.emp-leave-apply :deep(.el-input) {
  width: 100%;
}

.emp-leave-apply :deep(.el-textarea__inner) {
  width: 100%;
  min-height: 120px;
}
</style>