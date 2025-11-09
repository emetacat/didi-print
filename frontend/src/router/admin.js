import { createRouter, createWebHistory } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: { name: 'admin-login' }
    },
    {
      path: '/admin.html',
      redirect: { name: 'admin-login' }
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      component: () => import('@/views/admin/AdminLoginView.vue'),
      meta: { guestOnly: true }
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresRole: 'admin' },
      children: [
        {
          path: '',
          name: 'admin-dashboard',
          component: () => import('@/views/admin/AdminDashboardView.vue')
        },
        {
          path: 'orders',
          name: 'admin-orders',
          component: () => import('@/views/admin/AdminOrdersView.vue')
        },
        {
          path: 'orders/:id',
          name: 'admin-order-detail',
          component: () => import('@/views/admin/AdminOrderDetailView.vue'),
          props: true
        },
        {
          path: 'printers',
          name: 'admin-printers',
          component: () => import('@/views/admin/AdminPrintersView.vue')
        },
        {
          path: 'owners',
          name: 'admin-owners',
          component: () => import('@/views/admin/AdminOwnersView.vue')
        },
        {
          path: 'dormitories',
          name: 'admin-dormitories',
          component: () => import('@/views/admin/AdminDormitoriesView.vue')
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue')
    }
  ],
  scrollBehavior() {
    return { top: 0 };
  }
});

router.beforeEach((to, from, next) => {
  const session = useSessionStore();
  const requiredRole = to.meta?.requiresRole;

  if (requiredRole) {
    if (!session.isAuthenticated || session.role !== requiredRole) {
      if (requiredRole === 'admin') {
        return next({ name: 'admin-login', query: { redirect: to.fullPath } });
      }
      return next({ name: 'admin-dashboard' });
    }
  }

  if (to.meta?.guestOnly && session.isAuthenticated) {
    if (session.role === 'admin') {
      return next({ name: 'admin-dashboard' });
    }
  }

  return next();
});

export default router;
