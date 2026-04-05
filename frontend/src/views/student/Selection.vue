<template>
  <div class="page-card">
    <h3 class="page-title">选课信息管理</h3>
    
    <div class="search-bar">
      <el-select v-model="filterStatus" placeholder="选择状态" clearable style="width: 150px" @change="loadSelections">
        <el-option label="待审批" value="pending" />
        <el-option label="已通过" value="approved" />
        <el-option label="已拒绝" value="rejected" />
      </el-select>
    </div>
    
    <el-table :data="selections" stripe v-loading="loading">
      <el-table-column prop="course.courseNo" label="课程编号" width="120" />
      <el-table-column prop="course.name" label="课程名称" min-width="150" />
      <el-table-column label="授课教师" width="100">
        <template #default="{ row }">{{ row.course?.teacherName || '待定' }}</template>
      </el-table-column>
      <el-table-column prop="course.credit" label="学分" width="60" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="选课时间" width="180">
        <template #default="{ row }">{{ formatDate(row.selectTime) }}</template>
      </el-table-column>
    </el-table>
    
    <div style="margin-top: 20px;">
      <el-statistic title="已选课程总数" :value="selections.length" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const selections = ref([])
const filterStatus = ref('')
const loading = ref(false)

const loadSelections = async () => {
  loading.value = true
  try {
    const res = await request.get('/student/selections')
    let data = res.data || []
    if (filterStatus.value) {
      data = data.filter(s => s.status === filterStatus.value)
    }
    selections.value = data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { pending: 'warning', approved: 'success', rejected: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待审批', approved: '已通过', rejected: '已拒绝' }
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
