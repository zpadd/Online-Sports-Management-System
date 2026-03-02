import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/', redirect:'/manager/home'},
        {path: '/manager', component:()=> import('../views/Manager.vue'),
            children: [
                {path: 'home',meta:{name:'主页'} ,component: ()=> import('../views/Home.vue'),},
                {path: 'admin',meta:{name:'管理员信息'} , component: ()=> import('../views/Admin.vue'),},
                {path: 'user',meta:{name:'普通用户信息'} , component: ()=> import('../views/User.vue'),},
                {path: 'notice',meta:{name:'系统公告'} , component: ()=> import('../views/notice.vue'),},
                {path: 'comment',meta:{name:'论坛管理'} , component: ()=> import('../views/comment.vue'),},
                {path: 'lunbo',meta:{name:'轮播图管理'} , component: ()=> import('../views/lunbo.vue'),},
                {path: 'adminperson',meta:{name:'个人中心'} , component: ()=> import('../views/AdminPerson.vue'),},
                {path: 'updatepassword',meta:{name:'修改密码'} , component: ()=> import('../views/UpdatePassword.vue'),},
                {path: 'sports',meta:{name:'比赛管理'} , component: ()=> import('../views/Sports.vue'),},
                {path: 'instrument',meta:{name:'仪器管理'} , component: ()=> import('../views/Instrument.vue'),},
                {path: 'category',meta:{name:'类型管理'} , component: ()=> import('../views/Category.vue'),},
                {path: 'sportsreserve',meta:{name:'比赛预约'} , component: ()=> import('../views/SportsReserve.vue'),},
                {path: 'instrumentreserve',meta:{name:'仪器预约'} , component: ()=> import('../views/InstrumentReserve.vue'),},
                {path: 'suggestionA',meta:{name:'反馈与建议'} , component: ()=> import('../views/SuggestionA.vue'),},
            ]
        },
        {
            path: '/front',
            component: () => import('../views/Front.vue'),
            children: [
                {path: 'fhome', meta: { name: '首页' }, component: () => import('../views/FHome.vue')},
                {path: 'instrumentList', meta: { name: '仪器列表' }, component: () => import('../views/InstrumentList.vue')},
                // 修改这里，让 instrumentListDetails 支持接收 instrumentId 参数
                {path: 'instrumentListDetails/:instrumentId', meta: { name: '仪器详情' }, component: () => import('../views/InstrumentListDetails.vue')},
                {path: 'sportsList', meta: { name: '比赛列表' }, component: () => import('../views/SportsList.vue')},
                // 修改这里，让 sportsListDetails 支持接收 sportsId 参数
                {path: 'sportsListDetails/:sportsId', meta: { name: '比赛详情' }, component: () => import('../views/SportsListDetails.vue')},
                {path: 'suggestion', meta: { name: '反馈与建议' }, component: () => import('../views/Suggestion.vue')},
                {path: 'instrumentR', meta: { name: '仪器预约' }, component: () => import('../views/InstrumentR.vue')},
                {path: 'sportsR', meta: { name: '比赛预约' }, component: () => import('../views/SportsR.vue')},
                {path: 'userperson',meta:{name:'个人中心'} , component: ()=> import('../views/UserPerson.vue'),},
                {path: 'mysuggestion',meta:{name:'我的反馈'} , component: ()=> import('../views/MySuggestion.vue'),},
                {path: 'updatepassword',meta:{name:'修改密码'} , component: ()=> import('../views/UpdatePassword.vue'),},
            ]
        },
        {path: '/front/introductionDetail', component: () => import('../views/IntroductionDetail.vue')},
        {path: '/front/lunboDetail', component: () => import('../views/LunboDetail.vue')},
        {path: '/front/comment/:userId', meta: { name: '帖子投稿' }, component: () => import('../views/CommentUpload.vue')},
        {path: '/notFound', component: ()=> import('../views/404.vue'),},
        {path: '/notFound', component: ()=> import('../views/404.vue'),},
        {path: '/login', component: ()=> import('../views/Login.vue'),},
        {path: '/register', component: ()=> import('../views/Register.vue'),},
        {path: '/getuerid', component: ()=> import('../views/GetUserId.vue'),},
        {path: '/test', component: ()=> import('../views/Test.vue'),},
        { path: '/:pathMatch(.*)', redirect: '/notFound' }
    ],

})

export default router