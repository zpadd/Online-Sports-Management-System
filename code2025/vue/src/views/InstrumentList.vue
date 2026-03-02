<template>
  <div>
    <!-- 新增按钮组 -->
    <div class="instrument-type-buttons">
      <el-button
          v-for="(type, index) in data.instrumentTypeOptions"
          :key="index"
          :type="(type === '全部' && data.instrumentType === null) || (type!== '全部' && data.instrumentType === data.instrumentTypeMap[type])? 'primary' : 'default'"
          @click="filterByType(type)"
          style="font-size: 15px"
      >
        {{ type }}
      </el-button>
    </div>
    <div class="instrument-container" style="background-color: white">
      <!-- 当没有仪器数据时显示提示信息 -->
      <div v-if="data.tableData.length === 0" class="no-instrument-tip">
        {{ isDataRequestError? '获取数据失败，请稍后重试' : '暂无可用仪器' }}
      </div>
      <div
          v-else
          class="instrument-wrapper"
      >
        <div
            v-for="(instrument, index) in data.tableData"
            :key="index"
            class="instrument-item"
            style="cursor: pointer;height: 375px"
            @click="instrument.instrumentPhoto!== comingImg && move(instrument.instrumentId)"
        >
          <img :src="instrument.instrumentPhoto" alt="仪器图片" class="instrument-photo" />
          <h3 class="instrument-name" style="font-size: 20px; font-weight: bold">{{ instrument.instrumentName }}</h3>
          <p class="instrument-desc">{{ instrument.instrumentContent }}</p>
          <el-button
              :type="getButtonType(instrument.status)"
              :disabled="!isInstrumentAvailable(instrument.status)"
          >
            {{ getButtonText(instrument.status) }}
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
  instrumentName: null,
  instrumentType: null, // 初始化时设置为null，表示默认显示全部数据
  pageNum: 1,
  pageSize: 8,
  total: 0,
  tableData: [],
  user: {},
  rows: [],
  ids: [],
  instrumentTypeOptions: [],
  instrumentTypeMap: {} // 新增一个对象来存储 title 到 id 的映射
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
  console.log('开始加载数据，当前页码:', data.pageNum, '，当前仪器类型:', data.instrumentType);
  request.get('/instrument/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      instrumentName: data.instrumentName,
      instrumentType: data.instrumentType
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
                instrumentPhoto: comingImg,
                instrumentName: '新仪器即将上架',
                instrumentContent: '敬请期待！',
                status: '不可租赁'
              };
              for (let i = 0; i < needToFillCount; i++) {
                currentPageData.push({...virtualData});
              }
            }
          }
          data.tableData = currentPageData;
          data.total = res.data.total;
          console.log('数据加载成功，当前数据:', data.tableData);
        } else {
          isDataRequestError.value = true;
          // 可以根据不同错误码做更细致处理
          ElMessage.error(res.msg);
          console.log('数据加载失败，错误信息:', res.msg);
        }
      })
      .catch((error) => {
        isDataRequestError.value = true;
        ElMessage.error(`网络错误，获取数据失败，请稍后重试: ${error.message}`);
        console.log('数据加载失败，网络错误:', error.message);
      });
};

// 初始加载数据
load();

// 获取仪器类型选项
const getInstrumentTypeOptions = () => {
  request.get('/category/selectAll')
      .then((res) => {
        if (res.code === '200') {
          // 过滤id首字母为I的仪器类型
          const filteredTypes = res.data.filter(type => type.id.startsWith('I'));
          console.log('获取到的所有类型数据:', res.data);
          console.log('过滤后的类型数据:', filteredTypes);
          // 添加“全部”选项
          data.instrumentTypeOptions = ['全部',...filteredTypes.map(type => type.title)];
          // 建立 title 到 id 的映射
          filteredTypes.forEach(type => {
            data.instrumentTypeMap[type.title] = type.id;
          });
        } else {
          ElMessage.error(res.msg);
          console.log('获取仪器类型选项失败，错误信息:', res.msg);
        }
      })
      .catch((error) => {
        ElMessage.error(`获取仪器类型选项失败: ${error.message}`);
        console.log('获取仪器类型选项失败，网络错误:', error.message);
      });
};
getInstrumentTypeOptions();

// 根据仪器类型过滤数据
const filterByType = (type) => {
  if (!type) {
    ElMessage.error('仪器类型数据异常，请检查');
    return;
  }
  data.instrumentType = type === '全部'? null : data.instrumentTypeMap[type];
  console.log('当前选择的仪器类型:', data.instrumentType);
  data.pageNum = 1;
  load();
};

// 判断仪器是否可用
const isInstrumentAvailable = (status) => {
  return status === '可租赁';
};

// 根据仪器状态获取按钮类型
const getButtonType = (status) => {
  if (status === '可租赁') {
    return 'primary';
  } else if (status === '不可租赁') {
    return 'danger';
  }
  return 'default';
};

// 根据仪器状态获取按钮文本
const getButtonText = (status) => {
  if (status === '可租赁') {
    return '可租赁';
  } else if (status === '不可租赁') {
    return '不可用';
  }
  return '';
};

// 创建跳转函数 move
const router = useRouter();
const move = (instrumentId) => {
  console.log('尝试跳转，instrumentId:', instrumentId);
  if (!instrumentId) {
    ElMessage.error('仪器 ID 为空，无法跳转');
    return;
  }
  // 修改跳转路径
  router.push({
    path: `/front/instrumentListDetails/${instrumentId}`
  }).catch((error) => {
    ElMessage.error(`跳转失败: ${error.message}`);
    console.error('Navigation error:', error);
  });
};
</script>

<style scoped>
.instrument-type-buttons {
  margin: 10px 0; /* 修改margin值，使其左对齐 */
  text-align: left; /* 设置文本左对齐 */
  margin-left: 200px;
}
.instrument-container {
  display: flex;
  flex-wrap: wrap;
  width: 100%;
  justify-content: center; /* 卡片容器内容居中 */
}
.instrument-wrapper {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  width: 80%;
  height: fit-content;
}
.instrument-item {
  width: calc(25% - 20px); /* 一行四个，减去间隔 */
  margin: 10px;
  height: fit-content;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}
.instrument-photo {
  width: 100%;
  height: 220px;
}
.instrument-name {
  margin: 10px;
  font-size: 16px;
  font-weight: normal;
}
.instrument-desc {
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
.no-instrument-tip {
  width: 100%;
  text-align: center;
  font-size: 18px;
  padding: 50px 0;
}
</style>