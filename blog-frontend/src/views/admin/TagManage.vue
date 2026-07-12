<template>
  <div class="tag-manage">
    <div class="toolbar">
      <el-button type="primary" @click="openDialog()">
        <el-icon><Plus /></el-icon> New Tag
      </el-button>
    </div>

    <el-table :data="tags" stripe style="width:100%">
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="articleCount" label="Articles" width="80" />
      <el-table-column label="Actions" width="100">
        <template #default="{ row }">
          <el-popconfirm title="Delete this tag?" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">Delete</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="New Tag" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="Name" prop="name">
          <el-input v-model="form.name" placeholder="Tag name" @keyup.enter="handleSave" />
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
import { getTagList, createTag, deleteTag } from '../../api/tags'
import { ElMessage } from 'element-plus'

const tags = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = ref({ name: '' })
const rules = { name: [{ required: true, message: 'Name is required', trigger: 'blur' }] }

onMounted(() => loadTags())

async function loadTags() {
  try {
    const res = await getTagList()
    tags.value = res.data || []
  } catch (e) {}
}

function openDialog() {
  form.value = { name: '' }
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    await createTag(form.value)
    ElMessage.success('Tag created')
    dialogVisible.value = false
    loadTags()
  } catch (e) {} finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteTag(id)
    ElMessage.success('Tag deleted')
    loadTags()
  } catch (e) {}
}
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
