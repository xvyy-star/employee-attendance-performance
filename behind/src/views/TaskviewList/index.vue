
<template>
    <div class="ListTemplate" ref="contentRef">
        
                <div class="topChunk" ref="topChunk">
                    <a-form class="formSearch" ref="formSearchRef" :model="formSearch" layout="inline"  @finish="FinishSearch">
                        
                <a-form-item 
                    class="formSearch-item"  
                    label = "任务名称" 
                    name="name">
                    <a-input v-model:value="formSearch.name" placeholder="请输入任务名称"/>
                </a-form-item>
            
                <a-form-item 
                    class="formSearch-item"  
                    label = "任务类型" 
                    name="tasktype">
                    <a-input v-model:value="formSearch.tasktype" placeholder="请输入任务类型"/>
                </a-form-item>

                <a-form-item
                    class="formSearch-item"
                    label="所属部门"
                    name="departmentId">
                    <a-select
                        v-model:value="formSearch.departmentId"
                        placeholder="请选择所属部门"
                        style="width: 180px"
                        allowClear
                        show-search
                        option-filter-prop="label"
                        :disabled="isDeptManager"
                        :options="departmentOptions" />
                </a-form-item>
            
                        
                <a-form-item class="formSearch-item">
                    <a-space class="space">
                        <a-button type="primary" html-type="submit">搜索</a-button>
                        <a-button @click="ResetSearch()">重置</a-button>
                    </a-space>
                </a-form-item>
            
                        
                <a-form-item class="formSearch-item">
                 
        <a-space class="space" >
                    <a-button v-if="!useState.isAdmin" type="primary" @click="AddTaskview">录入任务查看</a-button>
        </a-space>
    
            </a-form-item>
        
                    </a-form>
                    
                </div>
            
        
                <div class="centerChunk">
                    
<a-table 
    class="table" 
    rowKey="id" 
    :scroll="{ x: `calc(${tableWidth}px )` }" 
    :dataSource="dataSource" 
    :columns="columns" 
    :pagination="pagination"
    @change="TableChange">
    <template #bodyCell="{ column, record }">
        
           
        <template v-if="column.dataIndex === 'opera'">
            <a-space wrap>
                
                    <a-button v-if="!useState.isAdmin" type="link" @click="UpdateRow(record)">修改</a-button>
                    <a-popconfirm v-if="!useState.isAdmin" title="您确定要删除此条信息吗?" ok-text="是的" cancel-text="取消" @confirm="DelRow(record)">
                        <a-button type="link" danger>删除</a-button>
                    </a-popconfirm>
                    <a-button type="text" @click="MessageRow(record)">详情</a-button>
                    
                
                
                
                
            
            </a-space>
        </template>
    </template>
    
        <template #expandedRowRender="{ record }">
            <a-descriptions bordered>
                
                        <a-descriptions-item label="任务描述" :span="3" >
                            <p v-if="record.taskdescription" style="margin: 0" v-html="record.taskdescription"></p>
                        </a-descriptions-item>
                    
                        <a-descriptions-item label="任务备注" :span="3" >
                            <p v-if="record.tasknotes" style="margin: 0" v-html="record.tasknotes"></p>
                        </a-descriptions-item>
                    
            </a-descriptions>
        </template>
</a-table>
            
                </div>
            
        
                <a-drawer v-model:open="messageVisible" :width="600" title="详情信息" placement="right">
                    <a-form layout="inline" :model="messageFormState">
                        <a-row :gutter="24">
                            
                        <a-col :span="24">
                            <a-form-item label="任务名称" name="name">
                                <p v-html="messageFormState.name"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务类型" name="tasktype">
                                <p v-html="messageFormState.tasktype"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务描述" name="taskdescription">
                                <p v-html="messageFormState.taskdescription"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务优先级" name="taskpriority">
                                <p v-html="messageFormState.taskpriority"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="负责人" name="personincharge">
                                <p v-html="messageFormState.personincharge"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务开始日期" name="taskstartdate">
                                <p v-html="messageFormState.taskstartdate"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务截止日期" name="taskduedate">
                                <p v-html="messageFormState.taskduedate"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="任务备注" name="tasknotes">
                                <p v-html="messageFormState.tasknotes"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="状态" name="state">
                                <p v-html="messageFormState.state"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="创建人" name="addusername">
                                <p v-html="messageFormState.addusername"></p>
                            </a-form-item>
                        </a-col>
                    
                        <a-col :span="24">
                            <a-form-item label="用户名称" name="username">
                                <p v-html="messageFormState.username"></p>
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
const router = useRouter();
const route = useRoute();
const imgError = ref(import.meta.env.VITE_IMG_ERROR);
const departmentList = ref([]);
const isDeptManager = computed(() => useState.isDeptManager);
const departmentOptions = computed(() => departmentList.value.map((item) => ({
    label: item.name,
    value: item.id,
})));

                const formSearchRef = ref(null);
                const formSearch = reactive({});
            

                const FinishSearch = () => {
                    requireParams.page = 1;
                    requireParams.limit = 10;
                    GetData();
                }
                const ResetSearch = () => {
                    formSearchRef.value.resetFields();
                    if (isDeptManager.value) {
                        formSearch.departmentId = useState.$state.departmentId;
                    }
                    GetData();
                }
            
const AddTaskview = () => {
    
            router.push({
            name: 'TaskviewCreate',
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
    const { code, data } = await POST('/taskview/page', Object.assign(requireParams, formSearch));
    const { list, total } = data;
    if (code != 0) return message.error('获取列表信息失败');
    dataSource.value = list;
    requireParams.total = Number(total);
}
const GetDepartmentList = async () => {
    const { code, data } = await POST('/department/list', { page: 1, limit: 9999, order: 'addtime' });
    if (code != 0) return;
    departmentList.value = Array.isArray(data) ? data : (data?.list || []);
}
const TableChange = (pagination) => {
    const { current, pageSize } = pagination
    requireParams.page = current;
    requireParams.limit = pageSize;
    GetData();
}
const UpdateRow = (editObj = undefined) => {
    
        router.push({
            name: 'TaskviewCreate',
            state: {
                type: 1,
                editVal: JSON.stringify(editObj)
            }
        })
           
}
const DelRow = async ({ id }) => {
    const { code } = await POST('/taskview/delete', [id]);
    if (code != 0) return message.error('删除失败');
    message.success('删除成功');
    GetData();
}
               


                const messageVisible = ref(false);
                const messageFormState = reactive({});
                const MessageRow = async ({ id }) => {
                    const { code, data } = await POST('/taskview/info', { id });
                    if (code != 0) return;
                    messageVisible.value = true;
                    Object.assign(messageFormState, data);
                }
            
 



               
               
        
onMounted(() => {
    GetDepartmentList()
    if (isDeptManager.value) {
        formSearch.departmentId = useState.$state.departmentId;
    }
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
    .centerChunk{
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

            .ant-table-thead > tr > th {
                background: #fafafa;
                font-weight: 600;
                color: #262626;
                border-bottom: 1px solid #f0f0f0;
            }

            .ant-table-tbody > tr {
                transition: all 0.3s;

                &:hover > td {
                    background: #f5f7fa;
                }

                > td {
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
        
