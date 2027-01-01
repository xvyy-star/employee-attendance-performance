<template>
    <div class="SysLogList ListTemplate">
        <div class="topChunk">
            <a-form ref="formSearchRef" class="formSearch" layout="inline" :model="formSearch" @finish="FinishSearch">
                <a-form-item class="formSearch-item" label="操作用户" name="operationuser">
                    <a-input v-model:value="formSearch.operationuser" placeholder="请输入操作用户" style="width: 200px" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="操作模块" name="operationmodule">
                    <a-input v-model:value="formSearch.operationmodule" placeholder="请输入操作模块" style="width: 200px" />
                </a-form-item>
                <a-form-item class="formSearch-item" label="日志类型" name="logtype">
                    <a-select
                        v-model:value="formSearch.logtype"
                        placeholder="请选择日志类型"
                        allowClear
                        :options="logTypeOptions"
                        style="width: 160px"
                    />
                </a-form-item>
                <a-form-item class="formSearch-item" label="操作时间" name="operationtime">
                    <a-range-picker v-model:value="formSearch.operationtime" valueFormat="YYYY-MM-DD" style="width: 260px" />
                </a-form-item>
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                        <a-button :loading="exporting" @click="ExportLogs">
                            {{ selectedRowKeys.length ? `导出已选(${selectedRowKeys.length})` : '导出日志' }}
                        </a-button>
                        <a-popconfirm
                            title="确定删除选中的日志记录吗？"
                            ok-text="确定"
                            cancel-text="取消"
                            @confirm="DeleteSelected"
                        >
                            <a-button danger :disabled="!selectedRowKeys.length">批量删除</a-button>
                        </a-popconfirm>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="centerChunk">
            <a-table
                class="table"
                row-key="id"
                :row-selection="rowSelection"
                :data-source="dataSource"
                :columns="columns"
                :pagination="pagination"
                :scroll="{ x: 1450 }"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'logtype'">
                        <a-tag :color="logTypeColorMap[record.logtype] || 'default'">{{ record.logtype || '-' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'operationresult'">
                        <a-tag :color="record.operationresult === '成功' ? 'green' : 'red'">{{ record.operationresult || '-' }}</a-tag>
                    </template>
                    <template v-else-if="column.dataIndex === 'opera'">
                        <a-space class="operaList">
                            <a-button type="text" @click="OpenDetail(record)">详情</a-button>
                            <a-popconfirm
                                title="确定删除这条日志记录吗？"
                                ok-text="确定"
                                cancel-text="取消"
                                @confirm="DeleteRows([record.id])"
                            >
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="detailVisible" title="日志详情" :width="720" placement="right" destroy-on-close>
            <a-descriptions v-if="detailRecord.id" :column="2" bordered size="small">
                <a-descriptions-item label="日志类型">{{ detailRecord.logtype || '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作结果">{{ detailRecord.operationresult || '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作用户">{{ detailRecord.operationuser || '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作用户ID">{{ detailRecord.operationuserid ?? '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作模块">{{ detailRecord.operationmodule || '-' }}</a-descriptions-item>
                <a-descriptions-item label="IP地址">{{ detailRecord.ipaddress || '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作时间" :span="2">{{ detailRecord.operationtime || '-' }}</a-descriptions-item>
                <a-descriptions-item label="操作内容" :span="2">{{ detailRecord.operationcontent || '-' }}</a-descriptions-item>
                <a-descriptions-item label="创建时间" :span="2">{{ detailRecord.addtime || '-' }}</a-descriptions-item>
            </a-descriptions>
            <a-empty v-else description="暂无日志详情" />
        </a-drawer>
    </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { message } from 'ant-design-vue';
import { POST } from '@/utils/axios';
import { ClearReactiveObj } from '@/utils/func';
import { columns } from './index';

const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const selectedRowKeys = ref([]);
const detailVisible = ref(false);
const detailRecord = reactive({});
const exporting = ref(false);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 0,
    order: 'operationtime',
});

const logTypeOptions = [
    { label: '登录日志', value: '登录日志' },
    { label: '操作日志', value: '操作日志' },
    { label: '系统日志', value: '系统日志' },
];

const logTypeColorMap = {
    登录日志: 'blue',
    操作日志: 'green',
    系统日志: 'purple',
};

const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));

const rowSelection = computed(() => ({
    selectedRowKeys: selectedRowKeys.value,
    preserveSelectedRowKeys: true,
    onChange: (keys) => {
        selectedRowKeys.value = keys;
    },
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
    const { code, data, msg } = await POST('/syslog/page', { ...formSearch, ...requireParams });
    if (code != 0) {
        return message.error(msg || '获取日志列表失败');
    }
    const list = Array.isArray(data?.list) ? data.list : [];
    dataSource.value = list.map((item, index) => ({
        ...item,
        serialNo: (requireParams.page - 1) * requireParams.limit + index + 1,
    }));
    requireParams.total = Number(data?.total || 0);
    selectedRowKeys.value = [];
};

const TableChange = (pageInfo) => {
    requireParams.page = pageInfo.current;
    requireParams.limit = pageInfo.pageSize;
    GetData();
};

const DownloadBlobFile = (blobData, fileName = '操作日志.xlsx') => {
    const blob = blobData instanceof Blob ? blobData : new Blob([blobData]);
    const objectUrl = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = objectUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(objectUrl);
};

const ExportLogs = async () => {
    exporting.value = true;
    try {
        const exportParams = selectedRowKeys.value.length
            ? { ids: selectedRowKeys.value }
            : { ...formSearch, order: requireParams.order };
        const result = await POST('/syslog/export', exportParams, { responseType: 'blob' });
        if (!result?.data) {
            return message.error(result?.msg || '导出日志失败');
        }
        DownloadBlobFile(result.data, result.name || '操作日志.xlsx');
        message.success(selectedRowKeys.value.length ? '导出已选日志成功' : '导出日志成功');
    } finally {
        exporting.value = false;
    }
};

const OpenDetail = async (record) => {
    const { code, data, msg } = await POST('/syslog/info', { id: record.id });
    if (code != 0) {
        return message.error(msg || '获取日志详情失败');
    }
    ClearReactiveObj(detailRecord);
    Object.assign(detailRecord, data || {});
    detailVisible.value = true;
};

const DeleteRows = async (idList) => {
    if (!idList?.length) {
        return;
    }
    const { code, msg } = await POST('/syslog/delete', idList);
    if (code != 0) {
        return message.error(msg || '删除日志失败');
    }
    message.success('删除日志成功');
    if (requireParams.page > 1 && dataSource.value.length === idList.length) {
        requireParams.page -= 1;
    }
    await GetData();
};

const DeleteSelected = async () => {
    await DeleteRows(selectedRowKeys.value);
};

onMounted(() => {
    GetData();
});
</script>

<style lang="scss" scoped>
.SysLogList {
    width: 100%;
    min-height: calc(100vh - 32px);
    display: flex;
    flex-direction: column;
}

.topChunk {
    width: 100%;
    background: #fff;
    border-radius: 8px;
    padding: 20px 24px;
    margin-bottom: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    border: 1px solid #f0f0f0;
    flex-shrink: 0;
}

.formSearch {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: flex-end;
}

.formSearch-item {
    margin-bottom: 0;
}

.centerChunk {
    flex: 1;
    min-height: 0;
}

.table {
    height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.table :deep(.ant-table-thead > tr > th) {
    background: #fafafa;
    font-weight: 600;
}

.SysLogList :deep(.ant-pagination) {
    margin: 16px;
}

:deep(.operaList) {
    display: flex;
    justify-content: center;
    gap: 4px;
    flex-wrap: nowrap;
}
</style>
