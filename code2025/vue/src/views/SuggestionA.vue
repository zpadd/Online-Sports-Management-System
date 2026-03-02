<template>
  <div class="card">
    <el-select
        v-model="data.replyStatus"
        placeholder="请选择回复状态"
        style="width: 200px; margin-right: 10px;"
    >
      <el-option label="未回复" value="no"></el-option>
      <el-option label="已回复" value="yes"></el-option>
    </el-select>
    <el-button type="primary" @click="queryData" style="font-size: 15px;">查询</el-button>
    <el-button @click="resetQuery" style="font-size: 15px;">重置</el-button>
  </div>
  <!-- 管理员反馈数据表格区域 -->
  <el-table
      :data="data.tableData"
      style="width: 100%; margin-top: 10px"
  >
    <el-table-column prop="problem" label="反馈问题" class="el-table-column--feedbackQuestion">
      <template #default="scope">
        <el-tooltip :content="scope.row.problem" placement="top">
          <span class="ellipsis">{{ scope.row.problem }}</span>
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
        <!-- 新增立即回复按钮 -->
        <el-button type="primary" icon="Message" @click="openReplyDialog(scope.row)" style="height: 38px">立即回复</el-button>

        <el-button type="danger" icon="Delete" circle @click="handleDelete(scope.row.suggestionId)" :disabled="scope.row.replyStatus === 'no'" ></el-button>
      </template>
    </el-table-column>
  </el-table>
  <!-- 管理员反馈分页导航区域 -->
  <div class="card" style="margin-top: 10px">
    <el-pagination
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="data.total"
        :page-sizes="[10, 20, 30]"
        @current-change="handlePageChange"
        @size-change="handlePageSizeChange"
    />
  </div>

  <!-- 新增回复弹窗 -->
  <el-dialog
      title="反馈信息"
      v-model="data.replyDialogVisible"
      width="700px"
      @close="closeReplyDialog"
  >
    <el-form ref="formRef" :model="data.form" :rules="data.form.rules" style="margin: 20px">
      <el-form-item label="回复内容" prop="replyContent">
        <el-input type="textarea" v-model="data.form.replyContent" :maxlength="500" required :rows="6" style="font-size: 17px;"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeReplyDialog" style="font-size: 17px">取消</el-button>
      <el-button type="primary" @click="() => saveReply(data.currentRow)" style="font-size: 17px">保存</el-button>
    </template>
  </el-dialog>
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
  replyDialogVisible: false,
  originalTableData: [],
  form: {
    replyContent: '',
    rules: {
      replyContent: [
        { required: true, message: '请填写回复内容', trigger: 'blur' },
      ],
    },
  },
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: [],
  isFirstEnter: true, // 新增标志，用于判断是否首次进入
  currentRow: null // 新增，用于保存当前要回复的行数据
});

const formRef = ref(null);

const load = () => {
  request.get('/suggestion/selectPage').then((res) => {
    console.log(res)
    data.tableData = res.data.list;
    data.originalTableData = [...res.data.list];
    data.total = res.data.list.length;
  }).catch((error) => {
    console.error('获取管理员反馈数据失败:', error.message);
  });
};

onMounted(() => {
  load();
});

/*重置按钮 - 管理员反馈*/
const resetQuery = () => {
  data.problem = null;
  data.replyStatus = null;
  data.tableData = [...data.originalTableData];
  load();
};

/*查询按钮 - 管理员反馈*/
const queryData = () => {
  // 确保数据已加载
  if (data.originalTableData.length === 0) {
    ElMessage.warning('管理员反馈数据尚未加载，请等待数据加载完成后再进行查询');
    return;
  }

  if (!data.problem &&!data.replyStatus) {
    data.tableData = [...data.originalTableData];
    return;
  }

  const filteredData = data.originalTableData.filter((item) => {
    return  !data.replyStatus || item.replyStatus === data.replyStatus;
  });

  data.tableData = filteredData;
  data.total = filteredData.length; // 更新总记录数
  console.log('filteredData:', filteredData);
};

/*删除按钮 - 管理员反馈*/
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

/*分页 - 管理员反馈*/
const handlePageChange = (page) => {
  data.pageNum = page;
  load();
};

const handlePageSizeChange = (size) => {
  data.pageSize = size;
  load();
};

// 新增：打开回复弹窗方法
const openReplyDialog = (row) => {
  console.log('openReplyDialog 方法被调用');
  data.replyDialogVisible = true;
  data.form = {
    replyContent: row.replyContent,
    rules: {
      replyContent: [
        { required: true, message: '请填写回复内容', trigger: 'blur' },
      ],
    },
  };
  data.isFirstEnter = false; // 打开弹窗时，不再是首次进入
  data.currentRow = row; // 保存当前行数据
};

// 新增：关闭回复弹窗方法
const closeReplyDialog = () => {
  data.replyDialogVisible = false;
  data.form = {};
  data.isFirstEnter = true; // 关闭弹窗后，下次打开又算首次进入
  data.currentRow = null; // 清空当前行数据
};

// 新增：保存回复方法
const saveReply = (row) => {
  formRef.value.validate((valid) => {
    console.log('表单验证结果:', valid);
    if (valid) {
      if (row) {
        const requestData = {
          suggestionId: row.suggestionId,
          replyName: data.user.adminName,
          replyId:data.user.adminId,
          replyContent: data.form.replyContent
        };
        console.log(requestData);
        console.log('发送的请求参数:', requestData);
        request.post('/suggestion/saveReply', requestData)
            .then((res) => {
              if (res.code === '200') {
                ElMessage.success('回复保存成功');
                closeReplyDialog();
                load(); // 重新加载数据
              } else {
                ElMessage.error(res.msg);
              }
            })
            .catch((error) => {
              console.error('保存回复失败:', error.message);
            });
      } else {
        console.error('未找到目标记录');
      }
    } else {
      if (!data.isFirstEnter) {
        // 手动触发所有字段的验证，确保所有错误提示都显示出来
        Object.keys(data.form.rules).forEach(ruleKey => {
          formRef.value.validateField(ruleKey);
        });
      }
    }
  });
};
</script>

<style scoped>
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
::v-deep .el-form-item__label {
  font-size: 16px;
}
</style>