<template>
  <div class="page-card">
    <h3 class="page-title">课程评价</h3>
    
    <el-button type="primary" style="margin-bottom: 20px" @click="showDialog = true">
      新建评价
    </el-button>
    
    <el-table :data="evaluations" stripe>
      <el-table-column prop="course.name" label="课程名称" />
      <el-table-column label="课程评分" width="150">
        <template #default="{ row }">
          <el-rate v-model="row.courseRating" disabled />
        </template>
      </el-table-column>
      <el-table-column label="教师评分" width="150">
        <template #default="{ row }">
          <el-rate v-model="row.teacherRating" disabled />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" />
      <el-table-column prop="createTime" label="评价时间" width="180">
        <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteEvaluation(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" title="新建评价" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" placeholder="选择课程" style="width: 100%">
            <el-option 
              v-for="course in availableCourses" 
              :key="course.id" 
              :label="course.name" 
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程评分">
          <el-rate v-model="form.courseRating" />
        </el-form-item>
        <el-form-item label="教师评分">
          <el-rate v-model="form.teacherRating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const evaluations = ref([])
const availableCourses = ref([])
const showDialog = ref(false)

const form = reactive({
  courseId: null,
  courseRating: 5,
  teacherRating: 5,
  content: ''
})

const loadEvaluations = async () => {
  try {
    const res = await request.get('/student/evaluations')
    evaluations.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const loadAvailableCourses = async () => {
  try {
    const res = await request.get('/student/selections')
    availableCourses.value = res.data
      .filter(s => s.status === 'approved')
      .map(s => s.course)
  } catch (error) {
    console.error(error)
  }
}

const submitEvaluation = async () => {
  if (!form.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  
  try {
    await request.post('/student/evaluations', form)
    ElMessage.success('评价成功')
    showDialog.value = false
    form.courseId = null
    form.courseRating = 5
    form.teacherRating = 5
    form.content = ''
    loadEvaluations()
  } catch (error) {
    console.error(error)
  }
}

const deleteEvaluation = async (evaluation) => {
  try {
    await ElMessageBox.confirm('确定要删除该评价吗？', '提示', { type: 'warning' })
    await request.delete(`/student/evaluations/${evaluation.id}`)
    ElMessage.success('删除成功')
    loadEvaluations()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadEvaluations()
  loadAvailableCourses()
})
</script>
