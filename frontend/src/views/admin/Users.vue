<template>
  <div class="page-card">
    <h3 class="page-title">系统用户管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索用户名或姓名" style="width: 250px" @keyup.enter="loadUsers" />
      <el-select v-model="filterRole" placeholder="选择角色" clearable style="width: 120px" @change="loadUsers">
        <el-option label="学生" value="student" />
        <el-option label="教师" value="teacher" />
        <el-option label="管理员" value="admin" />
      </el-select>
      <el-button type="primary" @click="loadUsers">搜索</el-button>
      <el-button type="success" @click="showAddDialog">添加用户</el-button>
    </div>
    
    <el-table :data="users" stripe v-loading="loading">
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="getRoleType(row.role)">{{ getRoleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="150" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editUser(row)">编辑</el-button>
          <el-button type="warning" size="small" @click="resetPassword(row)">重置密码</el-button>
          <el-button type="danger" size="small" @click="deleteUser(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑用户' : '添加用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="学生" value="student" />
            <el-option label="教师" value="teacher" />
            <el-option label="管理员" value="admin" />
          </el-select>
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
        <el-button type="primary" @click="saveUser" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const users = ref([])
const keyword = ref('')
const filterRole = ref('')
const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)

const form = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  role: 'student',
  phone: '',
  email: ''
})

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/users', {
      params: {
        keyword: keyword.value,
        role: filterRole.value
      }
    })
    users.value = res.data || []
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
    username: '',
    password: '',
    realName: '',
    role: 'student',
    phone: '',
    email: ''
  })
  showDialog.value = true
}

const editUser = (user) => {
  isEdit.value = true
  Object.assign(form, {
    id: user.id,
    username: user.username,
    realName: user.realName,
    role: user.role,
    phone: user.phone,
    email: user.email
  })
  showDialog.value = true
}

const saveUser = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/users/${form.id}`, form)
    } else {
      await request.post('/admin/users', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadUsers()
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const resetPassword = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要重置用户"${user.realName}"的密码吗？`, '提示', { type: 'warning' })
    await request.post(`/admin/users/${user.id}/reset-password`)
    ElMessage.success('密码已重置为123456')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户"${user.realName}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/users/${user.id}`)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const getRoleType = (role) => {
  const types = { student: 'success', teacher: 'warning', admin: 'danger' }
  return types[role] || 'info'
}

const getRoleName = (role) => {
  const names = { student: '学生', teacher: '教师', admin: '管理员' }
  return names[role] || role
}

onMounted(() => {
  loadUsers()
})
</script>
