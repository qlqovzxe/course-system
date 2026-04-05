<template>
  <div class="page-card">
    <h3 class="page-title">取消选课管理</h3>
    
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
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button 
            v-if="row.status === 'pending' || row.status === 'approved'"
            type="danger" 
            size="small"
            @click="cancelSelection(row)"
          >取消选课</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div style="margin-top: 20px;">
      <el-alert title="提示：只能取消待审批或已通过的选课记录" type="info" :closable="false" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const selections = ref([])
const loading = ref(false)

const loadSelections = async () => {
  loading.value = true
  try {
    const res = await request.get('/student/selections')
    selections.value = (res.data || []).filter(s => s.status === 'pending' || s.status === 'approved')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const cancelSelection = async (selection) => {
  try {
    await ElMessageBox.confirm(`确定要取消课程"${selection.course?.name}"吗？`, '取消选课', {
      type: 'warning'
    })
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
