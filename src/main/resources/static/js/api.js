/**
 * 通用请求封装
 * @param {string} url 请求地址
 * @param {RequestInit} options
 * RequestInit为请求选项对象，可以返回method，headers，body，mode，credentials，cache，signal，通常默认为空对象
 * @returns {Promise<any>} ts类型注解，表示返回一个Promise，解析值为any类型(js会无视ts语法)
 */
async function requestJSON(url, options = {}) {
    try {
// async代表是一个异步函数，返回Promise，options接收RequestInit类型的选项，这里默认值为空
    const response = await fetch(url, {
// await等待fetch返回Promise，解析为Response对象
        headers: {
            "Content-Type": "application/json",// 接受json格式的文本并且要求js按照json的方式解析
            ...(options.headers || {})
// options.headers是调用函数时传进来的自定义请求头
// ...为js中的扩展运算符,将options.headers展开，将其属性(键值对)逐个复制并合并到当前父对象中(也就是这里的headers中)
        },
        ...options // 包含请求方式等关键属性。内部扩展运算符必须要有外部的扩展运算符配合
    });

    const data = await response.json().catch(() => ({}));
// await等待json()解析响应体为JSON，如果失败就兜底走catch，防止崩溃

    if (!response.ok) {
// 如果请求码不是200-299就不ok
        throw new Error(data.msg || `请求失败: ${response.status}`);
    }
    return data;
} catch(error){
        console.error(`请求失败: ${url}`, error);
        throw error;  // 继续抛出，让调用者处理
}
}

/**
 * 列表查询
 */
export async function fetchArticles(params = {}) {
// export意为可以导出为import供其他文件使用，params默认为空，在函数内部解构出page/size等参数
    const { page = 1, size = 8, categoryId = "", keyword = "" } = params;
    // categoryId直接传字符可能后端无法转换为数据库里的id，可以优化为传id或者字符串
    const finalCategoryId = (categoryId === undefined || categoryId === null) ? '' : categoryId;

    // 结构params对象，以及写出默认值供无值传入时使用
    let url = `/api/articles?page=${page}&size=${size}`;
    if (finalCategoryId) url += `&categoryId=${finalCategoryId}`;
    if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;

    return requestJSON(url, { method: "GET" });
// 调用前文的通用请求，返回Promise
}

/**
 * 查询文章详情
 */
export async function fetchArticleApi(id) {
    return requestJSON(`/api/articles/${id}`, { method: "GET" });
}

/**
 * 新增文章 POST
 */
export async function createArticleApi(payload) {
    return requestJSON("/api/articles", {
        method: "POST",
        body: JSON.stringify(payload)
        // JSON.stringify可以将JS对象转换为JSON字符串，能够处理数组、对象、字符串、数字、布尔值和 null
    });
}

/**
 * 修改文章 PUT
 */
export async function updateArticleApi(id, payload) {
    return requestJSON(`/api/articles/${id}`, {
        method: "PUT",
        body: JSON.stringify(payload)
    });
}

/**
 * 用户注册 POST
 */
export async function registerApi(payload) {
    return requestJSON("/api/register", {
        method: "POST",
        body: JSON.stringify(payload)
    });
}

/**
 * 获取分类的api
 * @returns {Promise<any>}
 */
export async function fetchCategoriesApi(){
    const response = await fetch('api/categories');
    if(!response) throw new Error('获取分类失败');
    const result = await response.json();
    return result.data || result;
}

export async function silentHeartBeatApi(){

    const TWENTY_MINUTES = 20 * 60 * 1000;

    const silentHeartBeatApi = setInterval(async () => {
        try{

            const response = await fetch('/api/heartbeat');
            console.log("正在发送心跳包，刷新session>>>");
            if (!response.ok){
                console.warn("心跳包状态异常");
                return;
            }
            console.log("连接正常，静默续期session");

        }catch(error){
            console.log("心跳包发送失败，重新连接");
            setInterval(async ()=> {
                const response = await fetch('/api/heartbeat');
                if(!response.ok){
                    console.warn("session已失效，停止心跳并引导登录");
                    clearInterval(silentHeartBeatApi);
                    return;
                }
            })
        }
    },TWENTY_MINUTES)
}