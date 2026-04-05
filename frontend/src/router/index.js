import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      
      // ==================== 学生端路由 ====================
      {
        path: 'student/courses',
        name: 'StudentCourses',
        component: () => import('../views/student/Courses.vue'),
        meta: { role: 'student', title: '课程信息管理' }
      },
      {
        path: 'student/selection',
        name: 'StudentSelection',
        component: () => import('../views/student/Selection.vue'),
        meta: { role: 'student', title: '选课信息管理' }
      },
      {
        path: 'student/schedule',
        name: 'StudentSchedule',
        component: () => import('../views/student/Schedule.vue'),
        meta: { role: 'student', title: '课表信息管理' }
      },
      {
        path: 'student/cancel',
        name: 'StudentCancel',
        component: () => import('../views/student/Cancel.vue'),
        meta: { role: 'student', title: '取消选课管理' }
      },
      {
        path: 'student/grades',
        name: 'StudentGrades',
        component: () => import('../views/student/Grades.vue'),
        meta: { role: 'student', title: '学生成绩管理' }
      },
      {
        path: 'student/classrooms',
        name: 'StudentClassrooms',
        component: () => import('../views/student/Classrooms.vue'),
        meta: { role: 'student', title: '教室信息管理' }
      },
      {
        path: 'student/profile',
        name: 'StudentProfile',
        component: () => import('../views/student/Profile.vue'),
        meta: { role: 'student', title: '学生信息管理' }
      },
      {
        path: 'student/evaluation',
        name: 'StudentEvaluation',
        component: () => import('../views/student/Evaluation.vue'),
        meta: { role: 'student', title: '课程评价管理' }
      },
      
      // ==================== 教师端路由 ====================
      {
        path: 'teacher/courses',
        name: 'TeacherCourses',
        component: () => import('../views/teacher/Courses.vue'),
        meta: { role: 'teacher', title: '课程信息管理' }
      },
      {
        path: 'teacher/selection',
        name: 'TeacherSelection',
        component: () => import('../views/teacher/Selection.vue'),
        meta: { role: 'teacher', title: '选课信息管理' }
      },
      {
        path: 'teacher/schedule',
        name: 'TeacherSchedule',
        component: () => import('../views/teacher/Schedule.vue'),
        meta: { role: 'teacher', title: '课表信息管理' }
      },
      {
        path: 'teacher/cancel',
        name: 'TeacherCancel',
        component: () => import('../views/teacher/Cancel.vue'),
        meta: { role: 'teacher', title: '取消选课管理' }
      },
      {
        path: 'teacher/grades',
        name: 'TeacherGrades',
        component: () => import('../views/teacher/Grades.vue'),
        meta: { role: 'teacher', title: '学生成绩管理' }
      },
      {
        path: 'teacher/classrooms',
        name: 'TeacherClassrooms',
        component: () => import('../views/teacher/Classrooms.vue'),
        meta: { role: 'teacher', title: '教室信息管理' }
      },
      {
        path: 'teacher/profile',
        name: 'TeacherProfile',
        component: () => import('../views/teacher/Profile.vue'),
        meta: { role: 'teacher', title: '教师信息管理' }
      },
      
      // ==================== 管理员端路由 ====================
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/Users.vue'),
        meta: { role: 'admin', title: '系统用户管理' }
      },
      {
        path: 'admin/categories',
        name: 'AdminCategories',
        component: () => import('../views/admin/Categories.vue'),
        meta: { role: 'admin', title: '课程分类管理' }
      },
      {
        path: 'admin/courses',
        name: 'AdminCourses',
        component: () => import('../views/admin/Courses.vue'),
        meta: { role: 'admin', title: '课程信息管理' }
      },
      {
        path: 'admin/selection',
        name: 'AdminSelection',
        component: () => import('../views/admin/Selection.vue'),
        meta: { role: 'admin', title: '选课信息管理' }
      },
      {
        path: 'admin/schedule',
        name: 'AdminSchedule',
        component: () => import('../views/admin/Schedule.vue'),
        meta: { role: 'admin', title: '课表信息管理' }
      },
      {
        path: 'admin/cancel',
        name: 'AdminCancel',
        component: () => import('../views/admin/Cancel.vue'),
        meta: { role: 'admin', title: '取消选课管理' }
      },
      {
        path: 'admin/grades',
        name: 'AdminGrades',
        component: () => import('../views/admin/Grades.vue'),
        meta: { role: 'admin', title: '学生成绩管理' }
      },
      {
        path: 'admin/classrooms',
        name: 'AdminClassrooms',
        component: () => import('../views/admin/Classrooms.vue'),
        meta: { role: 'admin', title: '教室信息管理' }
      },
      {
        path: 'admin/students',
        name: 'AdminStudents',
        component: () => import('../views/admin/Students.vue'),
        meta: { role: 'admin', title: '学生信息管理' }
      },
      {
        path: 'admin/teachers',
        name: 'AdminTeachers',
        component: () => import('../views/admin/Teachers.vue'),
        meta: { role: 'admin', title: '教师信息管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const isLoggedIn = localStorage.getItem('isLoggedIn')
  
  if (to.path === '/login') {
    next()
    return
  }
  
  if (!isLoggedIn) {
    next('/login')
    return
  }
  
  next()
})

export default router
