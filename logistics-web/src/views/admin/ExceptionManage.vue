<template>
  <div class="exception-manage">
    <div class="page-header mb-4">
      <h2 class="text-2xl font-bold">异常工单处理中心</h2>
      <el-tag type="danger" effect="dark">调度预警响应</el-tag>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="glass-card mb-4">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="运单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入运单号" clearable />
        </el-form-item>
        <el-form-item label="工单状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData"><el-icon><Search /></el-icon> 检索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表展示 -->
    <el-card class="glass-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="工单编号" width="100" />
        <el-table-column prop="orderNo" label="关联运单号" width="180">
          <template #default="scope">
            <el-link type="primary" @click="$router.push(`/trace/${scope.row.orderNo}`)">{{ scope.row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="exceptionType" label="异常类型" width="120">
          <template #default="scope">
            <el-tag type="danger" effect="light">{{ scope.row.exceptionType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="上报人" width="120" />
        <el-table-column prop="createTime" label="上报时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="primary">处理中</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="success">已解决</el-tag>
            <el-tag v-else-if="scope.row.status === 3" type="info">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="150">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="openAuditDialog(scope.row)">
              处理工单
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 处理工单对话框 -->
    <el-dialog v-model="dialogVisible" title="异常工单定责与处理" width="600px">
      <div v-if="currentTicket" class="ticket-detail-box mb-4">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="运单号">{{ currentTicket.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="异常类型">
            <span class="text-red-500 font-bold">{{ currentTicket.exceptionType }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="上报人">{{ currentTicket.reporterName }}</el-descriptions-item>
          <el-descriptions-item label="上报时间">{{ formatTime(currentTicket.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="现场描述" :span="2">{{ currentTicket.description }}</el-descriptions-item>
          <el-descriptions-item label="现场照片" :span="2" v-if="currentTicket.photoUrl">
            <el-image 
              style="width: 100px; height: 100px; border-radius: 8px;"
              :src="currentTicket.photoUrl" 
              :preview-src-list="[currentTicket.photoUrl]"
            />
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="处理决议">
          <el-radio-group v-model="auditForm.status">
            <el-radio :label="1" border>接收并处理中</el-radio>
            <el-radio :label="2" border>异常已解决</el-radio>
            <el-radio :label="3" border>驳回无效上报</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input 
            v-model="auditForm.auditRemark" 
            type="textarea" 
            rows="3" 
            placeholder="请输入处理意见或理赔金额等备注信息..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit" :loading="submitLoading">提交决议</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../../api/request'
import dayjs from 'dayjs'

const searchForm = reactive({
  orderNo: '',
  status: null
})

const tableData = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const submitLoading = ref(false)
const currentTicket = ref(null)
const auditForm = reactive({
  status: 1,
  auditRemark: ''
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/exception/page', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        orderNo: searchForm.orderNo,
        status: searchForm.status
      }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取工单数据失败')
  } finally {
    loading.value = false
  }
}

const openAuditDialog = (row) => {
  currentTicket.value = row
  auditForm.status = row.status === 0 ? 1 : row.status
  auditForm.auditRemark = row.auditRemark || ''
  dialogVisible.value = true
}

const submitAudit = async () => {
  submitLoading.value = true
  try {
    await request.post('/exception/audit', {
      id: currentTicket.value.id,
      status: auditForm.status,
      auditRemark: auditForm.auditRemark
    })
    ElMessage.success('工单处理成功')
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('处理失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
}
.ticket-detail-box {
  background: #f8fafc;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}
.flex { display: flex; }
.justify-end { justify-content: flex-end; }
.mt-4 { margin-top: 16px; }
.mb-4 { margin-bottom: 16px; }
.text-red-500 { color: #ef4444; }
.font-bold { font-weight: 700; }
</style>
