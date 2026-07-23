<template>
  <div class="notice-manage">
    <div class="header-section">
      <h1 class="page-title">
        <el-icon><Bell /></el-icon>
        公告管理
      </h1>
      <el-button @click="openAddDialog" type="primary">
        <el-icon><Plus /></el-icon>
        新建公告
      </el-button>
    </div>

    <el-card class="content-card">
      <el-table :data="noticeList" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTagType(row.type)">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="过期时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.expireTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="success" v-if="row.status === 'draft'" @click="publishNotice(row)">发布</el-button>
            <el-button size="small" type="danger" @click="deleteNotice(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '新建公告'" width="800px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="公告标题" required>
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告类型" required>
          <el-select v-model="form.type" placeholder="请选择公告类型">
            <el-option label="普通" value="normal" />
            <el-option label="重要" value="important" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="公告内容" required>
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker
            v-model="expireDateTime"
            type="datetime"
            placeholder="选择过期时间"
          />
        </el-form-item>
        <el-form-item label="目标对象" required>
          <div class="target-section">
            <el-checkbox-group v-model="targetTypes">
              <el-checkbox label="all" border>全体员工</el-checkbox>
            </el-checkbox-group>
            <div v-if="!targetTypes.includes('all')" class="target-picker">
              <el-button type="primary" plain size="small" @click="openEmpPicker">选择员工</el-button>
              <el-button type="primary" plain size="small" @click="openDeptPicker">选择部门</el-button>
            </div>
          </div>
          <div v-if="selectedTargets.length > 0" class="target-list">
            <el-tag
              v-for="(target, index) in selectedTargets"
              :key="index"
              closable
              @close="removeTarget(index)"
            >
              {{ target.targetName }}
            </el-tag>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveNotice">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="empPickerVisible" title="选择员工" width="600px">
      <el-table :data="empList" border @selection-change="handleEmpSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="number" label="工号" width="100" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="dept_name" label="部门" />
        <el-table-column prop="duty_name" label="职务" />
      </el-table>
      <template #footer>
        <el-button @click="empPickerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEmpSelection">确认选择</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="deptPickerVisible" title="选择部门" width="600px">
      <el-table :data="deptList" border @selection-change="handleDeptSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="dept_id" label="部门ID" width="100" />
        <el-table-column prop="dept_name" label="部门名称" />
        <el-table-column prop="dept_num" label="人数" />
      </el-table>
      <template #footer>
        <el-button @click="deptPickerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeptSelection">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const noticeList = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({
  id: null,
  title: '',
  content: '',
  type: 'normal',
  status: 'draft',
  expireTime: '' as string,
  targets: []
})

const expireDateTime = ref<Date | null>(null)

const targetTypes = ref<string[]>([])
const selectedTargets = ref<any[]>([])
const empPickerVisible = ref(false)
const deptPickerVisible = ref(false)
const empList = ref<any[]>([])
const deptList = ref<any[]>([])
const selectedEmps = ref<any[]>([])
const selectedDepts = ref<any[]>([])

const getTagType = (type: string) => {
  const types: Record<string, string> = {
    normal: '',
    important: 'warning',
    urgent: 'danger'
  }
  return types[type] || ''
}

const getTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    normal: '普通',
    important: '重要',
    urgent: '紧急'
  }
  return labels[type] || type
}

const getStatusTagType = (status: string) => {
  const types: Record<string, string> = {
    draft: 'info',
    published: 'success',
    expired: 'danger'
  }
  return types[status] || ''
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    draft: '草稿',
    published: '已发布',
    expired: '已过期'
  }
  return labels[status] || status
}

const loadNoticeList = async () => {
  try {
    const response = await axios.get('/api/v1/admin/notices', {
      params: {
        currentPage: currentPage.value,
        pageSize: pageSize.value
      }
    })
    if (response.data && response.data.data) {
      noticeList.value = response.data.data
      total.value = response.data.total || 0
    }
  } catch (error) {
    console.error('获取公告列表失败:', error)
    ElMessage.error('获取公告列表失败')
  }
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadNoticeList()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  loadNoticeList()
}

const openAddDialog = () => {
  isEdit.value = false
  form.value = {
    id: null,
    title: '',
    content: '',
    type: 'normal',
    status: 'draft',
    expireTime: '',
    targets: []
  }
  expireDateTime.value = null
  targetTypes.value = []
  selectedTargets.value = []
  dialogVisible.value = true
}

const formatDateTime = (date: string) => {
  if (!date) return ''
  try {
    const d = new Date(date)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const hours = String(d.getHours()).padStart(2, '0')
    const minutes = String(d.getMinutes()).padStart(2, '0')
    const seconds = String(d.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  } catch {
    return date
  }
}

const openEditDialog = async (row: any) => {
  isEdit.value = true
  try {
    const response = await axios.get(`/api/v1/admin/notices/${row.id}`)
    if (response.data && response.data.data) {
      const data = response.data.data
      form.value = {
        id: data.id,
        title: data.title,
        content: data.content,
        type: data.type,
        status: data.status || 'draft',
        expireTime: '',
        targets: data.targets || []
      }
      if (data.expireTime) {
        expireDateTime.value = new Date(data.expireTime)
      } else {
        expireDateTime.value = null
      }
      selectedTargets.value = data.targets || []
      const allTarget = selectedTargets.value.find(t => t.targetType === 'all')
      if (allTarget) {
        targetTypes.value = ['all']
      }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取公告详情失败:', error)
    ElMessage.error('获取公告详情失败')
  }
}

const saveNotice = async () => {
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }
  if (selectedTargets.value.length === 0 && targetTypes.value.length === 0) {
    ElMessage.warning('请选择目标对象')
    return
  }

  const targets: any[] = []
  if (targetTypes.value.includes('all')) {
    targets.push({ targetType: 'all', targetId: 'all', targetName: '全体员工' })
  } else {
    targets.push(...selectedTargets.value)
  }

  const data: any = {
    title: form.value.title,
    content: form.value.content,
    type: form.value.type,
    status: form.value.status,
    targets
  }

  if (form.value.id) {
    data.id = form.value.id
  }

  if (expireDateTime.value) {
    const d = new Date(expireDateTime.value)
    data.expireTime = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
  }

  try {
    if (isEdit.value) {
      await axios.put(`/api/v1/admin/notices/${form.value.id}`, data)
      ElMessage.success('更新公告成功')
    } else {
      await axios.post('/api/v1/admin/notices', data)
      ElMessage.success('添加公告成功')
    }
    dialogVisible.value = false
    loadNoticeList()
  } catch (error) {
    console.error('保存公告失败:', error)
    ElMessage.error('保存公告失败')
  }
}

const publishNotice = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要发布此公告吗？', '发布确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.post(`/api/v1/admin/notices/${row.id}/publish`)
    ElMessage.success('发布公告成功')
    loadNoticeList()
  } catch {
    ElMessage.info('已取消发布')
  }
}

const deleteNotice = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除此公告吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/v1/admin/notices/${row.id}`)
    ElMessage.success('删除公告成功')
    loadNoticeList()
  } catch {
    ElMessage.info('已取消删除')
  }
}

const openEmpPicker = async () => {
  try {
    const response = await axios.get('/api/v1/admin/employees', {
      params: { currentPage: 1, pageSize: 100 }
    })
    if (response.data && response.data.data) {
      empList.value = response.data.data
    }
    empPickerVisible.value = true
  } catch (error) {
    console.error('获取员工列表失败:', error)
    ElMessage.error('获取员工列表失败')
  }
}

const handleEmpSelectionChange = (val: any[]) => {
  selectedEmps.value = val
}

const confirmEmpSelection = () => {
  selectedEmps.value.forEach(emp => {
    if (!selectedTargets.value.some(t => t.targetId === String(emp.number))) {
      selectedTargets.value.push({
        targetType: 'emp',
        targetId: String(emp.number),
        targetName: emp.name
      })
    }
  })
  empPickerVisible.value = false
}

const openDeptPicker = async () => {
  try {
    const response = await axios.get('/api/v1/admin/departments', {
      params: { currentPage: 1, pageSize: 100 }
    })
    if (response.data && response.data.data) {
      deptList.value = response.data.data
    }
    deptPickerVisible.value = true
  } catch (error) {
    console.error('获取部门列表失败:', error)
    ElMessage.error('获取部门列表失败')
  }
}

const handleDeptSelectionChange = (val: any[]) => {
  selectedDepts.value = val
}

const confirmDeptSelection = () => {
  selectedDepts.value.forEach(dept => {
    if (!selectedTargets.value.some(t => t.targetId === String(dept.dept_id))) {
      selectedTargets.value.push({
        targetType: 'dept',
        targetId: String(dept.dept_id),
        targetName: dept.dept_name
      })
    }
  })
  deptPickerVisible.value = false
}

const removeTarget = (index: number) => {
  selectedTargets.value.splice(index, 1)
}

onMounted(() => {
  loadNoticeList()
})
</script>

<style scoped>
.notice-manage {
  padding: 20px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  display: flex;
  align-items: center;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.content-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.target-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.target-picker {
  display: flex;
  gap: 8px;
}

.target-list {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
