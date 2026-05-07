<template>
  <div class="login-container">
    <div class="login-presentation animate-fade">
      <h1>加入我们<br/> <span class="text-primary">智流物流</span></h1>
      <p>即刻注册，开启您的智慧物流体验</p>
    </div>

    <div class="login-card animate-pop">
      <div class="login-header">
        <h2>用户注册</h2>
        <p>请填写以下信息完成消费者账号注册</p>
      </div>

      <el-form :model="form" :rules="rules" ref="registerForm" label-position="top" size="large">
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名 (3-20位)">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名">
            <template #prefix><el-icon><Stamp /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号">
            <template #prefix><el-icon><Iphone /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="登录密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码 (6-20位)">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-button type="primary" class="login-btn" :loading="loading" @click="handleRegister">
          立即注册 <el-icon class="ml-1"><Check /></el-icon>
        </el-button>
      </el-form>

      <div class="login-footer">
        <el-link @click="$router.push('/login')" :underline="false">
          已有账号？<span class="text-primary">立即登录</span>
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Iphone, Stamp, Check } from '@element-plus/icons-vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const registerForm = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleRegister = async () => {
  if (!registerForm.value) return
  
  await registerForm.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/auth/register', {
          username: form.username,
          password: form.password,
          realName: form.realName,
          phone: form.phone
        })
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (e) {
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
@import '../assets/style/auth.css';

.login-container {
  background: linear-gradient(135deg, #eff6ff 0%, #f8fafc 100%);
}

.login-btn {
  margin-top: 24px;
}

.text-primary {
  color: #3b82f6;
  font-weight: 600;
}
</style>
