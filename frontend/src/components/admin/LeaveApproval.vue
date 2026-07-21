<template>
  <div class="leave-approval">
    <el-card>
      <template #header>
        <span>请假审批</span>
      </template>
      
      <el-table :data="leaveList" v-loading="loading">
        <el-table-column label="序号" type="index" />
        <el-table-column label="员工工号" prop="number" />
        <el-table-column label="员工姓名" prop="name" />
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
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'pending'" 
              type="success" 
              size="small"
              @click="approveLeave(row.id)"
            >
              通过
            </el-button>
            <el-button 
              v-if="row.status === 'pending'" 
              type="danger" 
              size="small"
              @click="rejectLeave(row.id)"
            >
              拒绝
            </el-button>
            <el-button 
              v-if="row.status !== 'pending'" 
              type="primary" 
              size="small"
              @click="viewDetail(row)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" title="请假详情" width="500px">
      <el-form :model="detailData" label-width="100px">
        <el-form-item label="员工工号">
          <el-input :value="detailData.number" disabled />
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input :value="detailData.name" disabled />
        </el-form-item>
        <el-form-item label="请假类型">
          <el-input :value="detailData.leaveType" disabled />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-input :value="detailData.startDate" disabled />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-input :value="detailData.endDate" disabled />
        </el-form-item>
        <el-form-item label="天数">
          <el-input :value="detailData.days" disabled />
        </el-form-item>
        <el-form-item label="原因">
          <el-textarea :value="detailData.reason" rows="4" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="getStatusType(detailData.status)">
            {{ getStatusText(detailData.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="申请时间">
          <el-input :value="detailData.createTime" disabled />
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const dialogVisible = ref(false)

const leaveList = ref<any[]>([])

const detailData = reactive({
  id: 0,
  number: 0,
  name: '',
  leaveType: '',
  startDate: '',
  endDate: '',
  days: 0,
  reason: '',
  status: '',
  createTime: ''
})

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

const loadLeaveList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/v1/admin/leave-apply')
    
    if (response.data.code === 200 && response.data.data) {
      leaveList.value = response.data.data
    }
  } catch (error) {
    console.error('获取请假列表失败:', error)
  } finally {
    loading.value = false
  }
}

const approveLeave = async (id: number) => {
  await ElMessageBox.confirm('确定要批准该请假申请吗？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    const response = await axios.put(`/api/v1/admin/leave-apply/approve/${id}`)
    
    if (response.data.code === 200) {
      ElMessage.success('审批通过')
      loadLeaveList()
    } else {
      ElMessage.error(response.data.message || '审批失败')
    }
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败')
  }
}

const rejectLeave = async (id: number) => {
  await ElMessageBox.confirm('确定要拒绝该请假申请吗？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    const response = await axios.put(`/api/v1/admin/leave-apply/reject/${id}`)
    
    if (response.data.code === 200) {
      ElMessage.success('审批拒绝')
      loadLeaveList()
    } else {
      ElMessage.error(response.data.message || '审批失败')
    }
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败')
  }
}

const viewDetail = (row: any) => {
  Object.assign(detailData, row)
  dialogVisible.value = true
}

onMounted(() => {
  loadLeaveList()
})
</script>

<style scoped>
.leave-approval {
  padding: 20px;
}
</style>