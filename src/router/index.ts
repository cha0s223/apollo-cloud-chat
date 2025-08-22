import { createRouter, createWebHistory } from "vue-router";
import Login from "@/views/Login/StartPage.vue";
import MainPage from "@/views/User/MainPage.vue";
import { ElMessage } from "element-plus";
import { authToken } from "@/api/auth/auth";
import UserInfo from "@/components/user/UserInfo.vue";
import ChatList from "@/components/chat/ChatList.vue";
import { useTokenStore } from "@/stores/token";
import { useUserDataStore } from "@/stores/userData";
import UserFriendList from "@/components/friends/UserFriendList.vue";
import ApplyInfo from "@/components/apply/ApplyInfo.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      name: "Login",
      component: Login,
    },
    {
      path: "/login",
      redirect: (to) => {
        return {
          name: "Login",
        };
      },
    },
    {
      path: "/logout",
      name: "Logout",
      redirect: (to) => {
        useTokenStore().remove();
        useUserDataStore().remove();
        return {
          name: "Login",
        };
      },
    },
    {
      path: "/main",
      name: "MainPage",
      component: MainPage,
      props: true,
      children: [
        {
          path: "chat",
          name: "UserChat",
          components: {
            MainBar: ChatList,
          },
        },
        {
          path: "myInfo",
          name: "UserInfo",
          components: {
            MainAsideBar: UserInfo,
          },
        },
        {
          path: "myFriends",
          name: "UserFriends",
          components: {
            MainBar: UserFriendList,
          },
        },
        {
          path: "myNotices",
          name: "UserNotices",
          components:{
            MainAsideBar: ApplyInfo
          }
        }
      ],
      // beforeEnter: (to, from) => {
      //   const token = sessionStorage.getItem('token')
      //   if (token) {
      //     authToken().then(res => {
      //       return true;
      //     }).catch(err => {
      //       ElMessage.error('登录信息已失效!')
      //       router.push({
      //         path: "/login"
      //       })
      //       return false;
      //     })
      //   } else {
      //     ElMessage.error('请先登录!')
      //     router.push({
      //       path: "/login"
      //     })
      //     return false;
      //   }
      // }
    },
  ],
});

router.beforeEach(async (to, from, next) => {
  if(to.name === "Login" || to.name === "Logout") {
    return next();
  }
  const token = sessionStorage.getItem("token");
  if (to.name !== "Login" && to.name !== "Logout" && !token) {
    ElMessage.error("请先登录!");
    return next({ name: "Login" });
  }
  if (token) {
    try {
      await authToken();
      next();
    } catch (err) {
      ElMessage.error("登录信息已失效!");
      next({ name: "Login" });
    }
  } else {
    ElMessage.error("请先登录!");
    next({ name: "Login" });
  }
});

export default router;
