<template>
  <div class="admin-users animate-fade">
    <div class="header-section mb-6">
      <h2 class="text-gradient">人员与资源维护</h2>
      <p class="text-muted">管理系统内的消费者、快递员及物流网点资源</p>
    </div>

    <div class="content-wrapper glass-card">
      <el-tabs v-model="activeTab" class="custom-tabs">
        <!-- 消费者管理 -->
        <el-tab-pane name="users">
          <template #label>
            <span class="tab-label">
              <el-icon><User /></el-icon> 消费者
            </span>
          </template>
          
          <div class="action-bar flex-between mb-4">
            <div class="stats-mini">
              <span class="label">共计用户:</span>
              <span class="value">{{ users.length }}</span>
            </div>
            <el-button type="primary" :icon="Plus" @click="addUser">新增消费者</el-button>
          </div>

          <el-table :data="users" class="premium-table" hover-glow>
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="realName" label="真实姓名" min-width="120" />
            <el-table-column prop="phone" label="联系电话" min-width="150" />
            <el-table-column prop="createTime" label="注册时间" min-width="180" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link @click="deleteUser(row)">注销</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 快递员管理 -->
        <el-tab-pane name="couriers">
          <template #label>
            <span class="tab-label">
              <el-icon><Bicycle /></el-icon> 快递员
            </span>
          </template>

          <div class="action-bar flex-between mb-4">
            <div class="stats-mini">
              <span class="label">在职人员:</span>
              <span class="value">{{ couriers.length }}</span>
            </div>
            <el-button type="primary" :icon="Plus" @click="addCourier">新增快递员</el-button>
          </div>

          <el-table :data="couriers" class="premium-table">
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="realName" label="姓名" min-width="120" />
            <el-table-column prop="phone" label="电话" min-width="150" />
            <el-table-column prop="stationId" label="所属网点" min-width="120">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">节点 #{{ row.stationId }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="入职时间" min-width="180" />
          </el-table>
        </el-tab-pane>

        <!-- 网点管理 -->
        <el-tab-pane name="stations">
          <template #label>
            <span class="tab-label">
              <el-icon><Location /></el-icon> 网点/分拨
            </span>
          </template>

          <div class="action-bar flex-between mb-4">
            <div class="stats-mini">
              <span class="label">全网节点:</span>
              <span class="value">{{ stations.length }}</span>
            </div>
            <el-button type="primary" :icon="Plus" @click="addStation">新增网点</el-button>
          </div>

          <el-table :data="stations" class="premium-table">
            <el-table-column prop="stationName" label="网点名称" min-width="180" />
            <el-table-column prop="address" label="地理位置" min-width="250" show-overflow-tooltip />
            <el-table-column prop="createTime" label="设立时间" min-width="180" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <div class="info-footer mt-6 animate-fade">
      <el-alert
        title="数据管理提示"
        type="info"
        description="此处为后台核心资源维护模块。增删改操作将直接影响物流流转链路，请谨慎操作。"
        show-icon
        :closable="false"
        class="glass-card"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../../api/request'
import { ElMessage } from 'element-plus'
import { User, Bicycle, Location, Plus } from '@element-plus/icons-vue'

const users = ref([])
const couriers = ref([])
const stations = ref([])
const activeTab = ref('users')

const fetchData = async () => {
  try {
    const resUsers = await request.get('/admin/users')
    users.value = resUsers.data.records
    
    const resCouriers = await request.get('/admin/couriers')
    couriers.value = resCouriers.data.records
    
    const resStations = await request.get('/admin/stations')
    stations.value = resStations.data.records
  } catch (e) {}
}

const addUser = () => ElMessage.info('正在开发中，请使用 SQL 初始化数据')
const addCourier = () => ElMessage.info('正在开发中...')
const addStation = () => ElMessage.info('正在开发中...')
const deleteUser = (row) => ElMessage.error('无法注销主数据，仅供演示')

onMounted(fetchData)
</script>

<style scoped>
.admin-users {
  padding: 24px;
}

.header-section h2 {
  font-size: 1.8rem;
  margin-bottom: 8px;
}

.content-wrapper {
  padding: 24px;
}

.custom-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: var(--border-light);
}

.custom-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 1rem;
}

.action-bar {
  padding: 12px 0;
}

.stats-mini .label {
  color: var(--text-muted);
  font-size: 0.9rem;
  margin-right: 8px;
}

.stats-mini .value {
  font-weight: 800;
  font-size: 1.1rem;
  color: var(--primary-color);
}

.premium-table {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--border-light);
}

.premium-table :deep(.el-table__header-wrapper th) {
  background-color: #f8fafc;
  color: var(--text-main);
  font-weight: 700;
}

.premium-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.premium-table :deep(.el-table__row:hover > td) {
  background-color: var(--primary-glow) !important;
}

.flex-between { display: flex; justify-content: space-between; align-items: center; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.mt-6 { margin-top: 24px; }

.animate-fade {
  animation: fadeIn 0.8s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
