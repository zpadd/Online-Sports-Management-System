<template xmlns="">
  <div>
    <!--查询-->
    <div class="card" style="margin-bottom: 5px">
      <el-input clearable @clear="load" v-model="data.adminId" style="width: 240px;margin-right: 10px" placeholder="请输入账号查询" />
      <el-input clearable @clear="load" v-model="data.adminName" style="width: 240px;margin-right: 10px" placeholder="请输入名称查询" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重 置</el-button>
    </div>
    <!--操作按钮-->
    <div class="card" style="margin-bottom: 5px">
      <el-button @click="handleAdd" type="primary">新 增</el-button>
      <el-button type="danger" @click="deleteBatch">批量删除</el-button>
      <el-button type="info" @click="exportData">批量导出</el-button>
      <el-upload
          style="display: inline-block;margin-left: 15px;"
          action="http://localhost:9999/admin/import"
          :show-file-list="false"
          :on-success="handleImportSuccess"
      ><el-button type="success">批量导入</el-button></el-upload>
    </div>
    <!--数据表格主体部分-->
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" style="width: 100%" @selection-change="handleSelectionChange"
                :header-cell-style="{ fontWeight: 'bold', color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column type="selection" width="55" />
        <el-table-column label="头像">
          <template #default="scope">
            <el-image :preview-src-list="[scope.row.adminProfile]" :preview-teleported="true"
                      v-if="scope.row.adminProfile" :src="scope.row.adminProfile"
                      style="width: 40px;height: 40px;border-radius: 50%;display: block"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="adminId" label="账号" />
        <el-table-column prop="adminName" label="用户名" />
        <el-table-column prop="adminTel" label="电话号码" />
        <el-table-column prop="adminEmail" label="邮箱" />
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.adminId)"></el-button>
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
                     :page-sizes="[5,10]"
                     @current-change="load"
                     @size-change="load"
      />
    </div>
    <!--新增/修改功能弹窗-->
    <el-dialog title="管理员信息" v-model="data.formVisible" width="750" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding: 20px 30px 10px 0">
        <el-form-item prop="adminProfile" label="头像:">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token: data.user.token }"
              list-type="picture"
              :on-success="handleFileSuccess"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="adminId" label="账号:">
          <el-input v-model="data.form.adminId" autocomplete="off" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item prop="adminName" label="名称:">
          <el-input v-model="data.form.adminName" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="adminTel" label="电话:">
          <el-input v-model="data.form.adminTel" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="adminEmail" label="邮箱:">
          <el-input v-model="data.form.adminEmail" autocomplete="off" />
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
  adminId: null,
  adminName: null,
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  formVisible: false,
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rules: {
    adminId: [
      { required: true, message: '请填写账号', trigger: 'blur' }
    ],
    adminName: [
      { required: true, message: '请填写名称', trigger: 'blur' }
    ],
    adminTel: [
      { required: true, message: '请填写电话', trigger: 'blur' }
    ],
    adminEmail: [
      { required: true, message: '请填写邮箱', trigger: 'blur' }
    ]
  },
  rows: [],
  ids: []
})
const formRef = ref()

/*加载数据*/
const load = () => {
  request.get('/admin/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      adminName: data.adminName,
      adminId: data.adminId
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

/*重置按钮*/
const reset = () => {
  data.adminName = null;
  data.adminId = null;
  load();
}
const isEditMode = ref(true);

/*新增弹窗打开*/
const handleAdd = () => {
  isEditMode.value = false;
  data.formVisible = true;
  data.form = {};
}

/*新增弹窗关闭*/
const close = () => {
  data.formVisible = false;
  data.form = {};
}

/*新增数据*/
const add = () => {
  //formRef 表单的引用
  formRef.value.validate((valid) => {
    if (valid) { //验证通过的情况下
      request.post('/admin/add', data.form).then(res => {
        if (res.code === '200') {
          data.formVisible = true
          ElMessage.success("新增成功")
          data.formVisible = false;
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

/*修改弹窗打开*/
const handleModify = (row) => {
  data.form = JSON.parse(JSON.stringify(row)); //深度拷贝
  isEditMode.value = true;
  data.formVisible = true
};

/*修改弹窗关闭*/
const close1 = () => {
  data.formVisible1 = false;
  data.form = {};
}

/*修改数据*/
const modify = () => {
  formRef.value.validate((valid) => {
    if (valid) { //验证通过的情况下
      request.put('/admin/update', data.form).then(res => {
        if (res.code === '200') {
          data.formVisible = false
          ElMessage.success("修改成功")
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

const save = () => {
  if (!isEditMode.value) add();
  else modify();
}

const del = (id) => {
  console.log('传递的id值:', id); // 添加日志检查
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('admin/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => { })
}

const handleSelectionChange = (rows) => {  //rows为实际选择的数组
  data.rows = rows;
  data.ids = data.rows.map(v => v.adminId) //map可以把对象的数组转化为纯对象的数组
}

const deleteBatch = () => {
  if (data.rows.length === 0) {
    ElMessage.warning('请选择数据')
    return
  }
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('admin/deleteBatch', { data: data.rows }).then(res => {
      if (res.code === '200') {
        ElMessage.success("批量删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => { })
}

const exportData = () => {
  let idsStr = data.ids.join(",") //把数组转换为 字符串[1,2,3] ->"1,2,3“
  let url = `http://localhost:9999/admin/export?adminId=${data.adminId === null? '': data.adminId}`
      + `&adminName=${data.adminName === null? '': data.adminName}`
      + `&ids=${idsStr}`
  window.open(url)
}

const handleImportSuccess = (res) => {
  if (res.code === '200') {
    ElMessage.success("批量导入成功")
    load()
  }
  else {
    ElMessage.error(res.msg)
  }
}

const handleFileSuccess = (res) => {
  data.form.adminProfile = res.data;
}
</script>
<style>
</style>