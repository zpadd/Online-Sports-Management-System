  <template>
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
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="data.pageNum"
            v-model:page-size="data.pageSize"
            layout="prev, pager, next"
            :total="data.total"
            @current-change="handlePageChange"
        />
      </div>
    </div>
  </template>

<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import request from '@/utils/request.js';
import { useRouter } from 'vue-router';
// 引入图片
import comingImg from '@/assets/imgs/coming.png';

/* 表单数据 */
const data = reactive({
  sportsName: null,
  sportsKinds: null,
  pageNum: 1,
  pageSize: 8,
  total: 0,
  tableData: [],
  user: {},
  rows: [],
  ids: [],
  sportsKindsList: [], // 用于存储从后端获取的比赛类型列表
  sportsLocationList: [] // 用于存储从后端获取的比赛场地列表
});
// 新增变量用于标识是否是数据请求错误
const isDataRequestError = ref(false);

// 从localStorage获取user并处理解析错误
const userStr = localStorage.getItem('code_user');
if (userStr) {
  try {
    data.user = JSON.parse(userStr);
  } catch (error) {
    console.warn('解析localStorage中的user数据失败', error);
    data.user = {};
  }
}

/* 处理分页变化 */
const handlePageChange = (newPageNum) => {
  data.pageNum = newPageNum;
  load();
};

/* 加载数据 */
const load = () => {
  request.get('/sports/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      sportsName: data.sportsName,
      sportsKinds: data.sportsKinds
    }
  })
      .then((res) => {
        if (res.code === '200') {
          const list = res.data.list;
          let currentPageData = [];
          let remainingData = list;
          let currentPage = data.pageNum;
          // 循环处理，直到剩余数据不足一页或者处理到最后一页
          while (remainingData.length > 0) {
            const startIndex = (currentPage - 1) * data.pageSize;
            const endIndex = startIndex + data.pageSize;
            const pageData = remainingData.slice(0, data.pageSize);
            remainingData = remainingData.slice(data.pageSize);
            if (currentPage === data.pageNum) {
              currentPageData = pageData;
            }
            currentPage++;
          }
          // 判断是否为最后一页
          const isLastPage = data.total - (data.pageNum - 1) * data.pageSize <= data.pageSize;
          if (isLastPage) {
            const needToFillCount = data.pageSize - currentPageData.length;
            if (needToFillCount > 0) {
              // 补充虚拟数据
              const virtualData = {
                sportsPhoto: comingImg,
                sportsName: '新活动即将到来',
                sportsContent: '敬请期待！',
                sportsTime: ''
              };
              for (let i = 0; i < needToFillCount; i++) {
                currentPageData.push({...virtualData});
              }
            }
          }
          data.tableData = currentPageData;
          data.total = res.data.total;
        } else {
          isDataRequestError.value = true;
          // 可以根据不同错误码做更细致处理
          ElMessage.error(res.msg);
        }
      })
      .catch((error) => {
        isDataRequestError.value = true;
        ElMessage.error(`网络错误，获取数据失败，请稍后重试: ${error.message}`);
      });
};

// 初始加载数据
load();

// 提取公共时间解析函数
const parseTimeRange = (timeRange) => {
  const [startTime, endTime] = timeRange.split(' - ');
  const start = new Date(startTime);
  const end = endTime? new Date(endTime) : null;
  const now = new Date();
  return { now, start, end };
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

// 创建跳转函数 move
const router = useRouter();
const move = (sportsId) => {
  // 使用 path 进行跳转
  router.push({
    path: `/front/sportsListDetails/${sportsId}`
  }).catch((error) => {
    console.error('Navigation error:', error);
  });

};
</script>

<style scoped>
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
</style>