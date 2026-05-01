import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/resumes'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      name: 'Main', // 加个名字
      component: () => import('../layouts/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: 'resumes',
          name: 'ResumeList',
          component: () => import('../views/ResumeList.vue')
        },
        {
          path: 'resumes/:id',
          name: 'ResumeDetail',
          component: () => import('../views/ResumeDetail.vue')
        },
        {
          path: 'interviews',
          name: 'InterviewList',
          component: () => import('../views/InterviewList.vue')
        },
        {
          path: 'interview/new',
          name: 'InterviewChat',
          component: () => import('../views/InterviewChat.vue')
        },
        {
          path: 'interviews/:sessionId/questions/:questionId',
          name: 'QuestionDetail',
          component: () => import('../views/QuestionDetail.vue')
        },
        {
          path: 'interviews/:sessionId',
          name: 'InterviewDetail',
          component: () => import('../views/InterviewDetail.vue')
        },

        {
          path: 'knowledge-base',
          name: 'KnowledgeBase',
          component: () => import('../views/KnowledgeBase.vue')
        },
        {
          path: 'knowledge-base/list',
          name: 'KnowledgeBaseList',
          component: () => import('../views/KnowledgeBaseList.vue')
        },
        {
          path: 'knowledge-base/:id',
          name: 'KnowledgeBaseDetail',
          component: () => import('../views/KnowledgeBaseDetail.vue')
        },
        {
          path: 'rag-debug',
          name: 'RagDebug',
          component: () => import('../views/RagDebug.vue')
        }
      ]
    }
  ]
})

// router.beforeEach((to, from, next) => {
//   const userStore = useUserStore()
//   console.log("路由变化:", from.path, "->", to.path)
//   console.log("匹配到的组件:", to.matched.map(r => r.name))
//   if (to.meta.requiresAuth !== false && !userStore.isLoggedIn) {
//     next('/login')
//   } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
//     next('/resumes')
//   } else {
//     console.log("结果: 放行 (next)")
//     next()
//   }
// })
// 推荐写法：去掉 next，直接 return
router.beforeEach(async (to, from) => {
  const userStore = useUserStore()
  
  console.log("路由变化:", from.path, "->", to.path)
  console.log("匹配到的组件:", to.matched.map(r => r.name))

  // 1. 处理重定向
  if (to.meta.requiresAuth !== false && !userStore.isLoggedIn) {
    console.log("结果: 重定向到 Login")
    return '/login'
  }
  
  if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    console.log("结果: 重定向到 Resumes")
    return '/resumes'
  }

  // 2. 最后必须 return true 代表放行
  console.log("结果: 放行")
  return true 
})


export default router
