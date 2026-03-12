<template>
  <div class="login-container gradient-bg">
    <div class="mesh-visual"></div>
    
    <div class="login-presentation animate-fade">

      <h1 class="text-white font-800">智领物流 <br/> <span class="text-gradient">智慧调度平台</span></h1>
      <p class="text-white opacity-90">连接全球运单，驱动效率革命</p>
    </div>

    <div class="login-card glass-card animate-pop">
      <div class="login-header">
        <h2>欢迎回来</h2>
        <p>请完成您的身份校验</p>
      </div>

      <el-form :model="form" label-position="top" size="large">
        <el-form-item label="接入节点（角色类型）">
          <div class="role-grid">
            <div 
              v-for="role in roles" 
              :key="role.value"
              class="role-item"
              :class="{ active: form.roleType === role.value }"
              @click="handleRoleChange(role.value)"
            >
              <el-icon><component :is="role.icon" /></el-icon>
              <span>{{ role.label }}</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="鉴权账号">
          <el-input v-model="form.username" placeholder="用户名 / 手机号">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="安全密钥">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
          进入系统领域 <el-icon class="ml-1"><Right /></el-icon>
        </el-button>
      </el-form>

      <div class="login-footer">
        <el-link @click="$router.push('/')" :underline="false">
          <el-icon class="mr-1"><Back /></el-icon> 返回公众查询侧
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import request from '../api/request'
import { ElMessage } from 'element-plus'
import { User, Lock, Bicycle, Setting, Promotion, Right, Back } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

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
    ElMessage.warning('认证中心：请填写完整账号与密钥')
    return
  }

  loading.value = true
  try {
    const res = await request.post('/auth/login', form)
    userStore.setLogin(res.data)
    ElMessage.success({ message: '授权成功，欢迎访问智流节点', plain: true })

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
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 80px;
  overflow: hidden;
  position: relative;
}

.mesh-visual {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-image: radial-gradient(at 10% 20%, hsla(215,30%,10%,1) 0, transparent 40%),
                    radial-gradient(at 90% 80%, hsla(210,40%,20%,1) 0, transparent 40%);
  z-index: 0;
}

.login-presentation {
  max-width: 400px;
  z-index: 1;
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

.login-presentation h1 {
  font-size: 3.5rem;
  line-height: 1.1;
  font-weight: 800;
  margin-bottom: 20px;
}

.login-card {
  width: 460px;
  padding: 48px;
  z-index: 1;
}

.login-header {
  margin-bottom: 32px;
}

.login-header h2 { font-size: 1.75rem; margin-bottom: 8px; }
.login-header p { color: var(--text-muted); font-size: 0.95rem; }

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
  border: 1px solid var(--border-light);
  border-radius: 12px;
  cursor: pointer;
  background: rgba(255,255,255,0.4);
  transition: all 0.2s;
}

.role-item .el-icon { font-size: 20px; }
.role-item span { font-size: 0.8rem; font-weight: 600; }

.role-item.active {
  background: var(--primary-color);
  color: #fff;
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px var(--primary-glow);
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 1rem !important;
  margin-top: 12px;
}

.login-footer {
  margin-top: 32px;
  text-align: center;
}

.animate-fade { animation: fadeIn 1s ease-out; }
.animate-pop { animation: popScale 0.6s cubic-bezier(0.34, 1.56, 0.64, 1); }

@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
@keyframes popScale { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }

.opacity-70 { opacity: 0.7; }
.ml-1 { margin-left: 4px; }
</style>
