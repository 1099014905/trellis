<template>
  <div class="article-card" @click="$router.push(`/article/${article.id}`)">
    <h2 class="title">{{ article.title }}</h2>
    <p class="summary">{{ article.summary || 'No summary' }}</p>
    <div class="meta">
      <span v-if="article.categoryName" class="category">
        <el-tag size="small" type="primary">{{ article.categoryName }}</el-tag>
      </span>
      <span v-for="tag in article.tags" :key="tag.id" class="tag">
        <el-tag size="small">{{ tag.name }}</el-tag>
      </span>
      <span class="date">{{ formatDate(article.createdAt) }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  article: { type: Object, required: true }
})

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}
</script>

<style scoped>
.article-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.article-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.title {
  font-size: 20px;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.summary {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 12px;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.date {
  color: #999;
  font-size: 12px;
  margin-left: auto;
}
</style>
