<template>
  <div class="user-list-grid-custom">
    <div v-for="item in props.userList" :key="item.id" class="user-card">
      <img class="user-avatar" :src="nn" alt="avatar" />
      <div class="user-info">
        <div class="user-name">{{ item.userName }}</div>
        <div class="user-profile">{{ item.userProfile }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import nn from "../assets/nn.jpg";
import { withDefaults, defineProps } from "vue";

interface Props {
  userList: any[];
}

const props = withDefaults(defineProps<Props>(), {
  userList: () => [],
});
</script>

<style scoped>
.user-list-grid-custom {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 32px 24px;
  width: 100%;
  margin: 0 auto;
  padding: 24px 0;
}
.user-card {
  background: #fffefe;
  border-radius: 20px;
  box-shadow: 0 4px 24px 0 rgba(106,130,251,0.10);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px 18px 24px 18px;
  transition: box-shadow 0.2s, transform 0.2s;
  cursor: pointer;
}
.user-card:hover {
  box-shadow: 0 8px 32px 0 rgba(252,92,125,0.16);
  transform: translateY(-4px) scale(1.03);
}
.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 18px;
  border: 3px solid #6a82fb22;
}
.user-info {
  text-align: center;
}
.user-name {
  font-size: 1.15em;
  font-weight: 700;
  color: #6a82fb;
  margin-bottom: 8px;
}
.user-profile {
  font-size: 0.98em;
  color: #666;
  word-break: break-all;
}
@media (max-width: 600px) {
  .user-list-grid-custom {
    grid-template-columns: 1fr;
    gap: 18px 0;
    padding: 8px 0;
  }
  .user-card {
    padding: 18px 8px 14px 8px;
  }
  .user-avatar {
    width: 72px;
    height: 72px;
  }
}
</style>
