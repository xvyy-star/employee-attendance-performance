<template>
    <div class="Home">
        <Menu></Menu>
        <Swiper v-if="flag"></Swiper>
        <div class="middle">
            <router-view></router-view>
        </div>
        <div class="footer">
            <p>XXX市XXX县XXX路XXX号</p>
            <a-divider type="vertical" />
            <p>020-000000；020-000000</p>
            <a-divider type="vertical" />
            <p>XXX市XXX县XXX路XXX号</p>
            <a-divider type="vertical" />
            <p>xxx@.co.m</p>
        </div>
    </div>
</template>
<script setup>
const router = useRouter();
const route = useRoute();
const filterList = ref({
    // 'Index': false,
    // 'Abouts': false,
    'Login': false,
    'Register': false,
})
const flag = ref(true)
watchEffect(() => {
    flag.value = filterList.value[route.name] == undefined ? true : filterList.value[route.name];
})
</script>

<style lang="scss" scoped>
$maincolor: #222935;

.Home {
    width: 100%;
    height: 100%;

    .middle {
        width: 100%;
        display: flex;
        flex-direction: column;
        align-items: center;
    }

    .footer {
        width: 100%;
        height: 120px;
        background: $maincolor;
        display: flex;
        align-items: center;
        justify-content: center;

        >p {
            font-size: 16px;
            color: #fff;
        }

        .ant-divider {
            height: 20px;
            margin: 0 20px;
            background: #999999;
        }
    }

}
</style>