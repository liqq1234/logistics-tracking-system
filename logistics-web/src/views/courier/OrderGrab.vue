<template>
  <div class="page-container">
    <div class="header-section">
      <h2>待指派池</h2>
      <el-button type="primary" @click="fetchPool" :loading="loading">
        <el-icon><RefreshRight /></el-icon> 刷新指派池
      </el-button>
    </div>

    <div class="grab-grid" v-loading="loading">
      <el-empty v-if="orderList.length === 0" description="暂无待指派运单，稍后再来看看吧" />
      
      <div v-for="order in orderList" :key="order.orderNo" class="grab-card animate-slide-up">
        <div class="card-header">
          <span class="order-no">{{ order.orderNo }}</span>
          <el-tag size="small" type="success" effect="dark">公海单</el-tag>
        </div>
        
        <div class="address-section">
          <div class="location from">
            <div class="dot green"></div>
            <div class="info">
              <span class="city">{{ order.senderAddress.substring(0, 6) }}...</span>
              <span class="detail">{{ order.senderAddress }}</span>
              <span class="person">{{ order.senderName }} {{ order.senderPhone }}</span>
            </div>
          </div>
          <div class="location to">
            <div class="dot red"></div>
            <div class="info">
              <span class="city">{{ order.receiverCity }}</span>
              <span class="detail">{{ order.receiverAddress }}</span>
              <span class="person">{{ order.receiverName }} {{ order.receiverPhone }}</span>
            </div>
          </div>
        </div>

        <div class="card-footer">
          <div class="goods-info">
            <el-icon><Box /></el-icon> {{ order.goodsName }} ({{ order.weight }}kg)
          </div>
          <el-button type="primary" size="large" class="grab-btn" @click="handleGrab(order)">
            手动领取 <el-icon class="ml-1"><Pointer /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { RefreshRight, Box, Pointer } from '@element-plus/icons-vue'
import request from '../../api/request'

const loading = ref(false)
const orderList = ref([])

const fetchPool = async () => {
  loading.value = true
  try {
    const res = await request.get('/courier/orders/pool')
    orderList.value = res.data.records || []
  } catch (error) {
    ElMessage.error('获取指派池数据失败')
  } finally {
    loading.value = false
  }
}

const handleGrab = async (order) => {
  try {
    await request.post(`/courier/orders/grab/${order.orderNo}`)
    ElMessage.success('领取成功！请尽快前往揽收')
    fetchPool() // 刷新列表
  } catch (error) {
    ElMessage.error(error.message || '手慢了，领取失败')
  }
}

onMounted(() => {
  fetchPool()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: calc(100vh - 60px);
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-section h2 {
  font-size: 1.5rem;
  color: #1e293b;
  margin: 0;
}

.grab-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;
}

.grab-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  transition: all 0.3s;
}

.grab-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  border-color: #3b82f6;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px dashed #e2e8f0;
  margin-bottom: 16px;
}

.order-no {
  font-family: monospace;
  font-size: 1.1rem;
  color: #475569;
  font-weight: 600;
}

.address-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.location {
  display: flex;
  gap: 12px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

.dot.green { background: #10b981; box-shadow: 0 0 0 3px rgba(16,185,129,0.2); }
.dot.red { background: #ef4444; box-shadow: 0 0 0 3px rgba(239,68,68,0.2); }

.info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.city {
  font-weight: bold;
  color: #1e293b;
  font-size: 1.05rem;
}

.detail {
  color: #64748b;
  font-size: 0.9rem;
}

.person {
  color: #94a3b8;
  font-size: 0.85rem;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.goods-info {
  color: #64748b;
  font-size: 0.95rem;
  display: flex;
  align-items: center;
  gap: 6px;
}

.grab-btn {
  border-radius: 8px;
  font-weight: bold;
}

.animate-slide-up {
  animation: slideUp 0.4s ease-out;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.ml-1 { margin-left: 4px; }
</style>
