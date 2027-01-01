import { createRouter, createWebHashHistory } from "vue-router";
import NProgress from "nprogress";
import { useStore } from "@/store";
import roleNameRoutes from "@/utils/const/routerConst";

const rootModules = import.meta.glob("../views/**/index.vue");
const staticHomeRouteNames = new Set(["PersonalCenter", "ChangePassword"]);

const commonHomeChildren = [
	{
		path: "/personalCenter",
		name: "PersonalCenter",
		component: () => import("@/views/PersonalCenter/index.vue"),
		meta: {
			title: "个人中心",
			isShow: true,
			icon: "UserOutlined",
		},
	},
	{
		path: "/changePassword",
		name: "ChangePassword",
		redirect: { name: "PersonalCenter" },
		meta: {
			title: "密码修改",
			isShow: false,
			icon: "KeyOutlined",
			parentTitle: "系统管理",
		},
	},
];

const createHomeChildRoute = (item) => {
	const component = rootModules[`../views/${item.name}/index.vue`];
	if (!component) {
		return null;
	}
	return {
		path: item.path,
		name: item.name,
		meta: { ...(item.meta || {}) },
		icon: item.icon,
		component,
	};
};

const allDynamicHomeChildren = Array.from(
	new Map(
		Object.values(roleNameRoutes)
			.flat()
			.filter((item) => !staticHomeRouteNames.has(item.name))
			.map((item) => [item.name, item])
	).values()
)
	.map(createHomeChildRoute)
	.filter(Boolean);

const routes = [
	{
		path: "/",
		redirect: "/home",
	},
	{
		path: "/login",
		name: "Login",
		component: () => import("@/views/Login/index.vue"),
	},
	{
		path: "/home",
		name: "Home",
		redirect: { name: "PersonalCenter" },
		component: () => import("@/views/Home/index.vue"),
		meta: {
			show: "true",
			title: "首页",
		},
		children: [...commonHomeChildren, ...allDynamicHomeChildren],
	},
];

const router = createRouter({
	history: createWebHashHistory(),
	routes,
});

router.beforeEach(async (to, from, next) => {
	const useState = useStore();
	NProgress.start();
	const resultFlag = await useState.IsLogin();
	if (!resultFlag) {
		if (to.name !== "Login") {
			next({ name: "Login" });
		} else {
			next();
		}
		return;
	}

	const flag = await useState.ConfigRouter();
	if (!flag) {
		next(false);
		return;
	}

	if (to.name === "Login") {
		next({ name: "Home" });
		return;
	}

	const allowedRouteNames = new Set([
		"Home",
		...((useState.gettersRouter[useState.$state.backendrole] || []).map((item) => item.name)),
	]);
	if (to.name && !allowedRouteNames.has(String(to.name))) {
		next({ name: "Home", replace: true });
		return;
	}

	if (to.name !== "Login") {
		useState.OnlineSocket(useState.$state.userid);
	}

	if (!to.matched.length) {
		next({ path: to.fullPath, replace: true });
		return;
	}
	next();
});

router.afterEach(() => {
	NProgress.done();
});

export default router;
