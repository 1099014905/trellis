<template>
  <div class="categories-page">
    <h1 class="page-title">Categories</h1>
    <div class="category-list">
      <div v-for="cat in categories" :key="cat.id" class="category-card" @click="goToCategory(cat.id)">
        <h3>{{ cat.name }}</h3>
        <p class="count">{{ cat.articleCount }} articles</p>
      </div>
    </div>
    <div v-if="categories.length === 0" class="empty">No categories yet.</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryList } from '../../api/categories'

const router = useRouter()
const categories = ref([])

onMounted(async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {}
})

function goToCategory(id) {
  router.push(`/?categoryId=${id}`)
}
</script>

<style scoped>
.page-title {
  font-size: 24px;
  margin-bottom: 24px;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.category-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.category-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.category-card h3 {
  font-size: 18px;
  margin-bottom: 8px;
}

.count {
  color: #999;
  font-size: 13px;
}

.empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
}
</style>
