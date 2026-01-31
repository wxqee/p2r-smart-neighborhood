<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLoggedIn = ref(false)

// Check login status on route change
watch(() => router.currentRoute.value, () => {
  isLoggedIn.value = !!localStorage.getItem('token')
})

const logout = () => {
  localStorage.clear()
  isLoggedIn.value = false
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen flex flex-col bg-slate-50 font-sans">
    <!-- Sticky Glassmorphism Header -->
    <header class="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-slate-200 shadow-sm">
      <div class="container mx-auto px-6 py-4 flex justify-between items-center">
        <div class="flex items-center gap-8">
          <h1 class="text-xl font-bold bg-gradient-to-r from-indigo-600 to-violet-600 bg-clip-text text-transparent">
            智慧社区 505
          </h1>
          <nav class="flex gap-6 text-sm font-medium">
            <router-link 
              to="/announcements" 
              class="text-slate-600 hover:text-indigo-600 transition-colors"
              active-class="text-indigo-600 font-semibold"
            >
              社区公告
            </router-link>
            <router-link 
              to="/repairs" 
              class="text-slate-600 hover:text-indigo-600 transition-colors"
              active-class="text-indigo-600 font-semibold"
            >
              报修服务
            </router-link>
          </nav>
        </div>
        <div>
          <button 
            v-if="isLoggedIn"
            @click="logout" 
            class="text-sm px-4 py-2 rounded-full text-slate-600 hover:bg-red-50 hover:text-red-600 transition-all font-medium"
          >
            退出登录
          </button>
        </div>
      </div>
    </header>

    <!-- Main Content Area -->
    <main class="flex-grow container mx-auto px-6 py-8">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- Simple Modern Footer -->
    <footer class="bg-white border-t border-slate-200 text-center py-6">
      <p class="text-sm text-slate-400">&copy; 2026 智慧社区. 追求卓越设计.</p>
    </footer>
  </div>
</template>

<style>
/* Simple fade transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
