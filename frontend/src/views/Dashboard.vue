<template>
  <div>
    <div class="stat-cards">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-icon" :class="stat.color">
          <el-icon :size="28"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <h3>{{ stat.value }}</h3>
          <p>{{ stat.label }}</p>
        </div>
      </div>
    </div>
    
    <div class="page-card" v-if="userInfo.role === 'student'">
      <h3 class="page-title">热门课程</h3>
      <div class="course-grid">
        <div class="course-card" v-for="course in hotCourses" :key="course.id">
          <div class="course-name">{{ course.name }}</div>
          <div class="course-info">
            <span>授课教师：{{ course.teacherName || '待定' }}</span>
            <span>学分：{{ course.credit }}</span>
          </div>
          <div class="course-info">
            <span>已选：{{ course.currentStudents }}/{{ course.maxStudents }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="page-card" v-if="userInfo.role === 'student'">
      <h3 class="page-title">推荐课程</h3>
      <div class="course-grid">
        <div class="course-card" v-for="course in recommendCourses" :key="course.id">
          <div class="course-name">{{ course.name }}</div>
          <div class="course-info">
            <span>授课教师：{{ course.teacherName || '待定' }}</span>
            <span>学分：{{ course.credit }}</span>
          </div>
          <div class="course-info">
            <span>已选：{{ course.currentStudents }}/{{ course.maxStudents }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const userInfo = ref({
  role: ''
})

const stats = ref([])
const hotCourses = ref([])
const recommendCourses = ref([])

const getDashboard = async () => {
  try {
    const res = await request.get('/auth/dashboard')
    const data = res.data
    
    userInfo.value = JSON.parse(localStorage.getItem('userInfo') || '{}')
    
    if (userInfo.value.role === 'student') {
      stats.value = [
        { label: '已选课程', value: data.selectedCount, icon: 'Reading', color: 'blue' },
        { label: '已获学分', value: data.totalCredits, icon: 'Trophy', color: 'green' },
        { label: '平均成绩', value: data.avgScore, icon: 'TrendCharts', color: 'orange' },
        { label: '可选课程', value: data.availableCount, icon: 'Folder', color: 'purple' }
      ]
      hotCourses.value = data.hotCourses || []
      recommendCourses.value = data.recommendCourses || []
    } else if (userInfo.value.role === 'teacher') {
      stats.value = [
        { label: '教授课程', value: data.courseCount, icon: 'Reading', color: 'blue' },
        { label: '学生总数', value: data.totalStudents, icon: 'User', color: 'green' }
      ]
    } else if (userInfo.value.role === 'admin') {
      stats.value = [
        { label: '学生总数', value: data.studentCount, icon: 'User', color: 'blue' },
        { label: '教师总数', value: data.teacherCount, icon: 'UserFilled', color: 'green' },
        { label: '课程总数', value: data.courseCount, icon: 'Reading', color: 'orange' }
      ]
    }
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  getDashboard()
})
</script>
