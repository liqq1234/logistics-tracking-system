<template>
  <div class="address-book animate-fade">
    <div class="page-header mb-6">
      <h2 class="text-gradient">我的地址簿</h2>
      <el-button type="primary" @click="openAdd" round>+ 新增地址</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="item in addressList" :key="item.id" class="mb-4">
        <el-card class="glass-card address-card" :class="{'is-default': item.isDefault}">
          <div class="card-header flex-between mb-2">
            <span class="name font-bold">{{ item.contactName }} <el-tag v-if="item.isDefault" size="small" type="danger" effect="dark" round>默认</el-tag></span>
            <span class="phone text-muted">{{ item.phone }}</span>
          </div>
          <div class="address-detail text-sm mt-2 mb-4 line-clamp-2">
            {{ item.province }}{{ item.city }}{{ item.detailAddress }}
          </div>
          <div class="card-footer flex-between">
            <el-button type="danger" link size="small" @click="deleteAddress(item.id)">删除</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(item)">编辑</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="addressList.length === 0" description="暂无保存的地址" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '修改联系人地址' : '新增联系人地址'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="联系人" required>
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="省份" required>
              <el-select v-model="form.province" placeholder="选择省份" @change="handleProvinceChange" class="w-full">
                <el-option v-for="p in provinceData" :key="p.name" :label="p.name" :value="p.name" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="城市" required>
              <el-select v-model="form.city" placeholder="选择城市" :disabled="!form.province" class="w-full">
                <el-option v-for="c in currentCities" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" required>
          <el-input v-model="form.detailAddress" type="textarea" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.isDefault">设为默认发件地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">保存地址</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import request from '../../api/request'
import { ElMessage } from 'element-plus'
import { provinceData } from '../../utils/areaData'

const addressList = ref([])
const dialogVisible = ref(false)
const form = reactive({
  id: null, contactName: '', phone: '', province: '', city: '', detailAddress: '', isDefault: false
})

const currentCities = ref([])
const handleProvinceChange = (val) => {
  form.city = ''
  const province = provinceData.find(p => p.name === val)
  currentCities.value = province ? province.cities : []
}

const fetchList = async () => {
  try {
    const res = await request.get('/user/address/list')
    addressList.value = res.data || []
  } catch (e) {}
}

const openAdd = () => {
  Object.assign(form, { id: null, contactName: '', phone: '', province: '', city: '', detailAddress: '', isDefault: false })
  dialogVisible.value = true
}

const handleEdit = (item) => {
  Object.assign(form, { ...item })
  handleProvinceChange(form.province)
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!form.contactName || !form.phone || !form.detailAddress) {
    return ElMessage.warning('请完整填写必填项')
  }
  try {
    const url = form.id ? '/user/address/update' : '/user/address/add'
    await request.post(url, form)
    ElMessage.success(form.id ? '地址修改成功' : '地址新增成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {}
}

const deleteAddress = async (id) => {
  try {
    await request.post(`/user/address/delete/${id}`)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {}
}

onMounted(fetchList)
</script>

<style scoped>
.address-book { padding: 24px; }
.w-full { width: 100%; }
.page-header { display: flex; justify-content: space-between; align-items: center; }
.address-card { padding: 16px; border: 2px solid transparent; transition: 0.3s; }
.address-card:hover { transform: translateY(-3px); box-shadow: 0 8px 20px rgba(0,0,0,0.08); }
.address-card.is-default { border-color: rgba(239, 68, 68, 0.3); background: linear-gradient(135deg, #fff, #fef2f2); }
.flex-between { display: flex; justify-content: space-between; align-items: center; }
.line-clamp-2 { display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.font-bold { font-weight: 700; }
.text-muted { color: var(--text-muted); }
.text-sm { font-size: 0.85rem; color: var(--text-main); line-height: 1.5; }
.mt-2 { margin-top: 8px; }
.mb-2 { margin-bottom: 8px; }
.mb-4 { margin-bottom: 16px; }
.mb-6 { margin-bottom: 24px; }
.card-footer { border-top: 1px dashed var(--border-light); padding-top: 12px; }
.animate-fade { animation: fadeIn 0.4s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>
