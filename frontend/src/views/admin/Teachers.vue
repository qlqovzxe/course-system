<template>
  <div class="page-card">
    <h3 class="page-title">教师管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索工号或姓名" style="width: 250px" @keyup.enter="searchTeachers" />
      <el-button type="primary" @click="searchTeachers">搜索</el-button>
      <el-button type="success" @click="showAddDialog">添加教师</el-button>
    </div>
    
    <el-table :data="teachers" stripe>
      <el-table-column prop="teacherNo" label="工号" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="60" />
      <el-table-column prop="title" label="职称" width="100" />
      <el-table-column prop="department" label="部门" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editTeacher(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteTeacher(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadTeachers"
      />
    </div>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑教师' : '添加教师'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="工号">
          <el-input v-model="form.teacherNo" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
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
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTeacher">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const teachers = ref([])
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showDialog = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: null,
  teacherNo: '',
  realName: '',
  gender: '男',
  title: '',
  department: '',
  phone: '',
  email: ''
})

const loadTeachers = async () => {
  try {
    const res = await request.get('/admin/teachers', {
      params: {
        keyword: keyword.value,
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    teachers.value = res.data.teachers
    total.value = res.data.totalElements
  } catch (error) {
    console.error(error)
  }
}

const searchTeachers = () => {
  currentPage.value = 1
  loadTeachers()
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    teacherNo: '',
    realName: '',
    gender: '男',
    title: '',
    department: '',
    phone: '',
    email: ''
  })
  showDialog.value = true
}

const editTeacher = (teacher) => {
  isEdit.value = true
  Object.assign(form, teacher)
  showDialog.value = true
}

const saveTeacher = async () => {
  try {
    if (isEdit.value) {
      await request.put(`/admin/teachers/${form.id}`, form)
    } else {
      await request.post('/admin/teachers', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadTeachers()
  } catch (error) {
    console.error(error)
  }
}

const deleteTeacher = async (teacher) => {
  try {
    await ElMessageBox.confirm('确定要删除该教师吗？', '提示', { type: 'warning' })
    await request.delete(`/admin/teachers/${teacher.id}`)
    ElMessage.success('删除成功')
    loadTeachers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadTeachers()
})
</script>
