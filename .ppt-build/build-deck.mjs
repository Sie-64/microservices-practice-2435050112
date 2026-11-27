import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import JSZip from "jszip";
import PptxGenJS from "pptxgenjs";

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const OUT_DIR = path.join(ROOT, "outputs");
const OUT_FILE = path.join(
  OUT_DIR,
  "智驾伴侣_期中项目汇报_周轩亦_2435050112_更新版.pptx",
);

const FONT = "Hiragino Sans GB";
const C = {
  bg: "EEF8FD",
  bgDeep: "E2F2FA",
  white: "FFFFFF",
  ink: "0B2846",
  inkSoft: "29485F",
  muted: "627A8D",
  blue: "2F7DBB",
  blueDeep: "1D5E8C",
  sky: "71B9E6",
  skyPale: "D7EDF8",
  teal: "2E97A3",
  line: "C4DEEB",
  amber: "D98B36",
  red: "B8584D",
};

const pptx = new PptxGenJS();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "智驾伴侣项目组";
pptx.company = "浙江工商大学";
pptx.subject = "智驾伴侣期中项目汇报";
pptx.title = "智驾伴侣（Smart Drive Companion）";
pptx.lang = "zh-CN";
pptx.theme = {
  headFontFace: FONT,
  bodyFontFace: FONT,
  lang: "zh-CN",
};

await fs.mkdir(OUT_DIR, { recursive: true });

function addText(slide, text, x, y, w, h, options = {}) {
  slide.addText(text, {
    x, y, w, h,
    fontFace: FONT,
    color: C.ink,
    fontSize: 16,
    margin: 0,
    breakLine: false,
    fit: "shrink",
    valign: "mid",
    ...options,
  });
}

function addRule(slide, x, y, w, color = C.line, width = 1.2) {
  slide.addShape(pptx.ShapeType.line, {
    x, y, w, h: 0,
    line: { color, width },
  });
}

function addHeader(slide, index, section, title, subtitle = "") {
  addText(slide, index, 0.68, 0.48, 0.7, 0.32, {
    fontSize: 11,
    bold: true,
    color: C.blue,
    charSpacing: 1.4,
  });
  addText(slide, section, 1.23, 0.47, 2.8, 0.32, {
    fontSize: 12,
    bold: true,
    color: C.teal,
  });
  addText(slide, title, 0.68, 0.83, 10.9, 0.62, {
    fontSize: 29,
    bold: true,
    color: C.ink,
    breakLine: false,
    valign: "mid",
  });
  if (subtitle) {
    addText(slide, subtitle, 8.5, 1.28, 4.15, 0.36, {
      fontSize: 12,
      color: C.muted,
      align: "right",
    });
  }
}

function addFooter(slide, number, label = "智驾伴侣 · 期中项目汇报") {
  addText(slide, label, 0.7, 7.09, 4.2, 0.2, {
    fontSize: 9,
    color: "8BA2B2",
  });
  addText(slide, `${String(number).padStart(2, "0")} / 09`, 11.52, 7.04, 1.12, 0.26, {
    fontSize: 9,
    color: "6D8799",
    align: "right",
  });
}

function addNewSlide(number, label = "智驾伴侣 · 期中项目汇报") {
  const slide = pptx.addSlide();
  slide.background = { color: C.bg };
  addFooter(slide, number, label);
  return slide;
}

function addLabel(slide, text, x, y, w, color = C.blue) {
  addText(slide, text, x, y, w, 0.28, {
    fontSize: 10.5,
    bold: true,
    color,
    charSpacing: 0.8,
  });
}

function addBodyBlock(slide, label, body, x, y, w, h, accent = C.blue) {
  addLabel(slide, label, x, y, w, accent);
  addText(slide, body, x, y + 0.34, w, h - 0.34, {
    fontSize: 16,
    color: C.inkSoft,
    valign: "top",
    breakLine: false,
    fit: "shrink",
    lineSpacingMultiple: 1.2,
  });
}

function addPictureFrame(slide, x, y, w, h, fill = C.white) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x, y, w, h,
    rectRadius: 0.08,
    fill: { color: fill },
    line: { color: C.line, width: 1 },
    shadow: {
      type: "outer",
      color: "315D75",
      opacity: 0.14,
      blur: 2,
      angle: 45,
      distance: 2,
    },
  });
}

function addScreenshot(slide, filePath, x, y, w, h, altText) {
  slide.addImage({
    path: filePath,
    x, y, w, h,
    altText,
    rounding: false,
    sizing: { type: "contain", w, h },
  });
}

function addScreenshotCover(slide, filePath, x, y, w, h, altText) {
  slide.addImage({
    path: filePath,
    x, y, w, h,
    altText,
    rounding: false,
    sizing: { type: "cover", w, h },
  });
}

// Slide 1: cover
{
  const slide = pptx.addSlide();
  slide.background = { color: "E9F6FC" };
  addText(slide, "SMART DRIVE COMPANION", 0.86, 0.72, 5.2, 0.34, {
    fontSize: 11,
    bold: true,
    color: C.blue,
    charSpacing: 2.2,
  });
  addText(slide, "智驾伴侣", 0.84, 1.55, 6.7, 0.98, {
    fontSize: 50,
    bold: true,
    color: C.ink,
    valign: "mid",
  });
  addText(slide, "Smart Drive Companion", 0.87, 2.62, 5.5, 0.54, {
    fontSize: 23,
    color: C.blueDeep,
  });
  addRule(slide, 0.88, 3.44, 3.65, C.sky, 2);
  addText(slide, "面向车主的智能车辆服务平台", 0.87, 3.73, 6.4, 0.42, {
    fontSize: 20,
    color: C.inkSoft,
  });
  addText(slide, "期中项目汇报", 0.87, 4.24, 3.3, 0.38, {
    fontSize: 16,
    bold: true,
    color: C.teal,
  });
  addText(slide, "汇报人：周轩亦  ·  学号：2435050112", 0.88, 5.56, 4.8, 0.3, {
    fontSize: 13,
    color: C.muted,
  });
  addText(slide, "2026 年 11 月", 0.88, 5.96, 3.2, 0.3, {
    fontSize: 13,
    color: C.muted,
  });
  addText(slide, "01", 10.55, 4.72, 2.0, 1.1, {
    fontSize: 74,
    bold: true,
    color: "CFE8F5",
    align: "right",
  });
  slide.addNotes(
    "各位老师好，我是周轩亦。本次汇报说明智驾伴侣从单体应用演进到微服务、网关和 JWT 鉴权的当前实现。",
  );
}

// Slide 2: contents
{
  const slide = addNewSlide(2);
  addHeader(slide, "00", "CONTENTS", "目录");
  addRule(slide, 0.7, 1.52, 11.92, C.line, 1);

  const leftItems = [
    ["01", "项目背景与主要用途", "从车主需求与套餐分层切入"],
    ["02", "当前技术架构", "五个业务服务加统一 API 网关"],
  ];
  const rightItems = [
    ["03", "已完成的功能与技术工作", "网关鉴权、服务通信、部署与验证"],
    ["04", "遇到的挑战与解决方案", "版本兼容、Nacos 端口、身份伪造"],
    ["05", "剩余能力与后续计划", "网关补全、配置中心、分布式能力"],
  ];

  const drawItem = (item, x, y, w) => {
    addText(slide, item[0], x, y, 0.72, 0.42, {
      fontSize: 22,
      bold: true,
      color: C.sky,
    });
    addText(slide, item[1], x + 0.82, y - 0.02, w - 0.82, 0.42, {
      fontSize: 20,
      bold: true,
      color: C.ink,
    });
    addText(slide, item[2], x + 0.82, y + 0.47, w - 0.82, 0.34, {
      fontSize: 12.5,
      color: C.muted,
    });
  };

  leftItems.forEach((item, i) => drawItem(item, 0.96, 1.92 + i * 1.7, 5.25));
  rightItems.forEach((item, i) => drawItem(item, 6.84, 1.9 + i * 1.34, 5.44));
  slide.addShape(pptx.ShapeType.line, {
    x: 6.18, y: 1.78, w: 0, h: 4.72,
    line: { color: C.line, width: 1 },
  });
  slide.addNotes(
    "汇报顺序：背景、架构、当前完成度、问题解决与后续路线。当前版本已加入 API 网关、JWT 鉴权和双车辆实例。",
  );
}

// Slide 3: background and uses
{
  const slide = addNewSlide(3);
  addHeader(slide, "01", "BACKGROUND", "项目背景与用途", "面向车主，按套餐提供差异化数据服务");

  addBodyBlock(
    slide,
    "项目定位",
    "面向车主的智能车辆服务平台，围绕车辆状态与使用数据形成持续可查询的服务闭环。",
    0.7, 1.58, 4.52, 1.42,
  );
  addBodyBlock(
    slide,
    "主要用途",
    "车辆定位、告警分级、驾驶行为分析、碳排核算。",
    0.7, 3.2, 4.52, 1.2,
    C.teal,
  );
  addBodyBlock(
    slide,
    "业务分层",
    "轻量版覆盖基础状态；标准版增加告警分级与驾驶分析；豪华版进一步提供碳排及高级体验。",
    0.7, 4.56, 4.52, 1.6,
    C.amber,
  );

  const border = { type: "solid", color: C.line, pt: 1 };
  const headerCell = (text) => ({
    text,
    options: {
      bold: true,
      color: C.white,
      fill: { color: C.blueDeep },
      align: "center",
      valign: "mid",
      margin: 0.06,
    },
  });
  const bodyCell = (text, options = {}) => ({
    text,
    options: {
      color: C.inkSoft,
      fill: { color: options.fill ?? C.white },
      align: options.align ?? "center",
      valign: "mid",
      bold: options.bold ?? false,
      margin: 0.06,
    },
  });

  const rows = [
    [bodyCell("能力", { fill: C.blueDeep, bold: true, align: "left" }), headerCell("轻量版"), headerCell("标准版"), headerCell("豪华版")],
    [bodyCell("车辆定位、状态查看", { align: "left", bold: true }), bodyCell("✓"), bodyCell("✓"), bodyCell("✓")],
    [bodyCell("基础告警列表", { align: "left", bold: true, fill: "E8F4FA" }), bodyCell("✓", { fill: "E8F4FA" }), bodyCell("✓", { fill: "E8F4FA" }), bodyCell("✓", { fill: "E8F4FA" })],
    [bodyCell("告警分级 1–3", { align: "left", bold: true }), bodyCell("—"), bodyCell("✓"), bodyCell("✓")],
    [bodyCell("驾驶行为、油耗、月报", { align: "left", bold: true, fill: "E8F4FA" }), bodyCell("—", { fill: "E8F4FA" }), bodyCell("✓", { fill: "E8F4FA" }), bodyCell("✓", { fill: "E8F4FA" })],
    [bodyCell("碳排与 3D / AI 体验", { align: "left", bold: true }), bodyCell("—"), bodyCell("—"), bodyCell("✓")],
  ];

  addLabel(slide, "套餐功能矩阵", 5.62, 1.55, 2.3, C.blueDeep);
  slide.addTable(rows, {
    x: 5.62, y: 1.94, w: 7.02, h: 3.98,
    colW: [3.02, 1.33, 1.33, 1.34],
    rowH: [0.56, 0.62, 0.62, 0.62, 0.78, 0.78],
    fontFace: FONT,
    fontSize: 11.5,
    border,
    autoPage: false,
  });
  addText(slide, "当前汇报聚焦后端服务能力；套餐矩阵来自项目 README 与原功能模块划分。", 5.63, 6.02, 6.85, 0.34, {
    fontSize: 10.5,
    color: C.muted,
    italic: true,
  });
  slide.addNotes("套餐矩阵按 README 与原功能模块划分整理，按车主套餐区分车辆、告警、驾驶分析和碳排能力。");
}

// Slide 4: architecture
{
  const slide = addNewSlide(4);
  addHeader(
    slide,
    "02",
    "ARCHITECTURE",
    "当前技术架构",
    "API 网关统一承接外部流量，下游服务在 Compose 内网通信",
  );

  addLabel(slide, "服务、访问方式与数据归属", 0.7, 1.5, 3.4, C.blueDeep);

  const border = { type: "solid", color: C.line, pt: 1 };
  const headerCell = (text, align = "center") => ({
    text,
    options: {
      bold: true,
      color: C.white,
      fill: { color: C.blueDeep },
      align,
      valign: "mid",
      margin: 0.05,
    },
  });
  const bodyCell = (text, options = {}) => ({
    text,
    options: {
      color: options.color ?? C.inkSoft,
      fill: { color: options.fill ?? C.white },
      align: options.align ?? "left",
      valign: "mid",
      bold: options.bold ?? false,
      margin: 0.05,
    },
  });

  const services = [
    ["gateway-service", "8080", "统一入口、路由与 JWT 鉴权", "无业务库"],
    ["user-service", "8081", "车主、套餐与登录发 Token", "user_db"],
    ["vehicle-service", "8082 × 2", "车辆档案，双实例负载均衡", "vehicle_db"],
    ["alert-service", "8083", "告警记录与等级校验", "alert_db"],
    ["driving-behavior-service", "8084", "驾驶事件、评分与月报", "driving_db"],
    ["carbon-service", "8085", "碳排计算与历史报告", "carbon_db"],
  ];

  const rows = [
    [
      headerCell("服务", "left"),
      headerCell("服务端口"),
      headerCell("主要职责", "left"),
      headerCell("独立数据库"),
    ],
    ...services.map(([name, port, duty, db], index) =>
      [
        bodyCell(name, {
          color: C.blueDeep,
          bold: true,
          fill: index % 2 === 0 ? C.white : "E7F4FA",
        }),
        bodyCell(`:${port}`, {
          align: "center",
          fill: index % 2 === 0 ? C.white : "E7F4FA",
        }),
        bodyCell(duty, {
          fill: index % 2 === 0 ? C.white : "E7F4FA",
        }),
        bodyCell(db, {
          align: "center",
          fill: index % 2 === 0 ? C.white : "E7F4FA",
        }),
      ],
    ),
  ];

  slide.addTable(rows, {
    x: 0.7,
    y: 1.82,
    w: 11.92,
    h: 3.12,
    colW: [3.15, 1.2, 5.05, 2.52],
    rowH: [0.44, 0.44, 0.44, 0.46, 0.44, 0.46, 0.44],
    fontFace: FONT,
    fontSize: 11.5,
    border,
    autoPage: false,
  });

  addLabel(slide, "访问边界", 0.7, 5.08, 1.3, C.amber);
  addText(
    slide,
    "只有 gateway-service 映射宿主机 8080；其余业务端口只在 Docker 内网使用。",
    0.7,
    5.38,
    5.55,
    0.56,
    {
      fontSize: 12.2,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.12,
    },
  );

  addLabel(slide, "调用关系", 6.66, 5.08, 1.3, C.teal);
  addText(
    slide,
    "网关以 lb:// 转发车辆、告警、用户请求；告警用 OpenFeign 校验车辆，碳排读取驾驶月报。",
    6.66,
    5.38,
    5.95,
    0.56,
    {
      fontSize: 12.2,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.12,
    },
  );

  slide.addShape(pptx.ShapeType.roundRect, {
    x: 0.7,
    y: 6.24,
    w: 11.92,
    h: 0.46,
    rectRadius: 0.08,
    fill: { color: C.blueDeep },
    line: { color: C.blueDeep, width: 0 },
  });
  addText(
    slide,
    "Nacos 3.2.4  ·  COURSE_GROUP  ·  六服务注册、双实例发现与 lb:// 路由",
    1.15,
    6.31,
    11.0,
    0.3,
    {
      fontSize: 13.3,
      bold: true,
      color: C.white,
      align: "center",
    },
  );
  slide.addNotes(
    "架构依据当前 compose.yaml、gateway-service 配置与五个业务服务代码。外部仅映射网关 8080，vehicle-service 启动两个实例，共同使用 vehicle_db。",
  );
}

// Slide 5: completed business functions and code
{
  const slide = addNewSlide(5);
  addHeader(
    slide,
    "03",
    "IMPLEMENTATION",
    "已完成的功能与代码",
  );

  const items = [
    ["01", "统一入口与路由", "gateway-service 监听 8080，以 lb:// 转发车辆、告警与用户请求。"],
    ["02", "JWT 与角色权限", "登录签发角色 Token；无 Token 返回 401，普通用户越权返回 403。"],
    ["03", "跨服务通信", "告警使用 OpenFeign；驾驶行为和碳排使用 DiscoveryClient 与 RestTemplate。"],
    ["04", "业务规则校验", "告警等级限定为 1–3；车辆不存在返回 400，依赖实例缺失返回 503。"],
  ];
  items.forEach(([number, title, body], i) => {
    const y = 1.38 + i * 1.18;
    addText(slide, number, 0.7, y, 0.5, 0.28, {
      fontSize: 10.5,
      bold: true,
      color: C.sky,
    });
    addText(slide, title, 1.2, y - 0.05, 4.1, 0.34, {
      fontSize: 16.5,
      bold: true,
      color: C.ink,
    });
    addText(slide, body, 1.2, y + 0.36, 4.32, 0.64, {
      fontSize: 12.2,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.16,
    });
  });
  addText(slide, "统一鉴权后，服务再完成实例发现、业务校验与本地落库。", 0.72, 6.2, 4.9, 0.42, {
    fontSize: 12.5,
    bold: true,
    color: C.blueDeep,
  });

  addPictureFrame(slide, 5.92, 1.36, 6.56, 4.95, "F8FCFE");
  addScreenshotCover(
    slide,
    path.join(ROOT, "docs/homework/week-09/screenshots/709fe06765ccb9800cfa3f358b0e942d.png"),
    6.03, 1.48, 6.34, 4.63,
    "gateway-service 的 application.yml 路由配置截图",
  );
  addText(slide, "gateway-service / application.yml：统一入口与 lb:// 路由", 5.96, 6.44, 6.43, 0.3, {
    fontSize: 10.5,
    color: C.muted,
    align: "center",
  });
  slide.addNotes(
    "网关路由来自 gateway-service/application.yml；鉴权来自 AuthFilter 和用户服务 AuthController。截图取自第九周任务记录。",
  );
}

// Slide 6: deployment and verification
{
  const slide = addNewSlide(6);
  addHeader(
    slide,
    "03",
    "IMPLEMENTATION",
    "运行验证：部署、负载均衡与鉴权",
    "统一外网入口，下游服务保留在 Compose 内网",
  );

  const workItems = [
    ["容器隔离", "多阶段 Dockerfile 构建镜像；业务端口不映射宿主机。"],
    ["统一编排", "Compose 管理网关、五个业务服务和五个独立数据库。"],
    ["服务发现", "Nacos 3.2.4 的 COURSE_GROUP；车辆服务启动双实例。"],
    ["自动化验证", "11 个服务测试通过；网关鉴权脚本 4 项断言通过。"],
  ];
  workItems.forEach(([title, body], i) => {
    const y = 1.53 + i * 1.24;
    addText(slide, `0${i + 1}`, 0.7, y, 0.5, 0.28, {
      fontSize: 10.5,
      bold: true,
      color: C.sky,
    });
    addText(slide, title, 1.18, y - 0.04, 1.36, 0.34, {
      fontSize: 15.5,
      bold: true,
      color: C.ink,
    });
    addText(slide, body, 2.57, y - 0.08, 2.62, 0.78, {
      fontSize: 12.3,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.16,
    });
  });

  addLabel(slide, "运行结果", 5.42, 1.39, 1.8, C.teal);
  addPictureFrame(slide, 5.4, 1.74, 7.2, 3.7, "F8FCFE");
  addScreenshot(
    slide,
    path.join(ROOT, "docs/homework/week-09/screenshots/a79235533b17565ccc83dcdee32a2182.png"),
    5.5, 1.84, 6.99, 3.5,
    "网关鉴权自动化测试截图，显示四项断言全部通过",
  );
  addText(slide, "auth-test.sh", 5.45, 5.63, 2.25, 0.3, {
    fontSize: 12,
    bold: true,
    color: C.blueDeep,
  });
  addText(slide, "4 项通过", 7.68, 5.56, 1.75, 0.44, {
    fontSize: 23,
    bold: true,
    color: C.ink,
  });
  addText(slide, "401 / 登录 / 200 / 403", 9.38, 5.68, 2.18, 0.3, {
    fontSize: 12,
    color: C.muted,
  });
  addText(slide, "11-21 实测", 11.68, 5.65, 0.9, 0.3, {
    fontSize: 10,
    color: C.muted,
    align: "right",
  });
  addText(slide, "bash scripts/auth-test.sh", 5.47, 6.14, 4.85, 0.3, {
    fontSize: 11,
    color: C.teal,
    bold: true,
  });
  slide.addNotes(
    "容器与端口配置依据当前 compose.yaml；鉴权结果来自第九周 auth-test.sh 实测截图。车辆服务使用两个 Nacos 实例验证负载均衡。",
  );
}

// Slide 7: challenges
{
  const slide = addNewSlide(7);
  addHeader(
    slide,
    "04",
    "CHALLENGES",
    "遇到的挑战与解决方案",
  );

  const challenges = [
    ["01", "版本兼容性冲突", "Spring Boot 4 与 Spring Cloud Alibaba 版本不匹配，服务无法连接。", "统一为 Spring Boot 3.2.x、Java 17 与 SCA 2023.0.1.0。"],
    ["02", "Nacos 3 端口与鉴权开关变化", "控制台、HTTP API 和 gRPC 端口不同，登录凭据也需要单独初始化。", "控制台使用 18080，SDK 使用 8848 / 9848，环境变量集中管理。"],
    ["03", "网关身份伪造与直连风险", "客户端可能伪造 X-User-Role，或绕过网关直接访问后端。", "网关覆盖角色头；业务端口不映射宿主机；越权请求返回 403。"],
  ];
  challenges.forEach(([number, title, problem, solution], i) => {
    const y = 1.45 + i * 1.62;
    addText(slide, number, 0.7, y, 0.5, 0.3, {
      fontSize: 10.5,
      bold: true,
      color: i === 2 ? C.amber : C.sky,
    });
    addText(slide, title, 1.2, y - 0.05, 7.28, 0.38, {
      fontSize: 17,
      bold: true,
      color: C.ink,
    });
    addText(slide, `现象  ${problem}`, 1.2, y + 0.4, 7.28, 0.32, {
      fontSize: 12,
      color: C.muted,
      valign: "top",
    });
    addText(slide, `解决  ${solution}`, 1.2, y + 0.76, 7.28, 0.48, {
      fontSize: 12.5,
      color: C.blueDeep,
      bold: true,
      valign: "top",
      lineSpacingMultiple: 1.08,
    });
    addRule(slide, 0.7, y + 1.34, 7.85, C.line, 0.8);
  });

  addLabel(slide, "运行证据", 9.16, 1.42, 1.5, C.teal);
  addPictureFrame(slide, 9.14, 1.78, 3.48, 1.72, "F8FCFE");
  addScreenshot(
    slide,
    path.join(ROOT, "docs/homework/week-09/screenshots/4d314d6470248773d145646177c3c31e.png"),
    9.23, 1.89, 3.3, 1.47,
    "普通用户伪造管理员角色请求头后被网关拒绝的终端截图",
  );
  addText(slide, "伪造 ROLE_ADMIN 仍返回 403", 9.18, 3.54, 3.42, 0.3, {
    fontSize: 10.5,
    color: C.muted,
    align: "center",
  });
  addLabel(slide, "验证链路", 9.18, 4.08, 1.5, C.blue);
  addText(slide, "未登录 401", 9.2, 4.48, 3.35, 0.2, {
    fontSize: 12,
    bold: true,
    color: C.teal,
  });
  addText(slide, "合法请求 200", 9.2, 4.87, 3.35, 0.2, {
    fontSize: 12,
    bold: true,
    color: C.teal,
  });
  addText(slide, "伪造管理员 403", 9.2, 5.26, 3.35, 0.2, {
    fontSize: 12,
    bold: true,
    color: C.amber,
  });
  addText(slide, "网关先覆盖身份头，下游服务只在内网接收请求。", 9.2, 5.8, 3.32, 0.58, {
    fontSize: 10.7,
    color: C.inkSoft,
    valign: "top",
    lineSpacingMultiple: 1.1,
  });
  slide.addNotes(
    "右侧截图来自第九周安全验证：普通用户 Token 配合伪造 X-User-Role: ROLE_ADMIN，网关仍返回 403。",
  );
}

// Slide 8: gaps and next steps
{
  const slide = addNewSlide(8);
  addHeader(
    slide,
    "05",
    "ROADMAP",
    "剩余能力与后续计划",
    "网关和 JWT 已完成，下一步补齐全部业务入口",
  );

  addLabel(slide, "当前未实现", 0.7, 1.53, 1.7, C.amber);
  const gaps = [
    ["前端与体验", "前端 UI、BFF 聚合层、3D 建模与 AI 助手"],
    ["网关补全", "驾驶行为、月报和碳排接口尚未加入网关路由"],
    ["运维能力", "配置中心、消息队列、分布式事务与可观测性"],
  ];
  gaps.forEach(([title, body], i) => {
    const y = 2.02 + i * 1.5;
    addText(slide, title, 0.7, y, 1.55, 0.34, {
      fontSize: 15,
      bold: true,
      color: C.ink,
    });
    addText(slide, body, 2.18, y - 0.02, 3.38, 0.68, {
      fontSize: 12.4,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.12,
    });
  });
  addRule(slide, 0.7, 6.24, 4.56, C.line, 1);

  addLabel(slide, "后续计划", 5.65, 1.53, 1.7, C.blue);
  slide.addShape(pptx.ShapeType.line, {
    x: 5.92, y: 2.16, w: 0, h: 3.74,
    line: { color: C.line, width: 2 },
  });
  const roadmap = [
    ["阶段一", "网关补全", "补齐驾驶行为与碳排路由，并更新冒烟、发现脚本"],
    ["阶段二", "配置治理", "Nacos Config 管理环境配置并支持动态刷新"],
    ["阶段三", "可观测性", "SkyWalking 链路追踪与 Prometheus + Grafana 监控"],
  ];
  roadmap.forEach(([stage, title, body], i) => {
    const y = 1.95 + i * 1.48;
    slide.addShape(pptx.ShapeType.ellipse, {
      x: 5.82, y: y + 0.05, w: 0.2, h: 0.2,
      fill: { color: i === 0 ? C.blue : C.sky },
      line: { color: C.bg, width: 2 },
    });
    addText(slide, stage, 6.3, y - 0.03, 0.72, 0.26, {
      fontSize: 10.5,
      bold: true,
      color: C.blue,
    });
    addText(slide, title, 7.06, y - 0.08, 1.45, 0.36, {
      fontSize: 17,
      bold: true,
      color: C.ink,
    });
    addText(slide, body, 8.55, y - 0.08, 3.95, 0.64, {
      fontSize: 13,
      color: C.inkSoft,
      valign: "top",
      lineSpacingMultiple: 1.12,
    });
  });
  addText(
    slide,
    "先覆盖全部业务入口与验证脚本，再补配置、消息与监控能力。",
    5.67, 6.05, 6.85, 0.5,
    { fontSize: 13.5, bold: true, color: C.blueDeep, valign: "top" },
  );
  slide.addNotes(
    "当前网关只覆盖车辆、告警、用户与管理路由，驾驶行为和碳排路由仍需补齐。smoke-test.sh 与 verify-discovery.sh 也需要适配网关统一入口和双实例命名。",
  );
}

// Slide 9: closing
{
  const slide = pptx.addSlide();
  slide.background = { color: "E9F6FC" };
  addText(slide, "09", 10.55, 0.56, 1.95, 0.5, {
    fontSize: 13,
    bold: true,
    color: C.sky,
    align: "right",
    charSpacing: 1.2,
  });
  addText(slide, "感谢聆听", 1.08, 2.08, 7.2, 0.94, {
    fontSize: 47,
    bold: true,
    color: C.ink,
  });
  addRule(slide, 1.12, 3.23, 3.3, C.sky, 2);
  addText(slide, "欢迎老师批评指正", 1.12, 3.54, 6.2, 0.48, {
    fontSize: 22,
    color: C.blueDeep,
  });
  addText(slide, "智驾伴侣  ·  Smart Drive Companion", 1.12, 5.78, 6.4, 0.32, {
    fontSize: 12,
    color: C.muted,
  });
  addText(slide, "2026 年 11 月", 10.05, 5.78, 2.1, 0.32, {
    fontSize: 12,
    color: C.muted,
    align: "right",
  });
  slide.addNotes("以上是智驾伴侣项目的当前完成情况。感谢老师，欢迎批评指正。");
}

await fs.rm(`${OUT_FILE}.tmp`, { force: true });
await pptx.writeFile({ fileName: OUT_FILE });

// PptxGenJS 4.0.1 emits one duplicate slide-master content-type override per
// additional slide. Remove the unused overrides so the package is valid.
const workbookBuffer = await fs.readFile(OUT_FILE);
const archive = await JSZip.loadAsync(workbookBuffer);
const contentTypesPart = archive.file("[Content_Types].xml");
if (!contentTypesPart) {
  throw new Error("Missing [Content_Types].xml");
}
const originalContentTypes = await contentTypesPart.async("string");
const cleanedContentTypes = originalContentTypes.replace(
  /<Override PartName="\/ppt\/slideMasters\/slideMaster[2-9]\.xml"[^>]*\/>\s*/g,
  "",
);
archive.file("[Content_Types].xml", cleanedContentTypes);
await fs.writeFile(
  OUT_FILE,
  await archive.generateAsync({
    type: "nodebuffer",
    compression: "DEFLATE",
    compressionOptions: { level: 6 },
  }),
);

console.log(OUT_FILE);
