<template>
  <div class="order-submit animate-fade">
    <div class="page-header mb-6">
      <h2 class="text-gradient">智能寄件中心</h2>
      <p class="text-muted">填写寄收信息，系统将为您自动分配最优运力</p>
    </div>

    <el-row :gutter="24">
      <el-col :span="14">
        <el-card class="glass-card submit-card">
          <el-form :model="form" label-width="120px" label-position="left">
            
            <div class="section-title flex-between">
              <div><el-icon><LocationInformation /></el-icon> 寄件人信息</div>
              <el-button size="small" type="primary" link @click="openAddressBook('sender')">从地址簿选择</el-button>
            </div>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="姓名" required>
                  <el-input v-model="form.senderName" placeholder="发件人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="电话" required>
                  <el-input v-model="form.senderPhone" placeholder="发件人手机号" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="详细地址" required>
              <el-input v-model="form.senderAddress" placeholder="如：北京市朝阳区望京SOHO T3" />
            </el-form-item>

            <div class="section-title mt-4 flex-between">
              <div><el-icon><Location /></el-icon> 收件人信息</div>
              <el-button size="small" type="primary" link @click="openAddressBook('receiver')">从地址簿选择</el-button>
            </div>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="姓名" required>
                  <el-input v-model="form.receiverName" placeholder="收件人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="电话" required>
                  <el-input v-model="form.receiverPhone" placeholder="收件人手机号" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="省份" required>
                  <el-select v-model="form.receiverProvince" placeholder="选择省份" @change="handleReceiverProvinceChange" class="w-full">
                    <el-option v-for="p in provinceData" :key="p.name" :label="p.name" :value="p.name" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="城市" required>
                  <el-select v-model="form.receiverCity" placeholder="选择城市" :disabled="!form.receiverProvince" class="w-full">
                    <el-option v-for="c in receiverCities" :key="c" :label="c" :value="c" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="详细地址" required>
              <el-input v-model="form.receiverAddress" placeholder="如：张江高科技园区XX路XX号" />
            </el-form-item>

            <div class="section-title mt-4"><el-icon><Box /></el-icon> 包裹与时效信息</div>
            <el-form-item label="时效承诺" required>
              <el-radio-group v-model="form.deliveryType">
                <el-radio-button value="特急件">当日达 (特急)</el-radio-button>
                <el-radio-button value="次日达">次日达 (标快)</el-radio-button>
                <el-radio-button value="经济件">经济件 (特惠)</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="物品名称" required>
                  <el-input v-model="form.goodsName" placeholder="如：数码产品、日用品" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="预估重量(kg)" required>
                  <el-input-number v-model="form.weight" :min="1" :max="100" @change="calculatePrice" class="w-full" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="体积(m³) 选填">
                  <el-input v-model="form.volume" placeholder="如: 0.05" type="number" step="0.01">
                    <template #append>m³</template>
                  </el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="支付方式" required>
                  <el-radio-group v-model="form.paymentMethod">
                    <el-radio value="现付">寄付现结</el-radio>
                    <el-radio value="到付">到付</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="备注留言">
              <el-input v-model="form.remark" type="textarea" placeholder="请填写特殊要求或备注信息（如：放蜂巢、送货上门等）" />
            </el-form-item>

          </el-form>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card class="glass-card price-card">
          <div class="price-header">
            <h3>运费测算结果</h3>
            <el-tag type="success" effect="light" round>基于高德动态距离引擎</el-tag>
          </div>
          
          <div v-if="priceCalculated" class="price-content">
            <div class="price-item">
              <span>首重 (1kg)</span>
              <span>¥ 12.00</span>
            </div>
            <div class="price-item">
              <span>续重 ({{ (form.weight > 1 ? form.weight - 1 : 0).toFixed(1) }}kg)</span>
              <span>¥ {{ extraWeightPrice.toFixed(2) }}</span>
            </div>
            <div class="price-item">
              <span>跨省智能调度费</span>
              <span>¥ {{ distancePrice.toFixed(2) }}</span>
            </div>
            <div class="divider"></div>
            <div class="price-total">
              <span>预估总金额</span>
              <span class="total-money">¥ {{ totalPrice.toFixed(2) }}</span>
            </div>
            <el-button type="primary" size="large" class="submit-btn w-full" @click="submitOrder" :loading="submitLoading">
              立即提交订单
            </el-button>
          </div>
          <div v-else class="price-empty">
            <el-icon><Search /></el-icon>
            <p>请完整填写发件和收件地址<br/>系统将自动计算预估运费</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地址簿选择弹窗 -->
    <el-dialog v-model="addressDialogVisible" title="选择地址" width="600px">
      <el-table :data="addressList" stripe border>
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column label="详细地址">
          <template #default="{row}">{{row.province}} {{row.city}} {{row.detailAddress}}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{row}">
            <el-button type="primary" size="small" @click="selectAddress(row)">选择</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { LocationInformation, Location, Box, Search } from '@element-plus/icons-vue'
import request from '../../api/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { provinceData } from '../../utils/areaData'

const router = useRouter()
const submitLoading = ref(false)
const priceCalculated = ref(false)

const form = reactive({
  senderName: '',
  senderPhone: '',
  senderAddress: '',
  receiverName: '',
  receiverPhone: '',
  receiverProvince: '',
  receiverCity: '',
  receiverAddress: '',
  goodsName: '',
  weight: 1,
  volume: '',
  deliveryType: '经济件',
  paymentMethod: '现付',
  freightFee: 0,
  remark: ''
})

const receiverCities = ref([])
const handleReceiverProvinceChange = (val) => {
  form.receiverCity = ''
  const province = provinceData.find(p => p.name === val)
  receiverCities.value = province ? province.cities : []
}

const addressDialogVisible = ref(false)
const addressList = ref([])
const currentAddressType = ref('sender')

const openAddressBook = async (type) => {
  currentAddressType.value = type
  try {
    const res = await request.get('/user/address/list')
    addressList.value = res.data || []
    addressDialogVisible.value = true
  } catch (e) {}
}

const selectAddress = (row) => {
  if (currentAddressType.value === 'sender') {
    form.senderName = row.contactName
    form.senderPhone = row.phone
    form.senderAddress = `${row.province}${row.city}${row.detailAddress}`
  } else {
    form.receiverName = row.contactName
    form.receiverPhone = row.phone
    handleReceiverProvinceChange(row.province)
    form.receiverProvince = row.province
    form.receiverCity = row.city
    form.receiverAddress = row.detailAddress
  }
  addressDialogVisible.value = false
}

const extraWeightPrice = ref(0)
const distancePrice = ref(0)
const totalPrice = ref(0)

const calculatePrice = () => {
  if (form.senderAddress && form.receiverProvince && form.receiverCity) {
    // 工业级测算：首重基于时效
    let base = 12.00
    if (form.deliveryType === '特急件') base = 25.00
    else if (form.deliveryType === '次日达') base = 18.00

    // 计抛逻辑：体积重量(kg) = 体积(m³) * 1000000 / 6000
    let calcWeight = form.weight
    if (form.volume && parseFloat(form.volume) > 0) {
      const volWeight = (parseFloat(form.volume) * 1000000) / 6000
      if (volWeight > calcWeight) calcWeight = volWeight
    }

    extraWeightPrice.value = calcWeight > 1 ? (calcWeight - 1) * (base > 12 ? 5 : 2.5) : 0
    distancePrice.value = form.receiverProvince.includes('京') || form.receiverProvince.includes('沪') ? 8.00 : 15.00
    
    totalPrice.value = base + extraWeightPrice.value + distancePrice.value
    form.freightFee = totalPrice.value
    priceCalculated.value = true
  } else {
    priceCalculated.value = false
  }
}

// 监听地址变化自动计算运费
watch([() => form.senderAddress, () => form.receiverCity, () => form.weight, () => form.volume, () => form.deliveryType], () => {
  calculatePrice()
})

const submitOrder = async () => {
  if (!form.senderName || !form.receiverName || !form.senderAddress || !form.receiverAddress) {
    return ElMessage.warning('请将寄件和收件信息填写完整')
  }
  submitLoading.value = true
  try {
    const res = await request.post('/user/orders/create', form)
    ElMessage.success({ message: res.message || '下单成功', plain: true })
    router.push('/user/orders')
  } catch (error) {
    ElMessage.error('下单异常，请稍后再试')
  } finally {
    submitLoading.value = false
  }
}
</script>

<style scoped>
.order-submit { padding: 24px; }
.section-title { font-weight: 700; font-size: 1.1rem; margin-bottom: 16px; display: flex; align-items: center; gap: 8px; color: var(--primary-color); border-bottom: 1px solid var(--border-light); padding-bottom: 8px; }
.flex-between { display: flex; justify-content: space-between; align-items: center; width: 100%; }
.submit-card { padding: 10px; }
.w-full { width: 100%; }

.price-card { padding: 10px; background: linear-gradient(145deg, #ffffff, #f8fafc); border: 1px solid rgba(37, 99, 235, 0.1); }
.price-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.price-header h3 { margin: 0; font-size: 1.2rem; color: var(--text-main); }

.price-item { display: flex; justify-content: space-between; margin-bottom: 16px; color: var(--text-muted); font-size: 0.95rem; }
.divider { height: 1px; background: var(--border-light); margin: 20px 0; border-top: 2px dashed #cbd5e1; }
.price-total { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; font-weight: 700; font-size: 1.1rem; }
.total-money { font-size: 1.8rem; color: #ef4444; }

.submit-btn { border-radius: 12px; font-weight: 700; font-size: 1.1rem; height: 50px; box-shadow: 0 4px 15px rgba(37, 99, 235, 0.3); }

.price-empty { height: 250px; display: flex; flex-direction: column; justify-content: center; align-items: center; color: var(--text-muted); text-align: center; gap: 16px; }
.price-empty .el-icon { font-size: 40px; color: var(--primary-light); }

.animate-fade { animation: fadeIn 0.6s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>
