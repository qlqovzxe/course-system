<template>
  <div class="page-card">
    <h3 class="page-title">教师信息管理</h3>
    
    <el-form :model="form" label-width="100px" style="max-width: 500px;">
      <el-form-item label="工号">
        <el-input v-model="form.teacherNo" disabled />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.realName" disabled />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="form.gender">
          <el-radio value="男">男</el-radio>
          <el-radio value="女">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="职称">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="部门">
        <el-input v-model="form.department" />
      </el-form-item>
      <el-form-item label="电话">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const form = reactive({
  teacherNo: '',
  realName: '',
  gender: '男',
  title: '',
  department: '',
  phone: '',
  email: ''
})

const saving = ref(false)

const loadProfile = async () => {
  try {
    const res = await request.get('/auth/user-info')
    Object.assign(form, res.data)
  } catch (error) {
    console.error(error)
  }
}

const saveProfile = async () => {
  saving.value = true
  try {
    await request.put('/teacher/profile', form)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>
