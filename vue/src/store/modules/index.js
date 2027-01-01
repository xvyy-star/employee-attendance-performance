import { defineStore } from "pinia";
import { POST } from "@/utils/axios";
import { userPath } from "@/utils/const/reqUrlPath";
import { socket } from "@/utils/socket";
import { message } from "ant-design-vue";
import { InfoCircleOutlined, SmileOutlined } from "@ant-design/icons-vue";
import { notification } from "ant-design-vue";
import { h } from "vue";
export const useStore = defineStore(`user:${location.port}`, {
    state: () => ({
        role: "",
        name: "",
        userid: "",
        username: "",
        avatarurl: "",
        money: 0,
        isMember: false,
        onlineServiceIsShow: false, // 在线沟通弹窗是否显示
        scrollRef: "",
        messagesObj: {},
    }),
    getters: {},
    actions: {
        SetUserInfo(state) {
            this.$patch(state);
            sessionStorage.token =
                state != undefined ? state.token : sessionStorage.token;
        },
        // 重置用户信息
        ResetUserInfo() {
            sessionStorage.clear();
            this.role = "";
            this.avatarurl = "";
            this.messagesObj = {};
            this.money = 0;
            this.isMember = false;
            this.name = '';
            this.userid = '';
            this.username = '';

        },
        // 是否登录
        async IsLogin() {
            const resultRes = await POST(`/auth/isLogin`, {});
            if (resultRes.code == 500) {
                this.ResetUserInfo();
                return false;
            }
            return true;
        },
        // 登出
        async LoginOut() {
            const resultRes = await POST(`/auth/logout`, {});
            if (resultRes.code == 500) {
                this.onlineServiceIsShow = false;
                return false;
            }
            socket.close(true);
            this.ResetUserInfo();
            return true;
        },
        // 登录
        async Login(formVal) {
            const { code, msg, data, } = await POST(`/${userPath}/login`, formVal);
            if (code == 500) {
                return msg;
            };
            this.SetUserInfo(data);
            this.GetVIP(data);
            return true;
        },
        // 人脸登录
        async HeadPortraitLogin(form) {
            const { code, data, msg } = await POST(`/${userPath}/loginByFaceCatch`, form);
            if (code == 500) {
                msg ? message.error(msg) : '';
                return false;
            };
            this.SetUserInfo(data);
            this.GetVIP(data);
            return true;
        },
        // 邮箱登录
        async EmailLogin(form) {
            const { code, data, msg } = await POST(`/${userPath}/loginByEmail`, form);
            if (code == 500) {
                msg ? message.error(msg) : '';
                return false;
            };
            this.SetUserInfo(data);
            this.GetVIP(data);
            return true;
        },
        async GetCodeImage() {
            const { code, data } = await POST(`/captchaImage`);
            if (code == 0) return data;
            else message.error("获取验证码失败");
        },
        async GetCodeEmail(username) {
            const { code } = await POST(`/${userPath}/sendEmail`, { username });
            if (code != 0) return false;
            return true;
        },
        // 注册
        async Register(form) {
            const { code, data, msg } = await POST(`/${userPath}/register`, {...form, role: 10});
            if (code == 500) {
                return msg;
            };
            return true;
        },
        async GetVIP() {
            // 企业内部系统不启用 VIP 逻辑，避免请求遗留接口 /vip/isVip
            this.isMember = false;
            return false;
        },
        async SetOnlineServiceIsShow(flag, userid = 1) {
            let resFlag = await this.IsLogin();
            if (!resFlag) return;
            this.onlineServiceIsShow = flag;
        },
        // 获取历史聊天记录
        GetHistoryMessageList(type, count, toId, ref = undefined) {
            let date = new Date();
            this.scrollRef = ref;
            POST(`/message/load`, {
                type,
                count,
                toId,
                updateTime: date.toLocaleString().replace(/\//g, "-"),
            })
                .then((res) => {
                    if (res.code == 0) {
                        this.messagesObj["user" + toId] = res.data;
                    }
                })
                .then((res) => {
                    if (res) ref.value.scrollTop = ref.value.scrollHeight;
                });
        },
        // 设置在线状态
        OnlineSocket(userid) {
            socket.online(userid);
        },
        // 发送消息示例
        // SendSocket(fromId, toId, avatarurl, name, contentType, content) {
        //     let date = new Date();
        //     let new_message = {
        //         fromId,
        //         toId,
        //         avatarurl,
        //         name,
        //         ws_type: 3,
        //         contentType,
        //         updateTime: date.toLocaleString().replace(/\//g, "-"),
        //         content,
        //     };
        //     // 鏇存柊娑堟伅
        //     this.messagesObj["user" + toId].push(new_message);
        //     socket.send(new_message, () => { });
        // },
        SendSocket(fromId, toId, avatarurl, name, contentType, content, wsType = 3, url = undefined, size = undefined) {
            let date = new Date();
            let new_message = {
                fromId,
                toId,
                avatarurl,
                name,
                ws_type: wsType,
                contentType,
                updateTime: date.toLocaleString().split('/').join('-'),
                content,
                url: url,
                size,
            };
            // 鏇存柊娑堟伅
            if (!this.messagesObj['user' + toId]) {
                this.messagesObj['user' + toId] = [];
            }
            this.messagesObj['user' + toId].push(new_message);
            socket.send(new_message, () => {});
        },
        // 处理接收消息
        DisService(message) {
            const { data } = message;
            const dataObj = JSON.parse(data);
            const { fromId, name, ws_type, content } = dataObj;
            if(ws_type == 4) {
                new Promise((resolve) => {
                    notification.open({
                        placement: 'top',
                        duration: null,
                        message: () => `通知`,
                        description:  () => `${content}`,
                        // description: () => `${dataObj.content}`,
                        icon: () => h(InfoCircleOutlined, { style: "color: #e90" }),
                    });
                    resolve(true);
                }).then((res) => {
                    // if (res) this.scrollRef.scrollTop = this.scrollRef.scrollHeight;
                });
            } else {
                new Promise((resolve) => {
                    if (!this.messagesObj["user" + fromId]) {
                        this.messagesObj["user" + fromId] = [];
                    }
                    this.messagesObj["user" + fromId].push(dataObj);
                    
                    notification.open({
                        duration: null,
                        message: () => `你有一条来自${name || '同事'}的消息`,
                        // description: () => `${dataObj.content}`,
                        icon: () => h(SmileOutlined, { style: "color: #108ee9" }),
                    });
                    resolve(true);
                }).then((res) => {
                    // if (res) this.scrollRef.scrollTop = this.scrollRef.scrollHeight;
                });
            }

        },
    },
    persist: {
        enabled: true,
        storage: sessionStorage,
        key: "front",
    },
});
