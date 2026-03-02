<template>
  <div class="card">
    <!-- 首页内容渲染 -->
    <!--轮播图-->
    <div style="margin-bottom: 20px;width: 100%;">
        <el-carousel height="400px">
        <el-carousel-item v-for="item in data.lunboData" :key="item">
          <img :src="item.attachments" alt="" style="height: 400px; width: 100%; cursor: pointer " @click="handleLunboClick(item)">
        </el-carousel-item>
      </el-carousel>
    </div>
    <div class="card" style="display: flex">
      <!-- 推荐内容 -->
      <div style="width: 50%;margin-left:50px;margin-right: 10px">
        <div style="display: flex;margin-bottom: 25px">
          <div style="font-size: 18px; border-left: 6px solid rgba(8, 117, 237, 0.4); padding-left: 10px; height: 30px; line-height: 30px;width: 1000px">推荐内容</div>
          <div class="view-all-link" style="text-align: right;">
            <el-link type="primary" style="color: #605e5e;font-size: 15px" @click="viewAllContents">查看全部内容></el-link>
          </div>
        </div>
        <div style="margin-top: 20px">
          <el-row :gutter="20">
            <el-col :span="12" v-for="item in data.commentData" style="margin-bottom: 20px">
              <img :src="item.attachments" alt="" style="width: 100%; height: 220px; border-radius: 5px; cursor: pointer" @click="handleCommentClick(item)" @mousedown="scaleUp" @mouseup="scaleDown" @mouseleave="scaleDown">
              <div style="font-size: 16px; font-weight: bold; line-height: 30px ; height: 30px; cursor: pointer" @click="handleCommentClick(item)" @mousedown="scaleUp" @mouseup="scaleDown" @mouseleave="scaleDown">{{ item.title }}</div>
              <div style="display: flex; align-items: center; margin-top: 10px; grid-gap: 10px">
                <img :src="item.userProfile" alt="" style="width: 35px; height: 35px; border-radius: 50%">
                <div style="font-size: 15px">{{ item.userName }}</div>
                <div style="color: #666666">{{ item.createTime }}</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
      <!-- 公告 -->
      <div  style="margin-top: 10px; width: 40%;margin-left: 50px;height: fit-content">
        <div style="font-size: 18px; border-left: 6px solid rgba(6,241,9,0.4); padding-left: 10px; height: 30px; line-height: 30px;margin-bottom: 30px">公告信息</div>
        <el-timeline style="max-width: 800px;">
          <el-timeline-item :timestamp="item.time" color="#0bbd87" placement="top" v-for="item in data.noticeData">
            <div style="font-size: 25px; margin-bottom: 10px">{{item.title}}</div>
            <div style="font-size: 20px">{{item.content}}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
    <!-- 最新比赛 移到下方，独立一行展示，调整宽度等样式 -->
    <div class="card" style="margin-top: 10px; width: 100%;height: fit-content">
      <div style="display: flex">
        <div style="font-size: 18px; border-left: 6px solid rgba(6,241,9,0.4); padding-left: 10px; height: 30px; line-height: 30px;margin-bottom: 30px;margin-left: 180px;width: 500px">最新比赛</div>
        <div class="view-all-link" style="text-align: right;">
          <el-link type="primary" style="color: #605e5e;font-size: 15px" @click="viewAllMatches">查看全部比赛></el-link>
        </div>
      </div>
      <div class="sports-event-container" style="background-color: white">
        <!-- 当没有赛事数据时显示提示信息 -->
        <div v-if="data.tableData.length === 0" class="no-event-tip">
          {{ isDataRequestError? '获取数据失败，请稍后重试' : '活动即将到来' }}
        </div>
        <div
            v-else
            class="event-wrapper"
        >
          <div
              v-for="(event, index) in data.tableData"
              :key="index"
              class="sports-event-item"
              style="cursor: pointer"
              @click="event.sportsPhoto!== comingImg && move(event.sportsId)"
          >
            <img :src="event.sportsPhoto" alt="赛事图片" class="event-sportsPhoto" />
            <h3 class="event-sportsName" style="font-size: 20px;font-weight: bold">{{ event.sportsName }}</h3>
            <p class="event-sportsContent event-desc">{{ event.sportsContent }}</p>
            <el-button
                :type="getButtonType(event.sportsTime)"
                :disabled="!isRegistrationOpen(event.sportsTime)"
            >
              {{ getButtonText(event.sportsTime) }}
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import comingImg from "@/assets/imgs/coming.png";

// 记录轮播图点击次数
const lunboClickCount = ref(0);
// 用于控制缩放动画
const isScaled = ref(false);
// 新增标识获取比赛数据是否出错
const isMatchDataRequestError = ref(false);

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  commentData: [],
  lunbo: [],
  lunboData: [],
  noticeData: [],
  tableData: [] // 新增最新比赛数据数组
});

const loadComment = () => {
  request.get('/comment/selectAll').then((res) => {
    console.log('loadComment - 接口返回数据:', res);
    if (res.code === '200') {
      const allCommentData = res.data;
      console.log('loadComment - 原始评论数据:', allCommentData);
      // 筛选出已审核的评论
      const approvedComments = allCommentData.filter(comment => comment.status === '已审核');
      approvedComments.sort(() => Math.random() - 0.5);
      data.commentData = approvedComments.slice(0, 4);
      console.log('loadComment - 处理后的评论数据:', data.commentData);
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const loadLunbo = () => {
  request.get('/lunbo/selectAll1').then((res) => {
    console.log('loadLunbo - 接口返回数据:', res);
    const allLunboData = res;
    console.log('loadLunbo - 原始轮播数据:', allLunboData);
    if (Array.isArray(allLunboData)) {
      allLunboData.sort(() => Math.random() - 0.5);
      data.lunboData = allLunboData.slice(0, 4);
      console.log('loadLunbo - 处理后的轮播数据:', data.lunboData);
    } else {
      console.error('接口返回的 data 不是一个数组:', allLunboData);
      // 可以根据情况进行错误处理，比如显示提示信息
    }
  });
};

const router = useRouter();

const handleLunboClick = (item) => {
  lunboClickCount.value++;
  console.log('轮播图点击次数:', lunboClickCount.value);
  router.push('/front/lunboDetail?id=' + item.lunId);
};

const handleCommentClick = (item) => {
  router.push('/front/introductionDetail?id=' + item.postId);
};

const scaleUp = () => {
  isScaled.value = true;
};

const scaleDown = () => {
  isScaled.value = false;
};

const loadNotice = () => {
  request.get("/notice/selectAll").then(res => {
    if (res.code === '200') {
      data.noticeData = res.data;
      if (data.noticeData.length > 4) {
        data.noticeData = data.noticeData.slice(0, 3);
      }
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 新增加载最新比赛数据函数
const loadMatch = () => {
  request.get('/sports/selectAll').then((res) => {
    if (res.code === '200') {
      data.tableData = res.data;
      isMatchDataRequestError.value = false;
      if (data.tableData.length > 8) {
        data.tableData = data.tableData.slice(0, 8);
      }
    } else {
      ElMessage.error(res.msg);
      isMatchDataRequestError.value = true;
    }
  });
};

// 提取公共时间解析函数
const parseTimeRange = (timeRange) => {
  const [startTime, endTime] = timeRange.split(' - ');
  const start = new Date(startTime);
  const end = endTime? new Date(endTime) : null;
  const now = new Date();
  return { now, start, end };
};

const getButtonType = (event) => {
  const timeRange = String(event); // 将 timeRange 转换为字符串
  const { now, start, end } = parseTimeRange(timeRange);
  if (now < start) {
    return 'primary';
  } else if (now >= start && (end === null || now <= end)) {
    return 'warning';
  } else {
    return 'danger';
  }
};

const isRegistrationOpen = (event) => {
  const timeRange = String(event); // 将 timeRange 转换为字符串
  const { now, start } = parseTimeRange(timeRange);
  return now < start;
};

const getButtonText = (event) => {
  const timeRange = String(event); // 将 timeRange 转换为字符串
  const { now, start, end } = parseTimeRange(timeRange);
  if (now < start) {
    return '报名中';
  } else if (now >= start && (end === null || now <= end)) {
    return '比赛中';
  } else {
    return '已结束';
  }
};

// 创建跳转函数 move
const move = (sportsId) => {
  // 使用 path 进行跳转
  router.push({
    path: `/front/sportsListDetails/${sportsId}`
  }).catch((error) => {
    console.error('Navigation error:', error);
  });
};

const handleMatchClick = (sportsId) => {
  move(sportsId);
};

const viewAllMatches = () => {
  router.push('/front/sportsList');
};

const viewAllContents=()=>{
  router.push({
    path: `/front/comment/${data.user.userId}`
  })
}
onMounted(() => {
  loadComment();
  loadLunbo();
  loadNotice();
  loadMatch(); // 新增在页面挂载时加载最新比赛数据
});
</script>

<style scoped>
img:active,
div[style*="font-size: 16px; font-weight: bold"]:active {
  transform: scale(0.95);
  transition: transform 0.1s ease;
}
.no-event-tip {
  text-align: center;
  font-size: 16px;
  color: #666;
  padding: 20px 0;
}
.event-wrapper {
  padding: 0 10px;
}
.sports-event-item {
  width: 100%; /* 可以根据实际情况调整宽度，这里先设为100% */
  border: 1px solid #e0e0e0;
  border-radius: 5px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  padding: 10px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}
.event-sportsPhoto {
  width: 100%;
  height: auto;
  border-radius: 5px;
  margin-bottom: 10px;
}
.event-sportsName {
  margin-bottom: 5px;
}
.event-sportsContent {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.sports-event-container {
  display: flex;
  flex-wrap: wrap;
  width: 100%;
  justify-content: center; /* 卡片容器内容居中 */
}
.event-wrapper {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  width: 80%;
  height: fit-content;
}
.sports-event-item {
  width: calc(25% - 20px); /* 一行四个，减去间隔 */
  margin: 10px;
  height: fit-content;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}
.event-sportsPhoto {
  width: 100%;
  height: 235px;
}
.event-sportsName {
  margin: 10px;
  font-size: 16px;
  font-weight: normal;
}
.event-desc {
  margin: 0 10px 10px;
  font-size: 14px;
  line-height: 1.4;
  height: 4.2em;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}
.pagination-container {
  width: 100%;
  text-align: center;
  margin-top: 20px;
  margin-left: 10%;
}
.no-event-tip {
  width: 100%;
  text-align: center;
  font-size: 18px;
  padding: 50px 0;
}
.view-all-link {
  width: 100%;
  text-align: right;
  padding: 0 10px;
}
</style>