
<template>

    <div class="CreateTemplate">
        <div class="form-container">
            
                <a-form 
                    ref="formRef"    
                    :layout="'vertical'"
                    :model="formData"
                    @finish="OnSubmit">
                    <div class="form-section">
                        <h3 class="section-title">基本信息</h3>
                        
                                <a-row :gutter="24">
                                    
                    <a-col :span="12">
                        <a-form-item label="结束时间" name="endtime">
                            
                <a-date-picker
                    v-model:value="formData.endtime" format="YYYY-MM-DD HH:mm:ss"
                    valueFormat="YYYY-MM-DD HH:mm:ss" placeholder="选择时间"
                    :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }"
                    :disabled="oldFormData.endtime" />
            
                        </a-form-item>
                    </a-col>
                
                    <a-col :span="12">
                        <a-form-item label="开始时间" name="starttime">
                            
                <a-date-picker
                    v-model:value="formData.starttime" format="YYYY-MM-DD HH:mm:ss"
                    valueFormat="YYYY-MM-DD HH:mm:ss" placeholder="选择时间"
                    :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }"
                    :disabled="oldFormData.starttime" />
            
                        </a-form-item>
                    </a-col>
                
                                </a-row>
                            
                                <a-row :gutter="24">
                                    
                    <a-col :span="12">
                        <a-form-item label="申请名称" name="applicationname">
                            
                        <a-input v-model:value="formData.applicationname"
                            placeholder="请输入申请名称"
                            :disabled="oldFormData.applicationname"/>
                    
                        </a-form-item>
                    </a-col>
                
                                </a-row>
                            
                    </div>
                    <div class="form-section">
                        <a-row :gutter="24">
                            
                                
                    <a-col :span="12">
                        <a-form-item label="申请原因" name="reasonforapplication">
                            
                        <a-textarea class="form-control" v-model:value="formData.reasonforapplication" placeholder="请输入申请原因"
                            :auto-size="{ minRows: 10, maxRows: 10 }" :disabled="oldFormData.reasonforapplication"/>
                    
                        </a-form-item>
                    </a-col>
                
                            
                                
                    <a-col :span="12">
                        <a-form-item label="图片" name="photo">
                            
                            <a-upload 
                                v-model:file-list="formData.photo" 
                                name="file" 
                                list-type="picture-card"
                                class="cover-uploader" 
                                :show-upload-list="false" 
                                :action="`${apiUrl}/api/file/upload`"
                                :maxCount="1"
                                @change="PhotoUploadChange"
                                :disabled="oldFormData.photo">
                                <a-image v-if="photoImageUrl" :src="photoImageUrl" :preview="false" />
                                <a-image v-else-if="formData.photo" :src="SetImgUrl(formData.photo[0].url)" :preview="false" />
                                <div v-else class="coverDefault">
                                    <PlusOutlined />
                                    <div class="ant-upload-text">上传图片</div>
                                </div>
                            </a-upload>
                        
                        </a-form-item>
                    </a-col>
                
                            
                        </a-row>
                    </div>
                    <div class="form-actions">
                        <a-button type="primary" html-type="submit" size="large">提交</a-button>
                        <a-button size="large" @click="OnReset">重置</a-button>
                    </div>
                </a-form>
            
        </div>
    </div>
        
</template>
<script setup>
import { message } from 'ant-design-vue';
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
const apiUrl = GetAppApiUrl();
import { POST } from '@/utils/axios';
import dayjs from 'dayjs';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css';
import { useStore } from '@/store';
const useState = useStore();
const router = useRouter();
const route = useRoute();


                    // 基础form相关
                    const formRef = ref(null);
                    const formData = reactive({});
                    const oldFormData = reactive({});
                    const formRules = reactive({
                        
                    });
                    const photoImageUrl = ref();
                          
                        const PhotoUploadChange = info => {
                            if (info.file.status === 'uploading') {
                                return;
                            }
                            if (info.file.status === 'done') {
                                // Get this url from response in real world.
                                GetBase64(info.file.originFileObj, base64Url => {
                                    photoImageUrl.value = base64Url;
                                });
                            }
                            if (info.file.status === 'error') {
                                message.error('上传失败！');
                            }
                        }
                    
                    const GetBase64 = (img, callback) => {
                        const reader = new FileReader();
                        reader.addEventListener('load', () => callback(reader.result));
                        reader.readAsDataURL(img);
                    }
                

const mode = 'default';
const toolbarConfig = {};
const editorConfig = {
    placeholder: '请输入内容...',
    MENU_CONF: {
        'uploadImage': {
            server: `${apiUrl}/api/file/upload`,
            fieldName: 'file',
            methods: 'post',
            // 单个文件上传成功之后
            onSuccess(file, res) {

            },
            // 自定义插入图片
            customInsert(res, insertFn) {
                const { code, data } = res;
                if (code == 0) {
                    const { url, alt, href } = data;
                    insertFn(SetImgUrl(url), alt, href);
                }
            },
        }
    }
}

                



                    // 提交
                    const OnSubmit = async (values) => {
                        try {
                            const { id, shenheid, adduserid, addusername } = formData;
                            const data = Object.assign(values, {
                                id: id ? id : undefined,
                                shenheid,
                                adduserid,
                                addusername,
                                shenhe: '待审核',
                                
                            photo: formData.photo ? formData.photo[0]?.url == undefined ? formData.photo[0]?.response?.data?.url : formData.photo[0]?.url : undefined,
                        
                            });
                            const { code } = await POST(`/fundapplication/${id ? "update" : "save"}`, data);
                            if (code != 0) return message.error(`${id ? "更新" : "创建"}失败`);
                            router.push('/FundapplicationList');
                        } catch (error) {
                            message.error('提交表单时发生错误');
                            console.error('Form submission failed:', error);
                        }
                    }
                    // 重置表单
                    const OnReset = () => {
                        formRef.value?.resetFields?.();
                    }
                
onMounted(() => {
    
    const { type, editVal } = history.state;
    if (type) {
        nextTick(() => {
            let editObj = JSON.parse(editVal)
            let { } = editObj;
            if (type == 1) {
                nextTick(() => {
                    const editObj = JSON.parse(editVal);
                     
                        Object.assign(formData, editObj, {
                            
                            photo: [Object.assign({}, { url: editObj.photo })],
                        
                        });
                    
                })
            } else if(type === 6) {
                const { userid, username } = useState.$state;
                const obj = {};
                for(let i in editObj) {
                    if(i == 'id') {
                        obj['shenheid'] = editObj['id'];
                    } else obj[i] = editObj[i];
                }                
                 
                        Object.assign(formData, obj, {
                            
                            photo: [Object.assign({}, { url: editObj.photo })],
                        
                        });
                    
                 
                        Object.assign(oldFormData, formData);
                    
                return; 
            }
        })
    }
})

// 组件销毁时，也及时销毁编辑器
onBeforeUnmount(() => {
    
})
                        
        
</script>
<style lang="scss" scoped>

.CreateTemplate {
    .form-container {
        background: #ffffff;
        border: 1px solid #e8e8e8;
        border-radius: 8px;
        padding: 24px;
        max-width: 1200px;
        margin: 0 auto;
    }

    .form-section {
        margin-bottom: 32px;
        padding-bottom: 24px;
        border-bottom: 1px solid #f0f0f0;

        &:last-child {
            border-bottom: none;
            margin-bottom: 0;
        }

        .section-title {
            margin: 0 0 20px 0;
            font-size: 18px;
            font-weight: 600;
            color: #262626;
            padding-bottom: 8px;
            border-bottom: 2px solid all.$mainBack;
            display: inline-block;
        }
    }

    .form-actions {
        text-align: center;
        padding-top: 24px;
        border-top: 1px solid #f0f0f0;

        .ant-btn {
            min-width: 120px;
            height: 40px;
            margin: 0 8px;
        }
    }

    // 表单项样式
    :deep(.ant-form) {
        .ant-form-item {
            margin-bottom: 20px;

            .ant-form-item-label > label {
                font-weight: 500;
                color: #262626;
            }
        }
    }

    // 输入框样式
    :deep(.ant-input) {
        border-radius: 6px;
        border-color: #d9d9d9;
        transition: all 0.2s ease;

        &:focus {
            border-color: all.$mainBack;
            box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
        }

        &:hover {
            border-color: all.$mainBack;
        }
    }

    // 数字输入框
    :deep(.ant-input-number) {
        width: 100%;

        .ant-input-number-input {
            border-radius: 6px;
        }
    }

    // 日期选择器
    :deep(.ant-picker) {
        width: 100%;
        border-radius: 6px;
        border-color: #d9d9d9;
        transition: all 0.2s ease;

        &:focus {
            border-color: all.$mainBack;
            box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
        }

        &:hover {
            border-color: all.$mainBack;
        }
    }

    // 选择器
    :deep(.ant-select) {
        .ant-select-selector {
            border-radius: 6px;
            border-color: #d9d9d9;
            transition: all 0.2s ease;
        }

        &.ant-select-focused .ant-select-selector {
            border-color: all.$mainBack;
            box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
        }

        &:hover .ant-select-selector {
            border-color: all.$mainBack;
        }
    }

    // 文本域
    :deep(.ant-input) {
        &.form-control {
            border-radius: 6px;
            resize: none;
        }
    }

    // 按钮样式
    :deep(.ant-btn) {
        border-radius: 6px;
        font-weight: 500;
        transition: all 0.2s ease;

        &.ant-btn-primary {
            background: all.$mainOperaBack;
            border-color: all.$mainOperaBack;

            &:hover {
                background: all.$hoverOperaBack;
                border-color: all.$hoverOperaBack;
            }

            &:focus {
                background: all.$mainOperaBack;
                border-color: all.$mainOperaBack;
            }
        }
    }

    // 图片上传样式
    .cover-uploader {
        :deep(.ant-upload) {
            width: 120px;
            height: 120px;
            border: 2px dashed #d9d9d9;
            border-radius: 8px;
            background: #fafafa;
            transition: all 0.2s ease;

            &:hover {
                border-color: all.$mainBack;
                background: #f0f8ff;
            }

            .coverDefault {
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                height: 100%;
                color: #8c8c8c;

                .ant-upload-text {
                    margin-top: 8px;
                    font-size: 12px;
                }
            }
        }

        :deep(.ant-image) {
            width: 100%;
            height: 100%;
            border-radius: 6px;
            overflow: hidden;

            .ant-image-img {
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
        }
    }
}

// 响应式优化
@media (max-width: 768px) {
    .createTemplate {
        padding: 12px;

        .form-container {
            padding: 16px;
        }

        .form-section {
            margin-bottom: 24px;
            padding-bottom: 16px;

            .section-title {
                font-size: 16px;
                margin-bottom: 16px;
            }
        }

        :deep(.ant-col) {
            margin-bottom: 16px;

            &:last-child {
                margin-bottom: 0;
            }
        }

        .form-actions {
            .ant-btn {
                width: 100%;
                margin: 8px 0;
                min-width: auto;
            }
        }
    }
}
        
</style>
            