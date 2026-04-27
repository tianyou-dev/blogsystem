import { registerApi } from "./api.js";

function setHint(message = "", isError = true) {
    const hintEl = document.getElementById("registerHint");
    if (!hintEl) return;
    hintEl.textContent = message;
    hintEl.style.color = isError ? "#ef4444" : "#22c55e";
}

function setSubmitLoading(button, loading) {
    if (!button) return;
    button.disabled = loading;
    button.textContent = loading ? "注册中..." : "注册";
}

function buildPayload(form) {
    const username = (form.username?.value || "").trim();
    const email = (form.email?.value || "").trim();
    const password = form.password?.value || "";
    const confirmPassword = form.confirmPassword?.value || "";

    if (!username) throw new Error("用户名不能为空");
    if (!email) throw new Error("邮箱不能为空");
    if (password.length < 6) throw new Error("密码至少 6 位");
    if (password !== confirmPassword) throw new Error("两次输入的密码不一致");

    return {
        userName: username,
        email,
        passwordHash: password
    };
}

function bindRegisterForm() {
    const form = document.querySelector(".auth-form");
    const submitBtn = form?.querySelector('button[type="submit"]');
    if (!form) return;

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        setHint("");
        try {
            setSubmitLoading(submitBtn, true);
            const payload = buildPayload(form);
            const res = await registerApi(payload);
            if (res?.code !== 0) {
                throw new Error(res?.msg || "注册失败");
            }
            setHint("注册成功，正在跳转到登录页...", false);
            setTimeout(() => {
                window.location.href = "/login";
            }, 800);
        } catch (error) {
            console.error("注册失败:", error);
            setHint(error?.message || "注册失败，请稍后重试");
        } finally {
            setSubmitLoading(submitBtn, false);
        }
    });
}

window.addEventListener("DOMContentLoaded", bindRegisterForm);
