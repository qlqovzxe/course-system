<template>
  <div class="page-card">
    <h3 class="page-title">课表信息管理</h3>
    
    <div class="search-bar">
      <el-select v-model="selectedClass" placeholder="选择班级" clearable style="width: 200px" @change="loadSchedule">
        <el-option v-for="c in classes" :key="c" :label="c" :value="c" />
      </el-select>
    </div>
    
    <el-table :data="scheduleData" stripe border>
      <el-table-column prop="time" label="时间" width="120" fixed />
      <el-table-column label="周一">
        <template #default="{ row }">
          <div v-if="row.monday" class="schedule-item">
            <div class="course-name">{{ row.monday.name }}</div>
            <div class="course-info">{{ row.monday.teacherName }}</div>
            <div class="course-info">{{ row.monday.classroom }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="周二">
        <template #default="{ row }">
          <div v-if="row.tuesday" class="schedule-item">
            <div class="course-name">{{ row.tuesday.name }}</div>
            <div class="course-info">{{ row.tuesday.teacherName }}</div>
            <div class="course-info">{{ row.tuesday.classroom }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="周三">
        <template #default="{ row }">
          <div v-if="row.wednesday" class="schedule-item">
            <div class="course-name">{{ row.wednesday.name }}</div>
            <div class="course-info">{{ row.wednesday.teacherName }}</div>
            <div class="course-info">{{ row.wednesday.classroom }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="周四">
        <template #default="{ row }">
          <div v-if="row.thursday" class="schedule-item">
            <div class="course-name">{{ row.thursday.name }}</div>
            <div class="course-info">{{ row.thursday.teacherName }}</div>
            <div class="course-info">{{ row.thursday.classroom }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="周五">
        <template #default="{ row }">
          <div v-if="row.friday" class="schedule-item">
            <div class="course-name">{{ row.friday.name }}</div>
            <div class="course-info">{{ row.friday.teacherName }}</div>
            <div class="course-info">{{ row.friday.classroom }}</div>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'

const courses = ref([])
const classes = ref([])
const selectedClass = ref('')

const timeSlots = [
  { label: '第1-2节', value: '1-2' },
  { label: '第3-4节', value: '3-4' },
  { label: '第5-6节', value: '5-6' },
  { label: '第7-8节', value: '7-8' },
  { label: '第9-10节', value: '9-10' }
]

const scheduleData = computed(() => {
  const schedule = timeSlots.map(slot => ({
    time: slot.label,
    monday: null,
    tuesday: null,
    wednesday: null,
    thursday: null,
    friday: null
  }))
  
  courses.value.forEach(course => {
    const timeSlot = course.timeSlot
    const weekDay = course.weekDay
    
    if (timeSlot && weekDay) {
      const slotIndex = timeSlots.findIndex(t => t.value === timeSlot)
      if (slotIndex >= 0) {
        const dayKey = ['monday', 'tuesday', 'wednesday', 'thursday', 'friday'][weekDay - 1]
        schedule[slotIndex][dayKey] = {
          name: course.name,
          teacherName: course.teacher?.name || '待定',
          classroom: course.classroom?.name || '待定'
        }
      }
    }
  })
  
  return schedule
})

const loadCourses = async () => {
  try {
    const res = await request.get('/courses')
    courses.value = res.data?.courses || []
    
    const classSet = new Set()
    courses.value.forEach(c => {
      if (c.className) classSet.add(c.className)
    })
    classes.value = Array.from(classSet)
  } catch (error) {
    console.error(error)
  }
}

const loadSchedule = () => {
}

onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.schedule-item {
  padding: 5px;
  background: #fdf6ec;
  border-radius: 4px;
}
.schedule-item .course-name {
  font-weight: 600;
  color: #303133;
}
.schedule-item .course-info {
  font-size: 12px;
  color: #909399;
}
</style>
