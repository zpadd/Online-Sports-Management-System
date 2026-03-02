<template xmlns="">
  <div>
    <!--查询-->
    <div class="card" style="margin-bottom: 5px">
      <el-input clearable @clear="load" v-model="data.userId" style="width: 240px;margin-right: 10px" placeholder="请输入账号查询" />
      <el-input clearable @clear="load" v-model="data.userName" style="width: 240px;margin-right: 10px" placeholder="请输入用户名查询" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重 置</el-button>
    </div>
    <!--操作按钮-->
    <div class="card" style="margin-bottom: 5px">
      <el-button type="danger" @click="deleteBatch">批量删除</el-button>
      <el-button type="info" @click="exportData">批量导出</el-button>
    </div>
    <!--数据表格主体部分-->
    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" style="width: 100%" @selection-change="handleSelectionChange"
                :header-cell-style="{fontWeight: 'bold', color: '#333', backgroundColor: '#eaf4ff'}"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="头像">
          <template #default="scope">
            <el-image :preview-src-list="[scope.row.userProfile]" :preview-teleported="true"
                      v-if="scope.row.userProfile" :src="scope.row.userProfile" style="width: 40px;height: 40px;border-radius: 50%;display: block"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="账号">
          <template #default="scope">
            <el-tooltip :content="scope.row.userId" placement="top">
              <span class="ellipsis">{{ scope.row.userId }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="用户名">
          <template #default="scope">
            <el-tooltip :content="scope.row.userName" placement="top">
              <span class="ellipsis">{{ scope.row.userName }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="userSex" label="性别" />
        <el-table-column prop="userAge" label="年龄" />
        <el-table-column prop="userTel" label="电话号码" />
        <el-table-column prop="userEmail" label="邮箱">
          <template #default="scope">
            <el-tooltip :content="scope.row.userEmail" placement="top">
              <span class="ellipsis">{{ scope.row.userEmail }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="scope">
            <span v-if="scope.row.userState === '在线'">
              <span class="status-dot green-dot"></span> {{ scope.row.userState }}
            </span>
            <span v-else-if="scope.row.userState === '离线'">
              <span class="status-dot red-dot"></span> {{ scope.row.userState }}
            </span>
            <span v-else>
              {{ scope.row.userState }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.userId)"></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!--数据表格下方页码-->
    <div class="card" style="margin-bottom: 5px">
      <el-pagination v-model:current-page="data.pageNum"
                     v-model:page-size="data.pageSize"
                     layout="total, sizes,prev, pager, next,jumper"
                     :total="data.total"
                     :page-sizes="[5, 10]"
                     @current-change="load"
                     @size-change="load"
      />
    </div>
    <!--修改功能弹窗-->
    <el-dialog title="普通用户信息" v-model="data.formVisible" width="750" destroy-on-close>
      <el-form ref="formRef" :model="data.form" label-width="80px" style="padding: 20px 30px 10px 0">
        <el-form-item prop="userProfile" label="头像:">
          <el-button type="danger" @click="updateProfile">违规头像,点击修改</el-button>
        </el-form-item>
        <el-form-item prop="userId" label="账号:">
          <el-input v-model="data.form.userId" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="userName" label="名称:">
          <el-input v-model="data.form.userName" autocomplete="off" :disabled="isEditMode">
            <template #suffix>
              <el-button type="danger" @click="updateName" size="small">违规昵称,点击修改</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="userSex" label="性别:">
          <el-input v-model="data.form.userSex" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="userAge" label="年龄:">
          <el-input v-model="data.form.userAge" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="userTel" label="电话:">
          <el-input v-model="data.form.userTel" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="userEmail" label="邮箱:">
          <el-input v-model="data.form.userEmail" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="userState" label="状态:">
          <el-input v-model="data.form.userState" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="close">取消</el-button>
          <el-button type="primary" @click="save()">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from "@/utils/request.js";

/*表单数据*/
const data = reactive({
  userId: null,
  userName: null,
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  formVisible: false,
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: []
});
const formRef = ref();

/*加载数据*/
const load = () => {
  request.get('/user/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userName: data.userName,
      userId: data.userId
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list;
      data.total = res.data.total;
    } else {
      ElMessage.error(res.msg);
    }
  });
};
load();

/*重置按钮*/
const reset = () => {
  data.userName = null;
  data.userId = null;
  load();
};
const isEditMode = ref(true);

// 修改弹窗打开
const handleModify = (row) => {
  data.form = JSON.parse(JSON.stringify(row)); // 深度拷贝
  isEditMode.value = true;
  data.formVisible = true;
};
// 修改弹窗关闭
const close = () => {
  data.formVisible = false;
  data.form = {};
};

const del = (id) => {
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('user/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功");
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(err => {});
};

const handleSelectionChange = (rows) => { // rows为实际选择的数组
  data.rows = rows;
  data.ids = data.rows.map(v => v.userId); // map可以把对象的数组转化为纯对象的数组
};
const deleteBatch = () => {
  if (data.rows.length === 0) {
    ElMessage.warning('请选择数据');
    return;
  }
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('user/deleteBatch', { data: data.rows }).then(res => {
      if (res.code === '200') {
        ElMessage.success("批量删除成功");
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(err => {});
};
const exportData = () => {
  let idsStr = data.ids.join(","); // 把数组转换为 字符串[1,2,3] ->"1,2,3“
  let url = `http://localhost:9999/user/export?userId=${data.userId === null? '': data.userId}`
      + `&userName=${data.userName === null? '': data.userName}`
      + `&ids=${idsStr}`;
  window.open(url);
};
let update = 0;
const updateProfile = () => {
  update = 1;
  ElMessage.success("保存后自动修改!");
};
let update1 = 0;
const updateName = () => {
  update1 = 1;
  ElMessage.success("保存后自动修改!");
};
const save = () => {
  if (update === 1 || update1 === 1) {
    if (update === 1) {
      request.post("/user/updateProfile", data.form).then(res => {
        if (res.code === '200') {
          load();
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
    if (update1 === 1) {
      request.post("/user/updateName", data.form).then(res => {
        if (res.code === '200') {
          load();
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
    ElMessage.success("修改成功！");
    load();
    update = 0;
    data.formVisible = false;
  }
};
</script>

<style>
.ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.status-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-right: 5px;
}
.green-dot {
  background-color: #18e318;
}
.red-dot {
  background-color: #ea0808;
}
</style>