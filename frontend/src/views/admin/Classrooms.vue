<template>
  <div class="page-card">
    <h3 class="page-title">教室信息管理</h3>
    
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索教室名称" style="width: 250px" @keyup.enter="loadClassrooms" />
      <el-button type="primary" @click="loadClassrooms">搜索</el-button>
      <el-button type="success" @click="showAddDialog">添加教室</el-button>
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
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '可用' : '不可用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editClassroom(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteClassroom(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑教室' : '添加教室'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="教室编号">
          <el-input v-model="form.roomNo" />
        </el-form-item>
        <el-form-item label="所在楼栋">
          <el-input v-model="form.building" />
        </el-form-item>
        <el-form-item label="容量">
          <el-input-number v-model="form.capacity" :min="1" :max="500" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="普通教室" value="普通教室" />
            <el-option label="多媒体教室" value="多媒体教室" />
            <el-option label="实验室" value="实验室" />
            <el-option label="机房" value="机房" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备">
          <el-input v-model="form.equipment" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">可用</el-radio>
            <el-radio :value="0">不可用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveClassroom" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const classrooms = ref([])
const keyword = ref('')
const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)

const form = reactive({
  id: null,
  roomNo: '',
  building: '',
  capacity: 50,
  type: '普通教室',
  equipment: '',
  status: 1
})

const loadClassrooms = async () => {
  loading.value = true
  try {
    const res = await request.get('/classrooms')
    let data = res.data || []
    if (keyword.value) {
      data = data.filter(c => c.roomNo?.includes(keyword.value) || c.building?.includes(keyword.value))
    }
    classrooms.value = data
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
    roomNo: '',
    building: '',
    capacity: 50,
    type: '普通教室',
    equipment: '',
    status: 1
  })
  showDialog.value = true
}

const editClassroom = (classroom) => {
  isEdit.value = true
  Object.assign(form, classroom)
  showDialog.value = true
}

const saveClassroom = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/classrooms/${form.id}`, form)
    } else {
      await request.post('/admin/classrooms', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadClassrooms()
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const deleteClassroom = async (classroom) => {
  try {
    await ElMessageBox.confirm(`确定要删除教室"${classroom.roomNo}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/classrooms/${classroom.id}`)
    ElMessage.success('删除成功')
    loadClassrooms()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadClassrooms()
})
</script>
