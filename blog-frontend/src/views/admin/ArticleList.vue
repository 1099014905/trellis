<template>
  <div class="article-list">
    <div class="toolbar">
      <el-button type="primary" @click="$router.push('/admin/articles/create')">
        <el-icon><Plus /></el-icon> New Article
      </el-button>
      <div class="filters">
        <el-select v-model="filterStatus" placeholder="Status" clearable @change="loadArticles(1)" style="width:120px">
          <el-option label="Published" value="PUBLISHED" />
          <el-option label="Draft" value="DRAFT" />
        </el-select>
        <el-input v-model="keyword" placeholder="Search..." clearable style="width:200px" @change="loadArticles(1)" />
      </div>
    </div>

    <el-table :data="articles" stripe style="width:100%" v-loading="loading">
      <el-table-column prop="title" label="Title" min-width="200" />
      <el-table-column prop="categoryName" label="Category" width="120" />
      <el-table-column label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'" size="small">
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Created" width="120">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="Actions" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="$router.push(`/admin/articles/${row.id}/edit`)">Edit</el-button>
          <el-popconfirm title="Delete this article?" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button size="small" type="danger">Delete</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="10"
        :current-page="currentPage"
        @current-change="loadArticles"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticleList, deleteArticle } from '../../api/articles'
import { ElMessage } from 'element-plus'

const articles = ref([])
const total = ref(0)
const currentPage = ref(1)
const loading = ref(false)
const filterStatus = ref(null)
const keyword = ref('')

onMounted(() => loadArticles(1))

async function loadArticles(page) {
  currentPage.value = page
  loading.value = true
  try {
    const params = { page, size: 10 }
    if (filterStatus.value) params.status = filterStatus.value
    if (keyword.value) params.keyword = keyword.value
    const res = await getArticleList(params)
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

async function handleDelete(id) {
  try {
    await deleteArticle(id)
    ElMessage.success('Deleted')
    loadArticles(currentPage.value)
  } catch (e) {}
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.filters {
  display: flex;
  gap: 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
