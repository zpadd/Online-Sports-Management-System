<template>
  <!-- 使用 refreshKey 作为 key，用于强制组件重新渲染 -->
  <div :key="refreshKey" ref="root" class="app-container">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <div style="display: flex; align-items: center; padding-left: 0; width: fit-content">
        <!-- 系统 logo -->
        <img style="width: 40px; height: 40px;" src="@/assets/imgs/logo.png" alt="">
        <!-- 系统名称 -->
        <span style="font-size: 25px; font-weight: bold; padding-left: 10px; width: fit-content">在线运动管理系统(创作中心)</span>
        <!-- 首页按钮 -->
        <el-tooltip content="首页" placement="bottom">
          <el-button @click="goHome" style="width: 30px; margin-left: 15px; margin-top: 5px">
            <el-icon><House /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
      <div style="display: flex; align-items: center; margin-left: auto">
        <!-- 用户信息下拉菜单 -->
        <el-dropdown>
          <div style="display: flex; align-items: center">
            <!-- 用户头像 -->
            <img style="width: 50px; height: 50px; border-radius: 50%" :src="user.userProfile" alt="">
            <!-- 用户名称 -->
            <span style="padding-left: 5px; font-size: 16px">{{ user.userName }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <!-- 个人中心菜单项 -->
              <el-dropdown-item @click="turn">个人中心</el-dropdown-item>
              <!-- 我的反馈菜单项 -->
              <el-dropdown-item @click="mysuggestion">我的反馈</el-dropdown-item>
              <!-- 修改密码菜单项 -->
              <el-dropdown-item @click="updatepassword">修改密码</el-dropdown-item>
              <!-- 退出登录菜单项 -->
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    <div class="main-content">
      <!-- 功能按钮组 -->
      <div class="button-group">
        <!-- 发布文章按钮 -->
        <el-button :class="{ active: currentTab === 'publish' }" @click="handlePublishClick">发布文章</el-button>
        <!-- 我的动态按钮 -->
        <el-button :class="{ active: currentTab === 'dynamic' }" @click="dynamicClick">我的动态</el-button>
        <!-- 全部动态按钮 -->
        <el-button :class="{ active: currentTab === 'allDynamic' }" @click="allDynamicClick">全部动态</el-button>
      </div>
      <!-- 发布文章区域 -->
      <div v-if="currentTab === 'publish'" class="publishable" style="margin: 20px">
        <el-form ref="formRef" :model="formData" label-width="80px">
          <!-- 文章标题输入框 -->
          <el-form-item label="文章标题" required>
            <el-input v-model="formData.title" autocomplete="off"></el-input>
          </el-form-item>
          <!-- 文章内容编辑器 -->
          <el-form-item label="文章内容" required>
            <div style="border: 1px solid #ccc; width: 100%;z-index: 1001">
              <Toolbar
                  style="border-bottom: 1px solid #ccc"
                  :editor="editorRef"
                  :mode="mode"
              />
              <Editor
                  style="height: 300px; overflow-y: hidden"
                  v-model="formData.content"
                  :mode="mode"
                  :defaultConfig="editorConfig"
                  @onCreated="handleCreated"
              />
            </div>
          </el-form-item>
          <!-- 文章封面上传区域 -->
          <el-form-item label="文章封面">
            <el-upload
                action="http://localhost:9999/files/upload"
                :headers="{ token: user.token }"
                list-type="picture"
                :on-success="handleFileSuccess"
            >
              <el-button type="primary">上传封面</el-button>
            </el-upload>
          </el-form-item>
          <!-- 文章操作按钮 -->
          <el-form-item>
            <el-button type="primary" @click="publishArticle" v-if="formData.postId === ''">发布</el-button>
            <el-button type="primary" @click="publishArticle" v-else>更新</el-button>
            <el-button @click="clearForm">清空</el-button>
            <el-button type="danger" @click="deleteArticle(formData.postId)" v-if="formData.postId !== ''">删除</el-button>
          </el-form-item>
        </el-form>
      </div>
      <!-- 我的动态列表区域 -->
      <div v-if="currentTab === 'dynamic'" class="dynamic-list">
        <ul>
          <!-- 已审核的动态列表项 -->
          <li
              v-for="(dynamic, index) in approvedDynamicList"
              :key="index"
              @click="goToDetail(dynamic.postId)"
              style="cursor: pointer; color: #000"
          >
            <div class="flex justify-between">
              <span>(已审核){{ dynamic.title }}</span>
              <span style="color: #999;float:right;" >{{ dynamic.lastEditTime }}</span>
            </div>
          </li>
          <!-- 未审核的动态列表项 -->
          <li
              v-for="(dynamic, index) in unapprovedDynamicList"
              :key="index"
              @click="editUnapprovedDynamic(dynamic)"
              style="color: #999; cursor: pointer"
          >
            <div class="flex justify-between">
              <span>(未审核){{ dynamic.title }}</span>
              <span style="color: #999;float:right;">{{ dynamic.lastEditTime }}</span>
            </div>
          </li>
        </ul>
      </div>
      <!-- 全部动态列表区域 -->
      <div v-if="currentTab === 'allDynamic'" class="alldynamic-list">
        <ul v-if="dynamicListall">
          <!-- 全部动态列表项 -->
          <li
              v-for="(dynamicall, index) in dynamicListall"
              :key="index"
              @click="goToDetail(dynamicall.postId)"
              style="cursor: pointer; color: #000"
          >
            <div class="flex justify-between">
              <span>{{ dynamicall.title || '无标题' }}</span>
              <span style="color: #999;float:right;">{{ dynamicall.lastEditTime || '无时间' }}</span>
            </div>
          </li>
        </ul>
        <p v-else>暂无全部动态数据</p>
      </div>
    </div>
  </div>
  <!-- 页面底部信息区域 -->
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
// 引入 Vue 相关的响应式和生命周期函数
import { reactive, ref, onBeforeUnmount, shallowRef, watchEffect, watch, onMounted } from 'vue';
// 引入 Element Plus 的消息提示和确认框组件
import {ElMessage, ElMessageBox} from 'element-plus';
// 引入自定义的请求工具函数
import request from '@/utils/request.js';
// 引入富文本编辑器的样式和组件
import '@wangeditor/editor/dist/css/style.css';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
// 引入 Vue Router 实例
import router from '@/router/index.js';

// 使用 reactive 定义用户信息响应式对象
const user = reactive({});
// 定义组件根元素的引用
const root = ref(null);
// 定义当前页面的引用
const currentPage = ref(null);
// 定义用于强制组件重新渲染的 key
const refreshKey = ref(0);
// 定义当前显示的页面标签，初始为 'publish'
const currentTab = ref('publish');

// 定义动态列表相关的响应式数据
const dynamicList = ref([]);
const dynamicListall = ref([]);
const approvedDynamicList = ref([]);
const unapprovedDynamicList = ref([]);
// 从本地存储中获取用户数据
const data = JSON.parse(localStorage.getItem('code_user') || '{}');
// 定义发布文章表单的响应式数据
const formData = reactive({
  postId: '',
  title: '',
  content: '',
  attachments: null,
  role: 'user',
  userId: data.userId,
  userName: data.userName
});

/* wangEditor5 初始化开始 */
// 定义富文本编辑器的引用
const editorRef = shallowRef();
// 定义编辑器模式为默认模式
const mode = 'default';
// 定义编辑器的配置对象
const editorConfig = { MENU_CONF: {} };
// 定义上传成功结果的响应式变量
const uploadSuccessResult = ref(null);
// 定义是否完成上传成功处理的标记
const uploadSuccessProcessed = ref(false);
// 定义手动存储 onSuccess 返回的 JSON 字符串的变量
const manualResultStr = ref('');
// 定义编辑器是否初始化完成的标记
const editorInitialized = ref(false);

// 配置图片上传相关参数
editorConfig.MENU_CONF['uploadImage'] = {
  headers: {
    token: data.token
  },
  server: 'http://localhost:9999/files/wang/upload',
  fieldName: 'file',
  onSuccess: (file, res) => {
    console.log('onSuccess 回调开始');
    console.log('wangEditor 上传图片成功回调，详细响应数据:', JSON.stringify(res));
    if (res.error === 0 && res.data && res.data.length > 0) {
      const urls = res.data.map(item => item.url);
      const resultObj = {
        errno: 0,
        data: urls
      };
      const resultStr = JSON.stringify(resultObj);
      uploadSuccessResult.value = resultObj;
      manualResultStr.value = resultStr;
      console.log('uploadSuccessResult 在 onSuccess 中被赋值:', uploadSuccessResult.value);
      console.log('onSuccess 返回的 JSON 字符串:', resultStr);
      uploadSuccessProcessed.value = true;
      console.log('onSuccess 回调结束');
      return resultStr;
    } else {
      const errorResult = {
        errno: 1,
        message: '图片上传失败，请稍后重试'
      };
      const errorResultStr = JSON.stringify(errorResult);
      manualResultStr.value = errorResultStr;
      console.log('wangEditor 上传图片成功回调，但数据不符合要求，详细响应数据:', JSON.stringify(res));
      console.log('onSuccess 返回的错误 JSON 字符串:', errorResultStr);
      return errorResultStr;
    }
  },
  onFailed: (file, res) => {
    console.log('wangEditor 图片上传失败回调，详细响应数据:', JSON.stringify(res));
    ElMessage.error('wangEditor 图片上传失败，请稍后重试');
  },
  onProgress: (progress, file) => {
    if (file) {
      console.log('wangEditor 图片上传进度:', progress, '文件:', file.name);
    } else {
      console.log('wangEditor 图片上传进度:', progress, '文件信息未获取到');
    }
  },
  onTimeout: (file) => {
    if (file) {
      console.log('wangEditor 图片上传超时，文件:', file.name);
    } else {
      console.log('wangEditor 图片上传超时，文件信息未获取到');
    }
    ElMessage.error('wangEditor 图片上传超时，请稍后重试');
  },
  // 自定义插入图片事件
  customInsert: async (_, result) => {
    // 增加超时机制，最多等待 5 秒
    let timeoutId;
    const timeoutPromise = new Promise((_, reject) => {
      timeoutId = setTimeout(() => {
        reject(new Error('等待 editor 初始化超时'));
      }, 5000);
    });

    const initPromise = new Promise((resolve) => {
      const checkInterval = setInterval(() => {
        if (editorInitialized.value) {
          clearInterval(checkInterval);
          clearTimeout(timeoutId);
          resolve();
        }
      }, 100);
    });

    try {
      await Promise.race([initPromise, timeoutPromise]);
    } catch (error) {
      console.error('等待 editor 初始化时出错:', error);
      return;
    }

    const resultStr = manualResultStr.value;
    console.log('customInsert 函数开始执行，手动获取的 resultStr:', resultStr);
    let resultObj;
    try {
      resultObj = JSON.parse(resultStr);
    } catch (error) {
      console.error('解析 JSON 字符串失败:', error);
      return;
    }

    if (!uploadSuccessProcessed.value) {
      console.log('等待上传成功处理完成...');
      return;
    }

    if (resultObj && resultObj.errno === 0 && resultObj.data && resultObj.data.length > 0) {
      const url = resultObj.data[0];
      console.log('即将插入的图片 URL:', url);

      // 检查 editor 实例是否存在
      if (!editorRef.value) {
        console.error('editor 实例未正确初始化');
        return;
      }

      try {
        // 尝试使用 insertNode 方法插入图片节点
        const imgNode = {
          type: 'image',
          src: url,
          alt: 'uploaded image',
          children: []
        };
        editorRef.value.insertNode(imgNode);
        console.log('图片插入成功');
      } catch (error) {
        console.error('插入图片时出现错误:', error);
      }
    } else {
      console.error('无法插入图片，上传结果不符合要求:', resultObj);
    }
  }
};

// 监听编辑器实例的变化，当实例存在时标记为初始化完成
watchEffect(() => {
  if (editorRef.value) {
    editorInitialized.value = true;
  }
});

// 组件销毁时，销毁编辑器实例，防止内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});
// 记录编辑器实例
const handleCreated = (editor) => {
  try {
    editorRef.value = editor;
    console.log('editor 实例初始化成功');
  } catch (error) {
    console.error('editor 实例初始化失败:', error);
  }
};
/* wangEditor5 初始化结束 */

// 监听用户头像和用户 ID 的变化
watch([
  () => user.userProfile,
  () => user.userId
], ([newProfile, newUserId], [oldProfile, oldUserId]) => {
  if (newProfile!== oldProfile) {
    console.log('头像发生变化，新头像:', newProfile);
  }
  if (newUserId!== oldUserId) {
    console.log('用户 ID 发生变化，新 ID:', newUserId);
  }
});

// 退出登录方法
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
  localStorage.removeItem('code_user');
  location.href = '/login';
};

const turn = () => {
  const path = '/front/userperson';
  if (path) {
    refreshKey.value += 1;
    router.push(path).then(() => {
      // root.value.$forceUpdate(); // 移除原有的强制更新方法
    }).catch((error) => {
      console.error('跳转到个人中心出错:', error);
    });
  }
};
const mysuggestion = () => {
  const path = '/front/mysuggestion';
  if (path) {
    refreshKey.value += 1;
    router.push(path).then(() => {
      // root.value.$forceUpdate(); // 移除原有的强制更新方法
    }).catch((error) => {
      console.error('跳转到我的反馈页面出错:', error);
    });
  }
};
const updatepassword = () => {
  const path = '/front/updatepassword';
  if (path) {
    refreshKey.value += 1;
    router.push(path).then(() => {
      // root.value.$forceUpdate(); // 移除原有的强制更新方法
    }).catch((error) => {
      console.error('跳转到修改密码页面出错:', error);
    });
  }
};

// 监听路由变化，更新当前页面状态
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
    default:
      return null;
  }
};

// 更新用户信息的函数
const updateUserInfo = (newUser) => {
  Object.assign(user, newUser);
};

// 组件挂载时初始化数据
onMounted(async () => {
  currentTab.value = 'publish'; // 设置默认标签为发布文章
  const userStr = localStorage.getItem('code_user');
  if (userStr) {
    const newUser = JSON.parse(userStr);
    Object.assign(user, newUser);
  }
  try {
    const response = await request.get(`/comment/selectByuserId/${user.userId}`);
    const response1 = await request.get(`/comment/selectAllY`);
    if(response1 && Array.isArray(response1)){
      dynamicListall.value = response1;
      console.log('onMounted 函数中打印 dynamicListall.value:', dynamicListall.value);
    }
    if (response && Array.isArray(response)) {
      dynamicList.value = response;
      // 对数据进行分类
      approvedDynamicList.value = dynamicList.value.filter(item => item.status === '已审核');
      unapprovedDynamicList.value = dynamicList.value.filter(item => item.status!== '已审核');
    } else {
      dynamicList.value = [];
      approvedDynamicList.value = [];
      unapprovedDynamicList.value = [];
      ElMessage.error('获取的动态数据格式不正确');
    }
  } catch (error) {
    console.error('请求出错:', error);
    ElMessage.error('请求出错，请稍后重试');
  }
});

const load = async () => {
  try {
    const response = await request.get(`/comment/selectByuserId/${user.userId}`);
    if (response && Array.isArray(response)) {
      dynamicList.value = response;
      approvedDynamicList.value = dynamicList.value.filter(item => item.status === '已审核');
      unapprovedDynamicList.value = dynamicList.value.filter(item => item.status!== '已审核');
    } else {
      dynamicList.value = [];
      approvedDynamicList.value = [];
      unapprovedDynamicList.value = [];
      ElMessage.error('获取的动态数据格式不正确');
    }
  } catch (error) {
    console.error('请求出错:', error);
    ElMessage.error('请求出错，请稍后重试');
  }
};
const  loadAll = async () => {
  try {
    const response = await request.get(`/comment/selectAllY`);
    console.log('loadAll 接口返回数据:', response);
    if (response && typeof response === 'object' && 'data' in response && Array.isArray(response.data)) {
      dynamicListall.value = response.data;
      console.log('loadAll 函数中打印 dynamicListall.value:', dynamicListall.value);
    } else {
      if (Array.isArray(response)) {
        dynamicListall.value = response;
        console.log('loadAll 函数中打印 dynamicListall.value:', dynamicListall.value);
      } else {
        dynamicListall.value = [];
        ElMessage.error('获取的动态数据格式不正确');
      }
    }
  } catch (error) {
    console.error('请求出错:', error);
    ElMessage.error('请求出错，请稍后重试');
  }
};

const dynamicClick = () => {
  currentTab.value = 'dynamic';
  load();
};

const allDynamicClick = async () => {
  currentTab.value = 'allDynamic';
  await loadAll(); // 等待 loadAll 函数执行完成
};

// 返回首页的方法
const goHome = () => {
  refreshKey.value += 1;
  router.push({
    path: '/front/Fhome'
  }).then(() => {
    // root.value.$forceUpdate(); // 移除原有的强制更新方法
  });
};

const handleFileSuccess = (res) => {
  // 根据后端实际返回的数据格式判断上传是否成功
  if (res.code === '200' && res.data) {
    formData.attachments = res.data;
    console.log('图片上传成功，URL:', formData.attachments);
  } else {
    console.error('图片上传失败，后端返回数据:', res);
    ElMessage.error('图片上传失败，请稍后重试');
  }
};

const handlePublishClick = () => {
  currentTab.value = 'publish';
  formData.postId = '';
  clearForm();
};

const publishArticle = () => {
  if (!formData.title ||!formData.content ||!formData.attachments) {
    ElMessage.error('请填写完整的文章标题、内容和封面');
    return;
  }
  if (formData.postId === '') {
    // 这里添加实际的发布文章请求逻辑
    request.post('/comment/add', formData).then((res) => {
      if (res.code === '200') {
        ElMessage.success('文章发布成功!');
        clearForm();
      } else {
        ElMessage.error(res.msg);
      }
    });
  } else {
    request.post('/comment/updateById', formData).then((res) => {
      if (res.code === '200') {
        ElMessage.success('文章更新成功!');
        clearForm();
        formData.postId = '';
      } else {
        ElMessage.error(res.msg);
      }
    });
  }
};

const deleteArticle = (id) => {
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('/comment/delete/' + id).then((res) => {
      if (res.code === '200') {
        ElMessage.success('文章删除成功!');
        clearForm();
        formData.postId = '';
      } else {
        ElMessage.error(res.msg);
      }
    });
  })
};
const clearForm = () => {
  formData.title = '';
  formData.content = '';
  formData.attachments = null;
  load();
  if (editorRef.value && editorRef.value.txt) {
    editorRef.value.txt.html('');
  }
  // 清空 el-upload 组件的文件列表
  const uploadInstance = document.querySelector('el-upload');
  if (uploadInstance && uploadInstance.$el) {
    const uploadInput = uploadInstance.$el.querySelector('input[type="file"]');
    if (uploadInput) {
      uploadInput.value = '';
    }
  }
};

const goToDetail = (id) => {
  // 跳转到文章详情页，需要根据实际路由配置修改
  router.push('/front/introductionDetail?id=' + id);
  loadAll();
  load();
};

const editUnapprovedDynamic = (dynamic) => {
  currentTab.value = 'publish';
  formData.postId = dynamic.postId;
  formData.title = dynamic.title;
  formData.content = dynamic.content;
  formData.attachments = dynamic.attachments;
  load();
};
</script>

<style scoped>
html,
body {
  height: 100%;
  margin: 0;
  padding: 0;
}

.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh; /* 使容器至少占据视口高度 */
}

.nav-bar {
  background-color: white;
  border-bottom: 0.5px solid #f1eeee;
  padding: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.button-group {
  padding: 10px 20px;
}

.button-group.el-button {
  margin-right: 10px;
}

.button-group.el-button.active {
  background-color: #409eff;
  color: white;
}

.main-content {
  flex:0; /* 让主要内容区域占据剩余空间 */
  background-color: white;
  padding: 10px;
  border-radius: 6px;
  margin-top: 70px;
  margin-bottom: 70px;
  margin-left: 10%;
  margin-right: 10%;
  box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);
  width: auto; /* 去除固定宽度 */
  height: auto; /* 去除固定高度 */
}
.dynamic-list {
  margin-bottom: 20px;
}

.dynamic-list h3 {
  margin-bottom: 10px;
}

.dynamic-list ul {
  list-style: none;
  padding: 0;
}

.dynamic-list li {
  padding: 5px 0;
  border-bottom: 1px solid #eee;
}

.alldynamic-list {
  margin-bottom: 20px;
}

.alldynamic-list h3 {
  margin-bottom: 10px;
}

.alldynamic-list ul {
  list-style: none;
  padding: 0;
}

.alldynamic-list li {
  padding: 5px 0;
  border-bottom: 1px solid #eee;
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