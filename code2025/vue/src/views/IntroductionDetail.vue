<template>
  <div style="width: 70%; margin: 20px auto" class="card">
    <div style="display: flex;justify-content: center; align-items: center;">
      <div style="text-align: center; font-size: 24px; font-weight: bold; margin-bottom: 20px;">{{ data.tableData.title }}</div>
    </div>
    <div style="margin-top: 10px; display: flex; align-items: center; justify-content: center;">
      <span style="font-size: 15px">发布人：</span>
      <img :src="data.tableData.userProfile" alt="" style="width: 40px; height: 40px; border-radius: 50%">
      <div style="margin-left: 5px; font-size: 15px">{{ data.tableData.userName }}</div>
      <div style="margin-left: 50px; font-size: 14px">发布时间：{{ data.tableData.createTime }}</div>
      <div style="margin-left: 50px; font-size: 14px">浏览次数：{{ data.tableData.viewCount }}</div>
      <div v-if="isMyPost">
        <el-button
            class="edit-button"
            @click="editPost"
            plain
            style="min-width: 80px;margin-left: 100px"
        >
          <el-icon><Edit /></el-icon>
          修改
        </el-button>
      </div>
    </div>
    <div style="width: 100%; border: 1px solid #999999; margin-top: 15px; margin-bottom: 15px"></div>
    <div>
      <div v-html="data.tableData.content" style="margin-top: 50px; padding: 0 50px"></div>
      <div style="padding: 10px 5px; font-size: 13px; color: rgba(0, 0, 0, 0.6); margin-top: 60px">编辑于{{ data.tableData.lastEditTime }}</div>
      <div style="width: 100%; margin-top: 15px; display: flex;">
        <template v-if="isAgreed">
          <el-button
              :class="['active-button']"
              @click="toggleAgree"
              plain
              :style="{ minWidth: '80px' }"
          >
            <el-icon><ArrowUp /></el-icon>
            已赞同 {{ data.tableData.likeCount }}
          </el-button>
        </template>
        <template v-else>
          <el-button
              :class="['default-button']"
              @click="toggleAgree"
              plain
              :style="{ minWidth: '80px' }"
          >
            <el-icon><ArrowUp /></el-icon>
            赞同 {{ data.tableData.likeCount }}
          </el-button>
        </template>
        <el-button
            :class="[isDisliked? 'active-dislike-button' : 'default-dislike-button']"
            @click="toggleDislike"
            plain
            :style="{ minWidth: '40px' }"
        >
          <el-icon><ArrowDown /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
  <!-- 评论展示区域 -->
  <div style="width: 70%; margin: 20px auto; padding-left: 3%; padding-right: 3%" class="card">
    <!-- 新增评论标题及总数显示 -->
    <div style="font-size: 25px; font-weight: bold; margin-bottom: 10px;">
      评论（{{ totalCommentCount }}）
    </div>
    <!-- 新增的评论部分 UI -->
    <div style="display: flex; align-items: center; margin-bottom: 40px; margin-top: 3%">
      <img :src="data.user.userProfile || ''" alt="" style="width: 50px; height: 50px; border-radius: 50%; margin-right: 15px;">
      <input v-model="newComment" type="text" placeholder="发表你的观点"
             style="padding: 5px; border: 1px solid #ccc; border-radius: 3px; width: 1000px; height: 45px; font-size: 20px /* 增大输入框尺寸 */"
             @focus="handleInputFocus()"
             @blur="handleInputBlur()"
      >
      <div style="display: flex;  align-items: flex-start; margin-left: 10px;">
        <el-button @click="postComment" type="primary" plain style="font-size: 20px">发布</el-button>
      </div>
    </div>
    <div>
      <div v-for="(comment, index) in comments" :key="index" class="comment-item">
        <!-- 调整一级评论样式 -->
        <div class="comment-main">
          <div style="display: flex; align-items: center;">
            <img :src="comment.userProfile || ''" alt="" style="width: 35px; height: 35px; border-radius: 50%; margin-right: 5px;">
            <strong style="color: #999999;margin-left: 5px">{{ comment.userName }}</strong>
            <div style="font-size: 17px;font-weight:bold;margin-left: -50px;margin-top: 70px;width: fit-content; word-break: break-all; max-width: 80%;">
              {{ comment.content }}
            </div>
          </div>
          <div style="display: flex; align-items: center;">
            <div style="font-size: 12px; color: #999; margin-top: 5px">{{ comment.createTime }}</div>
            <button @click="toggleReplyInput('main', index)" style="background-color: transparent; border: none; color: #999; margin-top: 5px">回复</button>
            <button v-if="comment.userId === data.user.userId" @click="deleteComment(comment.id)" style="background-color: transparent; border: none; color: #999; margin-left:0;margin-top: 5px">删除</button>
          </div>
        </div>
        <div v-if="showReplyInput[`main-${index}`]" class="reply-input-container">
          <img :src="data.user.userProfile || ''" alt="" style="width: 35px; height: 35px; border-radius: 50%; margin-right: 5px;">
          <input v-model="replyContents[`main-${index}`]" type="text" :placeholder="`回复 @${comment.userName}` " style="--el-input-placeholder-color: #999">
          <button @click="postReply('main', index)">发布</button>
        </div>
        <div v-if="comment.children && comment.children.length > 0" class="comment-children">
          <!-- 调整二级评论样式 -->
          <div v-for="(child, childIndex) in comment.children.slice((currentChildPage[index] - 1) * 4, currentChildPage[index] * 4)" :key="childIndex" class="child-comment">
            <div style="display: flex; align-items: center;">
              <img :src="child.userProfile || ''" alt="" style="width: 35px; height: 35px; border-radius: 50%; margin-right: 5px;">
              <strong style="color: #999999;margin-left: 5px">{{ child.userName }}</strong>
              <div style="font-size: 17px;font-weight:bold;margin-left: 10px;width: fit-content; word-break: break-all; max-width: 80%;">
                回复 <span style="color: blue;">@{{ getReplyToName(child) }}</span> ：{{ child.content }}
              </div>
            </div>
            <div style="display: flex; align-items: center;">
              <div style="font-size: 12px; color: #999; margin-top: 5px">{{ child.createTime }}</div>
              <button @click="toggleReplyInput('child', index, childIndex + (currentChildPage[index] - 1) * 4)" style="background-color: transparent; border: none; color: #999; margin-top: 5px">回复</button>
              <button v-if="child.userId === data.user.userId" @click="deleteReply(child.id)" style="background-color: transparent; border: none; color:#999; margin-left: 0;margin-top: 5px">删除</button>
            </div>
          </div>
          <template v-if="comment.children.length > 4">
            <div v-if="!showAll[`${index}`]" class="comment-count" @click="showAllChildren(index)">
              共 {{ comment.children.length }} 条评论，点击查看更多
            </div>
            <div v-if="showAll[`${index}`]" class="comment-children-full" style="display: flex">
              <el-pagination
                  :total="comment.children.length"
                  :page-size="4"
                  :current-page="currentChildPage[index]"
                  @current-change="(page) => handleChildPageChange(index, page)"
                  layout="prev, pager, next"
              ></el-pagination>
              <button @click="hideAllChildren(index)" class="comment-count" style="border: none; color: black; margin-top: 0; background-color: white; font-size: 15px" ><el-icon><ArrowUp /></el-icon> 收起</button>
            </div>
          </template>
          <!-- 显示二级评论的回复输入框 -->
          <div v-for="(child, childIndex) in comment.children" :key="`child-${index}-${childIndex}`">
            <div v-if="showReplyInput[`child-${index}-${childIndex}`]" class="reply-input-container">
              <img :src="data.user.userProfile || ''" alt="" style="width: 35px; height: 35px; border-radius: 50%; margin-right: 5px;">
              <input v-model="replyContents[`child-${index}-${childIndex}`]" type="text" :placeholder="`回复 @${child.userName}`" style="--el-input-placeholder-color: #999">
              <button @click="postReply('child', index, childIndex)" >发布</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <el-dialog title="帖子更新" v-model="data.formVisible" width="70%" destroy-on-close>
    <el-form ref="formRef" :model="formData" label-width="80px">
      <el-form-item label="文章标题" required>
        <el-input v-model="formData.title" autocomplete="off"></el-input>
      </el-form-item>
      <el-form-item label="文章内容" required>
        <div style="border: 1px solid #ccc; width: 100%;z-index: 1001">
          <Toolbar
              style="border-bottom: 1px solid #ccc"
              :editor="editorRef"
              :mode="mode"
          />
          <Editor
              style="height: 300px; overflow-y: hidden"
              v-model="formData.content"
              :mode="mode"
              :defaultConfig="editorConfig"
              @onCreated="handleCreated"
          />
        </div>
      </el-form-item>
      <el-form-item label="文章封面">
        <el-upload
            action="http://localhost:9999/files/upload"
            :headers="{ token:data.user.token }"
            list-type="picture"
            :on-success="handleFileSuccess"
        >
          <el-button type="primary">上传封面</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="publishArticle" >更新</el-button>
        <el-button @click="clearForm">清空</el-button>
        <el-button type="danger" @click="deleteArticle(data.postId)">删除</el-button>
      </el-form-item>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, onBeforeUnmount, shallowRef, watchEffect, watch, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request.js';
import '@wangeditor/editor/dist/css/style.css';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import router from '@/router/index.js';


const MAX_COMMENT_LENGTH = 200; // 评论最大长度

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  postId: router.currentRoute.value.query.id,
  tableData: [],
  formVisible: false
});

// 定义响应式数据，用于记录赞同和不赞同的状态
const isAgreed = ref(false);
const isDisliked = ref(false);
const isDislikeClicked = ref(false);
// 构造要发送的数据对象
const postData = {
  id: data.postId,
  userId: data.user.userId,
  type: 'comment',
  yon: ''
};
// 更新文章表单数据
const formData = reactive({
  postId: '',
  title: '',
  content: '',
  attachments: null,
  role: 'user',
  userId: data.userId,
  userName: data.userName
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
    token: data.user.token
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
// 用于存储新评论内容的响应式变量
const newComment = ref('');
// 存储所有评论数据
const comments = ref([]);

// 存储每个评论回复输入框的显示状态
const showReplyInput = ref({});
// 存储每个评论回复框的输入内容
const replyContents = ref({});
// 存储是否显示全部二级评论的状态
const showAll = ref({});
// 存储每个一级评论对应的二级评论当前页码
const currentChildPage = ref({});

// 新增变量用于控制表情选择框显示隐藏
const showEmojiPicker = ref(false);

// 新增变量判断帖子是否为自己发布的
const isMyPost = computed(() => {
  return data.user.userId === data.tableData.userId;
});

// 计算评论总数（包括一级和二级评论）
const totalCommentCount = computed(() => {
  let count = comments.value.length;
  comments.value.forEach(comment => {
    count += comment.children?.length || 0;
  });
  return count;
});

// 获取回复目标用户名的方法
const getReplyToName = (childComment) => {
  if (childComment.replyToName) {
    return childComment.replyToName;
  }
  // 如果没有replyToName，尝试从parentId查找父评论
  if (childComment.parentId) {
    // 查找一级评论
    const parentComment = comments.value.find(comment => comment.id === childComment.parentId);
    if (parentComment) {
      return parentComment.userName;
    }
    // 查找二级评论
    for (const comment of comments.value) {
      const parentReply = comment.children.find(reply => reply.id === childComment.parentId);
      if (parentReply) {
        return parentReply.userName;
      }
    }
  }
  return childComment.userName; // 默认返回评论者用户名
};

const loadPost = () => {
  request.get('/comment/selectById/' + data.postId).then(res => {
    request.post('/comment/updateViewCount/' + data.postId).then(res => {
      if (res.code === '200') {
      } else ElMessage.error(res.msg);
    });
    data.tableData = res;
    // 补充表单数据初始化
    formData.postId = res.id;
    formData.title = res.title;
    formData.content = res.content;
    // 页面加载时检查like表内是否有对应数据
    request.post('/like/selectById', postData)
        .then(res => {
          if (res.data.yon === 'y') {
            isAgreed.value = true;
            postData.yon = 'y';
          } else if (res.data.yon === 'n') {
            isDisliked.value = true;
            postData.yon = 'n';
          } else postData.yon = '';
        })
        .catch(error => {
        });
    loadComments();
  });
};

const loadComments = () => {
  request.get(`/schema/getCommentsByPostId/${data.postId}`).then(res => {
    if (res.code === '200') {
      comments.value = res.comments;
      // 为每条评论添加空的children数组
      comments.value.forEach(comment => {
        comment.children = [];
      });
      // 初始化每个一级评论对应的二级评论当前页码
      comments.value.forEach((_, index) => {
        currentChildPage.value[index] = 1;
      });
      // 遍历一级评论，获取子评论
      comments.value.forEach(async comment => {
        if (comment.id) {
          try {
            const childRes = await request.get(`/schema/children/${comment.id}`);
            if (childRes.code === '200') {
              comment.children = childRes.data;
              // 为每个二级评论添加空的children数组，用于存储三级评论
              comment.children.forEach(child => {
                child.children = [];
              });
              // 获取每个二级评论的子评论（三级评论）
              comment.children.forEach(async child => {
                if (child.id) {
                  try {
                    const grandchildRes = await request.get(`/schema/children/${child.id}`);
                    if (grandchildRes.code === '200') {
                      child.children = grandchildRes.data;
                    } else {
                      console.error('获取三级评论失败，状态码:', grandchildRes.code, '错误信息:', grandchildRes);
                      ElMessage.error('获取三级评论失败');
                    }
                  } catch (error) {
                    console.error('获取三级评论时发生错误:', error);
                    ElMessage.error('获取三级评论失败');
                  }
                }
              });
            } else {
              console.error('获取子评论失败，状态码:', childRes.code, '错误信息:', childRes);
              ElMessage.error('获取子评论失败');
            }
          } catch (error) {
            console.error('获取子评论时发生错误:', error);
            ElMessage.error('获取子评论失败');
          }
        }
      });
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const toggleAgree = () => {
  request.post('/like/selectById', postData)
      .then(res => {
        if (res.data) {
          if (postData.yon === 'y') {
            postData.yon = 'y';
            request.post('/like/updateById', postData).then(updateRes => {
              if (updateRes.code === '200') {
              } else {
                ElMessage.error(updateRes.msg);
              }
            });
          } else if (postData.yon === 'n') {
            isDisliked.value = false;
            isDislikeClicked.value = false;
            postData.yon = 'y';
            request.post('/like/updateById', postData).then(updateRes => {
              if (updateRes.code === '200') {
              } else {
                ElMessage.error(updateRes.msg);
              }
            });
          }
        } else {
          postData.yon = 'y';
          request.post('/like/insertById', postData).then(insertRes => {
            if (insertRes.code === '200') {
              request.post('/like/updateById', postData).then(updateRes => {
                if (updateRes.code === '200') {
                } else {
                  ElMessage.error(updateRes.msg);
                }
              });
            } else {
              ElMessage.error(insertRes.msg);
            }
          });
        }

        isAgreed.value =!isAgreed.value;
        if (isAgreed.value) {
          data.tableData.likeCount++;
          isDisliked.value = false;
          request.post('/comment/updateLikeCount/' + data.postId, postData).then(res => {
            if (res.code === '200') {
            } else {
              ElMessage.error(res.msg);
            }
          });
        } else {
          data.tableData.likeCount--;
          request.post('/comment/updatenoLikeCount/' + data.postId, postData).then(res => {
            if (res.code === '200') {
            } else {
              ElMessage.error(res.msg);
            }
          });
        }
      })
      .catch(error => {
        console.error('查询点赞记录时发生错误:', error);
        ElMessage.error('操作失败，请稍后重试');
      });
};

const toggleDislike = () => {
  request.post('/like/selectById', postData)
      .then(res => {
        if (res.data) {
          if (!isDislikeClicked.value) {
            if (isAgreed.value) {
              isAgreed.value = false;
              data.tableData.likeCount--;
              isDisliked.value = true;
              isDislikeClicked.value = true;
              postData.yon = 'n';
              request.post('/like/updateById', postData).then(updateRes => {
                if (updateRes.code === '200') {
                } else {
                  ElMessage.error(updateRes.msg);
                }
              });
              request.post('/comment/updatenoLikeCount/' + data.postId, postData).then(res => {
                if (res.code === '200') {
                } else {
                  ElMessage.error(res.msg);
                }
              });
            } else {
              isDisliked.value =!isDisliked.value;
              isDislikeClicked.value = true;
              postData.yon = 'n';
              request.post('/like/updateById', postData).then(updateRes => {
                if (updateRes.code === '200') {
                } else {
                  ElMessage.error(updateRes.msg);
                }
              });
              request.post('/like/insertById', postData).then(insertRes => {
                if (insertRes.code === '200') {
                } else {
                  ElMessage.error(insertRes.msg);
                }
              });
            }
          } else {
            isDisliked.value = false;
            isDislikeClicked.value = false;
            postData.yon = '';
            request.post('/like/updateById', postData).then(updateRes => {
              if (updateRes.code === '200') {
              } else {
                ElMessage.error(updateRes.msg);
              }
            });
          }
        } else {
          if (!isDislikeClicked.value) {
            isDisliked.value =!isDisliked.value;
            isDislikeClicked.value = true;
            postData.yon = 'n';
            request.post('/like/insertById', postData).then(insertRes => {
              if (insertRes.code === '200') {
                request.post('/like/updateById', postData).then(updateRes => {
                  if (updateRes.code === '200') {
                  } else {
                    ElMessage.error(updateRes.msg);
                  }
                });
              } else {
                ElMessage.error(insertRes.msg);
              }
            });
          } else {
            isDisliked.value = false;
            isDislikeClicked.value = false;
            postData.yon = '';
            request.post('/like/updateById', postData).then(updateRes => {
              if (updateRes.code === '200') {
              } else {
                ElMessage.error(updateRes.msg);
              }
            });
          }
        }
      })
      .catch(error => {
        console.error('查询点赞记录时发生错误:', error);
        ElMessage.error('操作失败，请稍后重试');
      });
};

const postComment = () => {
  if (newComment.value.trim() === '') {
    ElMessage.warning('评论内容不能为空');
    return;
  }
  if (newComment.value.length > MAX_COMMENT_LENGTH) {
    ElMessage.warning(`评论内容不能超过 ${MAX_COMMENT_LENGTH} 个字符`);
    return;
  }
  const commentData = {
    content: newComment.value,
    blogId: data.postId,
    userId: data.user.userId,
    userName: data.user.userName,
    userProfile: data.user.userProfile
  };
  request.post('/schema/addComment', commentData).then(res => {
    if (res.code === '200') {
      newComment.value = '';
      ElMessage.success('评论发布成功');
      loadComments();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 切换回复输入框的显示状态
const toggleReplyInput = (type, index, childIndex = null) => {
  const key = childIndex!== null? `${type}-${index}-${childIndex}` : `${type}-${index}`;
  // 关闭其他所有回复输入框
  Object.keys(showReplyInput.value).forEach((k) => {
    showReplyInput.value[k] = false;
  });
  showReplyInput.value[key] =!showReplyInput.value[key];
};

// 处理回复发布逻辑
const postReply = (type, index, childIndex = null) => {
  const key = childIndex!== null? `${type}-${index}-${childIndex}` : `${type}-${index}`;
  const reply = replyContents.value[key];
  if (reply.trim() === '') {
    ElMessage.warning('回复内容不能为空');
    return;
  }
  if (reply.length > MAX_COMMENT_LENGTH) {
    ElMessage.warning(`回复内容不能超过 ${MAX_COMMENT_LENGTH} 个字符`);
    return;
  }
  let parentId;
  let replyToName;
  if (type === 'main') {
    parentId = comments.value[index].id;
    replyToName = comments.value[index].userName;
  } else {
    parentId = comments.value[index].children[childIndex].id;
    replyToName = comments.value[index].children[childIndex].userName;
  }
  // 构造回复数据对象
  const replyData = {
    content: reply,
    blogId: data.postId,
    userId: data.user.userId,
    userName: data.user.userName,
    userProfile: data.user.userProfile,
    parentId: parentId,
    rootParentId: comments.value[index].id,
    replyToName: replyToName
  };
  request.post('/schema/addReply', replyData).then(res => {
    if (res.code === '200') {
      replyContents.value[key] = '';
      showReplyInput.value[key] = false;
      ElMessage.success('回复发布成功');
      loadComments();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 显示全部二级评论
const showAllChildren = (index) => {
  showAll.value[`${index}`] = true;
};

// 收起全部二级评论
const hideAllChildren = (index) => {
  showAll.value[`${index}`] = false;
  currentChildPage.value[index] = 1;
};

// 处理二级评论分页切换
const handleChildPageChange = (index, page) => {
  currentChildPage.value[index] = page;
};

// 添加表情到评论输入框
const addEmojiToComment = (emoji) => {
  newComment.value += emoji;
  showEmojiPicker.value = false;
};

// 处理输入框获得焦点事件
const handleInputFocus = () => {
  showEmojiPicker.value = false;
};

// 处理输入框失去焦点事件
const handleInputBlur = () => {
  // 无需处理按钮显示逻辑
};
// 删除一级评论
const deleteComment = async (commentId) => {
  try {
    const res = await request.post('/schema/deleteById', { id: commentId });
    if (res.code === '200') {
      ElMessage.success('评论删除成功');
    } else {
      ElMessage.error(res.msg);
    }
  } catch (error) {
    console.error('删除评论时发生错误:', error);
    ElMessage.error('删除评论失败，请稍后重试');
  }
  loadComments();
};

// 删除二级评论
const deleteReply = async (replyId) => {
  try {
    const res = await request.post('/schema/deleteById', { id: replyId });
    if (res.code === '200') {
      ElMessage.success('回复删除成功');
      loadComments();
    } else {
      ElMessage.error(res.msg);
    }
  } catch (error) {
    console.error('删除回复时发生错误:', error);
    ElMessage.error('删除回复失败，请稍后重试');
  }
  loadComments();
};

// 编辑帖子的方法
const editPost = () => {
  data.formVisible=true;
  formData.postId=data.postId;
  formData.title=data.tableData.title;
  formData.content=data.tableData.content;
  formData.attachments=data.tableData.attachments;
};

loadPost();
loadComments();

const publishArticle = () => {
  if (!formData.title ||!formData.content ||!formData.attachments) {
    ElMessage.error('请填写完整的文章标题、内容和封面');
    return;
  }
  console.log(formData)
  request.post('/comment/updateById', formData).then((res) => {
    if (res.code === '200') {
      console.log(formData)
      ElMessage.success('文章更新成功!');
      clearForm();
      data.formVisible = false;
      // 获取当前用户的 userId
      request.post(`comment/audit1/${data.postId}`).then(res => {
        if (res.code === '200') {
          router.push('/front/Fhome');
        } else {
          console.log(res);
        }
      });
      // 重新获取文章数据并更新页面
      loadPost();
    } else {
      ElMessage.error(res.msg);
    }
  });
};

const deleteArticle=(id)=>{
  ElMessageBox.confirm('删除后无法修复，您确认删除吗？', '删除确认', { type: "warning" }).then(res => {
    request.delete('/comment/delete/'+id).then((res) => {
      if (res.code === '200') {
        ElMessage.success('文章删除成功!');
        clearForm();
        formData.postId = '';
        router.push('/front/Fhome');
      } else {
        ElMessage.error(res.msg);
      }
    });
  })
}
const clearForm = () => {
  formData.title = '';
  formData.content = '';
  formData.attachments = null;
  loadPost();
  if (editorRef.value && editorRef.value.txt) {
    editorRef.value.txt.html('');
  }
  // 清空 el-upload 组件的文件列表
  const uploadInstance = document.querySelector('el-upload');
  if (uploadInstance && uploadInstance.$el) {
    const uploadInput = uploadInstance.$el.querySelector('input[type="file"]');
    if (uploadInput) {
      uploadInput.value = '';
    }
  }
};
</script>

<style scoped>
.comment-item,
.child-comment {
  margin-bottom: 20px;
  padding: 10px;
  border: none; /* 去除边框 */
  background-color: white;
}
.comment-item {
  border-bottom: 1px solid #7c7575;
  margin-bottom: 50px;
}
.child-comment {
  margin-left: 25px;
}
.comment-main {
  margin-bottom: 10px;
}

.has-child {
  position: relative;
}

.has-child::after {
  content: "";
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  border: 5px solid transparent;
  border-top-color: #666;
  display: inline-block;
  cursor: pointer;
}

.comment-children {
  margin-left: 0; /* 去除二级评论左侧的缩进 */
  padding-left: 0;
}

.default-button {
  border: 1px solid #ccc;
  background-color: #f4f4f4;
  color: #666;
  padding: 6px 12px;
  border-radius: 4px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.active-button {
  border: 1px solid #1890ff;
  background-color: #e6f7ff;
  color: #1890ff;
}

.default-dislike-button {
  border: 1px solid #ccc;
  background-color: #f4f4f4;
  color: #666;
  padding: 6px 6px;
  border-radius: 4px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
}

.active-dislike-button {
  border: 1px solid #1890ff;
  background-color: #e6f7ff;
  color: #1890ff;
}

.reply-input-container {
  margin-top: 10px;
  padding: 5px;
  border-radius: 5px;
  background-color: white;
}
.reply-input-container input {
  width: 80%; /* 调整宽度 */
  height: 35px;
  font-size: 16px; /* 调整字体大小 */
}
/* 使二级评论回复按钮与其他按钮样式一致 */
.reply-input-container button {
  border: 1px solid #ccc;
  background-color: #b6d5fb;
  color: #1890ff;
  font-size: 14px;
  margin-left: 15px;
  padding: 6px 12px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.comment-count {
  color: #007bff;
  cursor: pointer;
  margin-top: 5px;
}

.comment-children-full {
  margin-top: 10px;
}

div[style*="display: flex; flex-direction: column; align-items: flex-start;"] {
  margin-left: 10px;
}

.edit-button {
  border: 1px solid #1890ff;
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 6px 12px;
  border-radius: 4px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.edit-button:hover {
  background-color: #d4eafd;
}
</style>