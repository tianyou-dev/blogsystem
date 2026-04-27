import {fetchArticles,
    fetchCategoriesApi,
    silentHeartBeatApi
} from "./api.js";
import {
    renderArticlesIPage,
    bindCardClick,
    renderPaginationUI,
    initPaginationEvents,
    initCategoryDropdown,
    renderCategoryList
} from "./common.js";

let currentPage = 1;
const listSize = 8;
let listCategory = '';
let listKeyword = '';
let totalPages = 1;

async function loadArticles(page = 1){
    currentPage = page;
    const data = await fetchArticles({
        page,
        size: listSize,
        categoryId: listCategory,
        keyword: listKeyword
    });
    console.log(listCategory);
    const pageData = data?.data || {};
    const items = data.data.records || data.data || [];// 多用几种方式获取 data 兜底
    const container = document.getElementById('posts');

    if(!container) {
        return;
    }
    container.innerHTML = items.length === 0
        ? `<div class="loading">暂无文章</div>`
        : items.map(renderArticlesIPage).join('');

    console.log(items,container)


// 分页功能
    const current = Number(pageData.current || currentPage);
    const pages = Number(pageData.pages || 1);
    totalPages = pages;

    const hasMore = current < pages;
    renderPaginationUI(current, hasMore);// 不需要每次翻页都重新渲染，反复渲染分页按钮会导致性能下降

    bindCardClick();
}

// 搜索功能
const keywordInput = document.getElementById('keywordInput');
const searchBtn = document.getElementById('searchBtn');
if(!keywordInput || ! searchBtn){
    console.log('搜索框元素未找到，搜索功能不可用');
}

// 按Enter触发搜索
keywordInput.addEventListener('keypress', event => {
    if(event.key === 'Enter'){
        event.preventDefault();// 防止表单提交
        searchBtn.click();// 模拟前面的点击按钮
    }
})
searchBtn.addEventListener('click', event => {
    const keyword = keywordInput.value.trim();// 取值并且去空格
    if(!keyword){// 如果输入为空就重置
        listKeyword = '';
        loadArticles(1);// 尝试回到列表
        return;
    }
    listKeyword = keyword;// 更新全局状态
    loadArticles(1);// 带着关键词重新加载第一页
})

// 分类菜单
async function initPage() {
    // 1. 先拿分类数据并渲染
    try {
        const categories = await fetchCategoriesApi();
        renderCategoryList(categories);
    }catch(e){
        console.warn("分类加载失败，使用静态列表", e);
    }
    // 2. 初始化下拉点击逻辑（这时候列表已经渲染好了，能抓到 data-id 了）
    initCategoryDropdown((categoryId) => {
        listCategory = categoryId;
        loadArticles(1);
    })
    loadArticles(1);
}
/*
initCategoryDropdown((categoryId) =>  {
    listCategory = categoryId;
    currentPage = 1;// 重回第一页
    loadArticles(1);
});
 */

// 调用时需要传一个匿名函数
initPaginationEvents((direction) => {
    const next = currentPage +direction;
    if(next < 1 || next > totalPages){
        return;
    }
    // 这个匿名函数就是 common.js 里的 onPageChange，direction 就是 common.js 传回来的 -1或者1
    loadArticles(next);
});

loadArticles(1);
initPage();
silentHeartBeatApi();