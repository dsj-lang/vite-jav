import { createRouter, createWebHistory } from 'vue-router'
import BigScreen from '../views/BigScreen.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import DataStatistics from '../views/admin/DataStatistics.vue'
import SiteManagement from '../views/admin/SiteManagement.vue'
import PersonnelManagement from '../views/admin/PersonnelManagement.vue'

const routes = [
  {
    path: '/',
    name: 'screen',
    component: BigScreen,
    meta: { title: '数据大屏' },
  },
  {
    path: '/screen',
    redirect: '/',
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/statistics',
    children: [
      {
        path: 'statistics',
        name: 'statistics',
        component: DataStatistics,
        meta: { title: '数据统计' },
      },
      {
        path: 'sites',
        name: 'sites',
        component: SiteManagement,
        meta: { title: '站点管理' },
      },
      {
        path: 'personnel',
        name: 'personnel',
        component: PersonnelManagement,
        meta: { title: '人员管理' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 水库服务平台` : '水库服务平台'
})

export default router
