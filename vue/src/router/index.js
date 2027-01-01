import { createRouter, createWebHashHistory } from 'vue-router';
import NProgress from 'nprogress';
import { useStore } from '@/store';
const routes = [
    {
        path: '/',
        redirect: '/index',
    },
    {
        path: '/home',
        name: 'Home',
        redirect: '/register',
        component: () => import('@/views/Home/index.vue'),
        children: [
            {
                path: '/index',
                name: 'Index',
                component: () => import('@/views/Index/index.vue'),
            },
            {
                path: '/zhiNengDaYi',
                name: 'ZhiNengDaYi',
                component: () => import('@/views/ZhiNengDaYi/index.vue'),
            },
            {
                path: '/login',
                name: 'Login',
                component: () => import('@/views/Login/index.vue'),
            },
            {
                path: '/register',
                name: 'Register',
                component: () => import('@/views/Register/index.vue'),
            },
            {
                path: '/announcement',
                name: 'Announcement',
                component: () => import('@/views/Announcement/index.vue'),
            },
            {
                path: '/announcementDetails',
                name: 'AnnouncementDetails',
                component: () => import('@/views/AnnouncementDetails/index.vue'),
            },
            {
                path: '/abouts',
                name: 'Abouts',
                component: () => import('@/views/Abouts/index.vue'),
            },

            {
                path: '/myProfile',
                name: 'MyProfile',
                redirect: '/personal',
                component: () => import('@/views/MyProfile/index.vue'),
                children: [
                    {
                        path: '/personal',
                        name: 'Personal',
                        component: () => import('@/views/MyProfile/Personal/index.vue'),
                    },
                    {
                        path: '/changePassword',
                        name: 'ChangePassword',
                        component: () => import('@/views/MyProfile/ChangePassword/index.vue'),
                    },
                ],
            },

            {
                path: '/customerService',
                name: 'CustomerService',
                meta: {
                    title: '客服',
                },
                component: () => import('@/views/CustomerService/index.vue'),
            },

            {
                path: '/rests',
                name: 'Rests',
                component: () => import('@/views/Pages/Rests/index.vue'),
                redirect: 'checkinonattendanceList',
                children: [
                    {
                        path: '/checkinonattendanceCreate',
                        name: 'CheckinonattendanceCreate',
                        component: () => import('@/views/Pages/Rests/CheckinonattendanceCreate/index.vue'),
                    },
                    {
                        path: '/checkinonattendanceList',
                        name: 'CheckinonattendanceList',
                        component: () => import('@/views/Pages/Rests/CheckinonattendanceList/index.vue'),
                    },
                    {
                        path: '/attendanceExceptionList',
                        name: 'AttendanceExceptionList',
                        component: () => import('@/views/Pages/Rests/AttendanceExceptionList/index.vue'),
                    },
                    {
                        path: '/overtimeCreate',
                        name: 'OvertimeCreate',
                        component: () => import('@/views/Pages/Rests/OvertimeCreate/index.vue'),
                    },
                    {
                        path: '/overtimeList',
                        name: 'OvertimeList',
                        component: () => import('@/views/Pages/Rests/OvertimeList/index.vue'),
                    },
                    {
                        path: '/leaverequestCreate',
                        name: 'LeaverequestCreate',
                        component: () => import('@/views/Pages/Rests/LeaverequestCreate/index.vue'),
                    },
                    {
                        path: '/leaverequestList',
                        name: 'LeaverequestList',
                        component: () => import('@/views/Pages/Rests/LeaverequestList/index.vue'),
                    },
                    {
                        path: '/taskviewCreate',
                        name: 'TaskviewCreate',
                        component: () => import('@/views/Pages/Rests/TaskviewCreate/index.vue'),
                    },
                    {
                        path: '/taskviewList',
                        name: 'TaskviewList',
                        component: () => import('@/views/Pages/Rests/TaskviewList/index.vue'),
                    },
                    {
                        path: '/personnelrecruitmentCreate',
                        name: 'PersonnelrecruitmentCreate',
                        component: () => import('@/views/Pages/Rests/PersonnelrecruitmentCreate/index.vue'),
                    },
                    {
                        path: '/personnelrecruitmentList',
                        name: 'PersonnelrecruitmentList',
                        component: () => import('@/views/Pages/Rests/PersonnelrecruitmentList/index.vue'),
                    },
                    {
                        path: '/fundapplicationCreate',
                        name: 'FundapplicationCreate',
                        component: () => import('@/views/Pages/Rests/FundapplicationCreate/index.vue'),
                    },
                    {
                        path: '/fundapplicationList',
                        name: 'FundapplicationList',
                        component: () => import('@/views/Pages/Rests/FundapplicationList/index.vue'),
                    },
                    {
                        path: '/claimsCreate',
                        name: 'ClaimsCreate',
                        component: () => import('@/views/Pages/Rests/ClaimsCreate/index.vue'),
                    },
                    {
                        path: '/claimsList',
                        name: 'ClaimsList',
                        component: () => import('@/views/Pages/Rests/ClaimsList/index.vue'),
                    },
                    {
                        path: '/claimforsubsidyCreate',
                        name: 'ClaimforsubsidyCreate',
                        component: () => import('@/views/Pages/Rests/ClaimforsubsidyCreate/index.vue'),
                    },
                    {
                        path: '/claimforsubsidyList',
                        name: 'ClaimforsubsidyList',
                        component: () => import('@/views/Pages/Rests/ClaimforsubsidyList/index.vue'),
                    },
                    {
                        path: '/salarycheckCreate',
                        name: 'SalarycheckCreate',
                        component: () => import('@/views/Pages/Rests/SalarycheckCreate/index.vue'),
                    },
                    {
                        path: '/salarycheckList',
                        name: 'SalarycheckList',
                        component: () => import('@/views/Pages/Rests/SalarycheckList/index.vue'),
                    },
                    {
                        path: '/performancePlanList',
                        name: 'PerformancePlanList',
                        component: () => import('@/views/Pages/Rests/PerformancePlanList/index.vue'),
                    },
                    {
                        path: '/performanceEvaluationList',
                        name: 'PerformanceEvaluationList',
                        component: () => import('@/views/Pages/Rests/PerformanceEvaluationList/index.vue'),
                    },
                ],
            },
        ],
    },
];
const router = createRouter({
    history: createWebHashHistory(),
    routes,
});
const isProtectedFrontRoute = (to) =>
    to.matched.some((record) => ['MyProfile', 'Rests'].includes(record.name));
// 全局守卫 路由进入前
router.beforeEach(async (to, from, next) => {
    const useState = useStore();
    NProgress.start();
    const resultFlag = await useState.IsLogin();
    if (resultFlag) {
        useState.OnlineSocket(useState.$state.userid);
        next();
        return;
    }
    if (isProtectedFrontRoute(to)) {
        next({ name: 'Login' });
        return;
    }
    next();
});
// 全局守卫 路由离开
router.afterEach((_to) => {
    const useState = useStore();
    useState.SetOnlineServiceIsShow(false);
    NProgress.done();
});
export default router;
