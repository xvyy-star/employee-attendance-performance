<template>
    <div class="ListTemplate" ref="contentRef">

        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item class="formSearch-item" label="员工姓名" name="username">
                    <a-input v-model:value="formSearch.username" placeholder="请输入员工姓名" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="异动类型" name="changetype">
                    <a-select v-model:value="formSearch.changetype" placeholder="请选择异动类型" style="width: 140px" allowClear>
                        <a-select-option value="岗位调动">岗位调动</a-select-option>
                        <a-select-option value="职级晋升">职级晋升</a-select-option>
                        <a-select-option value="降职">降职</a-select-option>
                        <a-select-option value="离职">离职</a-select-option>
                        <a-select-option value="复职">复职</a-select-option>
                    </a-select>
                </a-form-item>

                <a-form-item class="formSearch-item" label="审核状态" name="shenhe">
                    <a-select v-model:value="formSearch.shenhe" placeholder="请选择审核状态" style="width: 120px" allowClear>
                        <a-select-option value="待审核">待审核</a-select-option>
                        <a-select-option value="已通过">已通过</a-select-option>
                        <a-select-option value="已驳回">已驳回</a-select-option>
                    </a-select>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button v-if="!useState.isAdmin" type="primary" @click="AddEmployeeChange()">录入异动</a-button>
                    </a-space>
                </a-form-item>

            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px )` }" :dataSource="dataSource"
                :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">

                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :class="record.shenhe === '已通过' ? 'status-approved' : record.shenhe === '已驳回' ? 'status-rejected' : 'status-pending'">
                            <component :is="record.shenhe === '已通过' ? CheckCircleOutlined : record.shenhe === '已驳回' ? CloseCircleOutlined : ClockCircleOutlined" class="status-icon" />
                            {{ record.shenhe || '待审核' }}
                        </a-tag>
                    </template>

                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="!useState.isAdmin" type="link" @click="UpdateRow(record)">修改</a-button>
                            <a-popconfirm v-if="!useState.isAdmin" title="您确定要删除此条记录吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                            <a-button v-if="!useState.isAdmin && (record.shenhe === '待审核' || !record.shenhe)" type="link" style="color: #52c41a" @click="OpenShenhe(record)">审核</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <!-- 详情抽屉 -->
        <a-drawer v-model:open="messageVisible" :width="600" title="异动详情" placement="right">
            <a-form layout="inline" :model="messageFormState">
                <a-row :gutter="24">
                    <a-col :span="24">
                        <a-form-item label="员工姓名"><p v-html="messageFormState.username"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="异动类型"><p v-html="messageFormState.changetype"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="异动原因"><p v-html="messageFormState.changereason"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="异动日期"><p v-html="messageFormState.changedate"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="原部门"><p v-html="messageFormState.olddepartment"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="新部门"><p v-html="messageFormState.newdepartment"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="原岗位"><p v-html="messageFormState.oldposition"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="新岗位"><p v-html="messageFormState.newposition"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="原职级"><p v-html="messageFormState.oldlevel"></p></a-form-item>
                    </a-col>
                    <a-col :span="12">
                        <a-form-item label="新职级"><p v-html="messageFormState.newlevel"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="审核状态">
                            <a-tag :color="messageFormState.shenhe === '已通过' ? 'green' : messageFormState.shenhe === '已驳回' ? 'red' : 'orange'">
                                {{ messageFormState.shenhe || '待审核' }}
                            </a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24" v-if="messageFormState.shenhehuifu">
                        <a-form-item label="审核回复"><p v-html="messageFormState.shenhehuifu"></p></a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="创建时间"><p v-html="messageFormState.addtime"></p></a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>

        <!-- 审核弹窗 -->
        <a-modal v-model:open="shenheVisible" title="异动审核" :width="500" :footer="null">
            <a-form ref="formShenheRef" :model="formShenhe" :rules="formShenheRules"
                v-bind="{ labelCol: { style: { width: '100px' } } }" @finish="ShenheSubmit">
                <a-form-item label="审核结果" name="shenhe">
                    <a-radio-group v-model:value="formShenhe.shenhe">
                        <a-radio value="已通过">通过</a-radio>
                        <a-radio value="已驳回">驳回</a-radio>
                    </a-radio-group>
                </a-form-item>
                <a-form-item label="审核回复" name="shenhehuifu">
                    <a-textarea v-model:value="formShenhe.shenhehuifu" placeholder="请输入审核意见" :rows="3" />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">提交</a-button>
                        <a-button @click="shenheVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

    </div>
</template>
<script setup>
import {
    ClockCircleOutlined,
    CheckCircleOutlined,
    CloseCircleOutlined
} from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import { ClearReactiveObj } from '@/utils/func';
import { POST } from '@/utils/axios';
import { useStore } from "@/store";
const useState = useStore();
import { columns } from './index';
const router = useRouter();
const route = useRoute();

const formSearchRef = ref(null);
const formSearch = reactive({});

const FinishSearch = () => {
    requireParams.page = 1;
    requireParams.limit = 10;
    GetData();
}
const ResetSearch = () => {
    formSearchRef.value.resetFields();
    GetData();
}

const AddEmployeeChange = () => {
    router.push({ name: 'EmployeeChangeCreate' });
}

const dataSource = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime'
})
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));
const GetData = async () => {
    const { code, data } = await POST('/employeechange/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取异动列表失败');
    dataSource.value = list;
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination;
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}
const UpdateRow = (editObj = undefined) => {
    router.push({
        name: 'EmployeeChangeCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj)
        }
    })
}
const DelRow = async ({ id }) => {
    const { code } = await POST('/employeechange/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
}

// 详情
const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/employeechange/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, data);
}

// 审核
const shenheVisible = ref(false);
const formShenheRef = ref(null);
const formShenhe = reactive({});
const formShenheRules = {
    shenhe: [{ required: true, message: '请选择审核结果!', trigger: 'change' }],
};
const OpenShenhe = (record) => {
    shenheVisible.value = true;
    ClearReactiveObj(formShenhe);
    formShenhe.id = record.id;
}
const ShenheSubmit = async () => {
    const { code } = await POST('/employeechange/update', formShenhe);
    if (code != 0) return message.error('审核提交失败');
    shenheVisible.value = false;
    message.success('审核成功');
    GetData();
}

onMounted(() => {
    GetData();
})
const contentRef = ref(null);
const tableWidth = ref(null);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth - 0;
    }
})
</script>
<style lang="scss" scoped>
.ListTemplate {
    width: 100%;
    height: calc(100vh - 32px);
    display: flex;
    flex-direction: column;
    box-sizing: border-box;

    .topChunk {
        width: 100%;
        background: #ffffff;
        border-radius: 8px;
        padding: 20px 24px;
        margin-bottom: 20px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        border: 1px solid #f0f0f0;
        flex-shrink: 0;

        .formSearch {
            display: flex;
            flex-wrap: wrap;
            align-items: flex-end;
            gap: 16px;

            &-item {
                margin-bottom: 0;
                :deep(.ant-form-item-label) {
                    label { font-weight: 500; color: #262626; }
                }
                :deep(.ant-input) {
                    border-radius: 6px;
                    border: 1px solid #d9d9d9;
                    transition: all 0.3s;
                    &:hover { border-color: #40a9ff; }
                    &:focus { border-color: #40a9ff; box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2); }
                }
            }
        }
        .space { gap: 8px; }
    }

    .centerChunk { flex: 1; }

    .table {
        height: 100%;
        background: #ffffff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        min-height: 0;

        :deep(.ant-table) {
            border-radius: 8px;
            .ant-table-thead>tr>th {
                background: #fafafa;
                font-weight: 600;
                color: #262626;
                border-bottom: 1px solid #f0f0f0;
            }
            .ant-table-tbody>tr {
                transition: all 0.3s;
                &:hover>td { background: #f5f7fa; }
                >td { border-bottom: 1px solid #f0f0f0; }
            }
        }
    }
    :deep(.ant-pagination) { margin: 16px; }
}

// 审核状态标签样式
:deep(.ant-tag) {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 4px 12px;
    border-radius: 12px;
    font-weight: 500;
    font-size: 13px;
    border: none;

    .status-icon { font-size: 14px; }

    &.status-pending {
        background: linear-gradient(135deg, #fff7e6 0%, #fff2d8 100%);
        color: #fa8c16;
        border: 1px solid #ffd591;
        .status-icon { color: #fa8c16; }
    }
    &.status-approved {
        background: linear-gradient(135deg, #f6ffed 0%, #eafff0 100%);
        color: #52c41a;
        border: 1px solid #b7eb8f;
        .status-icon { color: #52c41a; }
    }
    &.status-rejected {
        background: linear-gradient(135deg, #fff2f0 0%, #ffebe6 100%);
        color: #ff4d4f;
        border: 1px solid #ffb3b3;
        .status-icon { color: #ff4d4f; }
    }
}
</style>
