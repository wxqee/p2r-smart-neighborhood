<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'

interface Repair {
  id: number
  username: string
  description: string
  status: string
  createdAt: string
}

const list = ref<Repair[]>([])
const role = localStorage.getItem('role') || ''
const userId = localStorage.getItem('userId') || ''

const showForm = ref(false)
const description = ref('')
const activeTab = ref('ALL')

const tabs = [
    { id: 'ALL', label: '全部' },
    { id: 'PENDING', label: '待处理' },
    { id: 'IN_PROGRESS', label: '处理中' },
    { id: 'COMPLETED', label: '已完成' }
]

const filteredList = computed(() => {
    if (activeTab.value === 'ALL') return list.value
    return list.value.filter(i => i.status === activeTab.value)
})

const fetchList = async () => {
  try {
    const params: any = { role }
    if (role === 'RESIDENT') params.userId = userId
    
    const res = await axios.get('/api/repairs', { params })
    list.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const submit = async () => {
  try {
    await axios.post('/api/repairs', { userId: parseInt(userId), description: description.value })
    showForm.value = false
    description.value = ''
    fetchList()
  } catch (e) {
    alert('提交失败')
  }
}

const updateStatus = async (id: number, status: string) => {
  try {
    await axios.put('/api/repairs', { id, status })
    fetchList()
  } catch (e) {
    alert('更新失败')
  }
}

onMounted(() => {
    fetchList();
})
</script>

<template>
  <div class="max-w-5xl mx-auto">
     <!-- Header -->
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-8">
      <div>
        <h2 class="text-3xl font-bold text-gray-800">报修服务</h2>
        <p class="text-gray-500 mt-1">提交和追踪您的报修请求。</p>
      </div>
      <button 
        v-if="role === 'RESIDENT'" 
        @click="showForm = !showForm" 
        class="bg-black text-white px-6 py-3 rounded-xl font-medium shadow-lg hover:shadow-xl hover:bg-gray-800 transition-all transform hover:-translate-y-0.5"
      >
        {{ showForm ? '取消' : '申请报修' }}
      </button>
    </div>

    <!-- Submission Form -->
    <transition name="fade">
      <div v-if="showForm" class="bg-gradient-to-r from-gray-900 to-gray-800 text-white rounded-2xl p-8 mb-8 shadow-2xl">
        <h3 class="font-bold text-xl mb-2">新报修请求</h3>
        <p class="text-gray-400 mb-6 text-sm">请详细描述问题以便我们尽快处理。</p>
        
        <textarea 
            v-model="description" 
            placeholder="例如: 厨房水龙头漏水..." 
            rows="3"
            class="w-full mb-4 px-4 py-3 rounded-xl text-gray-900 bg-white/10 border border-white/20 focus:bg-white focus:text-gray-900 focus:ring-0 outline-none transition-all placeholder:text-gray-500"
        ></textarea>
        <button @click="submit" class="bg-indigo-500 hover:bg-indigo-400 text-white px-6 py-2 rounded-lg font-semibold transition">提交申请</button>
      </div>
    </transition>

    <!-- Tabs -->
    <div class="flex gap-2 mb-6 overflow-x-auto pb-2">
        <button 
            v-for="tab in tabs" 
            :key="tab.id"
            @click="activeTab = tab.id"
            :class="[
                'px-4 py-2 rounded-full text-sm font-medium transition-all whitespace-nowrap',
                activeTab === tab.id 
                    ? 'bg-gray-900 text-white shadow-md' 
                    : 'bg-white text-gray-600 hover:bg-gray-100'
            ]"
        >
            {{ tab.label }}
        </button>
    </div>

    <!-- List -->
    <div class="space-y-4">
      <div v-for="item in filteredList" :key="item.id" class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 hover:shadow-md transition">
        
        <div class="flex-grow">
          <div class="flex items-center gap-3 mb-2">
            <span :class="{
              'bg-yellow-100 text-yellow-700': item.status === 'PENDING',
              'bg-blue-100 text-blue-700': item.status === 'IN_PROGRESS',
              'bg-green-100 text-green-700': item.status === 'COMPLETED'
            }" class="px-3 py-1 rounded-full text-xs font-bold tracking-wide">
                {{ item.status === 'PENDING' ? '待处理' : (item.status === 'IN_PROGRESS' ? '处理中' : '已完成') }}
            </span>
            <span class="text-sm text-gray-400">• {{ new Date(item.createdAt).toLocaleDateString() }}</span>
            <span class="text-xs font-mono text-gray-300">#{{ item.id }}</span>
          </div>
          <h4 class="font-medium text-gray-900 text-lg">{{ item.description }}</h4>
          <p class="text-sm text-gray-500 mt-1">申请人: <span class="font-medium text-gray-700">{{ item.username }}</span></p>
        </div>

        <!-- Actions -->
        <div v-if="(role === 'PROVIDER' || role === 'ADMIN') && item.status !== 'COMPLETED'" class="flex gap-3">
            <button 
                v-if="item.status === 'PENDING'" 
                @click="updateStatus(item.id, 'IN_PROGRESS')" 
                class="px-4 py-2 rounded-lg border border-blue-200 text-blue-600 font-medium hover:bg-blue-50 transition"
            >
                开始处理
            </button>
            <button 
                @click="updateStatus(item.id, 'COMPLETED')" 
                class="px-4 py-2 rounded-lg bg-green-600 text-white font-medium hover:bg-green-700 shadow-md shadow-green-500/20 transition"
            >
                标记完成
            </button>
        </div>
        
         <div v-else-if="item.status === 'COMPLETED'" class="text-green-600 font-medium flex items-center gap-1">
             <span class="text-xl">✓</span> 已解决
         </div>
      </div>
      
       <!-- Empty State -->
       <div v-if="filteredList.length === 0" class="text-center py-16 bg-white rounded-xl border border-dashed border-gray-200">
           <p class="text-gray-400">在此分类下暂无记录。</p>
       </div>
    </div>
  </div>
</template>
