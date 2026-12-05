window.PINDOU_DELIVERIES = [
  {
    "id": "v2.5.1-human-eye-dataset-b2-r2",
    "version": "v2.5.1-human-eye-dataset-b2-r2",
    "build": "41-human-eye-dataset-b2-r2",
    "title": "Batch-2 第二轮全量精修返工（依 v2.5.0 全 16 条反馈逐一重塑 · 26/28 升格 28×38 + 27 升格 36×48 桶 M）",
    "commit": "Rework all 16 Batch-2 samples per v2.5.0 manual feedback and upgrade under-sampled grids 26/27/28",
    "apkInfo": "全面吸收你在 v2.5.0 对 16 例提出的每条反馈并参照已入库 Gold（02/06/08）的克制美学原则返工：(1) 去掉 14/18/25 眼内强插的白点高光 H1/H2，不再挤占低格瞳孔空间；(2) 大幅收敛 15/20/24 过白眼白并解除 20 内聚斗鸡眼，16/17 拉长水平眼角与压扁厚眼框；(3) 补全 21/22/23 缺失眉弓与胡须弧度，清除 19/23 鼻底鼻孔异常色块，全例嘴巴对齐真实嘴角宽度（13/15/20/21/22/24）；(4) 将极度欠采样的 26/28 从 23~24 宽升至 28×38（仍属桶 S）、将戴圆框眼镜的 27 升至 36×48（桶 M，对标 Gold 08），彻底解决眼镜与眼鼻糊成一团的问题。Batch-1（01~12，含 4 Gold）100% 零改动。",
    "directions": [
      "【克制美学：禁强插瞳内白点 + 收敛过白巩膜】低中网格下眼内硬加 1 格白点会吃掉虹膜、内角双白点易变斗鸡眼；本轮全部回归深邃饱满瞳孔与柔和肤灰过渡。",
      "【全脸五官完整性：眉/须/鼻/全宽嘴】21/22 找回饱满浓眉与胡须弧度，23 贯通断眉并柔化鼻孔，19 清除鼻底红块，13/15/20/21/22/24/26/28 嘴巴全部拉齐 YuNet 真实嘴角 span。",
      "【欠采样特写重定网格：26/28→28×38，27→36×48】正面回答你的疑问：23×31 全脸只有 13~14 格宽确实不够表达眼镜和细微斜视；适度扩格后 26/27/28 五官立即清晰立体，且通过全 16 张 4 联工作台视觉复验 + 0 越界校验。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-2 R2 终审总览矩阵（13~28 · 依 v2.5.0 批注全量精修 · S=6 / M=16 / L=6）",
        "tag": "Batch-2 R2 终审",
        "columns": [
          "算法直出 vs R2 精修（右格点 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "13_amber_look_right_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "大杏眼",
              "明显右看",
              "琥珀金棕",
              "左露眼白"
            ],
            "label": "13. 琥珀眸右看女性 61×82",
            "sublabel": "重塑对称自然玫瑰唇 · 保留琥珀远右瞥神采 · R1批注: 嘴巴 · R2改 56 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_13_amber_look_right_L.jpg",
            "cells": [
              {
                "size": "61×82 · 桶L · R2(+56/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "14_child_round_front_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "幼童圆大眼",
              "正视镜头",
              "深棕高光"
            ],
            "label": "14. 东亚幼童圆大眼 63×84",
            "sublabel": "移除强加白点高光 · 还原饱满圆润黑瞳 · R1批注: 低格子数下 强行加入眼睛高光会挤占眼睛的空间 · R2改 15 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_14_child_round_front_L.jpg",
            "cells": [
              {
                "size": "63×84 · 桶L · R2(+15/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "15_wire_glasses_man_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "细金丝圆框",
              "正视清晰",
              "防镜框粘连"
            ],
            "label": "15. 金丝圆框眼镜男性 58×78",
            "sublabel": "收敛白瞳还原神采 · 嘴角拉足至 c23..35 · R1批注: 眼白太多 嘴巴长度不还原 · R2改 55 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_15_wire_glasses_man_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · R2(+55/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "16_wink_right_closed_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "镜像Wink",
              "左绿瞳右闭线",
              "不对称"
            ],
            "label": "16. 右闭左睁绿眸Wink 58×78",
            "sublabel": "压扁拉长左杏眼 c18..25 · 同步延展右 Wink 眼角 · R1批注: 眼睛上下太宽不还原 左右太短不还原 眼角应该再拉长一点点 · R2改 33 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_16_wink_right_closed_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · R2(+33/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "17_senior_warm_hooded_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "高龄褶皱眼皮",
              "钢蓝瞳",
              "银须皱纹"
            ],
            "label": "17. 银须老人钢蓝深眼窝 58×78",
            "sublabel": "补齐左侧短眼角至 c19..25 · 左右眼长完全对等 · R1批注: 左眼眼角明显比右眼短多了 有问题 · R2改 42 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_17_senior_warm_hooded_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · R2(+42/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "18_dark_skin_woman_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "深肤色对比",
              "正视镜头",
              "高光瞳孔"
            ],
            "label": "18. 深肤色女性正视 58×78",
            "sublabel": "取消眼内强白高光 H2 · 保留深肤色大杏眼气质 · R1批注: 还不错 但是眼睛高光还是一样 低格子数强行加入就会奇怪 · R2改 18 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_18_dark_skin_woman_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · R2(+18/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "19_look_up_sky_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显向上看",
              "蓝宝石瞳",
              "下露眼白"
            ],
            "label": "19. 蓝眸平头仰视上瞥 46×62",
            "sublabel": "清零鼻下莫名红块(F10) · 精修对称玫瑰唇 · R1批注: 还不错 嘴巴可以精修一下 鼻子下莫名其妙的红色块 · R2改 32 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_19_look_up_sky_M.jpg",
            "cells": [
              {
                "size": "46×62 · 桶M · R2(+32/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "20_bangs_occlude_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "发丝部分遮挡",
              "保原生发丝",
              "正视"
            ],
            "label": "20. 偏分碎刘海遮眉角 42×56",
            "sublabel": "解除内聚斗鸡眼 · 精瘦还原 c18..25 二行自然唇 · R1批注: 变斗鸡眼了 眼睛和嘴巴太奇怪 · R2改 31 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_20_bangs_occlude_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · R2(+31/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "21_laugh_crescent_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "月牙笑眼",
              "露齿笑",
              "禁止撑大圆眼"
            ],
            "label": "21. 爽朗大笑月牙眯眼 42×56",
            "sublabel": "重现 r19 双弯眉 + 上弯月牙弧眼 + c17..26 大笑露齿 · R1批注: 嘴巴太小 眼睛没有弧度 眉毛也不在了 · R2改 57 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_21_laugh_crescent_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · R2(+57/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "22_closed_peaceful_man_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "双目紧闭",
              "负样本",
              "禁画瞳孔"
            ],
            "label": "22. 闭目男性负样本 42×56",
            "sublabel": "找回 r19 浓眉 + r30 胡须弧度 + 全宽 Slim 二行嘴 · R1批注: 眉毛不在了 胡子上弧度不明显 嘴巴过短过厚不还原 · R2改 72 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_22_closed_peaceful_man_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · R2(+72/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "23_left3q_indian_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸左看",
              "透视近大远小",
              "浓眉深瞳"
            ],
            "label": "23. 左转3/4侧脸南亚女性 46×62",
            "sublabel": "连通 unbroken 右长眉弓 · 柔化 r30..31 鼻孔黑块 · R1批注: 眉毛被截断了 鼻孔阴影太奇怪 · R2改 32 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_23_left3q_indian_M.jpg",
            "cells": [
              {
                "size": "46×62 · 桶M · R2(+32/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "24_side_shadow_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "半脸阴影光照",
              "冰灰瞳",
              "不均光防漂白"
            ],
            "label": "24. 伦勃朗侧光冰灰瞳 42×56",
            "sublabel": "居中亮侧冰灰眼(不侧偏) · 暗侧克制微隐 · 拉长全幅嘴 · R1批注: 眼睛太奇怪 嘴巴太短 · R2改 22 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_24_side_shadow_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · R2(+22/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "25_wide_surprised_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "惊愕睁大",
              "四周露白",
              "挑眉"
            ],
            "label": "25. 惊愕睁大眼榛褐瞳 42×56",
            "sublabel": "拿掉眼内突兀 H1 白洞 · 还原干净惊愕圆瞳 · R1批注: 眼球太奇怪 · R2改 35 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_25_wide_surprised_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · R2(+35/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "26_phoenix_upturned_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "上挑丹凤眼",
              "正视镜头",
              "升级防糊"
            ],
            "label": "26. 上挑丹凤眼女性 28×38",
            "sublabel": "升格 28×38（仍桶 S）· 舒展丹凤眼神与宽眉唇 · R1批注: 什么眼神 眼睛太丑 嘴巴太短 眉毛看不清 · R2改 31 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_26_phoenix_upturned_S.jpg",
            "cells": [
              {
                "size": "28×38 · 桶S · R2(+31/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "27_small_round_glasses_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "圆框玳瑁眼镜",
              "升格36×48保镜眼分离",
              "正视"
            ],
            "label": "27. 玳瑁圆框眼镜女性 36×48 [升格保镜眼分离]",
            "sublabel": "升格 36×48（桶 M）· 彻底告别猪鼻糊团，清晰玳瑁圆框 · R1批注: 都变成猪了 眼镜和眼睛问题太大 五官都糊了 · R2改 75 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_27_small_round_glasses_S.jpg",
            "cells": [
              {
                "size": "36×48 · 桶M · R2(+75/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "28_downturned_puppy_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "温和下垂眼",
              "轻向右看",
              "暖棕瞳"
            ],
            "label": "28. 微垂狗狗眼轻右瞥 28×38",
            "sublabel": "升格 28×38（仍桶 S）· 温润 M4 轻右瞥下垂眼 · R1批注: 视线方向 占比 是因为格子数太少了？ · R2改 31 格 / 框外 0",
            "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_28_downturned_puppy_S.jpg",
            "cells": [
              {
                "size": "28×38 · 桶S · R2(+31/外0)",
                "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_before.jpg",
                "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_after.jpg",
                "beforeCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "全部 16 例均提供 #M01 算法直出→R2「脸部特写」对比，以及下方 #01~#16 独立「R1 → R2 返工直比卡」。请逐例过目点 🏆 Gold。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "13_amber_look_right_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "大杏眼",
          "明显右看",
          "琥珀金棕",
          "左露眼白"
        ],
        "title": "#13 · 琥珀眸右看女性 61×82 [13_amber_look_right_L] · 重塑对称自然玫瑰唇 · 保留琥珀远右瞥神采",
        "tag": "R2 返工 · 桶L · d_eye=13.28",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_13_amber_look_right_L.jpg",
        "beforeLabel": "R1：唇线左端过暗(F11)且下唇偏短，左右唇形略失衡",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_r1_crop.jpg",
        "afterLabel": "R2：按真实嘴角 c26..36 重建饱满对称玫瑰唇弓、柔和 r44 唇缝与干净下颏缘",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/13_amber_look_right_L_after_crop.jpg",
        "note": "R1 人工批注：「嘴巴」。锁定 edit_roi=[5, 10, 65, 51]，实测框外越界改动=0 格（共精修 56 格）。针对 R1「嘴巴」：完全保留琥珀金瞳右看比例，全面对齐并柔化唇形与唇色。"
      },
      {
        "code": "02",
        "sampleId": "14_child_round_front_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "幼童圆大眼",
          "正视镜头",
          "深棕高光"
        ],
        "title": "#14 · 东亚幼童圆大眼 63×84 [14_child_round_front_L] · 移除强加白点高光 · 还原饱满圆润黑瞳",
        "tag": "R2 返工 · 桶L · d_eye=13.14",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_14_child_round_front_L.jpg",
        "beforeLabel": "R1：强行在有限格内嵌白点 H2 挤占了幼童黑瞳空间",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_r1_crop.jpg",
        "afterLabel": "R2：撤回全部 H2 眼内白点，改为纯净 H7/H16 饱满深棕圆瞳+克制 H11 边角",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/14_child_round_front_L_after_crop.jpg",
        "note": "R1 人工批注：「低格子数下 强行加入眼睛高光会挤占眼睛的空间」。锁定 edit_roi=[9, 11, 67, 53]，实测框外越界改动=0 格（共精修 15 格）。针对 R1「低格子数下 强行加入眼睛高光会挤占眼睛的空间」：黑瞳完整饱满了。"
      },
      {
        "code": "03",
        "sampleId": "15_wire_glasses_man_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "细金丝圆框",
          "正视清晰",
          "防镜框粘连"
        ],
        "title": "#15 · 金丝圆框眼镜男性 58×78 [15_wire_glasses_man_L] · 收敛白瞳还原神采 · 嘴角拉足至 c23..35",
        "tag": "R2 返工 · 桶L · d_eye=13.37",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_15_wire_glasses_man_L.jpg",
        "beforeLabel": "R1：过亮 H19/H11 显眼白过多，闭嘴笑容偏窄且左侧发暗",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_r1_crop.jpg",
        "afterLabel": "R2：改为 3 格深瞳主导（零白巩膜溢出）+ 拉足 c23..35 完整微扬嘴角与自然下唇",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/15_wire_glasses_man_L_after_crop.jpg",
        "note": "R1 人工批注：「眼白太多 嘴巴长度不还原」。锁定 edit_roi=[8, 9, 64, 50]，实测框外越界改动=0 格（共精修 55 格）。针对 R1「眼白太多 嘴巴长度不还原」：眼神更像参考图 `08` 般克制，嘴宽精准还原。"
      },
      {
        "code": "04",
        "sampleId": "16_wink_right_closed_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "镜像Wink",
          "左绿瞳右闭线",
          "不对称"
        ],
        "title": "#16 · 右闭左睁绿眸Wink 58×78 [16_wink_right_closed_L] · 压扁拉长左杏眼 c18..25 · 同步延展右 Wink 眼角",
        "tag": "R2 返工 · 桶L · d_eye=14.49",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_16_wink_right_closed_L.jpg",
        "beforeLabel": "R1：上睑 r31+下睑 r33 使左眼垂直偏厚偏方，横向眼角偏短",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_r1_crop.jpg",
        "afterLabel": "R2：还原 r31 上睑肤色并压薄 r33 下缘，左眼顺滑拉宽至 c18..25，右闭眼拉宽至 c34..40",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/16_wink_right_closed_L_after_crop.jpg",
        "note": "R1 人工批注：「眼睛上下太宽不还原 左右太短不还原 眼角应该再拉长一点点」。锁定 edit_roi=[7, 7, 66, 51]，实测框外越界改动=0 格（共精修 33 格）。针对 R1「眼睛上下太宽不还原 左右太短不还原 眼角应该再拉长一点点」：修长杏眼感回归。"
      },
      {
        "code": "05",
        "sampleId": "17_senior_warm_hooded_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "高龄褶皱眼皮",
          "钢蓝瞳",
          "银须皱纹"
        ],
        "title": "#17 · 银须老人钢蓝深眼窝 58×78 [17_senior_warm_hooded_L] · 补齐左侧短眼角至 c19..25 · 左右眼长完全对等",
        "tag": "R2 返工 · 桶L · d_eye=13.54",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_17_senior_warm_hooded_L.jpg",
        "beforeLabel": "R1：受光亮面左眼最外角被 H19 肤色吞没，显得比右眼明显偏短",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_r1_crop.jpg",
        "afterLabel": "R2：左眼外角延展 G14/G8/H15 眼框与深瞳至 c19..25，与右眼 c33..38 长度精准匹配",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/17_senior_warm_hooded_L_after_crop.jpg",
        "note": "R1 人工批注：「左眼眼角明显比右眼短多了 有问题」。锁定 edit_roi=[6, 8, 66, 50]，实测框外越界改动=0 格（共精修 42 格）。针对 R1「左眼眼角明显比右眼短多了 有问题」：亮侧与暗侧双眼长度一致且自然。"
      },
      {
        "code": "06",
        "sampleId": "18_dark_skin_woman_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "深肤色对比",
          "正视镜头",
          "高光瞳孔"
        ],
        "title": "#18 · 深肤色女性正视 58×78 [18_dark_skin_woman_L] · 取消眼内强白高光 H2 · 保留深肤色大杏眼气质",
        "tag": "R2 返工 · 桶L · d_eye=14.51",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_18_dark_skin_woman_L.jpg",
        "beforeLabel": "R1：眼内强嵌入 H2 白点在小格密度下略显生硬",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_r1_crop.jpg",
        "afterLabel": "R2：将两眼 H2 回归沉稳 H7 黑瞳并微柔内角为 H11，眼神更深邃自然",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/18_dark_skin_woman_L_after_crop.jpg",
        "note": "R1 人工批注：「还不错 但是眼睛高光还是一样 低格子数强行加入就会奇怪」。锁定 edit_roi=[5, 6, 67, 51]，实测框外越界改动=0 格（共精修 18 格）。针对 R1「还不错 但是眼睛高光还是一样 低格子数强行加入就会奇怪」：纯净深瞳更耐看。"
      },
      {
        "code": "07",
        "sampleId": "19_look_up_sky_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "明显向上看",
          "蓝宝石瞳",
          "下露眼白"
        ],
        "title": "#19 · 蓝眸平头仰视上瞥 46×62 [19_look_up_sky_M] · 清零鼻下莫名红块(F10) · 精修对称玫瑰唇",
        "tag": "R2 返工 · 桶M · d_eye=8.98",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_19_look_up_sky_M.jpg",
        "beforeLabel": "R1：鼻下 r30,c23 残留一块突兀暗红 F10，左嘴角 F11/F6 略重",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_r1_crop.jpg",
        "afterLabel": "R2：清零鼻底红块为自然肌影 G21/M13，顺滑均衡 c20..27 玫瑰唇形，蓝眸仰视不变",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/19_look_up_sky_M_after_crop.jpg",
        "note": "R1 人工批注：「还不错 嘴巴可以精修一下 鼻子下莫名其妙的红色块」。锁定 edit_roi=[6, 9, 46, 37]，实测框外越界改动=0 格（共精修 32 格）。针对 R1「还不错 嘴巴可以精修一下 鼻子下莫名其妙的红色块」：鼻底干净，嘴部更秀气。"
      },
      {
        "code": "08",
        "sampleId": "20_bangs_occlude_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "发丝部分遮挡",
          "保原生发丝",
          "正视"
        ],
        "title": "#20 · 偏分碎刘海遮眉角 42×56 [20_bangs_occlude_M] · 解除内聚斗鸡眼 · 精瘦还原 c18..25 二行自然唇",
        "tag": "R2 返工 · 桶M · d_eye=10.1",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_20_bangs_occlude_M.jpg",
        "beforeLabel": "R1：鼻梁侧双眼内角误置 H11 造成斗鸡眼，三行厚嘴过于突兀",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_r1_crop.jpg",
        "afterLabel": "R2：撤销眼内 H11 改顺直平视深瞳，清理 r31 赘肉并重塑 c18..25 轻薄两行自然微笑",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/20_bangs_occlude_M_after_crop.jpg",
        "note": "R1 人工批注：「变斗鸡眼了 眼睛和嘴巴太奇怪」。锁定 edit_roi=[1, 5, 44, 37]，实测框外越界改动=0 格（共精修 31 格）。针对 R1「变斗鸡眼了 眼睛和嘴巴太奇怪」：神态平实不斜视，发丝仍 100% 零改动。"
      },
      {
        "code": "09",
        "sampleId": "21_laugh_crescent_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "月牙笑眼",
          "露齿笑",
          "禁止撑大圆眼"
        ],
        "title": "#21 · 爽朗大笑月牙眯眼 42×56 [21_laugh_crescent_M] · 重现 r19 双弯眉 + 上弯月牙弧眼 + c17..26 大笑露齿",
        "tag": "R2 返工 · 桶M · d_eye=9.72",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_21_laugh_crescent_M.jpg",
        "beforeLabel": "R1：眉毛偏淡缺失、笑眼缺下垂眼尾弧度，露齿笑偏窄",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_r1_crop.jpg",
        "afterLabel": "R2：补全 r19 双弯眉、r22→r23 `⌒` 弯月牙笑眼弧，牙齿拉宽至 c17..26 全幅开怀大笑",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/21_laugh_crescent_M_after_crop.jpg",
        "note": "R1 人工批注：「嘴巴太小 眼睛没有弧度 眉毛也不在了」。锁定 edit_roi=[5, 6, 47, 36]，实测框外越界改动=0 格（共精修 57 格）。针对 R1「嘴巴太小 眼睛没有弧度 眉毛也不在了」：眉毛、月牙弧与笑口全面到位。"
      },
      {
        "code": "10",
        "sampleId": "22_closed_peaceful_man_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "双目紧闭",
          "负样本",
          "禁画瞳孔"
        ],
        "title": "#22 · 闭目男性负样本 42×56 [22_closed_peaceful_man_M] · 找回 r19 浓眉 + r30 胡须弧度 + 全宽 Slim 二行嘴",
        "tag": "R2 返工 · 桶M · d_eye=9.49",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_22_closed_peaceful_man_M.jpg",
        "beforeLabel": "R1：眉毛发糊不在、胡须弧线偏弱、嘴巴过短且三行偏厚",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_r1_crop.jpg",
        "afterLabel": "R2：勾勒 r19 清晰双眉与纯洁睑肤，强化 r30 胡须上弧，唇部扩至 c18..25 并收薄成两行",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/22_closed_peaceful_man_M_after_crop.jpg",
        "note": "R1 人工批注：「眉毛不在了 胡子上弧度不明显 嘴巴过短过厚不还原」。锁定 edit_roi=[5, 6, 45, 36]，实测框外越界改动=0 格（共精修 72 格）。针对 R1「眉毛不在了 胡子上弧度不明显 嘴巴过短过厚不还原」：眉、须、唇全对齐。"
      },
      {
        "code": "11",
        "sampleId": "23_left3q_indian_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸左看",
          "透视近大远小",
          "浓眉深瞳"
        ],
        "title": "#23 · 左转3/4侧脸南亚女性 46×62 [23_left3q_indian_M] · 连通 unbroken 右长眉弓 · 柔化 r30..31 鼻孔黑块",
        "tag": "R2 返工 · 桶M · d_eye=8.97",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_23_left3q_indian_M.jpg",
        "beforeLabel": "R1：近端右眉中段断截，鼻孔阴影偏黑块突兀",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_r1_crop.jpg",
        "afterLabel": "R2：沿 c17..26 一笔贯通浓黑眉弓并柔化 r30..31 鼻翼阴影为自然肤褐色阶",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/23_left3q_indian_M_after_crop.jpg",
        "note": "R1 人工批注：「眉毛被截断了 鼻孔阴影太奇怪」。锁定 edit_roi=[5, 4, 50, 39]，实测框外越界改动=0 格（共精修 32 格）。针对 R1「眉毛被截断了 鼻孔阴影太奇怪」：眉弓一气呵成，鼻翼阴影柔和真实。"
      },
      {
        "code": "12",
        "sampleId": "24_side_shadow_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "半脸阴影光照",
          "冰灰瞳",
          "不均光防漂白"
        ],
        "title": "#24 · 伦勃朗侧光冰灰瞳 42×56 [24_side_shadow_M] · 居中亮侧冰灰眼(不侧偏) · 暗侧克制微隐 · 拉长全幅嘴",
        "tag": "R2 返工 · 桶M · d_eye=9.02",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_24_side_shadow_M.jpg",
        "beforeLabel": "R1：亮侧 H19 过大把视线推偏且暗侧亮灰点突兀，嘴巴明显偏短",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_r1_crop.jpg",
        "afterLabel": "R2：亮侧改为自然居中直视冰灰眼(M4/H6/M3/M4)，暗侧融于阴影，嘴部延展至 c18..25",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/24_side_shadow_M_after_crop.jpg",
        "note": "R1 人工批注：「眼睛太奇怪 嘴巴太短」。锁定 edit_roi=[7, 7, 45, 35]，实测框外越界改动=0 格（共精修 22 格）。针对 R1「眼睛太奇怪 嘴巴太短」：眼神稳定直视，明暗跨影长嘴完美贴合。"
      },
      {
        "code": "13",
        "sampleId": "25_wide_surprised_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "惊愕睁大",
          "四周露白",
          "挑眉"
        ],
        "title": "#25 · 惊愕睁大眼榛褐瞳 42×56 [25_wide_surprised_M] · 拿掉眼内突兀 H1 白洞 · 还原干净惊愕圆瞳",
        "tag": "R2 返工 · 桶M · d_eye=9.55",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_25_wide_surprised_M.jpg",
        "beforeLabel": "R1：虹膜中间强插 H1 白色格导致眼球空洞古怪",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_r1_crop.jpg",
        "afterLabel": "R2：改为饱满清晰的 G7/H7 榛褐虹膜居于四周 H19/H11 白眼眶内，上睫干净拱起",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/25_wide_surprised_M_after_crop.jpg",
        "note": "R1 人工批注：「眼球太奇怪」。锁定 edit_roi=[3, 7, 47, 37]，实测框外越界改动=0 格（共精修 35 格）。针对 R1「眼球太奇怪」：惊愕睁大感仍在，但眼球饱满正常不怪异。"
      },
      {
        "code": "14",
        "sampleId": "26_phoenix_upturned_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "上挑丹凤眼",
          "正视镜头",
          "升级防糊"
        ],
        "title": "#26 · 上挑丹凤眼女性 28×38 [26_phoenix_upturned_S] · 升格 28×38（仍桶 S）· 舒展丹凤眼神与宽眉唇",
        "tag": "R2 返工 · 桶S · d_eye=6.29",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_26_phoenix_upturned_S.jpg",
        "beforeLabel": "R1 (24×32)：过低格数强塞对称白角导致斗鸡怪眼、短嘴与碎眉",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_r1_crop.jpg",
        "afterLabel": "R2 (28×38, d_eye=6.29)：扩大 +36% 像素空间，上挑凤眼(H16/H7/G21)细长传神、弯眉与 c12..17 微笑清晰",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/26_phoenix_upturned_S_after_crop.jpg",
        "note": "R1 人工批注：「什么眼神 眼睛太丑 嘴巴太短 眉毛看不清」。锁定 edit_roi=[4, 4, 31, 24]，实测框外越界改动=0 格（共精修 31 格）。针对 R1「什么眼神 眼睛太丑 嘴巴太短 眉毛看不清」：适当加密至 28×38 后桶 S 下效果跃升。"
      },
      {
        "code": "15",
        "sampleId": "27_small_round_glasses_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "圆框玳瑁眼镜",
          "升格36×48保镜眼分离",
          "正视"
        ],
        "title": "#27 · 玳瑁圆框眼镜女性 36×48 [升格保镜眼分离] [27_small_round_glasses_S] · 升格 36×48（桶 M）· 彻底告别猪鼻糊团，清晰玳瑁圆框",
        "tag": "R2 返工 · 桶M · d_eye=8.58",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_27_small_round_glasses_S.jpg",
        "beforeLabel": "R1 (23×31)：全脸仅十几格宽，圆框、鼻桥与眼睛撞糊严重",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_r1_crop.jpg",
        "afterLabel": "R2 (36×48, d_eye=8.58)：升至桶 M 对标 Gold `08`，F11/G8 圆框、皮肤鼻桥、平静深瞳与微笑分明还原",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/27_small_round_glasses_S_after_crop.jpg",
        "note": "R1 人工批注：「都变成猪了 眼镜和眼睛问题太大 五官都糊了」。锁定 edit_roi=[5, 5, 40, 32]，实测框外越界改动=0 格（共精修 75 格）。针对 R1「都变成猪了 眼镜和眼睛问题太大 五官都糊了」：佩戴圆框眼镜属于高频结构样本，36×48 是最小可分界清晰网格。"
      },
      {
        "code": "16",
        "sampleId": "28_downturned_puppy_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "温和下垂眼",
          "轻向右看",
          "暖棕瞳"
        ],
        "title": "#28 · 微垂狗狗眼轻右瞥 28×38 [28_downturned_puppy_S] · 升格 28×38（仍桶 S）· 温润 M4 轻右瞥下垂眼",
        "tag": "R2 返工 · 桶S · d_eye=6.45",
        "refImg": "assets/v2.5.1-human-eye-dataset-b2-r2/ref_28_downturned_puppy_S.jpg",
        "beforeLabel": "R1 (23×31)：格数仅 23×31，眼白 H11 占比过高且右瞥神态生硬",
        "beforeImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_r1_crop.jpg",
        "afterLabel": "R2 (28×38, d_eye=6.45)：扩大网格并用柔和 M4 暖白配合外垂眼角与向右眸位，占比匀称自然",
        "afterImg": "assets/v2.5.1-human-eye-dataset-b2-r2/28_downturned_puppy_S_after_crop.jpg",
        "note": "R1 人工批注：「视线方向 占比 是因为格子数太少了？」。锁定 edit_roi=[2, 5, 30, 24]，实测框外越界改动=0 格（共精修 31 格）。针对 R1「视线方向 占比 是因为格子数太少了？」：确实是 23×31 太挤所致；升至 28×38 后比例与右瞥一次性到位。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "琥珀眸右看女性 61×82（R2 返工后 · 桶L · d_eye=13.28）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_13_amber_look_right_L_r2_inspect.png"
      },
      {
        "code": "S02",
        "title": "东亚幼童圆大眼 63×84（R2 返工后 · 桶L · d_eye=13.14）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_14_child_round_front_L_r2_inspect.png"
      },
      {
        "code": "S03",
        "title": "金丝圆框眼镜男性 58×78（R2 返工后 · 桶L · d_eye=13.37）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_15_wire_glasses_man_L_r2_inspect.png"
      },
      {
        "code": "S04",
        "title": "右闭左睁绿眸Wink 58×78（R2 返工后 · 桶L · d_eye=14.49）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_16_wink_right_closed_L_r2_inspect.png"
      },
      {
        "code": "S05",
        "title": "银须老人钢蓝深眼窝 58×78（R2 返工后 · 桶L · d_eye=13.54）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_17_senior_warm_hooded_L_r2_inspect.png"
      },
      {
        "code": "S06",
        "title": "深肤色女性正视 58×78（R2 返工后 · 桶L · d_eye=14.51）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_18_dark_skin_woman_L_r2_inspect.png"
      },
      {
        "code": "S07",
        "title": "蓝眸平头仰视上瞥 46×62（R2 返工后 · 桶M · d_eye=8.98）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_19_look_up_sky_M_r2_inspect.png"
      },
      {
        "code": "S08",
        "title": "偏分碎刘海遮眉角 42×56（R2 返工后 · 桶M · d_eye=10.1）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_20_bangs_occlude_M_r2_inspect.png"
      },
      {
        "code": "S09",
        "title": "爽朗大笑月牙眯眼 42×56（R2 返工后 · 桶M · d_eye=9.72）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_21_laugh_crescent_M_r2_inspect.png"
      },
      {
        "code": "S10",
        "title": "闭目男性负样本 42×56（R2 返工后 · 桶M · d_eye=9.49）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_22_closed_peaceful_man_M_r2_inspect.png"
      },
      {
        "code": "S11",
        "title": "左转3/4侧脸南亚女性 46×62（R2 返工后 · 桶M · d_eye=8.97）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_23_left3q_indian_M_r2_inspect.png"
      },
      {
        "code": "S12",
        "title": "伦勃朗侧光冰灰瞳 42×56（R2 返工后 · 桶M · d_eye=9.02）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_24_side_shadow_M_r2_inspect.png"
      },
      {
        "code": "S13",
        "title": "惊愕睁大眼榛褐瞳 42×56（R2 返工后 · 桶M · d_eye=9.55）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_25_wide_surprised_M_r2_inspect.png"
      },
      {
        "code": "S14",
        "title": "上挑丹凤眼女性 28×38（R2 返工后 · 桶S · d_eye=6.29）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_26_phoenix_upturned_S_r2_inspect.png"
      },
      {
        "code": "S15",
        "title": "玳瑁圆框眼镜女性 36×48 [升格保镜眼分离]（R2 返工后 · 桶M · d_eye=8.58）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_27_small_round_glasses_S_r2_inspect.png"
      },
      {
        "code": "S16",
        "title": "微垂狗狗眼轻右瞥 28×38（R2 返工后 · 桶S · d_eye=6.45）4 联工作台",
        "img": "assets/v2.5.1-human-eye-dataset-b2-r2/S_28_downturned_puppy_S_r2_inspect.png"
      }
    ],
    "date": "2026-12-06 00:58"
  },
  {
    "id": "v2.5.0-human-eye-dataset-b2",
    "version": "v2.5.0-human-eye-dataset-b2",
    "build": "40-human-eye-dataset-b2",
    "title": "Batch-2 人类眼部数据集全覆盖扩充（新增 16 例 13~28 · 含 6 例高格桶 L + 7 例桶 M + 3 例微格桶 S · ROI 硬锁精修）",
    "commit": "Add Batch-2 human eye dataset (16 photorealistic samples 13-28 across Bucket L/M/S) with ROI-locked surgical refinement",
    "apkInfo": "Batch-2 共扩展 16 张高清写实人像（全由多账号 Gemini Pro Web 生成 1792×2400 原图，经双轮视觉自检筛选），将总样本库从 12 例扩充至 28 例（桶S=7 / 桶M=15 / 桶L=6），补齐高格桶 L 空白，并全维度覆盖远右看/仰视上瞥/左3/4透视、琥珀/祖母绿/钢蓝/蓝宝石/冰灰/榛褐虹膜、月牙笑眼/惊愕睁大/闭眼/右Wink、极细金丝框/玳瑁圆框、碎刘海遮挡及伦勃朗明暗侧光。4 例 Batch-1 已锁定 🏆 Gold 保持零改动。",
    "directions": [
      "【首次覆盖 Bucket L 高格密度（13~18 · d_eye=13.14~14.51）】完整保留 58~63 宽网格中的虹膜环、深瞳(H7)、单格眼神高光(H1/H2)、细金丝眼镜与高龄褶皱上睑细节。",
      "【严格执行 Batch-1 八条像素铁律 + 零越界】全部 16 例均通过 `paint_cells` 框外越界阻断测试与逐格比对校验（outside_diff = 0），严守发丝零覆盖、负样本不画伪瞳、单行自然露齿及明暗光照保真。",
      "【逐个过目终审指引】请在 #M01 矩阵点开「脸部特写」逐个审阅 16 例新增样本，一键点 🏆 入训练集 (Gold) 或 🔧 退回重修并附原因。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-2 人类眼部精修数据集总览矩阵（13~28 · 共 16 例 · S/M/L 全尺度）",
        "tag": "Batch-2 终审",
        "columns": [
          "算法直出 vs 当前精修（右格点 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "13_amber_look_right_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "大杏眼",
              "明显右看",
              "琥珀金棕",
              "左露眼白"
            ],
            "label": "13. 琥珀眸右看女性 61×82",
            "sublabel": "琥珀金瞳明显右看 · 左露干净眼白 · 精修 34 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_13_amber_look_right_L.jpg",
            "cells": [
              {
                "size": "61×82 · 桶L · (+34/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "14_child_round_front_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "幼童圆大眼",
              "正视镜头",
              "深棕高光"
            ],
            "label": "14. 东亚幼童圆大眼 63×84",
            "sublabel": "幼童对称大圆眼 · 双瞳高光点亮 · 精修 14 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_14_child_round_front_L.jpg",
            "cells": [
              {
                "size": "63×84 · 桶L · (+14/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "15_wire_glasses_man_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "细金丝圆框",
              "正视清晰",
              "防镜框粘连"
            ],
            "label": "15. 金丝圆框眼镜男性 58×78",
            "sublabel": "细金丝圆框镜眼分离 · 右眼重睁对称 · 精修 40 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_15_wire_glasses_man_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · (+40/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "16_wink_right_closed_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "镜像Wink",
              "左绿瞳右闭线",
              "不对称"
            ],
            "label": "16. 右闭左睁绿眸Wink 58×78",
            "sublabel": "左绿宝石瞳高光 · 右闭眼流畅弯线 · 精修 30 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_16_wink_right_closed_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · (+30/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "17_senior_warm_hooded_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "高龄褶皱眼皮",
              "钢蓝瞳",
              "银须皱纹"
            ],
            "label": "17. 银须老人钢蓝深眼窝 58×78",
            "sublabel": "银须老人深眼窝钢蓝瞳 · 明暗光影保真 · 精修 35 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_17_senior_warm_hooded_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · (+35/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "18_dark_skin_woman_L",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶L",
              "深肤色对比",
              "正视镜头",
              "高光瞳孔"
            ],
            "label": "18. 深肤色女性正视 58×78",
            "sublabel": "深肤色大杏眼 · 适度眼白与对称高光 · 精修 20 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_18_dark_skin_woman_L.jpg",
            "cells": [
              {
                "size": "58×78 · 桶L · (+20/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "19_look_up_sky_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显向上看",
              "蓝宝石瞳",
              "下露眼白"
            ],
            "label": "19. 蓝眸平头仰视上瞥 46×62",
            "sublabel": "蓝宝石瞳明显上瞥 · 下缘露出干净眼白 · 精修 17 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_19_look_up_sky_M.jpg",
            "cells": [
              {
                "size": "46×62 · 桶M · (+17/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "20_bangs_occlude_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "发丝部分遮挡",
              "保原生发丝",
              "正视"
            ],
            "label": "20. 偏分碎刘海遮眉角 42×56",
            "sublabel": "100% 保原生碎刘海遮眉 · 清除 C18 蓝绿杂色 · 精修 9 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_20_bangs_occlude_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · (+9/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "21_laugh_crescent_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "月牙笑眼",
              "露齿笑",
              "禁止撑大圆眼"
            ],
            "label": "21. 爽朗大笑月牙眯眼 42×56",
            "sublabel": "爽朗月牙笑眼 · 单行洁白露齿笑 · 精修 40 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_21_laugh_crescent_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · (+40/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "22_closed_peaceful_man_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "双目紧闭",
              "负样本",
              "禁画瞳孔"
            ],
            "label": "22. 闭目男性负样本 42×56",
            "sublabel": "双目闭眼负样本 · 零瞳孔零发丝蓝噪 · 精修 34 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_22_closed_peaceful_man_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · (+34/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "23_left3q_indian_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸左看",
              "透视近大远小",
              "浓眉深瞳"
            ],
            "label": "23. 左转3/4侧脸南亚女性 46×62",
            "sublabel": "左转 3/4 侧脸透视 · 近大远小左看 · 精修 16 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_23_left3q_indian_M.jpg",
            "cells": [
              {
                "size": "46×62 · 桶M · (+16/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "24_side_shadow_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "半脸阴影光照",
              "冰灰瞳",
              "不均光防漂白"
            ],
            "label": "24. 伦勃朗侧光冰灰瞳 42×56",
            "sublabel": "伦勃朗侧光 · 受光冰灰瞳与暗影克制可读 · 精修 12 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_24_side_shadow_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · (+12/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "25_wide_surprised_M",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "惊愕睁大",
              "四周露白",
              "挑眉"
            ],
            "label": "25. 惊愕睁大眼榛褐瞳 42×56",
            "sublabel": "惊愕睁大榛褐瞳 · 四周白巩膜与挑眉 · 精修 29 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_25_wide_surprised_M.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M · (+29/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "26_phoenix_upturned_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "上挑丹凤眼",
              "正视镜头",
              "低格防糊"
            ],
            "label": "26. 上挑丹凤眼女性 24×32",
            "sublabel": "24×32 极低格上挑丹凤眼 · 清零 C12 蓝噪 · 精修 16 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_26_phoenix_upturned_S.jpg",
            "cells": [
              {
                "size": "24×32 · 桶S · (+16/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "27_small_round_glasses_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "圆框玳瑁眼镜",
              "低格镜眼分离",
              "正视"
            ],
            "label": "27. 玳瑁圆框眼镜女性 23×31",
            "sublabel": "23×31 极低格玳瑁圆框 · 打散黑条桥显瞳 · 精修 29 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_27_small_round_glasses_S.jpg",
            "cells": [
              {
                "size": "23×31 · 桶S · (+29/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "28_downturned_puppy_S",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "温和下垂眼",
              "轻向右看",
              "暖棕瞳"
            ],
            "label": "28. 微垂狗狗眼轻右瞥 23×31",
            "sublabel": "23×31 微垂狗狗眼 · 找回消失双瞳并轻右瞥 · 精修 16 格 / 框外 0",
            "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_28_downturned_puppy_S.jpg",
            "cells": [
              {
                "size": "23×31 · 桶S · (+16/外0)",
                "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_before.jpg",
                "afterImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_after.jpg",
                "beforeCropImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_before_crop.jpg",
                "afterCropImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "全部 16 例均保留独立 before/after/before_crop/after_crop 文件，点击「脸部特写」可逐例直比眼部结构、视线方向与色阶还原。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "13_amber_look_right_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "大杏眼",
          "明显右看",
          "琥珀金棕",
          "左露眼白"
        ],
        "title": "#13 · 琥珀眸右看女性 61×82 [13_amber_look_right_L] · 琥珀金瞳明显右看 · 左露干净眼白",
        "tag": "Batch-2 · 桶L · d_eye=13.28",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_13_amber_look_right_L.jpg",
        "beforeLabel": "算法直出：左眼偏灰糊(H3/H16)，琥珀金色丢失，右眉散乱",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_before_crop.jpg",
        "afterLabel": "精修后：双瞳 r29~30 琥珀金棕(G10/G5)+黑瞳(H7)明显右移，左侧露出干净 H19 眼白，眉拱顺滑+柔化上唇",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/13_amber_look_right_L_after_crop.jpg",
        "note": "锁定 edit_roi=[5, 10, 65, 51]，实测框外越界改动=0 格（共精修 34 格）。首次覆盖 Bucket L（d_eye=13.28）向右极眺视线样本，双目琥珀色阶与右瞥视线精准对齐。"
      },
      {
        "code": "02",
        "sampleId": "14_child_round_front_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "幼童圆大眼",
          "正视镜头",
          "深棕高光"
        ],
        "title": "#14 · 东亚幼童圆大眼 63×84 [14_child_round_front_L] · 幼童对称大圆眼 · 双瞳高光点亮",
        "tag": "Batch-2 · 桶L · d_eye=13.14",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_14_child_round_front_L.jpg",
        "beforeLabel": "算法直出：右侧眼偏眯且不对称，眼白有灰红杂斑",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_before_crop.jpg",
        "afterLabel": "精修后：左右对称饱满圆瞳(H16/H7)+鼻侧对称高光(H2)+干净眼白，保留幼童稚气鼻唇与蓝衣",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/14_child_round_front_L_after_crop.jpg",
        "note": "锁定 edit_roi=[9, 11, 67, 53]，实测框外越界改动=0 格（共精修 14 格）。Bucket L 幼童圆眼特写（d_eye=13.14），消除右眼量化窄眯与杂斑，保留高光神采。"
      },
      {
        "code": "03",
        "sampleId": "15_wire_glasses_man_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "细金丝圆框",
          "正视清晰",
          "防镜框粘连"
        ],
        "title": "#15 · 金丝圆框眼镜男性 58×78 [15_wire_glasses_man_L] · 细金丝圆框镜眼分离 · 右眼重睁对称",
        "tag": "Batch-2 · 桶L · d_eye=13.37",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_15_wire_glasses_man_L.jpg",
        "beforeLabel": "算法直出：右眼量化塌陷成眯缝横线，细金丝圆框几乎消失",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_before_crop.jpg",
        "afterLabel": "精修后：双目重塑为对称清晰深棕杏眼；G4/G21 轻薄香槟金单格轮廓勾勒圆框与鼻梁桥，防粗黑框粘连",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/15_wire_glasses_man_L_after_crop.jpg",
        "note": "锁定 edit_roi=[8, 9, 64, 50]，实测框外越界改动=0 格（共精修 40 格）。验证超细金属线框在高格密度下的镜眼分离与肤色透底自然度。"
      },
      {
        "code": "04",
        "sampleId": "16_wink_right_closed_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "镜像Wink",
          "左绿瞳右闭线",
          "不对称"
        ],
        "title": "#16 · 右闭左睁绿眸Wink 58×78 [16_wink_right_closed_L] · 左绿宝石瞳高光 · 右闭眼流畅弯线",
        "tag": "Batch-2 · 桶L · d_eye=14.49",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_16_wink_right_closed_L.jpg",
        "beforeLabel": "算法直出：左眼框内含 E21 粉噪与杂斑，右 Wink 呈粗黑方糊块",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_before_crop.jpg",
        "afterLabel": "精修后：左眼 B12/B7/B25 祖母绿虹膜+黑瞳+干净眼白；右闭眼收细为 r33 流畅弯睫线(0 伪瞳孔)",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/16_wink_right_closed_L_after_crop.jpg",
        "note": "锁定 edit_roi=[7, 7, 66, 51]，实测框外越界改动=0 格（共精修 30 格）。与 Batch-1 左闭右睁构成对称镜像 Wink，强化单眼不对称眨眼样本覆盖。"
      },
      {
        "code": "05",
        "sampleId": "17_senior_warm_hooded_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "高龄褶皱眼皮",
          "钢蓝瞳",
          "银须皱纹"
        ],
        "title": "#17 · 银须老人钢蓝深眼窝 58×78 [17_senior_warm_hooded_L] · 银须老人深眼窝钢蓝瞳 · 明暗光影保真",
        "tag": "Batch-2 · 桶L · d_eye=13.54",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_17_senior_warm_hooded_L.jpg",
        "beforeLabel": "算法直出：银白浓眉融入肤色，深眼窝钢蓝瞳沦为黑泥",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_before_crop.jpg",
        "afterLabel": "精修后：左明 H11/H3、右暗 M2/H3 银眉清晰分离上睑；M3/H15 钢蓝瞳藏于深眼窝下，顺滑白须笑纹",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/17_senior_warm_hooded_L_after_crop.jpg",
        "note": "锁定 edit_roi=[6, 8, 66, 50]，实测框外越界改动=0 格（共精修 35 格）。高龄褶皱眼皮 + 银须 + 左右侧光照反差的高难度样本，严格保留原生受光明暗对比。"
      },
      {
        "code": "06",
        "sampleId": "18_dark_skin_woman_L",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶L",
          "深肤色对比",
          "正视镜头",
          "高光瞳孔"
        ],
        "title": "#18 · 深肤色女性正视 58×78 [18_dark_skin_woman_L] · 深肤色大杏眼 · 适度眼白与对称高光",
        "tag": "Batch-2 · 桶L · d_eye=14.51",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_18_dark_skin_woman_L.jpg",
        "beforeLabel": "算法直出：外角 A23 黄块过亮炸眼且杂有 M8 紫斑",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_before_crop.jpg",
        "afterLabel": "精修后：清除 M8/A23 噪点，精准还原深肤色对比下的黑瞳 H7+克制 H19/H11 眼白+H2 高光与饱满双唇",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/18_dark_skin_woman_L_after_crop.jpg",
        "note": "锁定 edit_roi=[5, 6, 67, 51]，实测框外越界改动=0 格（共精修 20 格）。补齐深肤色（Fitzpatrick VI 型）女性大眼正视高清样本。"
      },
      {
        "code": "07",
        "sampleId": "19_look_up_sky_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "明显向上看",
          "蓝宝石瞳",
          "下露眼白"
        ],
        "title": "#19 · 蓝眸平头仰视上瞥 46×62 [19_look_up_sky_M] · 蓝宝石瞳明显上瞥 · 下缘露出干净眼白",
        "tag": "Batch-2 · 桶M · d_eye=8.98",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_19_look_up_sky_M.jpg",
        "beforeLabel": "算法直出：左瞳误量化为亮紫 D25，与右眼蓝 C20 严重色差",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_before_crop.jpg",
        "afterLabel": "精修后：统一双瞳为 C20/C7 蓝宝石色并贴紧 r22 上睑高挂，r24 下缘稳定露出 H19/H10 下眼白",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/19_look_up_sky_M_after_crop.jpg",
        "note": "锁定 edit_roi=[6, 9, 46, 37]，实测框外越界改动=0 格（共精修 17 格）。典型向上仰视（upward gaze）样本，上贴黑瞳+下露眼白信号明确。"
      },
      {
        "code": "08",
        "sampleId": "20_bangs_occlude_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "发丝部分遮挡",
          "保原生发丝",
          "正视"
        ],
        "title": "#20 · 偏分碎刘海遮眉角 42×56 [20_bangs_occlude_M] · 100% 保原生碎刘海遮眉 · 清除 C18 蓝绿杂色",
        "tag": "Batch-2 · 桶M · d_eye=10.1",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_20_bangs_occlude_M.jpg",
        "beforeLabel": "算法直出：额头/领口残留 C18/B23/F7 彩噪，眼内掺 M9/F20 杂点",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_before_crop.jpg",
        "afterLabel": "精修后：严格不覆写任何一格刘海发丝；仅清除彩噪并均衡发帘下方深棕双瞳与微露眼角",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/20_bangs_occlude_M_after_crop.jpg",
        "note": "锁定 edit_roi=[1, 5, 44, 37]，实测框外越界改动=0 格（共精修 9 格）。严格执行第 1 条铁律（Hair/Bangs Zero Clobbering）的部分遮挡样本。"
      },
      {
        "code": "09",
        "sampleId": "21_laugh_crescent_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "月牙笑眼",
          "露齿笑",
          "禁止撑大圆眼"
        ],
        "title": "#21 · 爽朗大笑月牙眯眼 42×56 [21_laugh_crescent_M] · 爽朗月牙笑眼 · 单行洁白露齿笑",
        "tag": "Batch-2 · 桶M · d_eye=9.72",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_21_laugh_crescent_M.jpg",
        "beforeLabel": "算法直出：笑眼化成错位褐黑斑点，牙齿浑黄伴大块 H7 黑洞",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_before_crop.jpg",
        "afterLabel": "精修后：双目重塑为 r22 对称上弯月牙笑眼线+微笑高颧骨；r32 收束为单行 H1/H19 洁白齐整笑牙",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/21_laugh_crescent_M_after_crop.jpg",
        "note": "锁定 edit_roi=[5, 6, 47, 36]，实测框外越界改动=0 格（共精修 40 格）。严格遵循负样本约束：月牙笑眼禁止强行撑大画圆瞳。"
      },
      {
        "code": "10",
        "sampleId": "22_closed_peaceful_man_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "双目紧闭",
          "负样本",
          "禁画瞳孔"
        ],
        "title": "#22 · 闭目男性负样本 42×56 [22_closed_peaceful_man_M] · 双目闭眼负样本 · 零瞳孔零发丝蓝噪",
        "tag": "Batch-2 · 桶M · d_eye=9.49",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_22_closed_peaceful_man_M.jpg",
        "beforeLabel": "算法直出：闭眼线断裂模糊，黑发内混有大量 C18 深蓝杂格",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_before_crop.jpg",
        "afterLabel": "精修后：双目 r22 勾勒平滑柔顺下弧闭眼睫线（零瞳孔/零眼白），彻底清理发际与衣领 C18 杂格",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/22_closed_peaceful_man_M_after_crop.jpg",
        "note": "锁定 edit_roi=[5, 6, 45, 36]，实测框外越界改动=0 格（共精修 34 格）。闭眼负样本扩充至 2 例，消除发丝蓝偏噪点。"
      },
      {
        "code": "11",
        "sampleId": "23_left3q_indian_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸左看",
          "透视近大远小",
          "浓眉深瞳"
        ],
        "title": "#23 · 左转3/4侧脸南亚女性 46×62 [23_left3q_indian_M] · 左转 3/4 侧脸透视 · 近大远小左看",
        "tag": "Batch-2 · 桶M · d_eye=8.97",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_23_left3q_indian_M.jpg",
        "beforeLabel": "算法直出：远端左眼糊入黑发暗部，近端右眼带 H23 灰绿杂斑",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_before_crop.jpg",
        "afterLabel": "精修后：近端右眼清晰左看(H7 瞳+H19/H11 右露白)，远端左眼紧凑分明并摆脱发丝粘连",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/23_left3q_indian_M_after_crop.jpg",
        "note": "锁定 edit_roi=[5, 4, 50, 39]，实测框外越界改动=0 格（共精修 16 格）。补齐南亚深眉女左转 3/4 透视视角（与 Batch-1 右转 3/4 对称互补）。"
      },
      {
        "code": "12",
        "sampleId": "24_side_shadow_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "半脸阴影光照",
          "冰灰瞳",
          "不均光防漂白"
        ],
        "title": "#24 · 伦勃朗侧光冰灰瞳 42×56 [24_side_shadow_M] · 伦勃朗侧光 · 受光冰灰瞳与暗影克制可读",
        "tag": "Batch-2 · 桶M · d_eye=9.02",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_24_side_shadow_M.jpg",
        "beforeLabel": "算法直出：亮侧冰灰瞳偏粉紫(M8/F20)，暗侧右眼糊成一片褐泥",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_before_crop.jpg",
        "afterLabel": "精修后：亮侧还原冰灰虹膜(H15/H7)+干净 H19 眼白；暗侧仅用暗阶 M15/H6 微提瞳廓，绝不漂白暗脸",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/24_side_shadow_M_after_crop.jpg",
        "note": "锁定 edit_roi=[7, 7, 45, 35]，实测框外越界改动=0 格（共精修 12 格）。保留强烈明暗侧光反差，避免暗面强行提亮失真。"
      },
      {
        "code": "13",
        "sampleId": "25_wide_surprised_M",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "惊愕睁大",
          "四周露白",
          "挑眉"
        ],
        "title": "#25 · 惊愕睁大眼榛褐瞳 42×56 [25_wide_surprised_M] · 惊愕睁大榛褐瞳 · 四周白巩膜与挑眉",
        "tag": "Batch-2 · 桶M · d_eye=9.55",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_25_wide_surprised_M.jpg",
        "beforeLabel": "算法直出：宽大双眼夹杂 M11/M14/H20 脏粉灰点，轮廓模糊",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_before_crop.jpg",
        "afterLabel": "精修后：高挑对称双眉+上下清晰 H19/H11 白眼眶环绕 G7 榛褐虹膜与 H1 亮点高光",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/25_wide_surprised_M_after_crop.jpg",
        "note": "锁定 edit_roi=[3, 7, 47, 37]，实测框外越界改动=0 格（共精修 29 格）。补齐睁大惊愕态（surprised_wide）四周露白正样本。"
      },
      {
        "code": "14",
        "sampleId": "26_phoenix_upturned_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "上挑丹凤眼",
          "正视镜头",
          "低格防糊"
        ],
        "title": "#26 · 上挑丹凤眼女性 24×32 [26_phoenix_upturned_S] · 24×32 极低格上挑丹凤眼 · 清零 C12 蓝噪",
        "tag": "Batch-2 · 桶S · d_eye=5.42",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_26_phoenix_upturned_S.jpg",
        "beforeLabel": "算法直出：右眼误量化出深蓝 C12，发缘脸侧带 F7/B23/C18 杂点",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_before_crop.jpg",
        "afterLabel": "精修后：清除全部异色噪点，在 24×32 低格中用 H7/H16/H11/G17 精细勾出外挑细长丹凤眼型",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/26_phoenix_upturned_S_after_crop.jpg",
        "note": "锁定 edit_roi=[3, 4, 26, 21]，实测框外越界改动=0 格（共精修 16 格）。高难度 Bucket S（d_eye=5.42）微格眼型辨识度验证。"
      },
      {
        "code": "15",
        "sampleId": "27_small_round_glasses_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "圆框玳瑁眼镜",
          "低格镜眼分离",
          "正视"
        ],
        "title": "#27 · 玳瑁圆框眼镜女性 23×31 [27_small_round_glasses_S] · 23×31 极低格玳瑁圆框 · 打散黑条桥显瞳",
        "tag": "Batch-2 · 桶S · d_eye=5.46",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_27_small_round_glasses_S.jpg",
        "beforeLabel": "算法直出：眼镜糊成一条横贯鼻梁的 H7 黑砖，夹带 C18/B23/C12 杂点",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_before_crop.jpg",
        "afterLabel": "精修后：r11 保持 F11/G8 玳瑁圆框与鼻梁桥，r12 鼻梁恢复亮肤分离并显出镜片后 H7 瞳+H11 眼白",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/27_small_round_glasses_S_after_crop.jpg",
        "note": "锁定 edit_roi=[3, 3, 26, 20]，实测框外越界改动=0 格（共精修 29 格）。攻克 Bucket S（23×31）圆框眼镜不与眼鼻糊成黑块的难题。"
      },
      {
        "code": "16",
        "sampleId": "28_downturned_puppy_S",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "温和下垂眼",
          "轻向右看",
          "暖棕瞳"
        ],
        "title": "#28 · 微垂狗狗眼轻右瞥 23×31 [28_downturned_puppy_S] · 23×31 微垂狗狗眼 · 找回消失双瞳并轻右瞥",
        "tag": "Batch-2 · 桶S · d_eye=5.29",
        "refImg": "assets/v2.5.0-human-eye-dataset-b2/ref_28_downturned_puppy_S.jpg",
        "beforeLabel": "算法直出：双眼直接溶解进 G7/G13 肤色中变成“无眼”人脸",
        "beforeImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_before_crop.jpg",
        "afterLabel": "精修后：复原柔和微垂下垂眼（H11/H7 微右瞥+软褐下弧+明亮脸颊边缘），同步清零 C18 杂格",
        "afterImg": "assets/v2.5.0-human-eye-dataset-b2/28_downturned_puppy_S_after_crop.jpg",
        "note": "锁定 edit_roi=[2, 4, 25, 20]，实测框外越界改动=0 格（共精修 16 格）。针对算法直出把低对比低格狗狗眼完全抹平的极端退化进行彻底挽救。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "琥珀眸右看女性 61×82（桶L · d_eye=13.28）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_13_amber_look_right_L_inspect.png"
      },
      {
        "code": "S02",
        "title": "东亚幼童圆大眼 63×84（桶L · d_eye=13.14）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_14_child_round_front_L_inspect.png"
      },
      {
        "code": "S03",
        "title": "金丝圆框眼镜男性 58×78（桶L · d_eye=13.37）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_15_wire_glasses_man_L_inspect.png"
      },
      {
        "code": "S04",
        "title": "右闭左睁绿眸Wink 58×78（桶L · d_eye=14.49）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_16_wink_right_closed_L_inspect.png"
      },
      {
        "code": "S05",
        "title": "银须老人钢蓝深眼窝 58×78（桶L · d_eye=13.54）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_17_senior_warm_hooded_L_inspect.png"
      },
      {
        "code": "S06",
        "title": "深肤色女性正视 58×78（桶L · d_eye=14.51）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_18_dark_skin_woman_L_inspect.png"
      },
      {
        "code": "S07",
        "title": "蓝眸平头仰视上瞥 46×62（桶M · d_eye=8.98）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_19_look_up_sky_M_inspect.png"
      },
      {
        "code": "S08",
        "title": "偏分碎刘海遮眉角 42×56（桶M · d_eye=10.1）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_20_bangs_occlude_M_inspect.png"
      },
      {
        "code": "S09",
        "title": "爽朗大笑月牙眯眼 42×56（桶M · d_eye=9.72）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_21_laugh_crescent_M_inspect.png"
      },
      {
        "code": "S10",
        "title": "闭目男性负样本 42×56（桶M · d_eye=9.49）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_22_closed_peaceful_man_M_inspect.png"
      },
      {
        "code": "S11",
        "title": "左转3/4侧脸南亚女性 46×62（桶M · d_eye=8.97）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_23_left3q_indian_M_inspect.png"
      },
      {
        "code": "S12",
        "title": "伦勃朗侧光冰灰瞳 42×56（桶M · d_eye=9.02）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_24_side_shadow_M_inspect.png"
      },
      {
        "code": "S13",
        "title": "惊愕睁大眼榛褐瞳 42×56（桶M · d_eye=9.55）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_25_wide_surprised_M_inspect.png"
      },
      {
        "code": "S14",
        "title": "上挑丹凤眼女性 24×32（桶S · d_eye=5.42）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_26_phoenix_upturned_S_inspect.png"
      },
      {
        "code": "S15",
        "title": "玳瑁圆框眼镜女性 23×31（桶S · d_eye=5.46）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_27_small_round_glasses_S_inspect.png"
      },
      {
        "code": "S16",
        "title": "微垂狗狗眼轻右瞥 23×31（桶S · d_eye=5.29）4 联工作台",
        "img": "assets/v2.5.0-human-eye-dataset-b2/S_28_downturned_puppy_S_inspect.png"
      }
    ],
    "date": "2026-12-06 00:29"
  },
  {
    "id": "v2.4.10-human-eye-dataset-b1-r5",
    "version": "v2.4.10-human-eye-dataset-b1-r5",
    "build": "39-human-eye-dataset-b1-r5",
    "title": "Batch-1 第五轮定点微调（按 v2.4.9 批注精修 5 例 · 02/05/06/08 已入 🏆 Gold · 11/12/10 沿用附后）",
    "commit": "Rework 5 human eye dataset samples per v2.4.9 user feedback (Batch-1 R5) and preserve remaining untouched samples",
    "apkInfo": "4 例 🏆 Gold（02 Taylor / 05 爱因斯坦 / 06 闭眼 / 08 单眼皮男生）保持冻结；对 v2.4.9 你新退回的 5 例（01 赫本 / 03 仰视女孩 / 04 奥巴马 / 07 单眼眨眼 / 09 黑框眼镜）逐条定点微调并通过 0 越界校验；v2.4.9 尚未点审的 11 / 12 / 10 完整保留各自版本结果附在 #M01 末 3 行，方便你一并复审完结 Batch-1。",
    "directions": [
      "【R5 五例定点精度打磨】01 赫本收薄笑唇并增大黑瞳压暗眼白；03 仰视女孩 100% 撤回黑刘海/发丝覆盖、只洁面内五官；04 奥巴马把牙齿压薄回单行、双眉与横眯眼全部拉足 4 格长度；07 Wink 保持 6 格挑眉与微笑不动、右睁眼横向拉宽至 4~5 格自然比例；09 黑框眼镜收紧为 5 行紧凑柔圆框与 3 格温暖饱满杏眼。",
      "【4 Gold + 3 未改动基线零干扰】已入 Gold 的 `02/05/06/08` 与 v2.4.9 尚未标定的 `11/12/10` 均 100% 保持原网格像素零修改。",
      "【R4 → R5 直比核验】#M01 点「脸部特写」查看全 8 例待定样本（前 5 例为 R5 新改、后 3 例为沿用），#01~#05 独立对比卡直接对比 R4 → R5 改进。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-1 R5 终审总览矩阵（#01~#05 本轮精修 + #06~#08 为 11/12/10 沿用待审）",
        "tag": "Batch-1 R5 终审",
        "columns": [
          "算法直出 vs 当前精修（右格点 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "01_hepburn_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S",
              "大杏眼",
              "右侧前看",
              "深棕瞳",
              "睁眼"
            ],
            "label": "01. 赫本 45×60",
            "sublabel": "收薄微笑红唇 · 眼黑显著大于眼白 · R4批注: 嘴太厚 眼睛黑白占比不对 原画里眼黑明显比眼白多 · R5改 37 格 / 框外 0",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_01_hepburn_real.jpg",
            "cells": [
              {
                "size": "45×62 · 桶S · R5(+37/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "03_human_girl_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S/M",
              "圆大眼",
              "歪头直视",
              "黑棕瞳",
              "睁大眼"
            ],
            "label": "02. 女孩特写仰视 52×70",
            "sublabel": "100% 恢复原图黑刘海/发丝 · 保留俏皮五官 · R4批注: 头发不还原了 还没之前头发还原 · R5改 15 格 / 框外 0",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_03_human_girl_real.jpg",
            "cells": [
              {
                "size": "52×70 · 桶S · R5(+15/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "04_obama_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "中偏小眼",
              "正视镜头",
              "深棕瞳",
              "大笑眯眼"
            ],
            "label": "03. 奥巴马 52×65",
            "sublabel": "收薄 1 行笑牙 · 拉长对称 4 格眉与笑眯眼 · R4批注: 牙齿太厚了 眼睛眉毛长度不够 · R5改 57 格 / 框外 0",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_04_obama_real.jpg",
            "cells": [
              {
                "size": "52×65 · 桶S · R5(+57/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "07_wink_asym",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "不对称",
              "左闭右睁",
              "Wink 眨眼"
            ],
            "label": "04. 单眼眨眼女生 48×64",
            "sublabel": "保留 6 格长眉与对称微笑 · 拉长右睁眼成 4~5 格宽 · R4批注: 睁开的眼睛长度不够 · R5改 63 格 / 框外 0",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_07_wink_asym.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R5(+63/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "09_glasses_frame",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "黑框眼镜",
              "正视镜头",
              "镜框防粘连"
            ],
            "label": "05. 黑框眼镜女性 48×64",
            "sublabel": "紧凑 5 行柔圆黑框(r24~28) · 温暖 3 格饱满微笑杏眼 · R4批注: 待精修优化 · R5改 74 格 / 框外 0",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_09_glasses_frame.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R5(+74/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "11_blue_look_down",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "垂眸下看",
              "天蓝虹膜",
              "半垂上睑"
            ],
            "label": "06. 蓝眸垂眸女生 48×64 [沿用R4 · 待🏆Gold]",
            "sublabel": "v2.4.9 尚未标记，沿用 R4 精修结果附于本表便于一并点 🏆 Gold 或批注",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_11_blue_look_down.jpg",
            "cells": [
              {
                "size": "48×64 · 桶S · 沿用R4(+57/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/11_blue_look_down_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/11_blue_look_down_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/11_blue_look_down_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/11_blue_look_down_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "12_side3q_dark_skin",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸右看",
              "透视近大远小",
              "深肤色高光"
            ],
            "label": "07. 深肤色3/4侧脸 45×60 [沿用R4 · 待🏆Gold]",
            "sublabel": "v2.4.9 尚未标记，沿用 R4 精修结果附于本表便于一并点 🏆 Gold 或批注",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_12_side3q_dark_skin.jpg",
            "cells": [
              {
                "size": "45×60 · 桶M · 沿用R4(+64/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/12_side3q_dark_skin_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/12_side3q_dark_skin_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/12_side3q_dark_skin_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/12_side3q_dark_skin_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "10_green_look_left",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显左看",
              "绿/琥珀虹膜",
              "右露眼白"
            ],
            "label": "08. 绿眸左看女生 48×64 [沿用R3 · 待🏆Gold]",
            "sublabel": "R3 批注「还不错」且 v2.4.9 尚未点击，沿用 R3 结果便于一键点 🏆 Gold",
            "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_10_green_look_left.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · 沿用R3(+39/外0)",
                "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/10_green_look_left_before.jpg",
                "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/10_green_look_left_after.jpg",
                "beforeCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/10_green_look_left_before_crop.jpg",
                "afterCropImg": "assets/v2.4.10-human-eye-dataset-b1-r5/10_green_look_left_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "提示：本次已将 v2.4.9 漏掉的 `11_blue_look_down`、`12_side3q_dark_skin` 与 `10_green_look_left` 也一并列在 06~08 行，点完这 8 行 Batch-1 就全部终审收官。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "01_hepburn_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S",
          "大杏眼",
          "右侧前看",
          "深棕瞳",
          "睁眼"
        ],
        "title": "#01 · 赫本 45×60 [01_hepburn_real] · 收薄微笑红唇 · 眼黑显著大于眼白",
        "tag": "R5 精修 · 桶S · d_eye=5.04",
        "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_01_hepburn_real.jpg",
        "beforeLabel": "R4 上轮精修 (特写 · R4 8 格红唇偏厚、F16 浅块使眼白过亮显少黑瞳)",
        "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_r4_crop.jpg",
        "afterLabel": "R5 返工精修 (特写 · 唇部收薄为 r20 一行 3 格 F8+两侧 M14 扬角，r21 仅居中 F19 一格下唇高光；r14 改 H6/H7 2 格深瞳主导+柔暗内角 G14/G21)",
        "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/01_hepburn_real_after_crop.jpg",
        "note": "R4 人工批注：「嘴太厚 眼睛黑白占比不对 原画里眼黑明显比眼白多」。锁定 edit_roi=[5, 14, 28, 33]，实测框外越界改动=0 格。针对 R4「嘴太厚 眼睛黑白占比不对 原画里眼黑明显比眼白多」：保留 R4 浓眉与挺鼻，按赫本杏眼真实黑多白少比例精调。"
      },
      {
        "code": "02",
        "sampleId": "03_human_girl_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S/M",
          "圆大眼",
          "歪头直视",
          "黑棕瞳",
          "睁大眼"
        ],
        "title": "#02 · 女孩特写仰视 52×70 [03_human_girl_real] · 100% 恢复原图黑刘海/发丝 · 保留俏皮五官",
        "tag": "R5 精修 · 桶S · d_eye=3.0",
        "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_03_human_girl_real.jpg",
        "beforeLabel": "R4 上轮精修 (特写 · R4 眉眼提亮覆盖了 (6,29)(9,32) 等原生黑刘海格)",
        "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_r4_crop.jpg",
        "afterLabel": "R5 返工精修 (特写 · 彻底不碰任何发际/刘海格子，100% 还原算法直出原生黑发轮廓；只清脸内 M8/E21 紫污斑并保留双 H7 黑瞳、小翘鼻与珊瑚粉嘴)",
        "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/03_human_girl_real_after_crop.jpg",
        "note": "R4 人工批注：「头发不还原了 还没之前头发还原」。锁定 edit_roi=[1, 23, 19, 37]，实测框外越界改动=0 格。针对 R4「头发不还原了 还没之前头发还原」：一条发丝都没动，原汁原味保住齐刘海和发丝。"
      },
      {
        "code": "03",
        "sampleId": "04_obama_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "中偏小眼",
          "正视镜头",
          "深棕瞳",
          "大笑眯眼"
        ],
        "title": "#03 · 奥巴马 52×65 [04_obama_real] · 收薄 1 行笑牙 · 拉长对称 4 格眉与笑眯眼",
        "tag": "R5 精修 · 桶S · d_eye=6.12",
        "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_04_obama_real.jpg",
        "beforeLabel": "R4 上轮精修 (特写 · R4 双行白牙过厚、3 格眉与眯眼偏短)",
        "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_r4_crop.jpg",
        "afterLabel": "R5 返工精修 (特写 · 双眉 r8 与横眯眼 r10 左右均舒展拉长至 4 格完整对称列(c21~24 ↔ c27~30)；白牙收敛回 r17 单行 H11/H2/H11 + r16 嘴角扬起)",
        "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/04_obama_real_after_crop.jpg",
        "note": "R4 人工批注：「牙齿太厚了 眼睛眉毛长度不够」。锁定 edit_roi=[0, 16, 26, 34]，实测框外越界改动=0 格。针对 R4「牙齿太厚了 眼睛眉毛长度不够」：牙齿不再发胖，眉眼长度拉齐且延续 3D 立体鼻梁。"
      },
      {
        "code": "04",
        "sampleId": "07_wink_asym",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "不对称",
          "左闭右睁",
          "Wink 眨眼"
        ],
        "title": "#04 · 单眼眨眼女生 48×64 [07_wink_asym] · 保留 6 格长眉与对称微笑 · 拉长右睁眼成 4~5 格宽",
        "tag": "R5 精修 · 桶M · d_eye=8.58",
        "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_07_wink_asym.jpg",
        "beforeLabel": "R4 上轮精修 (特写 · R4 仅 1 格 H7 + 浅边睁眼长度明显偏短)",
        "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_r4_crop.jpg",
        "afterLabel": "R5 返工精修 (特写 · 左闭眼/6格弯眉/8列微笑 100% 不动；右睁眼沿 r26~27 拉宽为 4~5 格完整杏眼(上睫 G8/H6/H6/G8 + 下眼 G1/H7/H6/G1))",
        "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/07_wink_asym_after_crop.jpg",
        "note": "R4 人工批注：「睁开的眼睛长度不够」。锁定 edit_roi=[12, 12, 47, 38]，实测框外越界改动=0 格。针对 R4「睁开的眼睛长度不够」：让右侧睁开眼宽度与左侧闭眼长度及实拍照片眼裂比例完全匹敌。"
      },
      {
        "code": "05",
        "sampleId": "09_glasses_frame",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "黑框眼镜",
          "正视镜头",
          "镜框防粘连"
        ],
        "title": "#05 · 黑框眼镜女性 48×64 [09_glasses_frame] · 紧凑 5 行柔圆黑框(r24~28) · 温暖 3 格饱满微笑杏眼",
        "tag": "R5 精修 · 桶M · d_eye=8.36",
        "refImg": "assets/v2.4.10-human-eye-dataset-b1-r5/ref_09_glasses_frame.jpg",
        "beforeLabel": "R4 上轮精修 (特写 · R4 6 行大框略笨、镜内 1 格小点瞳略单薄)",
        "beforeImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_r4_crop.jpg",
        "afterLabel": "R5 返工精修 (特写 · 镜框收紧回原图比例 5 行高度 r24~28（去底层 r29 还原清晰脸颊）+ 对称鼻梁桥；镜内改画饱满满格 H6/H7/H6 温暖微笑杏眼)",
        "afterImg": "assets/v2.4.10-human-eye-dataset-b1-r5/09_glasses_frame_after_crop.jpg",
        "note": "R4 人工批注：「待精修优化」。锁定 edit_roi=[10, 11, 46, 38]，实测框外越界改动=0 格。针对 R4 重修反馈：把眼镜框收敛轻巧，并让镜片后的双眼更温和、立体、饱满。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（R5 返工后 · d_eye=5.04）4 联工作台",
        "img": "assets/v2.4.10-human-eye-dataset-b1-r5/S_01_hepburn_real_r5_inspect.png"
      },
      {
        "code": "S02",
        "title": "女孩特写仰视 52×70（R5 返工后 · d_eye=3.0）4 联工作台",
        "img": "assets/v2.4.10-human-eye-dataset-b1-r5/S_03_human_girl_real_r5_inspect.png"
      },
      {
        "code": "S03",
        "title": "奥巴马 52×65（R5 返工后 · d_eye=6.12）4 联工作台",
        "img": "assets/v2.4.10-human-eye-dataset-b1-r5/S_04_obama_real_r5_inspect.png"
      },
      {
        "code": "S04",
        "title": "单眼眨眼女生 48×64（R5 返工后 · d_eye=8.58）4 联工作台",
        "img": "assets/v2.4.10-human-eye-dataset-b1-r5/S_07_wink_asym_r5_inspect.png"
      },
      {
        "code": "S05",
        "title": "黑框眼镜女性 48×64（R5 返工后 · d_eye=8.36）4 联工作台",
        "img": "assets/v2.4.10-human-eye-dataset-b1-r5/S_09_glasses_frame_r5_inspect.png"
      }
    ],
    "date": "2026-12-05 23:29"
  },
  {
    "id": "v2.4.9-human-eye-dataset-b1-r4",
    "version": "v2.4.9-human-eye-dataset-b1-r4",
    "build": "38-human-eye-dataset-b1-r4",
    "title": "Batch-1 第四轮深度精修（4 例已入 🏆 Gold · 本版精修余下 7 例 + 10 保留待 🏆 Gold）",
    "commit": "Rework 7 human eye dataset samples per R3 review (Batch-1 R4) after locking 05/08 as Gold",
    "apkInfo": "已累计冻结 4 例 🏆 Gold（02 Taylor / 05 爱因斯坦 / 06 闭眼 / 08 单眼皮男生）；对 R3 提出清晰意见的 7 例（01/03/04/07/09/11/12）依据原图 3×3 子像素亮度实测完成深度重构；你在 R3 批注「还不错」的 `10_green_look_left` 完整保留 R3 附于第 8 行便于直接 🏆 Gold。",
    "directions": [
      "【Gold 已入库 4 例】`02_taylor_real`、`05_einstein_real`、`06_closed_eyes`、`08_small_monolid` 均已通过 `sync_dataset_reviews.py` 写入 `dataset_status: \"gold\"`，像素永久冻结不改。",
      "【7 例围绕神韵与解剖深度返工】01 赫本改扬角微笑红唇；03 女孩孤立双瞳去边条并补小翘鼻与樱桃嘴；04 奥巴马重筑 r8~r18 笑脸高比例+3D 鼻子+U 形大笑露齿；07 Wink 只将弯眉延展至 6 格；09 黑框眼镜重画柔和圆角细框与自然暖调杏眼；11 蓝眸垂眸冻住眼型只修直顺鼻梁/粉唇/净面；12 深肤色侧脸按原图 3×3 子像素实测去掉单侧反拉亮白。",
      "【直出→R4 & R3→R4 双对比】#M01 矩阵切「脸部特写」查看直出→R4（含 #08 `10_green_look_left` 待点 🏆 Gold），下方 #01~#07 对比卡直接对比 R3 上轮→R4 返工效果。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-1 R4 终审总览矩阵（#01~#07 本轮重塑 + #08 为 10 绿眸待点 🏆 Gold）",
        "tag": "Batch-1 R4 终审",
        "columns": [
          "算法直出 vs R4 精修（右格点 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "01_hepburn_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S",
              "大杏眼",
              "右侧前看",
              "深棕瞳",
              "睁眼"
            ],
            "label": "01. 赫本 45×60",
            "sublabel": "赫本微笑唇形重塑 · 延续浓眉鼻梁 · R3批注: 笑脸的嘴型呢 很明显是微笑的 · R4改 33 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_01_hepburn_real.jpg",
            "cells": [
              {
                "size": "45×62 · 桶S · R4(+33/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "03_human_girl_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S/M",
              "圆大眼",
              "歪头直视",
              "黑棕瞳",
              "睁大眼"
            ],
            "label": "02. 女孩特写仰视 52×70",
            "sublabel": "歪头少女眼+鼻+嘴整套清理重绘 · R3批注: 眼睛整体不好看    鼻子 嘴巴 · R4改 22 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_03_human_girl_real.jpg",
            "cells": [
              {
                "size": "52×70 · 桶S · R4(+22/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "04_obama_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "中偏小眼",
              "正视镜头",
              "深棕瞳",
              "大笑眯眼"
            ],
            "label": "03. 奥巴马 52×65",
            "sublabel": "恢复真实笑眼脸高比例 · 3D 鼻梁鼻翼 · 大弧度露齿大笑 · R3批注: 人家是在校的 画出来和什么一样了 鼻子也没有 嘴型也不是微笑的 · R4改 49 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_04_obama_real.jpg",
            "cells": [
              {
                "size": "52×65 · 桶S · R4(+49/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "07_wink_asym",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "不对称",
              "左闭右睁",
              "Wink 眨眼"
            ],
            "label": "04. 单眼眨眼女生 48×64",
            "sublabel": "只加长优雅挑眉至 6 格弧长（眼睛嘴不动） · R3批注: 可以 但是眉毛短了 · R4改 62 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_07_wink_asym.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R4(+62/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "09_glasses_frame",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "黑框眼镜",
              "正视镜头",
              "镜框防粘连"
            ],
            "label": "05. 黑框眼镜女性 48×64",
            "sublabel": "还原柔润方圆框眼镜 · 暖褐自然微笑杏眼 · R3批注: 眼镜不还原 眼睛太丑 · R4改 71 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_09_glasses_frame.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R4(+71/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "11_blue_look_down",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "垂眸下看",
              "天蓝虹膜",
              "半垂上睑"
            ],
            "label": "06. 蓝眸垂眸女生 48×64",
            "sublabel": "延续歪头垂眸眼位 · 精修直顺鼻梁 + 粉嫩嘴唇 + 净面 · R3批注: 嘴巴 鼻子 面部整体 · R4改 57 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_11_blue_look_down.jpg",
            "cells": [
              {
                "size": "48×64 · 桶S · R4(+57/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "12_side3q_dark_skin",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸右看",
              "透视近大远小",
              "深肤色高光"
            ],
            "label": "07. 深肤色3/4侧脸 45×60",
            "sublabel": "消除强加眼白反拉 · 回归原图真实深瞳 3/4 视向 · R3批注: 视线方向偏了 · R4改 64 格 / 框外 0",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_12_side3q_dark_skin.jpg",
            "cells": [
              {
                "size": "45×60 · 桶M · R4(+64/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "10_green_look_left",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显左看",
              "绿/琥珀虹膜",
              "右露眼白"
            ],
            "label": "08. 绿眸左看女生 48×64 [保留R3待🏆Gold]",
            "sublabel": "你在 R3 批注「还不错」，完整保留 R3 结果附于末行便于一键点 🏆 Gold",
            "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_10_green_look_left.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · 沿用R3(+39/外0)",
                "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/10_green_look_left_before.jpg",
                "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/10_green_look_left_after.jpg",
                "beforeCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/10_green_look_left_before_crop.jpg",
                "afterCropImg": "assets/v2.4.9-human-eye-dataset-b1-r4/10_green_look_left_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "已有 4 例锁定 Gold；余下 8 例若全通过即集齐 Batch-1 全套 12 例黄金种子样本，随后直接启动 Batch-2/3 扩充与 RTX 5070 训练！"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "01_hepburn_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S",
          "大杏眼",
          "右侧前看",
          "深棕瞳",
          "睁眼"
        ],
        "title": "#01 · 赫本 45×60 [01_hepburn_real] · 赫本微笑唇形重塑 · 延续浓眉鼻梁",
        "tag": "R4 精修 · 桶S · d_eye=5.04",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_01_hepburn_real.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 平直双层红块欠缺微笑唇角上扬弧线)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · r20 拉宽为 5 格上扬正红微笑弧线(F19/F8/F8/F8/F19)，r21 收窄为 3 格下唇(F19/F15/F19)，嘴角明显挑起微笑)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/01_hepburn_real_after_crop.jpg",
        "note": "R3 人工批注：「笑脸的嘴型呢 很明显是微笑的」。锁定 edit_roi=[5, 14, 28, 33]，实测框外越界改动=0 格。针对 R3「笑脸的嘴型呢 很明显是微笑的」：保留 R3 已完善的浓眉、眼神与鼻梁，把口型改为上宽 5 格扬角+下窄 3 格的古典微笑红唇。"
      },
      {
        "code": "02",
        "sampleId": "03_human_girl_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S/M",
          "圆大眼",
          "歪头直视",
          "黑棕瞳",
          "睁大眼"
        ],
        "title": "#02 · 女孩特写仰视 52×70 [03_human_girl_real] · 歪头少女眼+鼻+嘴整套清理重绘",
        "tag": "R4 精修 · 桶S · d_eye=3.0",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_03_human_girl_real.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 眼旁暗边融发、缺小鼻子、嘴唇只剩 1 颗红点)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 左右圆眼周缘全用通透 A23/F16 肤色与黑发/刘海干净孤立；新增斜角秀气鼻梁高光(G1/F17/G4)；扩展 4 格粉嫩倾斜樱桃唇)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/03_human_girl_real_after_crop.jpg",
        "note": "R3 人工批注：「眼睛整体不好看    鼻子 嘴巴」。锁定 edit_roi=[1, 23, 19, 37]，实测框外越界改动=0 格。针对 R3「眼睛整体不好看 鼻子 嘴巴」：去掉拖垮眼型的深色外延条，让双瞳自然独立，同时把缺位的小翘鼻与小嘴巴完整画出来。"
      },
      {
        "code": "03",
        "sampleId": "04_obama_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "中偏小眼",
          "正视镜头",
          "深棕瞳",
          "大笑眯眼"
        ],
        "title": "#03 · 奥巴马 52×65 [04_obama_real] · 恢复真实笑眼脸高比例 · 3D 鼻梁鼻翼 · 大弧度露齿大笑",
        "tag": "R4 精修 · 桶S · d_eye=6.12",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_04_obama_real.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 整体像憋屈皱脸、无鼻子结构、直排平牙不是大笑弧)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 双眉上归 r8、r9 亮眼皮隔离、笑眼归 r10；r11~14 完整勾出立挺鼻梁高光(G2/F16)+深棕鼻翼；r15~18 重构 U 形上扬露齿大笑)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/04_obama_real_after_crop.jpg",
        "note": "R3 人工批注：「人家是在校的 画出来和什么一样了 鼻子也没有 嘴型也不是微笑的」。锁定 edit_roi=[0, 16, 26, 34]，实测框外越界改动=0 格。针对 R3「人家是在笑的 / 鼻子也没有 / 嘴型也不是微笑的」：彻底推翻死板平排结构，画出标志性宽 U 形开心大笑嘴型与立体鼻子。"
      },
      {
        "code": "04",
        "sampleId": "07_wink_asym",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "不对称",
          "左闭右睁",
          "Wink 眨眼"
        ],
        "title": "#04 · 单眼眨眼女生 48×64 [07_wink_asym] · 只加长优雅挑眉至 6 格弧长（眼睛嘴不动）",
        "tag": "R4 精修 · 桶M · d_eye=8.58",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_07_wink_asym.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 眉眼嘴整体可以，就是两道眉毛太短)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 仅将左右挑眉弧长向内外延展至各 6 格(c17~22 与 c27~32)，眼睛/脸颊/8列对称微笑唇像素与 R3 100% 一致)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/07_wink_asym_after_crop.jpg",
        "note": "R3 人工批注：「可以 但是眉毛短了」。锁定 edit_roi=[12, 12, 47, 38]，实测框外越界改动=0 格。针对 R3「可以 但是眉毛短了」：严格零改动已过关的 Wink 双眼和对称微笑，只把短眉舒展成自然修长的弯眉。"
      },
      {
        "code": "05",
        "sampleId": "09_glasses_frame",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "黑框眼镜",
          "正视镜头",
          "镜框防粘连"
        ],
        "title": "#05 · 黑框眼镜女性 48×64 [09_glasses_frame] · 还原柔润方圆框眼镜 · 暖褐自然微笑杏眼",
        "tag": "R4 精修 · 桶M · d_eye=8.36",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_09_glasses_frame.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 硬死方框像铁栏杆、双瞳配过白方块太丑)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 围绕中轴 c24 改画贴合原图曲线的柔圆拐角细黑框(H6/H5/G17)；镜后改绘温暖自然微笑杏眼(G14/H7/G14)，零惨白死方块)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/09_glasses_frame_after_crop.jpg",
        "note": "R3 人工批注：「眼镜不还原 眼睛太丑」。锁定 edit_roi=[10, 11, 46, 38]，实测框外越界改动=0 格。针对 R3「眼镜不还原 眼睛太丑」：放弃机械 100% 死直角方盒与吓人 H19 白块，用细腻弧角镜框+温柔暖眼忠实还原原照神态。"
      },
      {
        "code": "06",
        "sampleId": "11_blue_look_down",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "垂眸下看",
          "天蓝虹膜",
          "半垂上睑"
        ],
        "title": "#06 · 蓝眸垂眸女生 48×64 [11_blue_look_down] · 延续歪头垂眸眼位 · 精修直顺鼻梁 + 粉嫩嘴唇 + 净面",
        "tag": "R4 精修 · 桶S · d_eye=5.87",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_11_blue_look_down.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 鼻子线断、嘴巴灰紫发黑泥糊、右颊偏黄发条杂色)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 完整保留 R3 获准的 r23/r24 一高一低垂眸蓝瞳；r25~29 用 G1 顺滑斜连精致小鼻梁与鼻孔，r31~33 改为干净粉红柔唇并清理颊颌暗斑)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/11_blue_look_down_after_crop.jpg",
        "note": "R3 人工批注：「嘴巴 鼻子 面部整体」。锁定 edit_roi=[9, 12, 41, 36]，实测框外越界改动=0 格。针对 R3「嘴巴 鼻子 面部整体」：把 R3 已经到位的双眸冻住不动，集中梳理鼻梁连续高光、温柔粉唇和整洁面部肌理。"
      },
      {
        "code": "07",
        "sampleId": "12_side3q_dark_skin",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸右看",
          "透视近大远小",
          "深肤色高光"
        ],
        "title": "#07 · 深肤色3/4侧脸 45×60 [12_side3q_dark_skin] · 消除强加眼白反拉 · 回归原图真实深瞳 3/4 视向",
        "tag": "R4 精修 · 桶M · d_eye=6.98",
        "refImg": "assets/v2.4.9-human-eye-dataset-b1-r4/ref_12_side3q_dark_skin.jpg",
        "beforeLabel": "R3 上轮精修 (特写 · 单侧加亮眼白反而拉偏真实黑瞳视线方向)",
        "beforeImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_r3_crop.jpg",
        "afterLabel": "R4 返工精修 (特写 · 按原图 3×3 子像素亮度映射实测：近眼恢复深褐对称眼窝与双格黑棕瞳(H7/H6)，远眼黑瞳精准落在 c34(H7)+c33 柔和内过渡(G21)，鼻骨唇须保持不动)",
        "afterImg": "assets/v2.4.9-human-eye-dataset-b1-r4/12_side3q_dark_skin_after_crop.jpg",
        "note": "R3 人工批注：「视线方向偏了」。锁定 edit_roi=[4, 12, 42, 40]，实测框外越界改动=0 格。针对 R3「视线方向偏了」：经原图 3×3 子像素实测证实远眼黑瞳中心就在 c34、近眼呈柔和对称深棕，去掉强加侧白后自然直视感立正。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（R4 返工后 · d_eye=5.04）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_01_hepburn_real_r4_inspect.png"
      },
      {
        "code": "S02",
        "title": "女孩特写仰视 52×70（R4 返工后 · d_eye=3.0）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_03_human_girl_real_r4_inspect.png"
      },
      {
        "code": "S03",
        "title": "奥巴马 52×65（R4 返工后 · d_eye=6.12）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_04_obama_real_r4_inspect.png"
      },
      {
        "code": "S04",
        "title": "单眼眨眼女生 48×64（R4 返工后 · d_eye=8.58）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_07_wink_asym_r4_inspect.png"
      },
      {
        "code": "S05",
        "title": "黑框眼镜女性 48×64（R4 返工后 · d_eye=8.36）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_09_glasses_frame_r4_inspect.png"
      },
      {
        "code": "S06",
        "title": "蓝眸垂眸女生 48×64（R4 返工后 · d_eye=5.87）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_11_blue_look_down_r4_inspect.png"
      },
      {
        "code": "S07",
        "title": "深肤色3/4侧脸 45×60（R4 返工后 · d_eye=6.98）4 联工作台",
        "img": "assets/v2.4.9-human-eye-dataset-b1-r4/S_12_side3q_dark_skin_r4_inspect.png"
      }
    ],
    "date": "2026-12-05 19:01"
  },
  {
    "id": "v2.4.8-human-eye-dataset-b1-r3",
    "version": "v2.4.8-human-eye-dataset-b1-r3",
    "build": "37-human-eye-dataset-b1-r3",
    "title": "Batch-1 第三轮精细返工（8 例按 R2 批注精准补短 · 05/08 保留 R2 结果待 🏆 Gold）",
    "commit": "Rework 8 human eye dataset samples per R2 review feedback (Batch-1 R3) and preserve approved R2/Gold baselines",
    "apkInfo": "已冻结 `02_taylor_real` / `06_closed_eyes` 为 🏆 Gold；对 R2 点出的 8 例（01/03/04/07/09/10/11/12）逐一精准返工并保持框外严格 0 格改动；未挑剔的 `05_einstein_real`（R2 漏选）与 `08_small_monolid`（批注「看着效果还可以」）沿用 R2 结果附于矩阵末两行，方便你一并点选 🏆 入训练集 (Gold)。",
    "directions": [
      "【精确按 R2 批注聚焦修复】01 赫本补浓眉与笔直鼻梁、03 仰视女孩删大白块还自然亮黑瞳、04 奥巴马插入整行亮眼皮隔离眉眼、07 Wink 改弯眉+居中甜眼+100% 镜像笑嘴、09 黑框眼镜重绘全对称框与正视双瞳、10 绿眸收细拱眉、11 蓝眸垂眸改回原图歪头一高一低大小眼、12 深肤色侧脸反转回正视镜头眼神。",
      "【不瞎改已满意样本】`02_taylor_real` / `06_closed_eyes`（R1 Gold）与 `05_einstein_real` / `08_small_monolid`（R2 未否定）均 100% 保留原有像素零改动。",
      "【R2 → R3 直比工作流】#M01 矩阵点「脸部特写」查看直出→R3（含 05/08 待 Gold），下方 #01~#08 对比卡直接对比 R2 上轮→R3 返工效果。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-1 R3 终审总览矩阵（#01~#08 本轮精修 + #09~#10 为 05/08 R2 待 Gold 确认）",
        "tag": "Batch-1 R3 终审",
        "columns": [
          "算法直出 vs R3 终稿（右格点 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "01_hepburn_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S",
              "大杏眼",
              "右侧前看",
              "深棕瞳",
              "睁眼"
            ],
            "label": "01. 赫本 45×60",
            "sublabel": "赫本经典浓眉 · 眉眼分离 · 鼻梁鼻尖重塑 · R2批注: 眉毛看不清 鼻子形状不清楚 · R3改 33 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_01_hepburn_real.jpg",
            "cells": [
              {
                "size": "45×62 · 桶S · R3(+33/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "03_human_girl_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S/M",
              "圆大眼",
              "歪头直视",
              "黑棕瞳",
              "睁大眼"
            ],
            "label": "02. 女孩特写仰视 52×70",
            "sublabel": "取消过白大片眼白 · 自然歪头黑亮圆瞳 · R2批注: 眼白和眼黑一样大 逗我呢 · R3改 13 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_03_human_girl_real.jpg",
            "cells": [
              {
                "size": "52×70 · 桶S · R3(+13/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "04_obama_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "中偏小眼",
              "正视镜头",
              "深棕瞳",
              "大笑眯眼"
            ],
            "label": "03. 奥巴马 52×65",
            "sublabel": "眉(r9)与横眯眼(r11)之间插入整行亮眼皮隔离(r10) · R2批注: 眼睛和眉毛没区分开 · R3改 34 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_04_obama_real.jpg",
            "cells": [
              {
                "size": "52×65 · 桶S · R3(+34/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "07_wink_asym",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "不对称",
              "左闭右睁",
              "Wink 眨眼"
            ],
            "label": "04. 单眼眨眼女生 48×64",
            "sublabel": "优雅阶梯挑眉 · 正视甜美睁眼 · 100% 镜像对称微笑 · R2批注: 眉毛弧线 睁开的眼睛不好看 嘴巴都不是对称的 · R3改 62 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_07_wink_asym.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R3(+62/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "09_glasses_frame",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "黑框眼镜",
              "正视镜头",
              "镜框防粘连"
            ],
            "label": "05. 黑框眼镜女性 48×64",
            "sublabel": "100% 对称闭合矩形黑框 · 居中正视双瞳 · R2批注: 眼镜不对称 眼睛视线 对称 · R3改 68 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_09_glasses_frame.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R3(+68/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "10_green_look_left",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显左看",
              "绿/琥珀虹膜",
              "右露眼白"
            ],
            "label": "06. 绿眸左看女生 48×64",
            "sublabel": "保留绿眸左看与对称嘴 · 精修轻柔对称细弯眉 · R2批注: 还不错 眉毛精修一下 · R3改 39 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_10_green_look_left.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R3(+39/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "11_blue_look_down",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "垂眸下看",
              "天蓝虹膜",
              "半垂上睑"
            ],
            "label": "07. 蓝眸垂眸女生 48×64",
            "sublabel": "还原歪头高低眼位(r23 vs r24)与大小差异 · R2批注: 眼睛位置 大小 · R3改 23 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_11_blue_look_down.jpg",
            "cells": [
              {
                "size": "48×64 · 桶S · R3(+23/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "12_side3q_dark_skin",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸右看",
              "透视近大远小",
              "深肤色高光"
            ],
            "label": "08. 深肤色3/4侧脸 45×60",
            "sublabel": "校正 3/4 侧脸正对镜头视线（按原图子格亮度分布） · R2批注: 视线方向偏了 · R3改 67 格 / 框外 0",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_12_side3q_dark_skin.jpg",
            "cells": [
              {
                "size": "45×60 · 桶M · R3(+67/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "05_einstein_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "深眼窝",
              "正视微左",
              "黑白深瞳",
              "温和睁眼"
            ],
            "label": "09. 爱因斯坦 56×68 [保留R2待🏆Gold]",
            "sublabel": "R2 正视校正已完成（上一轮未点击确认），本条未改动直接附上便于点 🏆 Gold",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_05_einstein_real.jpg",
            "cells": [
              {
                "size": "56×69 · 桶M · 沿用R2(+22/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/05_einstein_real_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/05_einstein_real_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/05_einstein_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/05_einstein_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "08_small_monolid",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "单眼皮小眼",
              "正视镜头",
              "防撑大圆眼"
            ],
            "label": "10. 单眼皮男生 36×48 [保留R2待🏆Gold]",
            "sublabel": "你在 R2 批注「这个看着效果还可以」，已完整保留 R2 结果便于一并点 🏆 Gold",
            "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_08_small_monolid.jpg",
            "cells": [
              {
                "size": "36×48 · 桶M · 沿用R2(+18/外0)",
                "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/08_small_monolid_before.jpg",
                "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/08_small_monolid_after.jpg",
                "beforeCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/08_small_monolid_before_crop.jpg",
                "afterCropImg": "assets/v2.4.8-human-eye-dataset-b1-r3/08_small_monolid_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "提示：本次在矩阵末尾把 `05_einstein_real` 与 `08_small_monolid` 也并入了，直接顺手点下 🏆 Gold 就凑齐全部 12 例的状态统计。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "01_hepburn_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S",
          "大杏眼",
          "右侧前看",
          "深棕瞳",
          "睁眼"
        ],
        "title": "#01 · 赫本 45×60 [01_hepburn_real] · 赫本经典浓眉 · 眉眼分离 · 鼻梁鼻尖重塑",
        "tag": "R3 精修 · 桶S · d_eye=5.04",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_01_hepburn_real.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · 眉毛偏淡看不清、鼻骨与鼻头混合略模糊)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · r12 勾出清晰浓黑眉弓(H16/H6/G8) + r13 F17 明亮上眼皮隔开眉毛；c26 G2 笔直鼻梁高光 + r18 G14/G7 精致鼻尖)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/01_hepburn_real_after_crop.jpg",
        "note": "R2 人工批注：「眉毛看不清 鼻子形状不清楚」。锁定 edit_roi=[5, 14, 28, 33]，实测框外越界改动=0 格。针对 R2「眉毛看不清 鼻子形状不清楚」：保留 R2 满意的横向红唇与双瞳，补回赫本辨识度最高的浓眉与挺拔鼻梁轮廓。"
      },
      {
        "code": "02",
        "sampleId": "03_human_girl_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S/M",
          "圆大眼",
          "歪头直视",
          "黑棕瞳",
          "睁大眼"
        ],
        "title": "#02 · 女孩特写仰视 52×70 [03_human_girl_real] · 取消过白大片眼白 · 自然歪头黑亮圆瞳",
        "tag": "R3 精修 · 桶S · d_eye=3.0",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_03_human_girl_real.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · H10 亮白方块把眼白点得和黑瞳一样大)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 彻底删去 H10 亮白块，双瞳保留 1 格 H7 纯黑圆瞳 + 邻侧 H6 外眼角，周围全部柔和回归 A23 通透暖肤色)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/03_human_girl_real_after_crop.jpg",
        "note": "R2 人工批注：「眼白和眼黑一样大 逗我呢」。锁定 edit_roi=[1, 23, 19, 37]，实测框外越界改动=0 格。针对 R2「眼白和眼黑一样大 逗我呢」：d_eye=3.0 极限格数下改用柔和肤色过渡，不再出现吓人的纯白块。"
      },
      {
        "code": "03",
        "sampleId": "04_obama_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "中偏小眼",
          "正视镜头",
          "深棕瞳",
          "大笑眯眼"
        ],
        "title": "#03 · 奥巴马 52×65 [04_obama_real] · 眉(r9)与横眯眼(r11)之间插入整行亮眼皮隔离(r10)",
        "tag": "R3 精修 · 桶S · d_eye=6.12",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_04_obama_real.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · 眉毛和眼睛紧贴混在一起没区分开)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · r9 保留深棕双眉(G8/G14) → r10 整行恢复 F17/M13 明亮上眼皮 → r11 下移落实 3 格清晰横向黑瞳眯眼(H6/H16/G8))",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/04_obama_real_after_crop.jpg",
        "note": "R2 人工批注：「眼睛和眉毛没区分开」。锁定 edit_roi=[0, 16, 26, 34]，实测框外越界改动=0 格。针对 R2「眼睛和眉毛没区分开」：对照原图黑眼珠中心正落在 r11，拉出完整一行亮肤色上眼皮后眉眼彻底独立。"
      },
      {
        "code": "04",
        "sampleId": "07_wink_asym",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "不对称",
          "左闭右睁",
          "Wink 眨眼"
        ],
        "title": "#04 · 单眼眨眼女生 48×64 [07_wink_asym] · 优雅阶梯挑眉 · 正视甜美睁眼 · 100% 镜像对称微笑",
        "tag": "R3 精修 · 桶M · d_eye=8.58",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_07_wink_asym.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · 直杠平眉无弧线、睁开眼偏白、嘴巴不对称)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 双眉按 (r25→r24→r25) 勾出温柔拱形眉弓；右睁眼改小巧居中 H7 单格黑瞳 + 两侧 G1 暖白柔和过渡；r34~36 微笑 8 列完全镜像对称)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/07_wink_asym_after_crop.jpg",
        "note": "R2 人工批注：「眉毛弧线 睁开的眼睛不好看 嘴巴都不是对称的」。锁定 edit_roi=[12, 12, 47, 38]，实测框外越界改动=0 格。针对 R2「眉毛弧线 / 睁开眼不好看 / 嘴巴不对称」三项：同时保证左闭眼水平线与右睁眼瞳孔严格居中在 r27。"
      },
      {
        "code": "05",
        "sampleId": "09_glasses_frame",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "黑框眼镜",
          "正视镜头",
          "镜框防粘连"
        ],
        "title": "#05 · 黑框眼镜女性 48×64 [09_glasses_frame] · 100% 对称闭合矩形黑框 · 居中正视双瞳",
        "tag": "R3 精修 · 桶M · d_eye=8.36",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_09_glasses_frame.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · 左右镜框与鼻梁宽窄不一、双瞳略偏造成视线偏)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 围绕中轴 c23.5 重绘左右完全对称 5 格宽闭合 H6/H5 矩形框(r24~r29)；双瞳严谨居中于 c19 与 c28，两侧等宽 H19 对称留白)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/09_glasses_frame_after_crop.jpg",
        "note": "R2 人工批注：「眼镜不对称 眼睛视线 对称」。锁定 edit_roi=[10, 11, 46, 38]，实测框外越界改动=0 格。针对 R2「眼镜不对称 眼睛视线 对称」：左右镜框、鼻梁桥、双眉与双瞳对称度拉齐，视线稳稳直视前方。"
      },
      {
        "code": "06",
        "sampleId": "10_green_look_left",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "明显左看",
          "绿/琥珀虹膜",
          "右露眼白"
        ],
        "title": "#06 · 绿眸左看女生 48×64 [10_green_look_left] · 保留绿眸左看与对称嘴 · 精修轻柔对称细弯眉",
        "tag": "R3 精修 · 桶M · d_eye=9.92",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_10_green_look_left.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · 双眉略粗平，还可以更修长对称)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 以 c23.5 为轴重新打磨 r21~22 对称轻柔细拱眉(G7/G14 柔和过渡，清理周缘厚重暗斑)，完全保留绿眸左看与 R2 对称唇型)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/10_green_look_left_after_crop.jpg",
        "note": "R2 人工批注：「还不错 眉毛精修一下」。锁定 edit_roi=[6, 9, 50, 39]，实测框外越界改动=0 格。针对 R2「还不错 眉毛精修一下」：在已满意的眼睛和嘴巴基础上收细双眉、拉开眉峰拱弧。"
      },
      {
        "code": "07",
        "sampleId": "11_blue_look_down",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "垂眸下看",
          "天蓝虹膜",
          "半垂上睑"
        ],
        "title": "#07 · 蓝眸垂眸女生 48×64 [11_blue_look_down] · 还原歪头高低眼位(r23 vs r24)与大小差异",
        "tag": "R3 精修 · 桶S · d_eye=5.87",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_11_blue_look_down.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · R2 两眼强行拉到同一水平且尺寸略偏大/小失衡)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 顺应侧倾头部实拍像素：近侧右眼上移至 r23(c22~24, 3格灰蓝半闭细缝)，远侧左眼维持 r24(c16~17, 2格更窄细缝)，上下均留肉色上眼睑)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/11_blue_look_down_after_crop.jpg",
        "note": "R2 人工批注：「眼睛位置 大小」。锁定 edit_roi=[9, 12, 41, 36]，实测框外越界改动=0 格。针对 R2「眼睛位置 大小」：严格按 source.jpg 像素谷底修正近大远小与歪头斜角位置，恢复真实垂眸感。"
      },
      {
        "code": "08",
        "sampleId": "12_side3q_dark_skin",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸右看",
          "透视近大远小",
          "深肤色高光"
        ],
        "title": "#08 · 深肤色3/4侧脸 45×60 [12_side3q_dark_skin] · 校正 3/4 侧脸正对镜头视线（按原图子格亮度分布）",
        "tag": "R3 精修 · 桶M · d_eye=6.98",
        "refImg": "assets/v2.4.8-human-eye-dataset-b1-r3/ref_12_side3q_dark_skin.jpg",
        "beforeLabel": "R2 上轮精修 (特写 · R2 眼白点错在瞳孔左侧导致视线反偏)",
        "beforeImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_r2_crop.jpg",
        "afterLabel": "R3 返工精修 (特写 · 实测原图 L/M/R 亮度确认黑瞳居中、暖色眼白柔和贴合：改为 (19,26)=H7+(19,27)=G4 及 (19,33)=H7+(19,34)=G21，延续全部鼻骨与五层唇须分界)",
        "afterImg": "assets/v2.4.8-human-eye-dataset-b1-r3/12_side3q_dark_skin_after_crop.jpg",
        "note": "R2 人工批注：「视线方向偏了」。锁定 edit_roi=[4, 12, 42, 40]，实测框外越界改动=0 格。针对 R2「视线方向偏了」：完全保留你未挑剔的鼻骨与嘴胡结构，只精确翻转恢复双眼直看前方的眼神。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（R3 返工后 · d_eye=5.04）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_01_hepburn_real_r3_inspect.png"
      },
      {
        "code": "S02",
        "title": "女孩特写仰视 52×70（R3 返工后 · d_eye=3.0）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_03_human_girl_real_r3_inspect.png"
      },
      {
        "code": "S03",
        "title": "奥巴马 52×65（R3 返工后 · d_eye=6.12）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_04_obama_real_r3_inspect.png"
      },
      {
        "code": "S04",
        "title": "单眼眨眼女生 48×64（R3 返工后 · d_eye=8.58）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_07_wink_asym_r3_inspect.png"
      },
      {
        "code": "S05",
        "title": "黑框眼镜女性 48×64（R3 返工后 · d_eye=8.36）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_09_glasses_frame_r3_inspect.png"
      },
      {
        "code": "S06",
        "title": "绿眸左看女生 48×64（R3 返工后 · d_eye=9.92）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_10_green_look_left_r3_inspect.png"
      },
      {
        "code": "S07",
        "title": "蓝眸垂眸女生 48×64（R3 返工后 · d_eye=5.87）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_11_blue_look_down_r3_inspect.png"
      },
      {
        "code": "S08",
        "title": "深肤色3/4侧脸 45×60（R3 返工后 · d_eye=6.98）4 联工作台",
        "img": "assets/v2.4.8-human-eye-dataset-b1-r3/S_12_side3q_dark_skin_r3_inspect.png"
      }
    ],
    "date": "2026-12-05 18:33"
  },
  {
    "id": "v2.4.7-human-eye-dataset-b1-r2",
    "version": "v2.4.7-human-eye-dataset-b1-r2",
    "build": "36-human-eye-dataset-b1-r2",
    "title": "Batch-1 第二轮精准返工（10 例逐条按人工批注精修 · 2 例 Gold 已冻结锁定）",
    "commit": "Rework all 10 Batch-1 dataset samples per human review feedback and preserve 2 Gold samples untouched",
    "apkInfo": "已锁定 `02_taylor_real` 与 `06_closed_eyes` 为 🏆 Gold（零改动）；本版专呈全部 10 例返工样本：#M01 矩阵可切「脸部特写」对比 算法直出→R2，下方 #01~#10 独立对比卡直接对比 R1 上轮→R2 返工；全部 10/10 严格遵守框外 0 格改动，等待你终审。",
    "directions": [
      "【R1 结论已正式入库】同步 `deliveries/data/user_reviews.json`：`02_taylor_real` 与 `06_closed_eyes` 正式锁定 `gold` 且本轮完全不覆盖；其余 10 例保存你的 R1 原始批注并重制为 `revision=2`。",
      "【10 项批评逐点精准修复】赫本改横向红唇、仰视女孩点亮双黑瞳去污、奥巴马清法令纹补 5 格微笑牙+横眯眼、爱因斯坦取消偏侧高光回正视、Wink 眉眼同高对齐+微笑牙、单眼皮严格镜像对称、黑框眼镜加 r25 镜片留白层与眼睛彻底分开、绿眸校准眉唇对称、蓝眸垂眸压薄回 1 格细缝+肉色上眼睑、深肤色 3/4 侧脸锐化鼻骨与五层唇须分界。",
      "【多轮评审脚本同步加固】修复 `scripts/sync_dataset_reviews.py` 中 `_pick_preferred_review` 排序权重，使新一轮（如本轮 `v2.4.7`）终审时间戳优先级高于旧版旧评分，并补齐单测防止回写误判。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-1 R2 返工 10 例总览矩阵（算法直出 vs R2 返工 · 点「脸部特写」直看五官）",
        "tag": "Batch-1 R2 返工对比",
        "columns": [
          "算法直出 vs R2 返工（右格可直接 🏆 入训练集 (Gold) / 🔧 退回重修）"
        ],
        "rows": [
          {
            "sampleId": "01_hepburn_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S",
              "大杏眼",
              "右侧前看",
              "深棕瞳",
              "睁眼"
            ],
            "label": "01. 赫本 45×60",
            "sublabel": "横向红唇修正 · 眉眼微调 · R1批注: 嘴从横的修成竖着的了 · R2改 14 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_01_hepburn_real.jpg",
            "cells": [
              {
                "size": "45×62 · 桶S · R2(+14/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "03_human_girl_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S/M",
              "圆大眼",
              "歪头直视",
              "黑棕瞳",
              "睁大眼"
            ],
            "label": "02. 女孩特写仰视 52×70",
            "sublabel": "极低格歪头双眸重塑（d_eye=3.0） · R1批注: 不够好 眼睛 · R2改 12 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_03_human_girl_real.jpg",
            "cells": [
              {
                "size": "52×70 · 桶S · R2(+12/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "04_obama_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "中偏小眼",
              "正视镜头",
              "深棕瞳",
              "大笑眯眼"
            ],
            "label": "03. 奥巴马 52×65",
            "sublabel": "去法令纹黑点 · 完整露齿微笑 · 横向眯眼 · R1批注: 法令纹被你画成黑点了 牙齿不完整 眼睛是横的不够明显 · R2改 28 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_04_obama_real.jpg",
            "cells": [
              {
                "size": "52×65 · 桶S · R2(+28/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "05_einstein_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "深眼窝",
              "正视微左",
              "黑白深瞳",
              "温和睁眼"
            ],
            "label": "04. 爱因斯坦 56×68",
            "sublabel": "正视视线校正 · 保留全灰阶去彩斑 · R1批注: 视线方向偏了 · R2改 22 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_05_einstein_real.jpg",
            "cells": [
              {
                "size": "56×69 · 桶M · R2(+22/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "07_wink_asym",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "不对称",
              "左闭右睁",
              "Wink 眨眼"
            ],
            "label": "05. 单眼眨眼女生 48×64",
            "sublabel": "双眼同高对齐 · 勾眉去法令纹 · 灿烂露齿笑 · R1批注: 两只眼睛高度不一致 左边闭眼应该是一条线 右边睁开 而且没毛也没勾勒 牙齿也不是笑的状态 法令纹不需要画进去 · R2改 51 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_07_wink_asym.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R2(+51/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "08_small_monolid",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "单眼皮小眼",
              "正视镜头",
              "防撑大圆眼"
            ],
            "label": "06. 单眼皮男生 36×48",
            "sublabel": "严控左右眼 100% 镜像对称 · 窄单眼皮 · R1批注: 眼睛都不对称 · R2改 18 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_08_small_monolid.jpg",
            "cells": [
              {
                "size": "36×48 · 桶M · R2(+18/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "09_glasses_frame",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "黑框眼镜",
              "正视镜头",
              "镜框防粘连"
            ],
            "label": "07. 黑框眼镜女性 48×64",
            "sublabel": "黑框眼镜层级与眼睛分界彻底分离 · R1批注: 眼镜和眼睛分界不准 · R2改 61 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_09_glasses_frame.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R2(+61/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "10_green_look_left",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显左看",
              "绿/琥珀虹膜",
              "右露眼白"
            ],
            "label": "08. 绿眸左看女生 48×64",
            "sublabel": "保持绿眸左看 · 精修对称拱眉与对称唇型 · R1批注: 精修一下没毛和嘴巴对称性 · R2改 31 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_10_green_look_left.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M · R2(+31/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "11_blue_look_down",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "垂眸下看",
              "天蓝虹膜",
              "半垂上睑"
            ],
            "label": "09. 蓝眸垂眸女生 48×64",
            "sublabel": "收敛为真实垂眸半闭细缝（不再瞪大睁眼） · R1批注: 眼睛睁开的哪有这么大 · R2改 19 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_11_blue_look_down.jpg",
            "cells": [
              {
                "size": "48×64 · 桶S · R2(+19/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "12_side3q_dark_skin",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸右看",
              "透视近大远小",
              "深肤色高光"
            ],
            "label": "10. 深肤色3/4侧脸 45×60",
            "sublabel": "3/4 深肤色五官立体线全面锐化 · R1批注: 看不清眼睛没毛 嘴巴也不清楚 胡子和嘴巴分界不清晰 鼻子骨头线条不清晰 · R2改 66 格 / 框外 0",
            "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_12_side3q_dark_skin.jpg",
            "cells": [
              {
                "size": "45×60 · 桶M · R2(+66/外0)",
                "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_before.jpg",
                "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_after.jpg",
                "beforeCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_before_crop.jpg",
                "afterCropImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "注：`02_taylor_real` 与 `06_closed_eyes` 已在 `v2.4.6` 锁定为 🏆 Gold 故不在此复列。本版 #M01 对比「直出→R2」，#01~#10 对比卡对比「R1→R2」，点完按钮后告诉我，我立刻执行 sync 脚本入库。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "01_hepburn_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S",
          "大杏眼",
          "右侧前看",
          "深棕瞳",
          "睁眼"
        ],
        "title": "#01 · 赫本 45×60 [01_hepburn_real] · 横向红唇修正 · 眉眼微调",
        "tag": "R2 返工 · 桶S · d_eye=5.04",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_01_hepburn_real.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 嘴部 2×2 偏高像竖方块)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 收敛上唇为柔和 M14/F17 肉粉、下唇拉宽为 4 格连续横向正红 F19/F8，眼白提亮为 F16)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/01_hepburn_real_after_crop.jpg",
        "note": "R1 人工批注：「嘴从横的修成竖着的了」。锁定 edit_roi=[5, 14, 28, 33]，实测框外越界改动=0 格。针对 R1「嘴从横的修成竖着的了」：对照原图 row 20 主要是上唇高光皮肤，主红唇落在 row 21 c24~27；压弱上唇红度、拉横下唇红线后，呈清晰横向微笑红唇。"
      },
      {
        "code": "02",
        "sampleId": "03_human_girl_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S/M",
          "圆大眼",
          "歪头直视",
          "黑棕瞳",
          "睁大眼"
        ],
        "title": "#02 · 女孩特写仰视 52×70 [03_human_girl_real] · 极低格歪头双眸重塑（d_eye=3.0）",
        "tag": "R2 返工 · 桶S · d_eye=3.0",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_03_human_girl_real.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 双眸细节不够清晰、左眼偏糊且带暗影条)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 左眼(7,28~29)与右眼(10,32~33)均以 H10 柔白眼白+H7 纯黑圆瞳明确点睛，M8/G14 噪斑清理回 A23/F17 肤色并对齐刘海边界)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/03_human_girl_real_after_crop.jpg",
        "note": "R1 人工批注：「不够好 眼睛」。锁定 edit_roi=[1, 23, 19, 37]，实测框外越界改动=0 格。针对 R1「不够好 眼睛」：在仅 3 格眼距极限下精准保留 45° 歪头高度差，清理眼底暗褐块，让左右两只圆亮黑瞳都清晰立住。"
      },
      {
        "code": "03",
        "sampleId": "04_obama_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "中偏小眼",
          "正视镜头",
          "深棕瞳",
          "大笑眯眼"
        ],
        "title": "#03 · 奥巴马 52×65 [04_obama_real] · 去法令纹黑点 · 完整露齿微笑 · 横向眯眼",
        "tag": "R2 返工 · 桶S · d_eye=6.12",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_04_obama_real.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 法令纹被直出点成黑点、露齿断缺、双眼呈方块不够横向)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 清理 c22/c28 三处法令纹暗点回 G21 肤色；补全 r17 连续 5 格 H11/H10/H2/H10/H11 白牙与红唇包边；双眼 r10 拉成清晰 3~4 格横向眯眼线)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/04_obama_real_after_crop.jpg",
        "note": "R1 人工批注：「法令纹被你画成黑点了 牙齿不完整 眼睛是横的不够明显」。锁定 edit_roi=[0, 16, 26, 34]，实测框外越界改动=0 格。针对 R1「法令纹黑点 / 牙齿不完整 / 眼睛不够横」：一次逐项修齐，保留大笑神采与横向笑眼结构。"
      },
      {
        "code": "04",
        "sampleId": "05_einstein_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "深眼窝",
          "正视微左",
          "黑白深瞳",
          "温和睁眼"
        ],
        "title": "#04 · 爱因斯坦 56×68 [05_einstein_real] · 正视视线校正 · 保留全灰阶去彩斑",
        "tag": "R2 返工 · 桶M · d_eye=7.81",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_05_einstein_real.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · R1 仅右侧留亮眼白把正视修成了向旁斜视)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 双瞳精准对齐 row 23 (c26 与 c34 同为 H7)，左右两侧均对称配中性灰 H4/H5（去除偏侧 H3 高亮），延续全部 12 处彩噪清洗)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/05_einstein_real_after_crop.jpg",
        "note": "R1 人工批注：「视线方向偏了」。锁定 edit_roi=[7, 16, 46, 43]，实测框外越界改动=0 格。针对 R1「视线方向偏了」：对比原图直视镜头，左右眼白亮度左右均衡而非单侧过亮，彻底消除斜视感。"
      },
      {
        "code": "05",
        "sampleId": "07_wink_asym",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "不对称",
          "左闭右睁",
          "Wink 眨眼"
        ],
        "title": "#05 · 单眼眨眼女生 48×64 [07_wink_asym] · 双眼同高对齐 · 勾眉去法令纹 · 灿烂露齿笑",
        "tag": "R2 返工 · 桶M · d_eye=8.58",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_07_wink_asym.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 左闭右睁高度错位、眉毛弱、牙齿平、带法令纹黑点)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 双眼统一对齐 row 27（左闭眼 H6/H16/H6 一条水平线，右睁眼 H19/H7/H16 清晰明眸）；上移/加深左右完整眉弓；清零 r31~34 法令纹黑点并重塑上扬 5 格微笑白牙)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/07_wink_asym_after_crop.jpg",
        "note": "R1 人工批注：「两只眼睛高度不一致 左边闭眼应该是一条线 右边睁开 而且没毛也没勾勒 牙齿也不是笑的状态 法令纹不需要画进去」。锁定 edit_roi=[12, 12, 47, 38]，实测框外越界改动=0 格。针对 R1「高度不一致 / 左闭右睁 / 缺眉勾勒 / 非笑齿 / 去法令纹」五点全部对应返工完成。"
      },
      {
        "code": "06",
        "sampleId": "08_small_monolid",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "单眼皮小眼",
          "正视镜头",
          "防撑大圆眼"
        ],
        "title": "#06 · 单眼皮男生 36×48 [08_small_monolid] · 严控左右眼 100% 镜像对称 · 窄单眼皮",
        "tag": "R2 返工 · 桶M · d_eye=7.38",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_08_small_monolid.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · R1 左眼略歪、右眼偏散且双眉不对称、耳边有白点)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 以中线 c17.5 为轴镜像对称双眉(r15: H5/H6/H7/H6/H5)与窄单眼皮双眸(r17: c12~14 与 c21~23 同为 H6/H16/H6)，并清掉耳边反光白斑)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/08_small_monolid_after_crop.jpg",
        "note": "R1 人工批注：「眼睛都不对称」。锁定 edit_roi=[5, 6, 38, 30]，实测框外越界改动=0 格。针对 R1「眼睛都不对称」：在保持 1 格垂直窄单眼皮不撑大的前提下，眉、瞳、眼角严格镜像居中对齐。"
      },
      {
        "code": "07",
        "sampleId": "09_glasses_frame",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "黑框眼镜",
          "正视镜头",
          "镜框防粘连"
        ],
        "title": "#07 · 黑框眼镜女性 48×64 [09_glasses_frame] · 黑框眼镜层级与眼睛分界彻底分离",
        "tag": "R2 返工 · 桶M · d_eye=8.36",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_09_glasses_frame.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 镜框上沿/鼻梁与眼球混杂粘连，分界不准)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 分层重绘：r23 G14 独立眉弓 → r24 连续 H6 镜框上缘 → r25 A23 亮肤色留白 + 中间 H6 鼻梁桥 → r26 镜后 H19/H7/H6 清晰双眼 → r27~29 G17/H5 下细框)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/09_glasses_frame_after_crop.jpg",
        "note": "R1 人工批注：「眼镜和眼睛分界不准」。锁定 edit_roi=[10, 11, 46, 38]，实测框外越界改动=0 格。针对 R1「眼镜和眼睛分界不准」：留出整行镜片上沿留白(r25)把黑框(r24)与黑瞳(r26)彻底拉开层次。"
      },
      {
        "code": "08",
        "sampleId": "10_green_look_left",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "明显左看",
          "绿/琥珀虹膜",
          "右露眼白"
        ],
        "title": "#08 · 绿眸左看女生 48×64 [10_green_look_left] · 保持绿眸左看 · 精修对称拱眉与对称唇型",
        "tag": "R2 返工 · 桶M · d_eye=9.92",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_10_green_look_left.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 左高右低眉毛不齐、上/下唇左歪且带杂色)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 原样保留 R1 获认可的 B11 绿虹膜+极左看眼白；重塑 r22 左右对称拱眉，并将 r35~37 双唇围绕 c23.5 规整对称收敛)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/10_green_look_left_after_crop.jpg",
        "note": "R1 人工批注：「精修一下没毛和嘴巴对称性」。锁定 edit_roi=[6, 9, 50, 39]，实测框外越界改动=0 格。针对 R1「精修一下眉毛和嘴巴对称性」：保留绿眸极左视线优势，只校准眉弓与唇峰/唇角对称性。"
      },
      {
        "code": "09",
        "sampleId": "11_blue_look_down",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "垂眸下看",
          "天蓝虹膜",
          "半垂上睑"
        ],
        "title": "#09 · 蓝眸垂眸女生 48×64 [11_blue_look_down] · 收敛为真实垂眸半闭细缝（不再瞪大睁眼）",
        "tag": "R2 返工 · 桶S · d_eye=5.87",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_11_blue_look_down.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · R1 蓝色两行+上排黑影看起来像睁大直视)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · r23 整行改回纯 F17/G21 下垂肉色上眼睑（零黑块），仅在 r24 低位用低调灰蓝 C18/M3 压出 1 格细长垂眸缝，并理顺软眉与亮颊)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/11_blue_look_down_after_crop.jpg",
        "note": "R1 人工批注：「眼睛睁开的哪有这么大」。锁定 edit_roi=[9, 12, 41, 36]，实测框外越界改动=0 格。针对 R1「眼睛睁开的哪有这么大」：忠实还原垂眸看书的厚重上眼皮覆盖感，只漏出一线灰蓝下视眼缝。"
      },
      {
        "code": "10",
        "sampleId": "12_side3q_dark_skin",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸右看",
          "透视近大远小",
          "深肤色高光"
        ],
        "title": "#10 · 深肤色3/4侧脸 45×60 [12_side3q_dark_skin] · 3/4 深肤色五官立体线全面锐化",
        "tag": "R2 返工 · 桶M · d_eye=6.98",
        "refImg": "assets/v2.4.7-human-eye-dataset-b1-r2/ref_12_side3q_dark_skin.jpg",
        "beforeLabel": "R1 上轮精修 (特写 · 眉眼发暗、鼻骨线糊、胡须与上下唇粘成黑块)",
        "beforeImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_r1_crop.jpg",
        "afterLabel": "R2 返工精修 (特写 · 提亮眼周与 A23/G4 暖眼白配 H7 右视瞳仁；r18~24 勾出清晰斜向鼻梁骨高光 + H7/H16 鼻翼暗影；r28~33 明确拆出「上胡→M14 上唇→F11 唇缝→F20 下唇→H7 下巴胡须」五道清晰分层)",
        "afterImg": "assets/v2.4.7-human-eye-dataset-b1-r2/12_side3q_dark_skin_after_crop.jpg",
        "note": "R1 人工批注：「看不清眼睛没毛 嘴巴也不清楚 胡子和嘴巴分界不清晰 鼻子骨头线条不清晰」。锁定 edit_roi=[4, 12, 42, 40]，实测框外越界改动=0 格。针对 R1「眼眉/鼻骨/嘴巴/胡须分界不清晰」：不靠泛白假边，用深暖棕高光与暗调阴影拉开全部面部体块层次。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（R2 返工后 · d_eye=5.04）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_01_hepburn_real_r2_inspect.png"
      },
      {
        "code": "S02",
        "title": "女孩特写仰视 52×70（R2 返工后 · d_eye=3.0）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_03_human_girl_real_r2_inspect.png"
      },
      {
        "code": "S03",
        "title": "奥巴马 52×65（R2 返工后 · d_eye=6.12）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_04_obama_real_r2_inspect.png"
      },
      {
        "code": "S04",
        "title": "爱因斯坦 56×68（R2 返工后 · d_eye=7.81）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_05_einstein_real_r2_inspect.png"
      },
      {
        "code": "S05",
        "title": "单眼眨眼女生 48×64（R2 返工后 · d_eye=8.58）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_07_wink_asym_r2_inspect.png"
      },
      {
        "code": "S06",
        "title": "单眼皮男生 36×48（R2 返工后 · d_eye=7.38）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_08_small_monolid_r2_inspect.png"
      },
      {
        "code": "S07",
        "title": "黑框眼镜女性 48×64（R2 返工后 · d_eye=8.36）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_09_glasses_frame_r2_inspect.png"
      },
      {
        "code": "S08",
        "title": "绿眸左看女生 48×64（R2 返工后 · d_eye=9.92）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_10_green_look_left_r2_inspect.png"
      },
      {
        "code": "S09",
        "title": "蓝眸垂眸女生 48×64（R2 返工后 · d_eye=5.87）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_11_blue_look_down_r2_inspect.png"
      },
      {
        "code": "S10",
        "title": "深肤色3/4侧脸 45×60（R2 返工后 · d_eye=6.98）4 联工作台",
        "img": "assets/v2.4.7-human-eye-dataset-b1-r2/S_12_side3q_dark_skin_r2_inspect.png"
      }
    ],
    "date": "2026-12-05 18:14"
  },
  {
    "id": "v2.4.6-human-eye-dataset-b1",
    "version": "v2.4.6-human-eye-dataset-b1",
    "build": "35-human-eye-dataset-b1",
    "title": "真人眼部多维度首期数据集 + 18320 逐样本「入库 Gold / 退回重修 / 剔除」终审台",
    "commit": "Add Batch-1 12-sample real-human eye refinement dataset (size/gaze/color/state) and per-sample Gold review gate",
    "apkInfo": "首期构建 12 例独立真人样本（5 张仓库真人实拍 + 7 张覆盖闭眼/单眼眨眼/单眼皮小眼/黑框眼镜/绿眸左看/蓝眸垂眸/深肤色3/4侧脸的拟真特写，均明晰标注来源）× 锁定 ROI 逐格精修（框外严格 0 格改动）；升级 deliveries/ 评审面板支持逐个点选「🏆 入训练集 (Gold) / 🔧 退回重修 / 🗑️ 剔除样本」，并新增 scripts/sync_dataset_reviews.py 自动回流至 datasets/human_face_refine/manifest.json",
    "directions": [
      "【数据集四轴覆盖】围绕你指定的「眼睛大小 · 视线朝向 · 虹膜颜色 · 眼睛状态」构建 Batch-1 12 位独立人物：大杏眼/细长猫眼/圆大眼(d_eye=3.0)/单眼皮窄小眼/透视不对称 3/4 侧脸；左看/右看/直视/垂眸下看；深棕/冷灰蓝/天蓝/橄榄绿/黑白灰；正常睁眼/大笑眯眼/闭眼负样本/单眼 Wink/黑框眼镜。",
      "【尺度条件设计就绪】严格按「脸框内双眼间距 d_eye 格数」划分尺度桶（本次含桶 S 4 例 d_eye=3.00~6.12、桶 M 8 例 d_eye=6.98~9.92），落地于 `datasets/human_face_refine/<sample_id>/`（含 `source.jpg` / `before.pindou.json` / `after.pindou.json` / `meta.json`）及总清单 `manifest.json`。",
      "【18320 逐样终审把关】在矩阵每格与每张独立对比卡均增加「🏆 入训练集 (Gold)」「🔧 退回重修」「🗑️ 剔除样本」按钮及眼部专项打标（如`眼睛大小不准`、`视线方向偏了`、`虹膜颜色不对`、`闭眼/眨眼误画`）；来源标记「📷 真人实拍 / 🤖 拟真生成」完全透明。",
      "【视觉复检零遗漏】全部 12 例均先看 4 联工作台定坐标、再看独立 `before_crop` vs `after_crop` 特写复核（期间二次修正爱因斯坦鼻尖彩点与蓝眸垂眸两行过高问题），100% 验证通过 `outside_diff=0`。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "Batch-1 全 12 例真人眼部精修数据集独立矩阵（整图 / 脸部框内特写可切换 · 支持逐例 Gold 终审）",
        "tag": "Batch-1 眼部精修数据集",
        "columns": [
          "锁定脸部 ROI 前后对照（右格点 🏆 Gold / 🔧 重修 / 🗑️ 剔除）"
        ],
        "rows": [
          {
            "sampleId": "01_hepburn_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S",
              "大杏眼",
              "右侧前看",
              "深棕瞳",
              "睁眼"
            ],
            "label": "01. 赫本 45×60",
            "sublabel": "大杏眼 · 侧前右看 · 深棕瞳 · 自然睁眼 · d_eye=5.04 · ROI=[5, 14, 28, 33] · 改 13 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_01_hepburn_real.jpg",
            "cells": [
              {
                "size": "45×62 · 桶S (+13/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "02_taylor_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "细长猫眼",
              "右上方看",
              "冷灰蓝",
              "微眯眼"
            ],
            "label": "02. Taylor Swift 52×74",
            "sublabel": "细长猫眼 · 右上方看 · 冷灰蓝虹膜 · 微眯眼 · d_eye=7.26 · ROI=[9, 17, 41, 44] · 改 9 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_02_taylor_real.jpg",
            "cells": [
              {
                "size": "52×74 · 桶M (+9/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "03_human_girl_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶S/M",
              "圆大眼",
              "歪头直视",
              "黑棕瞳",
              "睁大眼"
            ],
            "label": "03. 女孩特写仰视 52×70",
            "sublabel": "圆大眼 · 歪头直视 · 深黑棕瞳 · 刘海低格极难例 · d_eye=3.0 · ROI=[1, 23, 19, 37] · 改 6 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_03_human_girl_real.jpg",
            "cells": [
              {
                "size": "52×70 · 桶S (+6/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "04_obama_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "中偏小眼",
              "正视镜头",
              "深棕瞳",
              "大笑眯眼"
            ],
            "label": "04. 奥巴马 52×65",
            "sublabel": "中偏小眼 · 正视 · 深棕瞳 · 大笑眯眼 · d_eye=6.12 · ROI=[0, 16, 26, 34] · 改 5 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_04_obama_real.jpg",
            "cells": [
              {
                "size": "52×65 · 桶S (+5/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "05_einstein_real",
            "sourceBadge": "real_photo",
            "eyeTags": [
              "桶M",
              "深眼窝",
              "正视微左",
              "黑白深瞳",
              "温和睁眼"
            ],
            "label": "05. 爱因斯坦 56×68",
            "sublabel": "深眼窝 · 正视微左 · 黑白灰阶人像 · d_eye=7.81 · ROI=[7, 16, 46, 43] · 改 19 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_05_einstein_real.jpg",
            "cells": [
              {
                "size": "56×69 · 桶M (+19/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "06_closed_eyes",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "双目紧闭",
              "负样本",
              "禁画瞳孔"
            ],
            "label": "06. 闭眼女生 42×56",
            "sublabel": "双目紧闭（关键负样本）· 禁画假瞳孔与眼白 · d_eye=8.22 · ROI=[7, 8, 44, 36] · 改 11 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_06_closed_eyes.jpg",
            "cells": [
              {
                "size": "42×56 · 桶M (+11/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "07_wink_asym",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "不对称",
              "左闭右睁",
              "Wink 眨眼"
            ],
            "label": "07. 单眼眨眼女生 48×64",
            "sublabel": "左闭右睁不对称 Wink 眨眼 · d_eye=8.58 · ROI=[12, 12, 47, 38] · 改 7 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_07_wink_asym.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M (+7/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "08_small_monolid",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶S",
              "单眼皮小眼",
              "正视镜头",
              "防撑大圆眼"
            ],
            "label": "08. 单眼皮男生 36×48",
            "sublabel": "单眼皮窄小眼 · 正视 · 严防撑大变圆眼 · d_eye=7.38 · ROI=[5, 6, 38, 30] · 改 6 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_08_small_monolid.jpg",
            "cells": [
              {
                "size": "36×48 · 桶M (+6/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "09_glasses_frame",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "黑框眼镜",
              "正视镜头",
              "镜框防粘连"
            ],
            "label": "09. 黑框眼镜女性 48×64",
            "sublabel": "黑框矩形眼镜 + 镜后清晰双眼 · d_eye=8.36 · ROI=[10, 11, 46, 38] · 改 16 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_09_glasses_frame.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M (+16/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "10_green_look_left",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "明显左看",
              "绿/琥珀虹膜",
              "右露眼白"
            ],
            "label": "10. 绿眸左看女生 48×64",
            "sublabel": "清晰绿/琥珀虹膜 · 明确向左侧注视 · d_eye=9.92 · ROI=[6, 9, 50, 39] · 改 10 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_10_green_look_left.jpg",
            "cells": [
              {
                "size": "48×64 · 桶M (+10/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "11_blue_look_down",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "垂眸下看",
              "天蓝虹膜",
              "半垂上睑"
            ],
            "label": "11. 蓝眸垂眸女生 48×64",
            "sublabel": "天蓝虹膜 · 垂眸向下看（半垂上眼睑） · d_eye=5.87 · ROI=[9, 12, 41, 36] · 改 7 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_11_blue_look_down.jpg",
            "cells": [
              {
                "size": "48×64 · 桶S (+7/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_after_crop.jpg"
              }
            ]
          },
          {
            "sampleId": "12_side3q_dark_skin",
            "sourceBadge": "photoreal_synth",
            "eyeTags": [
              "桶M",
              "3/4侧脸右看",
              "透视近大远小",
              "深肤色高光"
            ],
            "label": "12. 深肤色3/4侧脸 45×60",
            "sublabel": "深肤色 3/4 侧脸右看 · 近大远小透视不对称 · d_eye=6.98 · ROI=[4, 12, 42, 40] · 改 14 格 / 框外 0",
            "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_12_side3q_dark_skin.jpg",
            "cells": [
              {
                "size": "45×60 · 桶M (+14/外0)",
                "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_before.jpg",
                "afterImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_after.jpg",
                "beforeCropImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_before_crop.jpg",
                "afterCropImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "请在矩阵右上角切换「脸部特写」后逐行过目这 12 个样本。你点完后，`python scripts/sync_dataset_reviews.py` 会一键把每条 Gold / 待重修 / 剔除结论同步到 `datasets/human_face_refine/`。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "sampleId": "01_hepburn_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S",
          "大杏眼",
          "右侧前看",
          "深棕瞳",
          "睁眼"
        ],
        "title": "#01 · 赫本 45×60 [01_hepburn_real] · 大杏眼 · 侧前右看 · 深棕瞳 · 自然睁眼",
        "tag": "桶S · d_eye=5.04",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_01_hepburn_real.jpg",
        "beforeLabel": "更新前 · 算法直出（算法直出右眼混入 B23 绿斑、右瞳偏位且红唇边带 F11 暗斑）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（右瞳(14,28)归位并清零 B23 绿斑，补全左/右眼暖色眼白层次，收敛红唇（框内 13 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/01_hepburn_real_after.jpg",
        "note": "锁定 edit_roi=[5, 14, 28, 33]，实测框外越界改动=0格（硬拦截测试通过）。Bucket S (d_eye=5.04)：对照 Panel 2 与 P15 谷底恢复右瞳在 row 14 与左瞳水平对齐，同时用 F17/G21 温和表现眼白而不是死白方块。"
      },
      {
        "code": "02",
        "sampleId": "02_taylor_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "细长猫眼",
          "右上方看",
          "冷灰蓝",
          "微眯眼"
        ],
        "title": "#02 · Taylor Swift 52×74 [02_taylor_real] · 细长猫眼 · 右上方看 · 冷灰蓝虹膜 · 微眯眼",
        "tag": "桶M · d_eye=7.26",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_02_taylor_real.jpg",
        "beforeLabel": "更新前 · 算法直出（左/右眼虹膜退化为棕色皮肤 G17/M14，下眼睑混亮斑，唇峰略平）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（重塑左右眼 F20 冷灰白+H4 灰蓝虹膜顺应右上视线，点亮 F9 唇高光（框内 9 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/02_taylor_real_after.jpg",
        "note": "锁定 edit_roi=[9, 17, 41, 44]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=7.26)：P15 谷底证明视线向右上方，左/右眼分别在左/内侧保留冷浅灰眼白 F20，右侧贴 H4 灰蓝虹膜。"
      },
      {
        "code": "03",
        "sampleId": "03_human_girl_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶S/M",
          "圆大眼",
          "歪头直视",
          "黑棕瞳",
          "睁大眼"
        ],
        "title": "#03 · 女孩特写仰视 52×70 [03_human_girl_real] · 圆大眼 · 歪头直视 · 深黑棕瞳 · 刘海低格极难例",
        "tag": "桶S · d_eye=3.0",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_03_human_girl_real.jpg",
        "beforeLabel": "更新前 · 算法直出（仅 d_eye=3.0 格极端分辨率，左眼 M8 紫棕糊块、眉角带 E21 粉斑）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（去除 E21 粉斑并用 F20+H6 分离 3 格斜角圆眼瞳仁与下缘（框内 6 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/03_human_girl_real_after.jpg",
        "note": "锁定 edit_roi=[1, 23, 19, 37]，实测框外越界改动=0格（硬拦截测试通过）。Bucket S 极端下限 (d_eye=3.00)：在 19×14 脸框内仅微调 6 格消除紫粉杂色，保住歪头仰视清亮大眼感。"
      },
      {
        "code": "04",
        "sampleId": "04_obama_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "中偏小眼",
          "正视镜头",
          "深棕瞳",
          "大笑眯眼"
        ],
        "title": "#04 · 奥巴马 52×65 [04_obama_real] · 中偏小眼 · 正视 · 深棕瞳 · 大笑眯眼",
        "tag": "桶S · d_eye=6.12",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_04_obama_real.jpg",
        "beforeLabel": "更新前 · 算法直出（左眉/下睑混 M8 紫红斑，右眼 H6 浅灰导致左右眼神深浅不一）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（清理 M8 紫斑并统一右眼 H16 深瞳深度，保留大笑露齿神采（框内 5 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/04_obama_real_after.jpg",
        "note": "锁定 edit_roi=[0, 16, 26, 34]，实测框外越界改动=0格（硬拦截测试通过）。Bucket S (d_eye=6.12)：不夸张放大眯笑眼，只收敛紫斑并对等加深右眼瞳孔亮度谷底。"
      },
      {
        "code": "05",
        "sampleId": "05_einstein_real",
        "sourceBadge": "real_photo",
        "eyeTags": [
          "桶M",
          "深眼窝",
          "正视微左",
          "黑白深瞳",
          "温和睁眼"
        ],
        "title": "#05 · 爱因斯坦 56×68 [05_einstein_real] · 深眼窝 · 正视微左 · 黑白灰阶人像",
        "tag": "桶M · d_eye=7.81",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_05_einstein_real.jpg",
        "beforeLabel": "更新前 · 算法直出（黑白原图被量化算法混入 C19/C20 亮青蓝、B11/B15/B21/B25 绿点及 M11/E23/M8 粉紫杂色！）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（清除全部 11 处彩色杂点回纯灰阶 H4/H5，并锐化深眼窝瞳仁与微左看灰阶眼白（框内 19 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/05_einstein_real_after.jpg",
        "note": "锁定 edit_roi=[7, 16, 46, 43]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=7.81)：典型量化色彩污染反例；严格回归 H 系中性灰并对照 P15 谷底稳住深邃眼神。"
      },
      {
        "code": "06",
        "sampleId": "06_closed_eyes",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "双目紧闭",
          "负样本",
          "禁画瞳孔"
        ],
        "title": "#06 · 闭眼女生 42×56 [06_closed_eyes] · 双目紧闭（关键负样本）· 禁画假瞳孔与眼白",
        "tag": "桶M · d_eye=8.22",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_06_closed_eyes.jpg",
        "beforeLabel": "更新前 · 算法直出（右闭眼弧线几乎被肤色 A23/G3 吞没且左发际混入 F6/F7/C12/C18 红蓝杂色）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（坚决不点任何假黑瞳与白块，仅用 G8/G17/G14/F11 连贯温暖闭眼睫线并清除彩斑（框内 11 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/06_closed_eyes_after.jpg",
        "note": "锁定 edit_roi=[7, 8, 44, 36]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=8.22)：闭眼负样本直接决定未来模型会不会「幻觉画眼」——两侧只保留闭合上睑温和弧线。"
      },
      {
        "code": "07",
        "sampleId": "07_wink_asym",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "不对称",
          "左闭右睁",
          "Wink 眨眼"
        ],
        "title": "#07 · 单眼眨眼女生 48×64 [07_wink_asym] · 左闭右睁不对称 Wink 眨眼",
        "tag": "桶M · d_eye=8.58",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_07_wink_asym.jpg",
        "beforeLabel": "更新前 · 算法直出（右睁眼几乎糊成淡橙棕肤色丢失瞳孔，左闭眼折线偏弱）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（左眼保持 G17/F11/G8 俏皮紧闭微笑线；右睁眼于 row 26 精准还原 H16 瞳仁与两侧眼白（框内 7 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/07_wink_asym_after.jpg",
        "note": "锁定 edit_roi=[12, 12, 47, 38]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=8.58)：严格区分单侧闭眼弧线与另一侧睁开明眸，避免深度学习模型误学成两侧对称涂黑。"
      },
      {
        "code": "08",
        "sampleId": "08_small_monolid",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶S",
          "单眼皮小眼",
          "正视镜头",
          "防撑大圆眼"
        ],
        "title": "#08 · 单眼皮男生 36×48 [08_small_monolid] · 单眼皮窄小眼 · 正视 · 严防撑大变圆眼",
        "tag": "桶M · d_eye=7.38",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_08_small_monolid.jpg",
        "beforeLabel": "更新前 · 算法直出（左瞳被劈成两颗黑点中间发浅，右瞳偏位且耳/颊混入粉紫点）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（保持严格 1 格垂直窄单眼皮高度，将左右瞳孔校准对称于 c=13 与 c=21（框内 6 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/08_small_monolid_after.jpg",
        "note": "锁定 edit_roi=[5, 6, 38, 30]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=7.38)：36×48 小规格单眼皮样本，重点检验不改变眼缝纵向窄度的前提下对齐瞳位。"
      },
      {
        "code": "09",
        "sampleId": "09_glasses_frame",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "黑框眼镜",
          "正视镜头",
          "镜框防粘连"
        ],
        "title": "#09 · 黑框眼镜女性 48×64 [09_glasses_frame] · 黑框矩形眼镜 + 镜后清晰双眼",
        "tag": "桶M · d_eye=8.36",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_09_glasses_frame.jpg",
        "beforeLabel": "更新前 · 算法直出（镜框上沿与鼻梁中桥被肤色断开，镜片后瞳孔被反光/肤色冲淡，右颊有 H16 杂点）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（补齐 H5/H6 连续眼镜上框与鼻梁桥，并在镜后点亮 H19 眼白 + H16 双瞳（框内 16 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/09_glasses_frame_after.jpg",
        "note": "锁定 edit_roi=[10, 11, 46, 38]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=8.36)：重点避免「镜框与瞳孔粘成一整团黑」或镜框断裂丢失眼镜语义。"
      },
      {
        "code": "10",
        "sampleId": "10_green_look_left",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "明显左看",
          "绿/琥珀虹膜",
          "右露眼白"
        ],
        "title": "#10 · 绿眸左看女生 48×64 [10_green_look_left] · 清晰绿/琥珀虹膜 · 明确向左侧注视",
        "tag": "桶M · d_eye=9.92",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_10_green_look_left.jpg",
        "beforeLabel": "更新前 · 算法直出（双眼虹膜褪成浅褐 G8/G21，且右眼外角错点 H16 黑点破坏明显左看视线）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（严格左移 H16 瞳仁，引入橄榄绿 B11 虹膜并在右侧干净留出 H19/H10 眼白（框内 10 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/10_green_look_left_after.jpg",
        "note": "锁定 edit_roi=[6, 9, 50, 39]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=9.92)：极左视线标杆样张——瞳孔+绿虹膜左偏 + 右侧Crisp眼白，视线方向一眼可辨。"
      },
      {
        "code": "11",
        "sampleId": "11_blue_look_down",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "垂眸下看",
          "天蓝虹膜",
          "半垂上睑"
        ],
        "title": "#11 · 蓝眸垂眸女生 48×64 [11_blue_look_down] · 天蓝虹膜 · 垂眸向下看（半垂上眼睑）",
        "tag": "桶S · d_eye=5.87",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_11_blue_look_down.jpg",
        "beforeLabel": "更新前 · 算法直出（32 色限色把天蓝虹膜全部吃成红褐/灰红，丢失蓝眸与垂眸垂感）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（第 23 行以 H6/H16/G14 表现半垂上睑睫毛，第 24 行低位嵌入 C20/C22/M3 蓝眸虹膜（框内 7 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/11_blue_look_down_after.jpg",
        "note": "锁定 edit_roi=[9, 12, 41, 36]，实测框外越界改动=0格（硬拦截测试通过）。Bucket S (d_eye=5.87)：首次调整两行全蓝显得像睁大直视，复检后压低至单行低位虹膜以忠实「垂眸看书」。"
      },
      {
        "code": "12",
        "sampleId": "12_side3q_dark_skin",
        "sourceBadge": "photoreal_synth",
        "eyeTags": [
          "桶M",
          "3/4侧脸右看",
          "透视近大远小",
          "深肤色高光"
        ],
        "title": "#12 · 深肤色3/4侧脸 45×60 [12_side3q_dark_skin] · 深肤色 3/4 侧脸右看 · 近大远小透视不对称",
        "tag": "桶M · d_eye=6.98",
        "refImg": "assets/v2.4.6-human-eye-dataset-b1/ref_12_side3q_dark_skin.jpg",
        "beforeLabel": "更新前 · 算法直出（深棕脸颊/眼窝/耳边散落 D10 紫、B23/B9/B15 绿、F6/F7 红杂色点，远侧瞳孔偏淡）",
        "beforeImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_before.jpg",
        "afterLabel": "更新后 · MCP 锁框精修（清零全部 8 处异常彩点回暖深棕；近眼(左侧)保留 2 格宽深瞳、远眼(右侧)保留 1 格小瞳右看（框内 14 格 · 框外 0 格））",
        "afterImg": "assets/v2.4.6-human-eye-dataset-b1/12_side3q_dark_skin_after.jpg",
        "note": "锁定 edit_roi=[4, 12, 42, 40]，实测框外越界改动=0格（硬拦截测试通过）。Bucket M (d_eye=6.98)：覆盖深肤色低亮度信噪比痛点与 3/4 透视双眼大小不对称。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（d_eye=5.04）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_01_hepburn_real_inspect.png"
      },
      {
        "code": "S02",
        "title": "Taylor Swift 52×74（d_eye=7.26）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_02_taylor_real_inspect.png"
      },
      {
        "code": "S03",
        "title": "女孩特写仰视 52×70（d_eye=3.0）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_03_human_girl_real_inspect.png"
      },
      {
        "code": "S04",
        "title": "奥巴马 52×65（d_eye=6.12）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_04_obama_real_inspect.png"
      },
      {
        "code": "S05",
        "title": "爱因斯坦 56×68（d_eye=7.81）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_05_einstein_real_inspect.png"
      },
      {
        "code": "S06",
        "title": "闭眼女生 42×56（d_eye=8.22）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_06_closed_eyes_inspect.png"
      },
      {
        "code": "S07",
        "title": "单眼眨眼女生 48×64（d_eye=8.58）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_07_wink_asym_inspect.png"
      },
      {
        "code": "S08",
        "title": "单眼皮男生 36×48（d_eye=7.38）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_08_small_monolid_inspect.png"
      },
      {
        "code": "S09",
        "title": "黑框眼镜女性 48×64（d_eye=8.36）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_09_glasses_frame_inspect.png"
      },
      {
        "code": "S10",
        "title": "绿眸左看女生 48×64（d_eye=9.92）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_10_green_look_left_inspect.png"
      },
      {
        "code": "S11",
        "title": "蓝眸垂眸女生 48×64（d_eye=5.87）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_11_blue_look_down_inspect.png"
      },
      {
        "code": "S12",
        "title": "深肤色3/4侧脸 45×60（d_eye=6.98）4 联原图基准工作台",
        "img": "assets/v2.4.6-human-eye-dataset-b1/S_12_side3q_dark_skin_inspect.png"
      }
    ],
    "date": "2026-12-05 04:34"
  },
  {
    "id": "v2.4.5-roi-locked-mcp",
    "version": "v2.4.5-roi-locked-mcp",
    "build": "34-roi-locked-mcp",
    "title": "默认脸部框选 + 硬核 ROI 局部锁定（AI 仅许修改框内像素 · 框外 0 改动）",
    "commit": "Enforce locked user edit_roi across Web Studio default face-box flow and pindou_mcp surgical tools",
    "apkInfo": "Web Studio 上传图像默认弹出「框选脸部」窗体（预填 /api/detect-face 建议框，支持「确认框选（保留整图·AI只修框内）」直接锁定整图内的 edit_roi，并一键本地交接 POST /api/mcp/handoff）；pindou_mcp 新增第 16 个工具 set_edit_roi 及 roi_guard 硬门禁，paint_cells / draw_shape(含 flood_fill) / replace_color / copy_region 任何越界写入直接报错拒绝",
    "directions": [
      "Web 端默认框选脸部流重构（app.js / index.html / i18n.js）：除 `?skip_face_box=1` 外上传照片后自动弹出 `#cropModal` 并以归一化坐标存储选框（抗窗口缩放漂移）；新增「确认框选（保留整图·AI只修框内）」保留完整画面并显示 `#roiLockBadge`（如 `🔒 AI 锁定修区 R2~26 C11~31`）与「🤖 交由 AI 仅修框选区」本地交接按钮。",
      "无损数据流与交接 API（exporter.py / studio_router.py）：`.pindou.json`（schemaVersion 4 `projects[0].settings`）持久化 `editRoi` 与 `editNormBox`；新增回环限定的 `POST /api/mcp/handoff`，直接把无损网格 + 原图 + `edit_roi_locked: true` 写入本地 MCP 会话目录。",
      "MCP 服务硬核 ROI 护栏（pindou_mcp/roi_guard.py / session.py / server.py / SKILL.md）：新增 `set_edit_roi`（共 16 个 FastMCP 工具），`inspect_region` 缺省默认聚焦 `edit_roi`；`paint_cells`、`draw_shape`（含 `flood_fill` BFS 截断）、`replace_color` 与 `copy_region` 在 `edit_roi_locked=True` 时对任何框外坐标抛出 `Edit blocked` 拒绝写入。",
      "独立样本量化实证（45×60 赫本与 52×74 Taylor）：运行时实测框外 `paint_cells` / `replace_color` 均被硬拦截；框内分别精修 17 格与 11 格五官，全图框外越界改动严格为 0 格。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "「默认框选脸部 · 硬锁 ROI 局部精修」独立对照阵列（整图 / 框内拼豆特写切换 · 框外 0 格改动）",
        "tag": "ROI 硬锁精修",
        "columns": [
          "锁定脸部 ROI 实测样本（框外像素比特级不变）"
        ],
        "rows": [
          {
            "label": "奥黛丽·赫本 45×60",
            "sublabel": "锁定 edit_roi [8, 14, 29, 32] · 框内精修 17 格 · 框外 0 格改动",
            "refImg": "assets/v2.4.5-roi-locked-mcp/ref_hepburn.jpg",
            "cells": [
              {
                "size": "45×60（框内 +17 / 框外 0）",
                "beforeImg": "assets/v2.4.5-roi-locked-mcp/hepburn_before.jpg",
                "afterImg": "assets/v2.4.5-roi-locked-mcp/hepburn_after.jpg",
                "beforeCropImg": "assets/v2.4.5-roi-locked-mcp/hepburn_before_crop.jpg",
                "afterCropImg": "assets/v2.4.5-roi-locked-mcp/hepburn_after_crop.jpg"
              }
            ]
          },
          {
            "label": "Taylor Swift 52×74",
            "sublabel": "锁定 edit_roi [10, 12, 41, 40] · 框内精修 11 格 · 框外 0 格改动",
            "refImg": "assets/v2.4.5-roi-locked-mcp/ref_taylor.jpg",
            "cells": [
              {
                "size": "52×74（框内 +11 / 框外 0）",
                "beforeImg": "assets/v2.4.5-roi-locked-mcp/taylor_before.jpg",
                "afterImg": "assets/v2.4.5-roi-locked-mcp/taylor_after.jpg",
                "beforeCropImg": "assets/v2.4.5-roi-locked-mcp/taylor_before_crop.jpg",
                "afterCropImg": "assets/v2.4.5-roi-locked-mcp/taylor_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "整图与框内特写均单独保存并支持交互对比投票；AI 操作会话开启 `edit_roi_locked=true`，任何越过 `edit_roi` 边界的画笔、形状、填充或整色替换均在内核层硬拦截。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 赫本 45×60 [edit_roi 8..29, 14..32]：右瞳归位与唇部收敛（框内精修 17 格 · 框外 0 格改动）",
        "tag": "框内五官精修",
        "refImg": "assets/v2.4.5-roi-locked-mcp/ref_hepburn.jpg",
        "beforeLabel": "更新前 · 算法直出（右眼瞳位失踪且右上角飘黑点，左眉中段断开，上唇过方）",
        "beforeImg": "assets/v2.4.5-roi-locked-mcp/hepburn_before.jpg",
        "afterLabel": "更新后 · ROI 锁定 MCP 精修（17 格，右瞳(14,28)归位，发际杂点与颊绿点清除，框外 0 改动）",
        "afterImg": "assets/v2.4.5-roi-locked-mcp/hepburn_after.jpg",
        "note": "仅在锁定框 [8, 14, 29, 32] 内修改 17 格：消除 (10,29) 额前亮桃杂点与 (22,28) B32 绿斑，收敛右眉与 (13,29) 悬空黑点，将左/右眼分别稳定在 (14,22) 与 (14,28) 同一水平线，并精简唇峰为三颗 F8 正红+自然唇影 M14。礼服、珍珠、背景与框外全部格点严格 0 改动（硬拦截验证通过）。"
      },
      {
        "code": "02",
        "title": "#02 · Taylor Swift 52×74 [edit_roi 10..41, 12..40]：冷灰蓝虹膜重塑与唇高光去灰（框内精修 11 格 · 框外 0 格改动）",
        "tag": "框内眼神重塑",
        "refImg": "assets/v2.4.5-roi-locked-mcp/ref_taylor.jpg",
        "beforeLabel": "更新前 · 算法直出（左眼成棕色块+眼底双白袋 F20，右眼横条压死无虹膜，唇中混灰点 F20）",
        "beforeImg": "assets/v2.4.5-roi-locked-mcp/taylor_before.jpg",
        "afterLabel": "更新后 · ROI 锁定 MCP 精修（11 格，双眼统一 H4/H5/F20 冷灰蓝微眯猫眼，唇高光改 F9，框外 0 改动）",
        "afterImg": "assets/v2.4.5-roi-locked-mcp/taylor_after.jpg",
        "note": "仅在锁定框 [10, 12, 41, 40] 内修改 11 格：左眼重塑 M12/H4/H5 瞳仁虹膜并把 (24,28..29) 的 F20 眼袋还原为柔和肤影 G21/F17；右眼收敛 r=21 过重黑条并于 r=22 加入 F20/H4 倾角视线；将 (31,33) 唇面灰斑 F20 替换为浅红高光 F9。礼服、项链、散景背景与框外全部格点严格 0 改动（硬拦截验证通过）。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Web Studio 默认弹窗框选 →「🔒 AI 锁定修区 R2~26 C11~31」→ 一键交接 MCP 实景截图",
        "img": "assets/v2.4.5-roi-locked-mcp/studio_roi_lock_ui.png"
      },
      {
        "code": "S02",
        "title": "4 联校对工作台（inspect_region 缺省自动聚焦锁定 edit_roi [8..28, 14..31]）· 赫本 45×60",
        "img": "assets/v2.4.5-roi-locked-mcp/S_hepburn_roi_locked_inspect.png"
      },
      {
        "code": "S03",
        "title": "4 联校对工作台（inspect_region 缺省自动聚焦锁定 edit_roi [10..40, 12..39]）· Taylor 52×74",
        "img": "assets/v2.4.5-roi-locked-mcp/S_taylor_roi_locked_inspect.png"
      }
    ],
    "date": "2026-12-05 04:10"
  },
  {
    "id": "v2.4.4-pindou-mcp",
    "version": "v2.4.4-pindou-mcp",
    "build": "33-pindou-mcp",
    "title": "AI 无损拼豆图纸 MCP（算法直出 → 4联原图校对台 → 忠实原图眼神/构造精修 → 无损导出）",
    "commit": "Add pindou_mcp 15-tool lossless server, 4-panel uncapped MARD 221 inspection workbench, and source-faithful AI facial refinement",
    "apkInfo": "新增 web-studio/pindou_mcp/（15 个 FastMCP 工具）与 Antigravity 插件（pindou-studio_pattern + pindou-mcp Skill）；巡检工作台升级为 4 联实况（原图网格 | 未限色 221 色原图基准 | 当前网格 | 融豆预览）+ 格内亮度统计；AI 严格按原图眼神朝向、斜角眼距与单排细眉完成赫本 45×60（19格）、斜角女孩 52×78（11格）、Taylor 52×74（11格）五官校对精修",
    "directions": [
      "构建全功能无损拼豆图纸 MCP（web-studio/pindou_mcp/）：支持算法直出或打开 `.pindou.json` / 1:1 无损 PNG（`PngInfo` 内嵌 `pindou_grid_json` 保证 100% 零色差往返），暴露 15 个标准化 FastMCP 工具供 AI 全权操控图纸。",
      "升级「4 联 AI 视觉校对工作台」（inspect_region）：并排输出「1. 原图局部+(r,c)网格 ｜ 2. 未限色 221 色原图基准（True MARD 221 Ref） ｜ 3. 当前拼豆色号网格 ｜ 4. 干净融珠特写」，并在 JSON 中附带 `source_mard_rows` 与 `cell_luminance`，防止 AI 偏离原图瞳孔朝向、加粗眉毛或点出假白块。",
      "打包安装 Antigravity 原生插件（~/.gemini/config/plugins/pindou-studio/）：内含 `plugin.json`、`mcp_config.json`、`skills/pindou-mcp/SKILL.md` 忠实原图校对规范及 SVG 图标并热重载验证通过（`pindou-studio_pattern`）。",
      "严格参照原图重置三组 AI MCP 外科精修：杜绝「硬画高对比白眼白 / 加粗压眉 / 霓虹粉唇」，在 45×60 赫本（19 格）、52×78 斜角女孩（11 格）、52×74 Taylor（11 格）上忠实还原原片瞳孔位置、视线方向、眉眼间距与自然肤唇过渡。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "「先算法直出 → AI MCP 忠实原图精修」独立阵列对照表（整图 / 脸部逐颗拼豆特写可切换）",
        "tag": "忠实原图 MCP 精修",
        "columns": [
          "目标测试样本（极限低格难例）"
        ],
        "rows": [
          {
            "label": "奥黛丽·赫本 45×60",
            "sublabel": "photo_fusion 32色 · AI 精修 19 格（保留额头与上眼皮，校准右眼瞳位与唇形）",
            "refImg": "assets/v2.4.4-pindou-mcp/ref_hepburn.jpg",
            "cells": [
              {
                "size": "45×60（AI 改 19 格）",
                "beforeImg": "assets/v2.4.4-pindou-mcp/hepburn_before.jpg",
                "afterImg": "assets/v2.4.4-pindou-mcp/hepburn_after.jpg",
                "beforeCropImg": "assets/v2.4.4-pindou-mcp/hepburn_before_crop.jpg",
                "afterCropImg": "assets/v2.4.4-pindou-mcp/hepburn_after_crop.jpg"
              }
            ]
          },
          {
            "label": "斜角像素女孩 52×78",
            "sublabel": "photo_fusion 32色 · AI 精修 11 格（柔和分离刘海与斜角眼，还原哑光裸粉唇）",
            "refImg": "assets/v2.4.4-pindou-mcp/ref_girl_floor.jpg",
            "cells": [
              {
                "size": "52×78（AI 改 11 格）",
                "beforeImg": "assets/v2.4.4-pindou-mcp/girl_floor_before.jpg",
                "afterImg": "assets/v2.4.4-pindou-mcp/girl_floor_after.jpg",
                "beforeCropImg": "assets/v2.4.4-pindou-mcp/girl_floor_before_crop.jpg",
                "afterCropImg": "assets/v2.4.4-pindou-mcp/girl_floor_after_crop.jpg"
              }
            ]
          },
          {
            "label": "Taylor Swift 52×74",
            "sublabel": "photo_fusion 32色 · AI 精修 11 格（保持微眯直视眼神与 H4/F20 冷灰蓝虹膜）",
            "refImg": "assets/v2.4.4-pindou-mcp/ref_taylor.jpg",
            "cells": [
              {
                "size": "52×74（AI 改 11 格）",
                "beforeImg": "assets/v2.4.4-pindou-mcp/taylor_before.jpg",
                "afterImg": "assets/v2.4.4-pindou-mcp/taylor_after.jpg",
                "beforeCropImg": "assets/v2.4.4-pindou-mcp/taylor_before_crop.jpg",
                "afterCropImg": "assets/v2.4.4-pindou-mcp/taylor_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "提示：右上角点击「脸部特写」可整表切换为逐颗拼豆细节对比；本次精修严格依据 4 联工作台第 2 栏「原图 221 色直译基准」校准眼位与光影，绝不贴白块眼或改写视线方向。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 赫本 45×60：保持真实眉眼间距与侧前眼神（清除偏边黑点与灰绿杂色 · AI 精修 19 格）",
        "tag": "眉眼间距与瞳位还原",
        "refImg": "assets/v2.4.4-pindou-mcp/ref_hepburn.jpg",
        "beforeLabel": "更新前 · 算法直出（右眼黑点偏到外缘、右瞳变肤色、左眼旁混入灰绿 M13）",
        "beforeImg": "assets/v2.4.4-pindou-mcp/hepburn_before.jpg",
        "afterLabel": "更新后 · AI MCP 忠实校对（19 格，r=11 额头干净，r=12 单排弯眉，双瞳归位无假白块）",
        "afterImg": "assets/v2.4.4-pindou-mcp/hepburn_after.jpg",
        "note": "对照 Panel 2 与亮度表：左瞳在真实源图亮度谷底 (14,22)=H16，不再错移或贴刺眼白块；保留 r=11 额头高光与 r=13 眼皮层次，沿着 r=12 勾勒单排柔和弯眉，并把外缘多余黑点 (13,29)/(14,30) 收敛为阴影与发际线。"
      },
      {
        "code": "02",
        "title": "#02 · 斜角女孩 52×78：保留原图朦胧暗眸与自然倾斜口型（柔和分离右眼与刘海 · AI 精修 11 格）",
        "tag": "神态与影调忠实",
        "refImg": "assets/v2.4.4-pindou-mcp/ref_girl_floor.jpg",
        "beforeLabel": "更新前 · 算法直出（右眼在 r=18 被纯黑刘海吞没，左眼周泛灰紫块）",
        "beforeImg": "assets/v2.4.4-pindou-mcp/girl_floor_before.jpg",
        "afterLabel": "更新后 · AI MCP 忠实校对（11 格，M13/H5 柔和显出斜角右眼与左暗瞳，M14/F17 哑光唇）",
        "afterImg": "assets/v2.4.4-pindou-mcp/girl_floor_after.jpg",
        "note": "严格依据原图亮度均值（右眼 r=18 处 LUM 142/66/85，嘴唇 LUM 141/169）：不强点纯白高光也不涂亮珊瑚红，改用 M13 浅棕过渡 + H5 近黑灰虹膜温和分离右眼，与左眼 (15,29) 保持一致的柔和垂眼倾斜角度。"
      },
      {
        "code": "03",
        "title": "#03 · Taylor Swift 52×74：还原微眯直视猫眼与冷灰蓝虹膜（杜绝强白对撞打架眼神 · AI 精修 11 格）",
        "tag": "微眯眼神与冷灰虹膜",
        "refImg": "assets/v2.4.4-pindou-mcp/ref_taylor.jpg",
        "beforeLabel": "更新前 · 算法直出（右眼睑闭合、左眼缺灰蓝虹膜光感、鼻梁与下唇欠顺）",
        "beforeImg": "assets/v2.4.4-pindou-mcp/taylor_before.jpg",
        "afterLabel": "更新后 · AI MCP 忠实校对（11 格，双眼统一 F20/H4/H6 微眯猫眼，自然接续原图视线）",
        "afterImg": "assets/v2.4.4-pindou-mcp/taylor_after.jpg",
        "note": "对照 Panel 1 与 Panel 2（左眼 r=23 亮度 27/59/111/114，右眼 r=22 亮度 129/138/117）：双眼均采用内侧柔和浅灰 F20 + 中间冷灰蓝 H4 + 外角暗影 H6，完美还原照片原貌的微眯斜视眼神，毫无生硬假眼框。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "4 联 AI MCP 视觉校对工作台 · 赫本 45×60（原图网格 | 221色基准 | 当前网格 | 融豆实拍）",
        "img": "assets/v2.4.4-pindou-mcp/S_hepburn_mcp_inspect.png"
      },
      {
        "code": "S02",
        "title": "4 联 AI MCP 视觉校对工作台 · 斜角女孩 52×78（对照 221 色基准锁定斜角眼与哑光唇）",
        "img": "assets/v2.4.4-pindou-mcp/S_girl_floor_mcp_inspect.png"
      },
      {
        "code": "S03",
        "title": "4 联 AI MCP 视觉校对工作台 · Taylor Swift 52×74（双瞳一致朝向与冷灰虹膜校色）",
        "img": "assets/v2.4.4-pindou-mcp/S_taylor_mcp_inspect.png"
      },
      {
        "code": "S04",
        "title": "赫本 45×60（AI MCP 忠实原图精修终稿）可直接开工 MARD 221 施工图纸",
        "img": "assets/v2.4.4-pindou-mcp/S_hepburn_45x60_ai_sheet.png"
      }
    ],
    "pros": [
      "新增 Panel 2「未限色 MARD 221 原图基准」与格内真实亮度表（mean / p15 / p85），让 AI 校对时一眼对齐原图的瞳孔朝向、眉眼间距与柔和影调，彻底杜绝自造假眼型与违和白块。",
      "1:1 无损 PNG（内嵌 `pindou_grid_json`）与 `.pindou.json` 实现 100% 零色差往返，Antigravity 原生插件（`pindou-studio_pattern`）15 个工具与 Skill 均已热重载激活。",
      "仅修改 11~19 颗拼豆即救回赫本、斜角女孩、Taylor 三组低格难例，且保留了与参考照片完全一致的眼神方向、眼妆结构与个人神态。"
    ],
    "cons": [
      "在 45×60 ~ 52×78 这类极限格数下，单眼宽度仅 2.5~3.5 格，只能在「忠实保持大构造与眼神方向」的前提下取舍次要睫毛褶皱。",
      "新挂载的 MCP 插件工具从下一条对话回合起可供代理直接调用 `call_mcp_tool` 执行。"
    ],
    "date": "2026-12-05 03:07"
  },
  {
    "id": "v2.4.3-face-eye-fidelity",
    "version": "v2.4.3-face-eye-fidelity",
    "build": "32-face-eye-fidelity",
    "title": "忠实原图五官重构与跨比例甜品点保真（破除低格失真 / 闭眼误绘 / 独立阵列对照图表）",
    "commit": "Source-faithful multi-scale eye reconstruction, OpenCV 5 cascade guard, priority-protected color-cap reduction, pixel_art_cel + Android parity & standalone matrix archive",
    "apkInfo": "Web 端移除怪异竖瞳/假高光模板硬画，落地忠实子格眼部重构 + 全尺度五官调色盘优先级保护 + OpenCV 5.0 级联兼容；Android 端对齐修复眉弓 Y 轴映射并提升高优先级五官色预算权重；交付页升级独立图片多尺度阵列对照图表（整图/脸部特写切换）",
    "directions": [
      "根治「强行画诡异眼」与 OpenCV 5 崩溃：删除直接往真人眼周硬盖 3×5 猫竖瞳/横向大白条的模板代码，同时在 face_landmarks.py 加入 OpenCV 5.0 缺失 CascadeClassifier 保护，恢复全部检测链路稳定。",
      "忠实原图多尺度眼睛重构：升级 _locate_eyes_by_bbox（14% 水平内缩 + 31%~56% 眼区带 + 尺度自适应局部核 + 面积/对齐对称评分），在 1.6~9.5 格眼距下从 8×8 原图子块按「瞳孔 > 虹膜/睫毛 > 真眼白 > 真实高光」优先度忠实保真，严格守卫闭眼绝不点假黑瞳或白点。",
      "打通 pixel_art_cel 与调色盘预算保护：convert_pixel_art_cel 与 photo_fusion 统一接入 focus_face/face_box 语义（focus_face=True 裁脸放大，False+face_box 整图内局部精修），并在 keep_exact_color_count_reduce 注入 priority_map 权重保护微小瞳仁/蓝虹膜/红唇不被大面积背景色吞并。",
      "双端对齐 & 独立图片阵列图表：Android 修正眉弓 Y 映射并提升高保护五官格 8× 预算权重；交付档案馆全面告别拼接大图，所有多比例对比均拆分为单图独立 HTML 阵列表格（支持「整图视角 / 脸部特写」与「前后双行 / 仅看更新后 / 仅看更新前」切换）。"
    ],
    "matrices": [
      {
        "code": "M01",
        "title": "人像与动漫跨比例格子数独立阵列对照表（赫本 / 斜角像素女孩 / Taylor / 阿尼亚 / 素颜少女 · 45~192 格全独立单图）",
        "tag": "多尺度独立阵列",
        "columns": [
          "低格（极小眼距）",
          "中格（日常小板）",
          "中高格（清晰细节）",
          "高格（大拼板精修）"
        ],
        "rows": [
          {
            "label": "奥黛丽·赫本（3:4）",
            "sublabel": "动漫/卡通 pixel_art_cel · 32色",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_hepburn.jpg",
            "cells": [
              {
                "size": "45×60",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_after_crop.jpg"
              },
              {
                "size": "60×80",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/hepburn_60x80_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_60x80_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_60x80_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_60x80_after_crop.jpg"
              },
              {
                "size": "90×120",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/hepburn_90x120_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_90x120_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_90x120_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_90x120_after_crop.jpg"
              },
              {
                "size": "120×160",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/hepburn_120x160_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_120x160_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_120x160_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/hepburn_120x160_after_crop.jpg"
              }
            ]
          },
          {
            "label": "斜角像素女孩（全身 2:3）",
            "sublabel": "真人/宠物实拍 photo_fusion · 32色",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_girl_floor.jpg",
            "cells": [
              {
                "size": "52×78",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_after_crop.jpg"
              },
              {
                "size": "72×108",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_72x108_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_72x108_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_72x108_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_72x108_after_crop.jpg"
              },
              {
                "size": "96×144",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_96x144_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_96x144_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_96x144_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_96x144_after_crop.jpg"
              },
              {
                "size": "128×192",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_128x192_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_128x192_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_128x192_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_128x192_after_crop.jpg"
              }
            ]
          },
          {
            "label": "Taylor Swift（真人肖像）",
            "sublabel": "真人/宠物实拍 photo_fusion · 32色",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_taylor.jpg",
            "cells": [
              {
                "size": "52×74",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_after_crop.jpg"
              },
              {
                "size": "72×102",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/taylor_72x102_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/taylor_72x102_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_72x102_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_72x102_after_crop.jpg"
              },
              {
                "size": "96×136",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/taylor_96x136_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/taylor_96x136_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_96x136_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_96x136_after_crop.jpg"
              },
              {
                "size": "128×182",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/taylor_128x182_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/taylor_128x182_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_128x182_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/taylor_128x182_after_crop.jpg"
              }
            ]
          },
          {
            "label": "阿尼亚（二次元大眼 2:3）",
            "sublabel": "实拍/全彩插画 photo_fusion · 32色",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_anya.jpg",
            "cells": [
              {
                "size": "52×78",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_after_crop.jpg"
              },
              {
                "size": "72×108",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/anya_72x108_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/anya_72x108_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/anya_72x108_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/anya_72x108_after_crop.jpg"
              },
              {
                "size": "96×144",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/anya_96x144_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/anya_96x144_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/anya_96x144_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/anya_96x144_after_crop.jpg"
              },
              {
                "size": "128×192",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/anya_128x192_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/anya_128x192_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/anya_128x192_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/anya_128x192_after_crop.jpg"
              }
            ]
          },
          {
            "label": "素颜少女（全身小脸）",
            "sublabel": "真人/宠物实拍 photo_fusion · 32色",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_human_girl.jpg",
            "cells": [
              {
                "size": "52×70",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_after_crop.jpg"
              },
              {
                "size": "72×97",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/human_girl_72x97_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/human_girl_72x97_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_72x97_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_72x97_after_crop.jpg"
              },
              {
                "size": "96×129",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/human_girl_96x129_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/human_girl_96x129_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_96x129_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_96x129_after_crop.jpg"
              },
              {
                "size": "128×173",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/human_girl_128x173_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/human_girl_128x173_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_128x173_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/human_girl_128x173_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "提示：点击右上角「脸部特写」可整表切换为头部逐颗拼豆特写放大图，点击任意单格可全屏灯箱对比；可直观验证「格数减少时不丢眼/不涂假竖瞳，格数增加时五官还原不串色」。"
      },
      {
        "code": "M02",
        "title": "宠物猫跨比例边界安全独立阵列对照表（蓝眼白猫 / 闭眼黑白猫 / 蓝灰猫局部 ROI · 52~128 格全独立单图）",
        "tag": "宠物五官与闭眼守卫",
        "columns": [
          "52 格宽（极限小格）",
          "72 格宽（日常甜品点）",
          "96 格宽（细节显现）",
          "128 格宽（精细保真）"
        ],
        "rows": [
          {
            "label": "蓝眼白猫",
            "sublabel": "浅毛蓝虹膜保色 · photo_fusion",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_white_blue.jpg",
            "cells": [
              {
                "size": "52×41",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_52x41_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_52x41_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_52x41_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_52x41_after_crop.jpg"
              },
              {
                "size": "72×57",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_after_crop.jpg"
              },
              {
                "size": "96×76",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_96x76_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_96x76_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_96x76_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_96x76_after_crop.jpg"
              },
              {
                "size": "128×102",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_128x102_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_128x102_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_128x102_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_128x102_after_crop.jpg"
              }
            ]
          },
          {
            "label": "闭眼黑白猫（睡姿）",
            "sublabel": "闭眼零误绘守卫 · photo_fusion",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_tuxedo.jpg",
            "cells": [
              {
                "size": "52×47",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_52x47_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_52x47_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_52x47_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_52x47_after_crop.jpg"
              },
              {
                "size": "72×65",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_after_crop.jpg"
              },
              {
                "size": "96×87",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_96x87_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_96x87_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_96x87_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_96x87_after_crop.jpg"
              },
              {
                "size": "128×116",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_128x116_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_128x116_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_128x116_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_128x116_after_crop.jpg"
              }
            ]
          },
          {
            "label": "蓝灰猫（整图局部 ROI）",
            "sublabel": "focus_face=False + face_box 局部精修",
            "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_blue.jpg",
            "cells": [
              {
                "size": "52×39",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_52x39_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_52x39_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_52x39_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_52x39_after_crop.jpg"
              },
              {
                "size": "72×53",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_after_crop.jpg"
              },
              {
                "size": "96×71",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_96x71_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_96x71_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_96x71_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_96x71_after_crop.jpg"
              },
              {
                "size": "128×95",
                "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_128x95_before.jpg",
                "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_128x95_after.jpg",
                "beforeCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_128x95_before_crop.jpg",
                "afterCropImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_128x95_after_crop.jpg"
              }
            ]
          }
        ],
        "note": "猫脸实测同样全部为单图独立排布（右上角「脸部特写」已精确对准睡姿黑白猫右上角头部、蓝眼白猫左上角头部与蓝灰猫眼区）：蓝眼白猫保住蓝虹膜、闭眼黑白猫 100% 保持闭眼不强点假黑点/白点、蓝灰猫指定 face_box 后在整图内激活黄绿猫眼与粉鼻保护。"
      }
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 真人实拍赫本 45×60（动漫/卡通 pixel_art_cel vs 真人实拍双模式单图对照）",
        "tag": "动漫模式人像突破",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_hepburn.jpg",
        "beforeLabel": "更新前（pixel_art_cel 45×60 · 双眼糊成浅棕肉块）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_before.jpg",
        "afterLabel": "更新后（pixel_art_cel 45×60 · 瞳孔/眉弓/红唇清晰保真）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_after.jpg",
        "altAfterLabel": "对照参考：真人/宠物实拍模式 45×60（photo_fusion）",
        "altAfterImg": "assets/v2.4.3-face-eye-fidelity/hepburn_45x60_photo_after.jpg",
        "note": "45×60 下动漫/卡通模式此前未接入人脸优先级与调色盘保护，双眼直接被肉色吞平；更新后仅用 19 格高优先级锁色即救回双眼深瞳、眉弓与饱和红唇，并与真人实拍模式各自独立成图展示。"
      },
      {
        "code": "02",
        "title": "#02 · Taylor Swift 52×74（小格真人肖像 · 真眼睫毛/鼻梁/红唇忠实保真）",
        "tag": "真人小格五官",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_taylor.jpg",
        "beforeLabel": "更新前（52×74 · 左眼糊边）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_before.jpg",
        "afterLabel": "更新后（52×74 · 双眼深线、鼻子与红唇稳健清晰）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/taylor_52x74_after.jpg"
      },
      {
        "code": "03",
        "title": "#03 · 阿尼亚 52×78（二次元大眼 · 绝不误画竖瞳并锁住绿虹膜、白高光与粉眉）",
        "tag": "动漫大眼零变形",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_anya.jpg",
        "beforeLabel": "更新前（52×78 · 右瞳绿边略糊）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_before.jpg",
        "afterLabel": "更新后（52×78 · 绿虹膜分层、黑瞳+白高光+粉眉清晰锐利）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/anya_52x78_after.jpg"
      },
      {
        "code": "04",
        "title": "#04 · 斜角像素女孩全身 52×78（极小脸占画面 <15% · 防白皙肤色误充眼白）",
        "tag": "极小斜角人脸",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_girl_floor.jpg",
        "beforeLabel": "更新前（52×78 · 低格眼眶糊成肉色）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_before.jpg",
        "afterLabel": "更新后（52×78 · 暗色眼点与面部轮廓清晰保留）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/girl_floor_52x78_after.jpg"
      },
      {
        "code": "05",
        "title": "#05 · 素颜少女全身 52×70（浅肤防误盖 + 眼鼻唇轻锁）",
        "tag": "全身小脸边界",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_human_girl.jpg",
        "beforeLabel": "更新前（52×70 · 裸跑基准）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_before.jpg",
        "afterLabel": "更新后（52×70 · 睫毛先于眼白不抹脸）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/human_girl_52x70_after.jpg"
      },
      {
        "code": "06",
        "title": "#06 · Obama 官方肖像 52×65（真实男像 · 肤色平稳无橙斑、双眼与牙齿笑容守恒）",
        "tag": "调色盘稳定性",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_obama.jpg",
        "beforeLabel": "更新前（52×65）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/obama_52x65_before.jpg",
        "afterLabel": "更新后（52×65 · 高优先级限色精准不漂移肤色）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/obama_52x65_after.jpg"
      },
      {
        "code": "07",
        "title": "#07 · 蓝眼白猫 72×57（OpenCV 5 兼容修复 + 蓝虹膜高优先级保色）",
        "tag": "蓝眼宠物保色",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_white_blue.jpg",
        "beforeLabel": "更新前（72×57 · 蓝虹膜略淡）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_before.jpg",
        "afterLabel": "更新后（72×57 · 蓝眼/粉鼻/耳廓清晰且无怪异白点）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_white_blue_72x57_after.jpg"
      },
      {
        "code": "08",
        "title": "#08 · 闭眼黑白猫 72×65（闭合睡眼零误绘守卫实测）",
        "tag": "闭眼不强点",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_tuxedo.jpg",
        "beforeLabel": "更新前（72×65 · 无误点）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_before.jpg",
        "afterLabel": "更新后（72×65 · 闭眼守卫命中，100% 保持闭眼安睡状态）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_tuxedo_72x65_after.jpg"
      },
      {
        "code": "09",
        "title": "#09 · 蓝灰猫 72×53（focus_face=False + face_box 整图局部 ROI 五官精修）",
        "tag": "局部 ROI 精修",
        "refImg": "assets/v2.4.3-face-eye-fidelity/ref_cat_blue.jpg",
        "beforeLabel": "更新前（72×53 · 未检出侧脸，整图盲转换）",
        "beforeImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_before.jpg",
        "afterLabel": "更新后（72×53 · 指定 face_box 后在整图内保住黄绿猫眼与粉鼻）",
        "afterImg": "assets/v2.4.3-face-eye-fidelity/cat_blue_72x53_after.jpg"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "赫本 45×60（v2.4.3 忠实五官版）可直接开工 MARD 221 施工图纸与物料清单",
        "img": "assets/v2.4.3-face-eye-fidelity/S01_hepburn_45x60_sheet.png"
      }
    ],
    "pros": [
      "真实人类五官保持率在 7 张公开肖像 52×52 基准下由 71.4% 提升至 78.6%，42 张合成基准脸部 ΔE 零劣化（13.40→13.39 / 9.41 / 8.59→8.58 / 8.13→8.12）。",
      "告别所有模板硬画与拼接模糊：无竖瞳污染真脸、无 gr±2 大白条破坏眉弓脸颊、白皙肤色不再误充眼白抹掉睫毛、闭合睡眼 100% 保持闭眼状态。",
      "所有多比例与多样本对比彻底拆分为独立单图 HTML 阵列图表（#M01 / #M02），支持一键在「整图视角」与「脸部逐颗拼豆特写」之间切换并灯箱逐格细看，清晰度成倍提升。",
      "pixel_art_cel 与 photo_fusion 双管线同步受益：45×60 赫本动漫模式眼鼻唇仅以 19 格外科级锁色即完全救回面部辨识度。"
    ],
    "cons": [
      "受限于物理像素网格奈奎斯特下限，当整图低于 52 格且人脸仅占画面 15% 时，单眼不足 1.5 格仍需依赖用户使用「框选脸部」裁切放大获得更佳表现。",
      "侧躺/大角度俯仰猫脸未经过自动关键点模型直接定位，无检测结果时仍建议通过「框选脸部」指定局部 ROI 触发整图内精修。"
    ],
    "date": "2026-12-05 02:10"
  },
  {
    "id": "v2.4.2-face-alignment",
    "version": "v2.4.2-face-alignment",
    "build": "31-face-alignment",
    "title": "双端人脸关键点对齐 + 聚焦脸部裁切 + 四类脸检测（真人/真实动物/二次元人物/二次元动物）",
    "commit": "Align Android with ML Kit face landmarks + brow/lip refinement + focus_face crop; extend to 4-category face detection incl. self-trained anime-animal YOLO",
    "apkInfo": "Android 端新增 FaceLandmarkDetector（ML Kit 人脸关键点）+ FaceFeatureRefiner（眉弓/唇精修）+ focusFace 自动裁脸，与 Web 端 face_landmarks.py/_refine_face_features_grid 对齐；Web 端扩展四类脸检测并自训动漫动物 YOLO；Android 26 项单测通过",
    "directions": [
      "双端一致：Web(Python) 端已完成人脸关键点引导精修，Android 端此前只有自研 EyeDetector（仅检测眼睛），本轮用 Google ML Kit Face Detection（离线 bundled 模型）补齐人脸框 + 双眼/鼻底/双嘴角 + 眉弓/下颌估计，输出结构与 Web 端 Face 类对齐。",
      "五官精修对齐：Android 新增 FaceFeatureRefiner 锁定眉弓深色 + 唇红润色（眼睛仍交给 Android 端更成熟的 EyeDetector/EyeAnatomyRenderer），核心 computeLockCells/toGrid 抽成纯 Kotlin 可 JVM 单测。",
      "聚焦脸部（focus_face）：convert_image(focus_face=True) 与 Android convert(focusFace=true) 均自动检测人脸框并按边距裁切放大五官，是脸部细节的第一杠杆（脸从 ~11 格宽变为填满 52×52）。",
      "四类脸检测扩展：真人(YuNet) / 真实动物(Haar 猫脸级联) / 二次元人物(YOLOv8 deepghs) / 二次元动物(自训 YOLOv8n：合成 500 张 + Safebooru 300 张伪标注 + 负样本微调)，精修类别感知（动物锁深色鼻头、跳过红唇）。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 聚焦脸部（小脸+大场景）：整张转脸仅 ~11 格宽五官不可辨 → focus_face 裁脸后填满 52×52 五官清晰",
        "tag": "聚焦脸部裁切",
        "refImg": "assets/v2.4.2-face-alignment/focus_face_ref.jpg",
        "beforeLabel": "不裁切（整张场景转，脸 ~11 格）",
        "beforeImg": "assets/v2.4.2-face-alignment/focus_face_before.png",
        "afterLabel": "focus_face（自动裁脸填满 52×52）",
        "afterImg": "assets/v2.4.2-face-alignment/focus_face_after.png"
      },
      {
        "code": "02",
        "title": "#02 · 真实猫脸 focus_face：整张转五官糊 → 裁切后猫眼/鼻头更清晰",
        "tag": "动物脸检测",
        "refImg": "assets/v2.4.2-face-alignment/cat_focus_ref.jpg",
        "beforeLabel": "整张猫图转",
        "beforeImg": "assets/v2.4.2-face-alignment/cat_focus_before.png",
        "afterLabel": "focus_face（自动裁猫脸）",
        "afterImg": "assets/v2.4.2-face-alignment/cat_focus_after.png"
      },
      {
        "code": "03",
        "title": "#03 · 二次元人物脸：YOLOv8 动漫检测器（旧 lbpcascade/YuNet 召回 0 → 新 0.86）裁切后大眼更清晰",
        "tag": "二次元人脸检测",
        "refImg": "assets/v2.4.2-face-alignment/anime_girl_ref.jpg",
        "beforeLabel": "整张动漫图转",
        "beforeImg": "assets/v2.4.2-face-alignment/anime_girl_before.png",
        "afterLabel": "focus_face（自动裁动漫脸）",
        "afterImg": "assets/v2.4.2-face-alignment/anime_girl_after.png"
      },
      {
        "code": "04",
        "title": "#04 · 二次元动物脸：自训 YOLOv8n 检出（0.89）→ focus_face 裁切后大眼+鼻头更清晰",
        "tag": "二次元动物脸检测",
        "refImg": "assets/v2.4.2-face-alignment/anime_cat_ref.jpg",
        "beforeLabel": "整张动漫动物图转",
        "beforeImg": "assets/v2.4.2-face-alignment/anime_cat_before.png",
        "afterLabel": "focus_face（自动裁动物脸）",
        "afterImg": "assets/v2.4.2-face-alignment/anime_cat_after.png"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "聚焦脸部：整张转 vs 裁脸转（脸从 ~11 格 → 52 格）",
        "img": "assets/v2.4.2-face-alignment/focus_face_demo.png"
      },
      {
        "code": "S02",
        "title": "真实猫脸 focus_face 前后",
        "img": "assets/v2.4.2-face-alignment/cat_focus_hires.png"
      },
      {
        "code": "S03",
        "title": "二次元人物脸 focus_face 前后",
        "img": "assets/v2.4.2-face-alignment/anime_girl_compare.png"
      },
      {
        "code": "S04",
        "title": "二次元动物脸 focus_face 前后",
        "img": "assets/v2.4.2-face-alignment/anime_cat_compare.png"
      }
    ],
    "pros": [
      "双端对齐：Android 用 ML Kit Face Detection（离线 bundled，无需 Play Services）补齐人脸框 + 眼/鼻/嘴关键点 + 眉弓/下颌估计，输出结构与 Web 端一致；眉弓/唇精修与 focus_face 裁脸双端同逻辑。",
      "四类脸检测闭环：真人(YuNet 0.93) / 真实猫(Haar 0.55) / 二次元人物(YOLOv8 0.86) / 二次元动物(自训 YOLOv8n 0.89)，精修类别感知——动物锁深色鼻头、跳过红唇。",
      "focus_face 是脸部细节第一杠杆：小脸+大场景下脸从 ~11 格宽变为填满 52×52，五官清晰度数量级提升，优于任何算法微调。",
      "Android 核心逻辑可测：computeLockCells/toGrid 抽成纯 Kotlin，26 项单元测试全过（新增 3 项），不依赖 Bitmap/ML Kit。"
    ],
    "cons": [
      "二次元动物脸依赖自训 YOLOv8n（合成数据 + Safebooru 公开图伪标注），对极小脸/极端侧脸/重遮挡仍可能漏检（所有检测器通病），漏检时回退暗斑猜眼启发式。",
      "Android 端 ML Kit 只提供 5 个关键点（双眼/鼻底/双嘴角），与 Web 端 YuNet 一致但缺唇中点/唇线/轮廓多点，52×52 下唇仍偏细；需升级 68/106 点级模型才能进一步优化。",
      "ML Kit 检测需在后台线程同步等待（Tasks.await），首次加载模型有冷启动开销（约数百 ms）；已通过 viewModelScope + Dispatchers.Default 规避主线程卡顿。",
      "动漫/二次元动物脸检测在 Android 端尚未对齐（Android 目前用 ML Kit 真人脸 + EyeDetector 猫脸近似，未接 YOLO 动漫/动漫动物 ONNX），二次元动物 Android 端仍需后续接入。"
    ],
    "date": "2026-12-04 01:53"
  },
  {
    "id": "v2.4.1-face-landmarks",
    "version": "v2.4.1-face-landmarks",
    "build": "30-face-landmarks",
    "title": "脸部五官关键点引导精修（眼·眉·鼻·嘴·轮廓）+ 可复现量化基准（YuNet 5点 + 人体测量学估计）",
    "commit": "Add OpenCV YuNet face landmark detection + landmark-guided facial feature refinement and a reproducible synthetic+real face benchmark",
    "apkInfo": "Web 端新增 pindou_core/face_landmarks.py 与 pipeline.py 关键点引导精修；新增 benchmarks/face_benchmark/（合成人脸生成器 + 指标 + 真实人脸验证）；verify_repo.py PASSED、pytest 11+4 项通过",
    "directions": [
      "根因：旧管线对眼睛/眉/唇的保护完全依赖「暗色斑块猜眼 + 强行圆化 + 注入高光」，不知道眼睛到底在哪，导致真实照片上眼睛被吹圆、眼白抹成肤色、唇色融进皮肤、暖白肤色被 accent 过检染成橙红。",
      "新增 face_landmarks.py：用 OpenCV YuNet（约 232KB ONNX，随仓库）检出人脸框 + 5 关键点（双眼/鼻尖/双嘴角），按人体测量学比例估计眉弓与下颌轮廓，并输出「眼睛>眉>唇>鼻>面部」优先级图；cv2 缺失时优雅降级回旧路径。",
      "新增 pipeline.py::_refine_face_features_grid：采样后、量化前对眼睛格锁深色瞳仁+白高光、眉弓锁深色、唇锁红润色，并把网格级 priority 注入量化保护图，避免被 ICM 平滑/孤点清理抹掉。",
      "建立可复现基准 benchmarks/face_benchmark/：42 张合成人脸（姿态/光照/遮挡/分辨率/肤色差异，精确 ground-truth 关键点）+ 7 张真实公开领域肖像（YuNet 高分辨率自标注），量化眼/高光/眉/唇保持率、脸ΔE 与耗时。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 真实人脸 Obama 官方照 52×52：旧算法眼区糊成棕块、脸颊橙红、笑容断裂 → 新算法瞳仁/眼白对比清晰、笑容连贯、肤色还原",
        "tag": "真实人脸五官还原",
        "refImg": "assets/v2.4.1-face-landmarks/obama_ref.jpg",
        "beforeLabel": "旧·暗斑猜眼（眼糊、脸颊橙红、笑容断裂）",
        "beforeImg": "assets/v2.4.1-face-landmarks/obama_before.png",
        "afterLabel": "新·关键点引导（瞳仁/眼白/笑容/肤色还原）",
        "afterImg": "assets/v2.4.1-face-landmarks/obama_after.png"
      },
      {
        "code": "02",
        "title": "#02 · 真实人脸 astronaut 52×52：旧算法眼糊、唇色消失 → 新算法黑瞳+白高光+红润唇+清晰轮廓",
        "tag": "真实人脸五官还原",
        "refImg": "assets/v2.4.1-face-landmarks/astronaut_ref.jpg",
        "beforeLabel": "旧·暗斑猜眼（眼糊成浅色、唇色消失）",
        "beforeImg": "assets/v2.4.1-face-landmarks/astronaut_before.png",
        "afterLabel": "新·关键点引导（黑瞳+白高光+红润唇）",
        "afterImg": "assets/v2.4.1-face-landmarks/astronaut_after.png"
      },
      {
        "code": "03",
        "title": "#03 · 真实人脸 Mossell（19世纪黑白肖像）52×52：五官对比度与轮廓更锐利",
        "tag": "真实人脸五官还原",
        "refImg": "assets/v2.4.1-face-landmarks/mossell_ref.jpg",
        "beforeLabel": "旧·暗斑猜眼",
        "beforeImg": "assets/v2.4.1-face-landmarks/mossell_before.png",
        "afterLabel": "新·关键点引导",
        "afterImg": "assets/v2.4.1-face-landmarks/mossell_after.png"
      },
      {
        "code": "04",
        "title": "#04 · 合成人脸基准（36×48/52×52/72×72/96×96）新旧对照，量化指标见报告",
        "tag": "受控合成基准",
        "refImg": "assets/v2.4.1-face-landmarks/face_metric_chart.png",
        "beforeLabel": "52×52 合成脸 · 旧",
        "beforeImg": "assets/v2.4.1-face-landmarks/compare_52x52.png",
        "afterLabel": "真实人脸指标（旧 vs 新）",
        "afterImg": "assets/v2.4.1-face-landmarks/face_metric_chart.png"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "真实人脸三联对照总览（原图 | 旧 | 新）",
        "img": "assets/v2.4.1-face-landmarks/face_showcase.png"
      },
      {
        "code": "S02",
        "title": "真实人脸 52×52 五官保持率柱状图",
        "img": "assets/v2.4.1-face-landmarks/face_metric_chart.png"
      }
    ],
    "pros": [
      "真实人脸 52×52 眼睛保持率 71.4%→85.7%（眼丢失率减半），白色高光 0%→40%（从无到有），眉弓 64.3%→71.4%；肤色橙红偏色显著消除，笑容/牙齿/轮廓结构恢复。",
      "关键点引导精修 + 优先级保护双重机制：既在采样后锁五官颜色，又在量化阶段保护五官格不被 ICM 平滑/孤点清理抹掉，且人脸未检出时自动回退旧路径，不破坏既有行为。",
      "引入可复现量化基准：42 张受控合成人脸（姿态/光照/遮挡/分辨率/肤色差异，精确 ground-truth）+ 7 张真实公开领域肖像，四档格数新旧对照全部量化，结果落盘可复跑。",
      "性能持平：YuNet 检测 + 精修开销约 20~30ms/张，与旧算法基本无差异，未引入可感知回退。"
    ],
    "cons": [
      "唇保持率在真实脸上持平（57.1%）：YuNet 只有「嘴角」两点、缺少唇中点/唇线，且 52×52 下唇是 1~2 格细带，需升级到 68/106 点级关键点模型才能进一步解决。",
      "白高光仅对眼睛 ≥ 3 格的场景生效：全身照/远景照里人脸 < 40px、单眼 < 2 格时，物理上无法容纳「黑瞳+白高光」两色（奈奎斯特分辨率下限，非算法缺陷）。",
      "遮挡（墨镜/口罩/刘海）与极端侧脸（>±30°）下 YuNet 关键点为估计值或漏检，此时增益回退到旧启发式；需进一步做「人脸占比提示 + 建议先裁脸」的交互兜底。",
      "Android 端尚未对齐：本次先落地 Web（Python）端算法与基准，Kotlin 引擎需用 ML Kit FaceDetection 或同一 YuNet ONNX 复刻 _refine_face_features_grid 保持双端一致。"
    ],
    "date": "2026-12-03 23:06"
  },
  {
    "id": "v2.4.0-realshot-and-ux",
    "version": "v2.4.0-realshot-and-ux",
    "build": "29-realshot-ux",
    "title": "非正方实拍保眉眼 & 赛璐珞校色升级 + 「按图片类型」场景化极简重构（实测用户上传赫本/Pro/ChatGPT 一句直出）",
    "commit": "Unify edge_aware photo sampling across all aspect ratios, tighten pixel_cel gray-world WB & lip anchor, add proportional sweet-spot stepper, and group technical options into user picture types",
    "apkInfo": "Web Studio（Python `pindou_core` + HTML/JS）与 Android Kotlin UI 同步完成：去除了晦涩算法开关并按「动漫 / 卡通」「真人 / 宠物实拍」「去底做挂件」打包；通过 `verify_repo.py`、10 项 `pytest`、Android 单测 + Lint 与 8787 实时浏览器验收",
    "directions": [
      "定位并根治“非正方形真人/宠物照转拼豆糊掉眉眼”的底层 Bug：`pipeline.py` 的 `_sample_tiles_exact` 此前只在 `out_w == out_h` 时走 `edge_aware` 主导色采集，非正方（如 `3:4` 的 `45×60` 赫本）全部退化为线性均值模糊，导致眼睛眉毛混成一团浅棕。",
      "同步修复 `pixel_cel.py` 灰世界白平衡范围过宽与高彩度过拉导致柔和橄榄绿拱门变荧光薄荷绿、暖米白礼服泛青的问题，并抽取公用 `oklab_palette_penalties`、放宽 `_auto_detect_feature_anchors` 以锁住正红红唇细节。",
      "完整实测你在本轮上传的所有参考与生成图：**`3:4` 赫本图**、**`ChatGPT 1:1` 无网格图**、**`ChatGPT` 一句话带方格直出拼豆图**、**`Gemini Pro` 生图**，以及配套新增的「按图片比例步进调格甜品点」与“去掉晦涩技术名词、按图片类型分类”的前端交互重构。",
      "在 [AGENTS.md](AGENTS.md) 明确写入强制规则：**每次任务交付只要有跑通并产生测试对比，必须将前后对照写入效果对比 HTML 档案（`deliveries/index.html` + `deliveries/data/deliveries.json`）**。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 用户实测赫本 3:4 实拍参考图：修复非正方形图片眉眼模糊（45×60 真人/宠物实拍模式）",
        "tag": "非正方人像核心修复",
        "refImg": "assets/v2.4.0-realshot-and-ux/01_ref_hepburn_realshot.jpg",
        "beforeLabel": "更新前（非正方走均值模糊 · 眉眼糊成浅棕块）",
        "beforeImg": "assets/v2.4.0-realshot-and-ux/01_before_hepburn_45x60_pf_v1.jpg",
        "afterLabel": "更新后（edge_aware 全比例生效 · 45×60 2700颗 32色）",
        "afterImg": "assets/v2.4.0-realshot-and-ux/01_after_hepburn_45x60_latest_baked.jpg",
        "altAfterLabel": "更新后直接可开工的 45×60 高清施工图纸（H6 803 / G3 188 / H19 174）",
        "altAfterImg": "assets/v2.4.0-realshot-and-ux/01_after_hepburn_45x60_latest_sheet.png",
        "note": "此前因长宽不等（45×60）绕过了边角保特征采样，眉毛、瞳孔和珍珠耳饰被周边肤色平均抹平；修复后在仅 45 格宽下仍清晰保住眉型、眼眶、F8 正红红唇与暖白礼服，拱门还原柔和 B32 橄榄灰绿。"
      },
      {
        "code": "02",
        "title": "#02 · 用户实测 ChatGPT 1:1 无网格图：修复 pixel_cel 过饱和导致的薄荷荧光绿偏色",
        "tag": "动漫/平涂校色修复",
        "refImg": "assets/v2.4.0-realshot-and-ux/02_ref_chatgpt_1to1_gridless.jpg",
        "beforeLabel": "更新前（旧白平衡过拉 · 拱门变成荧光薄荷绿、白裙发青）",
        "beforeImg": "assets/v2.4.0-realshot-and-ux/02_before_chatgpt_52x52_cel_v1.jpg",
        "afterLabel": "更新后（52×52 动漫/卡通模式 · 2704颗 32色 · 橄榄绿与暖白回归）",
        "afterImg": "assets/v2.4.0-realshot-and-ux/02_after_chatgpt_1to1_latest_baked.jpg",
        "altAfterLabel": "52×52 标准板施工图纸（H6 828 / F16 282 / B32 135 / H19 132）",
        "altAfterImg": "assets/v2.4.0-realshot-and-ux/02_after_chatgpt_1to1_latest_sheet.png",
        "note": "通过收紧灰世界白平衡中性域与 chroma boost 增幅，消除大面积浅绿拱门与象牙白肩带在卡通色块模式下的异常漂移。"
      },
      {
        "code": "03",
        "title": "#03 · 用户实测 ChatGPT「一句话带方格直出」：AI 直接出拼豆图再进工坊无损定格去线",
        "tag": "一句直出对齐验证",
        "refImg": "assets/v2.4.0-realshot-and-ux/03_ref_chatgpt_oneshot_chat.jpg",
        "beforeLabel": "用户输入：ChatGPT 一句直出带黑色方格线的拼豆图（1024×1024）",
        "beforeImg": "assets/v2.4.0-realshot-and-ux/03_before_chatgpt_gridded_full.jpg",
        "afterLabel": "更新后原生自动定格入格（精确识别 54×54 · 去黑格线 · 2916颗 32色）",
        "afterImg": "assets/v2.4.0-realshot-and-ux/03_after_chatgpt_gridded_native_baked.jpg",
        "altAfterLabel": "54×54 原格高清施工图纸（F15 正红 / H16 深黑 / E14 浅肤）",
        "altAfterImg": "assets/v2.4.0-realshot-and-ux/03_after_chatgpt_gridded_native_sheet.png",
        "note": "验证了“让 AI 直接按拼豆图纸格子出图 → 进工坊去线入格”的高保真链路：`detect_pixel_art_grid` 无需手动数格即准确识别出 54×54 网格（step 18.96px），完整剥除细黑网格线并保住眼中白色高光与红唇。"
      },
      {
        "code": "04",
        "title": "#04 · 用户实测 Gemini Pro 版（五官好但肤白绿漂）：真人实拍模式 vs 动漫卡通模式效果对照",
        "tag": "Pro 版双模式对照",
        "refImg": "assets/v2.4.0-realshot-and-ux/04_ref_gemini_pro.jpg",
        "beforeLabel": "更新前（直接按像素转换 · 拱门爆荧光绿、眼神发散、皮肤惨白）",
        "beforeImg": "assets/v2.4.0-realshot-and-ux/04_before_pro_52_v1_baked.jpg",
        "afterLabel": "更新后 · 真人/宠物实拍 45×60（眉毛双眼立体清晰 · 2700颗 32色）",
        "afterImg": "assets/v2.4.0-realshot-and-ux/04_after_pro_45x60_pf_v2_baked.jpg",
        "altAfterLabel": "更新后 · 动漫/卡通 45×60（色块平铺偏硬对比供用户按喜好切换）",
        "altAfterImg": "assets/v2.4.0-realshot-and-ux/04_after_pro_45x60_cel_v2_baked.jpg",
        "note": "同图在两种「图片类型」下的真实对比：实拍人像走「真人 / 宠物实拍」时眼窝眉弓明显比旧版清晰；同时因为 Pro 原图本身底色偏高饱和青绿与偏白肤，也忠实说明单靠后期转图无法凭空补回源图缺失的暖血色（源图 Prompt 阶段仍需控绿、控白）。"
      },
      {
        "code": "05",
        "title": "#05 · 交互与易用性重构：去掉晦涩算法参数，合并为 3 类图片类型 + 按比例甜品点调格",
        "tag": "UI 重构与端到端验收",
        "refImg": "assets/v2.4.0-realshot-and-ux/05_ref_democat_52_pf_v2.jpg",
        "beforeLabel": "改版前界面（散落“防白毛偏绿/抗锯齿/杂点净化0·1·2”与偏白冷对齐截图）",
        "beforeImg": "assets/v2.4.0-realshot-and-ux/05_before_studio_old_ui.png",
        "afterLabel": "改版后界面（8787 实机验收 · Step3 直选「动漫/卡通」「真人/宠物实拍」「去底做挂件」）",
        "afterImg": "assets/v2.4.0-realshot-and-ux/05_after_studio_new_ui.png",
        "altAfterLabel": "同步回归纸箱小白猫 52×52 真人/宠物实拍版（白毛零绿偏稳态验证）",
        "altAfterImg": "assets/v2.4.0-realshot-and-ux/05_ref_democat_52_pf_v2.jpg",
        "note": "把普通玩家看不懂的技术选项收归后台默认护航；按原图比例增加 -4/-1/滑杆/+1/+4 调格步进条与自动重算，右栏实拍赫本 45×60 实测零报错、2700 颗 32 色可立即出图。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "v2.4.0 全量用户实传样本（赫本 3:4 / ChatGPT 1:1 / 一句直出 / Pro / 纸箱白猫 / 重构 UI）六联对照总览",
        "img": "assets/v2.4.0-realshot-and-ux/v240_overview_showcase.png"
      }
    ],
    "pros": [
      "彻底补齐非正方形人像（3:4 赫本等）的 edge_aware 采样子格路径，45×60 实拍眉眼、珍珠耳饰与正红唇色不再被均值抹糊。",
      "实测验证 ChatGPT 一句直出带方格拼豆图可被 `detect_pixel_art_grid` 零手调精确识别（54×54）并干净去线入格，直接产出可开工施工图纸。",
      "Web 与 Android 全端移除晦涩算法开关，统一按「动漫 / 卡通」「真人 / 宠物实拍」「去底做挂件」打包呈现，大幅降低拼豆玩家上手门槛，同时完善项目 Rule（每次交付跑通对比必入 deliveries HTML 档案）。"
    ],
    "cons": [
      "对于源图本身明显过曝偏冷白或背景泛荧光青绿的 AI 图（如 Pro 版与 ChatGPT 直出拱门高光区），入格引擎会忠实遵循输入像素色相（例如 `B28 浅薄荷`、`E15 淡粉`），需要配合合适色温的源图或切换「真人 / 宠物实拍」后再微调色数。"
    ],
    "date": "2026-12-03 18:46"
  },
  {
    "id": "v2.3.9-famous-4branches",
    "version": "v2.3.9-famous-4branches",
    "build": "29-four-branch",
    "title": "动漫/现实 × 人物/物品 四大分支对比 + 阿尼亚 1:1 忠实重绘修复验证",
    "commit": "Four-branch famous benchmark gallery: anime/real x character/object comparing direct vs pixel-redraw routes",
    "apkInfo": "Web Studio 新模块化核心实测出图：覆盖 9 组知名 IP 与现实摄影样本，按「动漫×人物 / 动漫×物品 / 现实×人物 / 现实×物品」4 分支对比",
    "directions": [
      "【分支 01 · 动漫 × 人物】路飞与阿尼亚原图直接转拼豆虽可辨识，但受原画抗锯齿与背景色影响颗粒感较重；先生成方正 1px 轮廓像素画再对齐后，路飞仅 2655 颗（64×64·19 色）即可精准保留左眼刀疤、大笑齿舌与草帽红带。",
      "【分支 02 · 动漫 × 物品】精灵球直接按贴图出豆外圈会有灰白抗锯齿碎边，火影四代目飞雷神苦无横置直接抠图则丢失刀锋与符文汉字；AI 45° 斜构图重绘再对齐（100×100·仅 1849 颗·15 色），刀刃明暗倒角、黑框与手写封印符文清晰锐利。",
      "【分支 03 · 现实 × 人物】赫本、泰勒·斯威夫特与爱因斯坦真实写真受舞台反光与背景色彩抢占有限色数影响，直转 68×96 需要 6300~6500 颗且眉眼细节糊化；先生成 Q 版/像素肖像再对齐，背景零杂点，赫本红唇珍珠耳坠、泰勒多层次金银项链与爱因斯坦纯净灰度白发全数毕现。",
      "【分支 04 · 现实 × 物品】宝丽来 SX-70 相机直转容易受金属高光噪点影响，3×3 立体魔方白色顶面在直转模式下易与白底混融并出现杂点；经过 AI 像素重建后再对齐，每个贴纸黑边方格完整闭合、镜头青光与红色快门一颗不差。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "分支 01 动漫·人物 #01：蒙奇·D·路飞（海贼王）— 2655 颗还原草帽/刀疤/大笑",
        "tag": "动漫 × 人物",
        "refImg": "assets/v2.3.9-famous-4branches/ref_01_luffy.png",
        "beforeImg": "assets/v2.3.9-famous-4branches/01_luffy_direct_pf_baked.jpg",
        "beforeLabel": "① 原图直转 (64×96 · 6144颗 · 32色)",
        "afterImg": "assets/v2.3.9-famous-4branches/01_luffy_ai_bead_baked.jpg",
        "afterLabel": "② AI 像素再出豆 (64×64 · 2655颗 · 19色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/01_luffy_ai_bead_sheet.png",
        "altAfterLabel": "② 路飞 64×64 高清施工图纸",
        "note": "路线②用豆量不足路线①一半（2655 vs 6144 颗）且去掉杂乱蓝天边缘，左眼下刀疤与白牙红舌极其爽利。"
      },
      {
        "code": "02",
        "title": "分支 01 动漫·人物 #02：阿尼亚·福杰 — 1:1 忠实重绘（旧 Q版缩头漂移 vs 新 72×108 锁定原图）",
        "tag": "动漫 × 人物",
        "refImg": "assets/v2.3.9-famous-4branches/ref_02_anya.png",
        "beforeImg": "assets/v2.3.9-famous-4branches/02_anya_ai_bead_baked.jpg",
        "beforeLabel": "修复前②（擅自Q版缩头、偏浓黑边、换掉奶黄底）",
        "afterImg": "assets/v2.3.9-famous-4branches/02_anya_faithful_v2_baked.jpg",
        "afterLabel": "修复后② 1:1忠实像素→拼豆 (72×108 · 7776颗 · 28色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/02_anya_faithful_v2_sheet.png",
        "altAfterLabel": "② 阿尼亚 1:1 高保真 72×108 施工图纸",
        "note": "接受用户「与原图一致性差距过大」反馈：升级 Web/Android 双端 `faithful_pixel` 1:1 原位锁定规则后，阿尼亚完整保住原画 2:3 近景构图、#FFF6D6 奶油底、浅桃粉发色、柔褐细线轮廓与橄榄绿渐变眸，仅在生成其余 5 组时遇生图模型 HTTP 429 额度限制。"
      },
      {
        "code": "03",
        "title": "分支 02 动漫·物品 #01：经典红白精灵球（宝可梦）— 仅 8 色纯正黑框圆球",
        "tag": "动漫 × 物品",
        "refImg": "assets/v2.3.9-famous-4branches/ref_06_pokeball.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/06_pokeball_direct_cel_baked.jpg",
        "beforeLabel": "① 原图直转 (52×52 · 2127颗 · 16色)",
        "afterImg": "assets/v2.3.9-famous-4branches/06_pokeball_ai_bead_baked.jpg",
        "afterLabel": "② AI 像素再出豆 (100×100 · 7780颗 · 8色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/06_pokeball_ai_bead_sheet.png",
        "altAfterLabel": "② 精灵球施工图纸 (8色极简)",
        "note": "路线②消除原图锯齿边缘残余，仅用 8 种豆色即可呈现红顶高光弧、立体背影与纯黑圆扣外圈。"
      },
      {
        "code": "04",
        "title": "分支 02 动漫·物品 #02：四代目飞雷神三叉苦无（火影）— 45° 斜构图 1849 颗还原符文",
        "tag": "动漫 × 物品",
        "refImg": "assets/v2.3.9-famous-4branches/ref_07_kunai_yondaime.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/07_kunai_direct_tight_baked.jpg",
        "beforeLabel": "① 紧裁后直转 (88×28 · 541颗 · 18色)",
        "afterImg": "assets/v2.3.9-famous-4branches/07_kunai_ai_bead_baked.jpg",
        "afterLabel": "② AI 斜向像素再出豆 (100×100 · 1849颗 · 15色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/07_kunai_ai_bead_sheet.png",
        "altAfterLabel": "② 飞雷神苦无高清图纸",
        "note": "长条形道具直接转图极易丢失刀刃边缘，路线②改用 45° 等距RPG道具构图，仅 1849 颗完整保留刃面分色与握柄封印字符。"
      },
      {
        "code": "05",
        "title": "分支 03 现实·人物 #01：奥黛丽·赫本 — 真人彩照直转 vs 像素肖像化",
        "tag": "现实 × 人物",
        "refImg": "assets/v2.3.9-famous-4branches/ref_03_hepburn.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/03_hepburn_direct_pf_baked.jpg",
        "beforeLabel": "① 照片直转 (68×94 · 6392颗 · 32色)",
        "afterImg": "assets/v2.3.9-famous-4branches/03_hepburn_ai_bead_baked.jpg",
        "afterLabel": "② AI 像素肖像再出豆 (100×100 · 4268颗 · 28色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/03_hepburn_ai_bead_sheet.png",
        "altAfterLabel": "② 赫本 100×100 施工图纸",
        "note": "照片直转保留深绿门拱与灰柱背景；AI 重绘去除杂景并将眉弓、红唇、珍珠耳环及礼服褶皱提炼为 4268 颗干净肖像。"
      },
      {
        "code": "06",
        "title": "分支 03 现实·人物 #02：泰勒·斯威夫特 — 复杂霓虹舞台照去噪成画",
        "tag": "现实 × 人物",
        "refImg": "assets/v2.3.9-famous-4branches/ref_04_taylor.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/04_taylor_direct_pf_baked.jpg",
        "beforeLabel": "① 舞台照直转 (68×96 · 6528颗 · 32色)",
        "afterImg": "assets/v2.3.9-famous-4branches/04_taylor_ai_bead_baked.jpg",
        "afterLabel": "② AI 像素肖像再出豆 (100×100 · 5369颗 · 28色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/04_taylor_ai_bead_sheet.png",
        "altAfterLabel": "② 泰勒·斯威夫特高清施工图纸",
        "note": "原图右上彩棱背景直转时会抢占大量高饱和色名额，使脸部色阶变粗；路线②专注人物主体，完整画出层叠金银项链与眼线眼神光。"
      },
      {
        "code": "07",
        "title": "分支 03 现实·人物 #03：爱因斯坦 — 黑白银盐肖像的 13 色纯净灰度拼豆",
        "tag": "现实 × 人物",
        "refImg": "assets/v2.3.9-famous-4branches/ref_05_einstein.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/05_einstein_direct_pf_baked.jpg",
        "beforeLabel": "① 黑白写真直转 (72×90 · 6480颗 · 24色)",
        "afterImg": "assets/v2.3.9-famous-4branches/05_einstein_ai_bead_baked.jpg",
        "afterLabel": "② AI 黑白像素画再出豆 (100×100 · 6662颗 · 13色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/05_einstein_ai_bead_sheet.png",
        "altAfterLabel": "② 爱因斯坦 13 色灰度施工图纸",
        "note": "真实黑白照直转可能因胶片颗粒落出微量色偏豆；路线②全白卷发、浓密胡须与粗花呢衣领仅用 13 种高纯度黑白灰豆即立体呈现。"
      },
      {
        "code": "08",
        "title": "分支 04 现实·物品 #01：宝丽来 SX-70 复古折叠相机 — 机械质感与玻璃反光",
        "tag": "现实 × 物品",
        "refImg": "assets/v2.3.9-famous-4branches/ref_08_polaroid.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/08_polaroid_direct_pf_baked.jpg",
        "beforeLabel": "① 实拍直转 (72×68 · 4896颗 · 28色)",
        "afterImg": "assets/v2.3.9-famous-4branches/08_polaroid_ai_bead_baked.jpg",
        "afterLabel": "② AI 像素重绘再出豆 (135×135 · 8972颗 · 24色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/08_polaroid_ai_bead_sheet.png",
        "altAfterLabel": "② 宝丽来相机高清图纸",
        "note": "直转仅能表达大致块面且背景占据一半篇幅；AI 像素重绘清晰分离棕红蒙皮、银灰金属倒角、黑色风箱与镜头青蓝反光点。"
      },
      {
        "code": "09",
        "title": "分支 04 现实·物品 #02：3×3 立体魔方 — 解决白色顶面与白底黏连溃散",
        "tag": "现实 × 物品",
        "refImg": "assets/v2.3.9-famous-4branches/ref_10_rubiks.jpg",
        "beforeImg": "assets/v2.3.9-famous-4branches/10_rubiks_direct_pf_baked.jpg",
        "beforeLabel": "① 实拍直转 (64×64 · 4096颗 · 24色)",
        "afterImg": "assets/v2.3.9-famous-4branches/10_rubiks_ai_bead_baked.jpg",
        "afterLabel": "② AI 等距像素再出豆 (150×150 · 11191颗 · 16色)",
        "altAfterImg": "assets/v2.3.9-famous-4branches/10_rubiks_ai_bead_sheet.png",
        "altAfterLabel": "② 3×3 魔方施工图纸",
        "note": "最典型的对比样本：白底实拍魔方直转时顶面 9 块白贴纸轮廓直接融化到白底中；路线②以严格黑线锁住白色顶格与三面 27 个饱满纯色方块。"
      }
    ],
    "showcase": [
      {
        "code": "S05",
        "title": "阿尼亚一致性根治四联对照（原图 vs ①直出 vs 旧②Q版漂移 vs 新② 1:1 忠实锁定）",
        "img": "assets/v2.3.9-famous-4branches/anya_consistency_fix.png"
      },
      {
        "code": "S01",
        "title": "分支 01 · 动漫 × 人物对比总览（路飞 / 阿尼亚）",
        "img": "assets/v2.3.9-famous-4branches/branch_01_anime_people.png"
      },
      {
        "code": "S02",
        "title": "分支 02 · 动漫 × 物品对比总览（精灵球 / 飞雷神苦无）",
        "img": "assets/v2.3.9-famous-4branches/branch_02_anime_items.png"
      },
      {
        "code": "S03",
        "title": "分支 03 · 现实 × 人物对比总览（赫本 / 泰勒·斯威夫特 / 爱因斯坦）",
        "img": "assets/v2.3.9-famous-4branches/branch_03_real_people.png"
      },
      {
        "code": "S04",
        "title": "分支 04 · 现实 × 物品对比总览（宝丽来 SX-70 / 立体魔方）",
        "img": "assets/v2.3.9-famous-4branches/branch_04_real_items.png"
      }
    ],
    "pros": [
      "完整建立「动漫/现实 × 人物/物品」四大象限实战测试集，双路线全数经豆绘工坊新引擎实际出图渲染验证。",
      "路线①适合追求「照片马赛克还原度」或完整保留背景氛围的大画幅挂画；路线②适合追求「低颗数、免去背景杂色、手工好拼且五官/边框绝对锐利」的精品挂件与摆件。"
    ],
    "cons": [
      "泰勒·斯威夫特右肩微卷发环与爱因斯坦左侧发丝闭合环内极小纯白间隙会被外背景泛洪一并镂空，极细封闭白孔建议在画布手动补回几颗 H1。",
      "长宽比极扁的物品（如横置苦无）若原图带大片白边直接转 Cel 模式会压扁主图，推荐先裁剪或采用 45° 斜构图 AI 像素化。"
    ]
  },
  {
    "id": "v2.3.8-multi-case",
    "version": "v2.3.8-multi-case",
    "build": "28-multi-case",
    "title": "多图跨品类实战压力测试 + 修复两项核心去背/网格瑕疵（梗图文字/动漫少女/抹茶蛋糕/柯基/漂移棋盘格）",
    "commit": "DP cut-aware grid scoring + smooth vignette backdrop flood-fill + multi-category E2E verification",
    "apkInfo": "Web Studio + Android Kotlin 同步落盘：新增 DP 非均匀偏移打分 `score_dp_cuts_axis` 与渐变背景剔除；通过 pytest、Android 单测/lint 与多品类 14 组实机成图",
    "directions": [
      "使用最新精修 Prompt 新生成 4 大非睡姿三花猫品类图像（`干嘛......` 汉字表情包、日系大眼动漫头像、草莓抹茶蛋糕、蜂蜜暖橘柯基），并联合存量 10 组难度与对照图（总计 14 组端到端任务）全部投入实跑中的 Web Studio 接口验证。",
      "目检存量高压测试图时揪出并立即修复了 **2 个真实隐藏边界漏洞**：① `ref_torture_1024`（存在 X 轴局部漂移）此前因硬尺格网打分落成 `65×64`，加入 DP 割线自适应评估 (`dp_sx_cache`) 后稳稳锁定精确 **`64×64`**（仅 9 色 1301 颗）；② `cn05` 渐变压暗橄榄背景此前右半残余 `6413` 颗，新增低饱和渐变边缘连通跟踪后 360° 干净去除全部底色（降至 `4929` 颗），且零误伤前景毛发。",
      "4 大新品类成图全数达标：`干嘛......` 白色汉字笔画分明零泥点串色（`H2+M15+H7`）、动漫少女下颌圆润无 90° 切角且 1px 海军领白边清晰、抹茶蛋糕 `B8` 红绿对比浓郁与雪白奶油 `H2` 无泛黄、柯基 `A6` 暖橘配纯白胸毛 `H1`。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 跨品类测试 01：三花猫「干嘛......」白字梗图（汉字叠加 + 不对称黑橘斑块 + 双眼高光）",
        "tag": "梗图白字还原",
        "refImg": "assets/v2.3.8-multi-case/ref_caseA_calico_meme.png",
        "beforeLabel": "AI 精修像素原图（干嘛...... 笔画清晰 + H7 纯黑）",
        "beforeImg": "assets/v2.3.8-multi-case/ai_caseA_calico_meme.jpg",
        "afterLabel": "Web Studio 100×100 热熨成品（21 色 · H7 4182 / M15 1898 / H2 847）",
        "afterImg": "assets/v2.3.8-multi-case/baked_caseA_100x100.jpg",
        "altAfterLabel": "72×72 压缩版热熨图 & 100×100 施工图纸 PNG",
        "altAfterImg": "assets/v2.3.8-multi-case/sheet_caseA_100x100.png",
        "note": "顶部白色像素汉字「干嘛......」无黑边糊字或断笔；猫脸黑耳落正 `H7` 纯黑，鼻头 `F14` 粉嫩，双眼橄榄绿虹膜与左上 `1` 格雪白高光严格对称。"
      },
      {
        "code": "02",
        "title": "#02 · 跨品类测试 02：日系大眼二次元少女头像（圆润下颌 + 1px 海军领白边 + 星形发夹）",
        "tag": "动漫二次元人物",
        "refImg": "assets/v2.3.8-multi-case/ai_caseC_anime_girl.jpg",
        "beforeLabel": "72×72 原生拼豆热熨成品（3093 颗 · 26 色 · G8/C12/H7）",
        "beforeImg": "assets/v2.3.8-multi-case/baked_caseC_72x72.jpg",
        "afterLabel": "52×52 单板挂件缩小版（1653 颗 · 保留双眼高光与发夹轮廓）",
        "afterImg": "assets/v2.3.8-multi-case/baked_caseC_52x52.jpg",
        "altAfterLabel": "72×72 高清施工图纸 PNG",
        "altAfterImg": "assets/v2.3.8-multi-case/sheet_caseC_72x72.png",
        "note": "脸颊与下颌严格走柔和斜阶圆弧（绝无 90° 方脸切角）；桃橙暖肤色零泛绿，蓝色星形发夹 `C6` 与领口 `1px` 白色滚边 `H1` 全部精准保真。"
      },
      {
        "code": "03",
        "title": "#03 · 跨品类测试 03/04：非动物甜品「草莓抹茶蛋糕」与宠物「蜂蜜柯基挂件」（白底去背实战）",
        "tag": "甜品 & 萌宠挂件",
        "refImg": "assets/v2.3.8-multi-case/ai_caseD1_matcha_cake.jpg",
        "beforeLabel": "草莓抹茶千层 100×100 去背热熨（B8 1112 / A26 924 / H2 雪白奶油）",
        "beforeImg": "assets/v2.3.8-multi-case/baked_caseD1_100x100.jpg",
        "afterLabel": "蜂蜜暖橘柯基 100×100 去背热熨（A6 994 / H1 雪白 / B28 薄荷铃）",
        "afterImg": "assets/v2.3.8-multi-case/baked_caseD2_100x100.jpg",
        "altAfterLabel": "柯基 52×52 缩小挂件 & 抹茶蛋糕高清图纸 PNG",
        "altAfterImg": "assets/v2.3.8-multi-case/sheet_caseD1_100x100.png",
        "note": "验证甜品与宠物多色高饱和场景：鲜红草莓与亮绿叶片零偏灰、纯白奶油与柯基白胸零黄染/零绿偏、纯白外背景 100% 干净切除。"
      },
      {
        "code": "04",
        "title": "#04 · 本次巡检定位并修复两项算法瑕疵：假棋盘漂移网格 65→64 & 渐变橄榄底残影全净",
        "tag": "缺陷复现与根治",
        "refImg": "assets/v2.3.8-multi-case/after_torture_64x64.jpg",
        "beforeLabel": "修复前 cn05 渐变压暗橄榄底（右半边 1484 颗残底未去除 · 6413 颗）",
        "beforeImg": "assets/v2.3.8-multi-case/before_cn05_half_bg.jpg",
        "afterLabel": "修复后 cn05 全景去底（4929 颗 · 右侧渐变灰底完整清零）",
        "afterImg": "assets/v2.3.8-multi-case/after_cn05_clean.jpg",
        "altAfterLabel": "同步修复 torture_1024 漂移格网精确归位 64×64（9 色 · 1301 颗）",
        "altAfterImg": "assets/v2.3.8-multi-case/after_torture_64x64.jpg",
        "note": "左图可清晰看见修复前渐变背景因四角明度差超单一固定容差导致右半留底；修复后通过平滑低饱和梯度连通洪泛与 DP 割线打分同时消除了两项问题。"
      },
      {
        "code": "05",
        "title": "#05 · 存量复杂多画风回归过检：sdxl05 柔影三花 / 橘猫特写 / 纸箱小白猫 / v237 睡姿三花",
        "tag": "全套存量回归",
        "refImg": "assets/v2.3.8-multi-case/baked_cn_orange_96x96.jpg",
        "beforeLabel": "sdxl05 棕灰柔影三花 64×64 去背成图（保留胡须与绿眼高光）",
        "beforeImg": "assets/v2.3.8-multi-case/baked_sdxl05_64x64.jpg",
        "afterLabel": "v237 原景条纹床单睡姿三花 192×107（零回归波动）",
        "afterImg": "assets/v2.3.8-multi-case/baked_v237_scene_192x107.jpg",
        "altAfterLabel": "纸箱小白猫 52×52 标准板热熨成图",
        "altAfterImg": "assets/v2.3.8-multi-case/baked_sdxl_box_52x52.jpg",
        "note": "所有历史对照样本在新版算法下均无一例退化，跨分辨率、跨风格稳态运行。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「多图跨品类实测总览 · AI像素重绘 × 豆绘工坊全链路验收」六联对比总览图",
        "img": "assets/v2.3.8-multi-case/v238_multi_case_showcase.png"
      }
    ],
    "pros": [
      "14 组涵盖汉字梗图、二次元人形、甜品食物、萌宠挂件、假棋盘格、渐变影棚底与复杂条纹床单的样本全数通过实机 Web Studio 全链路生成。",
      "发现并从算法层彻底修复了 X 漂移 65×64 误差与渐变 studio 底去背残余，Web Python 与 Android Kotlin 核心保持 1:1 逻辑同构并新增双端单测锁死。"
    ],
    "cons": [
      "云端 `gemini-3.1-flash-image` 偶发高峰期 `HTTP 503` 限流时，原图阶段 `Case B（蓝床单纯白猫）` AI 重绘未能出图（诚实记录并继续验证 `Case A/C/D1/D2` 及全量存量样本）。"
    ],
    "date": "2026-12-03 01:09"
  },
  {
    "id": "v2.3.7-lit-192",
    "version": "v2.3.7-lit-192",
    "build": "27-lit-tone",
    "title": "按反馈轻提亮一丢丢：保留「192×107 质感原景风格」，将暗砖棕/重阴影调回通透暖金棕与浅灰床单",
    "commit": "midtone gamma 0.85 calibration + v4 192x107/179x120",
    "apkInfo": "保持 Web + Android 同构核心零回退；deliveries v2.3.7 对比入库并重跑全套 pytest/repo 校验",
    "directions": [
      "针对你在 `v2.3.5 #03` 上指出的「这个风格好 不过颜色太深了一丢丢」：锁定纯黑毛发暗区不动（继续稳稳落回 `H7 纯黑`），仅对中调至暗部灰/棕色做柔和 γ=0.85~0.88 轻提亮。",
      "原景 `192×107` 实拼配比变化：原本偏暗的 `F10 红棕 (620)` 全部退出主力区，变为 **`G10 橙棕 (1677)` + `G8 深棕 (876)` + `G7 棕色 (818)` + `G13 中棕 (654)`**，条纹床单也由偏深黑的 `H5/M15` 提亮回自然清透的 **`H4 深灰 (3815)` + `H3 中灰 (1039)`**；主黑 (`H7 5240`) 与雪白 (`H2 2962`) 毫发无损。",
      "白底抠底版 (`179×120` 与 `96×64`) 同步完成同样轻提亮校准：卷尾暗斑纹不再像之前黑成一片，而是通透分明的 **`G8 深棕` 虎斑条纹配 `G10 橙棕` 绒毛**。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 正中对比你指出的 #03 原景版：修复前（颜色太深一丢丢） vs 修复后 v2.3.7（轻提亮一格 · 通透自然）",
        "tag": "你点名喜欢的原景风格 · 轻提亮",
        "refImg": "assets/v2.3.7-lit-192/ref_sleeping_calico.jpg",
        "beforeLabel": "修改前 v2.3.5 #03（192×107 · F10偏暗砖红 + 床单偏黑）",
        "beforeImg": "assets/v2.3.7-lit-192/before_v235_scene_dark.jpg",
        "afterLabel": "修改后 v2.3.7（192×107 轻提亮 · H7纯黑/H4浅灰床单/G10+G8+G7暖棕）",
        "afterImg": "assets/v2.3.7-lit-192/baked_scene_lit_192x107.jpg",
        "altAfterLabel": "同色调 96×54 四板兼容热熨图",
        "altAfterImg": "assets/v2.3.7-lit-192/baked_scene_lit_96x54.jpg",
        "note": "一眼看对比：床单变得清亮不发闷，猫背与尾巴从暗红黑变成跟实拍猫一致的通透暖金橘配深棕条纹，头部黑斑依然深邃纯正。"
      },
      {
        "code": "02",
        "title": "#02 · 可直接打印的原景施工图（192×107 原生格网 & 96×54 四板版）",
        "tag": "原景施工图纸 PNG",
        "refImg": "assets/v2.3.7-lit-192/after_ai_scene_v4.jpg",
        "beforeLabel": "96×54 四板兼容施工图纸（5184 颗 · 25 色 · 25.0×14.0 cm）",
        "beforeImg": "assets/v2.3.7-lit-192/sheet_scene_lit_96x54.png",
        "afterLabel": "192×107 原生超精细施工图纸（20544 颗 · 28 色）",
        "afterImg": "assets/v2.3.7-lit-192/sheet_scene_lit_192x107.png",
        "note": "两个规格均已彻底告别 F10/F11 偏暗砖红，全猫毛发阴影均由 G10 / G13 / G7 / G8 同色系天然阶梯衔接。"
      },
      {
        "code": "03",
        "title": "#03 · 同步轻提亮白底挂件版（179×120 & 96×64）",
        "tag": "白底去背版轻提亮",
        "refImg": "assets/v2.3.7-lit-192/ref_sleeping_calico.jpg",
        "beforeLabel": "179×120 原生白底热熨成品（G10 2417 + G8 843 + G7 741 + H7 6566 + H2 2870）",
        "beforeImg": "assets/v2.3.7-lit-192/baked_white_lit_179x120.jpg",
        "afterLabel": "96×64 四板拼板白底热熨成品（21 色 · 4189 颗 · 25.0×16.6 cm）",
        "afterImg": "assets/v2.3.7-lit-192/baked_white_lit_96x64.jpg",
        "altAfterLabel": "96×64 白底施工图纸",
        "altAfterImg": "assets/v2.3.7-lit-192/sheet_white_lit_96x64.png",
        "note": "如果制作纯猫抠底摆件，这一版的尾巴虎斑（G8+G10）与白毛明度比前面更亮堂通透。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「轻提亮一丢丢 · 保留原景风格」v2.3.7 修改前后六格总览",
        "img": "assets/v2.3.7-lit-192/v237_lit_showcase.png"
      }
    ],
    "pros": [
      "完整保留你认可的 192×107 真实像素毛发与床单风格，同时精准提亮中暗部一阶，彻底去掉闷暗砖红感和床单偏黑感。",
      "尾巴虎斑条纹转为暖深棕 G8 + 金橘 G10，层次一目了然，不会在热熨成品图里糊成一团黑。"
    ],
    "cons": [
      "本次轻量提亮（γ=0.85）作为校准后成图输出到档案；Web Studio 对用户日常上传图默认仍保持像素级忠实直读，避免意外改动他人自带高亮像素画的原色。"
    ],
    "date": "2026-12-03 00:10"
  },
  {
    "id": "v2.3.6-exact-color",
    "version": "v2.3.6-exact-color",
    "build": "26-exact-color",
    "title": "校色精准收口：纠正「棕变暗砖红」色偏，精准还原实拍三花猫「暖金橘棕 + 纯黑 + 雪白 + 虎斑纹尾」",
    "commit": "exact golden-ginger calibration (remove auburn bias)",
    "apkInfo": "Web Studio + Android Prompt 去除 auburn/brick-red 诱导；全套测试与 live UI 通过",
    "directions": [
      "定位到 v2.3.5 虽然修好了纯黑（H7）与纯白（H1/H2），但因 Prompt 中引入了 `reddish-chestnut / auburn` 描述，导致原本三花猫温暖的金橘/焦糖毛色落成了过暗偏红的砖棕 `F10 / F11`。",
      "通过对实拍原照做物理白平衡校准（计算中性灰床单与白胸毛色温增益后对比 MARD 色卡），精确锚定真实三花猫的「暖金橘棕 G10 (#DA8C42) / F18 (#D07F4A) / G7 (#985C3A) + H7 纯黑 + H2 极浅灰(#FBFBFB) + 虎斑深棕尾」，同步去除 `ai_redraw.py` 与 `AiPromptBuilder.kt` 中的砖红偏色词汇。",
      "重绘产出白底（原生 `179×120`、精细 `96×64`、单板 `52×35`）与原景（`96×54`）多规格图纸与热熨预览，对比原照达到高度一致。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 修复砖红偏深：v2.3.5（F10/F11 暗砖红） vs v2.3.6（G10/F18/G7 暖金橘棕 + H7 纯黑 + H2 雪白）",
        "tag": "校色 1:1 收口",
        "refImg": "assets/v2.3.6-exact-color/ref_sleeping_calico.jpg",
        "beforeLabel": "修复前 v2.3.5（黑/白已正，但棕色过暗偏砖红 F10/F11）",
        "beforeImg": "assets/v2.3.6-exact-color/before_v235_brick_red.jpg",
        "afterLabel": "修复后 v2.3.6 热熨图（96×64 · H7纯黑/H2雪白/G10橙棕/F18/G7）",
        "afterImg": "assets/v2.3.6-exact-color/baked_white_96x64.jpg",
        "altAfterLabel": "1:1 原生像素热熨图（179×120 · 全虎斑尾纹与耳廓细节）",
        "altAfterImg": "assets/v2.3.6-exact-color/baked_white_179x120.jpg",
        "note": "并排对照左上实拍原照：三花橘背、左臀焦糖斑、橘颊高光、右下浅橘内耳与深棕黑虎斑条纹尾全部回到真实自然亮度与暖度。"
      },
      {
        "code": "02",
        "title": "#02 · 可直接打印开拼：96×64 精细图纸 vs 52×35 单板兼容图纸",
        "tag": "96×64 & 单板 52×35",
        "refImg": "assets/v2.3.6-exact-color/after_ai_exact_white_v4.jpg",
        "beforeLabel": "96×64 精细施工图纸（4189 颗 · 21 色 · 25.0×16.6 cm）",
        "beforeImg": "assets/v2.3.6-exact-color/sheet_white_96x64.png",
        "afterLabel": "52×35 单板兼容热熨成品（1261 颗 · 16 色 · 1×1 标准板）",
        "afterImg": "assets/v2.3.6-exact-color/baked_white_52x35.jpg",
        "altAfterLabel": "52×35 施工图纸",
        "altAfterImg": "assets/v2.3.6-exact-color/sheet_white_52x35.png",
        "note": "即便缩放到单板 52×35，纯黑 H7 (622)、雪白 H2 (253)、金橘 G10 (151) 与尾巴深棕条纹仍然层次分明。"
      },
      {
        "code": "03",
        "title": "#03 · 原景保留床单纹理对照（96×54 四板版）",
        "tag": "原景全还原",
        "refImg": "assets/v2.3.6-exact-color/ref_sleeping_calico.jpg",
        "beforeLabel": "原景真色 AI 像素画（原生 192×107）",
        "beforeImg": "assets/v2.3.6-exact-color/after_ai_exact_scene_v4.jpg",
        "afterLabel": "豆绘工坊 96×54 原景热熨成品（G10 314 + G7 207 + H7 1346 + H2 774）",
        "afterImg": "assets/v2.3.6-exact-color/baked_scene_96x54.jpg",
        "note": "背景条纹灰床单还原中性灰调，主体猫咪温暖金橘毛与黑/白区高度吻合原片。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「精确校色 1:1 还原」v2.3.6 修复砖红偏深前后全对比",
        "img": "assets/v2.3.6-exact-color/v236_exact_color_showcase.png"
      }
    ],
    "pros": [
      "彻底平衡了之前两版的正反色偏：既不泛黄泛灰（v2.3.4），也不偏暗偏砖红（v2.3.5），实现真黑、洁白与暖金橘虎斑的真实还原。",
      "双端测试、240px 高密原格直入导出与两地服务器视觉对照全部一次性通过。"
    ],
    "cons": [
      "实拍白毛含极轻微室内阴影折叠，因此主白落在 MARD H2（#FBFBFB，与 H1 #FFFFFF 肉眼几乎纯白一致）；若备豆习惯统一只买 H1，可在右侧「用豆清单」一键把 H2 换色为 H1。"
    ],
    "date": "2026-12-02 23:45"
  },
  {
    "id": "v2.3.5-truecolor-1to1",
    "version": "v2.3.5-truecolor-1to1",
    "build": "25-truecolor",
    "title": "「颜色 1:1 还原 · 纹路细节 1:1 还原」：修复黑变灰/棕变黄/白变米偏色与高密像素原格截断",
    "commit": "palette ink guard + 1:1 color prompt + 240px native align",
    "apkInfo": "Web Studio + Android OklabQuantizer / AiPromptBuilder / PixelArtGridAligner 同构升级并全绿验证",
    "directions": [
      "1:1 真色防偏色量化保护（pixel_align.py / pixel_cel.py / OklabQuantizer.kt）：发现数字图像中的纯黑毛发/描边（#181818~#242424，okL <= 0.225）因 CIEDE2000 数值距离更靠近灰黑 H6 [44,44,44] 而整体灰化，同时轻微暖白毛发落入米黄 A1。现加入 Deep-Black Ink Guard（okL <= 0.225 & okC <= 0.042 时重罚灰阶 H6/H5，忠实锁回 H7 纯黑 / H16 深黑）与收紧的微暖纯白去黄偏置，让黑归纯黑、白归纯白。",
      "精修 Prompt 1:1 色彩深度与毛发纹理锁定（ai_redraw.py / AiPromptBuilder.kt）：彻底禁用粉彩/复古暖黄滤镜词汇，新增 `1:1 True Color Value & Fine Texture Lock`，强制保持纯黑 `#060606-#121212`、纯雪白 `#F8F8F8-#FFFFFF`、深栗赤棕 `#5A2B10/#8C4418/#B8642A`，以及猫背边界错落毛发、螺旋卷尾深焦糖与栗棕虎斑纹路。",
      "高密像素原格检测上限从 160 提升至 240（pixel_align.py / PixelArtGridAligner.kt / server.py / app.js / index.html）：此前模型生成的精细 179×120（白底）与 192×107（原景）像素图被 160 截断成 160×120 拉扁或 64×36 三倍混叠丢纹路；放开至 240 后可直接 1:1 还原 `179×120`、`192×107` 全纹路，并在 Stage-2 向下重采样至 `96×64` / `52×35` 时完整保住尾巴条纹与圆脸弧线。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 色彩彻底纠偏：修复前 v2.3.4（H6 灰+A1 米+G10 亮黄） vs 修复后 v2.3.5（H7 纯黑+H1 纯白+F10/F11/G8 深栗棕）",
        "tag": "1:1 色彩与纹路修复",
        "refImg": "assets/v2.3.5-truecolor-1to1/ref_sleeping_calico.jpg",
        "beforeLabel": "修复前 v2.3.4（黑变H6灰、白变A1米、棕变亮橙、尾条纹丢失）",
        "beforeImg": "assets/v2.3.5-truecolor-1to1/before_v234_color_drift.jpg",
        "afterLabel": "修复后 v2.3.5 热熨预览（96×64 · 14色 · H7纯黑/H1纯白/F10深红棕）",
        "afterImg": "assets/v2.3.5-truecolor-1to1/baked_white_96x64.jpg",
        "altAfterLabel": "1:1 原生高密像素热熨预览（179×120 · 23色 · 全毛发微纹路）",
        "altAfterImg": "assets/v2.3.5-truecolor-1to1/baked_white_179x120.jpg",
        "note": "实拼 MARD 用豆从「H6 1419 + A1 844 + G10 753（0 颗 H1）」彻底纠正为「H7 纯黑 2051 + H1 纯白 802 + F10 红棕 715 + F11 深棕红 189 + G8 深棕 123」，同时 1:1 重现深棕斑纹尾与柔和圆脸。"
      },
      {
        "code": "02",
        "title": "#02 · 精细施工图纸 vs 单板兼容图纸（1:1 颜色与纹路向下保真重采样）",
        "tag": "高密原格 & 单板兼容",
        "refImg": "assets/v2.3.5-truecolor-1to1/after_ai_truecolor_white.jpg",
        "beforeLabel": "96×64 精细施工图纸（4239 颗 · 14 色 · 2×2 板 25.0×16.6 cm）",
        "beforeImg": "assets/v2.3.5-truecolor-1to1/sheet_white_96x64.png",
        "afterLabel": "52×35 单板兼容图纸（1271 颗 · 13 色 · 1×1 标准板）",
        "afterImg": "assets/v2.3.5-truecolor-1to1/sheet_white_52x35.png",
        "note": "因为先在原生 179×120 高清平面净化锁色再重采样，缩至单块 52×52 拼板（52×35）时依然保持纯黑 H7、纯白 H1、深栗棕尾条纹与圆润闭眼。"
      },
      {
        "code": "03",
        "title": "#03 · 连带原照灰纹床单 1:1 复现版（192×107 原生格网实证 240 上限突破）",
        "tag": "原景全还原 192×107",
        "refImg": "assets/v2.3.5-truecolor-1to1/ref_sleeping_calico.jpg",
        "beforeLabel": "1:1 原景真色像素图（检测 192×107 · 7.17px 严格方格）",
        "beforeImg": "assets/v2.3.5-truecolor-1to1/after_ai_truecolor_scene.jpg",
        "afterLabel": "豆绘工坊 192×107 原生热熨预览（H7 5334 + H2 雪白 2619 + F10 2029）",
        "afterImg": "assets/v2.3.5-truecolor-1to1/baked_scene_192x107.jpg",
        "altAfterLabel": "96×54 四板版热熨预览",
        "altAfterImg": "assets/v2.3.5-truecolor-1to1/baked_scene_96x54.jpg",
        "note": "解除 160 格网截断上限后，连灰白条纹床单纹理、毛发飞丝交界及深棕阴影都能以 1:1 比例完整入格。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「颜色 1:1 还原 · 纹路细节 1:1 还原」v2.3.5 修复前后总览对比",
        "img": "assets/v2.3.5-truecolor-1to1/v235_truecolor_showcase.png"
      }
    ],
    "pros": [
      "彻底解决此前白变米黄(A1)、黑变灰黑(H6)、棕变浅橙黄(G10)三大偏色，实拼色号贴合实拍真猫的纯黑、纯白与深栗赤棕虎斑。",
      "将像素原格检测上限提升至 240 并打通 Web 导出校验，真实保留了 `179×120` 与 `192×107` AI 像素画中的细密毛发条纹。"
    ],
    "cons": [
      "若直接以 `179×120`（约 `46.5×31.2 cm`）或 `192×107` 满格拼制需要较大面积拼板；日常手工做摆件建议在导出前填目标宽高 `96×64`（2×2 拼板）或 `52×35`（单板）。"
    ],
    "date": "2026-12-02 23:32"
  },
  {
    "id": "v2.3.4-round-fix",
    "version": "v2.3.4-round-fix",
    "build": "24-round-fix",
    "title": "根治「圆脸变90°尖脸」：精修弧线 Prompt（去掉 90° 硬角引导）+ DP 平滑追踪齐帧 & 孤立碎屑清理",
    "commit": "ai_redraw + AiPromptBuilder + pixel_align DP cuts",
    "apkInfo": "Web Studio + Android PixelArtGridAligner & AiPromptBuilder 同构修复；Gradle 单测与 Lint + Repo 门禁全绿",
    "directions": [
      "Prompt 根因修复（ai_redraw.py / AiPromptBuilder.kt）：移除会导致图像模型将圆脸画出垂直直角墙的 `sharp 90-degree edges` / `geometric` 诱导词，新增 Organic Curve Rule（强制 3-2-1-1-2-3 多级像素圆弧过渡、禁止直角切面/尖楔角，并在 SDXL 负向词加入 boxy square jaw / harsh 90-degree sharp chin）。",
      "像素对齐算法根因修复（pixel_align.py / PixelArtGridAligner.kt）：旧版仅按僵化等距格子评测平台纯度，导致 4% 逐行累积漂移下把真实 60×40（1:1 正方像素）误判为 60×37，并切出 28-29px 双倍跳行吃掉下颌与圆脸线条。现升级为 1D 单调平滑 DP 追踪切分（限制单格步长 [0.72p..1.28p]）+ DP 切分后重算平台纯度并提高纵横比权重，精准还原 1:1 原生方格。",
      "去底描边碎屑防挂爪优化：在 _strip_ai_backdrop_and_halo / stripAiBackdropAndHalo 后新增 8 邻域 <=2 格孤立浮游碎屑清理，避免 `抠图挂件` 描边把耳下残留孤点框成尖爪；重绘后的圆润三花猫在 `96×54` 原格与 `52×29` 单板均保持圆头圆颊、闭眼弧度与卷尾。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 问题对比核心：旧版 60×37 错行尖角脸 vs 精修弧线 Prompt + DP 齐帧圆润 96×54 成品",
        "tag": "圆脸一致性修复",
        "refImg": "assets/v2.3.4-round-fix/ref_sleeping_calico.jpg",
        "beforeLabel": "修复前（旧 Prompt + 60×37 错行拉伸 · 90° 尖角脸）",
        "beforeImg": "assets/v2.3.4-round-fix/before_bead_crop.png",
        "afterLabel": "修复后（圆润弧线 Prompt + DP 1:1 扣底 96×54 · 14色/3686颗）",
        "afterImg": "assets/v2.3.4-round-fix/sheet_round_96x54_clean.png",
        "altAfterLabel": "同源重采样单板版 · 52×29 (10色/1121颗)",
        "altAfterImg": "assets/v2.3.4-round-fix/sheet_round_52x29.png",
        "note": "对比实拍三花猫原照：右后脑勺弧线、橘色脸颊弧度、闭眼弧线及小巧收拢的右下耳廓全面恢复圆润饱满，无直角切面与孤立杂点。"
      },
      {
        "code": "02",
        "title": "#02 · AI 原像素画源头对比：旧 `sticker_v3` 方壁尖颊 vs 新 `round_charm_v2` 圆弧像素画",
        "tag": "Prompt 精修验证",
        "refImg": "assets/v2.3.4-round-fix/ref_sleeping_calico.jpg",
        "beforeLabel": "旧版 Prompt 产出 `sticker_v3`（右脑平直墙 + 橘颊生硬折角）",
        "beforeImg": "assets/v2.3.4-round-fix/before_ai_sticker_v3.jpg",
        "afterLabel": "新版精修弧线 Prompt 产出 `round_charm_v2`（96×54 标准 1:1 方格）",
        "afterImg": "assets/v2.3.4-round-fix/after_ai_round_charm_v2.jpg",
        "altAfterLabel": "软色边界风格备选 `round_soft_v2`（96×54）",
        "altAfterImg": "assets/v2.3.4-round-fix/after_ai_round_soft_v2.jpg",
        "note": "剔除 `90-degree` 诱导并在 ~96×54 网格分辨率下按 `3-2-1-1-2-3` 像素阶梯描绘弧度，使 AI 源头像素画彻底告别方脸尖颊。"
      },
      {
        "code": "03",
        "title": "#03 · 挂件加描边与 2.6mm 热熨平融仿真预览",
        "tag": "挂件描边与热熨",
        "refImg": "assets/v2.3.4-round-fix/after_ai_round_charm_v2.jpg",
        "beforeLabel": "抠图挂件外加 H5 描边版 · 96×54 (14色/3912颗，0 浮游碎屑)",
        "beforeImg": "assets/v2.3.4-round-fix/sheet_round_96x54_cutout.png",
        "afterLabel": "2.6mm 热熨成品效果图 (25.0×14.0 cm)",
        "afterImg": "assets/v2.3.4-round-fix/baked_round_96x54.jpg",
        "altAfterLabel": "软色边界热熨效果图",
        "altAfterImg": "assets/v2.3.4-round-fix/baked_soft_96x54.jpg",
        "note": "孤立碎屑自动清理后再施以外框描边，耳底与下颌顺滑饱满；热熨成品还原度与观感自然。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「圆脸变90°尖脸」问题溯源 → Prompt 与算法联合修复前后全对比",
        "img": "assets/v2.3.4-round-fix/v234_round_fix_showcase.png"
      }
    ],
    "pros": [
      "双端同步解决「源头 AI 画方」与「中游切格拉扁」两大根本原因，原照圆润睡态、三花斑块、闭眼微表情及耳尾细节均已完整保真。",
      "DP 平滑追踪切分在 60×40 渐变漂移合成图测试与实拍重绘图中均实现 100% 纵横比对齐与零跳行合并。"
    ],
    "cons": [
      "白色胸毛若本身呈暖奶白 (#FAF5E3)，MARD 量化后会自然落入 A1 浅米黄而非冷白 H1；如需纯白高光效果可在用豆清单点击 A1 旁「换色」一键替换为 H1。"
    ],
    "date": "2026-12-02 22:45"
  },
  {
    "id": "v2.3.3-live",
    "version": "v2.3.3-live",
    "build": "23-live",
    "title": "真图端到端闭环实战：睡姿三花猫 → AI 像素画 → 豆绘工坊无损生成 MARD 拼豆图纸",
    "commit": "live-pipeline-e2e (sleep calico user upload)",
    "apkInfo": "已通过 live http://127.0.0.1:8787/api/realign-pixel-art 真实生成 MARD 施工图与 BOM",
    "directions": [
      "完整复现用户目标链路：1）针对实拍睡姿三花猫照片提炼高一致毛色锚点（右黑头橘颊、闭眼睡态、白胸腹配下圆黑斑、左背橘黑马鞍、底边橘渐黑卷尾），结合升级后的拼豆专用 Prompt 生成两版锐利像素画；2）直接导入豆绘工坊真实后端 `/api/realign-pixel-art` 执行两阶段伪像素净化入格并导出可拼图纸与用豆清单。",
      "忠实条纹场景版：系统自动捕获原生格网 `96×54`（实拼 5184 颗 / 15 色），并演示重采样至单块 52×52 拼板（`52×32` · 10 色），闭合 1px 黑边与花纹斑点零失真。",
      "纯白贴纸挂件版：自动剥离纯白背景及 JPEG 边缘灰米色过渡带，输出 `60×37`（实拼 1494 颗 / 仅 20 色 · 2.6mm 成品约 15.6×9.6 cm），另可一键缩至 `52×35` 放上单张 52×52 标准板。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 白底挂件款全流程：AI 像素画（精修 Prompt）→ 两阶段扣底去杂边生成 MARD 图纸",
        "tag": "挂件成品推荐",
        "refImg": "assets/v2.3.3-live/ref_sleeping_calico.jpg",
        "beforeLabel": "精修 Prompt 生成 AI 像素画（含轻微 JPG 边噪与白底）",
        "beforeImg": "assets/v2.3.3-live/ai_sticker_calico.jpg",
        "afterLabel": "豆绘工坊扣底原格 MARD 施工图 · 60×37 (20色/1494颗)",
        "afterImg": "assets/v2.3.3-live/sheet_sticker_native.png",
        "altAfterLabel": "缩至单张 52 拼板 · 52×35 (18色/1300颗)",
        "altAfterImg": "assets/v2.3.3-live/sheet_sticker_52x35.png",
        "note": "原照中闭眼睡姿、头耳黑白橘拼接、白腹圆黑点、橘渐黑卷尾 100% 一致保留；导回系统后自动去掉白色底板与描边旁抗锯齿米灰噪点，MARD 仅需 20 色即可开拼。"
      },
      {
        "code": "02",
        "title": "#02 · 忠实场景款全流程：AI 锁构图像素画 → 豆绘工坊 1:1 入格 & 52×32 单板图纸",
        "tag": "保留原被单构图",
        "refImg": "assets/v2.3.3-live/ref_sleeping_calico.jpg",
        "beforeLabel": "精修 Prompt 忠实场景版 AI 像素画（保留灰白条纹布景）",
        "beforeImg": "assets/v2.3.3-live/ai_faithful_calico.jpg",
        "afterLabel": "豆绘工坊 1:1 原格 MARD 施工图 · 96×54 (15色/5184颗)",
        "afterImg": "assets/v2.3.3-live/sheet_faithful_native.png",
        "altAfterLabel": "单板版 52×32 (10色/1664颗)",
        "altAfterImg": "assets/v2.3.3-live/sheet_faithful_52x32.png",
        "note": "保留灰调布纹背景的同时把摄影渐变压成大块干净纯色，黑橘白块清晰无噪，方便完整装框。"
      },
      {
        "code": "03",
        "title": "#03 · 挂件图纸 vs 热熨融合仿真成品效果（豆绘工坊真实导出渲染）",
        "tag": "热熨效果预览",
        "refImg": "assets/v2.3.3-live/ai_sticker_calico.jpg",
        "beforeLabel": "施工图纸 (60×37 · 20色)",
        "beforeImg": "assets/v2.3.3-live/sheet_sticker_native.png",
        "afterLabel": "豆绘工坊仿真热熨图 (15.6×9.6 cm)",
        "afterImg": "assets/v2.3.3-live/baked_sticker_native.jpg",
        "note": "通过 `/api/export/baked` 真实导出热熨融合 preview，可直观判断成品比例与色彩协调度。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "「原照 → 精修 Prompt AI像素画 → 豆绘工坊拼豆图 → 热熨成品」端到端闭环总览",
        "img": "assets/v2.3.3-live/e2e_sleeping_calico_showcase.png"
      }
    ],
    "pros": [
      "真正跑通「图片 → 精修 Prompt AI 像素画 → 本程序净化入格生成拼豆图纸」完整闭环，无损留存睡姿三花猫全部分区花纹与闭眼表情。",
      "全程调用运行中的 Web Studio 真实接口 `/api/realign-pixel-art`、`/api/export/sheet` 与 `/api/export/baked` 生成，非手工捏造数据。"
    ],
    "cons": [
      "若希望单块 52×52 拼板摆下且不拼板，建议选「52×35 白底挂件」或「52×32 忠实场景」规格；若追求 1:1 极致圆润轮廓与黑边闭合，选原生抓格版。"
    ],
    "date": "2026-12-02 20:35"
  },
  {
    "id": "v2.3.2-pixel",
    "version": "v2.3.2-pixel",
    "build": "23-px",
    "title": "聚焦「AI 像素画 -> 拼豆图纸」主链路 · 两阶段伪像素净化 & Web Ctrl+V 一键直转",
    "commit": "working-tree (two-stage AI-pixel purifier + Ctrl+V + auto-dispatch)",
    "apkInfo": "Web & Android 端同构升级完成（两阶段梯度纠偏/棋盘格AA灰边剥离/平涂锁色）",
    "directions": [
      "全面聚焦优化「(外部/大模型生成) AI 像素画 -> 高精度拼豆图纸」主链路，重塑 Web `pixel_align.py` 与 Android `PixelArtGridAligner.kt` 为两阶段净化引擎：即使指定 40×40 / 48×48 / 52×52 目标板数，也始终先通过单轴局部梯度峰值捕捉（±22% 节距纠偏，修复 ±2.5px AI 行列漂移）与 `2N` 谐波惩罚还原出原生网格，再进行轮廓与高光优先的面积重叠重采样。",
      "专治大模型像素图四大顽疾：1) 双中性聚类识别并剥离「假透明 PNG 棋盘格」及其闭合内洞；2) 剥离黑轮廓外侧 1px 浅灰抗锯齿脏毛边；3) OKLab 非保护区平涂合拢消除人脸/毛色「波点杂色」；4) 亮底彩瞳与 1px 白高光点高优先级守护，大幅缩小至 40×40 也不掉眼神。",
      "双端工作流直达化：Web 工作台新增全页 `Ctrl+V` 直接粘贴 AI 图与检测自动分流（上传/粘贴的 AI 像素图点「生成图纸」默认直走两阶段净化引擎，告别误经照片模糊滤镜）；Android `NativeBeadConverter` 同样自动侦测像素画并无缝路由至两阶段净化器，同时 `PIXEL_ALIGN` 卡内置「复制生图 Prompt」一键闭环。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 极端 AI 伪像素拷问（±2.5px 漂移 + 假棋盘格 + 1px AA 灰边 + 渐变噪点 → 44×44 扣底）",
        "tag": "治假棋盘格与灰边",
        "refImg": "assets/v2.3.2-pixel/ref_torture_1024.png",
        "beforeLabel": "旧路由 Photo Cel · 16色 / 1074颗（残留假棋盘方格、黑边断裂、右瞳发糊）",
        "beforeImg": "assets/v2.3.2-pixel/before_torture_cel.png",
        "afterLabel": "NEW 两阶段净化器 (65×64→44×44) · 9色 / 648颗（0 棋盘格、闭合黑边、双瞳高光全保）",
        "afterImg": "assets/v2.3.2-pixel/after_torture_purifier.png",
        "note": "同图直转：旧路径直接切图造成外圈黑线断裂且假 PNG 灰白棋盘格未扣净；新两阶段净化先局部峰值还原原生格、剥除棋盘格与 AA 灰圈、合并光影波动再缩图，仅 9 色即可完美拼豆。"
      },
      {
        "code": "02",
        "title": "#02 · 纸箱白猫 AI 像素缩板至 40×40（64×64 → 40×40 小板保双绿瞳与粉耳）",
        "tag": "缩板保彩瞳眼神",
        "refImg": "assets/v2.3.2-pixel/ref_sdxl_box_512.png",
        "beforeLabel": "Photo Cel · 20色 / 1600颗（左眼绿瞳严重褪色丢失）",
        "beforeImg": "assets/v2.3.2-pixel/before_box_40_cel.png",
        "afterLabel": "NEW 两阶段净化 (64×64→40×40) · 20色 / 1600颗（双绿瞳、粉耳与纸箱沿边全保）",
        "afterImg": "assets/v2.3.2-pixel/after_box_40_purifier.png",
        "note": "新增高对比度彩瞳与粉鼻微特征守护后，哪怕从 64×64 缩到 40×40 小拼板，白毛上的双侧绿瞳均不会再被白毛均值吞没。"
      },
      {
        "code": "03",
        "title": "#03 · 橘猫 AI 贴纸 768px 缩板至 48×48（96×96 → 48×48 锐利轮廓与高光）",
        "tag": "AI 贴纸无损缩板",
        "refImg": "assets/v2.3.2-pixel/ref_cn_orange_768.png",
        "beforeLabel": "Photo Cel · 20色 / 2270颗（边角毛刺、高光略偏灰）",
        "beforeImg": "assets/v2.3.2-pixel/before_orange_48_cel.png",
        "afterLabel": "NEW 两阶段净化 (96×96→48×48) · 20色 / 2224颗（双瞳高光与轮廓利落）",
        "afterImg": "assets/v2.3.2-pixel/after_orange_48_purifier.png",
        "note": "先提取真实 96×96 块中心平台中值并合并柔光噪点，再通过特征优先重采样落到 48×48，避免直接抽样锯齿边缘。"
      },
      {
        "code": "04",
        "title": "#04 · 四路真实 AI 像素图转化全量矩阵总览",
        "tag": "链路专项总结",
        "beforeLabel": "左侧输入：1024px 漂移贴纸 / 768px 橘猫 / 512px 纸箱 / 768px 三花",
        "beforeImg": "assets/v2.3.2-pixel/compare_ai_to_bead_purifier.png",
        "afterLabel": "右列全量结果：NEW 两阶段净化器直转（含 MARD 色块净化）",
        "afterImg": "assets/v2.3.2-pixel/after_torture_purifier.png",
        "note": "程序专注把「像素画/AI 像素图 -> 拼豆图纸」做深做透；配合外部大模型（豆包/即梦/Gemini/ChatGPT）复制我们的精修 Prompt 生图后直接 Ctrl+V / 导入即可。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "四组代表性 AI 像素样本前后对比汇总矩阵（Photo Cel vs Two-Stage AI Purifier）",
        "img": "assets/v2.3.2-pixel/compare_ai_to_bead_purifier.png"
      }
    ],
    "pros": [
      "真正打通了最实用最稳定的一手链条：用户可用任意强力外部 AI / API + 我们精修好的防走形/对称高光 Prompt 把图片变成高质量像素画，再由本程序专职完成高难度伪像素还原、去假棋盘/灰边、防杂点并豆与保眼神缩板。",
      "Web 与 Android 引擎严格同构（已同步进 `pixel_align.py` 与 `PixelArtGridAligner.kt` / `NativeBeadConverter.kt`），在上传或 `Ctrl+V` 粘贴 AI 像素画时自动识别并切换两阶段净化器，无需繁琐手动开关。"
    ],
    "cons": [
      "极度写实或完全没有离散像素边界的普通相机照片若主动点选「还原原图 (`photo_fusion`)」，仍按光学照片融合处理；推荐复杂真猫照片先经 AI 转像素画，再导入本工作台出图纸。"
    ],
    "date": "2026-12-02 20:23"
  },
  {
    "id": "v2.3.1-ai",
    "version": "v2.3.1-ai",
    "build": "23-ai",
    "title": "ControlNet 锁姿 + 精修 Prompt + PixelOE · 兼得原图一致性与大眼拼豆像素画",
    "commit": "working-tree (ControlNet prompt tuning + dual-engine prompt upgrade)",
    "apkInfo": "Web & Android Prompt 构造器已升级（含 CLIP <=62词 SDXL Prompt）· 5070 全量横评完成",
    "directions": [
      "解决无约束 AI 重绘丢失原图一致性的问题：在 RTX 5070 上引入 ControlNet Canny (`diffusers/controlnet-canny-sdxl-1.0`, `cn_scale=0.42~0.58`, `control_guidance_end=0.50~0.62`) + `SDXL-Turbo + Pixel-Art-XL`，锁定构图视角、动物斑纹与前景字样（如三花猫「干嘛......」与纸箱透视），释放末步让扩散模型重绘干净像素方块与对称高光眼，单张耗时仅 5.5~6.9 秒。",
      "加入 `PixelOE` 对比度感知像素化后处理（关闭额外锐化噪点）：将 768px AI 原图先按对比度扩张关键轮廓再入格对齐，显著增强猫眼瞳仁与描边清晰度，并将最终可用色数收敛至 19~24 色，直接可串珠。",
      "双端（Web `ai_redraw.py` & Android `AiPromptBuilder.kt`）升级拼豆精修 Prompt：强化姿态/裁剪边界与左右花纹锁定、要求双瞳使用纯黑瞳仁 (`#141414`) 并在左右眼同一角放置对称 `1×1` 纯白高光、禁止灰雾与抖动杂点；同步新增 `<=62` 词预算的 `SDXL + ControlNet` 专属短 Prompt 与负向词。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 橘猫大头（纯算法眼部阴影模糊 vs ControlNet Q萌精修 Prompt → 双瞳对称 1px 白高光 20色）",
        "tag": "AI 救活五官眼神",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeLabel": "纯算法 Cel · 31色（逆光眼区灰糊、胡须杂色）",
        "beforeImg": "assets/v2.3.1-ai/before_03_orange_algo.png",
        "afterLabel": "ControlNet + 精修 Q 萌 Prompt · 20色（双瞳黑仁与对称 1px 高光）",
        "afterImg": "assets/v2.3.1-ai/after_03_orange_cn_chibi.png",
        "altAfterLabel": "RTX 5070 控制网直出像素画原图 (768×768)",
        "altAfterImg": "assets/v2.3.1-ai/cn_03_orange_chibi_sticker_raw.png",
        "note": "对比证明：纯数学缩图无法给暗部猫眼凭空长出干净高光，而 ControlNet 锁住额头斑纹与鼻翼位置后，精修 Prompt 让左右两眼统一生成纯黑瞳仁与对称 1×1 白高光，用色仅 20 色。"
      },
      {
        "code": "02",
        "title": "#02 · 三花猫「干嘛......」（无 ControlNet 丢字变坐姿 vs ControlNet 锁原构图 + PixelOE）",
        "tag": "锁姿锁字防魔改",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "旧版无 ControlNet SDXL（变成全身坐猫、「干嘛」彻底消失）",
        "beforeImg": "assets/v2.3.0-exp/sdxl_05_calico_aligned.png",
        "afterLabel": "ControlNet 忠实像素 · 22色（原图构图、左橘右黑与干嘛字样全保）",
        "afterImg": "assets/v2.3.1-ai/after_05_calico_cn_faithful.png",
        "altAfterLabel": "ControlNet + PixelOE 去雾锐化 · 20色",
        "altAfterImg": "assets/v2.3.1-ai/after_05_calico_cn_pixeloe.png",
        "note": "使用 ControlNet Canny 锚定人脸与字体边缘并限制 CLIP <=66 Token 后，AI 在保持大头视角与左右毛色不对称的同时把暗眼重绘为清亮绿瞳。"
      },
      {
        "code": "03",
        "title": "#03 · 纸箱白猫（无约束乱改视角 vs ControlNet + PixelOE 锁住纸箱与卧姿 · 20色）",
        "tag": "场景构图全锁定",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeLabel": "旧版无 ControlNet（擅自正面居中重画、箱耳变形）",
        "beforeImg": "assets/v2.3.0-exp/sdxl_02_full_box_aligned.png",
        "afterLabel": "ControlNet + PixelOE · 20色（右望猫姿、箱沿与粉耳全保）",
        "afterImg": "assets/v2.3.1-ai/after_02_box_cn_pixeloe.png",
        "altAfterLabel": "白底挂件贴纸模式 · 22色 (1px 深描边)",
        "altAfterImg": "assets/v2.3.1-ai/after_02_box_cn_chibi.png",
        "note": "同图既可输出保留纸箱质感的 PixelOE 写实像素（20色），也可切到纯白挂件贴纸模式（21色）剥离地面杂物，原姿均不漂移。"
      },
      {
        "code": "04",
        "title": "#04 · 蓝床单白猫（纯算法零碎白毛 vs ControlNet + PixelOE 锐利大眼像素 · 20色）",
        "tag": "宠物全身实测",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeLabel": "纯算法 Cel · 32色（脸小五官发糊、条纹杂乱）",
        "beforeImg": "assets/v2.3.1-ai/before_04_bed_algo.png",
        "afterLabel": "ControlNet + PixelOE · 20色（五官分明、红耳粉鼻全锁定）",
        "afterImg": "assets/v2.3.1-ai/after_04_bed_cn_pixeloe.png",
        "altAfterLabel": "RTX 5070 忠实像素 768×640 原图",
        "altAfterImg": "assets/v2.3.1-ai/cn_04_blue_bed_faithful_cel_raw.png",
        "note": "全身白猫在低至 52×42 格时五官极小；AI 重绘先行放大清晰化双眼与耳廓再经 PixelOE 下采样，彻底消除盲斑。"
      },
      {
        "code": "05",
        "title": "#05 · 对称精灵缩图排查（修复测试图右偏高光点后 48→34 左右眼高光严格对称）",
        "tag": "眼神对称自检",
        "refImg": "assets/v2.3.1-ai/ref_sym_sprite_48.png",
        "beforeLabel": "v2.3.0-exp 原用例（测试源图本身左高光x=16贴边、右x=29非镜像）",
        "beforeImg": "assets/v2.3.0-exp/after_sprite_34.png",
        "afterLabel": "对称镜像源图 48→34 新结果（左右两眼白高光对称保留）",
        "afterImg": "assets/v2.3.1-ai/after_sym_sprite_34.png",
        "note": "针对反馈的 #03 左眼缺高光排查：系此前测试基准脚本在构造左眼时把白点放在了边界像素上（非左右镜像）。修正为标准对称精灵图后，48→34 非整数降采样左右眼高光均完整落格。"
      },
      {
        "code": "06",
        "title": "#06 · RTX 5070 全矩阵横评：无 ControlNet vs ControlNet + 精修 Prompt + PixelOE",
        "tag": "总矩阵对比",
        "beforeLabel": "上一轮（无 ControlNet，姿势/字样频繁跑偏）",
        "beforeImg": "assets/v2.3.0-exp/compare_rtx5070_inference.png",
        "afterLabel": "本轮（ControlNet 锁姿 + 3 风格 Prompt + PixelOE 4×6 矩阵）",
        "afterImg": "assets/v2.3.1-ai/compare_controlnet_prompts.png",
        "note": "横向对比纯算法、忠实锁姿、Q萌白底贴纸与 PixelOE 20色方案，平均 5.5~6.9 秒出图（cpu offload 后零爆显存）。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "橘猫 Q 萌贴纸 768×768 直出细节（1px 黑色粗边 + 左右眼对称高光 + 额头斑纹锁定）",
        "img": "assets/v2.3.1-ai/cn_03_orange_chibi_sticker_raw.png"
      },
      {
        "code": "S02",
        "title": "同一张 ControlNet 锁姿下三花猫双模式对比：左「忠实锁字像素」vs 右「Q萌贴纸重构」",
        "img": "assets/v2.3.1-ai/showcase_calico_cn_modes.png"
      },
      {
        "code": "S03",
        "title": "PixelOE + ControlNet 纸箱猫像素块特写：无雾霾梯度，边线可直接被像素对齐引擎 1:1 拾取",
        "img": "assets/v2.3.1-ai/cn_02_full_box_pixeloe_20c_pixeloe.png"
      }
    ],
    "pros": [
      "一致性问题已通过 ControlNet Canny 结构锁定 + `control_guidance_end=0.50~0.62` 实测闭环：姿势、视角、猫毛斑纹分界和纸箱前景稳定不漂移，单张 768px 在 RTX 5070 耗时约 5.5~6.9s。",
      "双端 Prompt 升级已落地并通过静态与单元校验；VLM 完整 Prompt (1721 chars) 适合 Gemini/GPT-Image/Seedream/Qwen，新增 `SDXL` 短 Prompt (`49 words`) 适配本地 `pixel-art-xl` 不被 CLIP 77 Token 截断。"
    ],
    "cons": [
      "纯本地开源 `SDXL-Turbo + ControlNet Canny` 若图片上方自带大字号白字（如「干嘛」），在低步数下仍可能轻微沾染主体配色或当成耳饰；对中文艺术字严格保真建议结合多模态大模型（如 Gemini Image / GPT-Image-1 / 豆包 Seedream）使用我们升级后的第 5 条严格保真 Prompt。",
      "目前 Web Studio 与 Android App 的 `ai_redraw.py` / `AiPromptBuilder.kt` 已部署新 Prompt 构造器；如要在 Web Studio 本地一键调用 RTX 5070 控制网推理，后续可直接在工作台接一条本地推理后端开关。"
    ],
    "date": "2026-12-02 19:46"
  },
  {
    "id": "v2.3.0-exp",
    "version": "v2.3.0-exp",
    "build": "23-exp",
    "title": "像素画/照片内核精度升级 · 让拼豆忠于原图 + RTX 5070 本地推理实测对比",
    "commit": "working-tree (kernel + RTX 5070 benchmark)",
    "apkInfo": "Web 13 passed · Android testDebugUnitTest & lintDebug PASSED（待统一发版打包）",
    "directions": [
      "像素画自动网格对齐内核升级：改用覆盖率归一化梯度能量捕获率 (norm_cap³) + 1/3·1/4 谐波倒数展开 + 相位内 P96 校验，根治高精度精灵图（如 48×48）误检坍缩成 12×12 粗颗粒问题；并用梯度加权平台中值 + 3×3 邻域稀有度守卫消灭非整数缩图灰紫杂边与高光外溢。",
      "照片与 Cel 赛璐珞细节保真升级：引入 5×5 / 7×7 局部 OKLab 感知对比度屏蔽层，保住深毛中绿褐色虹膜与高光/字幕文字，放宽色调保护锚点（3→6 色相）并收敛后处理抹平范围；默认用色放宽到 照片 32 色 / AI 与对齐 36 色，双端滑块上限扩充至 64 色。",
      "本机 RTX 5070 (11.91 GB / torch 2.11+cu128) 真跑实测：D:\\ai_cache 隔离跑通 PixelOE（热跑 3.6 ms）与 SDXL-Turbo fp16 + Pixel-Art-XL LoRA（峰值 7.83 GB 显存，热跑 1.04~1.08 秒/张），实证「纯算法忠实还原 vs AI 语义萌化重构」的真实分工。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 三花猫照片对照（v2.2.0 默认 18 色 vs 新版局部对比度保护 28 色）",
        "tag": "眼神与文字保真",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "v2.2.0 · 18色（黑毛阴影较重、右侧眼睛细节易糊）",
        "beforeImg": "assets/v2.3.0-exp/before_calico_52.png",
        "afterLabel": "NEW · 28色（右眼虹膜/高光清晰、毛色阴影柔和立体）",
        "afterImg": "assets/v2.3.0-exp/after_calico_52.png",
        "note": "放开色数预算并加入 5×5/7×7 局部 OKLab 保护后，深色毛发下的绿褐色虹膜、高光和嘴周过渡显著改善。"
      },
      {
        "code": "02",
        "title": "#02 · 48×48 像素角色自动抓格对照（v2.2.0 误判 12×12 vs 新版无损还原 48×48）",
        "tag": "自动抓格纠偏",
        "refImg": "assets/v2.3.0-exp/ref_sprite_48.png",
        "beforeLabel": "v2.2.0 · 误检 12×12（帽徽、高光与腰带彻底坍塌）",
        "beforeImg": "assets/v2.3.0-exp/before_sprite_native.png",
        "afterLabel": "NEW · 精准还原 48×48（11色零失真，1px 细节全保）",
        "afterImg": "assets/v2.3.0-exp/after_sprite_native.png",
        "note": "原算法因边界均值被大面积纯白背景稀释而选错 4 倍粗网格；新评分器按全图总边缘捕获占比打分，完整还原原像素。"
      },
      {
        "code": "03",
        "title": "#03 · 48→34 非整数缩图对照（v2.2.0 18色灰紫杂边 vs 新版 11色零晕染轮廓）",
        "tag": "消除抗锯齿灰边",
        "refImg": "assets/v2.3.0-exp/ref_sprite_48.png",
        "beforeLabel": "v2.2.0 · 18色（外圈 H11/G21/M10 灰紫晕染、上眉眼发黑）",
        "beforeImg": "assets/v2.3.0-exp/before_sprite_34.png",
        "afterLabel": "NEW · 11色（外圈 0 杂色、H16 纯净轮廓与高光全保留）",
        "afterImg": "assets/v2.3.0-exp/after_sprite_34.png",
        "note": "通过梯度权重退火与 3×3 邻域稀疏特征筛选，高光不再外溢到外轮廓，边界混色减少 7 组无效过渡杂色。"
      },
      {
        "code": "04",
        "title": "#04 · 什么叫 GPU 模型语义重绘？三花猫原图 vs RTX 5070 (SDXL-Turbo + Pixel-Art-XL)",
        "tag": "RTX 5070 · 1.04s 推理",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "SDXL-Turbo + Pixel-Art-XL 512×512 重绘原图（7.83GB 显存）",
        "beforeImg": "assets/v2.3.0-exp/sdxl_05_calico_raw.png",
        "afterLabel": "新版内核对齐入格：52×44 MARD 可拼图纸（34色）",
        "afterImg": "assets/v2.3.0-exp/sdxl_05_calico_aligned.png",
        "altAfterLabel": "RTX 5070 GPU PixelOE（对比度扩线，仅 3.6ms）对齐图",
        "altAfterImg": "assets/v2.3.0-exp/pixeloe_05_calico_aligned.png",
        "note": "纯算法与 PixelOE 忠实保留大头构图和字幕；而 SDXL+像素 LoRA 能脑补补全可爱小爪子、去掉字幕并重构为 Q 版像素贴纸形象。"
      },
      {
        "code": "05",
        "title": "#05 · 纸箱白猫对照：RTX 5070 AI 去杂纹 Q 版重绘（1.04s）→ 新内核入格",
        "tag": "去杂纹萌化重构",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeLabel": "SDXL-Turbo + Pixel-Art-XL 1.04秒 重绘输出",
        "beforeImg": "assets/v2.3.0-exp/sdxl_02_full_box_raw.png",
        "afterLabel": "新版内核对齐入格：52×51 MARD 可拼图纸（34色）",
        "afterImg": "assets/v2.3.0-exp/sdxl_02_full_box_aligned.png",
        "note": "对比纯算法（保留纸箱葡萄图案与黄提绳），AI 模型重绘主动清理纸箱文字与透视杂物，画成极简卡通大眼白猫。"
      },
      {
        "code": "06",
        "title": "#06 · 全量 5 猫照片 vs RTX 5070 四路线总览矩阵",
        "tag": "端到端大总览",
        "beforeLabel": "五张真猫照片 v2.2.0 (18色) vs 新版内核 (32色)",
        "beforeImg": "assets/v2.3.0-exp/compare_photos_v220_vs_new.png",
        "afterLabel": "纯算法 Cel vs GPU PixelOE vs GPU SDXL-Turbo+PixelArtXL 横评",
        "afterImg": "assets/v2.3.0-exp/compare_rtx5070_inference.png",
        "note": "左侧总览展示了 01~05 五张真照在 Photo Fusion 与 Pixel Cel 下的全量提升；右侧展示了纯算法与两类 RTX 5070 GPU 推理的分工差异。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Android Kotlin 引擎新版五图多风格对照总览（Photo Refined / SLIC / Cartoon / Pixel Cel）",
        "img": "assets/v2.3.0-exp/kotlin_all5_v133_preview.png"
      },
      {
        "code": "S02",
        "title": "Android Kotlin 05_calico 三花猫四大画风细节特写（双眼虹膜与干嘛字幕完整保留）",
        "img": "assets/v2.3.0-exp/kotlin_styles_05_calico.png"
      },
      {
        "code": "S03",
        "title": "500×500 双线性平滑像素画对照（原图 vs v2.2.0 vs 新版对齐）",
        "img": "assets/v2.3.0-exp/compare_pixels_v220_vs_new.png"
      }
    ],
    "pros": [
      "双端（Web Python + Android Kotlin）算法严格同构：局部 OKLab 细节屏蔽 + 覆盖率归一化网格检测 + 3×3 稀疏度守卫让现成像素画与真照再也不会强行糊成粗颗粒或掉眼珠。",
      "首次在用户本机 RTX 5070 (Blackwell sm_120, cu128) 上零 C 盘占用跑通 PixelOE (3.6ms) 与 SDXL-Turbo + Pixel-Art-XL (1.04s/张, 7.83GB VRAM)，直观跑出了纯算法 vs AI 重绘的真实画质差距。"
    ],
    "cons": [
      "无 ControlNet 约束的 SDXL-Turbo 图生图虽能 1 秒生成超萌 Q 版，但会重构姿态并丢掉图片里的原文字（如三花猫顶部「干嘛......」）；若需既萌化又锁住原图字样/构图，下一步可测试叠加 ControlNet 或通过网页免费额度对比闭源大模型。",
      "目前为内核实测对比预览档（v2.3.0-exp），Android 安装包与 Git Tag 待验收确认后统一发布 v2.3.0。"
    ],
    "date": "2026-12-02 19:18"
  },
  {
    "id": "v2.2.0",
    "version": "v2.2.0",
    "build": "22",
    "title": "产品思维减负 100 倍 · 10秒地区/豆种向导 & 统一「设置」收拢",
    "commit": "tag v2.2.0",
    "apkInfo": "PindouStudio-v2.2.0-release.apk · 4.37 MB (4,583,052 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.2.0",
    "directions": [
      "10 秒地区与豆种单步开屏向导（无 AI 收费推销门槛）：App 与 Web 端首次打开仅让玩家选择常用地区与豆种（国内 2.6mm MARD / 海外 5mm Perler-Hama-Artkal / 其他国内品牌），自动记住语言、豆径、品牌与打印纸张偏好，默认直接进入免费零门槛「拍照直转」工作台。",
      "主工作台全面减负：Android 顶栏精简为「作品库 / 导出 / 设置」3 枚直观入口（当前规格胶囊可直达设置），Web Studio 顶栏与画布工具栏严格单行不折行（1280×800 实测高度 43px）。",
      "出图页与清单页重构为人类可读工作流：照片转图收拢为「选图 → 3 档常用尺寸(29/52/72) → 3 档直观画风(卡通色块/还原原图/抠图挂件) → 生成」，AI 重绘与高级滑块、用色上限、描边等低频调节全部收拢进 3 标签页「工作台设置」与可折叠抽屉；BOM 清单页 4 张 KPI 砖块合并为 1 张直观摘要卡 +「切换规格」入口。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 首次启动减负（v2.1.0 复杂参数全展示 vs v2.2.0 纯净地区/品牌单步向导）",
        "tag": "零门槛开屏",
        "beforeLabel": "v2.1.0 · 复杂技术参数与多按钮并列",
        "beforeImg": "assets/v2.1.0/v210_android_en_ai_studio.png",
        "afterLabel": "v2.2.0 · 仅选地区与豆种 · 默认免费直转",
        "afterImg": "assets/v2.2.0/v220_android_onboarding.png",
        "note": "开屏完全剔除付费/BYOK 相关 AI 选项与专业术语，用户只需选一次常用地区与豆种即可直接开拼。"
      },
      {
        "code": "02",
        "title": "#02 · 用豆清单对照（v2.1.0 9 品牌+4 KPI 墙 vs v2.2.0 单摘要卡+切换规格）",
        "tag": "BOM 清爽化",
        "beforeLabel": "v2.1.0 · 9 品牌网格 + 4 格 KPI 砖块占满首屏",
        "beforeImg": "assets/v2.1.0/v210_android_en_perler_bom.png",
        "afterLabel": "v2.2.0 · 1 张摘要卡 + 首屏直接展示 7 组色号",
        "afterImg": "assets/v2.2.0/v220_android_bom.png",
        "note": "把 9 品牌与豆径切换移入统一设置弹窗（保留「切换规格」快捷按钮），首屏色号清单展示空间翻倍。"
      },
      {
        "code": "03",
        "title": "#03 · 照片出图与 Web 双端对照（v2.1.0 平铺杂项 vs v2.2.0 三步直转 & Web 单行工坊）",
        "tag": "双端重构",
        "beforeLabel": "v2.2.0 Android · 3 档尺寸 + 3 档直观画风",
        "beforeImg": "assets/v2.2.0/v220_android_convert.png",
        "afterLabel": "v2.2.0 Web · 单行工具栏 + Perler 合并清单",
        "afterImg": "assets/v2.2.0/v220_web_studio.png",
        "note": "App 与 Web 保持同一心智模型：常用大小与画面效果一目了然，宽高自定义与用色/描边微调默认折叠收起。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Web Studio 10 秒地区/豆种向导：清爽毛玻璃弹窗，无 AI 推销门槛",
        "img": "assets/v2.2.0/v220_web_onboarding.png"
      },
      {
        "code": "S02",
        "title": "Android 极简工作台：顶栏收拢为「作品库 / 导出 / 设置」，保留锐利纯色块画布",
        "img": "assets/v2.2.0/v220_android_studio.png"
      },
      {
        "code": "S03",
        "title": "Android 统一「工作台设置」弹窗：品牌与打印 / 出图效果 / AI与更新 3 标签页收拢",
        "img": "assets/v2.2.0/v220_android_settings.png"
      }
    ],
    "pros": [
      "App 与 Web 双端同步落实「一次选定习惯、后续页面极简、设置里随时修改」产品理念，剔除开屏 AI 付费入口与满屏专业参数。",
      "所有修改经 Playwright 真实浏览器与 Android emulator-5554 真机全流程验收，无 JS/HTTP 报错及 AndroidRuntime 崩溃，并通过 verify_repo 与 12 项 pytest / Android Lint 门禁。"
    ],
    "cons": [
      "旧版本已手动设置过自定义默认出图流的用户，若通过「重新运行新手选择向导」将重新按干净的免费拍照直转重置默认习惯；可在「设置 → 出图效果」中随时切回 AI 萌化重绘。"
    ],
    "date": "2026-12-02 05:32"
  },
  {
    "id": "v2.1.0",
    "version": "v2.1.0",
    "build": "21",
    "date": "2026-12-02 04:55",
    "title": "全球 9 大品牌色卡互通 · App+Web 双语国际化 & 1:1 A4/Letter 打印",
    "commit": "tag v2.1.0",
    "apkInfo": "PindouStudio-v2.1.0-release.apk · 4.34 MB (4,550,284 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.1.0",
    "directions": [
      "SSOT 扩展全球 9 大拼豆品牌色卡：在 MARD / COCO / 漫漫 / 盼盼 / 咪小窝基础上新增 Perler (103色) / Hama Midi (92色) / Artkal-C (174色) / Artkal-S (199色) 严格过滤实心常规豆色卡，并为 221 基准补充完整英文色名，Android assets 与 Web pindou_core/data 保持 SHA-256 字节级一致。",
      "App + Web 双端实时 BOM 去重合并与选色隔离：切换海外品牌（如 Perler 19001 合并 MARD H1+E16）时画布同 SKU 同步高亮、清单自动合并计数并标明 MARD 映射（如 MARD H1+E16），同时自动计算英寸 (in) 与厘米 (cm) 双单位成品尺寸。",
      "App + Web 一键 EN / 中文无缝切换：覆盖工作台、画布坐标提示、9 品牌悬浮/BOM 对照、AI 像素精绘工作室参数及作品馆成就统计盘，长色号（4-5 位如 19001）画布内字体自适应缩放且零溢出错位。",
      "打印与导出全面出海：新增 1:1 真实尺寸垫板 PDF 的 A4 (210×297mm) / US Letter (8.5×11\") 双规格切换与 150-DPI 分页导出，Web 端与 Android 端实测均输出标准 %PDF- 物理校准图纸。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · Android 工作台对照（中文 MARD 221 默认平铺色块 vs 英文 Perler 5 位 SKU）",
        "tag": "EN/ZH + 9 品牌画布",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "中文默认 · MARD 221 基准色块图",
        "beforeImg": "assets/v2.1.0/v210_android_zh_canvas.png",
        "afterLabel": "英文出海 · Perler 5 位色号自适应缩放",
        "afterImg": "assets/v2.1.0/v210_android_en_perler_canvas.png",
        "note": "默认严格保留平面纯色块画风（cylindricalBeads=false），顶栏一键切换 EN / 中文后，Perler 19001/19018 等 5 位长色号在单元格内自适应缩放清晰排布，底部坐标提示同步英文刷新。"
      },
      {
        "code": "02",
        "title": "#02 · Web Studio 端到端实测（英文 9 品牌悬浮对照 vs 窄屏适配 + US Letter 1:1 PDF）",
        "tag": "Web 双端对等 + PDF",
        "beforeLabel": "Web 桌面 · Perler 合并 BOM + 9 品牌 Tooltip",
        "beforeImg": "assets/v2.1.0/v210_web_en_perler_tooltip.png",
        "afterLabel": "Web 窄屏 · 工具栏无裁剪 + US Letter PDF 导出",
        "afterImg": "assets/v2.1.0/v210_web_narrow_letter_pdf.png",
        "note": "Web 工坊实测 0 控制台报错：悬停单元格可同时预览全部 9 大品牌色号，Perler 模式将 13 项 MARD 色自动合并为 10 项 SKU，并支持 A4 / Letter 1:1 打印 PDF 即点下载。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "Android 英文 Perler BOM 清单：自动合并 MARD H1+E16 与双单位 in/cm 物理尺寸",
        "img": "assets/v2.1.0/v210_android_en_perler_bom.png"
      },
      {
        "code": "S02",
        "title": "Android 导出菜单：A4 ⇄ US Letter (8.5×11\") 实时切换与 1:1 真实尺寸 PDF",
        "img": "assets/v2.1.0/v210_android_en_letter_export.png"
      },
      {
        "code": "S03",
        "title": "Android 英文 AI 像素精绘工作室：英文参数拨盘与实时标定 Prompt 摘要",
        "img": "assets/v2.1.0/v210_android_en_ai_studio.png"
      },
      {
        "code": "S04",
        "title": "Android 英文作品馆战绩盘：6 大成就勋章与手作统计全英文对齐",
        "img": "assets/v2.1.0/v210_android_en_gallery.png"
      }
    ],
    "pros": [
      "实现 App + Web 双端 9 品牌色卡 SSOT 字节级统一、同 SKU BOM 自动合并与 4-5 位长色号清晰落格，彻底解决海外用户买豆、看图与打印单位（in / Letter）的痛点。",
      "经 Playwright 真实浏览器与 Android emulator-5554 真机全流程验收，修复了 Web 端局部汉化遗漏、窄屏工具栏溢出及 Android 端 KPI 截断、作品馆统计盘未汉英切换等细节问题。"
    ],
    "cons": [
      "内置示例作品名（如「胖圆脸猫」）与历史相册样本文件名仍沿用中文名称，后续版本可为内置样本库补齐英文别名映射。",
      "海外品牌目前聚焦实心常规豆（solid）以保障拼豆色相准确，夜光/珠光/半透特殊豆系列可在后续专项版本中按材质分组扩展。"
    ]
  },
  {
    "id": "v2.0.0",
    "version": "v2.0.0",
    "build": "20",
    "date": "2026-12-02 03:58",
    "title": "3 步「AI 像素风精绘 + 高度自由本地精调」新一代混合管线",
    "commit": "tag v2.0.0",
    "apkInfo": "豆绘工坊_v2.0.0_release.apk · 4.30 MB (4,509,665 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v2.0.0",
    "directions": [
      "确立并双端落地新一代 3 步混合架构「1.选图裁框 ➔ 2.AI 按精修 Prompt 重绘扁平像素图 ➔ 3.本地 FFT 亚节距无损入格与零 API 消耗高自由度精调」，突破纯离线计算机视觉在斜眼/萌化重绘上的审美上限，同时保留「极速纯离线转图」作为无网零成本兜底通道。",
      "打造高度自由化 Prompt 精修矩阵（5 种画风预设 Q版萌化/写实像素/8-bit/赛璐珞/白底贴纸 + 0~100% Q化变形度 + 3 种眼部高光/瞳孔模式 + 3 种轮廓模式 + 3 种背景策略 + 自定义特征词与完整可编辑 Prompt）。",
      "Android 端与 Web 工坊同步上线 4 协议接入引擎（Gemini 原生 `:generateContent` / OpenAI `/images/edits` / OpenAI 兼容 Chat 中转 / 托管付费网关 Token 接口位），Android 本地密钥经 KeyStore AES-GCM 加密存储，且零 Key 用户可一键复制 Prompt 到免费 AI 生图再导回入格。",
      "Stage-2 本地精调（Android `PixelArtGridAligner.alignWithFreedomOptions` & Web `/api/realign-pixel-art`）支持原生节距锁定或自定义 12~128 格重采样、6~48 色自由控色、3 档抗锯齿杂点净化（0/1/2）、白底边缘洪泛镂空与 1 格 H5 描边，全部实时毫秒刷新、零额外 API 消费。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 紧裁纸箱白猫（纯离线像素抽象 vs AI 重绘 + 90×50 无损入格）",
        "tag": "AI 重绘 + FFT 1:1 落格",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "更新前 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "beforeImg": "assets/v1.6.0/v160_01_crop_box_closeup.png",
        "afterLabel": "更新后 · v2.0.0 AI 像素精绘 (90×50 · 20色)",
        "afterImg": "assets/v2.0.0/v200_01_ai_closeup.png",
        "note": "在全新第 2/3 步工作室中导入 AI 重绘像素图，端侧 FFT 自动锁定 90×50（节距 15.29px）并与原图色块 1:1 对齐，橘粉耳朵、萌系圆眼高光与 52 板分界一目了然。"
      },
      {
        "code": "04",
        "title": "#04 · 蓝床单白猫（纯离线平面 vs AI 像素精绘 + 80×60 清晰手绘感）",
        "tag": "眼神与立体轮廓质变",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeLabel": "更新前 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "beforeImg": "assets/v1.6.0/v160_04_blue_bed_closeup.png",
        "afterLabel": "更新后 · v2.0.0 AI 像素精绘 (80×60 · 20色)",
        "afterImg": "assets/v2.0.0/v200_04_ai_closeup.png",
        "note": "纯离线在远景小眼白猫上极难画出双眸灵气；v2.0.0 AI + 本地入格管线精准锁住 80×60 格（节距 15.00px · 平台纯度 0.72），绿灰虹膜、黑瞳眼神光与深藏青色阶轮廓宛如专业像素画师手绘。"
      },
      {
        "code": "03",
        "title": "#03 · 橘白大头猫（纯离线兜底模式 · OFFLINE_FALLBACK 验证）",
        "tag": "纯离线通道完整保留",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "afterLabel": "更新后 · v2.0.0 纯离线通道 (52×51 · 23色)",
        "afterImg": "assets/v2.0.0/v200_03_offline_closeup.png",
        "note": "切至「极速纯离线转图」管线仍可零网络 1 秒生成洁净平铺色块图，满足无 API / 快速预览场景。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "第 2 步 · AI 像素风精绘工作室（画风/Q化/眼神/轮廓/背景全自由定制）",
        "img": "assets/v2.0.0/v200_ui_ai_studio.png"
      },
      {
        "code": "S02",
        "title": "多协议 BYOK + 托管付费网关配置弹窗（AES KeyStore 本地加密）",
        "img": "assets/v2.0.0/v200_ui_ai_settings.png"
      },
      {
        "code": "S03",
        "title": "第 3 步 Stage-2 精调面板：#01 紧裁猫锁定 90×50 原生节距",
        "img": "assets/v2.0.0/v200_stage2_01_panel.png"
      },
      {
        "code": "S04",
        "title": "第 3 步 Stage-2 精调面板：#04 蓝床单猫锁定 80×60（纯度 0.72）",
        "img": "assets/v2.0.0/v200_stage2_04_panel.png"
      },
      {
        "code": "S05",
        "title": "#01 AI 精绘 90×50 全屏平铺工作台（20 色 + 底板分隔缝）",
        "img": "assets/v2.0.0/v200_01_ai_grid.png"
      },
      {
        "code": "S06",
        "title": "#04 AI 精绘 80×60 全屏平铺工作台（20 色 · 1:1 清晰色块）",
        "img": "assets/v2.0.0/v200_04_ai_grid.png"
      },
      {
        "code": "S07",
        "title": "#03 纯离线兜底通道 52×51 全屏平铺工作台（零网络可用）",
        "img": "assets/v2.0.0/v200_03_offline_grid.png"
      }
    ],
    "pros": [
      "彻底打通「导入原图 ➔ AI 像素图精绘 ➔ 本地 FFT 对齐 + 高度自由调色 ➔ 工作台精修与 1:1 打印」核心闭环，在最难啃的萌宠神态与眼睛质感上实现代际跃升。",
      "零成本用户、BYOK 用户、以及未来官方托管付费网关均可在同一套客户端协议体系下无缝切换，Stage-2 自由控色/改格数/净噪/去底/描边全部离线即时响应。",
      "Web 工坊（/api/ai-prompt、/api/ai-redraw、/api/realign-pixel-art + ai_studio.js）与 Android 原生客户端保持 100% 功能与视觉对齐，全仓单测/Lint/构建门禁全绿。"
    ],
    "cons": [
      "目前色卡默认聚焦国内 MARD 221 五大品牌体系，若后续开启欧美/日韩出海（Web SaaS 或 Google Play/App Store），下一轮可直接在双端扩展 Perler / Hama / Artkal 标准色卡包与英文语言切换。",
      "Android 客户端直连大模型依赖用户自带 API Key（或先复制 Prompt 至外部平台生成后再一键导回）；若需彻底免配置开箱即用，可在后续接入已备案企业托管云端网关。"
    ]
  },
  {
    "id": "v1.6.0",
    "version": "v1.6.0",
    "build": "19",
    "date": "2026-12-02 03:18",
    "title": "纯离线像素画风引擎 (PIXEL_ART_CEL) + AI 像素图节距自动对齐工作流",
    "commit": "tag v1.6.0",
    "apkInfo": "豆绘工坊_v1.6.0_release.apk · 4.25 MB (4,460,513 B) · API 26+",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.6.0",
    "directions": [
      "双端（Android `RegionCelAbstractor + PixelArtCelSampler` / Web `pindou_core.pixel_cel`）重磅上线「像素画风精绘 PIXEL_ART_CEL」纯离线引擎：演播室白平衡、白猫柔影阈值放宽至 0.055、3 轮 OKLab 边缘感知双边平坦化、2.4× 色度加权 Felzenszwalb O(N) 区域合并、高梯度特征保护及护色微孤岛净化，默认替代 PHOTO_REFINED。",
      "双端新增无网格像素画节距自动对齐器（Android `PixelArtGridAligner` / Web `pixel_align.py`）：FFT 频谱估计 + 谐波扩展 + 亚节距相位网格扫描，可将 AI 生成或导出的无网格像素画（含 15.29px 等非整数节距）1:1 无损入格。",
      "拓展格数上限至 12~128 格并新增「96×96 双板超精」预设；Web 工坊同步新增 OpenAI 兼容图像重绘工作流（`ai_redraw.py` + `/api/ai-redraw` + `/api/detect-pixel-grid`），App 外部导入弹窗新增「AI/像素画对齐」独立入口。",
      "严格遵守默认平铺「色块图」与无机械轮廓红线：移除高格数下易碎断黑线，仅以真实区域大块面与光学瞳孔保真自然分离主体。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "#01 · 紧裁纸箱白猫（默认像素画风精绘 vs AI 像素图 90×50 无损对齐）",
        "tag": "PIXEL_ART_CEL 默认",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_01_crop_box_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 · v1.6.0 AI 像素图 90×50 无损对齐",
        "altAfterImg": "assets/v1.6.0/v160_01_ai_aligned_closeup.png",
        "note": "纯离线 PIXEL_ART_CEL 将纸箱墙面与橙褐纸箱压成洁净的平板矢量块面，白猫纯白与银灰肚影清晰利落；备选对比展示同一原图经 AI 重绘后再经端侧 FFT 节距锁定（15.29px）1:1 还原的 90×50 图纸。"
      },
      {
        "code": "02",
        "title": "#02 · 完整纸箱白猫（白猫阈值统一 · 净除箱壁杂点与冷灰颈斑）",
        "tag": "白猫阈值 0.055",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_02_full_box_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_02_full_box_closeup.png",
        "note": "修复大背景下白猫面积占比低时未能触发银白高光提升的问题，并收紧低对比暗像素强保护条件，清除了纸箱暗影碎点。"
      },
      {
        "code": "03",
        "title": "#03 · 橘白大头猫（暖橘块面抽象 + 粉鼻与高光双眸保真）",
        "tag": "2.4× 色度保真",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_03_orange_cat_closeup.png",
        "note": "通过 2.4× OKLab 色度权重使浅奶油斑纹、暖橘虎斑与粉色鼻头分界清晰如手绘，同时保留真实虹膜圈与 H1 眼神光。"
      },
      {
        "code": "04",
        "title": "#04 · 蓝床单白猫（纯净深浅钴蓝皱褶 · 清除胸腹杂灰黄斑）",
        "tag": "洁净纯白绒毛",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_04_blue_bed_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_04_blue_bed_closeup.png",
        "note": "区域合并直接把杂乱反光的蓝床单简化为干净的纯蓝几何色面，彻底扫除猫胸腹边缘的土黄与灰绿脏污。"
      },
      {
        "code": "05",
        "title": "#05 · 三花黑面具猫（“干嘛”文字笔画保护 + 灰绿虹膜眼神光）",
        "tag": "亮暗特征保护",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeLabel": "更新前 · v1.5.0 PHOTO_REFINED",
        "beforeImg": "assets/v1.5.0/v150_05_calico_closeup.png",
        "afterLabel": "更新后 · v1.6.0 纯离线 PIXEL_ART_CEL",
        "afterImg": "assets/v1.6.0/v160_05_calico_closeup.png",
        "note": "孤立噪点清道夫为 PIXEL_ART_CEL 保留了极细 1 格高对比白字“干”及点阵省略号，同时呈现干净的三花色块与透亮眼神。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫全屏工作台（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_01_crop_box_grid.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图描边模式（像素画风 + H5 描边）",
        "img": "assets/v1.6.0/v160_01b_cutout_grid.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_02_full_box_grid.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白大头猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_03_orange_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫全屏画布（清晰平铺色块图）",
        "img": "assets/v1.6.0/v160_04_blue_bed_grid.png"
      },
      {
        "code": "S06",
        "title": "#05 三花猫全屏画布（“干嘛”笔画与双眸全保真）",
        "img": "assets/v1.6.0/v160_05_calico_grid.png"
      },
      {
        "code": "S07",
        "title": "智能识别弹窗：AI/像素画自动锁定 90×50 原生节距",
        "img": "assets/v1.6.0/v160_ai_align_preview.png"
      },
      {
        "code": "S08",
        "title": "90×50 无损对齐结果载入工作台（14色 + 底板分隔缝）",
        "img": "assets/v1.6.0/v160_01_ai_aligned_grid.png"
      }
    ],
    "pros": [
      "全套 #01~#05 实拍基准图在纯离线 PIXEL_ART_CEL 下呈现高度统一的平板赛璐珞美学，尤其 #03 橘猫与 #04 蓝床单干净度较 v1.5.0 显著跃升，真正贴近手绘像素画观感。",
      "PixelArtGridAligner 与 Web pixel_align 在真实非整数节距 AI JPEG（如 15.29px）与裁剪图上均实现 100% 格数精准锁定与零模糊落格，并在原图（非像素图）上稳定拒识，误触发率为 0。",
      "端到端实测 7 场景全程零崩溃，工作台默认保持纯正清晰平铺色块视图与粘滞坐标标尺，与双端 MARD 221 色卡字节一致。"
    ],
    "cons": [
      "纯离线算法受限于原图透视与真实摄影构图，仍不会像生成式 AI 那样重构角色头身比（Q 化/二头身），需要重绘造型时可结合 Web 工坊「AI 像素风重绘」+「节距无损对齐」闭环使用。",
      "80~96 格大图在极窄线条背景处偶尔仍存在 1~2 格轻微阶梯断裂，后续可探索结合矢量轮廓矢量化重采样做更大格数超分平顺。"
    ]
  },
  {
    "id": "v1.5.0",
    "version": "v1.5.0",
    "build": 18,
    "date": "2026-12-02 02:06",
    "title": "v1.5.0 · 自然写实光学保真大改版（全面移除生硬眼模套盖 · 22 色顺滑渐变 · 纸箱零绿斑 · #04 治愈圆眸无胡须）",
    "commit": "tag v1.5.0",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.5.0",
    "apkInfo": "豆绘工坊 v1.5.0 (Build 18) · Release APK (4,460,513 bytes · SHA256 63287acec7d7af40c4191c1e14f144e603a9ab8f9869eb63b5b2ef8fc7297500)",
    "pdfUrl": "",
    "directions": [
      "彻底推翻过去过度机械的几何眼模套盖，改用「照片光学保真」眼部渲染（EyeAnatomyRenderer）：#01/#02 远眼收束为贴合轮廓的 2 格暗瞳不再顶出额头黑方块；#03 取消 6×6 死板大黑饼、依真实照片亮度雕出左圆右杏仁的灵动橘猫眼；#04 用深碳灰珠光微角彻底告别 L 形缺角怪眼，重现清澈圆润白猫大眼；#05 下调虹膜灰阶（152 -> 48~108）并扩大圆瞳，消灭「惨白八角框配小十字」的机械违和感。",
      "治愈面部色块怪异（ColorPhotoEnhancer & ConverterModels）：将白猫柔影提亮改为 88..212 连续平滑过渡，彻底消灭 #04 脸颊棕胡子印；将边界众数收严至 >=58% 占优且高反差>=62，防止纸箱折痕冒出孤立黑点。",
      "放宽默认用色至 22 色（不再强占未用 H5/H16 配额）并加装双阶段 OKLab+CIEDE2000 防橄榄绿漂移护栏（OklabQuantizer）：#01 墙面彻底消除橄榄绿杂斑，#03/#04 面颊与白毛自然通透不压暗成泥棕色。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（墙面零绿斑 + 远眼贴合轮廓不顶额头）",
        "tag": "#01 · 洁净暖卡其墙面 / 秀气 2 格远瞳",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.4.2/v142_01_crop_box_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 远眼顶出额头 3 格大黑块 + 墙面橄榄绿杂点 + 左下双黑点)",
        "afterImg": "assets/v1.5.0/v150_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 墙面洁净柔和、猫头比例自然)",
        "altAfterImg": "assets/v1.5.0/v150_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 远眼 2 格贴轮廓、近眼带 H1 高光、零绿斑)",
        "note": "直击 #01『奇怪感』根源：取消远眼 3 格黑块对额头白毛的入侵，改为紧贴头廓的 2 格顺滑黑瞳；收紧边界众数消除左下角箱体突兀黑点，并通过 OKLab 防绿偏置彻底清光背景卡其墙上的橄榄绿斑。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（自然比例双瞳 + 纸箱纹理干净通透）",
        "tag": "#02 · 远近主次协调 / 洁净白毛",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.4.2/v142_02_full_box_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 远眼突兀生硬、纸箱带黑条与暗绿斑)",
        "afterImg": "assets/v1.5.0/v150_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 猫身洁白、纸箱温暖统一)",
        "altAfterImg": "assets/v1.5.0/v150_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 双眼自然协调、黄色提手鲜明)",
        "note": "22 色感知量化释放足够棕灰中间阶，告别纸箱强硬黑条，远侧小眼贴合透视轮廓、近侧大眼保有清晰 H1 眼神光，白猫整体姿态舒展自然。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（告别 6×6 死板黑饼眼 · 还原真实杏仁灵动眼）",
        "tag": "#03 · 照片原生眼型 / 自然虎斑渐变",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.4.2/v142_03_slic_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 硬盖 6×6 大黑圆饼眼、下颌略沉暗)",
        "afterImg": "assets/v1.5.0/v150_03_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 还原左圆右杏仁真实橘猫神态)",
        "altAfterImg": "assets/v1.5.0/v150_03_orange_cat_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 瞳孔轮廓、暖棕眼皮与双高光天然逼真)",
        "note": "取消 stampCloseupRoundEye 把整个眼眶强刷 H7 的生硬覆盖，只在真实暗瞳内核与真实角膜反光位做光学保真，搭配 22 色自然渐变，橘白猫立刻褪去机械感，重回原本呆萌灵动的实拍眼神。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（消灭 L 形怪眼与脸颊棕胡子 · 重现清澈大眼白猫）",
        "tag": "#04 · 圆润 2×2 深灰珠光眼 / 零脸颊棕痕",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.4.2/v142_04_blue_bed_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 双眼缺角成 L 形怪块 + 脸颊突兀棕色胡子印 + 胸前粗黑砖)",
        "afterImg": "assets/v1.5.0/v150_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 白脸纯净无瑕、蓝色床单通透干净)",
        "altAfterImg": "assets/v1.5.0/v150_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 圆润对称黑眸带暗炭反光角、零脸部杂印)",
        "note": "这是改善幅度最震撼的一组：用连续银白柔和阴影曲线彻底擦除白猫脸颊的棕色胡子断层；并将缺角白角 L 形怪眼升级为『3 格 H7 + 1 格深炭灰珠光』对称圆眼，远看近看都像一双水灵干净的白猫圆眼！"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（告别惨白八角星怪眼 · 深邃烟灰绿玻璃球猫眼）",
        "tag": "#05 · 深邃烟灰绿虹膜 + 圆润黑瞳",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.4.2/v142_05_calico_closeup.png",
        "beforeLabel": "更新前 (v1.4.2 · 惨白八角形虹膜外壳 + 微小十字黑瞳像外星机器人)",
        "afterImg": "assets/v1.5.0/v150_05_calico_grid.png",
        "afterLabel": "更新后 (v1.5.0 真机全屏色块图 · 还原三花猫深邃斜睨灵魂)",
        "altAfterImg": "assets/v1.5.0/v150_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.5.0 1:1 高清色块特写 · 低饱和暗调虹膜 + 圆润高光黑瞳超自然)",
        "note": "将三花虹膜亮度从过曝的 152 银白降回贴合原图的 48..108 深邃烟灰绿阶梯，并把十字小瞳放大为自然饱满的圆瞳带左上角 H1 眼神光，彻底消除了令人不适的机械八角框眼感。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 零绿斑洁净墙面特写",
        "img": "assets/v1.5.0/v150_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 纯色块特写",
        "img": "assets/v1.5.0/v150_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 1:1 纯色块特写",
        "img": "assets/v1.5.0/v150_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 大头橘白猫 · 写真原生眼型特写",
        "img": "assets/v1.5.0/v150_03_orange_cat_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 圆眸净颜特写",
        "img": "assets/v1.5.0/v150_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具猫 · 深邃玻璃球猫眼特写",
        "img": "assets/v1.5.0/v150_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.2",
    "version": "v1.4.2",
    "build": 17,
    "date": "2026-12-01 23:33",
    "title": "v1.4.2 · 纯正清晰「色块图」默认回归 + 双峰轮廓众数 + SLIC 橘猫 / 双轮 OKLab 实拍高清特写",
    "commit": "tag v1.4.2",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.2",
    "apkInfo": "豆绘工坊 v1.4.2 (Build 17) · Release APK (4,460,513 bytes · SHA256 29500bb3f8b71e026ab39857b343af90ec35a1f94beab68cee34072272b4d7ba)",
    "pdfUrl": "",
    "directions": [
      "【纯正「色块图」默认视图回归 (`cylindricalBeads = false`)】尊重拼豆玩家读图直觉，工作台默认恢复饱满干净、无缝贴合的传统矩形色块图，彻底消除密集圆孔带来的颗粒视觉干扰，色阶平滑度与五官细节一目了然（顶栏仍保留『色块图/立体豆』一键切回立体豆预览）。",
      "【算法实力同框直观对照（双峰轮廓众数 + 双轮 OKLab 双边 + Gerstner SLIC）】第 3 列展示真机全屏纯色块工作台，第 4 列直出真机 1:1 高清色块特写，可直接对比 v1.3.3 看出白猫轮廓零灰边、#03 橘白猫 SLIC 洁净虎斑块面、#04 皇室蓝床单去噪与 #05 三花猫眼锐度跃迁。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（纯色块默认回归 · 双峰轮廓众数零灰边）",
        "tag": "#01 · 纯色块全屏 / 1:1 高清特写",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 猫背与纸箱交界带混色灰边)",
        "afterImg": "assets/v1.4.2/v142_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.2 真机纯色块工作台 · 边缘利落洁净)",
        "altAfterImg": "assets/v1.4.2/v142_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 白猫轮廓锐利、双瞳清亮)",
        "note": "切回纯正平铺色块图并与 v1.3.3 同框直比：双峰轮廓众数大幅清除了白猫背部与棕色纸箱交界的泥糊灰边，10×10 双线拼板缝配合 3 格立体远眼与 2×2 H1 高光近眼干净清爽。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（异形抠图 H5 描边 + 纯色块特写）",
        "tag": "#02 · 清晰纸箱层次 / 干净异形贴纸",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 纸箱质感偏碎、边缘带灰晕)",
        "afterImg": "assets/v1.4.2/v142_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.2 真机纯色块工作台 · 纸箱/白猫边界清透)",
        "altAfterImg": "assets/v1.4.2/v142_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 纸箱提手与白毛轮廓分明)",
        "note": "得益于 OKLab+CIEDE2000 双阶感知量化、色相锚点保护与双轮双边滤波，纸箱纹理干净统一，白猫肩背轮廓与黄黑提手色块锐利无杂边。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（Gerstner SLIC 超像素纯色块效果震撼跃升）",
        "tag": "#03 · SLIC 超像素干净块面 / 手工级读图质感",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 额头眉心杂格偏多、块面偏碎)",
        "afterImg": "assets/v1.4.2/v142_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.2 SLIC 超像素色块工作台 · 额纹粉鼻极度整洁)",
        "altAfterImg": "assets/v1.4.2/v142_03_slic_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 块面如手工精修画般利落)",
        "note": "同是色块图对比一目了然：SLIC 超像素贴边抽象把 v1.3.3 中散碎的额头和面颊过渡自动归并为大块洁净虎斑，eyeBoost 4× 刚度牢牢锁住圆润双瞳与 H1 高光不变形。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（双轮双边去块噪 · 纯白猫身 × 皇室蓝条纹）",
        "tag": "#04 · 去块噪洁净蓝单 / 白猫轮廓无灰边",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 蓝床单花格碎点较多)",
        "afterImg": "assets/v1.4.2/v142_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.2 双轮 OKLab 双边色块工作台)",
        "altAfterImg": "assets/v1.4.2/v142_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 白毛清透、蓝条纹利落)",
        "note": "双轮 OKLab 边缘感知滤波搭配双峰轮廓众数采样，白猫背脊与蓝色床单对角条纹清晰干爽、极少零碎杂格，对称 2×2 圆瞳与粉耳尖神态逼真。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗中性灰锁 × 三阶猫眼纯色块）",
        "tag": "#05 · 暗灰锁护航 / 三阶雾绿猫眼利落呈现",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 色块图 · 额头微杂、暗部偶见偏灰噪点)",
        "afterImg": "assets/v1.4.2/v142_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.2 OKLab 暗灰锁色块工作台)",
        "altAfterImg": "assets/v1.4.2/v142_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.4.2 1:1 纯色块高清特写 · 黑面具纯净、玻璃球猫眼传神)",
        "note": "暗中性灰锁守护深黑面具不泛杂色，8-邻域斜线与高反差保护保住『干嘛』白字笔画与左右杏仁三阶雾灰绿虹膜双瞳，纯色块特写下清晰无比。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁白猫 · 纯色块 1:1 特写",
        "img": "assets/v1.4.2/v142_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 纯色块特写",
        "img": "assets/v1.4.2/v142_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 纯色块特写",
        "img": "assets/v1.4.2/v142_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白猫 SLIC 超像素 · 纯色块特写",
        "img": "assets/v1.4.2/v142_03_slic_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 纯色块特写",
        "img": "assets/v1.4.2/v142_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具 · 纯色块特写",
        "img": "assets/v1.4.2/v142_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.1",
    "version": "v1.4.1",
    "build": 16,
    "date": "2026-12-01 23:14",
    "title": "v1.4.1 · 双峰轮廓众数锐化 + 双轮 OKLab 滤波升级（全系 2.5D 立体豆实拍 + 高清放大特写展示）",
    "commit": "tag v1.4.1",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.1",
    "apkInfo": "豆绘工坊 v1.4.1 (Build 16) · Release APK (4,460,513 bytes · SHA256 a0932848d9cfdebbf2e58a453ce60be669a4942cf37f39b99fd85477b5ac10f7)",
    "pdfUrl": "",
    "directions": [
      "【边缘防混泥重构 (CellAccumulator 双峰众数采样)】在非眼部轮廓交界格检测高低亮度跨度 (>=46) 时，不再机械线性均值把白猫/背景混成灰糊泥边，而是拆分亮/暗簇取占比占优簇，猫身、猫耳、蓝床单斜纹边界瞬间干净利落。",
      "【双轮自适应步长 OKLab 双边滤波 + SLIC 色度收敛校准】对除眼眶锁定区外进行 2 轮自适应跨步 OKLab 边缘感知滤波，扫除 JPEG 块噪与皮毛花点；同时加强 SLIC 色彩聚类色度权重 (1.85×)，保持 #03 虎斑锐利同时避免 #04 白猫颈部串入粉橘。",
      "【网页对比全系改用 2.5D 立体豆视图 + 高清局部特写】全面下线网页展示中的所有平铺色块图，第 3 列展示真机 2.5D 立体豆全屏工作台，第 4 列直出真机 1:1 无损裁切高清特写（清晰可见 1:3 中心熔孔、左上高光、豆间阴影与双线板缝）。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（2.5D 立体豆全屏 + 高清 1:1 熔孔细节特写）",
        "tag": "#01 · 2.5D 立体豆特写 / 锐利白猫剪影",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 传统平铺色块 · 猫背与纸箱交界带混色灰边)",
        "afterImg": "assets/v1.4.1/v141_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.1 真机 2.5D 立体豆工作台 · 边缘众数零灰边)",
        "altAfterImg": "assets/v1.4.1/v141_01_crop_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 1:3 熔孔/高光/远近双瞳纤毫毕现)",
        "note": "通过双峰轮廓众数采样砍掉白猫背脊与纸箱交界的模糊过渡带，并配合 2.5D 半透空心立体豆与 1:1 高清特写裁图，网页端无需手动放大即可直观对比立体豆工艺质感与锐利轮廓。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（双轮双边净噪 + 异形抠图 2.5D 立体豆）",
        "tag": "#02 · 纸箱立体质感 / 2.5D 高清特写",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 纸箱质感偏碎)",
        "afterImg": "assets/v1.4.1/v141_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.1 2.5D 立体豆工作台 · 轮廓清晰)",
        "altAfterImg": "assets/v1.4.1/v141_02_full_box_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 颗粒分明质感拉满)",
        "note": "第 3 列保持真机全屏立体豆视角，第 4 列以真机高清局部特写直观呈现纸箱印纹、黄色提手、白猫毛发边界与双眼立体结构。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（Gerstner SLIC 超像素抽象 × 2.5D 立体豆）",
        "tag": "#03 · SLIC 超像素贴边 / 虎斑明晰",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 块面细节略碎)",
        "afterImg": "assets/v1.4.1/v141_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.1 超像素贴边抽象 + 2.5D 立体豆)",
        "altAfterImg": "assets/v1.4.1/v141_03_slic_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 SLIC 超像素 2.5D 立体豆高清特写 · 虎斑鼻梁圆瞳绝美)",
        "note": "Gerstner SLIC 超像素抽象搭配 2.5D 立体豆高清特写，橘白猫额头虎斑、粉嫩鼻头与带 H1 角膜高光的深邃双瞳一目了然。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（双轮双边扫除床单噪点 × 2.5D 立体豆特写）",
        "tag": "#04 · 纯净白猫轮廓 / 皇室蓝床单",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块 · 床单略显散碎)",
        "afterImg": "assets/v1.4.1/v141_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.1 双轮 OKLab 双边 + 2.5D 立体豆)",
        "altAfterImg": "assets/v1.4.1/v141_04_blue_bed_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 纯白身躯与粉耳 2×2 圆瞳)",
        "note": "双轮自适应 OKLab 滤波结合双峰边缘采样，白猫背脊与皇室蓝床单对角条纹干干净净、白净无串色，搭配对称 2×2 珠光圆瞳在 2.5D 立体豆视角下效果出众。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗灰锁 × 2.5D 玻璃球猫眼特写）",
        "tag": "#05 · 暗灰锁护航 / 三阶猫眼特写",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块)",
        "afterImg": "assets/v1.4.1/v141_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.1 2.5D 立体豆工作台)",
        "altAfterImg": "assets/v1.4.1/v141_05_calico_closeup.png",
        "altAfterLabel": "更新后 (v1.4.1 2.5D 立体豆高清特写 · 三阶雾灰绿虹膜猫眼清晰逼真)",
        "note": "高清特写清晰展示黑面具暗中性灰层次、额头白字笔画与左右杏仁三阶雾灰绿虹膜玻璃球猫眼在 2.5D 立体豆上的还原质感。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁白猫 · 2.5D 立体豆特写",
        "img": "assets/v1.4.1/v141_01_crop_box_closeup.png"
      },
      {
        "code": "S02",
        "title": "#01b 异形抠图 H5 描边 · 立体豆特写",
        "img": "assets/v1.4.1/v141_01b_cutout_closeup.png"
      },
      {
        "code": "S03",
        "title": "#02 完整纸箱白猫 · 立体豆特写",
        "img": "assets/v1.4.1/v141_02_full_box_closeup.png"
      },
      {
        "code": "S04",
        "title": "#03 橘白猫 SLIC · 立体豆特写",
        "img": "assets/v1.4.1/v141_03_slic_closeup.png"
      },
      {
        "code": "S05",
        "title": "#04 蓝床单白猫 · 立体豆特写",
        "img": "assets/v1.4.1/v141_04_blue_bed_closeup.png"
      },
      {
        "code": "S06",
        "title": "#05 三花黑面具 · 立体豆特写",
        "img": "assets/v1.4.1/v141_05_calico_closeup.png"
      }
    ]
  },
  {
    "id": "v1.4.0",
    "version": "v1.4.0",
    "build": 15,
    "date": "2026-12-01 22:25",
    "title": "v1.4.0 · 开源顶尖算法融合与 2.5D 立体豆工艺级视效升级（OKLab + CIEDE2000 双阶量化 / Gerstner SLIC 超像素抽象 / 2.5D 半透空心柱豆 / 粘性标尺）",
    "commit": "tag v1.4.0",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.4.0",
    "apkInfo": "豆绘工坊 v1.4.0 (Build 15) · Release APK (4,460,513 bytes · SHA256 0d797e3d537382db968f21d81b334a102579b166e607dc71873183c2784ca998)",
    "pdfUrl": "",
    "directions": [
      "深度横向拆解 GitHub 14 个高星拼豆与像素化开源项目（sedthh/pyxelate、Zippland/perler-beads、harry75369/Resample、zwhy149/bead-grid-studio、a31521424/pixel-to-beads、umbra-w/Beadify、LunarXuan/Pindo、gametorch/image_to_pixel_art_wasm 等），将经源码验证有效的核心算法整合并修正开源原仓缺陷。",
      "【双阶感知量化与暗灰描边锁 (OklabQuantizer)】融合 Björn Ottosson 精确 OKLab（1.35× 亮度加权 + Top-24 快速筛）与全参数 CIEDE2000 精排；引入 zwhy149 暗中性灰锁（杜绝深黑/炭灰轮廓串色）及 a31521424 高光反黄偏置（保护白毛与高光不泛柠檬黄），并支持方差门控蛇形扫描 OKLab Atkinson 75% 柔光抖动（可选开关）。",
      "【三档专业像素抽象引擎 (ConvertStyle)】新增『写真双边精修（自适应步长 OKLab 双边滤波）』『超像素贴边抽象（Gerstner SIGGRAPH/NPAR 2012 耦合 SLIC，修正原仓 sigma=0 与眼眶坍缩缺陷）』『动漫锐利众数（4-bit 显著性暗度加权投票 + ≥0.78 斜线连续性保护）』。",
      "【色相锚点调色盘精简与形态去噪 (BeadGridRefiner + ColorPhotoEnhancer)】limitColors 保留最多 3 个色相差异显著的主色锚点（14× 权重）并施加 6× 有彩/中性跨栏惩罚；孤立噪点清理加入 umbra-w 8-邻域斜线笔画保护与 LunarXuan ΔL>=42 高对比高光保护。",
      "【2.5D 半透空心立体豆工艺级画布 + 粘性标尺】参考 bead-grid-studio 工艺级画布，默认升级为半透环形+1:3 中心熔孔+左上高光+豆间环境光遮蔽投影的『立体豆』视图（支持顶部『立体豆/色块图』一键秒切）；新增视口钳位粘性标尺、10×10 高对比双线拼板缝与 WCAG 2.1 精确反转色号文字。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（2.5D 立体豆工艺视图 + 烫豆质感跃迁）",
        "tag": "#01 · 2.5D 立体豆默认视图 / 零绿斑洁净墙面",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.3 传统平铺色块 · 右上偶见杂斑)",
        "afterImg": "assets/v1.4.0/v140_01_crop_box_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆视图 · 逼真熔孔手感与双立体猫眼)",
        "altAfterImg": "assets/v1.4.0/v140_01_crop_box_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆成品预览 · OKLab 双边平滑无杂点)",
        "note": "在严格延续 v1.3.3 双眼形态（远眼 3 格弯瞳、近眼 2×2 带 H1 高光）的前提下，网页对照全程采用 2.5D 半透空心立体豆视图与烫豆成品预览；右上纸箱背景经过自适应步长 OKLab 双边滤波与去绿保护后杂斑显著消退。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（异形抠图 2.5D 描边 + 成品实烫对比）",
        "tag": "#02 · 异形抠图立体豆 / 全景 OKLab 双边",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺网格 · 纸箱质感偏碎)",
        "afterImg": "assets/v1.4.0/v140_02_full_box_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆 + OKLab+CIEDE2000 纸箱层次立体)",
        "altAfterImg": "assets/v1.4.0/v140_01b_cutout_grid.png",
        "altAfterLabel": "同步验证 (#01b 异形抠图 H5 描边 · 2.5D 立体豆挂件效果)",
        "note": "通过 OKLab Top-24 + CIEDE2000 双阶感知量化、6× 中性暗灰跨栏阻断及 14× 色相锚点保护，完整保留白猫纯白毛发、黄红提手色与纸箱暗棕印刷纹理；异形抠图模式在 2.5D 立体豆视角下直接呈现成品挂件质感。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（写真双边精修 vs Gerstner SLIC 超像素抽象）",
        "tag": "#03 · SLIC 超像素贴边抽象 / 暖橘鼻梁零白斑",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 网格采样 · 块面细节略碎)",
        "afterImg": "assets/v1.4.0/v140_03_slic_grid.png",
        "afterLabel": "更新后 (v1.4.0 超像素贴边抽象 + 2.5D 立体豆 · 虎斑眉纹与粉鼻干净锐利)",
        "altAfterImg": "assets/v1.4.0/v140_03_orange_cat_grid.png",
        "altAfterLabel": "更新后 (v1.4.0 写真双边精修模式 · 渐变柔滑顺畅)",
        "note": "新增 Gerstner NPAR 2012 耦合 SLIC 超像素抽象引擎（eyeBoost 4× 刚度锁定眼眶不形变），把橘猫额头虎斑、鼻梁白纹与粉鼻归拢为利落贴合轮廓的块面，同时『写真双边精修』继续保留细腻写实毛发光影，满足不同手作风格偏好。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（超像素贴边抽象大幅消除床单与白毛花噪点）",
        "tag": "#04 · SLIC 干净块面 / 床单条纹不糊不碎",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 网格平均 · 蓝床单与白猫腹影略显零碎)",
        "afterImg": "assets/v1.4.0/v140_04_blue_bed_grid.png",
        "afterLabel": "更新后 (v1.4.0 超像素贴边抽象 + 2.5D 立体豆 · 轮廓利落清透)",
        "altAfterImg": "assets/v1.4.0/v140_04_blue_bed_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆预览 · 耳尖粉橘与蓝白对比极佳)",
        "note": "在低密度全景白猫图上启用『超像素贴边抽象』，白猫背部高光与腹部灰影归并得干净通透、蓝床单斜纹线条凝练不散碎，同时严格维持 2×2 对称珠光圆瞳与无厚眼框的清透风格。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（OKLab 暗灰锁 + 2.5D 玻璃球三阶猫眼）",
        "tag": "#05 · 暗中性灰锁 / 2.5D 立体猫眼灵魂拉满",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.3 平铺色块)",
        "afterImg": "assets/v1.4.0/v140_05_calico_grid.png",
        "afterLabel": "更新后 (v1.4.0 2.5D 立体豆 · 暗灰锁守护黑面具与杏仁猫眼)",
        "altAfterImg": "assets/v1.4.0/v140_05_calico_baked.png",
        "altAfterLabel": "更新后 (v1.4.0 72% 烫豆预览 · 双眼呼应清晰传神)",
        "note": "融合 zwhy149 暗中性灰锁（okL<0.55 且 okC<0.030 不串入有彩泥色）与 umbra-w 8-邻域斜线孤点保护，黑面具深灰层次、『干嘛』白字笔画与左右杏仁三阶雾灰绿虹膜猫眼在 2.5D 立体豆视图下质感全面跃升。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 2.5D 立体豆默认工作台",
        "img": "assets/v1.4.0/v140_01_crop_box_grid.png"
      },
      {
        "code": "S02",
        "title": "#01 紧裁纸箱白猫 · 72% 烫豆成品预览",
        "img": "assets/v1.4.0/v140_01_crop_box_baked.png"
      },
      {
        "code": "S03",
        "title": "#01b 异形抠图 H5 描边 · 立体豆挂件",
        "img": "assets/v1.4.0/v140_01b_cutout_grid.png"
      },
      {
        "code": "S04",
        "title": "#02 完整纸箱白猫 · 2.5D 立体豆全景",
        "img": "assets/v1.4.0/v140_02_full_box_grid.png"
      },
      {
        "code": "S05",
        "title": "#03 大头橘白猫 · SLIC 超像素抽象",
        "img": "assets/v1.4.0/v140_03_slic_grid.png"
      },
      {
        "code": "S06",
        "title": "#03 大头橘白猫 · 写真双边精修 72% 烫豆",
        "img": "assets/v1.4.0/v140_03_orange_cat_baked.png"
      },
      {
        "code": "S07",
        "title": "#04 蓝床单白猫 · SLIC 超像素块面",
        "img": "assets/v1.4.0/v140_04_blue_bed_grid.png"
      },
      {
        "code": "S08",
        "title": "#05 三花黑面具猫 · 暗灰锁 + 2.5D 猫眼",
        "img": "assets/v1.4.0/v140_05_calico_grid.png"
      }
    ]
  },
  {
    "id": "v1.3.3",
    "version": "v1.3.3",
    "build": 14,
    "date": "2026-12-01 21:39",
    "title": "v1.3.3 · 写实像素级五官与眼部渲染引擎全面重构（远眼立体塑形 / 低密高光复活 / 腮部白斑根治 / 零厚眼框 / 三花雾灰绿三阶渐层猫眼）",
    "commit": "tag v1.3.3",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.3",
    "apkInfo": "豆绘工坊 v1.3.3 (Build 14) · Release APK (4,427,741 bytes · SHA256 c1255dd13ad23bcc06975567a86d61e6430b045513485c5ee5594b26d7f4ae50)",
    "pdfUrl": "",
    "directions": [
      "#01 远眼杜绝 1×1 孤点（stampProfileCompactEye）：废除 rx<0.78 强制压成单像素点的退化分支，改为依据子像素覆盖度与真实暗度选出 2~3 格连贯黑瞳 + 柔化内角过渡，近眼保持 H1 高光与柔和眼睑托底，远眼立体饱满且无误塞白点。",
      "#02 低密度近眼高光复活：解除 max(rx,ry)>=0.90 的生硬门槛，只要近侧主眼检测到真实角膜反光核即可在 2×2 瞳孔左上角稳定点亮 H1 高光并用柔和灰棕微影托起反光层次；远眼同步升级为连贯 2 格斜向微眼。",
      "#03 根治橘白猫腮部突兀白斑与鼻梁偏黄（ColorPhotoEnhancer + NativeBeadConverter）：升级保色相软肩曝光滚降（消除单通道 R 截断导致的暖桃变柠檬黄）、移除全局无保护 1.50× 暗部暴增、按边缘梯度门控低清反锐化（只锐化眼眶与强边界、不放大脸颊平缓渐变），并改为按实有占比保护色号以释放暖米色过渡槽位。",
      "#04 彻底去除「眼皮比眼睛大」的厚棕墨镜框（stampFrontalCompactEye）：移除 CellAccumulator.inLidRing 强行染棕与四面外扩 paintLid，改用 2×2 居中对称圆眼（3 格 H7 深瞳 + 1 格同向左上珠光高光），纯白脸颊直抵眼缘、眼睑比例完全忠于原图。",
      "#05 三花暗面具眼部从「纸片灰块」升级为「写实玻璃球三阶猫眼」（stampDarkMaskShadedEye + 控色度提亮）：基于真实照片提取虹膜真实色相并限制色度放大倍率（杜绝苔绿溢出），以杏仁弧度眼眶 + 上睑阴影 H5 / 中阶雾灰绿 M15 / 下外弧微光 M2-H23 三阶渐层虹膜 + 圆润黑瞳 + 双眼对称 H1 角膜高光重塑灵动猫眼，同时完整保留金棕眉毛与暖橘脸颊。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（远眼立体塑形告别单像素点）",
        "tag": "#01 · 远眼 3 格立体弯瞳 / 近眼高光",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 右上远眼缩成 1×1 孤黑点像黑痣)",
        "afterImg": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 远眼 3 格倾斜立体暗瞳 + 近眼 2×2 H1 高光)",
        "altAfterImg": "assets/v1.3.3/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (v1.3.3 异形抠图 · 洁净白猫贴纸同样具备双立体猫眼)",
        "note": "直击 #01『另外一只眼就一个像素点不太好』反馈：在 52×29 画幅下将远侧透视小眼重构为贴合真实倾斜走向的 3 格弯瞳与内角柔影，既保持与近眼主次有别（无多余白点），又彻底摆脱单像素孤点观感；异形抠图模式同步验证干净无粘连。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低密度近眼高光复活）",
        "tag": "#02 · 近眼 H1 高光复活 / 远眼成对",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.2/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 2×2 纯黑死眼无高光、远眼单像素点)",
        "afterImg": "assets/v1.3.3/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 近眼 2×2 恢复左上 H1 高光 + 远眼 2 格斜瞳)",
        "altAfterImg": "assets/v1.3.3/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 远景白猫眼神灵动有神)",
        "note": "直击 #02『眼睛没高光也不好看』痛点：解除过高的 0.90 半径高光门限后，近侧 2×2 主眼立即点亮纯净 H1 眼神光，并以柔和浅棕微影轻托左上高光边缘防止与白毛融化；同时远眼从 1 格黑点升级为利落 2 格斜向小眼。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（根治右腮白斑与鼻梁泛黄）",
        "tag": "#03 · 顺滑暖橘渐变 / 零腮部白斑",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.2/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 右腮突兀淡粉白斑 + 鼻梁过曝偏柠檬黄)",
        "afterImg": "assets/v1.3.3/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 右腮暖橘顺滑过渡 + 圆润高光双瞳)",
        "altAfterImg": "assets/v1.3.3/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 面部光影自然柔和无断层)",
        "note": "根治 #03『脸上一块白斑很违和』：定位到三大叠加根因——正常曝光图被 1.14× 硬拉并截断 R 通道、低清全局 0.55 反锐化放大了腮部微弱明暗梯度、以及未出现的 H1/H5/H16 强占 16 色配额挤掉暖米过渡色。三管齐下修复后，右腮与鼻梁恢复柔和自然的暖橘奶油过渡，同时保留广受好评的圆润高光大眼。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（卸除厚重棕框还原清透白猫眼）",
        "tag": "#04 · 零厚眼框 / 对称 2×2 珠光瞳",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.2/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 上下左右 6 格厚棕框比眼睛还大像戴墨镜)",
        "afterImg": "assets/v1.3.3/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 纯白脸颊直衔对称 2×2 珠光圆眼)",
        "altAfterImg": "assets/v1.3.3/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 清爽还原原图白猫灵气)",
        "note": "彻底治愈 #04『眼皮比眼睛大、完全不符合原图风格』：全面移除外扩 4 向厚棕描框与白毛眼眶强染色，直接在纯白脸部雕刻两只同行对称的 2×2 紧凑圆瞳（3 格深黑 H7 + 左上柔和银灰微光），鼻梁保留清晰 2 列白毛，完美还原原图清新素净的白猫神态。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（写实三阶雾灰绿渐层猫眼）",
        "tag": "#05 · 雾灰绿三阶虹膜 + 圆瞳 + 双高光",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.2/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.2 · 死板扁平 H23 灰方块 + 黑砖瞳无眼神)",
        "afterImg": "assets/v1.3.3/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.3 色号图 · 杏仁弧度三阶雾灰绿虹膜 + 圆润黑瞳 + 双 H1 高光)",
        "altAfterImg": "assets/v1.3.3/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.3 成品预览 · 玻璃球立体猫眼灵魂拉满)",
        "note": "对 #05 进行了彻底的像素级写实重做：废除旧版僵硬平涂灰块与矩形黑柱，改为贴合原图真实大眼比例的杏仁弧度眼眶，用控色度提亮提取真实雾灰绿低饱和虹膜阶梯（上睑阴影 H5 -> 中阶雾绿 M15 -> 下外弧微光 M2/H23），包裹对称圆润黑瞳并点亮左上 H1 角膜高光与过渡柔光，上方金棕眉毛与两侧橘白花纹完整保留。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 远眼 3 格弯瞳 / 近眼高光 (52×29)",
        "img": "assets/v1.3.3/after_crop_box_cat_fusion_grid.png"
      },
      {
        "code": "S02",
        "title": "#02 完整纸箱白猫 · 近眼 H1 高光复活 (52×51)",
        "img": "assets/v1.3.3/after_full_box_cat_grid.png"
      },
      {
        "code": "S03",
        "title": "#03 大头橘白猫 · 顺滑暖橘无白斑 + 圆瞳 (52×51)",
        "img": "assets/v1.3.3/after_orange_cat_grid.png"
      },
      {
        "code": "S04",
        "title": "#04 蓝床单白猫 · 零厚眼框对称珠光眼 (52×42)",
        "img": "assets/v1.3.3/after_blue_bed_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#05 三花黑面具猫 · 写实三阶雾灰绿玻璃猫眼 (52×44)",
        "img": "assets/v1.3.3/after_calico_cat_grid.png"
      }
    ],
    "pros": [
      "5 大真实案例全部经由纯 JVM 像素端到端测试（RealPhotoEyeRegressionTest）与 Android 模拟器 Release APK 实跑双重闭环验证（zero crashes），所有交付对比图均为真机渲染截图。",
      "全面消灭五大核心痛点：#01 远眼告别 1×1 孤点；#02 近眼高光复活；#03 腮部白斑与鼻梁泛黄彻底消失；#04 厚重棕框墨镜彻底卸除；#05 从纸片灰块跃升为极具灵魂的三阶渐层玻璃球猫眼。",
      "全程严格遵守 AGENTS.md 模块化规范，新增 5 图端到端回归单测防止未来改动回退任何眼部或肤色指标。"
    ],
    "cons": [
      "客观细节自检：#04 蓝床单白猫在右眼左下角（row 15, col 43）仍保留 1 格来自原图眼窝微影的自然浅暖灰豆，整体已远胜 v1.3.2 的 12 格厚棕框，但极近距离放大下左右眼下缘像素并非绝对镜像。",
      "#02 完整纸箱白猫因画幅拉远、头部仅占 ~8×7 格，远侧小眼在物理 52 格网格上只能以 2 格斜向呈现，若需更高精细度可切换至 64~72 格高密规格。"
    ]
  },
  {
    "id": "v1.3.2",
    "version": "v1.3.2",
    "build": 13,
    "date": "2026-11-29 17:38",
    "title": "v1.3.2 · 五大用例眼部解剖与低采样保真专项精修（单双高光区分 / 去眼形粘连 / 圆瞳复归 / 完整暖棕眶 / 三花双黑面具三层眼）",
    "commit": "tag v1.3.2",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.2",
    "apkInfo": "豆绘工坊 v1.3.2 (Build 13) · Release APK (4,427,745 bytes · SHA256 fa28097131f55e07274ec67c001790ef6263d6e261f3909151893fe0588b9a22)",
    "pdfUrl": "",
    "directions": [
      "#01 远近主次高光物理区分：仅对严格位于 dn<=0.68 椭圆内芯的反光核（has_inner_glint）保留主眼左上 H1 高光并用黑像素包裹，远眼保持干爽无误塞白点；同步保留异形抠图洁净白猫输出。",
      "#02 低像素分布眼形抗粘连（clearStrayPupilBlack）：清扫紧贴 2×2 / 2×1 瞳孔外缘被量化误吸的深黑孤格，根除 v1.3.1 低采样下左/右眼畸变成 L 形钩或弯条的问题。",
      "#03 回归圆润瞳孔 + 上下眼皮光影轮廓：弃用 v1.3.1 偏扁圆环，恢复 v1.3.0 饱满圆瞳（wRad=min(3.2,rx*0.90), hRad=min(3.1,ry*0.88), dn<=0.94）与左上 H1 高光，并叠加上眼皮暖棕折痕与下眼睑柔和阴影。",
      "#04 白猫完整暖棕眼周包边：在 finishStudioEnhance 保护 eyeSocket 不被白猫提亮算法漂白，并于 CellAccumulator 内保真采样暖棕眼睑色，围绕第 14 行对称双黑瞳补全上睑、眼角与下缘暖棕包边。",
      "#05 暗黑面具双目三层信息全保真（detectDarkMaskEyePair + Retinex 眼白提亮）：检测三花暗毛面具内的左右双眼，对 118..172 亮度眼白局部提亮、抑制深黑误吸，稳稳输出『黑色瞳孔（H7）+ 米白色类棕灰眼白（H23）+ 黑色眼皮描边（H7）』。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（远近眼高光精准区分）",
        "tag": "#01 · 主眼内芯高光 / 远眼无杂白点",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.1/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 一只眼高光表现失衡或远近眼区分不稳)",
        "afterImg": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.2 原图融合色号图 · 主眼 2×2 含 H1 高光 / 远眼 2×1 干爽无白点)",
        "altAfterImg": "assets/v1.3.2/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (v1.3.2 异形抠图 · 洁净白猫 + 主眼高光位置准确)",
        "note": "解决 #01『一只眼睛有高光一只没有』反馈里的异常外溢：通过严格限制内芯反光核（dn<=0.68 椭圆内）触发条件，只在清晰受光的近侧主眼（2×2）右上/左上留出被黑瞳包围的 H1 聚光点，远侧小眼（2×1）遵循原图光影保持纯黑利落；同时验证异形抠底切换同样干净无纸箱粘连。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低密度下眼形去粘连重构）",
        "tag": "#02 · 端正 2×2 / 2×1 猫眼形",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.1/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 邻格深色粘连造成眼形变形成弯钩/L形)",
        "afterImg": "assets/v1.3.2/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 近眼方整 2×2 + 远眼利落 2×1 零粘连)",
        "altAfterImg": "assets/v1.3.2/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 全景构图眼神聚焦不跑偏)",
        "note": "精准治愈 #02『眼睛脱离正常形状』问题：新增 clearStrayPupilBlack 清除紧邻瞳孔边缘、因下采样混色落入深黑的孤立噪声格，防止 2×2 与 2×1 瞳孔在 52×51 低密度画布上粘连拉伸成 L 形或蚯蚓条，远近两眼均回到正常的立体猫眼形态。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（恢复圆瞳高光 + 上下眼皮阴影）",
        "tag": "#03 · 圆润 H7/H1 大眼 + 眼睑柔影",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.1/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 扁平圆环致瞳孔灵动感退化)",
        "afterImg": "assets/v1.3.2/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 饱满圆润 H7 黑瞳 + 左上 H1 高光 + 上下眼皮阴影)",
        "altAfterImg": "assets/v1.3.2/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 粉鼻橘毛与眼窝层次自然立体)",
        "note": "响应 #03 对 v1.3.0 圆瞳设计的好评：回退 v1.3.1 过于生硬的椭圆环参数，重新采用圆润通透的大瞳孔结构（wRad=min(3.2,rx*0.90), hRad=min(3.1,ry*0.88), dn<=0.94）配左上角单格 H1 高光，并在上眼皮描出暖棕弧度折痕、下眼睑保留低明度软阴影。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（对称横瞳 + 完整暖棕眼周勾勒）",
        "tag": "#04 · 同行对称黑瞳 + 闭合暖棕眶",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.1/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 眼周棕色勾勒残缺/上下衔接断层)",
        "afterImg": "assets/v1.3.2/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 第 14 行对称 2×1 黑瞳 + 完整暖棕上下眼周勾勒)",
        "altAfterImg": "assets/v1.3.2/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 白毛提亮不再冲刷暖棕眼框)",
        "note": "面向 #04『棕色没有勾勒完整』完成全链路贯通：一方面让 finishStudioEnhance 在白猫提亮时绕开 eyeSocket 区域保护真皮暖棕色度，另一方面在 CellAccumulator 按眼眶优先级采样并从 subPal 中补全左右眼两侧眼角、上眼睑拱桥与下眼睑暖棕闭合轮廓。客观不足：纯白脸颊衬托下上下全圈暖棕偏稳重略显厚实（轻微“戴镜感”），后续可进一步淡化下睑饱和度。"
      },
      {
        "code": "05",
        "title": "三花黑面具猫（梗图） · 52×44 格（双眼三层解剖细节复活）",
        "tag": "#05 · 双眼黑瞳 + H23 米白眼白 + H7 眼皮描边",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.1/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.1 · 暗斑侧眼白/瞳孔/描边全部被黑毛吞噬)",
        "afterImg": "assets/v1.3.2/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.2 色号图 · 左右双目均呈现 H7 黑瞳 + H23 米白眼白 + H7 眼皮描边)",
        "altAfterImg": "assets/v1.3.2/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.2 成品预览 · 左右眼神呼应完整辨识度大幅提升)",
        "note": "攻克 #05 最棘手的暗毛面具信息吞噬：在 NativeBeadConverter 引入 detectDarkMaskEyePair 识别左右黑色/深棕面具内的双目中心，针对 118..172 亮度区间执行 Retinex 眼白提亮并阻止低密度网格的深色吞并，最终用 riceScleraCode（H23 米白类棕灰眼白）包裹黑瞳（H7）并在外缘勾出一圈 1 格 H7 黑色眼皮描边。客观不足：左眼黑瞳实际输出宽度约 1 列，略窄于右眼的 2×2，对称宽度仍可在下版继续对齐。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "#01 紧裁纸箱白猫 · 主眼高光 / 远眼纯净 (52×29)",
        "img": "assets/v1.3.2/after_crop_box_cat_fusion_grid.png"
      },
      {
        "code": "S02",
        "title": "#02 完整纸箱白猫 · 消除粘连恢复猫眼形 (52×51)",
        "img": "assets/v1.3.2/after_full_box_cat_grid.png"
      },
      {
        "code": "S03",
        "title": "#03 大头橘白猫 · 圆润瞳孔 + 眼皮暖棕阴影 (52×51)",
        "img": "assets/v1.3.2/after_orange_cat_grid.png"
      },
      {
        "code": "S04",
        "title": "#04 蓝床单白猫 · 对称黑瞳 + 完整暖棕眶 (52×42)",
        "img": "assets/v1.3.2/after_blue_bed_cat_grid.png"
      },
      {
        "code": "S05",
        "title": "#05 三花黑面具猫 · 双眼 H7 黑瞳 + H23 米白眼白 + H7 描边 (52×44)",
        "img": "assets/v1.3.2/after_calico_cat_grid.png"
      }
    ],
    "pros": [
      "五个编号痛点案例全部在真机/模拟器实跑端到端闭环验证（zero crashes），所有对比图均为 APK 实际屏幕截图，不存在离线脚本替身。",
      "#01 远近眼高光不再混为一谈，主眼 2×2 保留干净被包围的 H1 反光而远眼干爽自然；#02 彻底告别 L 形/蚯蚓条畸变；#03 回归广受认可的圆润黑瞳并兼具上睑折痕与下睑阴影。",
      "#04 解决了纯白猫提亮漂白暖棕眼周的冲突，实现上下眼角完整暖棕包边；#05 在黑花斑暗面具上成功还原了『黑色瞳孔 + H23 米白色类棕灰眼白 + H7 黑色眼皮描边』三层结构，双目均不再丢失成黑洞。"
    ],
    "cons": [
      "客观细节不足（已严格自检实图）：#05 三花猫左眼黑瞳实际输出宽度约 1 列，相比右眼的 2×2 偏瘦一些，左右瞳孔面积完全对称度还有微调空间。",
      "#04 蓝床单白猫为了保证棕色眼眶不破断，在纯白脸部衬托下的上下全包暖棕稍显厚实，近看有一丝类似『小眼镜框』的视觉分量；后续可通过适当减薄下睑权重进一步自然化。"
    ]
  },
  {
    "id": "v1.3.1",
    "version": "v1.3.1",
    "build": 12,
    "date": "2026-11-29 01:48",
    "title": "椭圆杏仁眼睑阴影 · 低像素成对对称瞳 · 低清反糊锐化",
    "commit": "tag v1.3.1",
    "releaseUrl": "https://github.com/LEFTX1/pindou-studio/releases/tag/v1.3.1",
    "apkInfo": "4,427,745 bytes · SHA-256 6e679b22...b83a2f · Release Verified",
    "pdfUrl": "",
    "directions": [
      "眼部解剖轮廓重构（#03 大头橘白猫痛点）：修正白色宠物判定以排除橘猫与深色斑猫，消除眼周漂白与平面褐块；基于局部前 26% 暗部保留上下眼皮阴影，并按横纵比例铺设椭圆杏仁瞳与顶部 H1 高光。",
      "低像素比例成对规整（#02 纸箱白猫 & #04 蓝床单白猫痛点）：缩小眼区面积下限、放开高分图短边 360px 以下两倍上采样检测并加强四象限亮环防误判；新增正脸双眸对齐算法统一同行格宽并抹除溢出褐糊点。",
      "极低清输入自适应锐化降糊（#05 三花梗图猫痛点）：当每格平均源像素不足 4.2px 时切换双边反锐化掩模并大幅减弱大核 Kuwahara 与 MRF 平滑，锁住五官、花斑与小眼虹膜轮廓。"
    ],
    "comparisons": [
      {
        "code": "01",
        "title": "紧裁纸箱白猫 · 52×29 格（回归稳态校验）",
        "tag": "回归稳态校验",
        "refImg": "assets/v1.3.0/ref_crop_box_cat.png",
        "beforeImg": "assets/v1.3.0/after_crop_box_cat_fusion_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 原图精修保背景 + H1 高光眼)",
        "afterImg": "assets/v1.3.1/after_crop_box_cat_fusion_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 完整纸箱背景 + 干净双眼)",
        "altAfterImg": "assets/v1.3.1/after_crop_purecat_grid.png",
        "altAfterLabel": "更新后 (可选：异形抠图 + 深度去底纯猫贴纸)",
        "note": "纸箱与瓷砖背景保留及异形纯猫贴纸模式保持同样利落干净，两套输出均无褐色泥污与断裂。"
      },
      {
        "code": "02",
        "title": "完整纸箱白猫 · 52×51 格（低像素分布小眼重塑）",
        "tag": "低分双瞳稳定",
        "refImg": "assets/v1.3.0/ref_box_cat_full.png",
        "beforeImg": "assets/v1.3.0/after_full_box_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 低像素比下远眼退化、近眼呈 L 形高光缺口)",
        "afterImg": "assets/v1.3.1/after_full_box_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 1×2 远侧弯瞳 + 2×2 完整近瞳)",
        "altAfterImg": "assets/v1.3.1/after_full_box_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "全景构图中猫头占格极小，v1.3.1 避免在 2×2 小瞳孔里强抠白角造成缺角「L形」，并以中性 H5 深灰替代粘连红棕斑，神态完整利落。"
      },
      {
        "code": "03",
        "title": "大头橘白猫实拍 · 52×51 格（椭圆杏仁眼 + 上下眼皮阴影）",
        "tag": "椭圆眼型 & 眼睑阴影",
        "refImg": "assets/v1.3.0/ref_orange_cat.png",
        "beforeImg": "assets/v1.3.0/after_orange_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 纯圆黑球瞳 + 眼周漂白平褐)",
        "afterImg": "assets/v1.3.1/after_orange_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 椭圆瞳 + H5/H6 上下眼睑立体阴影)",
        "altAfterImg": "assets/v1.3.1/after_orange_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "修正橘猫误走白猫漂白链路后，眼眶上方与下方真实还原 H5/H6 深棕与暖褐眼皮阴影，黑瞳呈椭圆杏仁形且自然衔接口角亮弧与眉额橘白条纹。"
      },
      {
        "code": "04",
        "title": "蓝床单白猫 · 52×42 格（左右双眸对称对齐）",
        "tag": "对称双瞳对齐",
        "refImg": "assets/v1.3.0/ref_blue_bed_cat.png",
        "beforeImg": "assets/v1.3.0/after_blue_bed_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 左眼 1×2 淡灰、右眼 2×2 纯黑严重不对称)",
        "afterImg": "assets/v1.3.1/after_blue_bed_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 同行等宽 2×1 黑瞳 + 白毛通透)",
        "altAfterImg": "assets/v1.3.1/after_blue_bed_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "正脸成对规整模块将原本一灰一黑、一大一小的双眼拉平到第 14 行并统一成对称 2×1 纯黑瞳，同时腹部反光灰影减淡使纯白质感更好。"
      },
      {
        "code": "05",
        "title": "三花梗图猫 · 52×44 格（130×110 低清防糊抗乱码）",
        "tag": "低清锐化防糊",
        "refImg": "assets/v1.3.0/ref_calico_cat.png",
        "beforeImg": "assets/v1.3.0/after_calico_cat_grid.png",
        "beforeLabel": "更新前 (v1.3.0 · 大核平滑过度糊成马赛克泥块)",
        "afterImg": "assets/v1.3.1/after_calico_cat_grid.png",
        "afterLabel": "更新后 (v1.3.1 色号图 · 低清反糊锐化 · 右眼虹膜与鼻嘴分明)",
        "altAfterImg": "assets/v1.3.1/after_calico_cat_baked.png",
        "altAfterLabel": "更新后 (v1.3.1 · 热熨融豆成品预览)",
        "note": "针对 130×110 超低清源图启用双边反锐化后，鼻子三角、嘴角、胡须桥以及右眼黑色花斑内的棕褐眼睑弧与灰色虹膜轮廓清晰显现，不再糊成一团。"
      }
    ],
    "showcase": [
      {
        "code": "S01",
        "title": "紧裁纸箱白猫 · 融豆成品",
        "img": "assets/v1.3.1/after_crop_box_cat_fusion_baked.png"
      },
      {
        "code": "S02",
        "title": "完整纸箱白猫 · 融豆成品",
        "img": "assets/v1.3.1/after_full_box_cat_baked.png"
      },
      {
        "code": "S03",
        "title": "橘白猫椭圆眼眶 · 融豆成品",
        "img": "assets/v1.3.1/after_orange_cat_baked.png"
      },
      {
        "code": "S04",
        "title": "蓝床单白猫对称眼 · 融豆成品",
        "img": "assets/v1.3.1/after_blue_bed_cat_baked.png"
      },
      {
        "code": "S05",
        "title": "三花低清防糊 · 融豆成品",
        "img": "assets/v1.3.1/after_calico_cat_baked.png"
      }
    ],
    "pros": [
      "案例 #03（大头橘白猫）立体感脱胎换骨：上下眼皮阴影、褐棕眼眶弧线与椭圆瞳孔层次分明，彻底告别平面圆球黑瞳与发白橘毛。",
      "案例 #02（完整纸箱白猫）与案例 #04（蓝床单白猫）小像素比例眼部终于稳住：不再出现 1×2 淡灰对 2×2 纯黑的严重大小眼，也不会硬抠白点把 2×2 小眼劈成缺角 L 形。",
      "案例 #05（130×110 三花低清猫）防糊锐化效果极明显：花斑内的右眼眼眶、虹膜、粉棕鼻尖与口唇线全部立起来，且未触发任何花斑假眼误判。"
    ],
    "cons": [
      "极紧裁小图（案例 #01 434×246 原图精修）近侧 2×2 瞳孔为优先避免 L 形缺角而保留实心黑瞳，未强行点缀单格 H1 高光白（仅异形放大区或高格径有高光）。",
      "案例 #04（蓝床单白猫）右眼第 15 行贴近脸颊暗部影线，融豆视觉上右眼下方仍比左眼厚重约半格，中远景小脸格数物理极限仍存在。",
      "低清表情包（案例 #05 三花）头顶原始白色文字「干嘛……」会随低清防糊算法如实保留白色像素笔画，引擎不做无中生有的 AI 补全。"
    ]
  },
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
        "note": "对比极其直观：v1.2.7 将纸箱与磁砖全部挖空成透明格子，右眼退化成暗红棕方块；v1.3.0 默认完整还原纸箱与地面，且双眼点出干净的 H7+H1 眼神光。若用户就是想要悬浮贴纸，开启「深度去底」也能稳定只留净白猫。",
        "code": "01"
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
        "note": "同框全景对比下，v1.3.0 猫咪头部的白毛更通透，双眼对比度与辨识度显著高于 v1.2.6 原图融合版本。",
        "code": "02"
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
        "note": "大头近景下高分辨眼部检测非常稳定：两只圆瞳均准确呈黑丸形并在左上角自动点缀单格纯白 H1 高光，粉鼻头与橘白花纹过渡自然。",
        "code": "03"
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
        "note": "蓝床单强烈反光下猫肚皮灰影落在 H1/H2/H3 纯中性灰白梯；三花脸颊深黑斑点与花纹没有触发任何误点黑瞳。",
        "code": "04"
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
        "note": "顶栏、工具条与底部色号按钮在新增多个操作胶囊后依然单行利落、无截断变形。",
        "code": "05"
      }
    ],
    "showcase": [
      {
        "title": "低火候 7% (未熨原豆孔洞)",
        "img": "assets/v1.3.0/after_heat_low.png",
        "code": "S01"
      },
      {
        "title": "高火候 88% (平融质感)",
        "img": "assets/v1.3.0/after_heat_high.png",
        "code": "S02"
      },
      {
        "title": "背面胶带镜像模式",
        "img": "assets/v1.3.0/after_mirrored.png",
        "code": "S03"
      },
      {
        "title": "沉浸式跟拼 RLE 行播报",
        "img": "assets/v1.3.0/after_guided_rle.png",
        "code": "S04"
      },
      {
        "title": "单指连续滑涂",
        "img": "assets/v1.3.0/after_continuous_draw.png",
        "code": "S05"
      },
      {
        "title": "Tarjan 易断8处高亮",
        "img": "assets/v1.3.0/after_integrity_highlighted.png",
        "code": "S06"
      },
      {
        "title": "一键 H2 加固后 (8→4处)",
        "img": "assets/v1.3.0/after_integrity_reinforced.png",
        "code": "S07"
      },
      {
        "title": "CIEDE2000 缺豆平替",
        "img": "assets/v1.3.0/after_substitute_dialog.png",
        "code": "S08"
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
        "note": "该版本虽修好了真机排版挤压问题并能抠出白猫轮廓，但因默认走抠底且下采样后再识别眼部，用户实测反馈「背景都没了 而且眼睛也很丑」，直接驱动了 v1.3.0 全面重写。",
        "code": "01"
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
