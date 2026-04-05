<template>
  <div class="page-card">
    <h3 class="page-title">课程信息管理</h3>
    
    <div class="search-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索课程名称或编号" 
        style="width: 250px"
        clearable
        @keyup.enter="loadCourses"
      />
      <el-select v-model="categoryId" placeholder="选择分类" clearable style="width: 150px" @change="loadCourses">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      <el-button type="primary" @click="loadCourses">搜索</el-button>
    </div>
    
    <el-table :data="courses" stripe v-loading="loading">
      <el-table-column prop="courseNo" label="课程编号" width="120" />
      <el-table-column prop="name" label="课程名称" min-width="150" />
      <el-table-column label="授课教师" width="100">
        <template #default="{ row }">{{ row.teacher?.name || '待定' }}</template>
      </el-table-column>
      <el-table-column prop="credit" label="学分" width="60" />
      <el-table-column prop="courseType" label="类型" width="70" />
      <el-table-column label="教室" width="100">
        <template #default="{ row }">{{ row.classroom?.name || '待定' }}</template>
      </el-table-column>
      <el-table-column label="容量" width="100">
        <template #default="{ row }">{{ row.currentStudents }}/{{ row.maxStudents }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="viewDetail(row)">详情</el-button>
          <el-button 
            type="success" 
            size="small"
            :disabled="row.currentStudents >= row.maxStudents"
            @click="selectCourse(row)"
          >选课</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadCourses"
      />
    </div>
    
    <el-dialog v-model="showDetail" title="课程详情" width="600px">
      <el-descriptions :column="2" border v-if="currentCourse">
        <el-descriptions-item label="课程编号">{{ currentCourse.courseNo }}</el-descriptions-item>
        <el-descriptions-item label="课程名称">{{ currentCourse.name }}</el-descriptions-item>
        <el-descriptions-item label="授课教师">{{ currentCourse.teacher?.name || '待定' }}</el-descriptions-item>
        <el-descriptions-item label="学分">{{ currentCourse.credit }}</el-descriptions-item>
        <el-descriptions-item label="课程类型">{{ currentCourse.courseType }}</el-descriptions-item>
        <el-descriptions-item label="课程分类">{{ currentCourse.category?.name || '未分类' }}</el-descriptions-item>
        <el-descriptions-item label="教室">{{ currentCourse.classroom?.name || '待定' }}</el-descriptions-item>
        <el-descriptions-item label="选课容量">{{ currentCourse.currentStudents }}/{{ currentCourse.maxStudents }}</el-descriptions-item>
        <el-descriptions-item label="课程介绍" :span="2">{{ currentCourse.description || '暂无介绍' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const courses = ref([])
const categories = ref([])
const keyword = ref('')
const categoryId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDetail = ref(false)
const currentCourse = ref(null)

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await request.get('/courses', {
      params: {
        keyword: keyword.value,
        categoryId: categoryId.value,
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    courses.value = res.data.courses
    total.value = res.data.totalElements
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await request.get('/categories')
    categories.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const viewDetail = (course) => {
  currentCourse.value = course
  showDetail.value = true
}

const selectCourse = async (course) => {
  try {
    await ElMessageBox.confirm(`确定要选择课程"${course.name}"吗？`, '选课确认')
    await request.post(`/student/select/${course.id}`)
    ElMessage.success('选课成功')
    loadCourses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadCourses()
  loadCategories()
})
</script>
