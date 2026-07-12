<template>
  <div class="home">
    <div class="filters">
      <el-select v-model="filterCategory" placeholder="All Categories" clearable @change="loadArticles(1)">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      <el-select v-model="filterTag" placeholder="All Tags" clearable @change="loadArticles(1)">
        <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
      </el-select>
      <el-input v-model="keyword" placeholder="Search articles..." clearable style="width:200px" @change="loadArticles(1)" />
    </div>

    <ArticleCard v-for="article in articles" :key="article.id" :article="article" />

    <div v-if="articles.length === 0 && !loading" class="empty">
      No articles yet.
    </div>

    <div class="pagination-wrap" v-if="total > 0">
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
import { getArticleList } from '../../api/articles'
import { getCategoryList } from '../../api/categories'
import { getTagList } from '../../api/tags'
import ArticleCard from '../../components/ArticleCard.vue'

const articles = ref([])
const categories = ref([])
const tags = ref([])
const total = ref(0)
const currentPage = ref(1)
const filterCategory = ref(null)
const filterTag = ref(null)
const keyword = ref('')
const loading = ref(false)

onMounted(() => {
  getCategoryList().then(res => { categories.value = res.data || [] }).catch(() => {})
  getTagList().then(res => { tags.value = res.data || [] }).catch(() => {})
  loadArticles(1)
})

async function loadArticles(page) {
  currentPage.value = page
  loading.value = true
  try {
    const params = { page, size: 10 }
    if (filterCategory.value) params.categoryId = filterCategory.value
    if (filterTag.value) params.tagId = filterTag.value
    if (keyword.value) params.keyword = keyword.value
    const res = await getArticleList(params)
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.filters {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
  font-size: 16px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
