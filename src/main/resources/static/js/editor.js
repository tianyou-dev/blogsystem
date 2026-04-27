import {
    fetchArticleApi,
    updateArticleApi,
    silentHeartBeatApi
} from "./api.js";
import {
    initMarkdownEditor,
    getArticleIdFromLocation,
    setButtonLoading,
    validateArticleForm
} from "./common.js";

async function initEditorPage() {
    const titleInput = document.getElementById("articleTitle");
    const saveBtn = document.getElementById("saveBtn");
    const hint = document.getElementById("formHint");

    const articleId = getArticleIdFromLocation();
    console.log(articleId);
    if (!articleId) {
        if (hint) hint.textContent = "缺少文章 ID";
        return;
    }

    const detailRes = await fetchArticleApi(articleId);
    if (detailRes.code !== 0 || !detailRes.data) {
        if (hint) hint.textContent = detailRes.msg || "文章不存在";
        return;
    }

    const article = detailRes.data;
    if (titleInput) titleInput.value = article.title || "";

    const vditor = await initMarkdownEditor({
        containerId: "vditor-editor",
        initialValue: article.content || ""
    });

    saveBtn?.addEventListener("click", async () => {
        const title = (titleInput?.value || "").trim();
        const content = (vditor.getValue() || "").trim();
        const err = validateArticleForm(title, content);

        if (err) {
            if (hint) hint.textContent = err;
            return;
        }

        try {
            if (hint) hint.textContent = "";
            setButtonLoading(saveBtn, true, "保存中...");

            const res = await updateArticleApi(articleId, { title, content });
            if (res.code !== 0) {
                throw new Error(res.msg || "更新失败");
            }

            alert("修改成功");
            window.location.href = `/detail/${articleId}`;
        } catch (error) {
            console.error(error);
            if (hint) hint.textContent = error.message || "修改失败，请重试";
        } finally {
            setButtonLoading(saveBtn, false);
        }
    });
}

window.addEventListener("DOMContentLoaded", () => {
    initEditorPage().catch((e) => console.error(e));
});
silentHeartBeatApi();