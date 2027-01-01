<template>
    <div class="aboutsTemTwo">
        <div class="left">
            <img src="@/assets/image/21.png" alt="">
        </div>
        <div class="right">
            <div class="top">
                <h2><b>{{ aboutsDetails?.title }}</b> <br> About us</h2>

                <h4>Trusted Business Consulting Service Provider</h4>
            </div>
            <div class="container">
                <div class="container-content" v-html="decodeURIComponent(aboutsDetails?.content)"></div>
            </div>
        </div>

    </div>
</template>
<script setup>
import { POST } from '@/utils/axios';
const aboutsDetails = reactive({});
// 获取公告数据
const GetAboutsInfo = async () => {
    const { code, data } = await POST('/aboutus/list', {});
    if (code != '0') return;
    Object.assign(aboutsDetails, data[0]);
}
onMounted(() => {
    GetAboutsInfo();
})
</script>
<style lang="scss" scoped>
$primaryColor: #0E90D5;
$mainColor: #0c59db;
$bgcolor: #3032A2;
$titlecolor: #151a33;
$primary-color: #222222;


@keyframes spinInfinit {
    from {
        transform: rotate(0deg);
    }

    to {
        transform: rotate(360deg);
    }
}


@keyframes heartbeat {
    to {
        transform: scale(1.1);
    }
}

.aboutsTemTwo {
    width: 100%;
    height: 100%;
    min-height: 80vh;
    padding: 50px 18% 50px;
    box-sizing: border-box;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #fff;
    background-size: cover;
    position: relative;

    &::before {
        position: absolute;
        content: "";
        background-image: url(@/assets/image/1.png);
        height: 260px;
        width: 260px;
        top: 10%;
        right: 10%;
        background-size: contain;
        animation-name: spinInfinit;
        animation-duration: 20s;
        animation-iteration-count: infinite;
        animation-timing-function: linear;
    }

    .left {
        width: 570px;
        position: relative;

        img {
            display: block;
            width: 570px;
            z-index: 20;
        }

        &:after {
            content: "";
            display: block;
            height: 270px;
            position: absolute;
            width: 255px;
            background: #8090c7;

            right: 90px;
            margin: 0 auto;
            top: 45px;
            opacity: 0.15;
            animation: heartbeat 1s infinite alternate;
        }
    }

    .right {
        flex: 1;
        margin-left: 80px;

        button {
            display: block;
            padding: 20px 60px;
            background: linear-gradient(45deg, #0E90D5, #3032A2) !important;
            color: #fff;
            transition: all 0.3s ease 0s;
            margin-top: 30px;
            font-size: 18px;


            &:hover {
                background: linear-gradient(-20deg, #0E90D5, #3032A2) !important;
                box-shadow: 4px 5px 10px 0px rgba(36, 106, 215, 0.6);
            }
        }

        .top {
            display: flex;
            flex-direction: column;
            align-items: left;
            justify-content: center;
            position: relative;


            h4 {
                font-size: 16px;
                font-weight: 700;
                color: $mainColor;
                margin-top: 60px;
            }

            h2 {
                margin: 0;
                font-size: 40px;
                color: $titlecolor;
                letter-spacing: 2px;
                position: relative;
                font-weight: 100;

                &:before {
                    content: "";
                    background: linear-gradient(45deg, $primaryColor, $bgcolor) !important;
                    position: absolute;
                    height: 10px;
                    width: 72px;
                    bottom: -30px;
                    left: 0;
                }

                &:after {
                    background: #ffffff;
                    position: absolute;
                    content: "";
                    height: 2px;
                    width: 30px;
                    bottom: -26px;
                    left: 0px;
                }

            }
        }

        .container {
            &-content {
                padding-top: 25px;
                font-size: 16px;
                font-weight: 500;
                color: #383838;
                font-family: "Lato", sans-serif;
                line-height: 25px;
            }
        }
    }

}
</style>