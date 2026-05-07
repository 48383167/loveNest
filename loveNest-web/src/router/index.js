import Vue from 'vue'
import VueRouter from 'vue-router'
import { getAccessToken } from '@/utils/auth'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/share/:token',
    name: 'ShareView',
    component: () => import('@/views/share/ShareView.vue'),
    meta: { title: '恋爱回忆' }
  },
  {
    path: '/',
    component: () => import('@/components/common/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/Dashboard.vue'),
        meta: { title: '恋爱小屋' }
      },
      {
        path: 'timeline',
        name: 'Timeline',
        component: () => import('@/views/timeline/Timeline.vue'),
        meta: { title: '时光轴' }
      },
      {
        path: 'moments',
        name: 'Moments',
        component: () => import('@/views/moments/MomentList.vue'),
        meta: { title: '恋爱瞬间' }
      },
      {
        path: 'moments/create',
        name: 'MomentCreate',
        component: () => import('@/views/moments/MomentCreate.vue'),
        meta: { title: '记录瞬间' }
      },
      {
        path: 'letters',
        name: 'Letters',
        component: () => import('@/views/letters/LetterList.vue'),
        meta: { title: '情书' }
      },
      {
        path: 'letters/write',
        name: 'LetterWrite',
        component: () => import('@/views/letters/LetterWrite.vue'),
        meta: { title: '写情书' }
      },
      {
        path: 'album',
        name: 'Album',
        component: () => import('@/views/album/AlbumList.vue'),
        meta: { title: '相册' }
      },
      {
        path: 'map',
        name: 'LoveMap',
        component: () => import('@/views/map/LoveMap.vue'),
        meta: { title: '恋爱地图' }
      },
      {
        path: 'wishes',
        name: 'Wishes',
        component: () => import('@/views/wishes/WishList.vue'),
        meta: { title: '心愿清单' }
      },
      {
        path: 'capsule',
        name: 'Capsule',
        component: () => import('@/views/capsule/CapsuleList.vue'),
        meta: { title: '时间胶囊' }
      },
      {
        path: 'diary',
        name: 'Diary',
        component: () => import('@/views/diary/DiaryList.vue'),
        meta: { title: '恋爱日记' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/settings/Settings.vue'),
        meta: { title: '设置' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - Love Nest' : 'Love Nest'
  const isPublic = to.path === '/login' || to.path === '/register' || to.path.startsWith('/share')
  const isLoggedIn = getAccessToken()

  if (!isPublic && !isLoggedIn) {
    next('/login')
  } else if (isPublic && isLoggedIn && !to.path.startsWith('/share')) {
    next('/home')
  } else {
    next()
  }
})

export default router
