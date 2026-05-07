<template>
  <div class="login-container">
    
    <div class="login-presentation animate-fade">
      <h1>物流跟踪<br/> <span class="text-primary">管理系统</span></h1>
      <p>为您提供高效、安全的物流服务</p>
    </div>

    <div class="login-card animate-pop">
      <div class="login-header">
        <h2>{{ displayTitle }}</h2>
        <p>{{ displaySubtitle }}</p>
      </div>

      <el-form :model="form" label-position="top" size="large">
        <!-- 登录角色选择已移除，强制通过首页的不同入口分离 -->

        <el-form-item label="登录账号">
          <el-input v-model="form.username" placeholder="用户名 / 手机号">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="登录密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
          登录系统 <el-icon class="ml-1"><Right /></el-icon>
        </el-button>
      </el-form>

      <div class="login-footer">
        <div class="flex-between w-full px-4">
          <el-link @click="$router.push('/')" :underline="false">
            <el-icon class="mr-1"><Back /></el-icon> 返回首页
          </el-link>
          <el-link @click="$router.push('/register')" :underline="false" type="primary">
            没有账号？立即注册 <el-icon class="ml-1"><Plus /></el-icon>
          </el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store/user'
import request from '../api/request'
import { ElMessage } from 'element-plus'
import { User, Lock, Bicycle, Setting, Promotion, Right, Back, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)

const isRoleLocked = ref(false)
const displayTitle = ref('系统登录')
const displaySubtitle = ref('请输入账号和密码')

onMounted(() => {
  if (route.query.role) {
    const roleId = parseInt(route.query.role)
    if ([1, 2, 3].includes(roleId)) {
      isRoleLocked.value = true
      handleRoleChange(roleId)
      if (roleId === 1) {
        displayTitle.value = '用户端登录'
        displaySubtitle.value = '寄件与物流追踪平台'
      } else if (roleId === 2) {
        displayTitle.value = '快递员端登录'
        displaySubtitle.value = '揽收与派送作业终端'
      } else if (roleId === 3) {
        displayTitle.value = '管理端登录'
        displaySubtitle.value = '综合业务与数据管理后台'
      }
    }
  }
})

const roles = [
  { label: '消费者', value: 1, icon: User },
  { label: '快递员', value: 2, icon: Bicycle },
  { label: '管理员', value: 3, icon: Setting }
]

const form = reactive({
  username: 'user',
  password: '123456',
  roleType: 1
})

const handleRoleChange = (type) => {
  form.roleType = type
  if (type === 1) {
    form.username = 'user'
  } else if (type === 2) {
    form.username = 'courier'
  } else if (type === 3) {
    form.username = 'admin'
  }
  form.password = '123456'
}

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写完整账号与密码')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/auth/login', form)
    userStore.setLogin(res.data)
    ElMessage.success({ message: '登录成功', plain: true })

    if (form.roleType === 1) router.push('/user/orders')
    else if (form.roleType === 2) router.push('/courier/tasks')
    else if (form.roleType === 3) router.push('/admin/dashboard')
    
  } catch (e) {
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@import '../assets/style/auth.css';

.role-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  width: 100%;
}

.role-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  background: #f8fafc;
  color: #475569;
  transition: all 0.2s;
}

.role-item .el-icon { font-size: 20px; }
.role-item span { font-size: 0.8rem; font-weight: 600; }

.role-item.active {
  background: #3b82f6;
  color: #fff;
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 0.8rem;
  color: #fff;
  margin-bottom: 24px;
}

.opacity-70 { opacity: 0.7; }
</style>
