<template>
    <div class="Rests">
        <section class="section">
            <a-menu class="section-menu" v-model:selectedKeys="selectedKey" mode="inline" @click="MenuClick">
                <a-menu-item v-for="item in items" :key="item.key">
                    <component :is="item.icon"></component>
                    <span>{{ item.label }}</span>
                </a-menu-item>
            </a-menu>
            <a-layout-content class="section-content">
                <router-view></router-view>
            </a-layout-content>
        </section>
    </div>
</template>

<script setup>
import { useStore } from "@/store";
import { onMounted, ref } from "vue";

const router = useRouter();
const useState = useStore();
const selectedKey = ref([router.currentRoute.value.name]);
const items = ref([
    {
        icon: "AlignLeftOutlined",
        key: "CheckinonattendanceCreate",
        label: "考勤打卡",
        title: "考勤打卡",
    },
    {
        icon: "AlignLeftOutlined",
        key: "CheckinonattendanceList",
        label: "考勤打卡列表",
        title: "考勤打卡列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "AttendanceExceptionList",
        label: "我的异常考勤",
        title: "我的异常考勤",
    },
    {
        icon: "AlignLeftOutlined",
        key: "OvertimeCreate",
        label: "加班申请",
        title: "加班申请",
    },
    {
        icon: "AlignLeftOutlined",
        key: "OvertimeList",
        label: "我的加班",
        title: "我的加班",
    },
    {
        icon: "AlignLeftOutlined",
        key: "LeaverequestCreate",
        label: "请假申请",
        title: "请假申请",
    },
    {
        icon: "AlignLeftOutlined",
        key: "LeaverequestList",
        label: "请假申请列表",
        title: "请假申请列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "TaskviewList",
        label: "任务查看列表",
        title: "任务查看列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "FundapplicationCreate",
        label: "出差申请",
        title: "出差申请",
    },
    {
        icon: "AlignLeftOutlined",
        key: "FundapplicationList",
        label: "出差申请列表",
        title: "出差申请列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "ClaimsCreate",
        label: "报销申请",
        title: "报销申请",
    },
    {
        icon: "AlignLeftOutlined",
        key: "ClaimsList",
        label: "报销申请列表",
        title: "报销申请列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "ClaimforsubsidyCreate",
        label: "补助申请",
        title: "补助申请",
    },
    {
        icon: "AlignLeftOutlined",
        key: "ClaimforsubsidyList",
        label: "补助申请列表",
        title: "补助申请列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "SalarycheckList",
        label: "薪资查看列表",
        title: "薪资查看列表",
    },
    {
        icon: "AlignLeftOutlined",
        key: "PerformancePlanList",
        label: "我的绩效计划",
        title: "我的绩效计划",
    },
    {
        icon: "AlignLeftOutlined",
        key: "PerformanceEvaluationList",
        label: "我的绩效结果",
        title: "我的绩效结果",
    },
]);

const MenuClick = ({ key }) => {
    router.push({
        name: key,
    });
};

watchEffect(() => {
    selectedKey.value = [router.currentRoute.value.name];
});

onMounted(() => {
    DisLogin();
});

const DisLogin = async () => {
    const resultRes = await useState.IsLogin();
    if (!resultRes) {
        return router.push("/login");
    }
};
</script>

<style lang="scss" scoped>
.Rests {
    width: 100%;
    height: 100%;
    background-color: #f8f9fa;
    min-height: 500px;

    .section {
        width: 100%;
        max-width: 1600px;
        height: 100%;
        margin: 0 auto;
        padding: 20px;
        box-sizing: border-box;
        display: flex;
        gap: 20px;

        &-menu {
            width: 200px;
            background: #fff;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
            overflow: hidden;
            transition: all 0.3s ease-in-out;

            &:hover {
                box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
            }

            .ant-menu-item {
                transition: all 0.3s ease-in-out;
                padding: 12px 24px;
                height: auto;
                line-height: normal;

                &:hover {
                    background-color: rgba(173, 88, 235, 0.05);
                }
            }
        }

        &-content {
            flex: 1;
            background: #fff;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
            padding: 20px;
            box-sizing: border-box;
            transition: all 0.3s ease-in-out;

            &:hover {
                box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
            }
        }

        :deep(.ant-menu-light) {
            .ant-menu-item-selected {
                background: all.$mainOperaBack !important;
                color: all.$mainOperaColor !important;
            }
        }
    }
}

@media (max-width: 768px) {
    .Rests {
        .section {
            flex-direction: column;
            padding: 10px;

            &-menu {
                width: 100%;
                margin-bottom: 16px;
            }

            &-content {
                padding: 16px;
            }
        }
    }
}
</style>
