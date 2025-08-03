<template>
  <div class="post-detail-page">
    <div class="post-detail-card" v-if="post">
      <div class="post-detail-title" v-html="renderTitle(post.title)"/>
      <div class="post-detail-meta">
        <span class="post-detail-author">用户ID：{{ post.userId }}</span>
        <span class="post-detail-date">{{ post.createTime ? formatDate(post.createTime) : '' }}</span>
      </div>
      <div class="post-detail-tags" v-if="post.tags">
        <span v-for="tag in parseTags(post.tags)" :key="tag" class="post-tag">#{{ tag }}</span>
      </div>
      <v-md-preview :text="post.content"/>
      <div class="post-detail-actions">
        <span>👍 {{ post.thumbNum }}</span>
        <span style="margin-left:18px">⭐ {{ post.favourNum }}</span>
      </div>
    </div>
    <div v-else class="post-detail-empty">未找到该帖子或数据加载失败</div>
  </div>
</template>

<script setup lang="ts">
import {ref, onMounted} from 'vue';
import VMdPreview from '@kangc/v-md-editor/lib/preview';
import '@kangc/v-md-editor/lib/style/preview.css';
import myAxios from "../plugins/myAxios.ts";
import {message} from "ant-design-vue";
import {useRoute} from "vue-router";

const post = ref<any>();
const route = useRoute();

function renderTitle(title: string) {
  if (!title) return '';
  return title.replace(/\*\*(.*?)\*\*/g, '<b>$1</b>');
}

function parseTags(tags: string) {
  if (!tags) return [];
  return tags.split(/[,，;；\s]+/).filter(Boolean);
}

function formatDate(dateStr: string) {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return d.toLocaleString();
}

onMounted(async () => {
  const postId = route.params.id;
  try {
    const res = await myAxios.get(`/post/${postId}`);
    if (res.data) {
      message.success("获取数据成功");
    }
  } catch (e) {
    message.error("请求数据失败" + e);
  }
  console.log(post.value);
});
</script>

<style scoped>
.post-detail-page {
  max-width: 800px;
  margin: 32px auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 24px 0 rgba(106, 130, 251, 0.08);
  padding: 32px 24px 24px 24px;
}

.post-detail-title {
  font-size: 1.6em;
  font-weight: bold;
  color: #222;
  margin-bottom: 12px;
  line-height: 1.4;
}

.post-detail-meta {
  display: flex;
  align-items: center;
  color: #888;
  font-size: 0.98em;
  margin-bottom: 12px;
  gap: 18px;
}

.post-detail-author {
  font-weight: 500;
  margin-right: 12px;
}

.post-detail-date {
  color: #aaa;
}

.post-detail-tags {
  margin-bottom: 12px;
}

.post-tag {
  display: inline-block;
  background: #e3f0ff;
  color: #50bc95;
  border-radius: 8px;
  padding: 2px 10px;
  font-size: 0.98em;
  margin-right: 8px;
}

.post-detail-actions {
  margin-top: 18px;
  color: #888;
  font-size: 1.08em;
}

.post-detail-empty {
  text-align: center;
  color: #aaa;
  padding: 48px 0;
}
</style> 