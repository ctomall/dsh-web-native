# Chat 更多菜单「反馈」动作（v0.88.0）

- 之前 Chat 更多菜单「反馈」行只是 onDismiss。
- 现在用 Intent(ACTION_VIEW, Uri.parse("https://github.com/ctomall/dsh-web-native/issues")) + FLAG_ACTIVITY_NEW_TASK 打开系统浏览器；成功 log `DshFeedback: opened feedback page`，失败 log warning + Toast「无法打开反馈页面」，再 onDismiss。
- 真机：Chat 更多操作→uiautomator「反馈」bounds [702,712][1104,772] → 点击 → log opened feedback page；随后 topResumedActivity 为 com.android.chrome/.../FirstRunActivity（Chrome 首次启动向导，未完成登录/首次运行；按返回回 MainActivity，原 app 恢复前台）。
- 28 单测 + assembleDebug 成功。
- 限制：反馈地址是 **本原生复刻仓库的 GitHub Issues**，不是 DSH 官方内置反馈渠道；不是应用内页面；测试环境 Chrome 首启向导挡住，未验证 issue 页面真正加载；没有网络/空 handler 之外更细的错误 UI。
