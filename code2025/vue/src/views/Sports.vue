<template>
  <div>
    <!-- 查询 -->
    <div class="card" style="margin-bottom: 5px">
      <el-input
          clearable
          @clear="load"
          v-model="data.sportsName"
          style="width: 240px; margin-right: 10px"
          placeholder="请输入比赛名称查询"
      />
      <el-input
          clearable
          @clear="load"
          v-model="data.sportsKinds"
          style="width: 240px; margin-right: 10px"
          placeholder="请输入比赛类型查询"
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
                :preview-src-list="[scope.row.sportsPhoto]"
                :preview-teleported="true"
                v-if="scope.row.sportsPhoto"
                :src="scope.row.sportsPhoto"
                style="width: 40px; height: 40px; border-radius: 50%; display: block"
            />
          </template>
        </el-table-column>
        <el-table-column prop="sportsName" label="比赛名称">
          <template #default="scope">
            <el-tooltip :content="scope.row.sportsName" placement="top">
              <span class="ellipsis">{{ scope.row.sportsName }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="比赛类型">
          <template #default="scope">
              <span class="ellipsis">{{ getSportsKindsTitle(scope.row.sportsKinds) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="比赛场地">
          <template #default="scope">
            <el-tooltip :content="getSportsLocationTitle(scope.row.sportsLocation)" placement="top">
              <span class="ellipsis">{{ getSportsLocationTitle(scope.row.sportsLocation) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="sportsPeonum" label="可报人数">
          <template #default="scope">
              <span class="ellipsis">{{ scope.row.sportsPeonum }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sportsPeonumI" label="已报人数">
          <template #default="scope">
            <span class="ellipsis">{{ scope.row.sportsPeonumI }}</span>
          </template>
        </el-table-column>
        <el-table-column label="比赛时间">
          <template #default="scope">
              <div class="ellipsis">
                <span v-if="scope.row.sportsTime">
                  <!-- 如果是单个时间 -->
                  <span v-if="!scope.row.sportsTime.includes(' - ')">
                    {{ scope.row.sportsTime }}
                  </span>
                  <!-- 如果是时间范围 -->
                  <span v-else>
                    <span>{{ scope.row.sportsTime.split(' - ')[0] }}</span>
                    <br />
                    <span>{{ scope.row.sportsTime.split(' - ')[1] }}</span>
                  </span>
                </span>
              </div>
          </template>
        </el-table-column>
        <el-table-column prop="refereeName" label="裁判">
          <template #default="scope">
              <span class="ellipsis">{{ scope.row.refereeName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" icon="Edit" circle @click="handleModify(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.sportsId)"></el-button>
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
  </div>
  <el-dialog title="比赛管理" v-model="data.formVisible" width="1000" destroy-on-close>
    <el-form
        ref="formRef"
        :model="data.form"
        label-width="120px"
        :rules="data.rules"
        style="padding: 40px 50px 30px 0; font-size: 20px;"
    >
      <el-form-item prop="sportsPhoto" label="封面">
        <el-upload
            action="http://localhost:9999/files/upload"
            :headers="{ token: data.user.token }"
            list-type="picture"
            :on-success="handleFileSuccess"
        >
          <el-button type="primary" size="large">上传封面</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item prop="sportsName" label="比赛名称">
        <el-input v-model="data.form.sportsName" autocomplete="off" style="height: 30px; font-size: 20px;" />
      </el-form-item>
      <el-form-item prop="sportsKinds" label="比赛类型">
        <el-select v-model="data.form.sportsKinds" placeholder="请选择比赛类型" style="height: 50px; font-size: 30px;">
          <el-option
              v-for="option in data.sportsKindsList"
              :key="option.id"
              :label="option.sportsLocation"
              :value="option.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item prop="sportsLocation" label="比赛场地">
        <el-select v-model="data.form.sportsLocation" placeholder="请选择比赛场地" style="height: 50px; font-size: 30px;">
          <el-option
              v-for="option in data.sportsLocationList"
              :key="option.id"
              :label="option.sportsLocation"
              :value="option.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item prop="sportsTime" label="比赛时间">
        <div class="block">
          <el-date-picker
              v-model="value2"
              type="datetimerange"
              start-placeholder="Start date"
              end-placeholder="End date"
              format="YYYY-MM-DD HH:mm:ss"
              date-format="YYYY/MM/DD ddd"
              time-format="A hh:mm:ss"
          />
        </div>
      </el-form-item>
      <el-form-item prop="refereeName" label="比赛裁判">
        <el-input v-model="data.form.refereeName" autocomplete="off" style="height: 30px; font-size: 20px;" />
      </el-form-item>
      <el-form-item prop="sportsPeonum" label="比赛可报人数">
        <el-input v-model="data.form.sportsPeonum" autocomplete="off" style="height: 30px; font-size: 20px;" />
      </el-form-item>
      <el-form-item prop="sportsLimit" label="比赛简介">
        <el-input v-model="data.form.sportsContent" autocomplete="off" type="textarea" :rows="5" style="vertical-align: top; resize: none;font-size: 16px" />
      </el-form-item>
      <el-form-item prop="sportsLimit" label="赛事详情">
        <div style="border: 1px solid #ccc;width:100%;">
          <Toolbar
              style="border-bottom: 1px solid #ccc"
              :editor="editorRef"
              :mode="mode"
          />
          <Editor
              style="height: 500px;overflow-y: hidden;"
              v-model="data.form.sportsLimit"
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
</template>

<script setup>
import { onBeforeUnmount, reactive, ref, shallowRef, watchEffect } from 'vue';
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request.js';
import dayjs from 'dayjs';
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";

/* 表单数据 */
const data = reactive({
  sportsName: null,
  sportsKinds: null,
  pageNum: 1,
  pageSize: 5,
  total: 0,
  tableData: [],
  formVisible: false,
  form: {},
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  rows: [],
  ids: [],
  // 表单验证规则，确保字段名与表单字段名一致
  rules: {
    sportsName: [
      { required: true, message: '请输入比赛名称', trigger: 'blur' }
    ],
    refereeName: [
      { required: true, message: '请输入裁判名称', trigger: 'blur' }
    ],
    sportsPeonum: [
      { required: true, message: '请输入可报人数', trigger: 'blur' }
    ]
  },
  sportsKindsList: [], // 用于存储从后端获取的比赛类型列表
  sportsLocationList: [] // 用于存储从后端获取的比赛场地列表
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
const getDetails = () => {
  request.get('/category/getDetails')
      .then(res => {
        console.log('完整的响应数据:', res);
        if (Array.isArray(res)) {
          res.forEach(item => {
            const id = item.id;
            if (id && id.startsWith('C')) {
              data.sportsKindsList.push(item);
            } else if (id && id.startsWith('L')) {
              data.sportsLocationList.push(item);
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

getDetails();

/* 加载数据 */
const load = () => {
  request.get('/sports/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      sportsName: data.sportsName,
      sportsKinds: data.sportsKinds
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list;
      console.log(data.tableData)
      data.total = res.data.total;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

load();

/* 重置按钮 */
const reset = () => {
  data.sportsName = null;
  data.sportsKinds = null;
  load();
};

/* 新增比赛 */
const handleAdd = () => {
  data.form = {};
  data.form.sportsTime = '';
  value2.value = []; // 新增比赛时清空 value2
  data.formVisible = true;
};

/* 修改比赛 */
const handleModify = (row) => {
  data.form = { ...row };
  if (row.sportsTime) {
    const [startTime, endTime] = row.sportsTime.split(' - ');
    value2.value = [dayjs(startTime), dayjs(endTime)]; // 正确设置 value2
  } else {
    value2.value = [];
  }
  data.formVisible = true;
};

/* 删除比赛 */
const del = (id) => {
  ElMessageBox.confirm('确定要删除该比赛吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete(`/sports/deleteById`, {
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

const value2 = ref([]);

/* 关闭对话框 */
const close = () => {
  data.formVisible = false;
  value2.value = [];
  data.form.sportsTime = '';
};

/* 保存比赛信息 */
const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const startDate = dayjs(value2.value[0]).format('YYYY-MM-DD HH:mm:ss');
      const endDate = dayjs(value2.value[1]).format('YYYY-MM-DD HH:mm:ss');
      data.form.sportsTime = `${startDate} - ${endDate}`;

      if (!data.form.sportsTime ||!data.form.sportsLocation ||!data.form.sportsKinds) {
        ElMessage.error('请选择完全后再进行发布！');
      } else {
        if (data.form.sportsId) {
          // 修改操作
          request.post('/sports/updateById', data.form).then(res => {
            if (res.code === '200') {
              ElMessage.success('修改成功');
              value2.value = []; // 保存成功后清空 value2
              data.form.sportsTime = '';
              data.formVisible = false;
              load();
            } else {
              ElMessage.error(res.msg);
            }
          });
        } else {
          // 新增操作
          request.post('/sports/add', data.form).then(res => {
            if (res.code === '200') {
              ElMessage.success('新增成功');
              value2.value = []; // 保存成功后清空 value2
              data.form.sportsTime = '';
              data.formVisible = false;
              load();
            } else {
              ElMessage.error(res.msg);
            }
          });
        }
      }
    } else {
      return false;
    }
  });
};

const handleFileSuccess = (res) => {
  data.form.sportsPhoto = res.data;
};

// 根据 id 获取比赛类型的显示名称
const getSportsKindsTitle = (id) => {
  const item = data.sportsKindsList.find(item => item.id === id);
  return item? item.sportsLocation : '';
};

// 根据 id 获取比赛场地的显示名称
const getSportsLocationTitle = (id) => {
  const item = data.sportsLocationList.find(item => item.id === id);
  return item? item.sportsLocation : '';
};

// 获取完整的比赛时间
const getFullSportsTime = (time) => {
  if (!time) return '';
  if (!time.includes(' - ')) {
    return time;
  }
  const [startTime, endTime] = time.split(' - ');
  return `${startTime} - ${endTime}`;
};
</script>

<style scoped>
.demo-datetime-picker {
  display: flex;
  width: 100%;
  padding: 0;
  flex-wrap: wrap;
  justify-content: space-around;
  align-items: stretch;
}

.demo-datetime-picker .block {
  padding: 30px 0;
  text-align: center;
}

.line {
  width: 1px;
  background-color: var(--el-border-color);
}

.popperClass.el-date-picker {
  width: 220px;
  height: 200px;
}

.popperClass.el-date-picker__header-label {
  font-size: 14px;
}

.popperClass.el-picker-panel__content {
  width: 220px;
  height: 200px;
  margin-left: 0;
}

.popperClass.el-year-tabel td {
  padding: 5px 0;
}

.popperClass.el-year-tabel td.cell {
  width: 32px;
  height: 32px;
}

.ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>