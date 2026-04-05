<template>
  <div class="page-card">
    <h3 class="page-title">选课信息管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索学号或姓名" style="width: 200px" @keyup.enter="loadSelections" />
      <el-select v-model="filterStatus" placeholder="选择状态" clearable style="width: 120px" @change="loadSelections">
        <el-option label="待审批" value="pending" />
        <el-option label="已通过" value="approved" />
        <el-option label="已拒绝" value="rejected" />
        <el-option label="已取消" value="cancelled" />
      </el-select>
      <el-button type="primary" @click="loadSelections">搜索</el-button>
    </div>
    
    <el-table :data="selections" stripe v-loading="loading">
      <el-table-column prop="student.studentNo" label="学号" width="120" />
      <el-table-column prop="student.name" label="学生姓名" width="100" />
      <el-table-column prop="course.name" label="课程名称" min-width="150" />
      <el-table-column prop="course.credit" label="学分" width="60" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="选课时间" width="180">
        <template #default="{ row }">{{ formatDate(row.selectTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <template v-if="row.status === 'pending'">
            <el-button type="success" size="small" @click="approveSelection(row)">通过</el-button>
            <el-button type="danger" size="small" @click="rejectSelection(row)">拒绝</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const selections = ref([])
const keyword = ref('')
const filterStatus = ref('')
const loading = ref(false)

const loadSelections = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/selections', {
      params: {
        keyword: keyword.value,
        status: filterStatus.value
      }
    })
    selections.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const approveSelection = async (selection) => {
  try {
    await request.post(`/admin/approve/${selection.id}`)
    ElMessage.success('审批通过')
    loadSelections()
  } catch (error) {
    console.error(error)
  }
}

const rejectSelection = async (selection) => {
  try {
    await ElMessageBox.confirm('确定要拒绝该选课申请吗？', '提示', { type: 'warning' })
    await request.post(`/admin/reject/${selection.id}`)
    ElMessage.success('已拒绝')
    loadSelections()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const getStatusType = (status) => {
  const types = { pending: 'warning', approved: 'success', rejected: 'danger', cancelled: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待审批', approved: '已通过', rejected: '已拒绝', cancelled: '已取消' }
  return texts[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadSelections()
})
</script>
