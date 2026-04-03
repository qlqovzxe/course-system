<template>
  <div class="page-card">
    <h3 class="page-title">我的选课</h3>
    
    <el-table :data="selections" stripe>
      <el-table-column prop="course.courseNo" label="课程编号" width="120" />
      <el-table-column prop="course.name" label="课程名称" />
      <el-table-column label="授课教师" width="120">
        <template #default="{ row }">{{ row.course?.teacherName || '待定' }}</template>
      </el-table-column>
      <el-table-column prop="course.credit" label="学分" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="selectTime" label="选课时间" width="180">
        <template #default="{ row }">{{ formatDate(row.selectTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button 
            v-if="row.status === 'pending'"
            type="danger" 
            size="small"
            @click="cancelSelection(row)"
          >
            取消
          </el-button>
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

const loadSelections = async () => {
  try {
    const res = await request.get('/student/selections')
    selections.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const cancelSelection = async (selection) => {
  try {
    await ElMessageBox.confirm('确定要取消该选课吗？', '提示', { type: 'warning' })
    await request.delete(`/student/select/${selection.id}`)
    ElMessage.success('取消成功')
    loadSelections()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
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
