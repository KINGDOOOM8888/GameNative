# 远程公告功能

应用启动进入主界面时会读取本仓库的 `remote-announcement.json`。修改该 JSON 文件即可更新公告，不需要重新发布 APK。

## 配置字段

- `enabled`：`true` 显示公告，`false` 关闭公告。
- `id`：每条新公告使用不同 ID。
- `title`：弹窗标题。
- `content`：公告正文，使用 `\\n` 换行。
- `buttonText` 和 `buttonUrl`：可选操作按钮，只接受 HTTPS 地址；URL 留空时不显示按钮。
- `dismissText`：关闭按钮文字。
- `showOnce`：`true` 时每台设备对同一个公告 ID 只显示一次；`false` 时每次启动都显示。

## 发布或更新公告

1. 在 GitHub 的 `master` 分支打开 `remote-announcement.json`。
2. 点击编辑，修改 JSON 内容并保持格式正确。
3. 提交更改。已安装的应用下次启动时会读取新配置。

当前配置是一条启用的功能测试公告。正式使用前可替换标题和正文；关闭公告只需将 `enabled` 改为 `false`。
