<template>
  <div class="page-card">
    <h3 class="page-title">成绩录入</h3>
    
    <el-table :data="selections" stripe>
      <el-table-column prop="student.studentNo" label="学号" width="120" />
      <el-table-column prop="student.name" label="学生姓名" width="120" />
      <el-table-column prop="course.name" label="课程名称" />
      <el-table-column prop="course.credit" label="学分" width="80" />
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

const selections = ref([])

const loadSelections = async () => {
  try {
    const res = await request.get('/teacher/selections', {
      params: { status: 'approved' }
    })
    selections.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const saveGrade = async (selection) => {
  if (selection.score === null || selection.score === undefined) {
    ElMessage.warning('请输入成绩')
    return
  }
  
  try {
    await request.post('/teacher/grades', {
      studentId: selection.student.id,
      courseId: selection.course.id,
      score: selection.score
    })
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadSelections()
})
</script>
