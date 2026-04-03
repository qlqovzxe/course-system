<template>
  <div class="page-card">
    <h3 class="page-title">课程浏览</h3>
    
    <div class="search-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索课程名称" 
        style="width: 300px"
        clearable
        @keyup.enter="searchCourses"
      />
      <el-select v-model="categoryId" placeholder="选择分类" clearable style="width: 200px">
        <el-option 
          v-for="cat in categories" 
          :key="cat.id" 
          :label="cat.name" 
          :value="cat.id"
        />
      </el-select>
      <el-button type="primary" @click="searchCourses">搜索</el-button>
    </div>
    
    <el-table :data="courses" stripe>
      <el-table-column prop="courseNo" label="课程编号" width="120" />
      <el-table-column prop="name" label="课程名称" />
      <el-table-column label="授课教师" width="120">
        <template #default="{ row }">{{ row.teacher?.name || '待定' }}</template>
      </el-table-column>
      <el-table-column prop="credit" label="学分" width="80" />
      <el-table-column prop="courseType" label="类型" width="80" />
      <el-table-column label="选课情况" width="120">
        <template #default="{ row }">
          {{ row.currentStudents }}/{{ row.maxStudents }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button 
            type="primary" 
            size="small"
            :disabled="row.currentStudents >= row.maxStudents"
            @click="selectCourse(row)"
          >
            选课
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadCourses"
      />
    </div>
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

const loadCategories = async () => {
  try {
    const res = await request.get('/categories')
    categories.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const loadCourses = async () => {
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
  }
}

const searchCourses = () => {
  currentPage.value = 1
  loadCourses()
}

const selectCourse = async (course) => {
  try {
    await ElMessageBox.confirm(`确定要选择课程"${course.name}"吗？`, '提示')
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
  loadCategories()
  loadCourses()
})
</script>
