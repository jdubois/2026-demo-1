import { createRouter, createWebHistory } from 'vue-router'
import TicketBoardView from '../views/TicketBoardView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/tickets',
    },
    {
      path: '/tickets',
      name: 'tickets',
      component: TicketBoardView,
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/tickets',
    },
  ],
})

export default router
