<template>
  <div style="display: flex; grid-gap: 10px;width: 100%">
    <div class="main-content">
      <div class="card" v-if="data.user.role === 'user'">欢迎您使用本系统!</div>
      <div style="display: flex; grid-gap: 10px">
        <!-- 饼图将渲染在此处，假设想把宽度从30%调整为35% -->
        <div class="card" style="height: 427px; width: 40%;margin-left: 10px" id="pie"></div>
        <!-- 柱状图将渲染在此处，假设把宽度从40%调整为45%  -->
        <div class="card" style="height: 427px; width: 55%" id="bar"></div>
        <div class="right-content" style="height: 200px; width: 15%">
          <!-- 这里仪器数量、比赛数量等信息展示区域所在的容器宽度也相应调整 -->
          <div class="card" style="display: flex;width: 200px">
            <img src="D:\work\app\code2025\vue\src\assets\imgs\instrumentCount.png" style="width:25%;height: 50px">
            <div style="margin-left: 25px;margin-top:2%;display: flex; flex-direction: column; align-items: center;">
              <span style="font-size: 18px">仪器数量</span>
              <span>{{ instrumentCount }}</span>
            </div>
          </div>
          <div class="card" style="display: flex;width: 200px">
            <img src="D:\work\app\code2025\vue\src\assets\imgs\sportsCount.png" style="width:25%;height: 50px">
            <div style="margin-left: 25px;margin-top:2%;display: flex; flex-direction: column; align-items: center;">
              <span style="font-size: 18px">比赛数量</span>
              <span>{{ matchCount }}</span>
            </div>
          </div>
          <div class="card" style="display: flex;width: 200px">
            <img src="D:\work\app\code2025\vue\src\assets\imgs\instrumentRCount.png" style="width:25%;height: 50px">
            <div style="margin-left: 25px;margin-top:2%;display: flex; flex-direction: column; align-items: center;">
              <span style="font-size: 18px">仪器租赁</span>
              <span>{{ instrumentRental }}</span>
            </div>
          </div>
          <div class="card" style="display: flex;width: 200px">
            <img src="D:\work\app\code2025\vue\src\assets\imgs\sportsRCount.png" style="width:25%;height: 50px">
            <div style="margin-left: 25px;margin-top:2%;display: flex; flex-direction: column; align-items: center;">
              <span style="font-size: 18px">比赛预约</span>
              <span>{{ matchReservation }}</span>
            </div>
          </div>
        </div>
      </div>
      <!-- 折线图将渲染在此处，可根据需要调整宽度相关样式 -->
      <div class="card" style="height: 400px; width: 100%; margin-top: 10px" id="line"></div>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request.js";
import { reactive, onMounted, ref } from "vue";
// 修改导入语句，去掉空格
import { ElMessage } from 'element-plus';
import * as echarts from "echarts";

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
  noticeData: []
});
// 新增变量存储仪器数量、比赛数量、仪器租赁和比赛预约信息
const instrumentCount = ref(0);
const matchCount = ref(0);
const instrumentRental = ref(0);
const matchReservation = ref(0);

const pieRef = ref(null);
const loadPie = () => {
  request.get('/echarts/pie').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById('pie');
      let myChart = echarts.init(chartDom);
      pieOption.series[0].data = res.data;
      myChart.setOption(pieOption);
    }
  })
}

const loadBar = () => {
  request.get('/echarts/bar').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById('bar');
      let myChart = echarts.init(chartDom);
      barOption.xAxis.data = res.data.xAxis;
      barOption.series[0].data = res.data.yAxis;
      myChart.setOption(barOption);
    }
  })
}

const loadLine = () => {
  request.get('/echarts/line').then(res => {
    if (res.code === '200') {
      console.log('折线图请求数据成功:', res.data);
      let chartDom = document.getElementById('line');
      if (!chartDom) {
        console.error('未找到折线图的 DOM 元素');
        return;
      }
      try {
        let myChart = echarts.init(chartDom);
        lineOption.xAxis.data = res.data.xAxis;
        console.log('折线图 x 轴数据:', lineOption.xAxis.data);
        lineOption.series[0].data = res.data.yAxis;
        console.log('折线图 y 轴数据:', lineOption.series[0].data);
        myChart.setOption(lineOption);
      } catch (error) {
        console.error('设置折线图选项时出错:', error);
      }
    } else {
      console.error('折线图请求数据失败:', res);
      ElMessage.error('获取折线图数据失败');
    }
  }).catch(error => {
    console.error('请求折线图数据时出错:', error);
    ElMessage.error('请求折线图数据时出错');
  });
}

// 新增获取仪器数量、比赛数量、仪器租赁和比赛预约信息的方法
const getStatisticsData = () => {
  request.get('/instrument/Count').then(res => {
      instrumentCount.value = res;
  });
  request.get('/sports/Count').then(res => {
      matchCount.value = res;
  });
  request.get('/instrumentReserve/Count').then(res => {
      instrumentRental.value = res;
  });
  request.get('/sportsReserve/Count').then(res => {
      matchReservation.value = res;
  });
}

onMounted(() => {
  loadPie();
  loadBar();
  loadLine();
  getStatisticsData();
});

// 饼图
const pieOption = {
  title: {
    text: '不同分类下用户参与比赛的数量',
    subtext: '统计维度：比赛分类',
    left: 'center',
    // 新增样式设置，取消标题斜体
    fontStyle: 'normal'
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b} : {c} （{d}%）'
  },
  legend: {
    orient:'vertical',
    left: 'left',
    // 新增样式设置，取消图例斜体
    fontStyle: 'normal'
  },
  series: [
    {
      name: '数量占比',
      type: 'pie',
      radius: '50%',
      center: ['50%', '60%'],
      data: [
        { value: 1024, name: '跑步' },
        { value: 735, name: '网球' },
        { value: 580, name: '足球' },
        { value: 484, name: '篮球' },
      ]
    }
  ]
};

// 柱状图
let barOption = {
  title: {
    text: '不同仪器用户租赁的数量Top5',
    subtext: '统计维度：仪器分类',
    left: 'center',
    // 新增样式设置，取消标题斜体
    fontStyle: 'normal'
  },
  grid: {
    top: "20%",
    bottom: '20%'
  },
  legend: {
    orient:'vertical',
    left: 'left',
    // 新增样式设置，取消图例斜体
    fontStyle: 'normal'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    name: '仪器名称',
    axisLabel: {
      show: true,
      interval: 0,
      rotate: 0,
      inside: false,
      margin: 6,
      // 新增样式设置，取消坐标轴标签斜体
      fontStyle: 'normal'
    }
  },
  yAxis: {
    type: 'value',
    name: '仪器数量',
    // 新增样式设置，取消坐标轴标题斜体
    axisLabel: {
      fontStyle: 'normal'
    }
  },
  tooltip: {
    trigger: 'item'
  },
  series: [
    {
      data: [1020, 2000, 1500, 800, 700, 1210, 330],
      type: 'bar',
      itemStyle: {
        normal: {
          color: function () {
            return "#" + Math.floor(Math.random() * (256 * 256 * 256 - 1)).toString(16);
          }
        }
      }
    }
  ]
};

// 折线图
let lineOption = {
  title: {
    text: '最近一周平台发布帖子的数量',
    subtext: '统计维度：最近一周',
    left: 'center',
    // 新增样式设置，取消标题斜体
    fontStyle: 'normal'
  },
  grid: {
    top: "20%",
    bottom: '20%',
    width:'1450',
    right:'50'
  },
  legend: {
    orient:'vertical',
    left: 'left',
    // 新增样式设置，取消图例斜体
    fontStyle: 'normal'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    name: '日期',
    min: 'dataMin',
    max: 'dataMax',
    axisLabel: {
      show: true,
      interval: 0,
      rotate: 0,
      inside: false,
      margin: 6,
      // 新增样式设置，取消坐标轴标签斜体
      fontStyle: 'normal'
    }
  },
  yAxis: {
    type: 'value',
    name: '帖子数量',
    // 新增样式设置，取消坐标轴标题斜体
    axisLabel: {
      fontStyle: 'normal'
    }
  },
  tooltip: {
    trigger: 'item'
  },
  series: [
    {
      data: [1020, 2000, 1500, 800, 700, 1210, 330],
      markPoint: {
        data: [
          { type:'max', name: 'Max' },
          { type:'min', name: 'Min' }
        ]
      },
      markLine: {
        data: [{ type: 'average', name: 'Avg' }]
      },
      type: 'line',
      smooth: true,
      itemStyle: {
        normal: {
          color: function () {
            return "#" + Math.floor(Math.random() * (256 * 256 * 256 - 1)).toString(16);
          }
        }
      },
    }
  ]
};
</script>

<style scoped>
.card {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 16px;
  margin-bottom: 16px;
}
.main-content {
  flex: 1;
  height: 850px;
  width: 70%;
  overflow:hidden;
}

.right-content {
  width: 15%!important;
  display: flex;
  flex-direction: column;
  grid-gap: 10px;
}
</style>