<template>
  <div>
    <!-- 查询 -->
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
          v-model="data.instrumentType"
          style="width: 240px; margin-right: 10px"
          placeholder="请输入仪器类型查询"
      />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重 置</el-button>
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
        <el-table-column label="封面">
          <template #default="scope">
            <el-image
                :preview-src-list="[scope.row.instrumentPhoto]"
                :preview-teleported="true"
                v-if="scope.row.instrumentPhoto"
                :src="scope.row.instrumentPhoto"
                style="width: 40px; height: 40px; border-radius: 50%; display: block"
            />
          </template>
        </el-table-column>
        <el-table-column prop="instrumentName" label="仪器名称">
          <template #default="scope">
            <el-tooltip :content="scope.row.instrumentName" placement="top">
              <span class="ellipsis">{{ scope.row.instrumentName}}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="仪器类型">
          <template #default="scope">
            {{ getInstrumentTypeTitle(scope.row.instrumentType) }}
          </template>
        </el-table-column>
        <el-table-column label="仪器状态">
          <template #default="scope">
            <span v-if="scope.row.status === '不可租赁'">
              <span class="status-dot yellow-dot"></span> {{ scope.row.status }}
            </span>
            <span v-else-if="scope.row.status === '可租赁'">
              <span class="status-dot green-dot"></span> {{ scope.row.status }}
            </span>
            <span v-else>
              {{ scope.row.status }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="instrumentLocation" label="所藏位置" />
        <el-table-column prop="rentalFee" label="租赁费用" />
        <el-table-column prop="instrumentNum" label="总数目" />
        <el-table-column prop="instrumentNumS" label="剩余数目" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="success" icon="Check" circle @click="handleAudit(scope.row.instrumentId)"></el-button> <!-- 添加审核按钮 -->
            <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.instrumentId)"></el-button>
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
          :page-sizes="[5, 10]"
          @current-change="load"
          @size-change="load"
      />
    </div>
    <el-dialog title="仪器管理" v-model="data.formVisible" width="1000" destroy-on-close>
      <el-form
          ref="formRef"
          :model="data.form"
          label-width="120px"
          :rules="data.rules"
          style="padding: 40px 50px 30px 0; font-size: 20px;"
      >
        <el-form-item prop="instrumentPhoto" label="封面">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token: data.user.token }"
              list-type="picture"
              :on-success="handleFileSuccess"
          >
            <el-button type="primary" size="large">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="instrumentName" label="仪器名称">
          <el-input v-model="data.form.instrumentName" autocomplete="off" style="height: 30px; font-size: 20px;" />
        </el-form-item>
        <el-form-item prop="instrumentType" label="仪器类型">
          <el-select v-model="data.form.instrumentType" placeholder="请选择仪器类型" style="height: 50px; font-size: 30px;" @change="debugInstrumentType">
            <el-option v-for="option in data.instrumentTypeOptions" :key="option.id" :label="option.sportsLocation" :value="option.id" />
          </el-select>
        </el-form-item>
        <el-form-item prop="instrumentLocation" label="所藏位置">
          <el-input v-model="data.form.instrumentLocation" autocomplete="off" style="height: 30px; font-size: 20px;" />
        </el-form-item>
        <el-form-item prop="rentalFee" label="租赁费用">
          <el-input v-model="data.form.rentalFee" autocomplete="off" style="height: 30px; font-size: 20px;" />
        </el-form-item>
        <el-form-item prop="instrumentNum" label="仪器数目">
          <el-input v-model="data.form.instrumentNum" autocomplete="off" style="height: 30px; font-size: 20px;" />
        </el-form-item>
        <el-form-item prop="instrumentContent" label="仪器简介">
          <el-input v-model="data.form.instrumentContent" autocomplete="off" type="textarea" :rows="5" style="vertical-align: top; resize: none;" />
        </el-form-item>
        <el-form-item prop="instrumentDescrip" label="仪器详情">
          <div style="border: 1px solid #ccc;width:100%;">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 500px;overflow-y: hidden;"
                v-model="data.form.instrumentDescrip"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="close" size="large">取消</el-button>
          <el-button type="primary" @click="save()" size="large">发布</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onBeforeUnmount, reactive, ref, shallowRef, watchEffect } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from "@/utils/request.js";
import dayjs from 'dayjs';
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";

/* 表单数据 */
const data = reactive({
  instrumentName: null,
  instrumentType: null,
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  formVisible: false,
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: [],
  // 表单验证规则
  rules: {
    instrumentName: [
      { required: true, message: '请输入仪器名称', trigger: 'blur' }
    ],
    instrumentContent: [
      { required: true, message: '请输入仪器简介', trigger: 'blur' }
    ],
    instrumentDescrip: [
      { required: true, message: '请输入仪器详情', trigger: 'blur' }
    ],
    rentalFee: [
      { required: true, message: '请输入租赁费用', trigger: 'blur' }
    ],
    instrumentNum: [
      { required: true, message: '请输入仪器数目', trigger: 'blur' }
    ]
  },
  instrumentTypeOptions: []
});
const formRef = ref();
/*wangEditor5初始化开始*/
const editorRef = shallowRef()
const mode = 'default'
const editorConfig = { MENU_CONF: {} }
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
        console.error('插入图片时出现错误:', error);
      }
    } else {
      console.error('无法插入图片，上传结果不符合要求:', resultObj);
    }
  }
}

// 监听 editor 实例的变化，当实例存在时标记为初始化完成
watchEffect(() => {
  if (editorRef.value) {
    editorInitialized.value = true;
  }
})

// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄露
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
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

const getInstrumentTypeOptions = () => {
  request.get('/category/getDetails')
      .then(res => {
        if (Array.isArray(res)) {
          res.forEach(item => {
            if (item.id && item.id.startsWith('I')) {
              data.instrumentTypeOptions.push(item);
            }
          });
        } else {
          console.error('响应数据不是预期的数组类型');
        }
      })
      .catch(error => {
        console.log('捕获到错误:', error);
      });
};

getInstrumentTypeOptions();

/* 加载数据 */
const load = () => {
  request.get('/instrument/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      instrumentName: data.instrumentName,
      instrumentType: data.instrumentType
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list;
      data.total = res.data.total;
      // 遍历数组计算剩余数目
      data.tableData.forEach((item) => {
        item.instrumentNumS = item.instrumentNum - (item.instrumentNumI || 0);
      });
    } else {
      ElMessage.error(res.msg);
    }
  });
};
load();

/* 重置按钮 */
const reset = () => {
  data.instrumentName = null;
  data.instrumentType = null;
  load();
};

/* 新增仪器 */
const handleAdd = () => {
  data.form = {};
  data.formVisible = true;
};

/* 修改仪器 */
const handleModify = (row) => {
  data.form = { ...row };
  data.formVisible = true;
};

/* 删除仪器 */
const del = (id) => {
  ElMessageBox.confirm('确定要删除该仪器吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete(`/instrument/deleteById`, {
      params: {
        id: id
      }
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功');
        load();
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {
    // 取消删除
  });
};

/* 关闭对话框 */
const close = () => {
  data.formVisible = false;
  //如果有需要可以在这里添加对表单中其他字段的重置操作
};

/* 保存仪器信息 */
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (!data.form.instrumentName ||!data.form.instrumentType ||!data.form.instrumentDescrip ||!data.form.rentalFee) {
        ElMessage.error('请将必填信息填写完整后再进行发布！');
        return;
      }
      console.log('即将提交的表单数据:', data.form);
      if (data.form.instrumentId) {
        // 修改操作
        request.post('/instrument/updateById', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('修改成功');
            data.formVisible = false;
            load();
            // 更新剩余数目
            data.tableData.forEach((item) => {
              item.instrumentNumS = item.instrumentNum - (item.instrumentNumsI || 0);
            });
          } else {
            ElMessage.error(res.msg);
          }
        });
      } else {
        // 新增操作
        request.post('/instrument/add', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success('新增成功');
            data.formVisible = false;
            load();
            // 更新剩余数目
            data.tableData.forEach((item) => {
              item.instrumentNumS = item.instrumentNum - (item.instrumentNumsI || 0);
            });
          } else {
            ElMessage.error(res.msg);
          }
        });
      }
    } else {
      return false;
    }
  });
};

const handleFileSuccess = (res) => {
  data.form.instrumentPhoto = res.data;
};

const handleAudit = (id) => {
  ElMessageBox.confirm('是否修改状态？', '确认修改', { type: "warning" }).then(res => {
    // 这里可以添加实际的审核请求逻辑，假设接口为 instrument/audit/{id}
    request.post(`instrument/audit/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success("修改成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => { })
}

// 根据 id 获取仪器类型的显示名称
const getInstrumentTypeTitle = (id) => {
  const item = data.instrumentTypeOptions.find(item => item.id === id);
  return item? item.sportsLocation : '';
};
</script>

<style>

</style>