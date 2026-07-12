<template>
  <div class="tags-page">
    <h1 class="page-title">Tags</h1>
    <div class="tag-cloud">
      <el-tag
        v-for="tag in tags"
        :key="tag.id"
        class="tag-item"
        :size="tag.articleCount > 5 ? 'large' : tag.articleCount > 2 ? 'default' : 'small'"
        effect="plain"
        @click="goToTag(tag.id)"
      >
        {{ tag.name }} ({{ tag.articleCount }})
      </el-tag>
    </div>
    <div v-if="tags.length === 0" class="empty">No tags yet.</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTagList } from '../../api/tags'

const router = useRouter()
const tags = ref([])

onMounted(async () => {
  try {
    const res = await getTagList()
    tags.value = res.data || []
  } catch (e) {}
})

function goToTag(id) {
  router.push(`/?tagId=${id}`)
}
</script>

<style scoped>
.page-title {
  font-size: 24px;
  margin-bottom: 24px;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.tag-item {
  cursor: pointer;
  transition: transform 0.2s;
}

.tag-item:hover {
  transform: scale(1.1);
}

.empty {
  text-align: center;
  padding: 60px 0;
  color: #999;
}
</style>
