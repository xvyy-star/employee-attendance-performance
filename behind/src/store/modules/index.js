import { defineStore } from "pinia";
import { POST } from "@/utils/axios";
import { userPath, useradminPath } from "@/utils/const/reqUrlPath";
import roleNameRoutes from "@/utils/const/routerConst";
import router from "@/router";
import { socket } from "@/utils/socket";
import { SmileOutlined } from "@ant-design/icons-vue";
import { notification } from "ant-design-vue";
import { h } from "vue";

const rootModules = import.meta.glob("../../views/**/index.vue");
const staticHomeRouteNames = new Set(["PersonalCenter", "ChangePassword"]);

const normalizeRouteMeta = (meta = {}, routeName = "") => {
    const newMeta = { ...meta };
    if (routeName === "OvertimeList") {
        newMeta.parentTitle = "考勤打卡管理";
    }
    return newMeta;
};

export const useStore = defineStore("router", {
    state: () => ({
        role: "0",
        backendrole: "",
        userid: "",
        username: "",
        name: "",
        avatarurl: "",
        departmentId: undefined,
        departmentname: "",
        routes: [],
        messagesObj: {},
        scrollRef: undefined,
    }),
    getters: {
        gettersRouter() {
            return roleNameRoutes;
        },
        isHr(state) {
            return state.backendrole === "HR";
        },
        isAdmin(state) {
            return state.backendrole === "ADMIN";
        },
        isDeptManager(state) {
            return state.backendrole === "DEPT_MANAGER";
        },
        canManageUsers() {
            return this.isHr;
        },
        canApproveBusiness() {
            return this.isDeptManager;
        },
    },
    actions: {
        GetReqUrl(type = "data") {
            return type === "auth" ? useradminPath : userPath;
        },
        async ConfigRouter(infoData = undefined) {
            const backendrole = infoData?.backendrole || this.$state.backendrole;
            if (!backendrole || !this.gettersRouter[backendrole]) return false;
            const resultArr = this.gettersRouter[backendrole].map((item) => ({
                path: item.path,
                name: item.name,
                meta: normalizeRouteMeta(item.meta, item.name),
                icon: item.icon,
                component: rootModules[`../../views/${item.name}/index.vue`],
            }));
            const dynamicRoutes = resultArr.filter((item) => !staticHomeRouteNames.has(item.name));
            this.routes = [].concat(dynamicRoutes);
            return this.DisRoutesData(dynamicRoutes);
        },
        async DisRoutesData(arr) {
            const results = await Promise.all(
                arr.map((item) => {
                    return new Promise((resolve) => {
                        if (!router.hasRoute(item.name)) {
                            router.addRoute("Home", item);
                        }
                        setTimeout(() => resolve(router.hasRoute(item.name)), 0);
                    });
                })
            );
            return !results.some((item) => item === false);
        },
        SetUserInfo(state) {
            if (!state) return;
            this.$patch(state);
            sessionStorage.token = state.token || sessionStorage.token;
        },
        ResetUserInfo() {
            sessionStorage.clear();
            this.$reset();
        },
        async Login(userInfo) {
            const { code, msg, data } = await POST(`/${this.GetReqUrl("auth")}/login`, userInfo);
            if (code != 0) return msg;
            this.SetUserInfo(data);
            await this.ConfigRouter(data);
            return true;
        },
        async IsLogin() {
            const { code, data } = await POST("/auth/isAdminLogin");
            if (code == 500) return false;
            if (String(data || "").includes("false")) return false;
            return Boolean(this.$state.backendrole);
        },
        async LoginOut() {
            sessionStorage.removeItem("behind");
            const { code } = await POST("/auth/logout");
            if (code != 0) return false;
            socket.close(true);
            this.ResetUserInfo();
            return true;
        },
        GetHistoryMessageList(type, count, toId, ref = undefined) {
            this.scrollRef = ref;
            const date = new Date();
            POST("/message/load", {
                type,
                count,
                toId,
                updateTime: date.toLocaleString().split("/").join("-"),
            })
                .then((res) => {
                    if (res.code == 0) {
                        this.messagesObj["user" + toId] = res.data;
                        return true;
                    }
                })
                .then((res) => {
                    if (res && ref?.value) {
                        ref.value.scrollTop = ref.value.scrollHeight;
                    }
                });
        },
        OnlineSocket(userid) {
            socket.online(userid);
        },
        SendSocket(fromId, toId, avatarurl, name, contentType, content, wsType = 3, url = undefined, size = undefined) {
            const date = new Date();
            const newMessage = {
                fromId,
                toId,
                avatarurl,
                name,
                ws_type: wsType,
                contentType,
                updateTime: date.toLocaleString().split("/").join("-"),
                content,
                url,
                size,
            };
            if (!this.messagesObj["user" + toId]) {
                this.messagesObj["user" + toId] = [];
            }
            this.messagesObj["user" + toId].push(newMessage);
            socket.send(newMessage, () => {});
        },
        NotifyUserSocket(notifyUserObj = undefined) {
            const { id, type, content } = notifyUserObj;
            if (type == "all") {
                socket.send({ fromId: "1", content, ws_type: 4 }, () => {});
            } else {
                socket.send({ toId: id, fromId: "1", content, ws_type: 4 }, () => {});
            }
        },
        DisService(message) {
            const { data } = message;
            const dataObj = JSON.parse(data);
            if (dataObj.fromId === this.$state.userid) return;
            if (!this.messagesObj["user" + dataObj.fromId]) {
                this.messagesObj["user" + dataObj.fromId] = [];
            }
            this.messagesObj["user" + dataObj.fromId].push(dataObj);
            notification.open({
                message: () => `你有一条来自用户 ${dataObj.name} 的消息`,
                description: () => `${dataObj.content} `,
                icon: () => h(SmileOutlined, { style: "color: #108ee9" }),
            });
            if (this.scrollRef?.value) {
                this.scrollRef.value.scrollTop = this.scrollRef.value.scrollHeight;
            }
        },
    },
    persist: {
        enabled: true,
        key: "behind",
        storage: sessionStorage,
    },
});
