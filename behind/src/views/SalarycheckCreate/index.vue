<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}薪资查看</p><a-divider />

        <a-form ref="formRef" :model="formData" :rules="formRules" v-bind="{
            labelCol: { style: { width: '180px' } }
        }" @finish="OnSubmit">
            <a-row :gutter="24">

                <a-col :span="12">
                    <a-form-item label="基本薪资" name="basicsalary">
                        <a-textarea v-model:value="formData.basicsalary" placeholder="请输入基本薪资"
                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="奖金" name="bonus">
                        <a-textarea v-model:value="formData.bonus" placeholder="请输入奖金"
                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="扣款项" name="deduction">
                        <a-textarea v-model:value="formData.deduction" placeholder="请输入扣款项"
                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="实发薪资" name="actualsalary">
                        <a-input v-model:value="formData.actualsalary" placeholder="请输入实发薪资" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="薪资发放日期" name="salarypaymentdate">
                        <a-input v-model:value="formData.salarypaymentdate" placeholder="请输入薪资发放日期" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="备注" name="remarks">
                        <a-textarea v-model:value="formData.remarks" placeholder="请输入备注"
                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="用户姓名" name="username">
                        <a-select v-model:value="formData.username" :options="usernameSelectList"
                            @focus="GetUsernameClassify" allowClear placeholder="请选择用户姓名">
                        </a-select>
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="补贴" name="subsidies">
                        <a-input-number v-model:value="formData.subsidies" :min="0" :max="99999999999" />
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
import { GetAppApiUrl, SetImgUrl } from "@/utils/auth/index";;
const apiUrl = GetAppApiUrl();
import { POST } from "@/utils/axios";
import "@wangeditor/editor/dist/css/style.css";
const router = useRouter();

const formRef = ref(null);
const formData = reactive({});
const validateRequiredNonNegativeNumber = async (_rule, value) => {
    if (value === undefined || value === null || value === "") {
        return Promise.reject("请输入实发薪资");
    }
    const amount = Number(value);
    if (Number.isNaN(amount)) {
        return Promise.reject("请输入有效的金额");
    }
    if (amount < 0) {
        return Promise.reject("金额不能为负数");
    }
    return Promise.resolve();
};
const validateOptionalNonNegativeNumber = async (_rule, value) => {
    if (value === undefined || value === null || value === "") {
        return Promise.resolve();
    }
    const amount = Number(value);
    if (Number.isNaN(amount)) {
        return Promise.reject("请输入有效的金额");
    }
    if (amount < 0) {
        return Promise.reject("金额不能为负数");
    }
    return Promise.resolve();
};
const formRules = reactive({
    basicsalary: [
        {
            required: true,
            message: "请输入基本薪资",
            trigger: "blur",
        }
    ],
    actualsalary: [
        {
            validator: validateRequiredNonNegativeNumber,
            trigger: "blur",
        }
    ],
    subsidies: [
        {
            validator: validateOptionalNonNegativeNumber,
            trigger: "change",
        }
    ],
    username: [
        {
            required: true,
            message: "请选择用户姓名",
            trigger: "change",
        }
    ],
});

const GetBase64 = (img, callback) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result));
    reader.readAsDataURL(img);
}

const mode = 'default';
const toolbarConfig = {
    excludeKeys: [
        "group-video", "fullScreen"
    ]
};
const editorConfig = {
    placeholder: '请输入内容...',
    MENU_CONF: {
        uploadImage: {
            server: `${apiUrl}/api/file/upload`,
            fieldName: 'file',
            methods: 'post',
            onSuccess(file, res) { },
            customInsert(res, insertFn) {
                const { code, data } = res;
                if (code != 0) return;
                const { url, alt, href } = data;
                insertFn(SetImgUrl(url), alt, href);
            },
        },
    },
};

const usernameSelectList = ref([]);

const OnSubmit = async (values) => {
    const { id } = formData;
    const matchedUser = usernameSelectList.value.find((item) => item.value == values.username);
    const data = Object.assign({}, formData, values, {
        id,
        userid: matchedUser?.id ?? formData.userid ?? "",
        actualsalary: values.actualsalary === "" ? undefined : Number(values.actualsalary),
        subsidies: values.subsidies === "" ? undefined : values.subsidies,
    });
    if (!data.userid) {
        return message.error("请选择用户姓名");
    }
    const { code, msg } = await POST(`/salarycheck/${id != undefined ? "update" : "save"}`, data);
    if (code != 0) {
        return message.error(msg || (id != undefined ? "修改失败" : "录入失败"));
    }
    message.success(id != undefined ? "修改成功" : "录入成功");
    router.push({ name: "SalarycheckList" });
}

const OnReset = () => {
    formRef.value.resetFields();
}

const GetUsernameClassify = async () => {
    const { code, data } = await POST('/user/list');
    if (code != 0) return;
    usernameSelectList.value = data.map(i => {
        return Object.assign(i, {
            value: i.name,
            label: i.name
        })
    })
}

onMounted(() => {
    GetUsernameClassify();
    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);
            Object.assign(formData, editObj, {});
        })
    }
})

onBeforeUnmount(() => {
})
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

    :deep(.ant-image) {
        width: 100%;
        height: 100px;

        .ant-image-img {
            height: 100%;
        }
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

    .toolbarAndeditor {
        border-radius: 8px;

        :deep(.w-e-toolbar) {
            border-top-left-radius: 8px;
            border-top-right-radius: 8px;
        }
    }
}
</style>
