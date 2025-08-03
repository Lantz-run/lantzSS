<template>
  <div class="index-page">
    <a-layout>
      <a-layout-header id="header">LANTZ_Search_Platform</a-layout-header>
      <a-layout-content id="content">
        <a-input-search
            v-model:value="searchText"
            placeholder="请输入搜索关键词"
            enter-button="搜索"
            size="large"
            @search="onSearch"
            allow-clear
        />
        <MyDivider/>
        <a-tabs v-model:activeKey="activeKey" @change="onTabChange">
          <a-tab-pane key="post" tab="文章">
            <PostList :post-list="postList"/>
          </a-tab-pane>
          <a-tab-pane key="picture" tab="图片">
            <PictureList :picture-list="pictureList"/>
          </a-tab-pane>
          <a-tab-pane key="user" tab="用户">
            <UserList :user-list="userList"/>
          </a-tab-pane>
        </a-tabs>
      </a-layout-content>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import {ref, watchEffect, watch} from "vue";
import PostList from "../components/PostList.vue";
import UserList from "../components/UserList.vue";
import PictureList from "../components/PictureList.vue";
import {useRoute, useRouter} from "vue-router";
import myAxios from "../plugins/myAxios.ts";
import {message} from "ant-design-vue";
import MyDivider from "../components/MyDivider.vue";

const postList = ref([]);
const userList = ref([]);
const pictureList = ref([]);

const route = useRoute();
const router = useRouter();
// activeKey需要响应式
const activeKey = ref(route.params.category || 'post');

const initSearchParams = {
  type: activeKey.value,
  text: "",
  pageSize: 20,
  pageNum: 1,
};

const searchText = ref(route.query.text || "");

const searchParams = ref(initSearchParams);
/**
 * 加载数据
 * @param params
 */
const loadDataOld = (params: any) => {
  const postQuery = {
    ...params,
    searchText: params.text,
  };
  myAxios.post("post/list/page/vo", postQuery).then((res: any) => {
    postList.value = res.records;
  });

  const pictureQuery = {
    ...params,
    searchText: params.text,
  };
  myAxios.post("picture/list/page/vo", pictureQuery).then((res: any) => {
    pictureList.value = res.records;
  });

  const userQuery = {
    ...params,
    userName: params.text,
  };
  myAxios.post("user/list/page/vo", userQuery).then((res: any) => {
    userList.value = res.records;
  });
};

/**
 * 加载聚合数据
 * @param params
 */
const loadAllData = (params: any) => {
  const query = {
    ...params,
    searchText: params.text,
  };
  myAxios.post("search/all", query).then((res: any) => {
    postList.value = res.postList;
    userList.value = res.userList;
    pictureList.value = res.pictureList;
  });
};

/**
 * 加载单类数据
 * @param params
 */
const loadData = (params: any) => {
  const {type} = params;
  if (!type) {
    message.error("类别为空");
    return;
  }
  const query = {
    ...params,
    searchText: params.text,
  };
  myAxios.post("search/all", query).then((res: any) => {
    if (type === "post") {
      postList.value = res.dataList;
    } else if (type === "user") {
      userList.value = res.dataList;
    } else if (type === "picture") {
      pictureList.value = res.dataList;
    }
  });
};

watchEffect(() => {
  searchParams.value = {
    ...initSearchParams,
    text: route.query.text,
    type: route.params.category,
  } as any;
  loadData(searchParams.value);
});

// 监听路由变化，自动切换tab
watch(
    () => route.params.category,
    (newVal) => {
      if (newVal && newVal !== activeKey.value) {
        activeKey.value = newVal;
      }
    }
);

const onSearch = (value: string) => {
  router.push({
    query: {
      ...searchParams.value,
      text: value,
    },
  });
};

const onTabChange = (key: string) => {
  activeKey.value = key;
  router.push({
    path: `/${key}`,
    query: searchParams.value,
  });
};
</script>

<style scoped>
.nn {
  width: 200px;
}


.index-page {
  max-width: 1200px;
  margin: 0 auto;
  background: linear-gradient(135deg, #dcf4fd 0%, #e3f0ff 60%, #f8fafc 100%);
  min-height: 100vh;
  padding: 0;
}

#header {
  background: #e3f0ff;
  text-align: center;
  color: #50bc95;
  font-size: 1.5em;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 12px 12px 0 0;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px 0 rgba(106, 130, 251, 0.06);
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  z-index: 100;
}

#content {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 24px 0 rgba(106, 130, 251, 0.08);
  padding: 32px 24px 24px 24px;
  min-height: 460px;
  margin-top: 60px;
  margin-bottom: 50px;
}


@media (max-width: 700px) {
  #header, #content, #footer {
    padding-left: 8px;
    padding-right: 8px;
  }

  #content {
    padding-top: 18px;
    padding-bottom: 12px;
  }
}
</style>
