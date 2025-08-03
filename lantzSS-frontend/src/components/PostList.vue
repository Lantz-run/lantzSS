<template>
  <div class="post-list">
    <a-list class="post-list-left" item-layout="horizontal" :data-source="props.postList">
      <template #renderItem="{ item }">
        <a-list-item>
          <a-list-item-meta>
            <template #avatar>
              <a-avatar :src="nn"/>
            </template>
            <template #title>
              <span class="post-title" v-html="renderTitle(item.title)" />
            </template>
            <template #description>
              <p v-html="item.content"></p>
            </template>
          </a-list-item-meta>
        </a-list-item>
      </template>
    </a-list>
  </div>
</template>

<script setup lang="ts">
import nn from "../assets/nn.jpg";
import { withDefaults, defineProps, ref } from "vue";
import { useRouter } from "vue-router";

interface Props {
  postList: any[];
}
const props = withDefaults(defineProps<Props>(), {
  postList: () => [],
});
const router = useRouter();

const expanded = ref<boolean[]>([]);

function getShortContent(content: string) {
  if (!content) return '';
  return content.length > 100 ? content.slice(0, 100) + '...' : content;
}
function expand(index: number) {
  expanded.value[index] = true;
}
function renderTitle(title: string) {
  if (!title) return '';
  // 支持markdown粗体和emoji
  return title.replace(/\*\*(.*?)\*\*/g, '<b>$1</b>');
}
</script>

<style scoped>
.nn {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
}

.post-list-left .ant-list-item,
.post-list-left .ant-list-item-meta,
.post-list-left .ant-list-item-meta-title,
.post-list-left .ant-list-item-meta-description {
  text-align: left !important;
  justify-content: flex-start !important;
  align-items: flex-start !important;
}
.post-title {
  font-size: 1.18em;
  font-weight: bold;
  color: #222;
  line-height: 1.4;
  margin-bottom: 4px;
  display: block;
}
.post-desc {
  font-size: 1em;
  color: #444;
  margin-top: 2px;
}
.read-more {
  color: #409eff;
  margin-left: 6px;
  cursor: pointer;
  font-size: 0.98em;
}
</style>
