<template>
    <div class="ListTemplate" ref="contentRef">

        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item class="formSearch-item" label="分类名称" name="categoryName">
                    <a-input v-model:value="formSearch.categoryName" placeholder="请输入分类名称" />
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>

                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button v-if="!useState.isAdmin" type="primary" @click="CreateAndUpdateVisible(1)">新增分类</a-button>
                    </a-space>
                </a-form-item>

            </a-form>
        </div>

        <div class="centerChunk">
            <a-table class="table" rowKey="id" :scroll="{ x: `calc(${tableWidth}px )` }" :dataSource="dataSource"
                :columns="columns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>
                            <a-button v-if="!useState.isAdmin" type="link" @click="CreateAndUpdateVisible(0, record)">修改</a-button>
                            <a-popconfirm v-if="!useState.isAdmin" title="您确定要删除此分类吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                        </a-space>
                    </template>
                </template>
            </a-table>
        </div>

        <!-- 新增/修改弹窗 -->
        <a-modal v-model:open="modalVisible" :title="modalTitle" :width="500" :bodyStyle="{ marginTop: '20px' }" :footer="null">
            <a-form ref="formModalRef" :model="formModal" :rules="formModalRules" v-bind="formModalLayout"
                @finish="CreateAndUpdateClick">
                <a-form-item label="分类名称" name="categoryName">
                    <a-input v-model:value="formModal.categoryName" placeholder="请输入分类名称" />
                </a-form-item>
                <a-form-item :wrapper-col="{ span: 0, offset: 16 }">
                    <a-space>
                        <a-button type="primary" html-type="submit">确定</a-button>
                        <a-button @click="modalVisible = false">取消</a-button>
                    </a-space>
                </a-form-item>
            </a-form>
        </a-modal>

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
    order: 'addtime'
})
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit,
    total: requireParams.total,
}));
const GetData = async () => {
    const { code, data } = await POST('/postcategories/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取分类列表失败');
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
    categoryName: [{ required: true, message: '请输入分类名称!', trigger: 'blur' }],
};
const formModalLayout = {
    labelCol: { style: { width: '100px' } },
};

const CreateAndUpdateVisible = (type, rowVal = undefined) => {
    modalTitle.value = type ? '新增岗位分类' : '修改岗位分类';
    modalVisible.value = true;
    ClearReactiveObj(formModal);
    if (!type) Object.assign(formModal, rowVal);
}
const CreateAndUpdateClick = async () => {
    const submitData = Object.assign({}, formModal, {
        userid: formModal.id ? undefined : useState.$state.userid,
        username: formModal.id ? undefined : useState.$state.name || useState.$state.username,
    });
    const { code } = await POST(`/postcategories/${formModal.id ? 'update' : 'save'}`, submitData);
    if (code != 0) return message.error(`${modalTitle.value}失败`);
    modalVisible.value = false;
    message.success(`${modalTitle.value}成功`);
    GetData();
}

// 删除
const DelRow = async ({ id }) => {
    const { code } = await POST('/postcategories/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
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
</style>
