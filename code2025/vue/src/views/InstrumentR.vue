<template>
  <div class="app-container1">
    <!-- 查询条件区域 -->
    <div class="query-container">
      <el-input
          v-model="data.instrumentName"
          placeholder="请输入仪器名称查询"
          style="width: 300px; margin-right: 10px;font-size: 18px"
      />
      <el-select
          v-model="data.status"
          placeholder="请选择仪器申请状态"
          style="width: 250px; margin-right: 10px;"
      >
        <el-option label="待审批" value="no"></el-option>
        <el-option label="审批通过" value="yesS"></el-option>
        <el-option label="审批拒绝" value="yesN"></el-option>
      </el-select>
      <el-button type="primary" @click="queryData" style="font-size: 18px;">查询</el-button>
      <el-button @click="resetQuery" style="font-size: 18px;">重置</el-button>
    </div>
    <!-- 数据表格区域 -->
    <el-table
        :data="data.tableData"
        style="width: 100%;margin-top: 25px;margin-bottom:25px;font-size: 18px"
    >
      <el-table-column prop="userName" label="用户名称" class="el-table-column--userName">
        <template #default="scope">
          <el-tooltip :content="scope.row.userId" placement="top">
            <span class="ellipsis">{{ scope.row.userId }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="instrumentName" label="仪器名称" class="el-table-column--instrumentName">
        <template #default="scope">
          <el-tooltip :content="scope.row.instrumentName" placement="top">
            <span class="ellipsis">{{ scope.row.instrumentName }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="instrumentLocation" label="仪器位置" class="el-table-column--instrumentLocation">
        <template #default="scope">
          <el-tooltip :content="scope.row.instrumentLocation" placement="top">
            <span class="ellipsis">{{ scope.row.instrumentLocation }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="contactName" label="姓名" class="el-table-column--contactName">
        <template #default="scope">
          <el-tooltip :content="scope.row.userName" placement="top">
            <span class="ellipsis">{{ scope.row.userName }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="contactPhone" label="联系电话" class="el-table-column--contactPhone">
        <template #default="scope">
          <el-tooltip :content="data.user.userTel" placement="top">
            <span class="ellipsis">{{ data.user.userTel }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" class="el-table-column--applyTime">
        <template #default="scope">
          <el-tooltip :content="scope.row.reserveTime" placement="top">
            <span class="ellipsis">{{ scope.row.reserveTime }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="ryoN" label="申请状态" class="el-table-column--ryoN">
        <template #default="scope">
          <span v-if="scope.row.ryoN === 'no'" class="status-pending ellipsis">待审批</span>
          <span v-else-if="scope.row.ryoN === 'yesS'" class="status-approved ellipsis">审批通过</span>
          <span v-else-if="scope.row.ryoN === 'yesN'" class="status-rejected ellipsis">审批拒绝</span>
        </template>
      </el-table-column>
      <el-table-column prop="refuseReason" label="拒绝理由" class="el-table-column--refuseReason">
        <template #default="scope">
          <el-tooltip :content="scope.row.reason" placement="top">
            <span class="ellipsis">{{ scope.row.reason}}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="操作" class="el-table-column--operation">
        <template #default="scope">
          <el-button type="danger" icon="Delete" circle @click="handleDelete(scope.row.instrumentId)" :disabled="scope.row.rYoN!== 'no'"></el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页导航区域 -->
    <div class="pagination-container" style="margin-top: 10px">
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
  instrumentName: null,
  status: null,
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
// 存储仪器位置列表的数据变量
const instrumentLocationList = ref([]);

const load = () => {
  request.get('instrumentReserve/selectPage')
      .then((res) => {
        if (res.code === '200') {
        // 从响应中获取数据列表
          const list = res.data.list;
          // 过滤数据，只保留与当前登录用户 ID 相同的数据
          const filteredData = list.filter(item => data.user.userId && item.userId === data.user.userId);
          data.tableData = filteredData;
          data.originalTableData = [...filteredData];
          data.total =filteredData.length;
          console.log(res);
        } else {
          ElMessage.error(res.msg);
        }
      })
      .catch((error) => {
        console.error('获取数据失败:', error.message);
      });
};
onMounted(() => {
  load();
});
/重置按钮/
const resetQuery = () => {
  data.instrumentName = null;
  data.status = null;
  data.tableData = [...data.originalTableData];
  load();
};
const queryData = () => {
// 确保数据已加载
  if (data.originalTableData.length === 0) {
    ElMessage.warning('数据尚未加载，请等待数据加载完成后再进行查询');
    return;
  }
  if (!data.instrumentName && !data.status) {
    data.tableData = [...data.originalTableData];
    return;
  }
  const filteredData = data.originalTableData.filter((item) => {
    const nameMatch =!data.instrumentName || item.instrumentName.trim() === data.instrumentName.trim();
    const statusMatch =!data.status || item.ryoN  === data.status;
    return nameMatch && statusMatch;
  });
  data.tableData = filteredData;
  data.total = filteredData.length; // 更新总记录数
  console.log('filteredData:', filteredData);
};
const handleDelete = (id) => {
// 这里可以添加实际的删除请求逻辑
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete(`instrumentReserve/delete/${id}`).then((res) => {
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
  box-sizing: border-box;
}
.query-container {
display: flex;
align-items:center;
margin-bottom: 10px;
font-size: 15px;
}
.pagination-container {
display: flex;
justify-content: flex-start;
align-items:center;
font-size: 15px;
}
.status-pending {
color: #f5a623;
}
.status-approved {
color: #409eff;
}
.status-rejected {
color: #f56c6c;
}
.ellipsis {
white-space: nowrap;
overflow: hidden;
text-overflow: ellipsis;
}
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