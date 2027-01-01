<template>
    <div class="ListTemplate" ref="contentRef">

        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item class="formSearch-item" label="部门名称" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入部门名称" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="负责人" name="leader">
                    <a-input v-model:value="formSearch.leader" placeholder="请输入负责人" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="状态" name="status">
                    <a-select v-model:value="formSearch.status" placeholder="请选择状态" style="width: 120px" allowClear>
                        <a-select-option value="启用">启用</a-select-option>
                        <a-select-option value="停用">停用</a-select-option>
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
                        <a-button v-if="!useState.isAdmin" type="primary" @click="CreateAndUpdateVisible(1)">新增部门</a-button>
                    </a-space>
                </a-form-item>

            </a-form>

        </div>


        <div class="centerChunk">

            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px )` }" :dataSource="dataSource"
                :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">

                    <template v-if="column.dataIndex === 'status'">
                        <a-tag :color="record.status === '启用' ? 'green' : 'red'">
                            {{ record.status || '启用' }}
                        </a-tag>
                    </template>

                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="!useState.isAdmin" type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-popconfirm v-if="!useState.isAdmin" title="您确定要删除此部门吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>
                        </a-space>
                    </template>
                </template>
            </a-table>

        </div>

        <!-- 新增/修改弹窗 -->
        <a-modal v-model:open="modalVisible" :title="modalTitle" :width="600" :bodyStyle="{ marginTop: '20px' }" :footer="null">
            <a-form ref="formModalRef" :model="formModal" :rules="formModalRules" v-bind="formModalLayout"
                @finish="CreateAndUpdateClick">
                <a-form-item label="部门名称" name="name">
                    <a-input v-model:value="formModal.name" placeholder="请输入部门名称" />
                </a-form-item>
                <a-form-item label="负责人" name="leader">
                    <a-input v-model:value="formModal.leader" placeholder="请输入负责人" />
                </a-form-item>
                <a-form-item label="联系电话" name="phone">
                    <a-input v-model:value="formModal.phone" placeholder="请输入联系电话" />
                </a-form-item>
                <a-form-item label="邮箱" name="email">
                    <a-input v-model:value="formModal.email" placeholder="请输入邮箱" />
                </a-form-item>
                <a-form-item label="状态" name="status">
                    <a-radio-group v-model:value="formModal.status">
                        <a-radio value="启用">启用</a-radio>
                        <a-radio value="停用">停用</a-radio>
                    </a-radio-group>
                </a-form-item>
                <a-form-item label="排序" name="sort">
                    <a-input-number v-model:value="formModal.sort" :min="0" placeholder="请输入排序号" style="width: 100%" />
                </a-form-item>
                <a-form-item label="备注" name="remark">
                    <a-textarea v-model:value="formModal.remark" placeholder="请输入备注" :rows="3" />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="modalVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

        <!-- 详情抽屉 -->
        <a-drawer v-model:open="messageVisible" :width="600" title="部门详情" placement="right">
            <a-form layout="inline" :model="messageFormState">
                <a-row :gutter="24">
                    <a-col :span="24">
                        <a-form-item label="部门名称" name="name">
                            <p v-html="messageFormState.name"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="负责人" name="leader">
                            <p v-html="messageFormState.leader"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="联系电话" name="phone">
                            <p v-html="messageFormState.phone"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="邮箱" name="email">
                            <p v-html="messageFormState.email"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="状态" name="status">
                            <a-tag :color="messageFormState.status === '启用' ? 'green' : 'red'">
                                {{ messageFormState.status || '启用' }}
                            </a-tag>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="排序" name="sort">
                            <p v-html="messageFormState.sort"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="备注" name="remark">
                            <p v-html="messageFormState.remark"></p>
                        </a-form-item>
                    </a-col>
                    <a-col :span="24">
                        <a-form-item label="创建时间" name="addtime">
                            <p v-html="messageFormState.addtime"></p>
                        </a-form-item>
                    </a-col>
                </a-row>
            </a-form>
        </a-drawer>

    </div>
</template>
<script setup>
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

const dataSource = ref([]);
const requireParams = reactive({
    page: 1,
    limit: 10,
    total: 10,
    order: 'sort'
})
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));
const GetData = async () => {
    const { code, data } = await POST('/department/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取部门列表失败');
    dataSource.value = list;
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination;
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}

// 新增/修改弹窗
const modalVisible = ref(false);
const modalTitle = ref('');
const formModalRef = ref(null);
const formModal = reactive({});
const formModalRules = {
    name: [{ required: true, message: '请输入部门名称!', trigger: 'blur' }],
};
const formModalLayout = {
    labelCol: { style: { width: '100px' } },
};

const CreateAndUpdateVisible = (type, rowVal = undefined) => {
    modalTitle.value = type ? '新增部门' : '修改部门';
    modalVisible.value = true;
    ClearReactiveObj(formModal);
    if (!type) Object.assign(formModal, rowVal);
    else formModal.status = '启用';
}
const CreateAndUpdateClick = async () => {
    const { code } = await POST(`/department/${formModal.id ? 'update' : 'save'}`, formModal);
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    modalVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetData();
}

// 删除
const DelRow = async ({ id }) => {
    const { code } = await POST('/department/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
}

// 详情
const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/department/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, data);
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
                    label {
                        font-weight: 500;
                        color: #262626;
                    }
                }

                :deep(.ant-input) {
                    border-radius: 6px;
                    border: 1px solid #d9d9d9;
                    transition: all 0.3s;

                    &:hover {
                        border-color: #40a9ff;
                    }

                    &:focus {
                        border-color: #40a9ff;
                        box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
                    }
                }
            }
        }

        .space {
            gap: 8px;
        }
    }

    .centerChunk {
        flex: 1;
    }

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

                &:hover>td {
                    background: #f5f7fa;
                }

                >td {
                    border-bottom: 1px solid #f0f0f0;
                }
            }
        }

    }

    :deep(.ant-pagination) {
        margin: 16px;
    }
}

:deep(.operaList) {
    display: flex;
    justify-content: flex-end;
}
</style>
