<template>
  <div class="category-manage">
    <div class="toolbar">
      <el-button type="primary" @click="openDialog()">
        <el-icon><Plus /></el-icon> New Category
      </el-button>
    </div>

    <el-table :data="categories" stripe style="width:100%">
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="description" label="Description" />
      <el-table-column prop="articleCount" label="Articles" width="80" />
      <el-table-column label="Actions" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">Edit</el-button>
          <el-popconfirm title="Delete this category?" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">Delete</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="isEditing ? 'Edit Category' : 'New Category'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="Name" prop="name">
          <el-input v-model="form.name" placeholder="Category name" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="Description (optional)" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '../../api/categories'
import { ElMessage } from 'element-plus'

const categories = ref([])
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref(null)

const form = ref({ name: '', description: '' })
const rules = { name: [{ required: true, message: 'Name is required', trigger: 'blur' }] }

onMounted(() => loadCategories())

async function loadCategories() {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {}
}

function openDialog(row) {
  if (row) {
    isEditing.value = true
    editingId.value = row.id
    form.value = { name: row.name, description: row.description || '' }
  } else {
    isEditing.value = false
    editingId.value = null
    form.value = { name: '', description: '' }
  }
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (isEditing.value) {
      await updateCategory(editingId.value, form.value)
      ElMessage.success('Category updated')
    } else {
      await createCategory(form.value)
      ElMessage.success('Category created')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (e) {} finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteCategory(id)
    ElMessage.success('Category deleted')
    loadCategories()
  } catch (e) {}
}
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
