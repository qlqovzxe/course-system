<template>
  <div class="layout-container">
    <div class="sidebar">
      <div class="sidebar-logo">选课系统</div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <!-- 学生端菜单 -->
        <template v-if="userInfo.role === 'student'">
          <el-sub-menu index="student-courses">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>课程信息管理</span>
            </template>
            <el-menu-item index="/student/courses">课程浏览</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="student-selection">
            <template #title>
              <el-icon><List /></el-icon>
              <span>选课信息管理</span>
            </template>
            <el-menu-item index="/student/selection">选课申请</el-menu-item>
            <el-menu-item index="/student/schedule">课表信息</el-menu-item>
            <el-menu-item index="/student/cancel">取消选课</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/student/grades">
            <el-icon><Document /></el-icon>
            <span>学生成绩管理</span>
          </el-menu-item>
          
          <el-menu-item index="/student/classrooms">
            <el-icon><Location /></el-icon>
            <span>教室信息管理</span>
          </el-menu-item>
          
          <el-menu-item index="/student/evaluation">
            <el-icon><Star /></el-icon>
            <span>课程评价管理</span>
          </el-menu-item>
          
          <el-menu-item index="/student/profile">
            <el-icon><User /></el-icon>
            <span>学生信息管理</span>
          </el-menu-item>
        </template>
        
        <!-- 教师端菜单 -->
        <template v-if="userInfo.role === 'teacher'">
          <el-sub-menu index="teacher-courses">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>课程信息管理</span>
            </template>
            <el-menu-item index="/teacher/courses">我的课程</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="teacher-selection">
            <template #title>
              <el-icon><List /></el-icon>
              <span>选课信息管理</span>
            </template>
            <el-menu-item index="/teacher/selection">选课审批</el-menu-item>
            <el-menu-item index="/teacher/schedule">课表信息</el-menu-item>
            <el-menu-item index="/teacher/cancel">取消选课</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/teacher/grades">
            <el-icon><Document /></el-icon>
            <span>学生成绩管理</span>
          </el-menu-item>
          
          <el-menu-item index="/teacher/classrooms">
            <el-icon><Location /></el-icon>
            <span>教室信息管理</span>
          </el-menu-item>
          
          <el-menu-item index="/teacher/profile">
            <el-icon><User /></el-icon>
            <span>教师信息管理</span>
          </el-menu-item>
        </template>
        
        <!-- 管理员端菜单 -->
        <template v-if="userInfo.role === 'admin'">
          <el-menu-item index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>系统用户管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/categories">
            <el-icon><Menu /></el-icon>
            <span>课程分类管理</span>
          </el-menu-item>
          
          <el-sub-menu index="admin-courses">
            <template #title>
              <el-icon><Reading /></el-icon>
              <span>课程信息管理</span>
            </template>
            <el-menu-item index="/admin/courses">课程列表</el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="admin-selection">
            <template #title>
              <el-icon><List /></el-icon>
              <span>选课信息管理</span>
            </template>
            <el-menu-item index="/admin/selection">选课管理</el-menu-item>
            <el-menu-item index="/admin/schedule">课表信息</el-menu-item>
            <el-menu-item index="/admin/cancel">取消选课</el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/admin/grades">
            <el-icon><Document /></el-icon>
            <span>学生成绩管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/classrooms">
            <el-icon><Location /></el-icon>
            <span>教室信息管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/students">
            <el-icon><User /></el-icon>
            <span>学生信息管理</span>
          </el-menu-item>
          
          <el-menu-item index="/admin/teachers">
            <el-icon><Avatar /></el-icon>
            <span>教师信息管理</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>
    
    <div class="main-container">
      <div class="header">
        <div class="page-title-header">{{ pageTitle }}</div>
        <div class="user-info">
          <div class="user-avatar">{{ userInfo.realName?.charAt(0) }}</div>
          <span>{{ userInfo.realName }}</span>
          <el-tag size="small" :type="getRoleType()">{{ getRoleName() }}</el-tag>
          <el-button type="text" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </div>
      
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()

const userInfo = ref({
  id: null,
  username: '',
  realName: '',
  role: ''
})

const activeMenu = computed(() => route.path)

const pageTitle = computed(() => route.meta?.title || '首页')

const getUserInfo = async () => {
  try {
    const res = await request.get('/auth/user-info')
    userInfo.value = res.data
    localStorage.setItem('userInfo', JSON.stringify(res.data))
  } catch (error) {
    console.error(error)
  }
}

const getRoleName = () => {
  const roles = { student: '学生', teacher: '教师', admin: '管理员' }
  return roles[userInfo.value.role] || '用户'
}

const getRoleType = () => {
  const types = { student: 'success', teacher: 'warning', admin: 'danger' }
  return types[userInfo.value.role] || 'info'
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    })
    await request.post('/auth/logout')
    localStorage.removeItem('isLoggedIn')
    localStorage.removeItem('userInfo')
    ElMessage.success('退出成功')
    router.push('/login')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  getUserInfo()
})
</script>

<style scoped>
.page-title-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
