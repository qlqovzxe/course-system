import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import CourseList from '../views/student/CourseList.vue'
import MySelections from '../views/student/MySelections.vue'
import MyGrades from '../views/student/MyGrades.vue'
import MyEvaluations from '../views/student/MyEvaluations.vue'
import TeacherSelections from '../views/teacher/Selections.vue'
import TeacherGrades from '../views/teacher/Grades.vue'
import AdminStudents from '../views/admin/Students.vue'
import AdminTeachers from '../views/admin/Teachers.vue'
import AdminCourses from '../views/admin/Courses.vue'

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
      {
        path: 'courses',
        name: 'CourseList',
        component: CourseList,
        meta: { role: 'student' }
      },
      {
        path: 'my-selections',
        name: 'MySelections',
        component: MySelections,
        meta: { role: 'student' }
      },
      {
        path: 'my-grades',
        name: 'MyGrades',
        component: MyGrades,
        meta: { role: 'student' }
      },
      {
        path: 'my-evaluations',
        name: 'MyEvaluations',
        component: MyEvaluations,
        meta: { role: 'student' }
      },
      {
        path: 'teacher/selections',
        name: 'TeacherSelections',
        component: TeacherSelections,
        meta: { role: 'teacher' }
      },
      {
        path: 'teacher/grades',
        name: 'TeacherGrades',
        component: TeacherGrades,
        meta: { role: 'teacher' }
      },
      {
        path: 'admin/students',
        name: 'AdminStudents',
        component: AdminStudents,
        meta: { role: 'admin' }
      },
      {
        path: 'admin/teachers',
        name: 'AdminTeachers',
        component: AdminTeachers,
        meta: { role: 'admin' }
      },
      {
        path: 'admin/courses',
        name: 'AdminCourses',
        component: AdminCourses,
        meta: { role: 'admin' }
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
