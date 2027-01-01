
<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}员工异动</p><a-divider />
        
                <a-form 
                    ref="formRef"    
                    :model="formData"
                    :rules="formRules"
                    v-bind="{ 
                        labelCol: { style: { width: '180px' } } 
                    }"
                    @finish="OnSubmit">
                    <a-row :gutter="24">

                        <a-col :span="12">
                            <a-form-item label="员工" name="userid">
                                <a-select v-model:value="formData.userid" placeholder="请选择员工" show-search
                                    :filter-option="filterOption" @change="OnUserChange">
                                    <a-select-option v-for="item in userList" :key="item.id" :value="item.id" :label="item.name">
                                        {{ item.name }} ({{ item.username }})
                                    </a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>
                        
                        <a-col :span="12">
                            <a-form-item label="异动类型" name="changetype">
                                <a-select v-model:value="formData.changetype" placeholder="请选择异动类型">
                                    <a-select-option value="岗位调动">岗位调动</a-select-option>
                                    <a-select-option value="职级晋升">职级晋升</a-select-option>
                                    <a-select-option value="降职">降职</a-select-option>
                                    <a-select-option value="离职">离职</a-select-option>
                                    <a-select-option value="复职">复职</a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="异动日期" name="changedate">
                                <a-date-picker
                                    v-model:value="formData.changedate" format="YYYY-MM-DD"
                                    valueFormat="YYYY-MM-DD" placeholder="选择异动日期" style="width: 100%"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="原部门" name="olddepartment">
                                <a-input v-model:value="formData.olddepartment" placeholder="请输入原部门"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="新部门" name="newdepartment">
                                <a-select v-model:value="formData.newdepartment" placeholder="请选择新部门" allowClear>
                                    <a-select-option v-for="item in departmentList" :key="item.id" :value="item.name">
                                        {{ item.name }}
                                    </a-select-option>
                                </a-select>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="原岗位" name="oldposition">
                                <a-input v-model:value="formData.oldposition" placeholder="请输入原岗位"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="新岗位" name="newposition">
                                <a-input v-model:value="formData.newposition" placeholder="请输入新岗位"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="原职级" name="oldlevel">
                                <a-input v-model:value="formData.oldlevel" placeholder="请输入原职级"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="12">
                            <a-form-item label="新职级" name="newlevel">
                                <a-input v-model:value="formData.newlevel" placeholder="请输入新职级"/>
                            </a-form-item>
                        </a-col>

                        <a-col :span="24">
                            <a-form-item label="异动原因" name="changereason">
                                <a-textarea v-model:value="formData.changereason" placeholder="请输入异动原因" :rows="3"/>
                            </a-form-item>
                        </a-col>
                        
                    <a-col :span="24">
                        <a-form-item :wrapper-col="{ span: 10, offset: 10 }">
                            <a-button type="primary" html-type="submit">提交</a-button>
                            <a-button style="margin-left: 10px" @click="OnReset">重置</a-button>
                        </a-form-item>
                    </a-col>
                
                    </a-row>
                </a-form>
            
    </div>
</template>
<script setup>
import { message } from "ant-design-vue";
import dayjs from "dayjs";
import { POST } from "@/utils/axios";
import { useStore } from "@/store";
const useState = useStore();
const router = useRouter();
const route = useRoute();

const formRef = ref(null);
const formData = reactive({ shenhe: '待审核' });
const formRules = reactive({
    userid: [{ required: true, message: '请选择员工!', trigger: 'change' }],
    changetype: [{ required: true, message: '请选择异动类型!', trigger: 'change' }],
    changedate: [{ required: true, message: '请选择异动日期!', trigger: 'change' }],
});

const userList = ref([]);
const departmentList = ref([]);

const GetUserList = async () => {
    const { code, data } = await POST('/user/page', { page: 1, limit: 999 });
    if (code == 0) userList.value = data.list || [];
}
const GetDepartmentList = async () => {
    const { code, data } = await POST('/department/list', {page: 1, limit: 9999});
    if (code == 0) departmentList.value = Array.isArray(data) ? data : (data?.list || []);
}

const filterOption = (input, option) => {
    return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0;
}

const OnUserChange = (val) => {
    const user = userList.value.find(i => i.id === val);
    if (user) {
        formData.username = user.name;
    }
}

const OnSubmit = async (values) => {
    const { id } = formData;
    const data = Object.assign(values, formData, {
        id,
        adduserid: useState.$state.userid,
        addusername: useState.$state.name || useState.$state.username,
    });
    const { code } = await POST(`/employeechange/${id != undefined ? "update" : "save"}`, data);
    if (code != 0) return message.error('操作失败');
    message.success('操作成功');
    router.push('/employeeChangeList');
}
const OnReset = () => {
    formRef.value.resetFields();
}

onMounted(() => {
    GetUserList();
    GetDepartmentList();
    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);
            Object.assign(formData, editObj);
        })
    }
})
onBeforeUnmount(() => {})
</script>
<style lang="scss" scoped>
.CreateTemplate {
    min-height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 24px 0;

    .title {
        font-size: 24px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        line-height: 1.4;
        padding: 0 24px;
    }

    :deep(.ant-divider) {
        margin: 16px 0 24px 0;
        border-color: #e5e7eb;
    }
    :deep(.ant-form) {
        flex: 1;
        padding: 0 24px;
        box-sizing: border-box;
    }
    :deep(.ant-row) {
        margin-left: 0 !important;
        margin-right: 0 !important;
    }
}
</style>
