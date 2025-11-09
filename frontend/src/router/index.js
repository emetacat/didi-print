import { createRouter, createWebHistory } from 'vue-router';
import { useSessionStore } from '@/stores/sessionStore';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/PublicLayout.vue'),
      children: [
        {
          path: '',
          name: 'main-home',
          component: () => import('@/views/public/MainLandingView.vue')
        }
      ]
    },
    {
      path: '/user',
      component: () => import('@/layouts/UserLayout.vue'),
      children: [
        {
          path: '',
          name: 'user-submit',
          component: () => import('@/views/user/UserSubmitView.vue')
        },
        {
          path: 'success/:orderId?',
          name: 'user-success',
          component: () => import('@/views/user/UserSuccessView.vue'),
          props: true
        }
      ]
    },
    {
      path: '/owner',
      component: () => import('@/layouts/OwnerLayout.vue'),
      children: [
        {
          path: 'login',
          name: 'owner-login',
          component: () => import('@/views/owner/OwnerLoginView.vue'),
          meta: { guestOnly: true }
        },
        {
          path: 'register',
          name: 'owner-register',
          component: () => import('@/views/owner/OwnerRegisterView.vue'),
          meta: { guestOnly: true }
        },
        {
          path: '',
          redirect: { name: 'owner-orders' }
        },
        {
          path: 'orders',
          name: 'owner-orders',
          component: () => import('@/views/owner/OwnerOrdersView.vue'),
          meta: { requiresRole: 'owner' }
        },
        {
          path: 'printers',
          name: 'owner-printers',
          component: () => import('@/views/owner/OwnerPrintersView.vue'),
          meta: { requiresRole: 'owner' }
        },
        {
          path: 'profile',
          name: 'owner-profile',
          component: () => import('@/views/owner/OwnerProfileView.vue'),
          meta: { requiresRole: 'owner' }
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
      if (requiredRole === 'owner') {
        return next({ name: 'owner-login', query: { redirect: to.fullPath } });
      }
      return next({ name: 'main-home' });
    }
  }

  if (to.meta?.guestOnly && session.isAuthenticated) {
    if (session.role === 'owner') {
      return next({ name: 'owner-orders' });
    }
  }

  return next();
});

export default router;
