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
        
        <template v-if="userInfo.role === 'student'">
          <el-menu-item index="/courses">
            <el-icon><Reading /></el-icon>
            <span>课程浏览</span>
          </el-menu-item>
          <el-menu-item index="/my-selections">
            <el-icon><List /></el-icon>
            <span>我的选课</span>
          </el-menu-item>
          <el-menu-item index="/my-grades">
            <el-icon><Document /></el-icon>
            <span>成绩查询</span>
          </el-menu-item>
          <el-menu-item index="/my-evaluations">
            <el-icon><Star /></el-icon>
            <span>课程评价</span>
          </el-menu-item>
        </template>
        
        <template v-if="userInfo.role === 'teacher'">
          <el-menu-item index="/teacher/selections">
            <el-icon><List /></el-icon>
            <span>选课审批</span>
          </el-menu-item>
          <el-menu-item index="/teacher/grades">
            <el-icon><Document /></el-icon>
            <span>成绩录入</span>
          </el-menu-item>
        </template>
        
        <template v-if="userInfo.role === 'admin'">
          <el-menu-item index="/admin/students">
            <el-icon><User /></el-icon>
            <span>学生管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/teachers">
            <el-icon><UserFilled /></el-icon>
            <span>教师管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/courses">
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>
    
    <div class="main-container">
      <div class="header">
        <div></div>
        <div class="user-info">
          <div class="user-avatar">{{ userInfo.realName?.charAt(0) }}</div>
          <span>{{ userInfo.realName }}</span>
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

const getUserInfo = async () => {
  try {
    const res = await request.get('/auth/user-info')
    userInfo.value = res.data
    localStorage.setItem('userInfo', JSON.stringify(res.data))
  } catch (error) {
    console.error(error)
  }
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
