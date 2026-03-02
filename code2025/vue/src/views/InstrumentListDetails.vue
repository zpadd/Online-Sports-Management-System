<template>
  <div class="container">
    <div class="header" style="background-color: #fffefe; border: 1px solid #f0f0f0;border-radius: 6px; box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);">
      <img class="header-img" :src="instrument.instrumentPhoto" alt="仪器图片">
      <div class="header-info">
        <h2 class="header-title" style="font-weight: bold;font-size: 25px;margin-left: 25%">{{ instrument.instrumentName }}</h2>
        <p class="header-detail"><span style="color: #6a6969;">仪器类型:</span> {{ getInstrumentTypeTitle(instrument.instrumentType) }}</p>
        <p class="header-detail"><span style="color: #6a6969;">所藏位置:</span> {{ instrument.instrumentLocation }}</p>
        <p class="header-detail"><span style="color: #6a6969;">仪器状态:</span> {{ instrument.status }}</p>
        <p class="header-detail"><span style="color: #6a6969;">租赁费用:</span> {{ instrument.rentalFee }}</p>
        <p class="header-detail"><span style="color: #6a6969;">仪器剩余数目:</span> {{ remainingInstrumentNum }}</p>
        <span class="header-status" style="margin-top: 12px"><span style="color: #6a6969;">状态:</span>
          <el-button
              :type="getButtonType(instrument.status)"
              :disabled="!isInstrumentAvailable(instrument.status)"
              style="margin-left:10px;font-size: 15px"
          >
            {{ getButtonText(instrument.status) }}
          </el-button>
        </span>
        <p class="header-detail"><span style="color: #6a6969;">仪器简介:</span> {{ instrument.instrumentContent }}</p>
        <!-- 新增立即租赁按钮 -->
        <button
            :disabled="!isInstrumentAvailable(instrument.status)"
            style="float: right;font-size: 15px;margin: 10px"
            class="header-button"
            @click="check(instrumentId)"
        >
          立即租赁
        </button>
      </div>
    </div>
    <div class="detail-section"  style="margin-top: 50px;background-color: #fffefe;border: 1px solid #f0f0f0;border-radius: 6px; box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);">
      <h3 class="detail-title" style="border-bottom: 1.5px solid beige;margin-left: 10px;font-size: 40px;margin-top: 10px">仪器详情</h3>
      <div v-html="instrument.instrumentDescrip" style="margin-top: 50px;padding: 0  50px;padding-bottom: 20px"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import request from '@/utils/request.js';
import { ElMessage } from 'element-plus';

// 获取路由参数中的 instrumentId
const route = useRoute();
const instrumentId = route.params.instrumentId;

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
});

// 定义用于存储仪器数据的响应式对象
const instrument = reactive({
  instrumentPhoto: '',
  instrumentName: '',
  instrumentType: '',
  status: '',
  rentalFee: '',
  instrumentNum: '',
  instrumentContent: '',
  instrumentDescrip: '',
});

// 新增：存储仪器类型列表的数据变量
const instrumentTypeOptions = ref([]);

// 新增：用于存储已租赁仪器数量
const instrumentNumI = ref(0);

// 新增：计算并返回剩余仪器数量
const remainingInstrumentNum = computed(() => {
  const num = parseInt(instrument.instrumentNum, 10) || 0; // 增加默认值处理
  const rentedNum = parseInt(instrumentNumI.value, 10) || 0; // 增加默认值处理
  return num - rentedNum;
});

// 新增：根据 id 获取仪器类型的显示名称
const getInstrumentTypeTitle = (id) => {
  const item = instrumentTypeOptions.value.find(item => item.id === id);
  return item? item.sportsLocation : '';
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

// 初始加载数据
onMounted(() => {
  if (instrumentId) {
    // 获取仪器详情
    request.get(`/instrument/selectById/${instrumentId}`)
        .then((res) => {
          // 对接口返回数据进行类型检查
          if (typeof res === 'object' && res!== null) {
            Object.assign(instrument, res);
          } else {
            console.error('获取仪器详情失败，返回数据格式不正确');
            ElMessage.error('获取仪器详情失败，请稍后重试');
            return;
          }

          // 获取已租赁仪器数量，假设接口为 /instrumentReserve/countById/${instrumentId}
          request.get(`/instrumentReserve/countById/${instrumentId}`)
              .then((countRes) => {
                if (typeof countRes === 'object' && countRes.data!== undefined) {
                  instrumentNumI.value = countRes.data;
                } else {
                  console.error('获取已租赁仪器数量失败，返回数据格式不正确');
                  ElMessage.error('获取已租赁仪器数量失败，请稍后重试');
                }
              })
              .catch((error) => {
                console.error('获取已租赁仪器数量失败:', error.message);
                ElMessage.error('获取已租赁仪器数量失败，请稍后重试');
              });

          // 获取仪器类型列表
          request.get('/category/getDetails')
              .then((typeRes) => {
                if (Array.isArray(typeRes)) {
                  instrumentTypeOptions.value = typeRes;
                } else {
                  console.error('获取仪器类型列表失败，数据不是预期的数组类型');
                }
              })
              .catch((error) => {
                console.error('获取仪器类型列表失败:', error.message);
                ElMessage.error('获取仪器类型列表失败，请稍后重试');
              });
        })
        .catch((error) => {
          console.error('获取仪器详情失败:', error.message);
          ElMessage.error('获取仪器详情失败，请稍后重试');
        });
  }
});

// 新增点击按钮的处理函数
const check = (instrumentId) => {
  // 检查用户是否已经报名
  request.get(`/instrumentReserve/compare?userId=${data.user.userId}&instrumentId=${instrumentId}`)
      .then((res) => {
        if (typeof res === 'object' && res.data!== undefined) {
          const hasParticipated = res.data;
          if (hasParticipated) {
            ElMessage.warning('该仪器只能被租赁一次！');
          } else {
            // 统计已租赁人数的接口请求
            request.get(`/instrumentReserve/countById/${instrumentId}`)
                .then((countRes) => {
                  if (typeof countRes === 'object' && countRes.data!== undefined) {
                    const reservedCount = countRes.data;
                    const availableCount = remainingInstrumentNum.value;
                    if (reservedCount >= availableCount) {
                      ElMessage.warning('租赁人数已满');
                    } else {
                      // 构造要插入的数据
                      const insertData = {
                        userId: data.user.userId,
                        userName: data.user.userName,
                        instrumentId: instrumentId,
                        instrumentName: instrument.instrumentName, // 修正属性引用
                        instrumentKinds: instrument.instrumentType, // 修正属性引用
                        instrumentLocation: instrument.instrumentLocation,
                        reserveTime: new Date().toISOString() // 当前时间作为租赁时间
                      };

                      // 调用插入接口
                      request.post('/instrumentReserve/insert', insertData)
                          .then(() => {
                            ElMessage.success('租赁成功');
                          })
                          .catch((error) => {
                            console.error('插入租赁记录失败:', error.message);
                            ElMessage.error('租赁失败，请稍后重试');
                          });
                    }
                  } else {
                    console.error('统计已租赁人数失败，返回数据格式不正确');
                    ElMessage.error('统计已租赁人数失败，请稍后重试');
                  }
                })
                .catch((error) => {
                  console.error('统计已租赁人数失败:', error.message);
                  ElMessage.error('统计已租赁人数失败，请稍后重试');
                });
          }
        } else {
          console.error('检查用户报名状态失败，返回数据格式不正确');
          ElMessage.error('检查用户报名状态失败，请稍后重试');
        }
      })
      .catch((error) => {
        console.error('检查用户报名状态失败:', error.message);
        ElMessage.error('检查用户报名状态失败，请稍后重试');
      });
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

.header-status {
  display: block;
  font-size: 18px;
  margin-bottom: 5px;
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

.header-button {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 3px;
  cursor: pointer;
}

.header-button:disabled {
  background-color: #1E90FF; /* 禁用时的背景色，可根据需求调整 */
  cursor: not-allowed; /* 禁用时的鼠标样式 */
  opacity: 0.6; /* 禁用时的透明度，可根据需求调整 */
}
</style>