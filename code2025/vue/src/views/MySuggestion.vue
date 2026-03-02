<template>
  <div class="app-container1">
    <!-- 查询条件区域 -->
    <div style="font-size: 20px;margin-bottom: 25px">我的反馈</div>
    <div class="query-container">
      <el-input
          v-model="data.problem"
          placeholder="请输入反馈问题查询"
          style="width: 300px; margin-right: 10px;font-size: 18px;"
      />
      <el-select
          v-model="data.replyStatus"
          placeholder="请选择回复状态"
          style="width: 200px; margin-right: 10px;"
      >
        <el-option label="未回复" value="no"></el-option>
        <el-option label="已回复" value="yes"></el-option>
      </el-select>
      <el-button type="primary" @click="queryData"  style="font-size: 18px;">查询</el-button>
      <el-button @click="resetQuery" style="font-size: 18px;">重置</el-button>
    </div>
    <!-- 数据表格区域 -->
    <el-table
        :data="data.tableData"
        style="width: 100%; margin-top: 25px;margin-bottom:25px;font-size: 16px"
    >
      <el-table-column prop="problem" label="反馈问题" class="el-table-column--feedbackQuestion">
        <template #default="scope">
          <el-tooltip :content="scope.row.problem" placement="top">
            <span class="ellipsis">{{ scope.row.problem}}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="suggestion" label="反馈想法" class="el-table-column--feedbackIdea">
        <template #default="scope">
          <el-tooltip :content="scope.row.suggestion" placement="top">
            <span class="ellipsis">{{ scope.row.suggestion }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="sendTime" label="提交时间" class="el-table-column--submitTime">
        <template #default="scope">
          <el-tooltip :content="scope.row.sendTime" placement="top">
            <span class="ellipsis">{{ scope.row.sendTime }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="replyName" label="回复人" class="el-table-column--replyPerson">
        <template #default="scope">
          <el-tooltip :content="scope.row.replyName" placement="top">
            <span class="ellipsis">{{ scope.row.replyName }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="replyContent" label="回复内容" class="el-table-column--replyContent">
        <template #default="scope">
          <el-tooltip :content="scope.row.replyContent" placement="top">
            <span class="ellipsis">{{ scope.row.replyContent }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="replyTime" label="回复时间" class="el-table-column--replyTime">
        <template #default="scope">
          <el-tooltip :content="scope.row.replyTime" placement="top">
            <span class="ellipsis">{{ scope.row.replyTime }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="replyStatus" label="回复状态" class="el-table-column--replyStatus">
        <template #default="scope">
          <span v-if="scope.row.replyStatus === 'no'" class="status-unreplied ellipsis">未回复</span>
          <span v-else-if="scope.row.replyStatus === 'yes'" class="status-replied ellipsis">已回复</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" class="el-table-column--operation">
        <template #default="scope">
          <el-button type="danger" icon="Delete" circle @click="handleDelete(scope.row.suggestionId)" :disabled="scope.row.replyStatus === 'no'"></el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页导航区域 -->
    <div class="pagination-container" style="margin-top: 10px;">
      <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total"
          :page-sizes="[10, 20, 30]"
          @current-change="handlePageChange"
          @size-change="handlePageSizeChange"
          style="font-size: 18px;"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from "@/utils/request.js";

const data = reactive({
  problem: null,
  replyStatus: null,
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  originalTableData: [],
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: []
});

const load = () => {
  request.get('/suggestion/selectById/'+data.user.userId).then((res) => {
    console.log(res)
    data.tableData = res.data;
    data.originalTableData = [...res.data];
    data.total = res.data.length;
  })
};

onMounted(() => {
  load();
});

/*重置按钮*/
const resetQuery = () => {
  data.problem = null;
  data.replyStatus = null;
  data.tableData = [...data.originalTableData];
  load();
};

const queryData = () => {
  // 确保数据已加载
  if (data.originalTableData.length === 0) {
    ElMessage.warning('数据尚未加载，请等待数据加载完成后再进行查询');
    return;
  }

  if (!data.problem &&!data.replyStatus) {
    data.tableData = [...data.originalTableData];
    return;
  }

  const filteredData = data.originalTableData.filter((item) => {
    const questionMatch =!data.problem || item.problem.includes(data.problem);
    const statusMatch =!data.replyStatus || item.replyStatus === data.replyStatus;
    return questionMatch && statusMatch;
  });

  data.tableData = filteredData;
  data.total = filteredData.length; // 更新总记录数
  console.log('filteredData:', filteredData);
};

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete(`suggestion/deleteById/${id}`).then((res) => {
      if (res.code === '200') {
        ElMessage.success('删除成功');
        load(); // 重新加载数据
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(err => { });
};

const handlePageChange = (page) => {
  data.pageNum = page;
  load();
};

const handlePageSizeChange = (size) => {
  data.pageSize = size;
  load();
};
</script>

<style scoped>
.app-container1 {
  width: 65%;
  margin-top: 45px;
  margin-left: 20%;
  border-radius: 6px;
  box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);
  padding: 20px;
  font-size: 15px;
  box-sizing: border-box; /* 确保内边距不影响容器宽度 */
}
.query-container {
  display: flex; /* 使用 flex 布局，方便元素排列 */
  align-items: center;
  margin-bottom: 10px;
  font-size: 15px;
}
.pagination-container {
  display: flex;
  justify-content: flex-start; /* 分页组件居左显示 */
  align-items: center;
  font-size: 15px;
}
.status-unreplied {
  color: #f5a623; /* 黄色 */
}
.status-replied {
  color: #409e44; /* 绿色 */
}
.ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
/* 修改 el-select 样式 */
::v-deep .el-select__input {
  font-size: 18px;
}
::v-deep .el-select__placeholder {
  font-size: 18px;
}
::v-deep .el-select__dropdown .el-select-dropdown__item {
  font-size: 18px;
}
</style>