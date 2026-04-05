<template>
  <div class="page-card">
    <h3 class="page-title">学生成绩管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索学号或姓名" style="width: 200px" @keyup.enter="loadGrades" />
      <el-select v-model="selectedCourse" placeholder="选择课程" clearable style="width: 200px" @change="loadGrades">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="loadGrades">搜索</el-button>
    </div>
    
    <el-table :data="grades" stripe v-loading="loading">
      <el-table-column prop="student.studentNo" label="学号" width="120" />
      <el-table-column prop="student.name" label="学生姓名" width="100" />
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
    </el-table>
    
    <div style="margin-top: 20px; display: flex; gap: 40px;">
      <el-statistic title="成绩记录数" :value="grades.length" />
      <el-statistic title="平均绩点" :value="avgGpa" :precision="2" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'

const grades = ref([])
const courses = ref([])
const keyword = ref('')
const selectedCourse = ref(null)
const loading = ref(false)

const avgGpa = computed(() => {
  if (grades.value.length === 0) return 0
  const validGrades = grades.value.filter(g => g.gpa)
  if (validGrades.length === 0) return 0
  return validGrades.reduce((sum, g) => sum + parseFloat(g.gpa), 0) / validGrades.length
})

const loadCourses = async () => {
  try {
    const res = await request.get('/courses')
    courses.value = res.data?.courses || []
  } catch (error) {
    console.error(error)
  }
}

const loadGrades = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/grades', {
      params: {
        keyword: keyword.value,
        courseId: selectedCourse.value
      }
    })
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

onMounted(() => {
  loadCourses()
  loadGrades()
})
</script>
