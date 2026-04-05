<template>
  <div class="page-card">
    <h3 class="page-title">课程信息管理</h3>
    
    <el-button type="primary" style="margin-bottom: 20px" @click="showAddDialog">添加课程</el-button>
    
    <el-table :data="courses" stripe v-loading="loading">
      <el-table-column prop="courseNo" label="课程编号" width="120" />
      <el-table-column prop="name" label="课程名称" min-width="150" />
      <el-table-column prop="credit" label="学分" width="60" />
      <el-table-column prop="courseType" label="类型" width="70" />
      <el-table-column label="教室" width="100">
        <template #default="{ row }">{{ row.classroom?.name || '待定' }}</template>
      </el-table-column>
      <el-table-column label="选课情况" width="100">
        <template #default="{ row }">{{ row.currentStudents }}/{{ row.maxStudents }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '开课' : '停课' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editCourse(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑课程' : '添加课程'" width="600px">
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
              <el-input-number v-model="form.credit" :min="0.5" :max="10" :precision="1" />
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
            <el-form-item label="教室">
              <el-select v-model="form.classroomId" placeholder="选择教室" style="width: 100%" clearable>
                <el-option v-for="c in classrooms" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大人数">
              <el-input-number v-model="form.maxStudents" :min="1" :max="500" />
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
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const courses = ref([])
const classrooms = ref([])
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
  classroomId: null,
  maxStudents: 50,
  description: ''
})

const loadCourses = async () => {
  loading.value = true
  try {
    const res = await request.get('/teacher/courses')
    courses.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadClassrooms = async () => {
  try {
    const res = await request.get('/classrooms')
    classrooms.value = res.data || []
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
      await request.put(`/teacher/courses/${form.id}`, form)
    } else {
      await request.post('/teacher/courses', form)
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

onMounted(() => {
  loadCourses()
  loadClassrooms()
})
</script>
