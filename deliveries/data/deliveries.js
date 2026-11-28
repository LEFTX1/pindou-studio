window.PINDOU_DELIVERIES = [
  {
    "id": "v1.3.0",
    "version": "v1.3.0",
    "build": 11,
    "date": "2026-11-29 01:03",
    "title": "演播室高光眸子 · 默认保留背景 · Tarjan 防断加固 · 1:1 A4 PDF",
    "commit": "8ab317d",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.0",
    "apkInfo": "4,411,357 bytes · SHA-256 d519e5fc...3c6264 · Release Verified",
    "pdfUrl": "assets/v1.3.0/sample_1to1_a4_board.pdf",
    "directions": [
      "将默认转图模式从「异形抠图」切回「原图精修（保留完整背景）」，彻底解决纸箱/环境背景无故被抠没的体验问题；同时在「异形抠图」下新增可选开关「深度去底（只留萌宠/纯主体）」。",
      "改为先在 512px 原图提亮并用「成对眼部几何 + 亮环防误判」精准定位双眸，再写回纯黑 H7 瞳孔与 H1 眼神光点缀，彻底告别低分下采样导致的红褐泥眼与十字纽扣眼。",
      "补齐核心拼豆实用工具链：Tarjan 图论防断裂体检与一键 H2 半透豆加固、沉浸式跟拼 RLE 行播报、胶带反面镜像、单指滑涂、0~100% 熨烫火候实时预览、CIEDE2000 Top-4 缺豆平替及 1:1 真实物理尺寸 A4 打印垫板 PDF。"
    ],
    "comparisons": [
      {
        "title": "紧裁纸箱白猫 · 52×29 格（核心回归痛点修复）",
        "tag": "背景保留 & 眼睛重构",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.2.7/before_crop_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.2.7 · 背景全丢 + 红褐泥眼)",
        "afterImg": "assets/v1.3.0/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.0 默认原图精修 · 保背景 + H7/H1 高光眼)",
        "altAfterImg": "assets/v1.3.0/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (可选：异形抠图 + 深度去底纯猫贴纸)",
        "note": "对比极其直观：v1.2.7 将纸箱与磁砖全部挖空成透明格子，右眼退化成暗红棕方块；v1.3.0 默认完整还原纸箱与地面，且双眼点出干净的 H7+H1 眼神光。若用户就是想要悬浮贴纸，开启「深度去底」也能稳定只留净白猫。"
      },
      {
        "title": "完整纸箱白猫 · 52×51 格（全景构图）",
        "tag": "眼睛高光增强",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.2.7/before_full_box_cat_fusion.png",
        "beforeLabel": "更新前 (v1.2.6 原图融合 · 眼睛仅有零星灰黑点)",
        "afterImg": "assets/v1.3.0/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.0 · 白毛提亮 + 高光黑眸)",
        "altAfterImg": "assets/v1.2.7/before_full_box_cat_cutout.png",
        "altAfterLabel": "参考：v1.2.7 保留纸箱全图抠底旧版",
        "note": "同框全景对比下，v1.3.0 猫咪头部的白毛更通透，双眼对比度与辨识度显著高于 v1.2.6 原图融合版本。"
      },
      {
        "title": "大头橘白猫实拍 · 52×51 格（新增实拍基准）",
        "tag": "圆润大眼高光",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "",
        "beforeLabel": "此前无同图真实手机截图留档（旧版 3×3 眼常成十字纽扣）",
        "afterImg": "assets/v1.3.0/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.0 色号图 · 圆瞳 + 左上 H1 高光)",
        "altAfterImg": "assets/v1.3.0/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.0 · 热熨融豆成品预览)",
        "note": "大头近景下高分辨眼部检测非常稳定：两只圆瞳均准确呈黑丸形并在左上角自动点缀单格纯白 H1 高光，粉鼻头与橘白花纹过渡自然。"
      },
      {
        "title": "蓝床单白猫 & 三花梗图猫（防偏绿 & 防误判压测）",
        "tag": "色阱抑制 & 零误判",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "对照参考图 2：三花黑面具花斑+白字猫",
        "afterImg": "assets/v1.3.0/after_blue_bed_cat_grid.png",
        "afterLabel": "蓝床单白猫 (52×42 · 白毛阴影中性零偏绿)",
        "altAfterImg": "assets/v1.3.0/after_calico_cat_grid.png",
        "altAfterLabel": "三花小猫 (52×44 · 零花斑假眼误点)",
        "note": "蓝床单强烈反光下猫肚皮灰影落在 H1/H2/H3 纯中性灰白梯；三花脸颊深黑斑点与花纹没有触发任何误点黑瞳。"
      },
      {
        "title": "360dp 窄屏 + 1.2× 系统大字体适配对比",
        "tag": "UI 防挤压自检",
        "refImg": "",
        "beforeImg": "assets/v1.2.7/before_narrow_canvas.png",
        "beforeLabel": "更新前 (v1.2.7 · 360dp + 1.2×大字体)",
        "afterImg": "assets/v1.3.0/after_narrow_canvas.png",
        "afterLabel": "更新后 (v1.3.0 · 工具条新增镜像/跟拼/体检仍不折行)",
        "altAfterImg": "",
        "altAfterLabel": "",
        "note": "顶栏、工具条与底部色号按钮在新增多个操作胶囊后依然单行利落、无截断变形。"
      }
    ],
    "showcase": [
      {
        "title": "低火候 7% (未熨原豆孔洞)",
        "img": "assets/v1.3.0/after_heat_low.png"
      },
      {
        "title": "高火候 88% (平融质感)",
        "img": "assets/v1.3.0/after_heat_high.png"
      },
      {
        "title": "背面胶带镜像模式",
        "img": "assets/v1.3.0/after_mirrored.png"
      },
      {
        "title": "沉浸式跟拼 RLE 行播报",
        "img": "assets/v1.3.0/after_guided_rle.png"
      },
      {
        "title": "单指连续滑涂",
        "img": "assets/v1.3.0/after_continuous_draw.png"
      },
      {
        "title": "Tarjan 易断8处高亮",
        "img": "assets/v1.3.0/after_integrity_highlighted.png"
      },
      {
        "title": "一键 H2 加固后 (8→4处)",
        "img": "assets/v1.3.0/after_integrity_reinforced.png"
      },
      {
        "title": "CIEDE2000 缺豆平替",
        "img": "assets/v1.3.0/after_substitute_dialog.png"
      }
    ],
    "pros": [
      "默认模式回归「原图精修（保背景）」，符合绝大多数用户框什么出什么的直觉；需要纯贴纸也能通过「深度去底」稳定剥离纸箱。",
      "高分辨率成对眼部引擎在正脸与中景猫上表现优异，橘猫高光瞳孔神态传神，同时对三花花斑和纸箱洞保持 0 误触发。",
      "1:1 A4 PDF（含 2.0 cm 校准尺）、Tarjan 防断加固、跟拼 RLE、镜像、连涂、火候滑块与缺豆平替均在模拟器 E2E 完整验证且 0 崩溃。"
    ],
    "cons": [
      "极侧脸透视边缘眼（紧裁白猫右上贴边眼）受透视压缩仍仅落成 2×2，左眼外侧残留 1~2 颗眼周混合红棕豆，立体感弱于正脸。",
      "暗黑花斑脸中的眼睛（三花猫左眼完全融入黑毛，缺少亮毛外环）会被保守跳过，黑区细节对比略暗；梗图白字未做自动识别剥离。",
      "纸箱印刷葡萄图案在 52×29 小格数下偶发几颗零星深绿豆，可考虑后续加入背景低权重纹理杂点过滤。",
      "长条形 1 豆宽悬空（如连续 6 格单列棘突）点一次「加固(H2)」优先稳固根部与端侧，需点二次才能将全部孤立节点归零。"
    ]
  },
  {
    "id": "v1.2.7",
    "version": "v1.2.7",
    "build": 10,
    "date": "2026-11-28 22:30",
    "title": "窄屏大字体防挤修复 · 边界-中心双背景抠图",
    "commit": "19fa06a",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.2.7",
    "apkInfo": "4,394,977 bytes · SHA-256 5afe06de...df5b7",
    "pdfUrl": "",
    "directions": [
      "移除顶栏/工具条内强制占用 64dp 宽度的 Material3 TextButton，修复 360dp 真机下 `2.6mm·MARD` 折成两行圆球及 `H1` 竖排变形问题。",
      "引入边界-中心富集度双背景识别与 K-Medoids 调色板重精炼，修复紧裁白猫粘连大块棕色纸箱的抠图失败。"
    ],
    "comparisons": [
      {
        "title": "紧裁纸箱白猫 52×29 抠图与窄屏 UI（当时暴露的新问题）",
        "tag": "历史基线归档",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.2.7/before_narrow_canvas.png",
        "beforeLabel": "360dp + 1.2× 大字体工作台排版",
        "afterImg": "assets/v1.2.7/before_crop_box_cat_grid.png",
        "afterLabel": "v1.2.7 转图效果（促成了 v1.3.0 重构：背景被挖空、眼成泥块）",
        "altAfterImg": "assets/v1.2.7/before_crop_box_cat_baked.png",
        "altAfterLabel": "v1.2.7 热熨成品预览",
        "note": "该版本虽修好了真机排版挤压问题并能抠出白猫轮廓，但因默认走抠底且下采样后再识别眼部，用户实测反馈「背景都没了 而且眼睛也很丑」，直接驱动了 v1.3.0 全面重写。"
      }
    ],
    "showcase": [],
    "pros": [
      "彻底消除了 360dp 窄屏与系统大字号下的 UI 按钮错位与文字换行挤压。",
      "紧裁状态下能够稳健分离浅白猫咪本体，不再把后面棕色纸箱拖泥带水粘进前景。"
    ],
    "cons": [
      "默认使用「异形抠图」导致保留背景意图的用户大失所望（背景直接变透明棋盘）。",
      "在低分网格上用暗色连通域强修眼部，斜视小眼被揉成暗红棕色浑浊方块，缺乏高光。"
    ]
  }
];
