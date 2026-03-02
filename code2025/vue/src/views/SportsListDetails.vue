<template>
  <div class="container" >
    <div class="header" style="background-color: #fffefe; border: 1px solid #f0f0f0;border-radius: 6px; box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);">
      <img class="header-img" :src="event.sportsPhoto" alt="比赛图片">
      <div class="header-info">
        <h2 class="header-title" style="font-weight: bold;font-size: 25px;margin-left: 25%">{{ event.sportsName }}</h2>
        <p class="header-detail"><span style="color: #6a6969;">举办场地:</span> {{ getSportsLocationTitle(event.sportsLocation) }}</p>
        <p class="header-detail"><span style="color: #6a6969;">比赛类型:</span> {{ getSportsKindsTitle(event.sportsKinds) }}</p>
        <p class="header-detail"><span style="color: #6a6969;">裁判员:</span> {{ event.refereeName }}</p>
        <p class="header-detail"><span style="color: #6a6969;">开始时间:</span> {{ event.startTime }}</p>
        <p class="header-detail"><span style="color: #6a6969;">结束时间:</span> {{ event.endTime }}</p>
        <p class="header-detail"><span style="color: #6a6969;">可报人数:</span> {{ event.sportsPeonum }}</p>
        <span class="header-status" style="margin-top: 12px"><span style="color: #6a6969;">比赛状态:</span>
          <el-button
              :type="getButtonType(event.sportsTime)"
              :disabled="!isRegistrationOpen(event.sportsTime)"
              style="margin-left:10px;font-size: 15px"
          >
            {{ getButtonText(event.sportsTime) }}
          </el-button>
        </span>
        <p class="header-detail"><span style="color: #6a6969;">比赛简介:</span> {{ event.sportsContent }}</p>
        <button
            :disabled="isButtonDisabled"
            style="float: right;font-size: 15px;margin: 10px"
            class="header-button"
            @click="check(sportsId)"
        >
          立即报名
        </button>
      </div>
    </div>
    <div class="detail-section"  style="margin-top: 50px;background-color: #fffefe;border: 1px solid #f0f0f0;border-radius: 6px; box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);">
      <h3 class="detail-title" style="border-bottom: 1.5px solid beige;margin-left: 10px;font-size: 40px;margin-top: 10px">比赛详情</h3>
      <div v-html="event.sportsLimit" style="margin-top: 50px;padding: 0  50px;padding-bottom: 20px"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import request from '@/utils/request.js';
import {ElMessage, ElMessageBox} from "element-plus"; // 假设这是你的请求工具

// 获取路由参数中的 sportsId
const route = useRoute();
const sportsId = route.params.sportsId;
const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
});
// 定义用于存储赛事数据的响应式对象
const event = reactive({
  sportsPhoto: '',
  sportsName: '',
  sportsLocation: '',
  refereeName: '',
  startTime: '',
  endTime: '',
  sportsPeonum: '',
  sportsContent: '',
  sportsLimit: '',
  sportsTime: '' // 明确声明 sportsTime 属性
});

// 新增：存储比赛类型和比赛场地列表的数据变量
const sportsKindsList = ref([]);
const sportsLocationList = ref([]);

// 新增：根据 id 获取比赛类型的显示名称
const getSportsKindsTitle = (id) => {
  const item = sportsKindsList.value.find(item => item.id === id);
  return item? item.sportsLocation : '';
};

// 新增：根据 id 获取比赛场地的显示名称
const getSportsLocationTitle = (id) => {
  const item = sportsLocationList.value.find(item => item.id === id);
  return item? item.sportsLocation : '';
};

// 新增：时间范围解析函数，增加对时间范围参数的非空判断
const parseTimeRange = (timeRange) => {
  if (!timeRange) {
    return { now: new Date(), start: null, end: null };
  }
  const [startTime, endTime] = timeRange.split(' - ');
  const start = new Date(startTime);
  const end = endTime? new Date(endTime) : null;
  const now = new Date();
  return { now, start, end };
};

// 根据比赛时间获取状态标签文本
const getStatusTag = (startTime, endTime) => {
  const { now, start, end } = parseTimeRange(`${startTime} - ${endTime}`);
  if (now < start) {
    return '报名中';
  } else if (now >= start && (end === null || now <= end)) {
    return '比赛中';
  } else {
    return '已结束';
  }
};

// 根据比赛时间获取按钮类型
const getButtonType = (timeRange) => {
  const { now, start, end } = parseTimeRange(timeRange);
  if (now < start) {
    return 'primary';
  } else if (now >= start && (end === null || now <= end)) {
    return 'warning';
  } else {
    return 'danger';
  }
};

// 判断是否可以报名
const isRegistrationOpen = (timeRange) => {
  const { now, start } = parseTimeRange(timeRange);
  return now < start;
};

// 根据比赛时间获取按钮文本
const getButtonText = (timeRange) => {
  const { now, start, end } = parseTimeRange(timeRange);
  if (now < start) {
    return '报名中';
  } else if (now >= start && (end === null || now <= end)) {
    return '比赛中';
  } else {
    return '已结束';
  }
};
// 初始值应该设置为 false，因为要根据后续比赛状态判断是否禁用
const isButtonDisabled = ref(false);
// 初始加载数据
onMounted(() => {
  if (sportsId) {
    // 获取比赛详情
    request.get(`/sports/selectById/`+sportsId)
        .then((res) => {
          const data = res;
          // 假设接口返回数据中有 sportsTime 字段，格式为 "开始时间 - 结束时间"
          if (data.sportsTime) {
            event.sportsTime = data.sportsTime;
            const timeParts = data.sportsTime.split(' - ');
            if (timeParts.length === 2) {
              event.startTime = timeParts[0];
              event.endTime = timeParts[1];
            }
          }
          // 将其他数据赋值给 event 对象
          Object.assign(event, data);

          // 获取比赛类型和场地列表
          Promise.all([
            request.get('/category/getDetails') ,// 获取到的场地类型
            request.get('/category/getDetails') //获取到的种类类型
          ])
              .then(([kindsRes, locationRes]) => {
                if (Array.isArray(kindsRes)) {
                  sportsKindsList.value = kindsRes;
                } else {
                  console.error('获取比赛类型列表失败，数据不是预期的数组类型');
                }
                if (Array.isArray(locationRes)) {
                  sportsLocationList.value = locationRes;
                } else {
                  console.error('获取比赛场地列表失败，数据不是预期的数组类型');
                }
                // 在这里根据比赛状态设置按钮禁用状态
                if (getButtonText(event.sportsTime) === '比赛中' || getButtonText(event.sportsTime) === '已结束') {
                  isButtonDisabled.value = true;
                }
              })
              .catch((error) => {
                console.error('获取比赛类型或场地列表失败:', error.message);
              });
        })
        .catch((error) => {
          console.error('获取比赛详情失败:', error.message);
        });
  }
});

const check = async (sportsId) => {
    try {
      const res =await request.get('/sportsReserve/compare', {
        params: {
          userId: data.user.userId,
          sportsId: sportsId
        }
      });
      console.log(res.data)
        if (res.data>0) {
          ElMessage.warning("你已报名该活动，不可重复报名！");
        } else {
          // 统计已报名人数，与可报人数进行对比
          request.get("/sportsReserve/countById/"+ sportsId).then((res) => {
            if (res.data >= event.sportsPeonum) {
              ElMessage.warning("报名人数已满!");
            } else {
              const reserveData = {
                sportsId: sportsId,
                sportsName: event.sportsName,
                sportsKinds: event.sportsKinds,
                sportsLocation: event.sportsLocation,
                refereeName: event.refereeName,
                userId: data.user.userId,
                userName: data.user.userName,
              };
              request.post("/sportsReserve/insert", reserveData)
                  .then((res) => {
                    console.log(res)
                    if (res.code === '200') {
                      ElMessage.success("报名成功!");
                    } else {
                      console.log(res.message);
                    }
                  })
                  .catch((error) => {
                    console.error('报名请求失败:', error.message);
                  });
            }
          }).catch((error) => {
            console.error('统计已报名人数请求失败:', error.message);
          });
        }
    } catch (error) {
      console.error('查询用户活动参与情况失败:', error);
    }
};
</script>

<style scoped>
.container {
  width: 60%;
  margin: 0 auto;
  padding: 10px;
}

.header {
  display: flex;
  margin-bottom: 20px;
}

.header-img {
  width: 60%;
  height: 500px;
  margin: 10px;
  object-fit: cover;
}

.header-info {
  padding-left: 10px;
  width: 75%;
}

.header-title {
  font-size: 20px;
  margin-bottom: 10px;
}

.header-detail {
  font-size: 18px;
  margin-bottom: 5px;
}
.header-detail.span {
  font-size: 18px; /* 可以根据需要设置字体大小 */
  filter: blur(1px); /* 使用 blur() 函数设置模糊效果，1px 是模糊半径，可以根据需要调整 */
}
.header-status {
  display: block;
  font-size: 18px;
  margin-bottom: 5px;
}

/* 修改状态标签的样式 */
.status-tag {
  padding: 3px 8px;
  border-radius: 3px;
}

.status-tag[content="报名中"] {
  background-color: #4CAF50; /* 绿色 */
  color: white;
}

.status-tag[content="比赛中"] {
  background-color: #FFC107; /* 黄色 */
  color: black;
}

.status-tag[content="已结束"] {
  background-color: #F44336; /* 红色 */
  color: white;
}



.header-button {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 3px;
  cursor: pointer;
}

.detail-section {
  border-top: 1px solid #f0f0f0;
  padding-top: 20px;
}

.detail-title {
  font-size: 18px;
  margin-bottom: 10px;
}

.detail-content {
  padding: 0 10px;
}

.status-tag {
  padding: 3px 8px;
  border-radius: 3px;
  display: inline-block;
}

.status-tag[content="报名中"] {
  background-color: #1E90FF!important; /* 蓝色，和图片中报名中按钮颜色一致 */
  color: white!important;
}
.status-tag[content="比赛中"] {
  background-color: #F5DEB3!important; /* 类似图片中比赛中按钮的浅黄色 */
  color: #333!important; /* 深灰色文字 */
}
.status-tag[content="已结束"] {
  background-color: #FF6961!important; /* 类似图片中已结束按钮的浅红色 */
  color: white!important;
}
.header-button:disabled {
  background-color: #1E90FF; /* 禁用时的背景色，可根据需求调整 */
  cursor: not-allowed; /* 禁用时的鼠标样式 */
  opacity: 0.6; /* 禁用时的透明度，可根据需求调整 */
}
</style>