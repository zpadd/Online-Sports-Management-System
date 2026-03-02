<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-select v-model="data.selectedOption" placeholder="请选择管理类型" @change="handleOptionChange">
        <el-option label="比赛种类管理" value="比赛种类管理"></el-option>
        <el-option label="比赛场地管理" value="比赛场地管理"></el-option>
        <el-option label="仪器种类管理" value="仪器种类管理"></el-option>
      </el-select>
    </div>
    <!-- 操作按钮 -->
    <div class="card" style="margin-bottom: 5px">
      <el-button @click="handleAdd" type="primary">新 增</el-button>
    </div>
    <!-- 数据表格主体部分 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table
          :data="data.tableData"
          style="width: 100%"
          :header-cell-style="{ fontWeight: 'bold', color: '#333', backgroundColor: '#eaf4ff' }"
      >
        <el-table-column label="序号" width="70">
          <template #default="scope">
            {{ scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="名称"/>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!-- 数据表格下方页码 -->
    <div class="card" style="margin-bottom: 5px">
      <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total"
          :page-sizes="[15]"
          @current-change="load"
          @size-change="load"
      />
    </div>
  </div>
  <el-dialog title="种类管理" v-model="data.formVisible" width="550" destroy-on-close>
    <el-form ref="formRef" :model="data.form" style="margin: 10px;">
      <el-form-item prop="title" label="名称：">
        <el-input v-model="data.form.title" autocomplete="off" style="height: 30px; font-size: 15px;" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="close" size="large">取消</el-button>
        <el-button type="primary" @click="save()" size="large">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request.js';

/* 表单数据 */
const data = reactive({
  pageNum: 1,
  pageSize: 15,
  total: 0,
  tableData: [],
  formVisible: false,
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: [],
  selectedOption: '比赛种类管理',
  idPrefixMap: {
    '比赛种类管理': 'C',
    '比赛场地管理': 'L',
    '仪器种类管理': 'I'
  },
  idPrefix: 'C'
});

const formRef = ref();

/* 选择框值变化时的处理函数 */
const handleOptionChange = () => {
  data.idPrefix = data.idPrefixMap[data.selectedOption];
  console.log('切换管理类型，新的prefix:', data.idPrefix);
  load();
};

/* 加载数据 */
const load = () => {
  console.log('开始加载数据，当前参数：', {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    prefix: data.idPrefix
  });
  request.get('/category/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      prefix: data.idPrefix
    }
  })
      .then(res => {
        console.log('响应数据:', res);
        if (res.code === '200') {
          data.tableData = res.data.list.filter(item => {
            const hasId = item.id;
            const containsPrefix = item.id && item.id.includes(data.idPrefix);
            console.log('数据项id:', item.id, '是否存在id:', hasId, '是否包含当前prefix:', containsPrefix);
            return hasId && containsPrefix;
          });
          data.total = data.tableData.length;
          console.log('数据加载成功，当前数据:', data.tableData);
        } else {
          ElMessage.error(res.msg);
        }
      })
      .catch(error => {
        console.error('数据加载错误:', error);
        if (error.response) {
          console.error('响应状态码:', error.response.status);
          console.error('响应数据:', error.response.data);
        } else if (error.request) {
          console.error('请求未收到响应，可能是网络问题');
        } else {
          console.error('发生错误:', error.message);
        }
        ElMessage.error('数据加载失败，请检查网络或联系管理员');
      });
};

load();

/* 新增比赛 */
const handleAdd = () => {
  data.form = {};
  data.formVisible = true;
};

/* 修改比赛 */
const handleModify = (row) => {
  data.form = {...row};
  data.formVisible = true;
};

/* 删除比赛 */
const del = (id) => {
  ElMessageBox.confirm('确定要删除该改种类吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
      .then(() => {
        request.delete(`/category/deleteById`, {
          params: {
            id: id
          }
        })
            .then(res => {
              if (res.code === '200') {
                ElMessage.success('删除成功');
                load();
              } else {
                ElMessage.error(res.msg);
              }
            })
            .catch(error => {
              if (error.response) {
              } else if (error.request) {
              } else {
              }
              ElMessage.error('删除数据失败，请检查网络或联系管理员');
            });
      })
      .catch(() => {
        // 取消删除
      });
};

const close = () => {
  data.formVisible = false;
  data.form = {};
};

/* 保存仪器信息 */
const save = () => {
  if (formRef.value) {
    formRef.value.validate((valid) => {
      if (valid) {
        if (!data.form.title) {
          ElMessage.error('请将必填信息填写完整后再进行发布！');
          return;
        }
        if (data.form.id) {
          // 修改操作，确保id格式正确
          if (!data.form.id.startsWith(data.idPrefix)) {
            data.form.id = data.idPrefix + data.form.id.slice(1);
          }
          request.post('/category/updateById', data.form)
              .then(res => {
                if (res.code === '200') {
                  ElMessage.success('修改成功');
                  data.formVisible = false;
                  load();
                } else {
                  ElMessage.error(res.msg);
                  console.log(res.data);
                }
              })
              .catch(error => {
                console.error('修改数据错误:', error);
                if (error.response) {
                  console.error('响应状态码:', error.response.status);
                  console.error('响应数据:', error.response.data);
                } else if (error.request) {
                  console.error('请求未收到响应，可能是网络问题');
                } else {
                  console.error('发生错误:', error.message);
                }
                ElMessage.error('修改数据失败，请检查网络或联系管理员');
              });
        } else {
          // 新增操作，生成带前缀的id
          const lastIndex = data.tableData.length;
          const newSerial = lastIndex + 1;
          const newId = data.idPrefix + newSerial;
          data.form.id = newId;
          request.post('/category/add', data.form)
              .then(res => {
                if (res.code === '200') {
                  ElMessage.success('新增成功');
                  data.formVisible = false;
                  load();
                  console.log(res.data);
                } else {
                  ElMessage.error(res.msg);
                }
              })
              .catch(error => {
                console.error('新增数据错误:', error);
                if (error.response) {
                  console.error('响应状态码:', error.response.status);
                  console.error('响应数据:', error.response.data);
                } else if (error.request) {
                  console.error('请求未收到响应，可能是网络问题');
                } else {
                  console.error('发生错误:', error.message);
                }
                ElMessage.error('新增数据失败，请检查网络或联系管理员');
              });
        }
      } else {
        return false;
      }
    });
  } else {
    console.error('formRef is not properly bound');
  }
};
</script>

<style>
::v-deep .el-form-item__label {
  font-size: 16px;
}
</style>