import { createRouter, createWebHistory } from 'vue-router'
import { h } from 'vue'

const DummyComponent = { render: () => h('div', { style: 'padding: 20px; color: #666;' }, '功能页面开发中...') }

const routes = [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },

    {
        path: '/user',
        component: () => import('../views/layout/UserLayout.vue'),
        redirect: '/user/home',
        children: [
            { path: 'home', name: 'UserHome', component: () => import('../views/user/Home.vue') },
            { path: 'publish', name: 'UserPublish', component: () => import('../views/user/Publish.vue') },
            { path: 'cart', name: 'UserCart', component: () => import('../views/user/Cart.vue') },
            { path: 'product/:id', name: 'ProductDetail', component: () => import('../views/user/ProductDetail.vue') },
            { path: 'orders', name: 'UserOrders', component: () => import('../views/user/Orders.vue') },
            { path: 'profile', name: 'UserProfile', component: () => import('../views/user/Profile.vue') },
            { path: 'donation-transparency', name: 'DonationTransparency', component: () => import('../views/DonationTransparency.vue') },
            { path: 'points', name: 'UserPoints', component: DummyComponent }
        ]
    },

    {
        path: '/merchant',
        component: () => import('../views/layout/MerchantLayout.vue'),
        redirect: '/merchant/dashboard',
        children: [
            { path: 'dashboard', name: 'MerchantDashboard', component: () => import('../views/merchant/Dashboard.vue') },
            { path: 'products', name: 'MerchantProducts', component: () => import('../views/merchant/Products.vue') },
            { path: 'orders', name: 'MerchantOrders', component: () => import('../views/merchant/Orders.vue') },
            { path: 'donation-transparency', name: 'MerchantTransparency', component: () => import('../views/DonationTransparency.vue') },
            { path: 'exchange', name: 'MerchantExchange', component: DummyComponent },
            { path: 'messages', name: 'MerchantMessages', component: DummyComponent }
        ]
    },

    {
        path: '/admin',
        component: () => import('../views/layout/AdminLayout.vue'),
        redirect: '/admin/dashboard',
        children: [
            { path: 'dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue') },
            { path: 'audit', name: 'AdminAudit', component: () => import('../views/admin/Audit.vue') },
            { path: 'supervision', name: 'AdminSupervision', component: () => import('../views/admin/Supervision.vue') },
            { path: 'projects', name: 'AdminProjects', component: () => import('../views/admin/Projects.vue') },
            { path: 'disputes', name: 'AdminDisputes', component: () => import('../views/admin/Disputes.vue') },
            { path: 'announcements', name: 'AdminAnnouncements', component: DummyComponent },
            { path: 'inventory', name: 'AdminInventory', component: DummyComponent }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
