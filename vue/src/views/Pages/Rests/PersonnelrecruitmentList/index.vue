<template>

    <div class="ListTemplate">
        <div class="search-area">
            <a-form ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item label="面试手机号" name="interviewmobilephonenumber">
                    <a-input v-model:value="formSearch.interviewmobilephonenumber" placeholder="请输入面试手机号" allow-clear />
                </a-form-item>

                <a-form-item label="面试姓名" name="interviewname">
                    <a-input v-model:value="formSearch.interviewname" placeholder="请输入面试姓名" allow-clear />
                </a-form-item>


                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" class="mainOpera" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>

            </a-form>
        </div>
        <div class="table-area">
            <a-table rowKey="id" :dataSource="dataSource" :columns="columns" :pagination="pagination"
                @change="TableChange">
                <template #bodyCell="{ column, record }">
                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="GetShenheColor(record.shenhe)" :class="GetShenheClass(record.shenhe)">
                            <component :is="GetShenheIcon(record.shenhe)" class="status-icon" />
                            {{ record.shenhe }}
                        </a-tag>
                    </template>
                    <template v-if="column.dataIndex === 'opera'">
                        <a-space :size="[8, 16]" wrap>


                            <!--
                        <a-button type="link" @click="IssueOpen(record)">审核</a-button>
                    -->





                            <a-button type="link" @click="UpdateRow(record)">修改</a-button>
                            <a-popconfirm title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>

                        </a-space>
                    </template>
                </template>

                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered>

                        <a-descriptions-item label="简历" :span="3" v-if="record.resume">
                            <a target="_blank" :title="JSON.parse(record.resume).name"
                                :href="SetImgUrl(JSON.parse(record.resume).url)">{{ JSON.parse(record.resume).name }}</a>
                        </a-descriptions-item>

                    </a-descriptions>
                </template>

            </a-table>
        </div>

        <a-modal v-model:open="personnelrecruitmentOpen" title="审核" @ok="PersonnelrecruitmentOk">
            <a-form :model="personnelrecruitmentFormState" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }"
                autocomplete="off">
                <a-form-item label="审核">
                    <a-select ref="select" v-model:value="personnelrecruitmentFormState.shenhe">

                        <a-select-option value="通过">通过</a-select-option>

                        <a-select-option value="拒绝">拒绝</a-select-option>

                    </a-select>
                </a-form-item>
            </a-form>
        </a-modal>

    </div>

</template>
<script setup>
import { h } from 'vue';
import { message } from 'ant-design-vue';
import {
    SearchOutlined,
    SyncOutlined,
    PlusOutlined,
    EditOutlined,
    DeleteOutlined,
    MenuOutlined,
    SendOutlined,
    HighlightOutlined,
    MonitorOutlined,
    ClockCircleOutlined,
    CheckCircleOutlined,
    CloseCircleOutlined
} from '@ant-design/icons-vue';
import dayjs from 'dayjs';
import { columns } from './index';
import { SetImgUrl } from '@/utils/auth/index';
import { ClearReactiveObj } from '@/utils/func';
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
const useState = useStore();
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css';
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const formSearchRef = ref(null);
const formSearch = reactive({});
const FinishSearch = () => {
    GetData();
}
const ResetSearch = () => {
    formSearchRef.value.resetFields();
    GetData();
}
const dataSource = ref([]); // 表格数据
const requireParams = reactive({ // 获取远程数据需要传的参数 
    page: 1,
    limit: 10,
    total: 10,
    order: 'addtime'
})
const pagination = computed(() => ({
    current: requireParams.page,
    pageSize: requireParams.limit, // 每页显示的数据条数
    total: requireParams.total,
}));
const GetData = async (values) => {
    try {
        const { code, data } = await POST('/personnelrecruitment/page', Object.assign(requireParams, formSearch, {
            userid: useState.$state.userid
        }));
        if (code != 0) {
            message.error('获取列表信息失败');
            return;
        }
        const { list, total } = data;
        dataSource.value = list;
        requireParams.total = Number(total);
    } catch (error) {
        message.error('网络请求失败，请稍后重试');
        console.error('获取列表数据失败:', error);
    }
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination;
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}
const UpdateRow = (editObj = undefined) => {
    router.push({
        name: 'PersonnelrecruitmentCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj)
        }
    })
}

const personnelrecruitmentOpen = ref(false);
const personnelrecruitmentFormState = reactive({});
const PersonnelrecruitmentOpen = (row) => {
    personnelrecruitmentOpen.value = true;
    Object.assign(personnelrecruitmentFormState, row);
}
const PersonnelrecruitmentOk = async () => {
    const { id, shenheid, shenhe } = personnelrecruitmentFormState;
    const { code } = await POST('/personnelrecruitment/update', {
        id,
        shenhe,
    });
    personnelrecruitmentOpen.value = false;
    GetData();
}



const DelRow = async ({ id }) => {
    try {
        const { code } = await POST('/personnelrecruitment/delete', [id]);
        if (code != 0) {
            message.error('删除失败');
            return;
        }
        message.success('删除成功');
        GetData();
    } catch (error) {
        message.error('网络请求失败，请稍后重试');
        console.error('删除数据失败:', error);
    }
}
onMounted(() => {
    GetData()
})
let contentRef = ref(null);
let tableWidth = ref(null);
watchEffect(() => {
    if (contentRef.value) {
        tableWidth.value = contentRef.value.offsetWidth - 0;
    }
})
// 审核状态处理方法
const GetShenheColor = (status) => {
    const colorMap = {
        '待审核': 'orange',
        '通过': 'green',
        '拒绝': 'red'
    };
    return colorMap[status] || 'default';
};

const GetShenheIcon = (status) => {
    const iconMap = {
        '待审核': ClockCircleOutlined,
        '通过': CheckCircleOutlined,
        '拒绝': CloseCircleOutlined
    };
    return iconMap[status] || ClockCircleOutlined;
};

const GetShenheClass = (status) => {
    const classMap = {
        '待审核': 'status-pending',
        '通过': 'status-approved',
        '拒绝': 'status-rejected'
    };
    return classMap[status] || 'status-pending';
};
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

        :deep(.ant-form) {
            .ant-form-item {
                margin-bottom: 0;
            }

            .search-input {
                width: 300px;
            }

            .search-btn {
                margin-right: 8px;
                background: all.$mainOperaBack !important;
                color: all.$mainOperaColor !important;
            }
        }
    }

    .table-area {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        overflow: hidden;


        :deep(.ant-table) {
            .ant-table-thead>tr>th {
                background: #fafafa;
                border-bottom: 1px solid #e8e8e8;
                font-weight: 600;
                color: #262626;
            }

            .ant-table-tbody>tr {
                &:hover {
                    background: #fafafa;
                }

                >td {
                    border-bottom: 1px solid #f0f0f0;
                    padding: 12px 16px;
                }
            }

            .ant-table-pagination {
                margin: 16px;
            }
        }

        .amount {
            font-weight: 600;
            color: #27ae60;

            &.rent-amount {
                color: #1890ff;
                font-size: 15px;
            }
        }
    }

    :deep(.ant-btn) {
        border-radius: 6px;
        font-weight: 500;
        transition: all 0.2s ease;

        &.ant-btn-primary {
            background: #1890ff;
            border-color: #1890ff;

            &:hover {
                background: #40a9ff;
                border-color: #40a9ff;
            }

            &:focus {
                background: #1890ff;
                border-color: #1890ff;
            }
        }

        &.ant-btn-link {
            padding: 4px 8px;
            height: auto;

            &:hover {
                color: #1890ff;
            }
        }
    }

    :deep(.ant-input) {
        border-radius: 6px;
        border-color: #d9d9d9;
        transition: all 0.2s ease;

        &:focus {
            border-color: #1890ff;
            box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
        }

        &:hover {
            border-color: #40a9ff;
        }
    }

    :deep(.mainOpera) {
        background: all.$mainOperaBack !important;
        color: all.$mainOperaColor !important;
    }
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

    .status-icon {
        font-size: 14px;
    }

    // 待审核状态
    &.status-pending {
        background: #fff7e6;
        color: #fa8c16;
        border: 1px solid #ffd591;

        .status-icon {
            color: #fa8c16;
        }
    }

    // 通过状态
    &.status-approved {
        background: #f6ffed;
        color: #52c41a;
        border: 1px solid #b7eb8f;

        .status-icon {
            color: #52c41a;
        }
    }

    // 拒绝状态
    &.status-rejected {
        background: #fff2f0;
        color: #ff4d4f;
        border: 1px solid #ffb3b3;

        .status-icon {
            color: #ff4d4f;
        }
    }
}

// 展开行内容样式
:deep(.ant-descriptions) {
    .ant-descriptions-item-label {
        font-weight: 600;
        color: #262626;
        background: #fafafa;
    }

    .ant-descriptions-item-content {
        background: #ffffff;
    }
}

// 响应式优化
@media (max-width: 768px) {
    .ListTemplate {
        padding: 12px;

        .search-area {
            padding: 16px;

            :deep(.ant-form) {
                .ant-form-item {
                    display: block;
                    margin-bottom: 12px;
                }

                .search-input {
                    width: 100%;
                }

                .ant-btn {
                    width: 100%;
                    margin-right: 0;
                    margin-bottom: 8px;

                    &:last-child {
                        margin-bottom: 0;
                    }
                }
            }
        }
    }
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

    .status-icon {
        font-size: 14px;
    }

    // 待审核状态
    &.status-pending {
        background: linear-gradient(135deg, #fff7e6 0%, #fff2d8 100%);
        color: #fa8c16;
        border: 1px solid #ffd591;

        .status-icon {
            color: #fa8c16;
        }
    }

    // 通过状态
    &.status-approved {
        background: linear-gradient(135deg, #f6ffed 0%, #eafff0 100%);
        color: #52c41a;
        border: 1px solid #b7eb8f;

        .status-icon {
            color: #52c41a;
        }
    }

    // 拒绝状态
    &.status-rejected {
        background: linear-gradient(135deg, #fff2f0 0%, #ffebe6 100%);
        color: #ff4d4f;
        border: 1px solid #ffb3b3;

        .status-icon {
            color: #ff4d4f;
        }
    }
}
</style>