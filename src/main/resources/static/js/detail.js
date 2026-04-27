import {
    renderArticleDetail,
    getArticleIdFromLocation, doDelete
} from "./common.js";
import {
    fetchArticleApi,
    silentHeartBeatApi
} from "./api.js";

async function initDetailPage({ containerId = "vditor-preview", initialValue = "" } = {}) {
    const container = document.getElementById('article-detail');
    const hint = document.getElementById("formHint");
    // window.location.search 是网址上的字符串
    // new URLSearchParams 把查询字符串转为方便操作的对象(类似Map)，然后用.get(key)key在这里也就是id取值
    // window.location.pathname 是 RESTful 路径的取 id 方法
    // .split('/')把路径按照'/'切成数组，.pop()取出最后一个元素也就是 id 的值
    /*
    const articleId = new URLSearchParams(window.location.search).get('id')
        || window.location.pathname.split('/').pop();
    // 判空保护
    if(!articleId || articleId === 'detail.html'){
        container.innerHTML = `<div class="info">无效的文章 ID</div>`;
        return;
    }
     */
    const articleId = getArticleIdFromLocation();
    console.log(articleId);
    if (!articleId){
        if (hint) hint.textContent = "缺少文章 ID";
        container.innerHTML = '<p>缺少文章 ID</p>';
        return;
    }
    // 开始拼接 js
    try {
        container.innerHTML = `<div class="loading">加载中...</div>`;
        // 调用 api.js 的异步函数并等待结果
        const result = await fetchArticleApi(articleId);
        console.log(result);
        if (result.code !== 0 || !result.data) {
            if (hint) hint.textContent = result.msg || "文章不存在";
            container.innerHTML = `<div class="error">文章不存在或已被删除</div>`;
            return;
        }

        const article = result.data;
        // 先渲染基本结构（标题、meta、预览容器）
        container.innerHTML = renderArticleDetail(article);
        // 设置初始内容（文章正文）vditor.setValue(article.content || '暂无内容');

        // 动态获取id便于跳转到修改页面，在innerHTML后面确保页面生成后拿到id，不然拿到的为空则无法跳转
        // 因为数据是 fetch 异步回来的，所以所有的绑定逻辑都必须放在 await 之后
        const editBtn = document.getElementById('editArticleBtn');
        if (editBtn) {
            editBtn.onclick = () => {
                window.location.href = `/edit/${articleId}`;
                // 这个操作期待的是字符串，doDelete返回的是一个Promise对象，所以不能通用
            }
        }
        const deleteBtn = document.getElementById('delete-btn');
        if (deleteBtn) {
            // 直接绑定点击事件
            deleteBtn.onclick = async () => {
                // 直接调用写好的公共删除函数
                await doDelete(articleId, '/api/articles/');
            };
        }

        // 只是浏览，不需要沉重的编辑器
        const previewElement = document.getElementById('vditor-preview');
        if (previewElement) {
            await Vditor.preview(previewElement, article.content || "暂无内容", {
                mode: "dark", // 深色主题

                anchor: 1,// 为标题添加锚点

            })
        }

    } catch (error) {
        console.error('详情加载失败:', error);
        if (hint) hint.textContent = error.message || "加载失败，请检查网络";
        container.innerHTML = `<div class="error">加载失败，请检查网络</div>`;
    }
}

initDetailPage();
silentHeartBeatApi();