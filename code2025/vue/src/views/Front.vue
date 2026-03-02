<template>
  <div class="app-container">
    <!-- 顶部导航栏渲染 -->
    <div class="card" style="display: flex; width: 100%; justify-content: space-between; align-items: center;border-bottom: 0.5px solid #f1eeee;">
      <div style="display: flex; align-items: center; padding-left: 0; width: fit-content">
        <img style="width: 40px; height: 40px;" src="@/assets/imgs/logo.png" alt="">
        <span style="font-size: 25px; font-weight: bold; padding-left: 10px; width: fit-content;">在线运动管理系统</span>
      </div>
      <div style="display: flex; gap: 20px;margin-right: -150px"> <!-- 添加间距 -->
        <ul class="el-menu el-menu-horizontal" style="--el-menu-level: 0;">
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '首页' }" @click="changePage('首页')">首页</li>
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '仪器列表' }" @click="changePage('仪器列表')">仪器列表</li>
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '比赛列表' }" @click="changePage('比赛列表')">比赛列表</li>
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '反馈与建议' }" @click="changePage('反馈与建议')">反馈与建议</li>
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '仪器预约' }" @click="changePage('仪器预约')">仪器预约</li>
          <li class="el-menu-item" style="font-size: 16px" role="menuitem" tabindex="0" :class="{ 'active': currentPage === '比赛报名' }" @click="changePage('比赛报名')">比赛报名</li>
        </ul>
      </div>
      <div style="height: 100%;width: 150px;">
        <el-button
            type="submit"
            style="
        font-size: 20px;
        color: #dc3545;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 10px;
        background-color: #ddb3c1;
        border: none;
        border-radius: 5px;
      "
            @click="goto(data.userId)"
        >
          <el-icon><UploadFilled /></el-icon>
          <span style="margin-left: 5px">投稿</span>
        </el-button>
      </div>
      <div style="display: flex; align-items: center;"> <!-- 去除右侧边框线 -->
        <el-dropdown>
          <div style="display: flex; align-items: center;">
            <img style="width: 50px; height: 50px; border-radius: 50%;" :src="user.userProfile" alt=""> <!-- 增大头像尺寸 -->
            <span style="padding-left: 5px; font-size: 16px;">{{ user.userName }}</span> <!-- 增大名称字体大小 -->
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="turn">个人中心</el-dropdown-item>
              <el-dropdown-item @click="mysuggestion">我的反馈</el-dropdown-item>
              <el-dropdown-item @click="updatepassword">修改密码</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    <!-- 下方内容渲染 -->
    <div class="main-content">
      <RouterView @updateUser="updateUserInfo" />
    </div>
  </div>
  <div class="footer">
    <div class="footer-container" style="font-size: 15px;padding:15px">
      <div class="footer-section" style="margin-right: 35px">
        <h4>在线运动管理系统</h4>
        <p>上亿工程师共同打造的“在线运动综合平台”</p>
        <p>60,000 多次场馆预约</p>
        <p>600,000 多次比赛预约</p>
        <p>1000+用户使用</p>
        <p>38,000+比赛举办</p>
      </div>
      <div class="footer-section" style="margin-left: 50px">
        <h4>关于我们</h4>
        <p>关于在线运动管理系统联系我们</p>
        <p>隐私政策商标声明</p>
        <p>服务协议</p>
        <p>在线运动管理系统服务协议</p>
        <p>网络信息侵权通知指引</p>
        <p>在线运动管理系统服务监督员</p>
        <p>网站地图加入在线运动管理系统</p>
      </div>
      <div class="footer-section" style="margin-left: 150px">
        <h4>场馆服务</h4>
        <p>场馆咨询</p>
        <p>仪器预约</p>
        <p>仪器查看</p>
        <p>场馆比赛</p>
        <p>比赛预约</p>
        <p>比赛参加</p>
        <p>APP下载</p>
      </div>
    </div>
    <div class="footer-bottom" style="font-size: 15px">
      <p>活动预约，就上在线运动管理系统</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import request from '@/utils/request';
import router from "@/router/index.js";

const data = JSON.parse(localStorage.getItem('code_user') || '{}');
// 当前页面状态
const currentPage = ref(''); // 初始化为空字符串，后续根据判断赋值

const changePage = (page) => {
  currentPage.value = page;
  const path = pageToPath(page);
  // 检查路径是否存在
  if (path) {
    router.push(path).catch((error) => {
      console.error('页面跳转出错:', error);
    });
  }
};

// 定义一个方法将页面名称映射到实际的路由路径
const pageToPath = (page) => {
  switch (page) {
    case '首页':
      return '/front/Fhome';
    case '仪器列表':
      return '/front/instrumentList';
    case '比赛列表':
      return '/front/sportsList';
    case '反馈与建议':
      return '/front/suggestion';
    case '仪器预约':
      return '/front/instrumentR';
    case '比赛报名':
      return '/front/sportsR';
    case '个人中心':
      return '/front/userperson';
    default:
      return null;
  }
};

// 使用 reactive 包装 user 对象
const user = reactive({});

// 监听头像和用户 ID 的变化（假设存在 userId 字段）
watch([
  () => user.userProfile,
  () => user.userId
], ([newProfile, newUserId], [oldProfile, oldUserId]) => {
  if (newProfile!== oldProfile) {
    console.log('头像发生变化，新头像:', newProfile);
    // 这里可以添加更新页面显示的逻辑，比如重新渲染头像
  }
  if (newUserId!== oldUserId) {
    console.log('用户 ID 发生变化，新 ID:', newUserId);
    // 这里可以添加更新页面显示的逻辑，比如更新相关信息
  }
});

const logout = () => {
  if (!user.adminId) {
    request.post('/user/logoutUpdate', user).then((res) => {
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

const turn = () => {
  const path = '/front/userperson';
  changePage('个人中心');
  if (path) {
    router.push(path).catch((error) => {
      console.error('跳转到个人中心出错:', error);
    });
  }
};

const mysuggestion = () => {
  const path = '/front/mysuggestion';
  changePage('我的反馈');
  if (path) {
    router.push(path).catch((error) => {
      console.error('跳转到修改密码页面出错:', error);
    });
  }
};

const updatepassword = () => {
  const path = '/front/updatepassword';
  changePage('修改密码');
  if (path) {
    router.push(path).catch((error) => {
      console.error('跳转到修改密码页面出错:', error);
    });
  }
};

// 监听路由变化，更新当前页面状态并重置导航栏颜色
router.afterEach((to) => {
  const newPage = pathToPage(to.path);
  if (newPage) {
    currentPage.value = newPage;
  } else {
    currentPage.value = null;
  }
});

// 定义一个方法将路由路径映射回页面名称
const pathToPage = (path) => {
  switch (path) {
    case '/front/Fhome':
      return '首页';
    case '/front/instrumentList':
      return '仪器列表';
    case '/front/sportsList':
      return '比赛列表';
    case '/front/suggestion':
      return '反馈与建议';
    case '/front/instrumentR':
      return '仪器预约';
    case '/front/sportsR':
      return '比赛报名';
    case '/front/userperson':
      return '个人中心';
    case '/front/updatepassword':
      return '修改密码';
    case '/front/mysuggestion':
      return '我的反馈';
    default:
      return null;
  }
};

// 更新用户信息的函数
const updateUserInfo = (newUser) => {
  Object.assign(user, newUser);
};

// 组件挂载时初始化数据
onMounted(() => {
  const currentRoutePath = router.currentRoute.value.path;
  if (currentRoutePath === '/front/Fhome') {
    currentPage.value = '首页';
  }
  const isRefresh = sessionStorage.getItem('isRefresh');
  if (isRefresh) {
    router.push('/front/Fhome').catch((error) => {
      console.error('刷新后跳转到主页出错:', error);
    });
    sessionStorage.removeItem('isRefresh');
  }
  const userStr = localStorage.getItem('code_user');
  if (userStr) {
    const newUser = JSON.parse(userStr);
    Object.assign(user, newUser);
  }
});

// 监听页面刷新事件
window.addEventListener('beforeunload', () => {
  sessionStorage.setItem('isRefresh', 'true');
});

const goto = (userId) => {
  // 使用对象形式传递路由参数
  router.push({
    path: `/front/comment/${userId}`
  });
};
</script>

<style>
.el-menu {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  align-items: center;
}
.el-menu-item {
  padding: 0 20px;
  cursor: pointer;
  color: #333;
  font-size: 16px;
  transition: color 0.3s ease;
  border-bottom: 2px solid transparent;
  width: 100px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  white-space: nowrap;
}
.active {
  color: #3f51b5;
  border-bottom: 2px solid #3f51b5;
}
.card {
  padding: 10px;
}
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh; /* 让容器至少占据视口高度 */
}
.main-content {
  flex: 1; /* 让主体内容区域占据剩余空间 */
  background-color: white;
}
.footer {
  background-color: #444;
  color: #ccc;
  padding: 20px;
  text-align: center;
}
.footer-container {
  display: flex;
  justify-content: center;
  margin-bottom: 10px;
}
.footer-section {
  margin: 0 20px;
  text-align: left;
}
.footer-bottom {
  color: #ccc;
}
</style>