<template>
  <div class="card" style="margin-bottom: 5px">
    <el-input clearable @clear="load" v-model="data.title"  style="width: 240px;margin-right: 10px" placeholder="请输入标题查询" />
    <el-button type="primary" @click="load">查询</el-button>
    <el-button @click="reset">重 置</el-button>
  </div>
  <div class="card" style="margin-bottom: 5px">
    <el-button @click="handleAdd" type="primary">新 增</el-button>
  </div>
  <div class="card" style="margin-bottom: 5px" >
    <el-table :data="data.tableData" style="width: 100%"    @selection-change="handleSelectionChange"
              :header-cell-style="{fontWeight:'bold',color:'#333',backgroundColor:'#eaf4ff'}" >
      <el-table-column label="序号" width="100">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column prop="title" label="公告标题"  width="200px">
        <template #default="scope">
          <el-tooltip :content="scope.row.title" placement="top">
            <span class="ellipsis">{{ scope.row.title }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="公告内容" width="800px">
        <template #default="scope">
          <el-tooltip :content="scope.row.content" placement="top">
            <span class="ellipsis">{{ scope.row.content }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="time" label="发布时间" >
        <template #default="scope">
            <span class="ellipsis">{{ scope.row.time }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
          <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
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
  <el-dialog title="系统公告" v-model="data.formVisible"  width="750" destroy-on-close >
    <el-form ref="formRef" :model="data.form"  label-width="80px" :rules="data.rules" style="padding: 20px 30px 10px 0">
      <el-form-item prop="title" label="公告标题">
        <el-input v-model="data.form.title" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="content" label="公告内容">
        <el-input v-model="data.form.content"  autocomplete="off" type="textarea" :rows="20" style=" vertical-align: top; resize: none;font-size: 16px" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="close()">取消</el-button>
        <el-button type="primary" @click="save()" >发布</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue';
import request from "@/utils/request.js";
import { ElMessage, ElMessageBox } from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
  title: null,
  pageNum: 1,
  pageSize: 5,
  tableData: [],
  form: [],
  formVisible: false,
  rules: {
    title: [
      { required: true, message: '请填写公告标题', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请填写公告内容', trigger: 'blur' }
    ],
  }
})
const load = () => {
  request.get('/notice/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title,
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list
      data.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}
const handleModify = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}
const update = () => {
  request.put('/notice/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('更新成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}
const add = () => {
  request.post('/notice/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('发布成功')
      data.formVisible = false
      load()
    }
  })
}
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}
const del = (id) => {
  console.log('传递的id值:', id); // 添加日志检查
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('/notice/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}
const reset = () => {
  data.title = null;
  load()
}
const close = () => {
  data.form = {}
  data.formVisible = false
}
</script>

<style scoped>
.ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>