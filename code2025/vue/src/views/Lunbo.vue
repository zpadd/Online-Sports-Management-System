<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input clearable @clear="load" v-model="data.title" style="width: 240px;margin-right: 10px"
                placeholder="请输入标题查询" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重 置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-button @click="handleAdd" type="primary">新 增</el-button>
    </div>
  </div>
  <!--数据表格主体部分-->
  <div class="card" style="margin-bottom: 5px">
    <el-table v-if="data.tableData.length > 0" :data="data.tableData" :key="data.tableData.length" style="width: 100%"
              :header-cell-style="{ fontWeight: 'bold', color: '#333', backgroundColor: '#eaf4ff' }">
      <el-table-column label="序号" width="60">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="封面主图">
        <template #default="scope">
          <el-image :preview-src-list="[scope.row.attachments]" :preview-teleported="true"
                    v-if="scope.row.attachments" :src="scope.row.attachments"
                    style="width: 50px; height: 50px; border-radius: 5px; display: block"></el-image>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="350px">
        <template #default="scope">
          <el-tooltip :content="scope.row.title" placement="top">
            <span class="ellipsis">{{ scope.row.title}}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容">
        <template v-slot="scope">
          <el-button type="primary" @click="viewContnet(scope.row.content)">
            点击查看
          </el-button>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="发布用户" />
      <el-table-column prop="createTime" label="发布时间" />
      <el-table-column label="状态">
        <template #default="scope">
          <span v-if="scope.row.status === '待审核'">
            <span class="status-dot yellow-dot"></span> {{ scope.row.status }}
          </span>
          <span v-else-if="scope.row.status === '已审核'">
            <span class="status-dot green-dot"></span> {{ scope.row.status }}
          </span>
          <span v-else>
            {{ scope.row.status }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150"> <!-- 适当增加宽度以容纳新按钮 -->
        <template #default="scope">
          <el-button type="success" icon="Check" circle @click="handleAudit(scope.row.lunId)"></el-button> <!-- 添加审核按钮 -->
          <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
          <el-button type="danger" icon="Delete" circle @click="del(scope.row.lunId)"></el-button>
        </template>
      </el-table-column>
    </el-table>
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
  <!--新增/修改弹窗-->
  <el-dialog title="帖子信息" v-model="data.formVisible" width="60%" destroy-on-close>
    <el-form ref="formRef" :model="data.form" label-width="80px" :rules="data.rules"
             style="padding: 20px 30px 10px 0">
      <el-form-item prop="attachments" label="帖子封面">
        <el-upload
            action="http://localhost:9999/files/upload"
            :headers="{ token: data.user.token }"
            list-type="picture"
            :on-success="handleFileSuccess"
        >
          <el-button type="primary">上传封面</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item prop="title" label="帖子标题">
        <el-input v-model="data.form.title" autocomplete="off" />
      </el-form-item>
      <el-form-item prop="content" label="帖子内容">
        <div style="border: 1px solid #ccc; width:100%;">
          <Toolbar
              style="border-bottom: 1px solid #ccc"
              :editor="editorRef"
              :mode="mode"
          />
          <Editor
              style="height: 500px; overflow-y: hidden;"
              v-model="data.form.content"
              :mode="mode"
              :defaultConfig="editorConfig"
              @onCreated="handleCreated"
          />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="close">取消</el-button>
        <el-button type="primary" @click="save()">发布</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog>
    <template>
      <div class="dialog-footer">
        <el-button @click="close">取消</el-button>
        <el-button type="primary" @click="save()">保存</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog title="帖子内容" v-model="data.viewVisible" width="60%" destroy-on-close>
    <div v-html="data.content" style="padding: 0 20px"></div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, onBeforeUnmount, shallowRef, watchEffect } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/utils/request.js";
import '@wangeditor/editor/dist/css/style.css';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || "{}"),
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  title: null,
  formVisible: false,
  form: {},
  content: null,
  viewVisible: false,
  rules: {}
});

/*wangEditor5初始化开始*/
const editorRef = shallowRef();
const mode = 'default';
const editorConfig = { MENU_CONF: {} };
// 使用 ref 来管理 uploadSuccessResult 变量
const uploadSuccessResult = ref(null);
// 用于标记是否已经完成上传成功的处理
const uploadSuccessProcessed = ref(false);
// 手动存储 onSuccess 返回的 JSON 字符串
const manualResultStr = ref('');
// 用于标记 editor 是否初始化完成
const editorInitialized = ref(false);

// 图片配置
editorConfig.MENU_CONF['uploadImage'] = {
  headers: {
    token: data.user.token,
  },
  server: 'http://localhost:9999/files/wang/upload',
  fieldName: 'file',
  onSuccess: (file, res) => {
    console.log('onSuccess 回调开始');
    console.log('wangEditor 上传图片成功回调，详细响应数据:', JSON.stringify(res));
    if (res.error === 0 && res.data && res.data.length > 0) {
      const urls = res.data.map(item => item.url);
      const resultObj = {
        errno: 0,
        data: urls
      };
      const resultStr = JSON.stringify(resultObj);
      uploadSuccessResult.value = resultObj;
      manualResultStr.value = resultStr;
      console.log('uploadSuccessResult 在 onSuccess 中被赋值:', uploadSuccessResult.value);
      console.log('onSuccess 返回的 JSON 字符串:', resultStr);
      uploadSuccessProcessed.value = true;
      console.log('onSuccess 回调结束');
      return resultStr;
    } else {
      const errorResult = {
        errno: 1,
        message: '图片上传失败，请稍后重试'
      };
      const errorResultStr = JSON.stringify(errorResult);
      manualResultStr.value = errorResultStr;
      console.log('wangEditor 上传图片成功回调，但数据不符合要求，详细响应数据:', JSON.stringify(res));
      console.log('onSuccess 返回的错误 JSON 字符串:', errorResultStr);
      return errorResultStr;
    }
  },
  onFailed: (file, res) => {
    console.log('wangEditor 图片上传失败回调，详细响应数据:', JSON.stringify(res));
    ElMessage.error('wangEditor 图片上传失败，请稍后重试');
  },
  onProgress: (progress, file) => {
    if (file) {
      console.log('wangEditor 图片上传进度:', progress, '文件:', file.name);
    } else {
      console.log('wangEditor 图片上传进度:', progress, '文件信息未获取到');
    }
  },
  onTimeout: (file) => {
    if (file) {
      console.log('wangEditor 图片上传超时，文件:', file.name);
    } else {
      console.log('wangEditor 图片上传超时，文件信息未获取到');
    }
    ElMessage.error('wangEditor 图片上传超时，请稍后重试');
  },
  // 自定义插入图片事件
  customInsert: async (_, result) => {
    // 增加超时机制，最多等待 5 秒
    let timeoutId;
    const timeoutPromise = new Promise((_, reject) => {
      timeoutId = setTimeout(() => {
        reject(new Error('等待 editor 初始化超时'));
      }, 5000);
    });

    const initPromise = new Promise((resolve) => {
      const checkInterval = setInterval(() => {
        if (editorInitialized.value) {
          clearInterval(checkInterval);
          clearTimeout(timeoutId);
          resolve();
        }
      }, 100);
    });

    try {
      await Promise.race([initPromise, timeoutPromise]);
    } catch (error) {
      console.error('等待 editor 初始化时出错:', error);
      return;
    }

    const resultStr = manualResultStr.value;
    console.log('customInsert 函数开始执行，手动获取的 resultStr:', resultStr);
    let resultObj;
    try {
      resultObj = JSON.parse(resultStr);
    } catch (error) {
      console.error('解析 JSON 字符串失败:', error);
      ElMessage.error('解析图片上传结果失败，请检查上传接口返回数据');
      return;
    }

    if (!uploadSuccessProcessed.value) {
      console.log('等待上传成功处理完成...');
      return;
    }

    if (resultObj && resultObj.errno === 0 && resultObj.data && resultObj.data.length > 0) {
      const url = resultObj.data[0];
      console.log('即将插入的图片 URL:', url);

      // 检查 editor 实例是否存在
      if (!editorRef.value) {
        console.error('editor 实例未正确初始化');
        ElMessage.error('编辑器实例未正确初始化，无法插入图片');
        return;
      }

      try {
        // 尝试使用 insertNode 方法插入图片节点
        const imgNode = {
          type: 'image',
          src: url,
          alt: 'uploaded image',
          children: []
        };
        editorRef.value.insertNode(imgNode);
        console.log('图片插入成功');
      } catch (error) {
      }
    } else {
      console.error('无法插入图片，上传结果不符合要求:', resultObj);
      ElMessage.error('无法插入图片，上传结果不符合要求，请检查上传接口返回数据');
    }
  }
};

// 监听 editor 实例的变化，当实例存在时标记为初始化完成
watchEffect(() => {
  if (editorRef.value) {
    editorInitialized.value = true;
  }
});

// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄露
onBeforeUnmount(() => {
  const editor = editorRef.value;
  if (editor == null) return;
  editor.destroy();
});
// 记录editor实例，重要：
const handleCreated = (editor) => {
  try {
    editorRef.value = editor;
    console.log('editor 实例初始化成功');
  } catch (error) {
    console.error('editor 实例初始化失败:', error);
  }
};
/*wangEditor5 初始化结束*/

const load = () => {
  request.post('/lunbo/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      title: data.title
    }
  }).then(res => {
    console.log('load 方法中返回的数据:', res);
    data.tableData = res?.list;
    console.log('赋值后的 data.tableData:', data.tableData);
    data.total = res?.total;
  });
};
load();

const reset = () => {
  data.title = null;
  load();
};

const isEditMode = ref(true);
const handleAdd = () => {
  isEditMode.value = false;
  data.formVisible = true;
  data.form = {};
};

const handleFileSuccess = (res) => {
  // 根据后端实际返回的数据格式判断上传是否成功
  if (res.code === '200' && res.data) {
    data.form.attachments = res.data;
    console.log('图片上传成功，URL:', data.form.attachments);
  } else {
    console.error('图片上传失败，后端返回数据:', res);
    ElMessage.error('图片上传失败，请稍后重试');
  }
};

const add = () => {
  if (data.user.role === "admin") {
    data.form.userId = data.user.adminId;
    data.form.userName = data.user.adminName;
    data.form.role = 'admin';
  } else {
    data.form.userId = data.user.userId;
    data.form.userName = data.user.userName;
    data.form.role = 'user';
  }
  request.post('/lunbo/add', data.form).then(res => {
      ElMessage.success('新增成功!');
      load();
  });
};

const update = () => {
  request.put('/lunbo/update', data.form).then(res => {
      ElMessage.success('更新成功!');
      data.formVisible = false;
      load();
  });
};

const save = () => {
  if (data.form.lunId) {
    update();
  } else {
    add();
  }
  data.formVisible = false;
  load();
};

const close = () => {
  data.formVisible = false;
  data.form = {}; // 这里修正为 {}，而不是 ""，因为 form 应该是一个对象
  load();
  console.log(data.tableData);
};

const handleModify = (row) => {
  console.log('handleModify 方法中传入的 row:', row);
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

const del = (id) => {
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('/lunbo/deleteById/' + id).then(res => {
      console.log('删除操作返回的数据:', res);
      ElMessage.success("删除成功");
      load();
    });
  }).catch(err => { });
};

const handleAudit = (id) => {
  ElMessageBox.confirm('是否审核通过？', '审核确认', { type: "warning" }).then(res => {
    // 这里可以添加实际的审核请求逻辑，假设接口为 lunbo/audit/{id}
    request.put(`/lunbo/auditLunbo/${id}`).then(res => {
      ElMessage.success("审核成功");
      load();
    });
  }).catch(err => { });
};

const viewContnet = (content) => {
  data.viewVisible = true
  data.content = content
}

</script>

<style>
.status-dot {
  display: inline-block;
  width: 12px; /* 调整点的宽度 */
  height: 12px; /* 调整点的高度 */
  border-radius: 50%; /* 圆形 */
  margin-right: 5px;
}
.yellow-dot {
  background-color: #ffd700; /* 黄色 */
}
.green-dot {
  background-color: #409e44; /* 绿色 */
}

</style>