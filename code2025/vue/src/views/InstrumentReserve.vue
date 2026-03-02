<template>
  <div>
    <!-- 查询区域 -->
    <div class="card" style="margin-bottom: 5px">
      <el-input
          clearable
          @clear="load"
          v-model="data.instrumentName"
          style="width: 240px; margin-right: 10px"
          placeholder="请输入仪器名称查询"
      />
      <el-input
          clearable
          @clear="load"
          v-model="data.userName"
          style="width: 240px; margin-right: 10px"
          placeholder="请输入使用者名称查询"
      />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重 置</el-button>
    </div>
    <!-- 表格区域 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table
          :data="data.tableData"
          style="width: 100%"
          @selection-change="handleSelectionChange"
          :header-cell-style="{ fontWeight: 'bold', color: '#333', backgroundColor: '#eaf4ff' }"
      >
        <el-table-column label="序号" width="100">
          <template #default="scope">
            {{ scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="instrumentName" label="仪器名称">
          <template #default="scope">
            <el-tooltip :content="scope.row.instrumentName" placement="top">
              <span class="ellipsis">{{ scope.row.instrumentName }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="使用者ID" />
        <el-table-column prop="instrumentKinds" label="仪器类型">
          <template #default="scope">
            <el-tooltip :content="scope.row.instrumentKinds" placement="top">
              <span class="ellipsis">{{ scope.row.instrumentKinds }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="存放位置" prop="instrumentLocation">
          <template #default="scope">
            <el-tooltip :content="scope.row.instrumentLocation" placement="top">
              <span class="ellipsis">{{ scope.row.instrumentLocation }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="租赁时间" prop="reserveTime"  />
        <el-table-column label="审核" prop="ryoN" >
          <template #default="scope">
            <span v-if="scope.row.ryoN === 'no'">
              <span class="status-dot yellow-dot"></span> 未审核
            </span>
            <span v-else-if="scope.row.ryoN === 'yesS'">
              <span class="status-dot green-dot"></span>审核通过
            </span>
            <span v-else-if="scope.row.ryoN === 'yesN'">
              <span class="status-dot red-dot"></span>审核拒绝
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="success" icon="Check" circle @click="handleAudit1(scope.row.id)"></el-button>
            <el-button type="error" icon="Close" circle @click="handleAudit2(scope.row.id)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
  <!--数据表格下方页码-->
  <div class="card" style="margin-bottom: 5px">
    <el-pagination v-model:current-page="data.pageNum"
                   v-model:page-size="data.pageSize"
                   layout="total,sizes,prev, pager, next,jumper"
                   :total="data.total"
                   :page-sizes="[5, 10]"
                   @current-change="load"
                   @size-change="load"
    />
  </div>
  <el-dialog title="拒绝理由" v-model="data.formVisible" width="550" destroy-on-close>
    <el-form ref="formRef" :model="data.form" style="margin: 10px;">
      <el-form-item prop="title" label="理由：" >
        <el-input v-model="data.reason" autocomplete="off" style="height: 30px; font-size: 15px;"/>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="close()" size="large">取消</el-button>
        <el-button type="primary" @click="save(currentId)" size="large">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request.js';
import axios from 'axios';

// 表单数据
const data = reactive({
  instrumentName: null,
  userName: null,
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  selectedRows: [],
  details: [],
  formVisible: false,
  reason: '',
  instrumentNum: '',
  instrumentId: '',
  countRes: ''
});

const currentId = ref(null);

const getDetails = () => {
  return new Promise((resolve, reject) => {
    request.get('/category/getDetails')
        .then(res => {
          console.log('getDetails接口返回数据:', res);
          data.details = res;
          resolve();
        })
        .catch(error => {
          console.error('获取详情数据失败', error);
          reject(error);
        });
  });
};

// 加载数据
const load = async () => {
  try {
    await getDetails();
    const res = await request.get('instrumentReserve/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        instrumentName: data.instrumentName,
        userName: data.userName
      }
    });
    console.log('instrumentReserve/selectPage接口返回数据:', res);
    if (res.code === '200') {
      data.tableData = res.data.list;
      data.total = res.data.total;

      // 打印原始的 tableData 和 details 数据
      console.log('原始的 data.tableData:', data.tableData);
      console.log('原始的 data.details:', data.details);

      // 映射代码
      if (Array.isArray(data.tableData) && Array.isArray(data.details)) {
        data.tableData.forEach((row) => {
          if (row && typeof row.instrumentKinds!== 'undefined') {
            const instrumentTypeDetail = data.details.find((d) => d && d.id === row.instrumentKinds);
            if (instrumentTypeDetail) {
              // 假设详情数据中有 instrumentTypeName 字段表示仪器类型名称
              if (typeof instrumentTypeDetail.sportsLocation!== 'undefined') {
                row.instrumentKinds = instrumentTypeDetail.sportsLocation;
              } else {
                console.log(`未找到 instrumentTypeName 字段，id: ${instrumentTypeDetail.id}`);
                // 设置默认值
                row.instrumentKinds = '未知';
              }
            } else {
              console.log(`未找到匹配的仪器类型详情，instrumentKinds: ${row.instrumentKinds}`);
              // 设置默认值
              row.instrumentKinds = '未知';
            }
          }
        });
      }
    } else {
      ElMessage.error(res.msg);
    }
  } catch (error) {
    console.error('加载数据时出错:', error);
  }
};

load();

const close = () => {
  data.formVisible = false;
  data.reason = '';
};

// 重置按钮
const reset = () => {
  data.instrumentName = null;
  data.userName = null;
  load();
};

// 处理行选择变化
const handleSelectionChange = (selection) => {
  data.selectedRows = selection;
};

// 删除数据
const del = (id) => {
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('instrumentReserve/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功");
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(err => { });
};

//获取仪器id,根据仪器id去查最大可租赁仪器数量
const getInstrumentId = async (id) => {
  request.get('instrumentReserve/selectById/' + id).then(res => {
    console.log(res.data)
    data.instrumentId = res.data.instrumentId;
    if (data.instrumentId!= null) {
      request.get('instrument/selectById/' + data.instrumentId).then(res => {
        data.instrumentNum = res.instrumentNum;
        request.get('/instrumentReserve/countById/' + data.instrumentId).then(res => {
          data.countRes = res.data;
          if (data.countRes >= data.instrumentNum) {
            console.log("仪器id:" + data.instrumentId);
            console.log("可租赁数量:" + data.instrumentNum);
            console.log("已租赁数量:" + data.countRes);
            ElMessage.warning("租赁数量已满!");
          } else {
            console.log("仪器id:" + data.instrumentId);
            console.log("可租赁数量:" + data.instrumentNum);
            console.log("已租赁数量:" + data.countRes);
            request.post(`/instrumentReserve/audit1/${id}`).then(res=>{
              console.log(res)
              ElMessage.success("审核通过");
            })
            load();
          }
        });
      });
    }
  });
};

const handleAudit1 = (id) => {
  getInstrumentId(id);
  load();
};

const handleAudit2 = (id) => {
  data.formVisible = true;
  currentId.value = id;
};

const save = (id) => {
  // 假设 rejectReason 是存储拒绝理由的响应式变量
  const reason = data.reason;
  if (!reason) {
    // 如果理由为空，可以选择提示用户输入，或者直接进行后续操作
    // 这里简单处理，直接进行后续操作
  }
  // 发送插入理由的请求
  request.post(`instrumentReserve/updateById`, { reason, id: id })
      .then(res => {
        if (res.code === '200') {
          // 插入成功后弹出确认审核结果的弹窗
          ElMessageBox.confirm('是否确认审核结果？', '审核确认', { type: "warning" })
              .then(() => {
                // 这里可以添加实际的审核请求逻辑，假设接口为 instrumentReserve/audit/{id}
                request.post(`instrumentReserve/audit2/${id}`)
                    .then(res => {
                      if (res.code === '200') {
                        ElMessage.success("审核拒绝成功");
                        load();
                      } else {
                        ElMessage.error(res.msg);
                      }
                    })
                    .catch(err => {
                      console.error('审核请求失败:', err);
                    });
              })
              .catch(err => {
                console.error('确认弹窗被取消或发生错误:', err);
              });
        } else {
          ElMessage.error(res.msg);
        }
      })
      .catch(err => {
        console.error('插入理由请求失败:', err);
      });
  data.formVisible = false;
};
</script>

<style scoped>
.card {
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #fff;
}

.status-dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 5px;
  border: 1px solid #000; /* 调试样式，排查样式问题导致的不显示 */
}

.yellow-dot {
  background-color: #ffc107;
}

.green-dot {
  background-color: #28a745;
}

.red-dot {
  background-color: #dc3545;
}
::v-deep .el-form-item__label {
  font-size: 16px;
}
</style>