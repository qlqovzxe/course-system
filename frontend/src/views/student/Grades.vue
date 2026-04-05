<template>
  <div class="page-card">
    <h3 class="page-title">学生成绩管理</h3>
    
    <el-table :data="grades" stripe v-loading="loading">
      <el-table-column prop="course.courseNo" label="课程编号" width="120" />
      <el-table-column prop="course.name" label="课程名称" min-width="150" />
      <el-table-column prop="course.credit" label="学分" width="60" />
      <el-table-column label="成绩" width="100">
        <template #default="{ row }">
          <el-tag :type="getScoreType(row.score)">{{ row.score || '未录入' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="gpa" label="绩点" width="80">
        <template #default="{ row }">{{ row.gpa || '-' }}</template>
      </el-table-column>
      <el-table-column label="等级" width="80">
        <template #default="{ row }">{{ getGradeLevel(row.score) }}</template>
      </el-table-column>
    </el-table>
    
    <div style="margin-top: 20px; display: flex; gap: 40px;">
      <el-statistic title="已修课程数" :value="grades.length" />
      <el-statistic title="平均绩点" :value="avgGpa" :precision="2" />
      <el-statistic title="总学分" :value="totalCredits" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'

const grades = ref([])
const loading = ref(false)

const avgGpa = computed(() => {
  if (grades.value.length === 0) return 0
  const validGrades = grades.value.filter(g => g.gpa)
  if (validGrades.length === 0) return 0
  return validGrades.reduce((sum, g) => sum + parseFloat(g.gpa), 0) / validGrades.length
})

const totalCredits = computed(() => {
  return grades.value.reduce((sum, g) => sum + (g.course?.credit || 0), 0)
})

const loadGrades = async () => {
  loading.value = true
  try {
    const res = await request.get('/student/grades')
    grades.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getScoreType = (score) => {
  if (!score) return 'info'
  if (score >= 90) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const getGradeLevel = (score) => {
  if (!score) return '-'
  if (score >= 90) return '优秀'
  if (score >= 80) return '良好'
  if (score >= 70) return '中等'
  if (score >= 60) return '及格'
  return '不及格'
}

onMounted(() => {
  loadGrades()
})
</script>
