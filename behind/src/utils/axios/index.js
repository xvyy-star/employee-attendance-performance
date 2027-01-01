import axios from "axios";
import { message } from "ant-design-vue";
import { GetAppApiUrl } from "../auth/index";

const AUTH_EXPIRED_MESSAGE = "登录已失效，请重新登录";
let isRedirectingToLogin = false;

const safeParseSession = (key) => {
    try {
        const raw = sessionStorage.getItem(key);
        return raw ? JSON.parse(raw) : {};
    } catch (_error) {
        return {};
    }
};

const isAuthExpiredResponse = (payload = {}) => {
    const code = String(payload?.code ?? "");
    const text = `${payload?.msg ?? ""} ${payload?.message ?? ""}`;
    return (
        ((code === "500" || code === "401" || code === "403") &&
            /(token|登录|会话|未登录|失效|session)/i.test(text)) ||
        /未能读取到有效token|当前会话是否登录：false|当前会话是否登录:false|未登录|登录失效|token/i.test(text)
    );
};

const isAuthProbeUrl = (url = "") =>
    ["/auth/isAdminLogin", "/auth/isLogin", "/auth/logout"].some((item) => url.includes(item));

const redirectToLogin = () => {
    if (isRedirectingToLogin) return;
    isRedirectingToLogin = true;
    sessionStorage.clear();
    message.error(AUTH_EXPIRED_MESSAGE);
    if (window.location.hash !== "#/login") {
        window.location.replace(`${window.location.origin}${window.location.pathname}#/login`);
    }
    setTimeout(() => {
        isRedirectingToLogin = false;
    }, 500);
};

const INTERCEPTORS_REQUEST = (example) => {
    example.interceptors.request.use(
        (config) => {
            if (config.url.lastIndexOf("save") !== -1 || config.url.lastIndexOf("update") !== -1) {
                const { adduserid } = config.data || {};
                const { userid, name } = safeParseSession("behind");
                config.data =
                    adduserid || !userid
                        ? config.data
                        : Object.assign(config.data || {}, {
                              adduserid: userid,
                              addusername: name,
                          });
            }
            config.headers.Authorization = sessionStorage.getItem("token") || "";
            return config;
        },
        (error) => Promise.reject(error)
    );
    return example;
};

const INTERCEPTORS_RESPONSE = (example) => {
    example.interceptors.response.use(
        (res) => {
            if (!res.data.success && Object.prototype.toString.call(res.data) === "[object Blob]") {
                const fileNameUrl = res.headers["content-disposition"];
                const fileNameIdx = fileNameUrl.lastIndexOf("'");
                const fileName = decodeURIComponent(fileNameUrl.substr(fileNameIdx + 1, fileNameUrl.length));
                return { data: res.data, name: fileName };
            }
            if (isAuthExpiredResponse(res.data)) {
                if (!isAuthProbeUrl(res.config?.url || "")) {
                    redirectToLogin();
                }
                return Promise.resolve({
                    ...res.data,
                    msg: res.data?.msg || AUTH_EXPIRED_MESSAGE,
                });
            }
            if (!res.data.success) {
                return Promise.resolve(res.data);
            }
            return res.data;
        },
        (error) => {
            if ([401, 403].includes(error?.response?.status)) {
                if (!isAuthProbeUrl(error?.config?.url || "")) {
                    redirectToLogin();
                }
                return Promise.resolve({
                    code: error?.response?.status || 500,
                    msg: AUTH_EXPIRED_MESSAGE,
                    success: false,
                });
            }
            return Promise.reject(error);
        }
    );
};

const SEND = (type = "get") => {
    return (url, data = {}, config = {}) => {
        const CONFIG = { baseURL: GetAppApiUrl(), timeout: 10000000000 };
        const INTERCEPTORS = (example) => {
            INTERCEPTORS_REQUEST(example);
            INTERCEPTORS_RESPONSE(example);
            return example;
        };
        const methods = {
            get: () => {
                const AXIOS_INSTANCE = axios.create({
                    ...CONFIG,
                    params: data,
                    ...config,
                });
                return INTERCEPTORS(AXIOS_INSTANCE).get(url, data);
            },
            post: () => {
                const AXIOS_INSTANCE = axios.create({
                    ...CONFIG,
                    data,
                    ...config,
                });
                return INTERCEPTORS(AXIOS_INSTANCE).post(url, data);
            },
        };
        if (methods[type]) {
            return methods[type]();
        }
        throw new Error("Request type error");
    };
};

export const POST = SEND("post");
export const GET = SEND("get");
