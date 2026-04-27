import { createArticleApi } from "./api.js";
import {
    initMarkdownEditor,
    setButtonLoading,
    validateArticleForm
} from "./common.js";

async function initAddPage() {
    const titleInput = document.getElementById("articleTitle");
    const saveBtn = document.getElementById("saveBtn");
    const hint = document.getElementById("formHint");
    const vditor = await initMarkdownEditor({
        containerId: "vditor-editor",
        initialValue: ""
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
            const res = await createArticleApi({ title, content });
            if (res.code !== 0) {
                throw new Error(res.msg || "新增失败");
            }
            alert("新增成功");
            window.location.href = "/list";
        } catch (error) {
            console.error(error);
            if (hint) hint.textContent = error.message || "新增失败，请重试";
        } finally {
            setButtonLoading(saveBtn, false);
        }
    });
}

window.addEventListener("DOMContentLoaded", () => {
    initAddPage().catch((e) => console.error(e));
});