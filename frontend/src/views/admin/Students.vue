<template>
  <div class="page-card">
    <h3 class="page-title">学生信息管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索学号或姓名" style="width: 250px" @keyup.enter="loadStudents" />
      <el-select v-model="filterClass" placeholder="选择班级" clearable style="width: 150px" @change="loadStudents">
        <el-option v-for="c in classes" :key="c" :label="c" :value="c" />
      </el-select>
      <el-button type="primary" @click="loadStudents">搜索</el-button>
      <el-button type="success" @click="showAddDialog">添加学生</el-button>
    </div>
    
    <el-table :data="students" stripe v-loading="loading">
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="60" />
      <el-table-column prop="className" label="班级" width="120" />
      <el-table-column prop="major" label="专业" min-width="120" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="150" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editStudent(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteStudent(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadStudents"
      />
    </div>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑学生' : '添加学生'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号">
              <el-input v-model="form.studentNo" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名">
              <el-input v-model="form.realName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级">
              <el-input v-model="form.className" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="form.major" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学院">
              <el-input v-model="form.department" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电话">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveStudent" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const students = ref([])
const keyword = ref('')
const filterClass = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)

const form = reactive({
  id: null,
  studentNo: '',
  realName: '',
  gender: '男',
  className: '',
  major: '',
  department: '',
  phone: '',
  email: ''
})

const classes = computed(() => {
  const classSet = new Set()
  students.value.forEach(s => {
    if (s.className) classSet.add(s.className)
  })
  return Array.from(classSet)
})

const loadStudents = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/students', {
      params: {
        keyword: keyword.value,
        className: filterClass.value,
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    students.value = res.data?.students || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    studentNo: '',
    realName: '',
    gender: '男',
    className: '',
    major: '',
    department: '',
    phone: '',
    email: ''
  })
  showDialog.value = true
}

const editStudent = (student) => {
  isEdit.value = true
  Object.assign(form, student)
  showDialog.value = true
}

const saveStudent = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/students/${form.id}`, form)
    } else {
      await request.post('/admin/students', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadStudents()
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const deleteStudent = async (student) => {
  try {
    await ElMessageBox.confirm(`确定要删除学生"${student.realName}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/students/${student.id}`)
    ElMessage.success('删除成功')
    loadStudents()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadStudents()
})
</script>
