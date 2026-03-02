<template>
  <!--头部区域开始-->
  <div>
    <div style="height: 60px;border-bottom:0 solid #eeeeee;display: flex;">
      <div style="width:240px; display: flex;align-items: center;padding-left: 15px;background-color: #3a456b">
        <img style="width: 40px;height: 40px;border-radius: 50%" src="@/assets/imgs/logo.png" alt="">
        <span style="font-size: 20px;font-weight: bold;color: #f1f1f1;margin-left: 5px">在线运动管理系统</span>
      </div>
      <div style="flex: 1;display:flex;align-items:center;padding-left:20px;border-bottom: 1px solid #ddd">
        <span style="margin-right: 5px;cursor: pointer;color: #03e40e" @click="router.push('/manager/home')">首页</span>
        /
        <span style="margin-left: 5px;">{{ route.meta.name || '未知页面' }}</span>
      </div>
      <div style="width: fit-content;padding-right: 20px;display: flex;align-items: center;border-bottom: 1px solid #ddd">
        <el-dropdown>
          <div style="display: flex;align-items: center;">
            <img style="width:40px;height:40px;border-radius:50%;" :src="userprofile" alt="">
            <span style="padding-left: 5px">{{ username }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu style="width: fit-content">
              <el-dropdown-item @click="turn" >个人中心</el-dropdown-item>
              <el-dropdown-item @click="updatepassword">修改密码</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
  <!--头部区域结束-->

  <!--下方区域开始-->
  <div style="display: flex;">
    <!--菜单区域开始-->
    <div style="width: 240px;">
      <!-- 动态绑定 default-active 属性 -->
      <el-menu router :default-active="currentPath" :default-openeds="['1', '2', '3', '4']" style="min-height: calc(100vh - 60px);">
        <el-menu-item index="/manager/home" >
          <!-- 引入图标组件 -->
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu index="1" v-if="data.user.role==='admin'">
          <template #title>
            <!-- 引入图标组件 -->
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/manager/admin" style="padding-left: 48px">管理员信息</el-menu-item>
          <el-menu-item index="/manager/user" style="padding-left: 48px">普通用户信息</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/manager/sportsuser"  v-if="data.user.role==='user'">
          <!-- 引入图标组件 -->
          <el-icon><Monitor  /></el-icon>
          <span>比赛预约</span>
        </el-menu-item>
        <el-sub-menu index="2" v-if="data.user.role==='admin'">
          <template #title>
            <!-- 引入图标组件 -->
            <el-icon><Monitor /></el-icon>
            <span>信息管理</span>
          </template>
          <el-menu-item index="/manager/notice" style="padding-left: 48px"  >系统公告</el-menu-item>
          <el-menu-item index="/manager/comment" style="padding-left: 48px"  >论坛管理</el-menu-item>
          <el-menu-item index="/manager/sports" style="padding-left: 48px"  >比赛管理</el-menu-item>
          <el-menu-item index="/manager/instrument" style="padding-left: 48px" >仪器管理</el-menu-item>
          <el-menu-item index="/manager/lunbo" style="padding-left: 48px" >轮播图管理</el-menu-item>
          <el-menu-item index="/manager/category" style="padding-left: 48px" >类型管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3" v-if="data.user.role==='admin'">
          <template #title>
            <!-- 引入图标组件 -->
            <el-icon><Promotion /></el-icon>
            <span>预约管理</span>
          </template>
          <el-menu-item index="/manager/sportsreserve" style="padding-left: 48px" >比赛预约</el-menu-item>
          <el-menu-item index="/manager/instrumentreserve" style="padding-left: 48px" >仪器预约</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="4" v-if="data.user.role==='admin'">
          <template #title>
            <!-- 引入图标组件 -->
            <el-icon><Message /></el-icon>
            <span>用户反馈</span>
          </template>
          <el-menu-item index="/manager/suggestionA" style="padding-left: 48px" >反馈与建议</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </div>
    <!--菜单区域结束-->
    <!--数据渲染区域开始-->
    <div style="flex:1;width:0;padding:10px;background-color: #f2f4ff">
      <RouterView  @updateUser="updateUser"/>
    </div>
    <!--数据渲染区域结束-->
  </div>
  <!--下方区域结束-->
</template>

<script setup>
import { onMounted, ref, watch, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { House, Location } from '@element-plus/icons-vue';
import request from "@/utils/request.js";

const router = useRouter();
const route = useRoute();

// 定义响应式变量存储当前路径
const currentPath = ref(route.path);

// 监听路由变化，更新 currentPath
watch(() => route.path, (newPath) => {
  currentPath.value = newPath;
});

// 定义响应式变量来跟踪加载状态和错误信息
const loading = ref(true);
const error = ref(null);

// 数据加载逻辑
onMounted(() => {
  // 替换为实际的 API 地址
  const apiUrl = '/';
  fetch(apiUrl)
      .then(response => {
        if (!response.ok) {
          throw new Error('Network response was not ok');
        }
        return response.json();
      })
      .then(data => {
        // 处理数据并渲染到页面
        // 例如，可以将数据存储到响应式变量中
        console.log('Data loaded:', data);
        loading.value = false;
      })
      .catch(err => {
        console.error('Error loading data:', err);
        error.value = err.message;
        loading.value = false;
      });
});

// 刷新后跳转到首页内容
onMounted(() => {
  const currentPath = route.path;
  if (currentPath!== '/manager/home') {
    router.push('/manager/home');
  }
});

const logout = () => {
  let userStr = localStorage.getItem('code_user');
  let user = JSON.parse(userStr);
  if (!user.adminId) {
    request.post("/user/logoutUpdate", user).then(res => {
      if (res.code === '200') {
        console.log('用户离线信息更新成功');
      } else {
        console.log(res.data);
      }
    });
  }
  localStorage.removeItem("code_user");
  location.href = '/login';
};

// 获取当前URL的查询参数部分
const urlParams = new URLSearchParams(window.location.search);
// 尝试获取 userId、adminId、userName、adminName
const userId = urlParams.get('userId');
const adminId = urlParams.get('adminId');
const userName = urlParams.get('userName');
const adminName = urlParams.get('adminName');

let targetId, targetName;
if (userId) {
  targetId = userId;
  targetName = userName;
} else if (adminId) {
  targetId = adminId;
  targetName = adminName;
}

if (targetId && targetName) {
  // 构建新的查询参数字符串
  let newQuery = '';
  if (userId) {
    newQuery += `userId=${userId}`;
  } else {
    newQuery += `adminId=${adminId}`;
  }
  newQuery += `&${targetName.includes('user')? 'userName' : 'adminName'}=${targetName}`;

  // 构建新的URL
  const newUrl = window.location.origin + window.location.pathname + '?' + newQuery;
  // 修改当前页面的URL
  window.history.replaceState(null, null, newUrl);
}

// 使用 reactive 创建 data 对象
const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}")
});

// 使用 ref 创建响应式变量 userprofile 和 username
const userprofile = ref('');
const username = ref('');

const turn = () => {
  if (data.user.userId) {
    router.push('/manager/userperson');
  } else {
    router.push('/manager/adminperson');
  }
};

// 更新用户信息的函数
const updateUser = () => {
  // 更新 data.user 的值
  data.user = JSON.parse(localStorage.getItem("code_user") || '{}');
  if (data.user.userId) {
    // 更新 userprofile 的值
    userprofile.value = data.user.userProfile;
    // 更新 username 的值
    username.value = data.user.userName;
  } else {
    // 更新 userprofile 的值
    userprofile.value = data.user.adminProfile;
    // 更新 username 的值
    username.value = data.user.adminName;
  }
};
const updatepassword=()=>{
  router.push('/manager/updatepassword');
}
// 组件挂载时初始化数据
onMounted(() => {
  initData();
});

const initData = () => {
  updateUser();
};
initData();

</script>

<style>
* {
  font-size: 16px;
}
.el-menu {
  background-color: #3a456b;
  border: none;
}

.el-sub-menu__title {
  background-color: #3a456b;
  color: #ddd;
  user-select: none; /* 防止文本选中 */
  -webkit-tap-highlight-color: transparent; /* 禁用移动端点击高亮 */
}

.el-menu-item {
  color: #ddd;
  height: 50px;
  font-size: 15px;
}

.el-menu .is-active {
  background-color: #537bee;
  color: #fff;
}

.el-sub-menu__title:hover {
  background-color: #3a456b;
}

.el-menu-item:not(.is-active):hover {
  background-color: #7a9fff;
  color: #333;
}

.el-dropdown {
  cursor: pointer;
}

.el-tooltip__trigger {
  outline: none;
}

/* 解决点击后变白的问题 */
.el-sub-menu.is-active > .el-sub-menu__title,
.el-sub-menu.is-opened > .el-sub-menu__title {
  color: #ddd !important;
  background-color: #3a456b !important;
}

.el-sub-menu__title:active,
.el-sub-menu__title:focus {
  color: #ddd !important;
  background-color: #3a456b !important;
}

</style>