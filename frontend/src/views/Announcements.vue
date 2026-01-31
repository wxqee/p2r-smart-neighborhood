<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'

interface Announcement {
  id: number
  title: string
  content: string
  createdAt: string
}

const list = ref<Announcement[]>([])
const role = localStorage.getItem('role') || ''
const showForm = ref(false)
const form = ref({ title: '', content: '' })

const fetchList = async () => {
  try {
    const res = await axios.get('/api/announcements')
    list.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const submit = async () => {
  try {
    await axios.post('/api/announcements', form.value)
    showForm.value = false
    form.value = { title: '', content: '' }
    fetchList()
  } catch (e) {
    alert('发布失败')
  }
}

onMounted(fetchList)
</script>

<template>
  <div class="max-w-4xl mx-auto">
    <!-- Header Section -->
    <div class="flex justify-between items-end mb-8">
      <div>
        <h2 class="text-3xl font-bold text-gray-800">社区公告栏</h2>
        <p class="text-gray-500 mt-1">查看最新的通知和更新。</p>
      </div>
      <button 
        v-if="role === 'ADMIN'" 
        @click="showForm = !showForm" 
        class="bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2.5 rounded-full shadow-lg shadow-indigo-500/30 transition-all transform hover:-translate-y-0.5 font-medium flex items-center gap-2"
      >
        <span>{{ showForm ? '取消' : '发布公告' }}</span>
        <span v-if="!showForm" class="text-lg">+</span>
      </button>
    </div>

    <!-- Admin Form -->
    <transition name="fade">
      <div v-if="showForm" class="bg-white rounded-2xl shadow-xl p-6 mb-8 border border-indigo-100">
        <h3 class="font-bold text-gray-800 mb-4 text-lg">新公告</h3>
        <input 
            v-model="form.title" 
            placeholder="标题" 
            class="w-full mb-4 px-4 py-3 rounded-lg border border-gray-200 bg-gray-50 focus:bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition-all" 
        />
        <textarea 
            v-model="form.content" 
            placeholder="在此输入内容..." 
            rows="4"
            class="w-full mb-4 px-4 py-3 rounded-lg border border-gray-200 bg-gray-50 focus:bg-white focus:ring-2 focus:ring-indigo-500 outline-none transition-all"
        ></textarea>
        <div class="flex justify-end">
             <button @click="submit" class="bg-indigo-600 text-white px-6 py-2 rounded-lg font-medium hover:bg-indigo-700 transition">立即发布</button>
        </div>
      </div>
    </transition>

    <!-- Announcements Grid -->
    <div class="grid gap-6 md:grid-cols-2">
      <div v-for="item in list" :key="item.id" class="group bg-white rounded-2xl p-6 shadow-sm border border-gray-100 hover:shadow-xl hover:border-indigo-100 transition-all duration-300">
        <div class="flex items-start justify-between mb-4">
             <div class="h-10 w-10 rounded-full bg-indigo-50 flex items-center justify-center text-indigo-600">
                 📢
             </div>
             <span class="text-xs font-semibold text-gray-400 bg-gray-50 px-2 py-1 rounded-full">
                 {{ new Date(item.createdAt).toLocaleDateString() }}
             </span>
        </div>
        <h3 class="text-xl font-bold text-gray-800 mb-2 group-hover:text-indigo-600 transition-colors">{{ item.title }}</h3>
        <p class="text-gray-600 leading-relaxed">{{ item.content }}</p>
      </div>
    </div>
    
    <!-- Empty State -->
    <div v-if="list.length === 0" class="text-center py-20 text-gray-400">
        <p>暂无公告。</p>
    </div>
  </div>
</template>
