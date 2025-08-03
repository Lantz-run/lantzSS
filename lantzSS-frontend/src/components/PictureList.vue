<template>
  <div class="picture-list-grid">
    <div v-for="item in props.pictureList" :key="item.url" class="picture-card">
      <img :src="item.url" alt="image" class="picture-img"/>
      <div class="picture-title">{{ item.title }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {withDefaults, defineProps} from "vue";

interface Props {
  pictureList: any[];
}

const props = withDefaults(defineProps<Props>(), {
  pictureList: () => [],
});

</script>

<style scoped>
.picture-list-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 24px 18px;
  width: 100%;
  margin: 0 auto;
  padding: 12px 0;
}

.picture-card {
  border-radius: 14px;
  box-shadow: 0 2px 12px 0 rgba(106, 130, 251, 0.08);
  overflow: hidden;
  background: #fff;
  transition: box-shadow 0.2s, transform 0.2s;
}

.picture-card:hover {
  box-shadow: 0 8px 32px 0 rgba(252, 92, 125, 0.12);
  transform: translateY(-4px) scale(1.02);
}

.picture-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  aspect-ratio: 1/1;
  display: block;
}

.picture-title {
  padding: 10px 12px 12px 12px;
  font-size: 1em;
  color: #333;
  text-align: center;
  font-weight: 500;
}

@media (max-width: 700px) {
  .picture-list-grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px 8px;
  }

  .picture-img {
    height: 120px;
  }
}
</style>
