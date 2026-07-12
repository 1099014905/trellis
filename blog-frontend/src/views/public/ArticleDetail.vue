<template>
  <div>
    <div class="article-detail" v-if="article">
      <h1 class="title">{{ article.title }}</h1>
      <div class="meta">
        <span v-if="article.categoryName">
          <el-tag type="primary">{{ article.categoryName }}</el-tag>
        </span>
        <span v-for="tag in article.tags" :key="tag.id" class="tag">
          <el-tag>{{ tag.name }}</el-tag>
        </span>
        <span class="author">By {{ article.authorName || 'Anonymous' }}</span>
        <span class="date">{{ formatDate(article.createdAt) }}</span>
      </div>
      <div class="content" v-html="renderedContent"></div>
    </div>
    <div v-else-if="loading" class="loading">Loading...</div>
    <div v-else class="error">Article not found.</div>

    <!-- Comment Section -->
    <div class="comment-section" v-if="article">
      <h2 class="comment-heading">Comments ({{ commentTotal }})</h2>

      <!-- Comment Form -->
      <div class="comment-form">
        <div class="form-row">
          <el-input v-model="commentForm.nickname" placeholder="Nickname *" maxlength="50" style="width:200px" />
          <el-input v-model="commentForm.email" placeholder="Email (optional)" maxlength="200" style="width:260px" />
        </div>
        <el-input
          v-model="commentForm.content"
          type="textarea"
          :rows="3"
          placeholder="Write your comment..."
          maxlength="1000"
          show-word-limit
        />
        <div class="form-actions">
          <el-button type="primary" :loading="submitting" @click="handleSubmit">Submit</el-button>
        </div>
      </div>

      <el-divider />

      <!-- Comment List -->
      <div v-if="comments.length === 0 && !loadingComments" class="no-comments">
        No comments yet. Be the first to comment!
      </div>
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <div class="comment-header">
          <span class="comment-nickname">{{ c.nickname }}</span>
          <span class="comment-date">{{ formatDate(c.createdAt) }}</span>
        </div>
        <div class="comment-content">{{ c.content }}</div>
      </div>

      <div class="pagination-wrap" v-if="commentTotal > 20">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="commentTotal"
          :page-size="20"
          :current-page="commentPage"
          @current-change="loadComments"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getArticleById } from '../../api/articles'
import { getComments, createComment } from '../../api/comments'
import { ElMessage } from 'element-plus'

const route = useRoute()
const article = ref(null)
const loading = ref(true)

const comments = ref([])
const commentTotal = ref(0)
const commentPage = ref(1)
const loadingComments = ref(false)
const submitting = ref(false)
const commentForm = ref({ nickname: '', email: '', content: '' })

const renderedContent = computed(() => {
  if (!article.value) return ''
  let html = article.value.content
  html = html.replace(/^### (.+)$/gm, '<h3>$1</h3>')
  html = html.replace(/^## (.+)$/gm, '<h2>$1</h2>')
  html = html.replace(/^# (.+)$/gm, '<h1>$1</h1>')
  html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/\*(.+?)\*/g, '<em>$1</em>')
  html = html.replace(/`(.+?)`/g, '<code>$1</code>')
  html = html.replace(/^- (.+)$/gm, '<li>$1</li>')
  html = html.replace(/(<li>.*<\/li>)/s, '<ul>$1</ul>')
  html = html.replace(/\n\n/g, '</p><p>')
  html = '<p>' + html + '</p>'
  html = html.replace(/<p><\/p>/g, '')
  return html
})

onMounted(async () => {
  try {
    const res = await getArticleById(route.params.id)
    article.value = res.data
  } catch (e) {} finally {
    loading.value = false
  }
  if (route.params.id) {
    loadComments(1)
  }
})

async function loadComments(page) {
  commentPage.value = page
  loadingComments.value = true
  try {
    const res = await getComments(route.params.id, { page, size: 20 })
    comments.value = res.data.records || []
    commentTotal.value = res.data.total || 0
  } catch (e) {} finally {
    loadingComments.value = false
  }
}

async function handleSubmit() {
  if (!commentForm.value.nickname.trim()) {
    ElMessage.warning('Please enter your nickname')
    return
  }
  if (!commentForm.value.content.trim()) {
    ElMessage.warning('Please enter your comment')
    return
  }
  submitting.value = true
  try {
    await createComment(route.params.id, {
      nickname: commentForm.value.nickname,
      email: commentForm.value.email,
      content: commentForm.value.content
    })
    ElMessage.success('Comment submitted! Awaiting approval.')
    commentForm.value = { nickname: '', email: '', content: '' }
  } catch (e) {} finally {
    submitting.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}
</script>

<style scoped>
.article-detail {
  background: #fff;
  border-radius: 8px;
  padding: 32px;
  margin-bottom: 20px;
}

.title { font-size: 28px; margin-bottom: 16px; }

.meta {
  display: flex; align-items: center; gap: 8px;
  margin-bottom: 24px; flex-wrap: wrap;
}

.author, .date { color: #999; font-size: 13px; }

.content { line-height: 1.8; font-size: 15px; }
.content :deep(h1), .content :deep(h2), .content :deep(h3) { margin: 24px 0 12px; }
.content :deep(p) { margin-bottom: 16px; }
.content :deep(code) { background: #f5f5f5; padding: 2px 6px; border-radius: 3px; font-size: 14px; }
.content :deep(pre code) { display: block; padding: 16px; overflow-x: auto; }
.content :deep(ul) { padding-left: 24px; margin-bottom: 16px; }
.content :deep(img) { max-width: 100%; }

.loading, .error { text-align: center; padding: 60px 0; color: #999; }

/* Comment Section */
.comment-section {
  background: #fff;
  border-radius: 8px;
  padding: 32px;
}

.comment-heading { font-size: 20px; margin-bottom: 20px; }

.comment-form {
  margin-bottom: 16px;
}

.form-row {
  display: flex; gap: 12px; margin-bottom: 12px; flex-wrap: wrap;
}

.form-actions {
  margin-top: 12px;
}

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item:last-child { border-bottom: none; }

.comment-header {
  display: flex; justify-content: space-between; margin-bottom: 6px;
}

.comment-nickname { font-weight: 600; color: #333; }
.comment-date { color: #999; font-size: 12px; }
.comment-content { color: #555; line-height: 1.6; font-size: 14px; }

.no-comments { text-align: center; padding: 40px 0; color: #999; }

.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
