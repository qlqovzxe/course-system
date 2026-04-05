<template>
  <div class="page-card">
    <h3 class="page-title">教室信息管理</h3>
    
    <div class="search-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索教室名称" 
        style="width: 250px"
        clearable
        @keyup.enter="loadClassrooms"
      />
      <el-button type="primary" @click="loadClassrooms">搜索</el-button>
    </div>
    
    <el-table :data="classrooms" stripe v-loading="loading">
      <el-table-column prop="roomNo" label="教室编号" width="120" />
      <el-table-column prop="building" label="所在楼栋" width="120" />
      <el-table-column prop="capacity" label="容量" width="80" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.type || '普通教室' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="equipment" label="设备" min-width="150">
        <template #default="{ row }">{{ row.equipment || '暂无设备信息' }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '可用' : '不可用' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadClassrooms"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../utils/request'

const classrooms = ref([])
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const loadClassrooms = async () => {
  loading.value = true
  try {
    const res = await request.get('/classrooms')
    let data = res.data || []
    if (keyword.value) {
      data = data.filter(c => c.name?.includes(keyword.value) || c.roomNo?.includes(keyword.value))
    }
    total.value = data.length
    classrooms.value = data.slice((currentPage.value - 1) * pageSize.value, currentPage.value * pageSize.value)
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadClassrooms()
})
</script>
