export const admin = [
    {
        path: '/personalCenter',
        name: 'PersonalCenter',
        meta: {
            title: '个人中心',
            isShow: true,
            icon: 'UserOutlined',
        },
    },
    {
        path: '/changePassword',
        name: 'ChangePassword',
        icon: 'SettingOutlined',
        meta: {
            title: '密码修改',
            isShow: false,
            icon: 'KeyOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/swiperManage',
        name: 'SwiperManage',
        icon: 'SettingOutlined',
        meta: {
            title: '轮播图列表',
            isShow: true,
            icon: 'PictureOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/aboutUs',
        name: 'AboutUs',
        icon: 'SettingOutlined',
        meta: {
            title: '关于我们',
            isShow: true,
            icon: 'ExclamationCircleOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/sysLogList',
        name: 'SysLogList',
        icon: 'FileSearchOutlined',
        meta: {
            title: '日志管理',
            isShow: true,
            icon: 'FileSearchOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/userList',
        name: 'UserList',
        icon: 'TeamOutlined',
        meta: {
            title: '用户编辑',
            isShow: true,
            icon: 'UserAddOutlined',
            parentTitle: '用户管理',
        },
    },
    // ====== 部门管理 ======
    {
        path: '/departmentCreate',
        name: 'DepartmentCreate',
        icon: 'ApartmentOutlined',
        meta: {
            title: '录入部门',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '部门管理',
        },
    },
    {
        path: '/departmentList',
        name: 'DepartmentList',
        icon: 'ApartmentOutlined',
        meta: {
            title: '部门列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '部门管理',
        },
    },
    // ====== 岗位分类管理 ======
    {
        path: '/postcategoriesCreate',
        name: 'PostcategoriesCreate',
        icon: 'TagsOutlined',
        meta: {
            title: '录入岗位分类',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '岗位分类管理',
        },
    },
    {
        path: '/postcategoriesList',
        name: 'PostcategoriesList',
        icon: 'TagsOutlined',
        meta: {
            title: '岗位分类列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '岗位分类管理',
        },
    },
    // ====== 员工异动管理 ======
    {
        path: '/employeeChangeCreate',
        name: 'EmployeeChangeCreate',
        icon: 'SwapOutlined',
        meta: {
            title: '录入员工异动',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '员工异动管理',
        },
    },
    {
        path: '/employeeChangeList',
        name: 'EmployeeChangeList',
        icon: 'SwapOutlined',
        meta: {
            title: '异动列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '员工异动管理',
        },
    },
    {
        path: '/announcementCreate',
        name: 'AnnouncementCreate',
        icon: 'SoundOutlined',
        meta: {
            title: '发布公告',
            isShow: true,
            parentTitle: '公告管理',
            icon: 'SoundOutlined',
        },
    },
    {
        path: '/announcementList',
        name: 'AnnouncementList',
        icon: 'SoundOutlined',
        meta: {
            title: '公告列表',
            isShow: true,
            icon: 'SoundOutlined',
            parentTitle: '公告管理',
        },
    },
    // {
    //     path: '/checkinonattendanceCreate',
    //     name: 'CheckinonattendanceCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入考勤打卡',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '考勤打卡管理',
    //     },
    //     configName: 'issue',
    // },
    {
        path: '/checkinonattendanceList',
        name: 'CheckinonattendanceList',
        icon: 'BarsOutlined',
        meta: {
            title: '考勤打卡列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '考勤打卡管理',
        },
    },
    {
        path: '/attendanceRuleList',
        name: 'AttendanceRuleList',
        icon: 'ScheduleOutlined',
        meta: {
            title: '考勤规则设置',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '考勤打卡管理',
        },
    },
    {
        path: '/attendanceExceptionList',
        name: 'AttendanceExceptionList',
        icon: 'ExceptionOutlined',
        meta: {
            title: '异常考勤对账',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '考勤打卡管理',
        },
    },
    // {
    //     path: '/leaverequestCreate',
    //     name: 'LeaverequestCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入请假申请',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '请假申请管理',
    //     },
    //     configName: 'issue',
    // },
    {
        path: '/leaverequestList',
        name: 'LeaverequestList',
        icon: 'BarsOutlined',
        meta: {
            title: '请假申请列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '请假申请管理',
        },
    },
    {
        path: '/taskviewCreate',
        name: 'TaskviewCreate',
        icon: 'BarsOutlined',
        meta: {
            title: '录入任务查看',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '任务查看管理',
        },
        configName: 'inform',
    },
    {
        path: '/taskviewList',
        name: 'TaskviewList',
        icon: 'BarsOutlined',
        meta: {
            title: '任务查看列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '任务查看管理',
        },
    },
    // {
    //     path: '/personnelrecruitmentCreate',
    //     name: 'PersonnelrecruitmentCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入人员招聘',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '人员招聘管理',
    //     },
    //     configName: 'issue',
    // },
    // {
    //     path: '/personnelrecruitmentList',
    //     name: 'PersonnelrecruitmentList',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '人员招聘列表',
    //         isShow: true,
    //         icon: 'MenuOutlined',
    //         parentTitle: '人员招聘管理',
    //     },
    // },
    // {
    //     path: '/fundapplicationCreate',
    //     name: 'FundapplicationCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入出差申请',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '出差申请管理',
    //     },
    //     configName: 'issue',
    // },
    {
        path: '/fundapplicationList',
        name: 'FundapplicationList',
        icon: 'BarsOutlined',
        meta: {
            title: '出差申请列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '出差申请管理',
        },
    },
    // {
    //     path: '/claimsCreate',
    //     name: 'ClaimsCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入报销申请',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '报销申请管理',
    //     },
    //     configName: 'issue',
    // },
    {
        path: '/claimsList',
        name: 'ClaimsList',
        icon: 'BarsOutlined',
        meta: {
            title: '报销申请列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '报销申请管理',
        },
    },
    // {
    //     path: '/claimforsubsidyCreate',
    //     name: 'ClaimforsubsidyCreate',
    //     icon: 'BarsOutlined',
    //     meta: {
    //         title: '录入补助申领',
    //         isShow: true,
    //         icon: 'PlusOutlined',
    //         parentTitle: '补助申领管理',
    //     },
    //     configName: 'issue',
    // },
    {
        path: '/claimforsubsidyList',
        name: 'ClaimforsubsidyList',
        icon: 'BarsOutlined',
        meta: {
            title: '补助申领列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '补助申领管理',
        },
    },
    {
        path: '/salarycheckCreate',
        name: 'SalarycheckCreate',
        icon: 'BarsOutlined',
        meta: {
            title: '录入薪资查看',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '薪资查看管理',
        },
        configName: 'inform',
    },
    {
        path: '/salarycheckList',
        name: 'SalarycheckList',
        icon: 'BarsOutlined',
        meta: {
            title: '薪资查看列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '薪资查看管理',
        },
    },
    {
        path: '/visualization',
        name: 'Visualization',
        icon: 'BarChartOutlined',
        meta: {
            title: '可视化',
            isShow: true,
            icon: 'BarChartOutlined',
            parentTitle: '可视化',
        },
    },
    {
        path: '/performanceIndicatorList',
        name: 'PerformanceIndicatorList',
        icon: 'DashboardOutlined',
        meta: {
            title: '绩效指标管理',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '绩效管理',
        },
    },
    {
        path: '/performancePlanList',
        name: 'PerformancePlanList',
        icon: 'DashboardOutlined',
        meta: {
            title: '绩效计划管理',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '绩效管理',
        },
    },
    {
        path: '/performanceEvaluationList',
        name: 'PerformanceEvaluationList',
        icon: 'DashboardOutlined',
        meta: {
            title: '绩效评估管理',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '绩效管理',
        },
    },
    {
        path: '/customerService',
        name: 'CustomerService',
        icon: 'CommentOutlined',
        meta: {
            title: '在线沟通',
            isShow: true,
            icon: 'CommentOutlined',
            parentTitle: '在线沟通管理',
        },
    },
    {
        path: '/overtimeList',
        name: 'OvertimeList',
        icon: 'ScheduleOutlined',
        meta: {
            title: '加班申请审核',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '考勤打卡管理',
        },
    },
];

const systemRoutes = new Set(['SwiperManage', 'AboutUs', 'SysLogList', 'AnnouncementCreate', 'AnnouncementList']);
const accountRoute = {
    path: '/accountList',
    name: 'AccountList',
    meta: { title: '账号与角色', isShow: true, icon: 'TeamOutlined', parentTitle: '系统管理' },
};

export default {
    ADMIN: [accountRoute, ...admin.filter(route => systemRoutes.has(route.name)
        || ['PersonalCenter', 'ChangePassword', 'UserList', 'DepartmentList', 'PostcategoriesList',
            'EmployeeChangeList', 'CheckinonattendanceList', 'AttendanceRuleList', 'AttendanceExceptionList',
            'LeaverequestList', 'TaskviewList', 'FundapplicationList', 'ClaimsList', 'ClaimforsubsidyList',
            'SalarycheckList', 'Visualization', 'PerformanceIndicatorList', 'PerformancePlanList',
            'PerformanceEvaluationList', 'OvertimeList'].includes(route.name))],
    HR: admin.filter(route => !systemRoutes.has(route.name)),
    DEPT_MANAGER: admin.filter((route) =>
        [
            'PersonalCenter',
            'ChangePassword',
            'UserList',
            'AttendanceExceptionList',
            'LeaverequestList',
            'TaskviewCreate',
            'TaskviewList',
            'FundapplicationList',
            'ClaimsList',
            'ClaimforsubsidyList',
            'OvertimeList',
            'PerformancePlanList',
            'PerformanceEvaluationList',
        ].includes(route.name)
    ),
};
