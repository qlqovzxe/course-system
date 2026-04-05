<template>
  <div class="page-card">
    <h3 class="page-title">学生成绩管理</h3>
    
    <div class="search-bar">
      <el-select v-model="selectedCourse" placeholder="选择课程" clearable style="width: 200px" @change="loadStudents">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
    </div>
    
    <el-table :data="students" stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="name" label="学生姓名" width="100" />
      <el-table-column prop="className" label="班级" width="120" />
      <el-table-column label="成绩" width="150">
        <template #default="{ row }">
          <el-input-number 
            v-model="row.score" 
            :min="0" 
            :max="100" 
            :precision="1"
            size="small"
          />
        </template>
      </el-table-column>
      <el-table-column label="绩点" width="80">
        <template #default="{ row }">{{ calculateGpa(row.score) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="saveGrade(row)">保存</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const courses = ref([])
const students = ref([])
const selectedCourse = ref(null)
const loading = ref(false)

const loadCourses = async () => {
  try {
    const res = await request.get('/teacher/courses')
    courses.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadStudents = async () => {
  if (!selectedCourse.value) {
    students.value = []
    return
  }
  
  loading.value = true
  try {
    const res = await request.get('/teacher/grades', {
      params: { courseId: selectedCourse.value }
    })
    students.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const calculateGpa = (score) => {
  if (!score) return '-'
  if (score >= 90) return '4.0'
  if (score >= 85) return '3.7'
  if (score >= 80) return '3.3'
  if (score >= 75) return '3.0'
  if (score >= 70) return '2.7'
  if (score >= 65) return '2.3'
  if (score >= 60) return '2.0'
  return '0'
}

const saveGrade = async (student) => {
  if (student.score === null || student.score === undefined) {
    ElMessage.warning('请输入成绩')
    return
  }
  
  try {
    await request.post('/teacher/grades', {
      studentId: student.id,
      courseId: selectedCourse.value,
      score: student.score
    })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadCourses()
})
</script>
