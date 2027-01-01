<template>
    <div class="ListTemplate">
        <div class="search-area">
            <a-form ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">
                <a-form-item label="加班日期" name="overtimedate">
                    <a-range-picker
                        v-model:value="formSearch.overtimedate"
                        valueFormat="YYYY-MM-DD"
                        style="width: 260px"
                    />
                </a-form-item>
                <a-form-item label="加班类型" name="overtimetype">
                    <a-select
                        v-model:value="formSearch.overtimetype"
                        placeholder="请选择加班类型"
                        style="width: 160px"
                        allowClear
                    >
                        <a-select-option value="工作日">工作日</a-select-option>
                        <a-select-option value="周末">周末</a-select-option>
                        <a-select-option value="法定节假日">法定节假日</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item label="审核状态" name="shenhe">
                    <a-select
                        v-model:value="formSearch.shenhe"
                        placeholder="请选择审核状态"
                        style="width: 140px"
                        allowClear
                    >
                        <a-select-option value="待审核">待审核</a-select-option>
                        <a-select-option value="通过">通过</a-select-option>
                        <a-select-option value="拒绝">拒绝</a-select-option>
                    </a-select>
                </a-form-item>
                <a-form-item>
                    <a-space>
                        <a-button type="primary" class="mainOpera" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch">重置</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </div>

        <div class="table-area">
            <a-table
                rowKey="id"
                :dataSource="dataSource"
                :columns="columns"
                :pagination="pagination"
                @change="TableChange"
            >
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="getStatusColor(record.shenhe)">{{ record.shenhe || '待审核' }}</a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <div class="operaActions">
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                            <a-button v-if="canEdit(record)" type="link" @click="UpdateRow(record)">修改</a-button>
                            <a-popconfirm
                                v-if="canEdit(record)"
                                title="您确定要删除这条加班申请吗？"
                                ok-text="确定"
                                cancel-text="取消"
                                @confirm="DelRow(record)"
                            >
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </div>
                    </template>
                </template>
            </a-table>
        </div>

        <a-drawer v-model:open="messageVisible" :width="580" title="加班申请详情" placement="right">
            <a-form layout="vertical" :model="messageFormState">
                <a-row :gutter="16">
                    <a-col :span="12"><a-form-item label="加班日期"><p>{{ messageFormState.overtimedate || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="加班类型"><p>{{ messageFormState.overtimetype || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="开始时间"><p>{{ messageFormState.starttime || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="结束时间"><p>{{ messageFormState.endtime || '-' }}</p></a-form-item></a-col>
                    <a-col :span="12"><a-form-item label="时长(小时)"><p>{{ messageFormState.duration ?? '-' }}</p></a-form-item></a-col>
                    <a-col :span="12">
                        <a-form-item label="审核状态">
                            <a-tag :color="getStatusColor(messageFormState.shenhe)">{{ messageFormState.shenhe || '待审核' }}</a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24"><a-form-item label="加班事由"><p>{{ messageFormState.reason || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24"><a-form-item label="审核回复"><p>{{ messageFormState.shenhehuifu || '-' }}</p></a-form-item></a-col>
                    <a-col :span="24">
                        <a-form-item label="证明材料">
                            <a
                                v-if="messageFormState.proof"
                                :href="SetImgUrl(messageFormState.proof)"
                                target="_blank"
                                rel="noopener noreferrer"
                            >
                                查看证明材料
                            </a>
                            <p v-else>-</p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24"><a-form-item label="创建时间"><p>{{ messageFormState.addtime || '-' }}</p></a-form-item></a-col>
                </a-row>
            </a-form>
        </a-drawer>
    </div>
</template>

<script setup>
import { message } from 'ant-design-vue';
import { columns } from './index';
import { POST } from '@/utils/axios';
import { SetImgUrl } from '@/utils/auth/index';
import { useStore } from '@/store';

const router = useRouter();
const useState = useStore();
const formSearchRef = ref(null);
const formSearch = reactive({});
const dataSource = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime',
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
    const { code, data, msg } = await POST('/overtime/page', Object.assign({}, requireParams, formSearch, {
        userid: useState.$state.userid,
    }));
    if (code != 0) return message.error(msg || '获取加班列表失败');
    dataSource.value = Array.isArray(data?.list) ? data.list : [];
    requireParams.total = Number(data?.total || 0);
};

const TableChange = (paginationInfo) => {
    requireParams.page = paginationInfo.current;
    requireParams.limit = paginationInfo.pageSize;
    GetData();
};

const canEdit = (record) => (record.shenhe || '待审核') === '待审核';

const UpdateRow = (editObj) => {
    router.push({
        name: 'OvertimeCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj),
        },
    });
};

const DelRow = async ({ id }) => {
    const { code, msg } = await POST('/overtime/delete', [id]);
    if (code != 0) return message.error(msg || '删除失败');
    message.success('删除成功');
    GetData();
};

const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data, msg } = await POST('/overtime/info', { id });
    if (code != 0) return message.error(msg || '获取详情失败');
    messageVisible.value = true;
    Object.assign(messageFormState, data);
};

const getStatusColor = (status) => {
    if (status === '通过') return 'green';
    if (status === '拒绝') return 'red';
    return 'orange';
};

onMounted(() => {
    GetData();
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

    .operaActions {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 12px;
        flex-wrap: nowrap;
        white-space: nowrap;

        :deep(.ant-btn) {
            padding-inline: 0;
        }
    }

    :deep(.mainOpera) {
        background: all.$mainOperaBack !important;
        color: all.$mainOperaColor !important;
    }
}
</style>
