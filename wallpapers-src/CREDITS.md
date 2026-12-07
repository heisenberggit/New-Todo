# 新增壁纸素材来源

全部图片来自 **Picsum Photos**（图源 Unsplash），遵循 **Unsplash License**：可免费用于商业与非商业用途，无需署名（不得转售原图、不得用原始照片搭建同类图库服务）。

处理：居中裁剪 + LANCZOS 缩放到 2560×1600，JPG / sRGB，单张压到 120–750KB，另生成 480×300 面板缩略图。

| # | 资源名 | 主题 | 来源 |
|---|---|---|---|
| 1 | photo_w01 | 雾湖 | https://picsum.photos/id/913/ |
| 2 | photo_w02 | 深海平线 | https://picsum.photos/id/774/ |
| 3 | photo_w03 | 碧海 | https://picsum.photos/id/970/ |
| 4 | photo_w04 | 浪纹 | https://picsum.photos/id/1038/ |
| 5 | photo_w05 | 海蚀洞 | https://picsum.photos/id/871/ |
| 6 | photo_w06 | 悬崖海岸 | https://picsum.photos/id/1050/ |
| 7 | photo_w07 | 落日栈桥 | https://picsum.photos/id/270/ |
| 8 | photo_w08 | 暮色海平 | https://picsum.photos/id/213/ |
| 9 | photo_w09 | 红沙丘 | https://picsum.photos/id/247/ |
| 10 | photo_w10 | 湿地 | https://picsum.photos/id/933/ |
| 11 | photo_w11 | 荒漠公路 | https://picsum.photos/id/314/ |
| 12 | photo_w12 | 浅滩 | https://picsum.photos/id/796/ |
| 13 | photo_w13 | 雪山 | https://picsum.photos/id/684/ |
| 14 | photo_w14 | 湖畔云山 | https://picsum.photos/id/980/ |
| 15 | photo_w15 | 浪花 | https://picsum.photos/id/846/ |
| 16 | photo_w16 | 远山雾 | https://picsum.photos/id/830/ |
| 17 | photo_w17 | 峡湾 | https://picsum.photos/id/507/ |
| 18 | photo_w18 | 云山 | https://picsum.photos/id/54/ |
| 19 | photo_w19 | 雪谷 | https://picsum.photos/id/29/ |
| 20 | photo_w20 | 云雾林 | https://picsum.photos/id/406/ |
| 21 | photo_w21 | 竹林 | https://picsum.photos/id/844/ |
| 22 | photo_w22 | 露叶 | https://picsum.photos/id/159/ |
| 23 | photo_w23 | 芦苇原野 | https://picsum.photos/id/112/ |
| 24 | photo_w24 | 麦浪 | https://picsum.photos/id/107/ |
| 25 | photo_w25 | 草原云影 | https://picsum.photos/id/542/ |
| 26 | photo_w26 | 彩流 | https://picsum.photos/id/1002/ |
| 27 | photo_w27 | 水纹 | https://picsum.photos/id/384/ |
| 28 | photo_w28 | 荒野 | https://picsum.photos/id/219/ |
| 29 | photo_w29 | 峡江 | https://picsum.photos/id/1015/ |
| 30 | photo_w30 | 火烧云 | https://picsum.photos/id/705/ |

原始 9 张（photo_beach / desert / fern / field / gradient / lighthouse / safari / sea / tv_tower）为项目既有素材，未改动。

## 应用图标

默认图标为项目自绘的绿色圆角勾选图形，源文件 `todo-v7-transparent.png`（1024×1024，透明底），
由 `make_icons.py` 生成各平台规格：

- `shared/src/commonMain/composeResources/drawable/app_icon.png`（512×512）
- `android/src/androidMain/res/drawable/ic_launcher.png`（512×512）
- `desktop/src/desktopMain/resources/icon.ico`（16/32/48/64/128/256）

无第三方权利主张。

## 已移除的第三方素材（2026-12-01）

原先随 Microsoft To Do 客户端附带的 9 张背景图已移出仓库，共 18 个文件（9 张原图 + 9 张缩略图）：

`photo_beach` / `photo_desert` / `photo_fern` / `photo_field` / `photo_gradient` /
`photo_lighthouse` / `photo_safari` / `photo_sea` / `photo_tv_tower`

原因：版权归属不明（很可能属 Microsoft 或其授权摄影师），公开分发存在侵权风险。

备份保留在开发者本机，未纳入本仓库。

代码中保留了旧 id → 新图的迁移映射（`backgroundAliases`），
已有数据库里存着旧背景 id 的清单会自动落到主题最接近的新图，不会突然变回纯色。
