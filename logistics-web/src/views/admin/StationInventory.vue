<template>
  <div class="station-inventory animate-fade">
    <div class="page-header mb-6 flex-between">
      <div>
        <h2 class="text-gradient">本站出入库流转盘点</h2>
        <p class="text-muted">监控进港、出港包裹，防止库存积压与爆仓</p>
      </div>
      <div class="stat-boxes">
        <div class="stat-box">
          <div class="label">今日进港</div>
          <div class="val text-blue-500">{{ summary.todayIn || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="label">今日出港</div>
          <div class="val text-green-500">{{ summary.todayOut || 0 }}</div>
        </div>
        <div class="stat-box">
          <div class="label">当前压仓</div>
          <div class="val text-red-500">{{ inventory.length }}</div>
        </div>
      </div>
    </div>

    <el-card class="glass-card">
      <template #header>
        <div class="flex-between">
          <span class="font-bold"><el-icon><Box /></el-icon> 滞留库房包裹清单</span>
          <el-button type="primary" size="small"><el-icon><FullScreen /></el-icon> 批量扫码出库</el-button>
        </div>
      </template>
      <el-table :data="inventory" stripe>
        <el-table-column prop="orderNo" label="运单号" width="180" class-name="mono-font font-bold text-primary" />
        <el-table-column prop="goodsName" label="物品类型" width="150" />
        <el-table-column prop="weight" label="重量(kg)" width="100" />
        <el-table-column prop="inTime" label="入库签入时间" width="200" />
        <el-table-column label="库存预警状态">
          <template #default="{ row }">
            <el-tag :type="row.status.includes('预警') ? 'danger' : 'warning'" effect="dark">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAssignDialog(row)">指派快递员</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 指派快递员对话框 -->
    <el-dialog v-model="assignVisible" title="指派负责快递员" width="450px" class="premium-dialog">
      <el-form label-position="top">
        <el-form-item label="选择执行快递员">
          <el-select v-model="assignForm.courierId" placeholder="请选择在线快递员" class="w-full" filterable>
            <el-option
              v-for="c in couriers"
              :key="c.id"
              :label="`${c.realName} (${c.phone})`"
              :value="c.id"
            />
          </el-select>
        </el-form-item>
        <div class="tip-info text-muted text-xs mt-2">
          <el-icon><InfoFilled /></el-icon> 指派后，该订单将出现在对应快递员的任务看板中。
        </div>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssignment" :loading="assignLoading">立即指派</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../api/request'
import { ElMessage } from 'element-plus'
import { Box, FullScreen, InfoFilled } from '@element-plus/icons-vue'

const inventory = ref([])
const summary = ref({ todayIn: 0, todayOut: 0 })

// 指派相关
const couriers = ref([])
const assignVisible = ref(false)
const assignLoading = ref(false)
const assignForm = ref({ orderNo: '', courierId: null })

const fetchInventory = async () => {
  try {
    const res = await request.get('/admin/inventory')
    inventory.value = res.data || []
  } catch (e) {}
}

const fetchSummary = async () => {
  try {
    const res = await request.get('/admin/stats/inventory-summary')
    summary.value = res.data || { todayIn: 0, todayOut: 0 }
  } catch (e) {}
}

const fetchCouriers = async () => {
  try {
    const res = await request.get('/admin/couriers')
    couriers.value = res.data.records || []
  } catch (e) {}
}

const openAssignDialog = (row) => {
  assignForm.value = { orderNo: row.orderNo, courierId: null }
  assignVisible.value = true
}

const submitAssignment = async () => {
  if (!assignForm.value.courierId) {
    return ElMessage.warning('请先选择一名快递员')
  }
  assignLoading.value = true
  try {
    await request.post('/admin/orders/assign-courier', assignForm.value)
    ElMessage.success('指派成功')
    assignVisible.value = false
    fetchInventory()
  } catch (e) {
  } finally {
    assignLoading.value = false
  }
}

onMounted(() => {
  fetchInventory()
  fetchSummary()
  fetchCouriers()
})
</script>

<style scoped>
.station-inventory { padding: 24px; }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
.mb-6 { margin-bottom: 24px; }
.font-bold { font-weight: 700; }
.mono-font { font-family: 'Fira Code', monospace; }
.text-primary { color: var(--primary-color); }
.text-blue-500 { color: #3b82f6; }
.text-green-500 { color: #10b981; }
.text-red-500 { color: #ef4444; }

.stat-boxes { display: flex; gap: 16px; }
.stat-box { background: #fff; padding: 12px 24px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); text-align: center; }
.stat-box .label { font-size: 0.8rem; color: var(--text-muted); margin-bottom: 4px; }
.stat-box .val { font-size: 1.5rem; font-weight: 800; }

.animate-fade { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>
