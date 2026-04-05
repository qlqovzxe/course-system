<template>
  <div class="page-card">
    <h3 class="page-title">取消选课管理</h3>
    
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
      <el-table-column label="取消时间" width="180">
        <template #default="{ row }">{{ formatDate(row.cancelTime) }}</template>
      </el-table-column>
    </el-table>
    
    <div style="margin-top: 20px;">
      <el-alert title="显示所有已取消的选课记录" type="info" :closable="false" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const selections = ref([])
const loading = ref(false)

const loadSelections = async () => {
  loading.value = true
  try {
    const res = await request.get('/teacher/selections', {
      params: { status: 'cancelled' }
    })
    selections.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { cancelled: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { cancelled: '已取消' }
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
