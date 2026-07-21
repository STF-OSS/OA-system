<template>
  <div class="sign-list">
    <b class="page-title">签到时间列表</b>
    
    <!-- 筛选条件 -->
    <el-form :inline="true" :model="searchForm" class="search-form" style="margin-bottom: 20px;">
      <el-form-item label="日期">
        <el-date-picker
          v-model="searchForm.date"
          type="date"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          placeholder="选择日期"
          style="width: 200px;"
        />
      </el-form-item>
      <el-form-item label="员工工号">
        <el-input
          v-model.number="searchForm.number"
          type="number"
          placeholder="输入员工工号"
          style="width: 150px;"
        />
      </el-form-item>
      <el-form-item label="部门">
        <el-select
          v-model="searchForm.deptName"
          placeholder="选择部门"
          style="width: 150px;"
        >
          <el-option
            v-for="dept in deptOptions"
            :key="dept.dept_id"
            :label="dept.dept_name"
            :value="dept.dept_name"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="签到状态">
        <el-select
          v-model="searchForm.state"
          placeholder="选择状态"
          style="width: 120px;"
        >
          <el-option label="已签到" value="已签到" />
          <el-option label="未签到" value="未签到" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 视图切换 -->
    <div style="margin-bottom: 10px;">
      <el-radio-group v-model="viewMode" @change="handleViewModeChange">
        <el-radio-button label="daily">日期统计</el-radio-button>
        <el-radio-button label="records">员工签到记录</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 数据展现表格 -->
    <el-table :data="tableData" v-loading="loading">
      <template v-if="viewMode === 'daily'">
        <el-table-column 
          label="签到日期" 
          prop="date" 
          min-width="180" 
          align="center" 
        />
        <el-table-column label="操作" min-width="200" align="center">
          <template #default="{ row }">
            <el-button @click="showHistory(row)" type="warning">查看详细信息</el-button>
          </template>
        </el-table-column>
      </template>
      <template v-else>
        <el-table-column 
          label="签到日期" 
          prop="dateOnly" 
          min-width="120" 
          align="center" 
        />
        <el-table-column 
          label="员工工号" 
          prop="number" 
          min-width="100" 
          align="center" 
        />
        <el-table-column 
          label="员工姓名" 
          prop="name" 
          min-width="100" 
          align="center" 
        />
        <el-table-column 
          label="部门" 
          prop="dept_name" 
          min-width="120" 
          align="center" 
        />
        <el-table-column 
          label="签到状态" 
          prop="state" 
          min-width="100" 
          align="center" 
        >
          <template #default="{ row }">
            <el-tag :type="row.state === '已签到' ? 'success' : 'danger'">
              {{ row.state }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column 
          label="签到时间" 
          prop="signDate" 
          min-width="180" 
          align="center" 
        />
        <el-table-column 
          label="签到地点" 
          prop="sign_address" 
          min-width="150" 
          align="center" 
        />
      </template>
    </el-table>

    <!-- 分页组件 -->
    <el-pagination
      :current-page="pagination.currentPage"
      :page-size="pagination.pageSize"
      :page-sizes="[5, 8, 12]"
      :total="pagination.total"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px;"
    />

    <!-- 查看具体签到信息对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      title="查看具体签到信息" 
      width="550px"
      @close="resetForm"
    >
      <el-form 
        :label-position="'right'" 
        :model="editFormData" 
        class="demo-ruleForm" 
        label-width="120px"
        ref="editFormRef"
        v-loading="detailLoading"
      >
        <el-form-item label="查看的日期：" prop="signDate">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.signDate"
          />
        </el-form-item>
        
        <el-divider content-position="left">上班签到统计</el-divider>
        <el-form-item label="已签到人数：" prop="morningSignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.morningSignedCount"
          />
          <el-button @click="showSignCount('a')" type="warning" style="margin-left: 10px;">
            查看详情
          </el-button>
        </el-form-item>
        <el-form-item label="未签到人数：" prop="morningUnsignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.morningUnsignedCount"
          />
          <el-button @click="showNoSignCount('a')" type="warning" style="margin-left: 10px;">
            查看详情
          </el-button>
        </el-form-item>
        
        <el-divider content-position="left">下班签退统计</el-divider>
        <el-form-item label="已签退人数：" prop="eveningSignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.eveningSignedCount"
          />
          <el-button @click="showSignCount('p')" type="warning" style="margin-left: 10px;">
            查看详情
          </el-button>
        </el-form-item>
        <el-form-item label="未签退人数：" prop="eveningUnsignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.eveningUnsignedCount"
          />
          <el-button @click="showNoSignCount('p')" type="warning" style="margin-left: 10px;">
            查看详情
          </el-button>
        </el-form-item>
        
        <el-divider content-position="left">总计</el-divider>
        <el-form-item label="总签到人次：" prop="totalSignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.totalSignedCount"
          />
        </el-form-item>
        <el-form-item label="总未签到人次：" prop="totalUnsignedCount">
          <el-input 
            :disabled="true" 
            style="background-color: white; width: 150px;"
            v-model="editFormData.totalUnsignedCount"
          />
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const loading = ref(false)
const detailLoading = ref(false)
const dialogVisible = ref(false)
const tableData = ref<any[]>([])
const editFormRef = ref<FormInstance>()
const deptOptions = ref<any[]>([])

const viewMode = ref('daily')

const searchForm = reactive({
  date: '',
  number: null,
  deptName: '',
  state: ''
})

const editFormData = reactive({
  signDate: '',
  signCount: '',
  noSignCount: '',
  morningSignedCount: 0,
  morningUnsignedCount: 0,
  eveningSignedCount: 0,
  eveningUnsignedCount: 0,
  totalSignedCount: 0,
  totalUnsignedCount: 0
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 8,
  total: 0
})

const selectByPage = async () => {
  loading.value = true
  try {
    let url = ''
    const params: any = {
      currentPage: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (viewMode.value === 'daily') {
      url = '/api/v1/admin/attendance/daily-statistics'
    } else {
      url = '/api/v1/admin/attendance/search'
      if (searchForm.date) {
        params.date = searchForm.date
      }
      if (searchForm.number) {
        params.number = searchForm.number
      }
      if (searchForm.deptName) {
        params.deptName = searchForm.deptName
      }
      if (searchForm.state) {
        params.state = searchForm.state
      }
    }
    
    const response = await axios.get(url, {
      params
    })
    
    if (response.data && response.data.data) {
      tableData.value = response.data.data || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error('获取考勤记录失败')
    }
  } catch (error) {
    console.error('获取考勤记录失败:', error)
    ElMessage.error('获取考勤记录失败')
  } finally {
    loading.value = false
  }
}

const handleViewModeChange = () => {
  pagination.currentPage = 1
  selectByPage()
}

const handleSearch = () => {
  pagination.currentPage = 1
  selectByPage()
}

const handleReset = () => {
  searchForm.date = ''
  searchForm.number = null
  searchForm.deptName = ''
  searchForm.state = ''
  pagination.currentPage = 1
  selectByPage()
}

const loadDeptOptions = async () => {
  try {
    const response = await axios.get('/api/v1/admin/employees/departments')
    if (response.data && response.data.data) {
      deptOptions.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取部门列表失败:', error)
  }
}

const handleSizeChange = (pageSize: number) => {
  pagination.pageSize = pageSize
  selectByPage()
}

const handleCurrentChange = (pageNum: number) => {
  pagination.currentPage = pageNum
  selectByPage()
}

const showHistory = async (row: any) => {
  dialogVisible.value = true
  detailLoading.value = true
  
  // 设置基本信息
  Object.assign(editFormData, {
    signDate: row.date,
    signCount: row.yc,
    noSignCount: row.nc,
    morningSignedCount: 0,
    morningUnsignedCount: 0,
    eveningSignedCount: 0,
    eveningUnsignedCount: 0,
    totalSignedCount: 0,
    totalUnsignedCount: 0
  })
  
  try {
    // 获取详细的签到签退统计
    const response = await axios.get('/api/v1/admin/attendance/daily-details', {
      params: { date: row.date }
    })
    
    if (response.data && response.data.data) {
      const data = response.data.data
      Object.assign(editFormData, {
        morningSignedCount: data.morningSignedCount || 0,
        morningUnsignedCount: data.morningUnsignedCount || 0,
        eveningSignedCount: data.eveningSignedCount || 0,
        eveningUnsignedCount: data.eveningUnsignedCount || 0,
        totalSignedCount: data.totalSignedCount || 0,
        totalUnsignedCount: data.totalUnsignedCount || 0
      })
    }
  } catch (error) {
    console.error('获取详细统计失败:', error)
    ElMessage.error('获取详细统计失败')
  } finally {
    detailLoading.value = false
  }
}

const showSignCount = (type?: string) => {
  // 根据类型构建查询参数
  let queryParams = `type=signed&date=${editFormData.signDate}`
  if (type) {
    queryParams += `&signType=${type}`
  }
  
  // 在新标签页中打开已签到页面
  window.open(`/admin-home/sign-statistics?${queryParams}`, '_blank')
  dialogVisible.value = false
}

const showNoSignCount = (type?: string) => {
  // 根据类型构建查询参数
  let queryParams = `type=unsigned&date=${editFormData.signDate}`
  if (type) {
    queryParams += `&signType=${type}`
  }
  
  // 在新标签页中打开未签到页面
  window.open(`/admin-home/sign-statistics?${queryParams}`, '_blank')
  dialogVisible.value = false
}

const resetForm = () => {
  Object.assign(editFormData, {
    signDate: '',
    signCount: '',
    noSignCount: '',
    morningSignedCount: 0,
    morningUnsignedCount: 0,
    eveningSignedCount: 0,
    eveningUnsignedCount: 0,
    totalSignedCount: 0,
    totalUnsignedCount: 0
  })
}

onMounted(() => {
  loadDeptOptions()
  selectByPage()
})
</script>

<style scoped>
.sign-list {
  padding: 20px;
}

.page-title {
  color: red;
  font-size: 20px;
  margin-bottom: 20px;
  display: block;
}
</style>
