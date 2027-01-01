<template>
    <div class="ListTemplate" ref="contentRef">

        <div class="topChunk" ref="topChunk">
            <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline" @finish="FinishSearch">

                <a-form-item class="formSearch-item" label="申领人姓名" name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入申领人姓名" />
                </a-form-item>

                <a-form-item class="formSearch-item" label="申领人部门" name="claimantdepartment">
                    <a-input v-model:value="formSearch.claimantdepartment" placeholder="请输入申领人部门" />
                </a-form-item>


                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>


                <a-form-item class="formSearch-item">

                    <a-space class="space">





                    </a-space>

                </a-form-item>

            </a-form>

        </div>


        <div class="centerChunk">

            <a-table class="table" rowKey="id" :scroll="{ x: tableScrollWidth }" :dataSource="dataSource"
                :columns="tableColumns" :pagination="pagination" @change="TableChange">
                <template #bodyCell="{ column, record }">

                    <template v-if="column.dataIndex === 'shenhe'">
                        <a-tag :color="GetShenheColor(record.shenhe)" :class="GetShenheClass(record.shenhe)">
                            <component :is="GetShenheIcon(record.shenhe)" class="status-icon" />
                            {{ record.shenhe }}
                        </a-tag>
                    </template>


                    <template v-if="column.dataIndex === 'opera'">
                        <a-space wrap>

                            <!-- <a-button type="link" @click="UpdateRow(record)">修改</a-button> -->
                            <a-popconfirm v-if="!useState.isAdmin && String(record.userid) === String(useState.$state.userid) && ['待审核', '未审核', '', null, undefined].includes(record.shenhe)" title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                                <a-button type="link" danger>删除</a-button>
                            </a-popconfirm>
                            <a-button type="text" @click="MessageRow(record)">详情</a-button>



                            <a-button v-if="useState.canApproveBusiness && String(record.userid) !== String(useState.$state.userid) && ['待审核', '未审核', '', null, undefined].includes(record.shenhe)" type="link"
                                @click="ClaimforsubsidyShenheRow(record)">审核</a-button>




                        </a-space>
                    </template>
                </template>

                <template #expandedRowRender="{ record }">
                    <a-descriptions bordered>

                        <a-descriptions-item label="备注信息" :span="3">
                            <p v-if="record.remarkinformation" style="margin: 0" v-html="record.remarkinformation"></p>
                        </a-descriptions-item>

                    </a-descriptions>
                </template>
            </a-table>

        </div>


        <a-drawer v-model:open="messageVisible" :width="600" title="详情信息" placement="right">
            <a-form layout="inline" :model="messageFormState">
                <a-row :gutter="24">

                    <a-col :span="24">
                        <a-form-item label="申领人姓名" name="name">
                            <p v-html="messageFormState.name"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="申领人部门" name="claimantdepartment">
                            <p v-html="messageFormState.claimantdepartment"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="申领人职位" name="claimantposition">
                            <p v-html="messageFormState.claimantposition"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="申领日期" name="applicationdate">
                            <p v-html="messageFormState.applicationdate"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="补助类型" name="typeofsubsidy">
                            <p v-html="messageFormState.typeofsubsidy"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="申领金额" name="claimamount">
                            <p v-html="messageFormState.claimamount"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="备注信息" name="remarkinformation">
                            <p v-html="messageFormState.remarkinformation"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="申领人" name="username">
                            <p v-html="messageFormState.username"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核人" name="addusername">
                            <p v-html="messageFormState.addusername"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核" name="shenhe">
                            <p v-html="messageFormState.shenhe"></p>
                        </a-form-item>
                    </a-col>

                    <a-col :span="24">
                        <a-form-item label="审核回复" name="shenhehuifu">
                            <p v-html="messageFormState.shenhehuifu"></p>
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




        <a-modal v-model:open="claimforsubsidyVisible" title="审核" @ok="ClaimforsubsidyOk">
            <a-form :model="claimforsubsidyFormState" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }"
                autocomplete="off">
                <a-form-item label="审核">
                    <a-select v-model:value="claimforsubsidyFormState.shenhe" placeholder="请选择" allow-clear>

                        <a-select-option value="通过">通过</a-select-option>
                        <a-select-option value="拒绝">拒绝</a-select-option>

                    </a-select>
                </a-form-item>

                <a-form-item label="审核回复">
                    <a-textarea v-model:value="claimforsubsidyFormState.shenhehuifu" placeholder="请输入审核回复"
                        allow-clear />
                </a-form-item>

            </a-form>
        </a-modal>





    </div>
</template>
<script setup>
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
    MessageOutlined,
    SubnodeOutlined,
    ClockCircleOutlined,
    CheckCircleOutlined,
    CloseCircleOutlined
} from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import dayjs from 'dayjs';
import { h } from 'vue';
import { GetAppApiUrl, SetImgUrl } from "@/utils/auth/index";
const apiUrl = GetAppApiUrl();
import { ClearReactiveObj } from '@/utils/func';
import { POST } from '@/utils/axios';
import { useStore } from "@/store";
const useState = useStore();
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";
import "@wangeditor/editor/dist/css/style.css";
import { columns } from './index';
const tableColumns = columns.map(column => ({ ...column, width: column.width || 160 }));
const tableScrollWidth = tableColumns.reduce((width, column) => width + column.width, 0);
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);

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

const AddClaimforsubsidy = () => {

    router.push({
        name: 'ClaimforsubsidyCreate',
    })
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
    const { code, data } = await POST('/claimforsubsidy/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取列表信息失败');
    dataSource.value = list;
    requireParams.total = Number(total);
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}
const UpdateRow = (editObj = undefined) => {

    router.push({
        name: 'ClaimforsubsidyCreate',
        state: {
            type: 1,
            editVal: JSON.stringify(editObj)
        }
    })

}
const DelRow = async ({ id }) => {
    const { code } = await POST('/claimforsubsidy/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
}



const messageVisible = ref(false);
const messageFormState = reactive({});
const MessageRow = async ({ id }) => {
    const { code, data } = await POST('/claimforsubsidy/info', { id });
    if (code != 0) return;
    messageVisible.value = true;
    Object.assign(messageFormState, data);
}



const claimforsubsidyVisible = ref(false);
const claimforsubsidyFormState = reactive({});
const ClaimforsubsidyShenheRow = (row) => {
    claimforsubsidyVisible.value = true;
    Object.assign(claimforsubsidyFormState, row);
}
const ClaimforsubsidyOk = async () => {
    const { id, shenhehuifu, shenhe } = claimforsubsidyFormState;
    const { code, msg } = await POST('/claimforsubsidy/review', {
        id,
        shenhe,
        shenhehuifu
    });
    if (code != '0') return message.error(msg || '审核失败');
    claimforsubsidyVisible.value = false;
    GetData();
}






onMounted(() => {

    GetData()
})
onBeforeUnmount(() => {

})
const contentRef = ref(null);
const tableWidth = ref(null);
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

:deep(.operaList) {
    display: flex;
    justify-content: flex-end;
}
</style>
