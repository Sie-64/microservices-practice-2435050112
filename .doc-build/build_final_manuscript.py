from importlib.util import module_from_spec, spec_from_file_location
from pathlib import Path

from docx import Document


ROOT = Path("/Users/zhouyiming/Documents/all/work/micro_lesson/lesson")
OUT_DIR = ROOT / "outputs"
OUTPUT = OUT_DIR / "智驾伴侣_最终答辩文稿_周轩亦_2435050112.docx"
HELPERS_PATH = ROOT / ".doc-build/build_docs.py"

spec = spec_from_file_location("micro_lesson_doc_helpers", HELPERS_PATH)
helpers = module_from_spec(spec)
assert spec.loader is not None
spec.loader.exec_module(helpers)
helpers.OUT_DIR = OUT_DIR


def add_page_heading(document, text):
    paragraph = helpers.add_heading(document, text, 1)
    paragraph.paragraph_format.page_break_before = True
    paragraph.paragraph_format.keep_with_next = True
    return paragraph


def add_delivery_hint(document, text):
    paragraph = helpers.add_body(
        document,
        text,
        size=10,
        after=10,
        color=helpers.MUTED,
    )
    paragraph.paragraph_format.keep_with_next = True
    return paragraph


def build():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    document = Document()
    helpers.configure_document(document)
    document.core_properties.author = "周轩亦"
    document.core_properties.title = "智驾伴侣最终答辩文稿"
    document.core_properties.subject = "期中项目汇报口头文稿"

    helpers.add_title_page(
        document,
        "智驾伴侣最终答辩文稿",
        "周轩亦 2435050112",
        "这份文稿按当前 9 页 PPT 的顺序编写，正文可以直接照读。"
        "完整讲一遍约需八到九分钟。每页正文前标注了建议时间和停顿提示，"
        "正式答辩时只需要看页面和段落，不必逐字背诵。",
    )

    sections = [
        (
            "第 1 页 封面",
            "建议 35 到 45 秒。姓名和学号说清楚，开场后停一下。",
            "各位老师好，我是周轩亦，学号 2435050112。"
            "我的期中项目叫智驾伴侣，面向车主提供车辆档案、告警、驾驶行为和碳排数据服务。"
            "本次汇报重点说明项目从单体应用演进到微服务后的业务边界，"
            "当前已经落地的网关与鉴权，以及部署和验证结果。",
        ),
        (
            "第 2 页 目录",
            "建议 35 到 45 秒。只介绍汇报顺序，不展开技术细节。",
            "汇报分为五个部分。第一部分说明项目解决的问题和不同套餐的能力边界。"
            "第二部分介绍当前技术架构。第三部分展示已经完成的代码、部署和验证。"
            "第四部分总结开发中遇到的问题和解决方式。最后说明尚未完成的能力和后续计划。",
        ),
        (
            "第 3 页 项目背景与用途",
            "建议 50 到 65 秒。不要逐项读表格，重点说业务闭环和三类套餐。",
            "智驾伴侣的核心用户是车主。平台以车辆档案为入口，记录车辆告警和驾驶事件，"
            "再生成驾驶月报和碳排报告。轻量版提供基础状态和告警列表，"
            "标准版增加告警分级和驾驶分析，豪华版再增加碳排和高级体验。"
            "本次汇报主要聚焦后端服务，套餐矩阵用来说明不同业务能力的边界。",
        ),
        (
            "第 4 页 当前技术架构",
            "建议 75 到 90 秒。先讲外部入口，再讲五个业务服务和数据归属。",
            "当前系统由 API 网关和五个业务服务组成。网关统一监听 8080，外部请求先进入网关。"
            "用户服务负责登录和角色，车辆服务管理车辆档案，告警服务保存告警并校验等级，"
            "驾驶行为服务生成月度报告，碳排服务读取月报后计算碳排放。"
            "五个业务服务各自管理独立数据库。车辆服务当前启动两个实例，"
            "所有服务注册到 Nacos 的 COURSE_GROUP，调用方通过服务名发现地址，不依赖固定 IP。",
        ),
        (
            "第 5 页 已完成的功能与代码",
            "建议 75 到 90 秒。先讲网关和鉴权，再讲两种跨服务调用方式。",
            "当前已经完成网关路由和 JWT 鉴权。客户端登录后获得带角色的 Token，"
            "没有 Token 返回 401，普通用户访问管理员接口返回 403。"
            "服务之间采用两种调用方式。告警服务使用 OpenFeign，"
            "驾驶行为服务和碳排服务使用 DiscoveryClient 配合 RestTemplate。"
            "业务校验发生在写库之前。告警等级只能是 1 到 3，车辆不存在时返回 400，"
            "依赖服务不可用的场景使用 503 表示服务暂时无法响应。",
        ),
        (
            "第 6 页 运行验证",
            "建议 65 到 80 秒。截图中只需要说明证据，不读终端里的每一行。",
            "部署方面，业务服务通过多阶段 Dockerfile 构建镜像。"
            "Docker Compose 统一启动网关、五个业务服务、五个数据库和 Nacos。"
            "只有网关的 8080 映射到宿主机，其他业务端口保留在容器内网。"
            "服务注册分组是 COURSE_GROUP，车辆服务使用两个实例。"
            "验证方面，五个服务的 11 个测试通过，网关鉴权脚本的 4 项检查也通过，"
            "覆盖未登录、登录、正常访问和越权访问。",
        ),
        (
            "第 7 页 遇到的挑战与解决方案",
            "建议 65 到 80 秒。每个问题按“遇到什么、怎样解决”说完整。",
            "开发中主要遇到三个问题。第一是 Spring Boot 和 Spring Cloud Alibaba 版本不兼容，"
            "最后统一到 Spring Boot 3.2、Java 17 和对应的依赖版本。"
            "第二是 Nacos 3 的控制台和 SDK 使用不同端口，分别配置为 18080、8848 和 9848。"
            "第三是身份伪造和绕过网关的风险。网关会覆盖客户端传来的角色请求头，"
            "下游端口不对外暴露。普通用户即使伪造管理员请求头，访问管理员接口仍然返回 403。",
        ),
        (
            "第 8 页 剩余能力与后续计划",
            "建议 50 到 65 秒。明确区分已经完成和尚未完成的内容。",
            "当前还没有实现前端、BFF 和 3D 与 AI 体验，"
            "驾驶行为和碳排路由也还没有全部接入网关。"
            "下一步先补全网关路由和验证脚本，让全部业务都能通过统一入口访问。"
            "然后引入 Nacos Config 管理环境配置，最后再补消息、分布式事务和可观测性。"
            "这样安排，是因为统一入口和配置是后续治理的基础。",
        ),
        (
            "第 9 页 结束页",
            "建议 20 到 30 秒。语速放慢，说完感谢后停一下，等待老师提问。",
            "以上是智驾伴侣项目的当前完成情况。项目已经完成五个业务服务拆分、"
            "独立数据管理、跨服务调用、网关鉴权、容器部署和服务发现验证。"
            "感谢老师，欢迎批评指正。",
        ),
    ]

    groups = [
        ("第 1 至 2 页", sections[0:2]),
        ("第 3 至 4 页", sections[2:4]),
        ("第 5 至 6 页", sections[4:6]),
        ("第 7 至 9 页", sections[6:9]),
    ]
    for group_title, group_sections in groups:
        add_page_heading(document, group_title)
        for title, hint, script in group_sections:
            helpers.add_heading(document, title, 2)
            add_delivery_hint(document, hint)
            paragraph = helpers.add_body(
                document,
                script,
                size=12.8,
                after=10,
                color=helpers.INK,
            )
            paragraph.paragraph_format.line_spacing = 1.5

    document.save(OUTPUT)
    return OUTPUT


if __name__ == "__main__":
    print(build())
