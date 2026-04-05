<template>
  <div class="page-card">
    <h3 class="page-title">课程分类管理</h3>
    
    <el-button type="primary" style="margin-bottom: 20px" @click="showAddDialog">添加分类</el-button>
    
    <el-table :data="categories" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名称" min-width="200" />
      <el-table-column prop="description" label="描述" min-width="200">
        <template #default="{ row }">{{ row.description || '暂无描述' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="editCategory(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="deleteCategory(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="showDialog" :title="isEdit ? '编辑分类' : '添加分类'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const categories = ref([])
const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const saving = ref(false)

const form = reactive({
  id: null,
  name: '',
  description: '',
  sort: 0
})

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await request.get('/categories')
    categories.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', description: '', sort: 0 })
  showDialog.value = true
}

const editCategory = (category) => {
  isEdit.value = true
  Object.assign(form, category)
  showDialog.value = true
}

const saveCategory = async () => {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/admin/categories/${form.id}`, form)
    } else {
      await request.post('/admin/categories', form)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    loadCategories()
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const deleteCategory = async (category) => {
  try {
    await ElMessageBox.confirm(`确定要删除分类"${category.name}"吗？`, '提示', { type: 'warning' })
    await request.delete(`/admin/categories/${category.id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  loadCategories()
})
</script>
