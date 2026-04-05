<template>
  <div class="page-card">
    <h3 class="page-title">课程信息管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索课程名称" style="width: 250px" @keyup.enter="loadCourses" />
      <el-select v-model="filterCategory" placeholder="选择分类" clearable style="width: 150px" @change="loadCourses">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="loadCourses">搜索</el-button>
      <el-button type="success" @click="showAddDialog">添加课程</el-button>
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
      <el-table-column label="选课情况" width="100">
        <template #default="{ row }">{{ row.currentStudents }}/{{ row.maxStudents }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editCourse(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteCourse(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑课程' : '添加课程'" width="700px">
      <el-form :model="form" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="课程编号">
              <el-input v-model="form.courseNo" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程名称">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学分">
              <el-input-number v-model="form.credit" :min="0.5" :max="10" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型">
              <el-select v-model="form.courseType" style="width: 100%">
                <el-option label="必修" value="必修" />
                <el-option label="选修" value="选修" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="授课教师">
              <el-select v-model="form.teacherId" placeholder="选择教师" style="width: 100%" clearable>
                <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程分类">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%" clearable>
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="教室">
              <el-select v-model="form.classroomId" placeholder="选择教室" style="width: 100%" clearable>
                <el-option v-for="c in classrooms" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大人数">
              <el-input-number v-model="form.maxStudents" :min="1" :max="500" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="课程介绍">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCourse" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const courses = ref([])
const categories = ref([])
const teachers = ref([])
const classrooms = ref([])
const keyword = ref('')
const filterCategory = ref(null)
const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)

const form = reactive({
  id: null,
  courseNo: '',
  name: '',
  credit: 2,
  courseType: '选修',
  teacherId: null,
  categoryId: null,
  classroomId: null,
  maxStudents: 50,
  description: ''
})

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await request.get('/courses', {
      params: {
        keyword: keyword.value,
        categoryId: filterCategory.value
      }
    })
    courses.value = res.data?.courses || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  try {
    const [catRes, teacherRes, classroomRes] = await Promise.all([
      request.get('/categories'),
      request.get('/teachers'),
      request.get('/classrooms')
    ])
    categories.value = catRes.data || []
    teachers.value = teacherRes.data || []
    classrooms.value = classroomRes.data || []
  } catch (error) {
    console.error(error)
  }
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    courseNo: '',
    name: '',
    credit: 2,
    courseType: '选修',
    teacherId: null,
    categoryId: null,
    classroomId: null,
    maxStudents: 50,
    description: ''
  })
  showDialog.value = true
}

const editCourse = (course) => {
  isEdit.value = true
  Object.assign(form, {
    id: course.id,
    courseNo: course.courseNo,
    name: course.name,
    credit: course.credit,
    courseType: course.courseType,
    teacherId: course.teacher?.id || null,
    categoryId: course.category?.id || null,
    classroomId: course.classroom?.id || null,
    maxStudents: course.maxStudents,
    description: course.description
  })
  showDialog.value = true
}

const saveCourse = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/courses/${form.id}`, form)
    } else {
      await request.post('/admin/courses', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadCourses()
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const deleteCourse = async (course) => {
  try {
    await ElMessageBox.confirm(`确定要删除课程"${course.name}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/courses/${course.id}`)
    ElMessage.success('删除成功')
    loadCourses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadCourses()
  loadOptions()
})
</script>
