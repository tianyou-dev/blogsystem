
/**
 * 渲染列表文章卡片，forEach 遍历就可以用一个模板渲染出所有的数据
 * @param item
 * @returns {string}
 */
export function renderArticlesIPage(item) {
    // 这里的item.updateTime引用的是后端数据返回到item里，从item里引用的数据库字段
    const showUpdate = item.updateTime && item.updateTime !== item.createTime;

    return`
       <article class="post-card" data-url="/detail/${item.id || '#'}">
           <div class="post-content">
           <h2 class="post-title">
                   ${item.title || 'No Title'}
           </h2>

           <div class="post-meta">
               <time datetime="${item.createTime}">
                   Create at ${formatTimestamp(item.createTime) || 'none'}
               </time>
               ${showUpdate ?`
                <time datetime="${item.updateTime}" class="time-updated">
                    Updated at ${formatTimestamp(item.updateTime) || 'none'}
                </time>
                ` : ''}
               <span class="views">
                   Views: ${item.views ? (item.views >= 1000 ? (item.views / 1000).toFixed(1) + 'k' : item.views) : 0}
               </span>
           </div>

           <p class="post-excerpt">${item.excerpt || 'no excerpt'}</p>
           </div>
       </article>
        `
}

/**
 * 详情页的 js 渲染逻辑
 * @param article
 * @returns {string}
 */
export function renderArticleDetail(article){
    const showUpdate = article.updateTime && article.updateTime !== article.createTime;

    return `
            <h1 class="article-title">${article.title || 'No Title'}</h1>
            <div class="detail-meta">
                <time datetime="${article.createTime}">Creat at ${formatTimestamp(article.createTime) || 'none'}</time>
                ${showUpdate ?`
                <time datetime="${article.updateTime}" class="time-updated">
                   Update at ${formatTimestamp(article.updateTime)}</time>
                ` : ''}
                <span class="views">
                    • Views ${article.views ? (article.views >= 1000 ? (article.views / 1000).toFixed(1) + 'k' : article.views) : 0}
                </span>
            </div>

            <div id="vditor-preview"></div>
            <div id="formHint" class="hint"></div>
        `
}

/**
 * e：代表 event（事件对象）。如果你在函数里看到 e，99% 的概率它就是点击、滑动这些动作的数据。
 * i：代表 index（索引）。循环里的老常客。
 * v 或 item：代表 value（数组里的当前值）。
 * 采用事件委托模式初始化文章列表的点击监听(在 fetch 刷新了局部内容下点击事件依旧存活)
 * 原理是DOM的生存周期：fetch 拿着新数据刷新局部页面时，原本标签的绑定的点击事件一样会消失，由于父容器不变，绑定到父容器即可实现点击事件的长生不老
 */
/*
querySelectorAll 搜索所有 class 为 .post-card 的元素，然后 forEach 遍历
为每个卡片都加上点击事件监听
从卡片的 url 取出链接 (在 map 之后 url 已经拼出来了，直接拿就行)
如果有 url 且不为无效链接则执行 window.location.href = url;调转链接
function bindCardClick() {
    document.querySelectorAll('.post-card').forEach(card => {
        card.addEventListener('click', e => {
            if(e.target.tagName !== 'A'){
                const url = card.dataset.url;
                if(url && url !== '#'){
                    window.location.href = url;
                }
            }
        })
    })
}
 */
export function bindCardClick(){
    const postsContainer = document.getElementById('posts');
    if (!postsContainer){ // 判空
        return;
    }
    postsContainer.addEventListener('click', (event) => {
        const articleCard = event.target.closest('.post-card'); // 寻找点击点的向上的最近的卡片元素
        if(!articleCard){ // 判空
            return;
        }
        if(event.target.tagName === 'A'){ // 如果点击的是链接，就把控制权交给<a>标签原来的跳转逻辑
            return;
        }
        const targetUrl = articleCard.dataset.url; // 获取自定义属性的 url
        if(targetUrl && targetUrl !== '#'){
            window.location.href = targetUrl;
        }
    })
}

/**
 * 处理分类的函数
 * @param onCategorySelect
 * @param categories
 */
export function initCategoryDropdown(onCategorySelect, categories){
    const dropDown = document.querySelector('.category-dropdown');
    const tag = document.getElementById('current-category');
    const list = document.querySelector('.category-list');
    /* 动态渲染分类列表
    const list = document.querySelector('.category-list');
    if(!list) return;
    // 1. 先准备一个“全部”选项
    const allOption = `<span class="category-item" data-id="">全部</span>`;
    // 2. 将后端数据 map 成 HTML 字符串
    const categoryOptions = categories.map(cat =>
        `<span class="category-item" data-id="${cat.id}">${cat.categoryName}</span>`
    ).join('');
    // 3. 填充进容器
    list.innerHTML = allOption + categoryOptions;
    */
    // 防御性编程：预防反复绑定导致的性能雪崩
    if(tag.dataset.initialized) return;
    tag.dataset.initialized = "true";

    if(!dropDown || !tag || !list){
        console.warn('未找到分类元素');
        return;
    }
    // 点击标签展开收起
    tag.addEventListener('click', event => {
        event.stopPropagation();// 防止事件冒泡到document
        list.classList.toggle('hidden');
    })
    // 点击分类的相关动作
    list.addEventListener('click', event => {
        if(event.target.classList.contains('category-item')) {
            const categoryId = event.target.dataset.id || '';
            const categoryName = event.target.textContent.trim();

            tag.textContent = categoryName;
            list.classList.add('hidden');

            // 通知外部分类改变
            if(onCategorySelect){
                onCategorySelect(categoryId);
            }
        }
    })
    // 点击外部收起下拉菜单
    document.addEventListener('click', (event) => {
        if(!dropDown.contains(event.target)){
            list.classList.add('hidden');
        }
    })
}
/**
 * 动态渲染分类下拉列表
 * @param {Array} categories 后端传来的分类数组 [{id: 1, categoryName: 'Java'}, ...]
 */
 export function renderCategoryList(categories) {
    const listContainer = document.querySelector('.category-list');
    if (!listContainer) return;

    // 1. 先准备一个“全部”选项
    const allOption = `<span class="category-item" data-id="">Default</span>`;

    // 2. 将后端数据 map 成 HTML 字符串
    const categoryOptions = (categories || []).map(cat => {
        const id = cat.categoryId ?? cat.id ?? '';
        const name = cat.categoryName ?? cat.name ?? '未命名分类';
        return `<span class="category-item" data-id="${id}">${name}</span>`
    }).join('');

    // 3. 填充进容器
    listContainer.innerHTML = allOption + categoryOptions;
}


/** innerText 获取的是被加工过的文本，textContent 无论文本有什么样式它都只返回文本最初的样子
 * 更新 pagination 的 UI，通过参数传入数据
 */
export function renderPaginationUI(currentPage, hasMore) {
    const pageDisplay = document.getElementById('currentPage');
    const prevBtn = document.getElementById('prevPage');
    const nextBtn = document.getElementById('nextPage');

    if(pageDisplay) {pageDisplay.textContent = currentPage}
    if(prevBtn) {prevBtn.disabled = currentPage === 1}
    if(nextBtn) {nextBtn.disabled = !hasMore}// 满页了表示还有
    }
export function initPaginationEvents(onPageChange){
    if(typeof onPageChange !== "function"){
        return;
    }
    const prevBtn = document.getElementById('prevPage');
    const nextBtn = document.getElementById('nextPage');

    prevBtn?.addEventListener('click', event => onPageChange(-1));
    nextBtn?.addEventListener('click', event => onPageChange(1));
}

/**
 * 通过 Date 将毫秒时间戳转换为时间的 js
 * @param timeStamp
 * @returns {string}
 */
export function formatTimestamp(timeStamp) {
    if(!timeStamp) {
        return '未知日期';
    }
    const date = new Date(timeStamp);
    if(isNaN(date.getTime())){
        return '日期格式错误';
    }
    return date.toLocaleDateString('en', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    })
}

/**
 * 初始化 Vditor（左编辑 + 右预览）
 * @param {Object} options
 * @param {string} options.containerId
 * @param {string} options.initialValue
 * @returns {Promise<any>}
 */// 调用时没指定containerId 则默认id为等号后面的vditor-editor
export function initMarkdownEditor({ containerId = "vditor-editor", initialValue = "" } = {}) {
    // vditor的初始化是异步的，等加载好了调用 resolve(vditor) 通知浏览器vditor准备完毕
    return new Promise((resolve) => {
        const vditor = new Vditor(containerId, {
            height: 560,
            mode: "sv", // sv: 左侧编辑 + 右侧预览
            value: initialValue,
            cache: { enable: false },
            preview: {
                delay: 150,
                mode: "both"
            },
            toolbar: [
                "emoji", "headings", "bold", "italic", "strike", "|",
                "list", "ordered-list", "check", "quote", "line", "|",
                "code", "inline-code", "table", "link", "|",
                "undo", "redo", "|",
                "edit-mode", "preview", "fullscreen"
            ],
            // after表示vditor初始化之后的回调，意为所有东西都准备好了，可以使用vditor了
            after() {
                // 在after里回调调用resolve，把初始化好的vditor对象传给调用者
                resolve(vditor);
            }
        });
    });
}

/**
 * 从地址栏提取文章 ID
 * 支持：
 * - /article/edit-article.html?id=123
 * - /api/articles/123 这种路径末尾 id
 */
export function getArticleIdFromLocation() {
    const queryId = new URLSearchParams(window.location.search).get("id");
    if (queryId) return queryId;

    const last = window.location.pathname.split("/").pop();
    if (last && /^\d+$/.test(last)) return last;

    return "";
}

/**
 * 统一按钮加载态
 */
export function setButtonLoading(button, loading, loadingText = "提交中...") {
    if (!button) return;
    if (loading) {
        button.dataset.originText = button.textContent;
        button.disabled = true;
        button.textContent = loadingText;
    } else {
        button.disabled = false;
        button.textContent = button.dataset.originText || "提交";
    }
}

/**
 * 简单校验标题和内容
 */
export function validateArticleForm(title, content) {
    if (!title || !title.trim()) return "标题不能为空";
    if (!content || !content.trim()) return "内容不能为空";
    return "";
}

/**
 * 删除文章的 js函数
 * @param id
 * @param baseUrl
 */
export async function doDelete(id, baseUrl = "/api/articles/{id}"){
    // 防御1：id合法性判断
    if(!id || isNaN(id) || id <= 0){
        alert("文章 ID 无效，请刷新重试");
        return;
    }
    // 防御2：删除确认
    if(!confirm(`确定要删除文章吗？\n此操作不可恢复！`)){
        return;
    }
    // 防御3：防止重复点击
    const btn = event?.currentTarget;
    if(btn){
        btn.disabled = true;
        btn.textContent = "删除中···"
    }
    try {
        const response = await fetch(`${baseUrl}${id}`, {
            method: "DELETE",
            headers: {
                "Content-Type": "application/json"
            }
        })

        if(!response.ok){
            throw new Error(`删除失败: ${response.status}`);
        }

        const data = await response.json();

        if(data.code === 0){
            alert("删除成功");
            window.location.href = "/list";
            // location.reload();  // 简单刷新整页
        }else {
            alert("删除失败：" + (data.msg || "未知错误"));
        }
    }catch (error){
        console.error("删除错误:", error);
        alert("网络错误，请重试");
    }finally {
        if (btn) {
            btn.disabled = false;
            btn.textContent = "删除";
        }
    }
    // if (confirm("确定要删除吗?")){
    //     // 在 JS 中：通过 document.getElementById('deleteForm') 抓取deleteForm
    //     const form = document.getElementById("articleDeleteForm");
    //     // 动态设置表单的提交地址
    //     form.action = deleteUrl + id;
    //     console.log("最终提交的路径是: " + form.action); // 调试利器：在控制台打印看看对不对
    //     // 提交表单,发送POST请求
    //     form.submit();
    // }
}

