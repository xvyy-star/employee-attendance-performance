<template>
    <div class="OnlineService">
        <div class="container clearfix">
            <div class="people-list" id="people-list">
                <div class="search">
                    <input type="text" placeholder="搜索联系人" v-model="searchVal" />
                    <i class="fa fa-search"></i>
                </div>
                <ul class="list">
                    <template v-for="(i, idx) in filteredUserList" :key="idx">
                        <li class="clearfix" @click="UserClick(i)" :class="{ 'active': i.activeFlag }">
                            <img :src="SetImgUrl(i?.avatarurl)" v-if="i?.avatarurl" alt="{{ i?.name }}" />
                            <img src="https://s3-us-west-2.amazonaws.com/s.cdpn.io/195612/chat_avatar_02.jpg" v-else alt="默认头像" />
                            <div class="about">
                                <div class="name">{{ i?.name }}</div>
                                <div class="status">
                                    <i class="fa fa-circle online"></i> {{ GetUserIdentity(i) }}
                                </div>
                            </div>
                        </li>
                    </template>
                </ul>
            </div>

            <div class="chat">
                <div class="chat-header clearfix">
                    <img :src="SetImgUrl(tarUserObj?.avatarurl)" v-if="tarUserObj?.avatarurl" />
                    <img src="https://s3-us-west-2.amazonaws.com/s.cdpn.io/195612/chat_avatar_01_green.jpg" v-else alt="默认头像" />
                    <div class="chat-about">
                        <div class="chat-with">{{ tarUserObj?.name }}</div>
                        <div class="chat-status"><i class="fa fa-circle online"></i> {{ GetUserIdentity(tarUserObj) }}</div>
                    </div>
                    <div class="header-actions">
                     
                    </div>
                </div>
                <!-- end chat-header -->
                <div class="chat-history" ref="onlineServiceRef">
                    <ul>
                        <template v-if="!tarUserObj?.name">
                            <li class="empty-state">
                                <i class="fa fa-comments-o"></i>
                                <p>请从左侧选择一个联系人开始聊天</p>
                            </li>
                        </template>
                        <template v-else-if="useState.$state.messagesObj['user' + tarUserId]?.length === 0">
                            <li class="empty-state">
                                <i class="fa fa-comments-o"></i>
                                <p>暂无聊天记录，开始您的第一次对话吧！</p>
                            </li>
                        </template>
                        <template v-for="(i,idx) in useState.$state.messagesObj['user' + tarUserId]" :key="idx">
                            <li class="clearfix" v-if="i.fromId != useState.$state.userid">
                                <div class="message-data">
                                    <span class="message-data-name">
                                        <i class="fa fa-circle online"></i> {{ i?.name }}
                                    </span>
                                    <span class="message-data-time">{{ i?.updateTime }}</span>
                                </div>
                                <div class="message my-message">
                                    <div v-if="i.contentType == '0'" class="text">{{ i.content }}</div>
                                    <a-image v-else-if="i.contentType == '1'" :width="200" :src="SetImgUrl(i.content)" />
                                    <div class="file-chunk" v-else-if="i.contentType == '2'">
                                        <component :is="GetFileExtension(i.url)" />
                                        <a :href="SetImgUrl(i.url)">{{ i.content }}</a>
                                    </div>
                                </div>
                            </li>

                            <li v-else>
                                <div class="message-data align-right">
                                    <span class="message-data-time">{{ i?.updateTime }}</span> &nbsp;
                                    &nbsp; <span class="message-data-name">{{ i?.name }}</span>
                                </div>
                                <div class="message other-message" :class="{'seen': i.seen}">
                                    <div v-if="i.contentType == '0'" class="text">{{ i.content }}</div>
                                    <a-image v-else-if="i.contentType == '1'" :width="200" :src="SetImgUrl(i.content)" />
                                    <div class="file-chunk" v-else-if="i.contentType == '2'">
                                        <component :is="GetFileExtension(i.url)" />
                                        <a :href="SetImgUrl(i.url)">{{ i.content }}</a>
                                    </div>
                                    <span class="message-status" v-if="i.seen"><i class="fa fa-check-double"></i></span>
                                </div>
                            </li>
                        </template>
                    </ul>
                    <div class="typing-indicator" v-if="isTyping">
                        <div class="dot"></div>
                        <div class="dot"></div>
                        <div class="dot"></div>
                    </div>
                </div>
                <!-- end chat-history -->

                <div class="chat-message clearfix">
                    <div class="message-tools">
                        <button class="tool-btn">
                            <SmileOutlined @click="EmojiClick" style="font-size: 18px;" />
                        </button>
                        <EmojiPicker v-if="emojiShow" @select="OnSelectEmoji"></EmojiPicker>
                        <a-upload name="file" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`" style="margin-left: 10px;" @change="PhotoUploadChange">
                            <button class="tool-btn">
                                <PictureOutlined style="font-size: 18px;" />
                            </button>
                        </a-upload>
                        <a-upload name="file" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`" style="margin-left: 10px" @change="FileUploadChange">
                            <button class="tool-btn">
                                <PaperClipOutlined style="font-size: 18px;" />
                            </button>
                        </a-upload>
                    </div>
                    <a-textarea
                        name="message-to-send"
                        id="message-to-send"
                        v-model:value="contentVal"
                        placeholder="输入消息..."
                        :auto-size="{ minRows: 3, maxRows: 6 }"
                        @pressEnter="SendMessage(0)"
                    />
                    <button class="send-btn" @click="SendMessage(0)" :disabled="!contentVal.trim()">发送</button>
                </div>
                <!-- end chat-message -->
            </div>
            <!-- end chat -->
        </div>
        <!-- end container -->
    </div>
</template>
<script setup>
import EmojiPicker from 'vue3-emoji-picker';
import { message } from 'ant-design-vue';
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
const apiUrl = GetAppApiUrl();
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
import router from '@/router';
const useState = useStore();
const searchVal = ref("");
const userList = ref([]);
const toName = ref("");
const tarUserObj = reactive({});
const tarUserId = ref("");
const contentVal = ref("");
const onlineServiceRef = ref(null);
const emojiShow = ref(false);
const isTyping = ref(false);
const GetUserIdentity = (user = {}) => {
    const roleMap = {
        HR: '人事',
        DEPT_MANAGER: '部门负责人',
        EMPLOYEE: '普通员工',
    };
    const roleLabel = roleMap[user?.backendrole] || '普通员工';
    return user?.departmentname ? `${roleLabel} · ${user.departmentname}` : roleLabel;
};
// 过滤用户列表
const filteredUserList = computed(() => {
    if (!searchVal.value.trim()) return userList.value;
    return userList.value.filter(user =>
        user.name.toLowerCase().includes(searchVal.value.toLowerCase())
    );
});
// 获取
const GetUserList = async () => {
    const { code, data, msg } = await POST('/user/customerServiceList', {});
    if (code != 0) {
        message.error(msg || '获取客服员工失败');
        return;
    }
    const serviceUsers = Array.isArray(data) ? data : [];
    if (!serviceUsers.length) {
        userList.value = [];
        tarUserId.value = "";
        Object.keys(tarUserObj).forEach((key) => delete tarUserObj[key]);
        return;
    }
    HandleUserList(serviceUsers, true);
};
// 点击用户
const UserClick = (i) => {
    const { id, name } = i;
    toName.value = name;
    Object.assign(tarUserObj, i);
    userList.value = userList.value.map((res, idx) => {
        return { ...res, activeFlag: i.id == res.id ? true : false };
    });
    tarUserId.value = id;
    useState.GetHistoryMessageList(0, 50, id, onlineServiceRef);
    setTimeout(() => {
        onlineServiceRef.value.scrollTop = onlineServiceRef.value.scrollHeight;
    }, 0);
};
// 发送信息
const SendMessage = async (contentType) => {
    if (!tarUserObj?.id) {
        message.error("请先选择一位客服");
        return;
    }
    if (contentType == 0 && contentVal.value.trim().length <= 0) {
        message.error("发送信息不能为空");
        return;
    }
    const { id } = tarUserObj;
    let { userid, name, avatarurl } = useState.$state;
    useState.SendSocket(
        userid,
        id,
        avatarurl,
        name,
        contentType,
        contentVal.value.trim()
    );
    contentVal.value = "";
    setTimeout(() => {
        onlineServiceRef.value.scrollTop = onlineServiceRef.value.scrollHeight;
    }, 0);
};
// 上传图片
const PhotoUploadChange = (info) => {
    if (!tarUserObj?.id) {
        message.error("请先选择一位客服");
        return;
    }
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        const { id } = tarUserObj;
        let { userid, name, avatarurl } = useState.$state;
        useState.SendSocket(userid, id, avatarurl, name, 1, info.file.response.data.url, 5);
    }
    if (info.file.status === 'error') {
        message.error('upload error');
    }
};
const FileUploadChange = (info) => {
    if (!tarUserObj?.id) {
        message.error("请先选择一位客服");
        return;
    }
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        const { id } = tarUserObj;
        let { userid, name, avatarurl } = useState.$state;
        useState.SendSocket(userid, id, avatarurl, name, 2, GetMessageStr(info.file.response.data.name), 7, info.file.response.data.url, info.file.size);
    }
    if (info.file.status === 'error') {
        message.error('upload error');
    }
};
const GetFileExtension = (fileName) => {
    let str = "";
    switch (fileName.split(".").pop()) {
        case "docx":
            str = "FileWordOutlined";
            break;
        case "xlsx":
            str = "FileExcelOutlined";
            break;
        case "ppt":
            str = "FilePptOutlined";
            break;
        case "pdf":
            str = "FilePdfOutlined";
            break;
        case "txt":
            str = "FileTextOutlined";
            break;
        case "zip":
            str = "FileZipOutlined";
            break;
        case "jpg":
            str = "FileJpgOutlined";
            break;
        case "mp4":
            str = "VideoCameraOutlined";
            break;
        case "webp":
        case "png":
        case "jpeg":
            str = "FileImageOutlined";
            break;
        case "gif":
            str = "FileGifOutlined";
            break;
        default:
            break;
    }
    return str;
};
const GetMessageStr = (fileName) => {
    let str = "";
    switch (fileName.split(".").pop()) {
        case "docx":
        case "xlsx":
        case "ppt":
        case "pdf":
        case "txt":
        case "zip":
        case "mp4":
            str = "[文件]";
            break;
        case "jpg":
        case "webp":
        case "png":
        case "jpeg":
        case "gif":
            str = "[图片]";
            break;
        default:
            str = fileName;
            break;
    }
    return str;
};
// 表情
const EmojiClick = () => {
    emojiShow.value = !emojiShow.value;
};
// 选中表情
const OnSelectEmoji = (emoji) => {
    contentVal.value = `${contentVal.value} ${emoji.i}`;
    emojiShow.value = false;
};
// arr 用户列表 flag 是否获取用户记录
const HandleUserList = (arr, flag) => {
    // 用户列表
    let newArr = arr.map(async (res, idx) => {
        const { id, name } = res;
        let resultLoad;
        if (flag && idx === 0) {
            // 默认第一个用户聊天记录
            // resultLoad = await useState.GetHistoryMessageList(0, 50,  res.fuserid, onlineServiceRef);
            // 默认为第一个聊天对象
            toName.value = name;
            // 默认第一个用户id
            tarUserId.value = id;
            // 默认第一个用户信息
            Object.assign(tarUserObj, res);
        }
        useState.$state.messagesObj["user" + id] = [];
        useState.GetHistoryMessageList(0, 50, id);
        return {
            ...res,
            activeFlag: id == tarUserId.value ? true : false,
        };
    });
    Promise.all(newArr).then((res) => {
        userList.value = res;
    });
};
const userMessage = reactive({})
onMounted(() => {
    const { messageVal } = history.state;
    if(messageVal) {
        nextTick(() => {
            let messageObj = JSON.parse(messageVal)
            Object.assign(userMessage, messageObj);
            GetUserList();
        })
    } else {
        GetUserList();
    }
});
</script>
<style lang="scss" scoped>
@import url('https://fonts.googleapis.com/css?family=Lato:400,700');
$green: #86bb71;
$blue: #94c2ed;
$orange: #e38968;
$gray: #92959e;
// 颜色变量
$primary: #5B8FF9;
$primary-light: #E8F3FF;
$primary-dark: #396AF6;
$success: #52C41A;
$warning: #FAAD14;
$danger: #FF4D4F;
$gray-100: #F7F8FA;
$gray-200: #E8E8E8;
$gray-300: #D9D9D9;
$gray-400: #BFBFBF;
$gray-500: #8C8C8C;
$gray-600: #595959;
$gray-700: #434343;
$gray-800: #262626;
$white: #FFFFFF;
$black: #000000;

// 动画变量
$transition: all 0.3s ease;
$border-radius: 12px;
$box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
$hover-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.12);

*, *:before, *:after {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
}

.OnlineService {
    width: 100%;
    min-height: 100vh;
    padding: 20px 0;
    background-color: #F0F2F5;
}

.container {
    max-width: 1200px;
    background: $white;
    border-radius: $border-radius;
    display: flex;
    margin: 0 auto;
    box-shadow: $box-shadow;
    overflow: hidden;
}

.people-list {
    width: 320px;
    background: $white;
    border-right: 1px solid $gray-200;
    display: flex;
    flex-direction: column;

    .search {
        padding: 16px;
        border-bottom: 1px solid $gray-200;

        input {
            border-radius: 24px;
            border: 1px solid $gray-200;
            padding: 10px 16px 10px 40px;
            color: $gray-800;
            background: $gray-100;
            width: 100%;
            font-size: 14px;
            transition: $transition;

            &:focus {
                outline: none;
                border-color: $primary;
                box-shadow: 0 0 0 2px rgba(91, 143, 249, 0.2);
            }
        }

        .fa-search {
            position: absolute;
            left: 32px;
            top: 30px;
            color: $gray-400;
            font-size: 14px;
        }
    }

    ul {
        padding: 8px;
        height: calc(100vh - 72px);
        list-style: none;
        overflow-y: auto;
        -webkit-overflow-scrolling: touch;

        &::-webkit-scrollbar {
            width: 6px;
        }

        &::-webkit-scrollbar-track {
            background: $gray-100;
            border-radius: 10px;
        }

        &::-webkit-scrollbar-thumb {
            background: $gray-300;
            border-radius: 10px;
        }

        &::-webkit-scrollbar-thumb:hover {
            background: $gray-400;
        }

        li {
            display: flex;
            align-items: center;
            padding: 12px;
            margin-bottom: 4px;
            border-radius: 8px;
            cursor: pointer;
            transition: $transition;
            position: relative;

            &:hover {
                background: $gray-100;
                transform: translateX(2px);
            }

            &.active {
                background: $primary-light;
                border-left: 3px solid $primary;
            }

            img {
                width: 48px;
                height: 48px;
                border-radius: 50%;
                object-fit: cover;
                margin-right: 12px;
                border: 2px solid transparent;
                transition: $transition;
            }

            .about {
                flex: 1;
                min-width: 0;

                .name {
                    font-weight: 600;
                    color: $gray-800;
                    font-size: 14px;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                }

                .status {
                    color: $gray-500;
                    font-size: 12px;
                    margin-top: 2px;

                    .online {
                        color: $success;
                        margin-right: 4px;
                    }
                }
            }
        }
    }
}

.chat {
    flex: 1;
    display: flex;
    flex-direction: column;
    background: $white;
    position: relative;

    .chat-header {
        padding: 16px;
        border-bottom: 1px solid $gray-200;
        display: flex;
        align-items: center;
        background: $white;
        position: sticky;
        top: 0;
        z-index: 10;
        box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);

        img {
            width: 44px;
            height: 44px;
            border-radius: 50%;
            object-fit: cover;
            margin-right: 12px;
            border: 2px solid $gray-100;
        }

        .chat-about {
            flex: 1;

            .chat-with {
                font-weight: 600;
                font-size: 16px;
                color: $gray-800;
            }

            .chat-status {
                color: $gray-500;
                font-size: 12px;
                margin-top: 2px;

                .online {
                    color: $success;
                    margin-right: 4px;
                }
            }
        }

        .header-actions {
            display: flex;
            gap: 12px;

            .action-btn {
                width: 36px;
                height: 36px;
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                background: $gray-100;
                border: none;
                color: $gray-600;
                cursor: pointer;
                transition: $transition;

                &:hover {
                    background: $primary-light;
                    color: $primary;
                }
            }
        }
    }

    .chat-history {
        // flex: 1;
        height: 600px;
        padding: 20px;
        overflow-y: auto;
        background-color: #F7F9FB;
        -webkit-overflow-scrolling: touch;

        &::-webkit-scrollbar {
            width: 6px;
        }

        &::-webkit-scrollbar-track {
            background: $gray-100;
            border-radius: 10px;
        }

        &::-webkit-scrollbar-thumb {
            background: $gray-300;
            border-radius: 10px;
        }

        &::-webkit-scrollbar-thumb:hover {
            background: $gray-400;
        }

        ul {
            list-style: none;
            height: 100%;
            display: flex;
            flex-direction: column;
        }

        .empty-state {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 100%;
            color: $gray-400;
            padding: 40px 0;

            i {
                font-size: 48px;
                margin-bottom: 16px;
                opacity: 0.5;
            }

            p {
                font-size: 14px;
            }
        }

        .message-data {
            margin-bottom: 10px;
            font-size: 12px;
            color: $gray-500;

            .message-data-name {
                font-weight: 600;
                margin-right: 8px;
            }

            .message-data-time {
                color: $gray-400;
            }

            &.align-right {
                width: 100%;
                text-align: right;
            }
        }

        .message {
            color: $white;
            padding: 12px 16px;
            line-height: 20px;
            font-size: 14px;
            border-radius: 18px;
            margin-bottom: 20px;
            max-width: 75%;
            position: relative;
            word-break: break-word;
            box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
            transition: $transition;
            display: block;
            width: fit-content;

            &:hover {
                transform: translateY(-1px);
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
            }

            &:after {
                content: '';
                position: absolute;
                width: 0;
                height: 0;
                border: 8px solid transparent;
                pointer-events: none;
            }

            .message-status {
                position: absolute;
                bottom: 6px;
                right: 10px;
                font-size: 12px;
                color: rgba(255, 255, 255, 0.7);
            }
            .file-chunk{
                .anticon{
                    margin-right: 10px;
                }
            }
        }

        .my-message {
            background: $green;
            margin-left: 0;
            margin-right: auto;
            border-top-left-radius: 4px;
            border-bottom-left-radius: 4px;

            &:after {
                bottom: 100%;
                left: 12px;
                border-bottom-color: $green;
                border-top: none;
            }
        }

        .other-message {
            background: $gray-200;
            color: $gray-800;
            margin-left: auto;
            margin-right: 0;
            border-top-right-radius: 4px;
            border-bottom-right-radius: 4px;

            &:after {
                bottom: 100%;
                right: 12px;
                border-bottom-color: $gray-200;
                border-top: none;
            }

            &.seen {
                border-left: 3px solid $primary;
            }
        }

        .typing-indicator {
            display: flex;
            align-items: center;
            justify-content: flex-start;
            margin: 10px 0;
            padding: 10px 16px;
            background: $gray-200;
            border-radius: 18px;
            width: fit-content;

            .dot {
                width: 8px;
                height: 8px;
                border-radius: 50%;
                background: $gray-500;
                margin: 0 3px;
                animation: typing 1.4s infinite both;

                &:nth-child(2) {
                    animation-delay: 0.2s;
                }

                &:nth-child(3) {
                    animation-delay: 0.4s;
                }
            }
        }
    }

    .chat-message {
        padding: 16px;
        border-top: 1px solid $gray-200;
        background: $white;
        position: relative;

        .message-tools {
            display: flex;
            gap: 12px;
            margin-bottom: 12px;

            .tool-btn {
                width: 36px;
                height: 36px;
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                background: $gray-100;
                border: none;
                color: $gray-600;
                cursor: pointer;
                transition: $transition;

                &:hover {
                    background: $primary-light;
                    color: $primary;
                }
            }
            position: relative;
            cursor: pointer;

            .v3-emoji-picker {
                position: absolute;
                left: 0;
                top: -320px;
                z-index: 999;
            }
        }

        textarea {
            width: 100%;
            border: 1px solid $gray-200;
            padding: 12px 16px;
            font: 14px/20px "Lato", Arial, sans-serif;
            margin-bottom: 12px;
            border-radius: 8px;
            resize: none;
            transition: $transition;
            background: $gray-100;

            &:focus {
                outline: none;
                border-color: $primary;
                box-shadow: 0 0 0 2px rgba(91, 143, 249, 0.2);
                background: $white;
            }
        }

        .send-btn {
            background: $primary;
            color: $white;
            border: none;
            padding: 8px 24px;
            border-radius: 24px;
            font-size: 14px;
            font-weight: 600;
            cursor: pointer;
            transition: $transition;
            float: right;

            &:hover {
                background: $primary-dark;
                transform: translateY(-1px);
                box-shadow: 0 2px 8px rgba(91, 143, 249, 0.3);
            }

            &:active {
                transform: translateY(0);
            }

            &:disabled {
                background: $gray-300;
                cursor: not-allowed;
                box-shadow: none;
            }
        }

        .file-input {
            display: none;
        }
    }
    :deep(.ant-upload) {
        display: flex;
        align-items: center;
        .tool-btn {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            background: $gray-100;
            border: none;
            color: $gray-600;
            cursor: pointer;
            transition: $transition;

            &:hover {
                background: $primary-light;
                color: $primary;
            }
        }
    }
}

// 响应式设计
@media (max-width: 768px) {
    .container {
        flex-direction: column;
    }

    .people-list {
        width: 100%;
        height: 100%;
        position: absolute;
        z-index: 100;
        transform: translateX(0);
        transition: transform 0.3s ease;

        &.hidden {
            transform: translateX(-100%);
        }
    }

    .chat {
        width: 100%;
        height: 100%;
    }

    .chat-header {
        .back-btn {
            display: flex;
        }
    }

    .message {
        max-width: 85%;
    }
}

@keyframes typing {
    0% {
        transform: scale(0.8);
        opacity: 0.5;
    }
    50% {
        transform: scale(1);
        opacity: 1;
    }
    100% {
        transform: scale(0.8);
        opacity: 0.5;
    }
}
</style>
