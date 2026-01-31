import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Announcements from '../views/Announcements.vue'
import Repairs from '../views/Repairs.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/announcements' },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { path: '/announcements', component: Announcements },
    { path: '/repairs', component: Repairs }
  ]
})

export default router
