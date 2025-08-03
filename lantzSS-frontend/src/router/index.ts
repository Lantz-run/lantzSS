import IndexPage from "../pages/IndexPage.vue";
import {createRouter, createWebHistory} from "vue-router";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: "/",
            component: IndexPage,
        },
        {
            path: "/:category",
            component: IndexPage,
        },
        {
            path: '/post/:id',
            component: () => import('../pages/PostDetail.vue'),
        }
    ],
})

export default router;
