<script setup lang="ts">
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const form = ref({
  username: '',
  password: '',
  role: 'RESIDENT',
  inviteCode: '',
  // Extension fields
  phone: '',
  roomNumber: '',
  employeeId: '',
  serviceType: ''
})
const message = ref('')
const isLoading = ref(false)

const roles = [
  { id: 'RESIDENT', label: '业主/居民', icon: '🏠' },
  { id: 'ADMIN', label: '物业管理', icon: '🛡️' },
  { id: 'PROVIDER', label: '维修人员', icon: '🔧' }
]

const validate = () => {
  if (!form.value.username || !form.value.password) return '用户名和密码不能为空'
  
  if (form.value.role === 'RESIDENT') {
    if (!form.value.phone || !form.value.roomNumber) return '请填写完整居民信息 (手机号、房号)'
  } else if (form.value.role === 'ADMIN') {
    if (!form.value.employeeId || !form.value.inviteCode) return '请填写完整管理员信息 (工号、邀请码)'
  } else if (form.value.role === 'PROVIDER') {
    if (!form.value.serviceType || !form.value.inviteCode) return '请填写完整服务商信息 (服务类型、邀请码)'
  }
  return ''
}

const register = async () => {
  isLoading.value = true
  message.value = ''
  
  const error = validate()
  if (error) {
    message.value = error
    isLoading.value = false
    return
  }

  try {
    const res = await axios.post('/api/register', form.value)
    if (res.data.code === 200) {
      message.value = '注册成功! 正在跳转...'
      setTimeout(() => router.push('/login'), 1000)
    } else {
      message.value = res.data.message
    }
  } catch (e) {
    message.value = '注册失败'
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div class="min-h-[85vh] flex items-center justify-center py-10">
    <div class="w-full max-w-lg">
      <div class="bg-white/90 backdrop-blur-xl rounded-2xl shadow-xl p-8 border border-white/50 relative">
         <div class="absolute -top-10 -left-10 w-40 h-40 bg-pink-500/10 rounded-full blur-3xl"></div>
         
         <h2 class="text-3xl font-bold text-center mb-8 text-gray-800">加入社区</h2>

         <!-- Role Selection -->
         <div class="grid grid-cols-3 gap-3 mb-6">
           <button 
             v-for="role in roles" 
             :key="role.id"
             @click="form.role = role.id"
             :class="[
               'flex flex-col items-center justify-center p-3 rounded-xl border transition-all',
               form.role === role.id 
                 ? 'border-indigo-500 bg-indigo-50 text-indigo-700 shadow-sm ring-1 ring-indigo-500' 
                 : 'border-gray-200 bg-white hover:bg-gray-50 text-gray-600'
             ]"
           >
             <span class="text-2xl mb-1">{{ role.icon }}</span>
             <span class="text-xs font-semibold">{{ role.label }}</span>
           </button>
         </div>

         <!-- Form Fields -->
         <div class="space-y-4">
           <div class="grid grid-cols-2 gap-4">
             <div>
               <label class="text-xs font-semibold text-gray-500 uppercase ml-1">用户名</label>
               <input v-model="form.username" class="w-full px-4 py-2 rounded-lg border bg-white/50 focus:ring-2 focus:ring-indigo-500 outline-none" />
             </div>
             <div>
                <label class="text-xs font-semibold text-gray-500 uppercase ml-1">密码</label>
                <input v-model="form.password" type="password" class="w-full px-4 py-2 rounded-lg border bg-white/50 focus:ring-2 focus:ring-indigo-500 outline-none" />
             </div>
           </div>

           <!-- Dynamic Fields -->
           <transition name="fade">
             <div v-if="form.role === 'RESIDENT'" class="grid grid-cols-2 gap-4 bg-gray-50 p-4 rounded-lg">
               <input v-model="form.phone" placeholder="手机号" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
               <input v-model="form.roomNumber" placeholder="房号 (如 1-102)" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
             </div>
           </transition>

           <transition name="fade">
             <div v-if="form.role === 'ADMIN'" class="space-y-3 bg-indigo-50/50 p-4 rounded-lg">
               <input v-model="form.employeeId" placeholder="工号" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
               <input v-model="form.inviteCode" placeholder="管理员邀请码" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
             </div>
           </transition>

           <transition name="fade">
             <div v-if="form.role === 'PROVIDER'" class="space-y-3 bg-orange-50/50 p-4 rounded-lg">
               <input v-model="form.serviceType" placeholder="服务类型 (如 水电维修)" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
               <input v-model="form.inviteCode" placeholder="服务商邀请码" class="w-full px-3 py-2 rounded border focus:border-indigo-500 outline-none" />
             </div>
           </transition>

           <div v-if="message" :class="{'text-green-600': message.includes('成功'), 'text-red-500': !message.includes('成功')}" class="text-center text-sm font-medium">
             {{ message }}
           </div>

           <button 
             @click="register" 
             :disabled="isLoading"
             class="w-full bg-slate-900 text-white font-bold py-3 rounded-xl shadow-lg hover:bg-slate-800 transform active:scale-95 transition-all mt-4"
           >
             {{ isLoading ? '正在注册...' : '完成注册' }}
           </button>
         </div>

         <div class="mt-6 text-center">
           <router-link to="/login" class="text-sm text-gray-500 hover:text-indigo-600">
             已有账号? 去登录
           </router-link>
         </div>
      </div>
    </div>
  </div>
</template>
