<template>
  <div class="page-card">
    <h3 class="page-title">成绩查询</h3>
    
    <el-table :data="grades" stripe>
      <el-table-column prop="course.courseNo" label="课程编号" width="120" />
      <el-table-column prop="course.name" label="课程名称" />
      <el-table-column prop="course.credit" label="学分" width="80" />
      <el-table-column prop="score" label="成绩" width="100" />
      <el-table-column prop="gpa" label="绩点" width="100" />
    </el-table>
    
    <div v-if="grades.length > 0" style="margin-top: 20px; text-align: right;">
      <el-statistic title="平均绩点" :value="avgGpa" :precision="2" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'

const grades = ref([])

const avgGpa = computed(() => {
  if (grades.value.length === 0) return 0
  const sum = grades.value.reduce((acc, g) => acc + (g.gpa || 0), 0)
  return sum / grades.value.length
})

const loadGrades = async () => {
  try {
    const res = await request.get('/student/grades')
    grades.value = res.data
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadGrades()
})
</script>
