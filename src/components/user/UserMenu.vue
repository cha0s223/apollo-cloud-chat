<template>
    <el-menu :default-active="currentIndex" class="el-menu-vertical-demo" :collapse="true" style="
                width: 200%;
                 max-width: 85px;" @select="handleSelect">
        <el-menu-item index="1">
            <el-icon v-if="store.get().userImg == null">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                    <path fill="currentColor"
                        d="M512 512a192 192 0 1 0 0-384 192 192 0 0 0 0 384m0 64a256 256 0 1 1 0-512 256 256 0 0 1 0 512m320 320v-96a96 96 0 0 0-96-96H288a96 96 0 0 0-96 96v96a32 32 0 1 1-64 0v-96a160 160 0 0 1 160-160h448a160 160 0 0 1 160 160v96a32 32 0 1 1-64 0">
                    </path>
                </svg>
            </el-icon>
            <img v-else :src="store.staticImgUrl + store.get().userImg"  style="width: 50px;position: relative;right: 11px;" alt="用户头像" />
            <!-- <el-image v-else
            style="width: 100px; height: 50px"
            :src=""
            show-progress
            fit="cover"
            /> -->
            <template #title>
                <span>个人信息</span>
            </template>
        </el-menu-item>
        <el-menu-item index="2">
            <el-icon>
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                    <path fill="currentColor"
                        d="m174.72 855.68 135.296-45.12 23.68 11.84C388.096 849.536 448.576 864 512 864c211.84 0 384-166.784 384-352S723.84 160 512 160 128 326.784 128 512c0 69.12 24.96 139.264 70.848 199.232l22.08 28.8-46.272 115.584zm-45.248 82.56A32 32 0 0 1 89.6 896l58.368-145.92C94.72 680.32 64 596.864 64 512 64 299.904 256 96 512 96s448 203.904 448 416-192 416-448 416a461.056 461.056 0 0 1-206.912-48.384l-175.616 58.56z">
                    </path>
                    <path fill="currentColor"
                        d="M352 576h320q32 0 32 32t-32 32H352q-32 0-32-32t32-32m32-192h256q32 0 32 32t-32 32H384q-32 0-32-32t32-32">
                    </path>
                </svg>
            </el-icon>
            <template #title>
                <span>聊天</span>
            </template>
        </el-menu-item>
        <el-menu-item index="3">
            <el-icon>
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                    <path fill="currentColor"
                        d="M288 320a224 224 0 1 0 448 0 224 224 0 1 0-448 0m544 608H160a32 32 0 0 1-32-32v-96a160 160 0 0 1 160-160h448a160 160 0 0 1 160 160v96a32 32 0 0 1-32 32z">
                    </path>
                </svg>
            </el-icon>
            <template #title>
                <span>好友</span>
            </template>
        </el-menu-item>
        <el-menu-item index="4">
            <el-icon>
                <InfoFilled />
            </el-icon>
            <template #title>
                <span>新消息</span>
            </template>
        </el-menu-item>
        <el-menu-item index="5">
            <el-icon>
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                    <path fill="currentColor"
                        d="M600.704 64a32 32 0 0 1 30.464 22.208l35.2 109.376c14.784 7.232 28.928 15.36 42.432 24.512l112.384-24.192a32 32 0 0 1 34.432 15.36L944.32 364.8a32 32 0 0 1-4.032 37.504l-77.12 85.12a357.12 357.12 0 0 1 0 49.024l77.12 85.248a32 32 0 0 1 4.032 37.504l-88.704 153.6a32 32 0 0 1-34.432 15.296L708.8 803.904c-13.44 9.088-27.648 17.28-42.368 24.512l-35.264 109.376A32 32 0 0 1 600.704 960H423.296a32 32 0 0 1-30.464-22.208L357.696 828.48a351.616 351.616 0 0 1-42.56-24.64l-112.32 24.256a32 32 0 0 1-34.432-15.36L79.68 659.2a32 32 0 0 1 4.032-37.504l77.12-85.248a357.12 357.12 0 0 1 0-48.896l-77.12-85.248A32 32 0 0 1 79.68 364.8l88.704-153.6a32 32 0 0 1 34.432-15.296l112.32 24.256c13.568-9.152 27.776-17.408 42.56-24.64l35.2-109.312A32 32 0 0 1 423.232 64H600.64zm-23.424 64H446.72l-36.352 113.088-24.512 11.968a294.113 294.113 0 0 0-34.816 20.096l-22.656 15.36-116.224-25.088-65.28 113.152 79.68 88.192-1.92 27.136a293.12 293.12 0 0 0 0 40.192l1.92 27.136-79.808 88.192 65.344 113.152 116.224-25.024 22.656 15.296a294.113 294.113 0 0 0 34.816 20.096l24.512 11.968L446.72 896h130.688l36.48-113.152 24.448-11.904a288.282 288.282 0 0 0 34.752-20.096l22.592-15.296 116.288 25.024 65.28-113.152-79.744-88.192 1.92-27.136a293.12 293.12 0 0 0 0-40.256l-1.92-27.136 79.808-88.128-65.344-113.152-116.288 24.96-22.592-15.232a287.616 287.616 0 0 0-34.752-20.096l-24.448-11.904L577.344 128zM512 320a192 192 0 1 1 0 384 192 192 0 0 1 0-384m0 64a128 128 0 1 0 0 256 128 128 0 0 0 0-256">
                    </path>
                </svg>
            </el-icon>
            <template #title>
                <span>设置</span>
            </template>
        </el-menu-item>
        <br /><br /><br /><br /><br /><br /><br /><br /><br /><br />
        <el-menu-item index="6" style="padding: 0px;">
            <!-- <el-popconfirm 
                width="220" 
                :icon="InfoFilled" 
                icon-color="#626AEF" 
                title="你要离开吗?"
                @confirm="confirmEvent"
                @cancel="cancelEvent">
                <template #reference>
                    <el-button :icon="Close" size="big" style="position: relative;right: 13px; height: 100%;width: 230%;">
                    </el-button>
                </template>
                <template #actions="{ confirm, cancel }">
                    <el-button size="small" @click="cancel">否</el-button>
                    <el-button type="danger" size="small" @click="confirm">
                        是
                    </el-button>
                </template>
            </el-popconfirm> -->
            <el-icon>
                <Close />
            </el-icon>
            <template #title>
                <span>退出</span>
            </template>
        </el-menu-item>
    </el-menu>
</template>
<script lang="ts" setup>
import router from '@/router'
import { useUserDataStore } from '@/stores/userData'
import { ref, watch, watchEffect } from 'vue'
import { Close,InfoFilled } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus';
const store = useUserDataStore();
const currentIndex = ref('2')
// watch(() => store.get().userImg, () => {
//     console.log(store.get().userImg)
//     console.log(src.value)
//     userImg.value = store.get().userImg
//     src.value = store.staticImgUrl + userImg.value
    
// })

watchEffect(() => {
    if (router.currentRoute.value.name === 'UserInfo') {
        currentIndex.value = '1'
    } else if (router.currentRoute.value.name === 'UserChat') {
        currentIndex.value = '2'
    }
})
const handleSelect = (key: string, keyPath: string[]) => {
    if (key === '1') {
        router.push('/main/myInfo')
    } else if (key === '2') {
        router.push('/main/chat')
    } else if (key === '3') {
        router.push('/main/myFriends')
    } else if (key === '4') {
        router.push('/main/myNotices')
    }else if (key === '5') {
        console.log('设置')
    }else if (key === '6') {
        console.log('退出')
        ElMessageBox.confirm(
            '你是否要离开？',
            'warning',
            {
                confirmButtonText: '是',
                confirmButtonClass: 'el-button--danger',
                cancelButtonText: '否',
                type: 'warning',
                icon: InfoFilled
            }, 
        ).then((action) => {
            if(action === 'confirm') {
                router.push('/logout')
            }
        });
    }
    currentIndex.value = key
}


// beforeClose: (action, instance, done) => {
//                     if (action === 'confirm') {
//                         done()
//                     } else {
//                         done()
//                     }
//                 }
</script>