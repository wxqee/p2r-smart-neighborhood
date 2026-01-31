<script setup lang="ts">
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const form = ref({ username: '', password: '' })
const message = ref('')
const isLoading = ref(false)

const login = async () => {
  isLoading.value = true
  message.value = ''
  try {
    const res = await axios.post('/api/login', form.value)
    
    if (res.data.code === 200) {
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('role', res.data.role)
      if (res.data.userId) localStorage.setItem('userId', res.data.userId)
      if (res.data.username) localStorage.setItem('username', res.data.username)
      
      message.value = '欢迎回来!'
      setTimeout(() => router.push('/'), 800)
    } else {
      message.value = res.data.message
    }
  } catch (e) {
    message.value = '网络错误'
  } finally {
    isLoading.value = false
  }
}

const fastLogin = (role: string) => {
  if (role === 'ADMIN') {
    form.value.username = 'admin'
    form.value.password = '123456'
  } else if (role === 'RESIDENT') {
    form.value.username = 'resident1'
    form.value.password = '123456'
  } else if (role === 'PROVIDER') {
    form.value.username = 'provider1'
    form.value.password = '123456'
  }
}
</script>

<template>
  <div class="min-h-[80vh] flex items-center justify-center">
    <div class="w-full max-w-md">
      <!-- Glass Card -->
      <div class="bg-white/80 backdrop-blur-xl rounded-2xl shadow-xl p-8 border border-white/50 relative overflow-hidden">
        <!-- Decoration -->
        <div class="absolute -top-10 -right-10 w-32 h-32 bg-indigo-500/20 rounded-full blur-2xl"></div>
        <div class="absolute -bottom-10 -left-10 w-32 h-32 bg-violet-500/20 rounded-full blur-2xl"></div>

        <div class="relative z-10">
          <h2 class="text-3xl font-bold text-center mb-8 bg-gradient-to-br from-gray-800 to-gray-600 bg-clip-text text-transparent">
            欢迎登录
          </h2>

          <div class="space-y-5">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1 ml-1">用户名</label>
              <input 
                v-model="form.username" 
                type="text" 
                class="w-full px-4 py-3 rounded-lg border border-gray-200 bg-white/50 focus:bg-white focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all outline-none"
                placeholder="请输入用户名"
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1 ml-1">密码</label>
              <input 
                v-model="form.password" 
                type="password" 
                class="w-full px-4 py-3 rounded-lg border border-gray-200 bg-white/50 focus:bg-white focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all outline-none"
                placeholder="••••••"
                @keyup.enter="login"
              />
            </div>

            <div v-if="message" :class="{'text-green-600': message.includes('欢迎'), 'text-red-500': !message.includes('欢迎')}" class="text-sm text-center font-medium h-5">
              {{ message }}
            </div>

            <button 
              @click="login" 
              :disabled="isLoading"
              class="w-full bg-gradient-to-r from-indigo-600 to-violet-600 text-white font-semibold py-3 rounded-lg shadow-lg hover:shadow-indigo-500/30 transform hover:-translate-y-0.5 transition-all disabled:opacity-70 disabled:cursor-not-allowed"
            >
              <span v-if="isLoading">登录中...</span>
              <span v-else>立即登录</span>
            </button>

            <!-- Fast Login -->
            <div class="mt-4 pt-4 border-t border-gray-100/50">
              <p class="text-xs text-center text-gray-400 mb-3">⬇️ 一键填表 (测试用)</p>
              <div class="grid grid-cols-3 gap-2">
                <button 
                  @click="fastLogin('ADMIN')"
                  class="group relative text-xs py-2 rounded-lg border border-purple-100 bg-purple-50 text-purple-600 hover:bg-purple-100 transition-colors font-medium flex items-center justify-center gap-1"
                >
                  🛡️ 管理
                  <!-- Tooltip -->
                  <div class="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 w-max px-3 py-1.5 bg-gray-800 text-white text-xs rounded-lg opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none shadow-xl z-20">
                    <div class="font-mono">admin / 123456</div>
                    <div class="absolute top-full left-1/2 -translate-x-1/2 border-4 border-transparent border-t-gray-800"></div>
                  </div>
                </button>
                <button 
                  @click="fastLogin('RESIDENT')"
                  class="group relative text-xs py-2 rounded-lg border border-emerald-100 bg-emerald-50 text-emerald-600 hover:bg-emerald-100 transition-colors font-medium flex items-center justify-center gap-1"
                >
                  🏠 居民
                  <!-- Tooltip -->
                  <div class="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 w-max px-3 py-1.5 bg-gray-800 text-white text-xs rounded-lg opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none shadow-xl z-20">
                     <div class="font-mono">resident1 / 123456</div>
                     <div class="absolute top-full left-1/2 -translate-x-1/2 border-4 border-transparent border-t-gray-800"></div>
                  </div>
                </button>
                <button 
                  @click="fastLogin('PROVIDER')"
                  class="group relative text-xs py-2 rounded-lg border border-blue-100 bg-blue-50 text-blue-600 hover:bg-blue-100 transition-colors font-medium flex items-center justify-center gap-1"
                >
                  🔧 维修
                  <!-- Tooltip -->
                  <div class="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 w-max px-3 py-1.5 bg-gray-800 text-white text-xs rounded-lg opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none shadow-xl z-20">
                     <div class="font-mono">provider1 / 123456</div>
                     <div class="absolute top-full left-1/2 -translate-x-1/2 border-4 border-transparent border-t-gray-800"></div>
                  </div>
                </button>
              </div>
            </div>
          </div>

          <div class="mt-8 text-center text-sm text-gray-500">
            还没有账号? 
            <router-link to="/register" class="text-indigo-600 font-semibold hover:text-indigo-700 hover:underline">
              注册新账号
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
