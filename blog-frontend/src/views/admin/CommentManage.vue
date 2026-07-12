<template>
  <div class="comment-manage">
    <div class="toolbar">
      <el-select v-model="filterStatus" placeholder="Status" clearable @change="loadComments(1)" style="width:150px">
        <el-option label="Pending" value="PENDING" />
        <el-option label="Approved" value="APPROVED" />
        <el-option label="Rejected" value="REJECTED" />
      </el-select>
    </div>

    <el-table :data="comments" stripe style="width:100%" v-loading="loading">
      <el-table-column label="Nickname" width="120">
        <template #default="{ row }">{{ row.nickname }}</template>
      </el-table-column>
      <el-table-column label="Article ID" width="100" prop="articleId" />
      <el-table-column label="Comment" min-width="300">
        <template #default="{ row }">
          <div class="comment-text">{{ row.content }}</div>
        </template>
      </el-table-column>
      <el-table-column label="Status" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'PENDING'" type="warning">Pending</el-tag>
          <el-tag v-else-if="row.status === 'APPROVED'" type="success">Approved</el-tag>
          <el-tag v-else type="info">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Date" width="120">
        <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="Actions" width="180">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 'PENDING'"
            size="small"
            type="primary"
            @click="handleApprove(row.id)"
          >
            Approve
          </el-button>
          <el-popconfirm title="Delete this comment?" @confirm="handleDelete(row.id)">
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
        :page-size="20"
        :current-page="currentPage"
        @current-change="loadComments"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminComments, approveComment, deleteComment } from '../../api/comments'
import { ElMessage } from 'element-plus'

const comments = ref([])
const total = ref(0)
const currentPage = ref(1)
const loading = ref(false)
const filterStatus = ref(null)

onMounted(() => loadComments(1))

async function loadComments(page) {
  currentPage.value = page
  loading.value = true
  try {
    const params = { page, size: 20 }
    if (filterStatus.value) params.status = filterStatus.value
    const res = await getAdminComments(params)
    comments.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

async function handleApprove(id) {
  try {
    await approveComment(id)
    ElMessage.success('Comment approved')
    loadComments(currentPage.value)
  } catch (e) {}
}

async function handleDelete(id) {
  try {
    await deleteComment(id)
    ElMessage.success('Comment deleted')
    loadComments(currentPage.value)
  } catch (e) {}
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.comment-text { max-width: 400px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
