<template>
    <div class="ListTemplate" ref="contentRef">
        <div class="search-area">
            <a-form ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item label="计划名称" name="planname">
                    <a-input v-model:value="formSearch.planname" placeholder="请输入计划名称" allow-clear />
                </a-form-item>
                <a-form-item label="考核年度" name="planyear">
                    <a-input v-model:value="formSearch.planyear" placeholder="请输入考核年度" allow-clear />
                </a-form-item>
                <a-form-item label="考核季度" name="planquarter">
                    <a-select v-model:value="formSearch.planquarter" placeholder="请选择考核季度" style="width: 160px" allow-clear>
                        <a-select-option value="Q1">Q1</a-select-option>
                        <a-select-option value="Q2">Q2</a-select-option>
                        <a-select-option value="Q3">Q3</a-select-option>
                        <a-select-option value="Q4">Q4</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item label="计划状态" name="status">
                    <a-select v-model:value="formSearch.status" placeholder="请选择计划状态" style="width: 160px" allow-clear>
                        <a-select-option value="草稿">草稿</a-select-option>
                        <a-select-option value="已确认">已确认</a-select-option>
                        <a-select-option value="进行中">进行中</a-select-option>
                        <a-select-option value="已完成">已完成</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" class="mainOpera" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="table-area">
            <a-table
                rowKey="id"
                :scroll="{ x: `calc(${tableWidth}px)` }"
                :dataSource="dataSource"
                :columns="columns"
                :pagination="pagination"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="getPlanStatusColor(record.status)">
                            {{ record.status || "-" }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'employeeconfirm'">
                        <a-tag :color="record.employeeconfirm === '是' ? 'green' : 'orange'">
                            {{ record.employeeconfirm || "否" }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'managerconfirm'">
                        <a-tag :color="record.managerconfirm === '是' ? 'green' : 'orange'">
                            {{ record.managerconfirm || "否" }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-popconfirm
                                v-if="record.employeeconfirm !== '是'"
                                title="确认后将进入绩效执行流程，是否确认该计划？"
                                ok-text="确认"
                                cancel-text="取消"
                                @confirm="ConfirmPlan(record)"
                            >
                                <a-button type="link">确认计划</a-button>
                            </a-popconfirm>
                            <a-button v-else type="link" disabled>已确认</a-button>
                            <a-button type="text" @click="OpenDetails(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="detailVisible" :width="620" title="绩效计划详情" placement="right">
            <a-form layout="vertical" :model="detailState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="计划名称"><p>{{ detailState.planname || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="员工姓名"><p>{{ detailState.username || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="考核年度"><p>{{ detailState.planyear || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="考核季度"><p>{{ detailState.planquarter || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="开始日期"><p>{{ detailState.startdate || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="结束日期"><p>{{ detailState.enddate || "-" }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="绩效指标"><p>{{ detailState.indicatornames || "-" }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="工作目标"><p>{{ detailState.workobjective || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="目标值"><p>{{ detailState.targetvalue || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="权重分配"><p>{{ detailState.weightallocation || "-" }}</p></a-form-item></a-col>
                    <a-col :span="8">
                        <a-form-item label="计划状态">
                            <a-tag :color="getPlanStatusColor(detailState.status)">{{ detailState.status || "-" }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="员工确认">
                            <a-tag :color="detailState.employeeconfirm === '是' ? 'green' : 'orange'">{{ detailState.employeeconfirm || "否" }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="8">
                        <a-form-item label="管理确认">
                            <a-tag :color="detailState.managerconfirm === '是' ? 'green' : 'orange'">{{ detailState.managerconfirm || "否" }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="12"><a-form-item label="制定人"><p>{{ detailState.addusername || "-" }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="创建时间"><p>{{ detailState.addtime || "-" }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from "ant-design-vue";
import { POST } from "@/utils/axios";
import { columns } from "./index";
import { useStore } from "@/store";

const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const detailVisible = ref(false);
const detailState = reactive({});
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: "id",
});

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const FinishSearch = () => {
    requireParams.page = 1;
    GetData();
};

const ResetSearch = () => {
    formSearchRef.value?.resetFields();
    requireParams.page = 1;
    GetData();
};

const GetData = async () => {
    try {
        const { code, data, msg } = await POST("/performanceplan/page", Object.assign({}, requireParams, formSearch, {
            userid: useState.$state.userid,
        }));
        if (code != 0) {
            return message.error(msg || "获取绩效计划失败");
        }
        dataSource.value = Array.isArray(data?.list) ? data.list : [];
        requireParams.total = Number(data?.total || 0);
    } catch (error) {
        message.error("获取绩效计划失败，请稍后重试");
    }
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const ConfirmPlan = async (record) => {
    const { code, msg } = await POST("/performanceplan/confirm", { id: record.id });
    if (code != 0) {
        return message.error(msg || "确认计划失败");
    }
    message.success("计划确认成功");
    GetData();
};

const OpenDetails = (record) => {
    detailVisible.value = true;
    Object.keys(detailState).forEach((key) => delete detailState[key]);
    Object.assign(detailState, record);
};

const getPlanStatusColor = (status) => {
    if (status === "进行中") return "processing";
    if (status === "已完成") return "green";
    if (status === "已确认") return "blue";
    return "default";
};

onMounted(() => {
    GetData();
});

const contentRef = ref(null);
const tableWidth = ref(1200);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth || 1200;
    }
});
</script>

<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    box-sizing: border-box;

    .search-area {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        padding: 20px;
        margin-bottom: 16px;
    }

    .table-area {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        overflow: hidden;

        :deep(.ant-table-pagination) {
            margin: 16px;
        }
    }

    :deep(.mainOpera) {
        background: all.$mainOperaBack !important;
        color: all.$mainOperaColor !important;
    }
}
</style>
