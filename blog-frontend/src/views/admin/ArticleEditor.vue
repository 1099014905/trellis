<template>
  <div class="article-editor">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="Title" prop="title">
        <el-input v-model="form.title" placeholder="Article title" />
      </el-form-item>
      <el-form-item label="Category" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="Select category" clearable>
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Tags">
        <el-select v-model="form.tagIds" multiple placeholder="Select tags" clearable>
          <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="Summary">
        <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="Brief summary" />
      </el-form-item>
      <el-form-item label="Status" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio value="DRAFT">Draft</el-radio>
          <el-radio value="PUBLISHED">Published</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="Content" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="20"
          placeholder="Write your article in Markdown..."
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">{{ isEdit ? 'Update' : 'Save' }}</el-button>
        <el-button @click="$router.push('/admin/articles')">Cancel</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticleById, createArticle, updateArticle } from '../../api/articles'
import { getCategoryList } from '../../api/categories'
import { getTagList } from '../../api/tags'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const saving = ref(false)
const categories = ref([])
const tags = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  content: '',
  summary: '',
  categoryId: null,
  tagIds: [],
  status: 'DRAFT'
})

const rules = {
  title: [{ required: true, message: 'Title is required', trigger: 'blur' }],
  content: [{ required: true, message: 'Content is required', trigger: 'blur' }],
  status: [{ required: true, message: 'Please select status', trigger: 'change' }]
}

onMounted(async () => {
  try {
    const [catRes, tagRes] = await Promise.all([
      getCategoryList(),
      getTagList()
    ])
    categories.value = catRes.data || []
    tags.value = tagRes.data || []
  } catch (e) {}

  if (route.params.id) {
    try {
      const res = await getArticleById(route.params.id)
      const data = res.data
      form.title = data.title
      form.content = data.content
      form.summary = data.summary || ''
      form.categoryId = data.categoryId
      form.tagIds = (data.tags || []).map(t => t.id)
      form.status = data.status || 'DRAFT'
    } catch (e) {}
  }
})

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (isEdit.value) {
      await updateArticle(route.params.id, { ...form })
      ElMessage.success('Article updated')
    } else {
      await createArticle({ ...form })
      ElMessage.success('Article created')
    }
    router.push('/admin/articles')
  } catch (e) {} finally {
    saving.value = false
  }
}
</script>

<style scoped>
.article-editor {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
}
</style>
