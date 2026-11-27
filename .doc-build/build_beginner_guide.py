from importlib.util import module_from_spec, spec_from_file_location
from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH


ROOT = Path("/Users/zhouyiming/Documents/all/work/micro_lesson/lesson")
OUT_DIR = ROOT / "outputs"
OUTPUT = OUT_DIR / "智驾伴侣_零基础讲解与逐页旁白_周轩亦_2435050112.docx"
HELPERS_PATH = ROOT / ".doc-build/build_docs.py"

spec = spec_from_file_location("micro_lesson_doc_helpers", HELPERS_PATH)
helpers = module_from_spec(spec)
assert spec.loader is not None
spec.loader.exec_module(helpers)
helpers.OUT_DIR = OUT_DIR


def page_break(document):
    helpers.page_break(document)


def add_page_heading(document, text, level=1):
    paragraph = helpers.add_heading(document, text, level)
    paragraph.paragraph_format.page_break_before = True
    paragraph.paragraph_format.keep_with_next = True
    return paragraph


def add_label(document, text):
    paragraph = helpers.add_body(document, text, size=10, after=4, color=helpers.MUTED)
    paragraph.paragraph_format.keep_with_next = True
    return paragraph


def build():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    document = Document()
    helpers.configure_document(document)
    document.core_properties.author = "周轩亦"
    document.core_properties.title = "智驾伴侣 PPT 零基础讲解与逐页旁白"
    document.core_properties.subject = "期中项目答辩的理解材料与口头文稿"

    helpers.add_title_page(
        document,
        "智驾伴侣 PPT 零基础讲解与逐页旁白",
        "从基础概念到答辩口头表达",
        "这份材料面向第一次接触微服务的读者。前半部分解释 PPT 中每个技术名词解决什么问题，"
        "后半部分按当前 9 页 PPT 给出可以直接照读的旁白。准备时先理解关系，再记住每页的关键词，"
        "不需要把全部英文缩写一次背完。",
    )
    add_page_heading(document, "开始前需要掌握的五件事")
    helpers.add_body(
        document,
        "答辩时最重要的不是逐字解释框架，而是说明系统里谁负责什么、请求怎样流动、出了问题怎样处理。"
        "先把下面五句话理解清楚，再看后面的专业名词。",
    )
    helpers.add_bullet(
        document,
        "程序通过 API 接收请求，返回 JSON 数据和状态码。",
    )
    helpers.add_bullet(
        document,
        "微服务是按业务拆成多个可以独立运行的小程序，不是把代码文件夹简单拆开。",
    )
    helpers.add_bullet(
        document,
        "Nacos 是服务的动态通讯录，调用方通过服务名找到当前可用的地址。",
    )
    helpers.add_bullet(
        document,
        "API 网关是统一入口，先检查身份和路由，再把请求转给内部服务。",
    )
    helpers.add_bullet(
        document,
        "Docker 把程序打包成镜像，Docker Compose 一次启动多个容器并配置网络。",
    )

    helpers.add_heading(document, "推荐的准备顺序")
    helpers.add_table(
        document,
        ["顺序", "先做什么", "达到什么程度"],
        [
            ["1", "用自己的话说明项目服务了什么需求", "能讲清车主、车辆、告警、驾驶月报和碳排的关系"],
            ["2", "记住六个服务的职责", "看到服务名能说出它保存什么数据"],
            ["3", "画一遍请求路径", "客户端到网关，再到业务服务，必要时再调用其他服务"],
            ["4", "区分 400、401、403、503", "能说明分别是请求错误、未登录、越权和服务不可用"],
            ["5", "练两遍逐页旁白", "看页面关键词就能说完整，不逐字背全文"],
        ],
        widths=[0.55, 2.7, 3.65],
        font_size=9.8,
    )
    helpers.add_body(
        document,
        "如果准备时间很少，优先掌握第 4、5、6、8 页。这四页分别对应系统架构、完成的功能、"
        "部署验证和后续计划，最容易成为老师追问的入口。",
        bold_prefix="如果准备时间很少，",
    )
    add_page_heading(document, "项目一句话与六个服务")
    helpers.add_body(
        document,
        "智驾伴侣是面向车主的车辆数据服务平台。车辆服务保存车辆档案，告警服务保存告警，"
        "驾驶行为服务分析驾驶事件并生成月报，碳排服务根据驾驶月报计算碳排放，用户服务负责登录和角色。"
        "API 网关站在最前面，统一接收外部请求。",
    )
    helpers.add_table(
        document,
        ["组件", "服务端口", "负责什么", "数据放在哪里"],
        [
            ["gateway-service", "8080", "统一入口、路由和 JWT 鉴权", "不保存业务数据"],
            ["user-service", "8081", "登录、密码校验、角色", "user_db"],
            ["vehicle-service", "8082", "车辆档案，当前运行两个实例", "vehicle_db"],
            ["alert-service", "8083", "告警记录，校验车辆和告警等级", "alert_db"],
            ["driving-behavior-service", "8084", "驾驶事件、评分和月报", "driving_db"],
            ["carbon-service", "8085", "读取月报并生成碳排报告", "carbon_db"],
        ],
        widths=[1.7, 0.8, 3.2, 1.25],
        font_size=9.3,
    )
    add_label(document, "答辩时怎么说")
    helpers.add_body(
        document,
        "当前系统由 API 网关和五个业务服务组成，每个业务服务管理自己的数据库，"
        "服务之间通过 HTTP 协作。外部请求只从网关的 8080 端口进入。",
    )
    add_page_heading(document, "单体应用与微服务")
    helpers.add_body(
        document,
        "单体应用是把所有功能写在一个程序里。它启动简单，但车辆、告警和碳排代码一起发布，"
        "修改一个模块时可能影响整个系统。微服务则按业务拆成多个独立程序，每个程序可以单独构建、"
        "部署和扩展。",
    )
    helpers.add_table(
        document,
        ["比较项", "单体应用", "当前微服务项目"],
        [
            ["程序数量", "一个整体程序", "一个网关加五个业务服务"],
            ["数据库", "通常集中管理", "每个业务服务一个数据库"],
            ["发布方式", "整体一起发布", "可以单独构建和启动"],
            ["跨模块调用", "通常直接调用 Java 方法", "通常通过网络 API 调用"],
            ["代价", "耦合较高", "需要注册发现、网络容错和部署编排"],
        ],
        widths=[1.15, 2.45, 3.25],
        font_size=9.6,
    )
    helpers.add_body(
        document,
        "微服务不会自动让系统更简单。它把一个大程序的内部复杂度，换成了多个程序之间的通信和运维复杂度。"
        "因此项目才需要 Nacos、网关、Docker Compose、降级和退出状态判断。",
    )
    helpers.add_heading(document, "服务边界与数据归属", 2)
    helpers.add_body(
        document,
        "服务边界就是“哪类数据由谁负责”。车辆档案由车辆服务负责，告警记录由告警服务负责。"
        "一个服务不能直接读取另一个服务的数据库，所以告警表只保存 vehicleId，"
        "需要确认车辆是否存在时再调用车辆服务。",
    )
    add_label(document, "一句话记忆")
    helpers.add_body(
        document,
        "每个服务自己的数据库自己读写，跨服务只保存业务编号，通过 API 询问别人。",
    )
    add_page_heading(document, "Nacos 服务注册与发现")
    helpers.add_body(
        document,
        "微服务运行在容器里，实例地址可能变化，所以代码不能写死另一个服务的 IP。"
        "Nacos 就像动态通讯录：服务启动后登记自己的名字、地址和端口，"
        "调用方需要时按服务名查询有哪些实例可用。",
    )
    helpers.add_table(
        document,
        ["词", "当前项目中的意思"],
        [
            ["服务注册", "服务启动后把自己的地址登记到 Nacos"],
            ["服务发现", "调用方按服务名向 Nacos 查询实例地址"],
            ["实例", "同名服务的一次运行，例如 vehicle-service 的两个容器"],
            ["COURSE_GROUP", "本课程服务使用的 Nacos 分组"],
            ["心跳", "服务持续告诉 Nacos 自己仍然在线"],
            ["负载均衡", "有多个实例时，把请求分配到其中一个"],
        ],
        widths=[1.55, 4.85],
        font_size=9.7,
    )
    helpers.add_heading(document, "车辆服务的两个实例", 2)
    helpers.add_body(
        document,
        "当前 vehicle-service 运行两个实例，共用车辆数据库。它们对外逻辑相同，"
        "Nacos 会记录两个可用地址。网关使用 lb://vehicle-service 路由时，"
        "负载均衡组件会从两个实例中选择一个处理请求。",
    )
    helpers.add_body(
        document,
        "Nacos 3 的控制台使用 18080，HTTP 服务端口是 8848，SDK gRPC 端口是 9848。"
        "三个端口用途不同，不能把控制台和业务服务连接地址混在一起。",
    )
    add_page_heading(document, "API 网关、JWT 与权限")
    helpers.add_body(
        document,
        "API 网关像大楼前台。外部请求先到前台，前台根据路径判断应该去哪个部门，"
        "同时检查来访者有没有有效证件。当前 gateway-service 监听 8080，"
        "按 /api/vehicles、/api/alerts、/api/users 和 /api/admin 转发请求。",
    )
    helpers.add_table(
        document,
        ["概念", "通俗解释", "项目中的实现"],
        [
            ["路由", "根据请求路径选择目标服务", "Spring Cloud Gateway 使用 lb:// 路由"],
            ["BCrypt", "把密码转换成不可直接还原的哈希", "数据库不保存明文密码"],
            ["JWT", "登录后签发的数字通行证", "请求头携带 Authorization: Bearer Token"],
            ["RBAC", "按角色决定能访问什么", "普通用户不能访问 /api/admin/**"],
            ["401", "没有登录或 Token 无效", "网关注释并拒绝请求"],
            ["403", "身份有效，但权限不够", "普通用户访问管理员接口"],
        ],
        widths=[0.85, 2.65, 3.35],
        font_size=9.2,
    )
    helpers.add_heading(document, "登录与请求流程", 2)
    helpers.add_body(
        document,
        "客户端先把账号密码发到 /api/users/login。user-service 用 BCrypt 校验密码，"
        "成功后签发包含角色的 JWT。之后请求受保护接口时，客户端在 Authorization 请求头里带上 Token。"
        "网关验证签名和有效期，再判断角色。",
    )
    helpers.add_body(
        document,
        "网关会覆盖客户端传来的 X-User-Role，只使用从 JWT 解析出的真实角色，"
        "避免用户自己伪造管理员身份。外部只能访问网关 8080，其他业务端口不映射到宿主机。",
    )
    add_page_heading(document, "跨服务调用与状态码")
    helpers.add_body(
        document,
        "跨服务调用就是 A 服务通过网络 API 询问 B 服务。项目用了两种写法："
        "alert-service 用 OpenFeign，把远程 HTTP 接口声明成 Java 接口；"
        "driving-behavior-service 和 carbon-service 先用 DiscoveryClient 查询实例，"
        "再用 RestTemplate 发送 HTTP 请求。",
    )
    helpers.add_table(
        document,
        ["概念", "你要能说出的重点"],
        [
            ["OpenFeign", "声明接口后像调用 Java 方法一样调用远程服务"],
            ["RestTemplate", "手写 URL 并发送 HTTP 请求"],
            ["DiscoveryClient", "先从 Nacos 获取某个服务的可用实例"],
            ["Fallback", "远程调用失败时执行备用处理，阻止继续写库"],
            ["400", "请求内容不合法，例如车辆不存在或告警等级错误"],
            ["404", "要查的数据不存在"],
            ["503", "依赖服务没有实例或当前离线"],
        ],
        widths=[1.45, 4.95],
        font_size=9.5,
    )
    helpers.add_heading(document, "一个告警请求怎样走", 2)
    helpers.add_body(
        document,
        "客户端带 JWT 请求网关，网关校验身份后转发到 alert-service。告警服务先检查等级是否在 1 到 3，"
        "再通过 Feign 调用 vehicle-service 确认车辆存在。两项校验都通过后，才把状态设为 pending 并写入 alert_db。"
        "依赖服务不可用时返回 503，车辆不存在时返回 400，不留下无效告警。",
    )
    add_page_heading(document, "Docker Compose 与自动化验证")
    helpers.add_body(
        document,
        "镜像是程序和运行环境的打包模板，容器是镜像启动后的运行实例。Dockerfile 定义怎样构建镜像，"
        "Docker Compose 用一个配置文件启动 Nacos、网关、五个业务服务和五个数据库，"
        "同时设置内部网络和环境变量。",
    )
    helpers.add_table(
        document,
        ["验证对象", "当前结果"],
        [
            ["服务代码测试", "五个服务共 11 个测试通过"],
            ["网关鉴权测试", "auth-test.sh 的 4 项断言通过"],
            ["鉴权覆盖", "未登录 401、合法请求 200、普通用户越权 403"],
            ["负载均衡", "vehicle-service 使用两个实例，通过 Nacos 发现"],
            ["外网暴露", "只映射 gateway-service 的 8080"],
        ],
        widths=[1.75, 4.65],
        font_size=9.6,
    )
    helpers.add_heading(document, "答辩时容易说错的地方", 2)
    helpers.add_body(
        document,
        "不要把五个业务服务说成只有五个服务，当前还有 gateway-service。"
        "不要说所有接口都已经通过网关开放，驾驶行为和碳排路由仍在后续计划中。"
        "也不要声称 smoke-test.sh 已完全适配当前网关内网结构，这项脚本更新已列入后续计划。",
    )
    helpers.add_body(
        document,
        "代码里还有一处需要留意的差异：告警服务的 Feign 降级异常当前会转成 "
        "IllegalArgumentException，控制器因此可能返回 400；课程文档和 PPT 描述的目标是 "
        "依赖服务不可用时返回 503。如果老师直接检查代码，应按代码事实回答，"
        "并说明后续需要统一实例缺失时的异常映射，不要说这个场景已经全部验证为 503。",
        bold_prefix="代码里还有一处需要留意的差异：",
    )
    add_page_heading(document, "后续计划中的名词")
    helpers.add_table(
        document,
        ["名词", "一句话解释", "当前状态"],
        [
            ["BFF", "为某类前端聚合多个后端接口的一层", "未实现"],
            ["Nacos Config", "集中管理配置并支持动态刷新", "未实现"],
            ["消息队列", "把不需要立即完成的任务异步处理", "未引入"],
            ["Seata", "处理跨服务分布式事务的框架", "未引入"],
            ["可观测性", "通过日志、指标和链路发现问题", "未完整实现"],
            ["3D 与 AI", "高级产品体验，不是当前后端主流程", "未实现"],
        ],
        widths=[1.35, 3.95, 1.1],
        font_size=9.4,
    )
    helpers.add_body(
        document,
        "后续计划先补网关路由和验证脚本，让全部业务都能通过统一入口访问；再补 Nacos Config、"
        "消息和分布式事务能力；最后再完善监控和前端体验。这个顺序符合当前依赖关系。",
    )
    helpers.add_heading(document, "老师可能追问")
    helpers.add_table(
        document,
        ["问题", "简短回答"],
        [
            ["为什么拆微服务", "业务边界更清楚，服务可以独立部署和扩展"],
            ["为什么需要网关", "统一外部入口、路由和身份校验"],
            ["为什么需要 Nacos", "容器地址会变化，调用方需要通过服务名发现实例"],
            ["为什么两个 vehicle 实例", "验证同一服务多实例下的发现和负载均衡"],
            ["为什么告警要校验车辆", "避免保存没有真实车辆对应的无效告警"],
            ["401 和 403 有什么区别", "401 是没有有效身份，403 是身份有效但权限不足"],
            ["微服务有什么缺点", "需要处理网络失败、部署、监控和一致性问题"],
        ],
        widths=[1.9, 4.5],
        font_size=9.2,
    )
    narration = [
        (
            "第 1 页 封面",
            "35 到 45 秒",
            "各位老师好，我是周轩亦，学号 2435050112。我的期中项目叫智驾伴侣，"
            "面向车主提供车辆档案、告警、驾驶行为和碳排数据服务。"
            "本次汇报重点说明项目从单体应用演进到微服务后，服务边界怎样划分，"
            "网关和鉴权怎样落地，以及目前完成了哪些验证。",
            "智驾伴侣；车主；业务服务；网关与鉴权",
        ),
        (
            "第 2 页 目录",
            "35 到 45 秒",
            "汇报按五个部分展开。第一部分说明项目解决什么问题，以及不同套餐覆盖哪些能力。"
            "第二部分介绍当前技术架构。第三部分说明已经完成的代码、部署和验证。"
            "第四部分总结开发中遇到的问题和解决方式。最后说明还没有完成的能力和后续顺序。",
            "背景；架构；已完成；问题；后续计划",
        ),
        (
            "第 3 页 项目背景与用途",
            "50 到 65 秒",
            "智驾伴侣的用户是车主。平台以车辆档案为入口，记录告警和驾驶事件，"
            "再生成驾驶月报和碳排报告。轻量版提供基础状态和告警列表，"
            "标准版增加告警分级和驾驶分析，豪华版再增加碳排和高级体验。"
            "本次汇报主要聚焦后端服务，套餐矩阵用来说明不同业务能力的边界。",
            "车主；车辆档案；告警；月报；碳排；套餐",
        ),
        (
            "第 4 页 当前技术架构",
            "75 到 90 秒",
            "当前系统由 API 网关和五个业务服务组成。网关统一监听 8080，外部请求先进入网关。"
            "用户服务负责登录和角色，车辆服务管理车辆档案，告警服务保存告警并校验等级，"
            "驾驶行为服务生成月度报告，碳排服务读取报告后计算碳排放。"
            "五个业务服务各自管理独立数据库。车辆服务当前启动两个实例，"
            "所有服务注册到 Nacos 的 COURSE_GROUP，调用方通过服务名发现地址，不依赖固定 IP。",
            "网关 8080；五个业务服务；独立数据库；双实例；Nacos",
        ),
        (
            "第 5 页 已完成的功能与代码",
            "75 到 90 秒",
            "代码部分先完成了网关路由和 JWT 鉴权。客户端登录后获得带角色的 Token，"
            "没有 Token 返回 401，普通用户访问管理员接口返回 403。"
            "服务之间采用两种调用方式：告警服务使用 OpenFeign，驾驶行为和碳排服务使用 "
            "DiscoveryClient 加 RestTemplate。业务规则在写库之前执行，"
            "告警等级只能是 1 到 3，车辆不存在返回 400，依赖服务没有实例返回 503。",
            "网关路由；JWT；OpenFeign；RestTemplate；400 与 503",
        ),
        (
            "第 6 页 运行验证",
            "65 到 80 秒",
            "部署方面，业务服务通过多阶段 Dockerfile 构建镜像，Docker Compose 统一启动网关、"
            "五个业务服务、五个数据库和 Nacos。只有网关的 8080 映射到宿主机，"
            "其他业务端口保留在容器内网。服务注册分组是 COURSE_GROUP，车辆服务使用两个实例。"
            "验证方面，五个服务的 11 个测试通过，网关鉴权脚本的 4 项检查也通过，"
            "覆盖未登录、登录、正常访问和越权访问。",
            "Docker；Compose；内网；COURSE_GROUP；11 个测试；4 项鉴权",
        ),
        (
            "第 7 页 遇到的挑战与解决方案",
            "65 到 80 秒",
            "开发中主要遇到三个问题。第一是 Spring Boot 和 Spring Cloud Alibaba 版本不兼容，"
            "最后统一到 Spring Boot 3.2、Java 17 和对应的依赖版本。"
            "第二是 Nacos 3 的控制台和 SDK 使用不同端口，分别配置为 18080、8848 和 9848。"
            "第三是身份伪造和绕过网关的风险。网关会覆盖客户端传来的角色请求头，"
            "下游端口不对外暴露，普通用户即使伪造管理员头也会返回 403。",
            "版本统一；Nacos 三个端口；伪造身份；网关覆盖 X-User-Role",
        ),
        (
            "第 8 页 剩余能力与后续计划",
            "50 到 65 秒",
            "当前还没有实现前端、BFF 和 3D 与 AI 体验，驾驶行为和碳排路由也还没有全部接入网关。"
            "下一步先补全网关路由和验证脚本，让所有业务都通过统一入口访问；"
            "然后引入 Nacos Config 管理环境配置；最后再补消息、分布式事务和可观测性。"
            "这样安排是因为统一入口和配置是后续治理的基础。",
            "前端与 BFF；网关补全；Nacos Config；可观测性",
        ),
        (
            "第 9 页 结束页",
            "20 到 30 秒",
            "以上是智驾伴侣项目的当前完成情况。项目已经完成五个业务服务拆分、独立数据管理、"
            "跨服务调用、网关鉴权、容器部署和服务发现验证。感谢老师，欢迎批评指正。",
            "服务拆分；数据管理；网关鉴权；部署与验证",
        ),
    ]

    for index, (title, duration, script, keywords) in enumerate(narration):
        add_page_heading(document, title, 1)
        add_label(document, f"建议时间  {duration}")
        add_label(document, "可直接照读")
        paragraph = helpers.add_body(document, script, size=14.2, after=14, color=helpers.INK)
        paragraph.paragraph_format.line_spacing = 1.55
        add_label(document, "忘记时看这些关键词")
        helpers.add_body(document, keywords, size=10.5, after=8, color=helpers.MUTED)
    add_page_heading(document, "答辩前最后检查")
    helpers.add_bullet(document, "能用自己的话解释“为什么拆、为什么需要网关、为什么需要 Nacos”。")
    helpers.add_bullet(document, "能区分 400、401、403、404 和 503。")
    helpers.add_bullet(document, "能说清五个业务服务加一个 API 网关，而不是只说五个微服务。")
    helpers.add_bullet(document, "能承认驾驶行为和碳排路由、配置中心和监控仍在后续计划中。")
    helpers.add_bullet(document, "抽时间完整试讲两遍，每页只把关键词当作提示。")
    helpers.add_heading(document, "最后一句话总结", 2)
    helpers.add_body(
        document,
        "项目把业务拆成五个服务，由网关统一鉴权，通过 Nacos 发现实例，"
        "用 Docker Compose 部署，并通过测试和脚本验证主要流程。",
        size=13,
    )
    helpers.add_heading(document, "如果只有五分钟", 2)
    helpers.add_body(
        document,
        "保留第 1、4、5、6、8、9 页。先用一句话说明项目，再讲架构和鉴权，"
        "接着给出测试结果与剩余计划，最后结束。第 3 页和第 7 页只在老师追问时展开。",
        size=11.5,
    )

    document.save(OUTPUT)
    return OUTPUT


if __name__ == "__main__":
    print(build())
