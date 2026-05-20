const fs = require('fs')
const path = require('path')

const rootDir = __dirname
const sharedDir = path.join(rootDir, 'shared')
const slidesDir = path.join(rootDir, 'slides')

const asset = (p) => `../../${p.replace(/^[\\/]+/, '')}`

const images = {
  architecture: asset('docs/campus-trade-architecture.png'),
  aiClass: asset('docs/campus-trade-ai-class-a4-xl.png'),
  aiSequence: asset('docs/07-ai-sequence.png'),
}

const slides = [
  {
    file: 'slides/01-cover.html',
    label: '封面',
    kicker: '毕业设计答辩 · AI 技术设计重点',
    section: '01 / 20',
    hideTitleBlock: true,
    contentClass: 'cover-layout',
    html: `
      <div class="hero-grid">
        <div class="hero-copy">
          <div class="tag-row" style="margin-bottom:18px">
            <span class="chip">推荐</span>
            <span class="chip">定价</span>
            <span class="chip">审核</span>
            <span class="chip">投诉治理</span>
          </div>
          <h2 class="hero-title">校园二手交易平台</h2>
          <p class="hero-subtitle">把 AI 设计成可落地的业务能力，而不是一个孤立的聊天入口。</p>
          <p class="hero-copy">本次展示重点讲我自己完成的 AI 技术设计：统一 AI 服务封装、站内候选集约束、结构化输出协议、兜底降级和数据治理改造。</p>
          <div class="tag-row" style="margin-top:28px">
            <span class="chip chip--strong">OpenAI-compatible</span>
            <span class="chip chip--strong">Vue 3 + Spring Boot</span>
            <span class="chip chip--strong">WebSocket + JWT</span>
          </div>
        </div>
        <div class="hero-stack">
          <div class="card card--accent">
            <div class="metric-grid metric-grid--2">
              <div class="metric">
                <div class="metric__value">4</div>
                <div class="metric__label">AI 场景</div>
              </div>
              <div class="metric">
                <div class="metric__value">20s</div>
                <div class="metric__label">后端超时</div>
              </div>
            </div>
            <p class="card-note">我把 AI 能力统一成一个后端服务层，覆盖推荐、定价、商品审核和投诉首审。</p>
          </div>
          <div class="card">
            <h3>答辩主线</h3>
            <div class="tag-row">
              <span class="chip">先检索</span>
              <span class="chip">再生成</span>
              <span class="chip">再兜底</span>
              <span class="chip">再落库</span>
            </div>
          </div>
        </div>
      </div>
    `,
    notes: '先用 10 秒说明项目定位，再强调今天只讲 AI 设计，不展开所有业务。',
  },
  {
    file: 'slides/02-why-ai.html',
    label: 'AI 动机',
    kicker: '为什么必须做 AI',
    section: '02 / 20',
    title: 'AI 不是装饰功能',
    subtitle: '它解决的是校园二手交易里最核心的三类问题：推荐难、定价难、治理难。',
    contentClass: 'content-tight',
    html: `
      <div class="grid grid-3">
        ${card('推荐难', '用户只会说“想买一台适合上课记笔记的 iPad”，传统搜索很难理解真实意图。')}
        ${card('定价难', '卖家往往不知道“原价、成色、信誉分、站内相似商品”该怎么一起算。')}
        ${card('治理难', '商品审核和投诉处理全靠人工时，标准不一致、效率低、重复劳动多。')}
      </div>
      <div class="callout">所以我把 AI 定位成“业务辅助引擎”，让它嵌入交易前、中、后三个关键节点。</div>
    `,
    notes: '用一句话解释为什么要做 AI：不是追热点，而是补齐交易链条里的决策能力。',
  },
  {
    file: 'slides/03-stack.html',
    label: '技术栈',
    kicker: '我用到的技术',
    section: '03 / 20',
    title: '技术栈围绕 AI 落地来选',
    subtitle: '前端负责交互，后端负责统一 AI 协议，数据层负责候选集和治理结果落库。',
    html: `
      <div class="grid grid-2">
        ${card('前端', 'Vue 3 / Vite / Pinia / Element Plus<br>负责 AI 表单、结果展示和超时提示。')}
        ${card('后端', 'Spring Boot 3 / Security / JWT / MyBatis-Plus<br>负责统一 AI 接口、鉴权、解析与兜底。')}
        ${card('AI 接入', 'OpenAI-compatible API / RestTemplate / DTO<br>负责定价、推荐、审核、投诉首审。')}
        ${card('存储与实时', 'MySQL / Redis / MinIO / WebSocket / STOMP<br>负责业务数据、缓存、图片和聊天链路。')}
      </div>
    `,
    notes: '这里强调技术选择不是堆名词，而是围绕 AI 设计的链路来选型。',
  },
  {
    file: 'slides/04-architecture.html',
    label: '系统总览',
    kicker: 'AI 放在系统哪里',
    section: '04 / 20',
    title: 'AI 是业务层里的统一能力',
    subtitle: '不是单独起一个“聊天页面”，而是嵌入商品、订单和投诉这些真实业务节点。',
    contentClass: 'content-wide',
    html: `
      <div class="split">
        <div class="img-panel">
          <div class="img-panel__caption">Architecture</div>
          <img src="${images.architecture}" alt="system architecture">
        </div>
        <div class="stack">
          ${card('展示层', '用户交易前台、管理后台、AI 客服页和 Swagger 文档。')}
          ${card('应用层', 'JWT 鉴权、Controller 路由、WebSocket 入口、统一异常处理。')}
          ${card('业务层', '商品、求购、聊天、订单、投诉与 AI 辅助服务协同运行。')}
          ${card('存储层', 'MySQL / Redis / MinIO / Elasticsearch 作为数据与资源底座。')}
        </div>
      </div>
    `,
    notes: '通过架构图把 AI 放到业务层中间位置，而不是独立弹出一个 demo 页面。',
  },
  {
    file: 'slides/05-ai-class.html',
    label: 'AI 类设计',
    kicker: '统一 AI 服务封装',
    section: '05 / 20',
    title: '我把 AI 做成了统一服务层',
    subtitle: '控制器只管接收请求，真正的模型调用、解析、日志和兜底都收敛到一个服务实现里。',
    contentClass: 'content-wide',
    html: `
      <div class="split">
        <div class="img-panel">
          <div class="img-panel__caption">AI Class Diagram</div>
          <img src="${images.aiClass}" alt="ai class diagram">
        </div>
        <div class="stack">
          ${card('AiProperties', 'enabled / apiUrl / apiKey / apiKeyPath / model / timeoutMs / maxTokens / logDir')}
          ${card('AiCustomerServiceController', '对外只暴露定价和推荐两个入口，前端直接调用。')}
          ${card('AiAssistantServiceImpl', '统一负责 prompt 组装、模型请求、解析、fallback、日志。')}
          ${card('DTO 设计', '用结构化返回承载 summary / reason / decision / products，便于程序解析。')}
        </div>
      </div>
    `,
    notes: '重点讲清楚：AI 不是写在 Controller 里的，而是被抽成可配置、可测试的服务层。',
  },
  {
    file: 'slides/06-ai-sequence.html',
    label: 'AI 链路',
    kicker: '先检索，再生成',
    section: '06 / 20',
    title: 'AI 调用链路是有约束的',
    subtitle: '推荐和定价都不是把 prompt 直接丢给模型，而是先筛站内候选，再让模型解释。',
    contentClass: 'content-wide',
    html: `
      <div class="split">
        <div class="img-panel">
          <div class="img-panel__caption">AI Sequence</div>
          <img src="${images.aiSequence}" alt="ai sequence diagram">
        </div>
        <div class="stack">
          ${step(1, '前端提交请求', '用户输入需求、分类、成色或原价。')}
          ${step(2, '业务层先检索', 'ProductService 先拿到站内参考商品或候选商品。')}
          ${step(3, '模型生成', 'AiAssistantServiceImpl 组装 prompt 并调用模型 API。')}
          ${step(4, '结构化返回', '解析文本后封装成 DTO，再返回给前端展示。')}
        </div>
      </div>
    `,
    notes: '这一页把“先检索再生成”的核心思想讲出来，后面所有 AI 场景都沿用它。',
  },
  {
    file: 'slides/07-recommendation.html',
    label: '智能推荐',
    kicker: '场景一',
    section: '07 / 20',
    title: '推荐不是自由生成，而是站内检索后解释',
    subtitle: '我限制模型只能在候选商品里做选择，避免编造站外商品和虚假链接。',
    html: `
      <div class="grid grid-2">
        <div class="stack">
          <div class="code-panel">
            你是校园二手交易平台导购助手。<br>
            你只能基于给定候选商品推荐，不能编造商品。<br><br>
            输出格式：<br>
            SUMMARY: 一句话总结<br>
            ANSWER: 自然语言回复<br>
            RECOMMEND: 商品ID|推荐理由
          </div>
          ${card('输入约束', 'message / category / conditionLevel / limit<br>先由 ProductService 找到站内候选集。')}
        </div>
        <div class="stack">
          ${card('我做的关键点', '把商品 ID 锁定在候选集里，模型只负责排序和解释，不负责“编商品”。')}
          ${card('返回结果', 'summary + answer + products 数组，前端直接渲染推荐卡片和跳转链接。')}
          ${card('防幻觉', '如果推荐项没有命中候选集，就自动回退到站内前排商品。')}
        </div>
      </div>
    `,
    notes: '这一页要强调“推荐质量”不是靠模型发散，而是靠候选约束和格式协议。',
  },
  {
    file: 'slides/08-pricing.html',
    label: '智能定价',
    kicker: '场景二',
    section: '08 / 20',
    title: '定价把 AI 建议和规则兜底结合起来',
    subtitle: '模型负责给解释，规则负责保底，最终给出一个可发布、可理解的价格区间。',
    html: `
      <div class="grid grid-2">
        <div class="stack">
          ${card('AI 输入', '标题、描述、分类、成色、原价、卖家信誉分、站内参考商品。')}
          ${card('输出', '建议价格区间、推荐发布价、2-3 条理由、1 条出售建议。')}
          <div class="callout">推荐价 = 原价 × 成色系数 × 信用修正；区间 = 推荐价 × [0.95, 1.08]</div>
        </div>
        <div class="card card--accent">
          <h3>规则兜底</h3>
          <div class="tag-row" style="margin:14px 0 18px">
            <span class="chip">全新 0.80</span>
            <span class="chip">几乎全新 0.72</span>
            <span class="chip">轻微痕迹 0.62</span>
            <span class="chip">明显痕迹 0.50</span>
          </div>
          <p class="card-note">如果 AI 超时或异常，就直接返回规则估价结果，保证卖家至少能拿到一个可用答案。</p>
        </div>
      </div>
    `,
    notes: '这页重点讲我把 AI 输出和规则估价结合，避免“模型一挂就没法用”。',
  },
  {
    file: 'slides/09-audit.html',
    label: '商品审核',
    kicker: '场景三',
    section: '09 / 20',
    title: '商品审核做成三态，而不是二值判断',
    subtitle: '我没有只做“过 / 不过”，而是保留 REVIEW 给人工复核，避免模型过度自信。',
    html: `
      <div class="grid grid-3">
        ${decisionCard('APPROVE', '商品正常、描述充分、价格合理，可上架。')}
        ${decisionCard('REJECT', '明显违规、风险高或不适合校园交易。')}
        ${decisionCard('REVIEW', '信息不足或风险不确定，转人工复核。')}
      </div>
      <div class="grid grid-2" style="margin-top:18px">
        ${card('审核输入', 'title / description / price / originalPrice / category / conditionLevel / tradeLocation / seller credit')}
        ${card('输出协议', 'DECISION / SUMMARY / REASON<br>程序按前缀解析，而不是让前端猜模型意思。')}
      </div>
    `,
    notes: '审核场景最适合讲“AI + 人工复核”，体现我对治理链路的理解。',
  },
  {
    file: 'slides/10-report.html',
    label: '投诉首审',
    kicker: '场景四',
    section: '10 / 20',
    title: '投诉治理也做成 AI 首审 + 人工复核',
    subtitle: 'AI 负责先分流，复杂纠纷再交给管理员，让系统既高效又可控。',
    html: `
      <div class="grid grid-3">
        ${decisionCard('RESOLVED', '投诉理由充分，平台可给出初步处理结论。')}
        ${decisionCard('REJECTED', '证据明显不足或不成立，直接驳回。')}
        ${decisionCard('ESCALATE', '信息不足以判断，升级给管理员处理。')}
      </div>
      <div class="grid grid-2" style="margin-top:18px">
        ${card('数据落库', 'appeal_level / parent_report_id / decision_source / ai_decision_reason / finalized')}
        ${card('业务意义', '把重复性的初审交给 AI，把真正需要裁决的复杂问题留给人工。')}
      </div>
    `,
    notes: '这一页要说明 AI 不是替代管理，而是辅助治理，减轻人工初审压力。',
  },
  {
    file: 'slides/11-prompt-dto.html',
    label: 'Prompt 设计',
    kicker: '结构化输出',
    section: '11 / 20',
    title: '我先定义输出协议，再让模型回答',
    subtitle: '这样前端和后端都能稳定解析，不会因为模型换句话说法就把业务打乱。',
    html: `
      <div class="grid grid-2">
        <div class="stack">
          <div class="code-panel">
            SUMMARY: 一句话总结<br>
            ANSWER: 对用户的自然语言回复<br>
            RECOMMEND: 商品ID|推荐理由<br><br>
            DECISION: APPROVED / REJECTED / REVIEW<br>
            DECISION: RESOLVED / REJECTED / ESCALATE
          </div>
          ${card('解析方式', '按前缀读取字段，再映射到 DTO。解析失败时直接走兜底，不把不稳定文本交给前端。')}
        </div>
        <div class="stack">
          ${card('结构化返回', 'AiSuggestionResponse / AiChatResponseDTO / AiProductAuditDecisionDTO / AiReportDecisionDTO')}
          ${card('统一字段', 'enabled / success / scene / title / summary / reason / rawContent / errorMessage')}
          ${card('价值', 'UI 层只关心结果，不关心模型回答时用了什么措辞。')}
        </div>
      </div>
    `,
    notes: '这页是技术核心之一：把大模型输出收束成可编程协议。',
  },
  {
    file: 'slides/12-guardrail.html',
    label: '防幻觉',
    kicker: '业务边界',
    section: '12 / 20',
    title: '防幻觉的关键是把边界写进系统里',
    subtitle: '我让模型只做解释，不让它决定数据来源；所有商品 ID 都必须来自候选集。',
    html: `
      <div class="grid grid-4">
        ${card('只用站内候选', '推荐结果只允许返回 ProductService 预先筛选出来的商品。')}
        ${card('不编造商品', '模型不能生成站外链接、虚构商品或不存在的 ID。')}
        ${card('候选过滤', '返回时再做一次 productId 校验，没命中就丢弃。')}
        ${card('结果回退', '没有有效推荐时，直接返回站内前排商品。')}
      </div>
      <div class="callout">我的做法不是“让模型更聪明”，而是“让模型更守规矩”。</div>
    `,
    notes: '这里要讲清楚：AI 能力的边界是系统设计的一部分，不是提示词里一句话就能解决的。',
  },
  {
    file: 'slides/13-fallback.html',
    label: '兜底策略',
    kicker: '可用性设计',
    section: '13 / 20',
    title: 'AI 不可用时，系统也要能工作',
    subtitle: '我把“未配置、超时、返回格式异常”都当成正常路径处理，而不是异常崩掉。',
    html: `
      <div class="grid grid-2">
        <div class="stack">
          ${step(1, '未配置', 'enabled=false 或 apiKey 缺失时，返回规则建议。')}
          ${step(2, '超时', '后端 20s 超时、前端 25s 超时，提示用户稍后重试。')}
          ${step(3, '格式异常', '输出不符合前缀协议时，直接走 fallback。')}
        </div>
        <div class="stack">
          ${card('推荐兜底', '返回站内候选商品的前几项，并给出基础推荐理由。')}
          ${card('定价兜底', '按原价、成色系数和信誉修正做规则估价。')}
          ${card('审核兜底', '商品审核和投诉首审都优先转人工，保证治理可控。')}
        </div>
      </div>
    `,
    notes: '这页要突出工程化：可用性不是“有 AI 就行”，而是 AI 挂了系统还能继续跑。',
  },
  {
    file: 'slides/14-config-test.html',
    label: '配置与测试',
    kicker: '工程化落地',
    section: '14 / 20',
    title: '把 AI 做成可配置、可测试的模块',
    subtitle: '模型地址、Key、超时、最大 token、日志目录都从配置里读，测试里也把各种边界场景补齐了。',
    html: `
      <div class="grid grid-2">
        ${card('AiProperties', 'enabled / apiUrl / apiKey / apiKeyPath / model / timeoutMs / maxTokens / logDir')}
        ${card('测试覆盖', '输出文本解析、Key 文件加载、top-level output_text、异常 payload fallback。')}
        ${card('日志', '按场景写入日志文件，便于排查 prompt 和模型响应问题。')}
        ${card('我关注的点', 'AI 不仅要“能跑”，还要能定位、能恢复、能回归测试。')}
      </div>
    `,
    notes: '这里强调工程化：配置化、可测试、可观察，是 AI 能上线的前提。',
  },
  {
    file: 'slides/15-data-governance.html',
    label: '数据治理',
    kicker: '数据落库',
    section: '15 / 20',
    title: 'AI 结果必须进入数据治理层',
    subtitle: '如果结论只停留在页面上，就没法审计、没法复盘，也没法支撑二次处理。',
    html: `
      <div class="grid grid-3">
        ${tableCard('product', ['audit_source', 'ai_audit_reason', 'manual_review_recommended'], '商品审核来源和 AI 理由都入库')}
        ${tableCard('report', ['appeal_level', 'parent_report_id', 'decision_source', 'ai_decision_reason', 'finalized'], '投诉治理结果可追踪')}
        ${tableCard('orders', ['payment_status', 'refund_status', 'source_path'], '订单支持支付 / 退款 / 来源追溯')}
      </div>
      <div class="callout">我理解的 AI 设计，不只是“调用模型”，还包括“让模型结论可追踪、可审计、可复盘”。</div>
    `,
    notes: '这一页把 AI 和数据库治理连起来，这是答辩里很加分的点。',
  },
  {
    file: 'slides/16-frontend.html',
    label: '前端接入',
    kicker: '前后端联调',
    section: '16 / 20',
    title: '前端只负责好用，复杂度留给后端',
    subtitle: 'AI 客服页做成两个 tab：推荐和定价。表单校验、超时提示和结果状态都在前端收口。',
    html: `
      <div class="mock-ui">
        <div class="tab-bar">
          <div class="tab is-active">商品推荐</div>
          <div class="tab">价格建议</div>
        </div>
        <div class="mock-pane">
          <div class="mock-form">
            <div class="mock-label">想买什么</div>
            <div class="mock-field mock-field--lg"></div>
            <div class="mock-badges">
              <span class="mock-badge">分类</span>
              <span class="mock-badge">成色</span>
              <span class="mock-badge">推荐数量</span>
            </div>
            <div class="mock-field"></div>
          </div>
          <div class="mock-result">
            <div class="result-title">AI 生成结果</div>
            <div class="mock-field mock-field--lg"></div>
            <div class="mock-badges">
              <span class="mock-badge">AI 生成</span>
              <span class="mock-badge">兜底结果</span>
              <span class="mock-badge">超时提示</span>
            </div>
          </div>
        </div>
      </div>
      <div class="grid grid-2" style="margin-top:18px">
        ${card('前端接口', '/api/ai/customer-service/chat<br>/api/ai/customer-service/pricing')}
        ${card('体验设计', '结果区区分 AI 生成和兜底结果，避免用户误以为所有结果都来自模型。')}
      </div>
    `,
    notes: '这里说明前端不是简单展示，而是明确区分 AI 生成和兜底结果。',
  },
  {
    file: 'slides/17-highlights.html',
    label: '亮点',
    kicker: '我完成了什么',
    section: '17 / 20',
    title: '我主要完成的 AI 亮点',
    subtitle: '不是“接了一个接口”，而是把 AI 做成了能进入真实业务流程的模块。',
    html: `
      <div class="grid grid-2">
        ${card('统一服务封装', '把 AI 请求、解析、日志、配置、兜底收敛进一个后端服务。')}
        ${card('站内检索 + 生成', '先找候选商品，再让模型解释和排序，降低幻觉风险。')}
        ${card('治理链路落库', '把审核、投诉和二次投诉都设计成可追踪的治理流程。')}
        ${card('前后端联调', '把 AI 页面、DTO、超时处理和业务接口连成完整闭环。')}
      </div>
    `,
    notes: '这一页尽量用第一人称，突出你自己的贡献。',
  },
  {
    file: 'slides/18-challenge.html',
    label: '难点',
    kicker: '真实难点',
    section: '18 / 20',
    title: '最难的不是调接口，而是稳住整个链路',
    subtitle: '我遇到的核心问题，是模型输出不稳定、业务边界不清晰、以及服务不可用时怎么办。',
    html: `
      <div class="grid grid-3">
        ${card('输出不稳定', '用固定前缀协议、DTO 解析和单元测试来兜住。')}
        ${card('边界不清晰', '把“只能用站内候选”写进系统，而不是只写在提示词里。')}
        ${card('服务不可用', '超时、未配置、格式异常都走 fallback，不让主链路崩掉。')}
      </div>
      <div class="callout">AI 工程化的本质，是把“不确定性”变成“可控分支”。</div>
    `,
    notes: '讲难点时不要发散，围绕“稳定性、边界、可用性”三个词说就够。',
  },
  {
    file: 'slides/19-gain.html',
    label: '收获',
    kicker: '项目收获',
    section: '19 / 20',
    title: '这次项目让我真正理解了 AI 怎么落地',
    subtitle: '我收获的不只是一个功能，而是一套把 AI 放进业务系统的设计方法。',
    html: `
      <div class="grid grid-3">
        ${card('方法论', '先限定输入，再限定输出，最后再讨论模型效果。')}
        ${card('工程化', '配置、日志、测试、回退和数据落库，缺一不可。')}
        ${card('业务理解', '推荐、定价、审核、投诉本质上都是“半结构化决策问题”。')}
      </div>
      <div class="callout">如果后续再扩展，我也知道该怎么继续加搜索优化、推荐排序和治理规则了。</div>
    `,
    notes: '收获页要落在“方法论”和“工程化”上，不要只说“学到了很多”。',
  },
  {
    file: 'slides/20-end.html',
    label: '结束',
    kicker: '谢谢',
    section: '20 / 20',
    hideTitleBlock: true,
    contentClass: 'end-layout',
    html: `
      <div class="end-card">
        <p class="end-kicker">Q & A</p>
        <h2 class="end-title">谢谢</h2>
        <p class="end-copy">如果需要，我可以继续展开讲：AI 推荐、AI 定价、AI 审核、投诉治理这四部分的实现细节。</p>
        <div class="tag-row" style="margin-top:24px">
          <span class="chip chip--strong">统一 AI 服务</span>
          <span class="chip chip--strong">结构化输出</span>
          <span class="chip chip--strong">兜底降级</span>
          <span class="chip chip--strong">数据治理</span>
        </div>
      </div>
    `,
    notes: '结束页简洁收尾，留出答辩问答空间。',
  },
]

function card(title, body) {
  return `
    <div class="card">
      <h3>${title}</h3>
      <p>${body}</p>
    </div>
  `
}

function decisionCard(label, body) {
  return `
    <div class="card decision-card">
      <div class="decision-pill">${label}</div>
      <p>${body}</p>
    </div>
  `
}

function step(num, title, body) {
  return `
    <div class="step">
      <div class="step__num">${num}</div>
      <h3>${title}</h3>
      <p>${body}</p>
    </div>
  `
}

function tableCard(title, keys, caption) {
  return `
    <div class="card table-card">
      <h3>${title}</h3>
      <div class="table-keys">${keys.map((key) => `<span class="table-keychip">${key}</span>`).join('')}</div>
      <p>${caption}</p>
    </div>
  `
}

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function renderSlide(slide, index) {
  const titleBlock = slide.hideTitleBlock
    ? ''
    : `
      <section class="title-block ${slide.titleBlockClass || ''}">
        <p class="overline">${slide.overline || 'AI 技术设计'}</p>
        <h1 class="title">${slide.title}</h1>
        <p class="subtitle">${slide.subtitle || ''}</p>
      </section>
    `

  return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=1920, initial-scale=1.0">
  <title>${escapeHtml(slide.title || slide.kicker || 'Campus Trade')}</title>
  <link rel="stylesheet" href="../shared/tokens.css">
  <style>${slide.extraStyle || ''}</style>
</head>
<body>
  <div class="page">
    <div class="bg-orb bg-orb--one"></div>
    <div class="bg-orb bg-orb--two"></div>
    <div class="bg-grid"></div>
    <header class="chrome">
      <div class="chrome__left">
        <span class="eyebrow">${escapeHtml(slide.kicker || 'AI 技术设计')}</span>
      </div>
      <div class="chrome__right">${escapeHtml(slide.section || `${String(index + 1).padStart(2, '0')} / ${String(slides.length).padStart(2, '0')}`)}</div>
    </header>
    ${titleBlock}
    <main class="content ${slide.contentClass || ''}">
      ${slide.html}
    </main>
    <footer class="page-footer">
      <span>校园二手交易平台 · AI 设计版</span>
      <span>${String(index + 1).padStart(2, '0')}</span>
    </footer>
    <aside class="speaker-notes">${escapeHtml(slide.notes || '')}</aside>
  </div>
</body>
</html>`
}

function sharedTokens() {
  return `
:root {
  --bg: #eff6ff;
  --ink: #10253f;
  --ink-soft: #204264;
  --muted: #5c7897;
  --line: #d6e6fb;
  --surface: rgba(255,255,255,0.9);
  --surface-strong: #ffffff;
  --primary: #1560d7;
  --primary-2: #53a8ff;
  --accent: #00a5ff;
  --accent-soft: rgba(21, 96, 215, 0.12);
  --shadow: 0 18px 48px rgba(16, 60, 120, 0.10);
  --radius-xl: 32px;
  --radius-lg: 24px;
  --radius-md: 18px;
}

* { box-sizing: border-box; }
html, body {
  width: 100%;
  height: 100%;
  margin: 0;
  overflow: hidden;
  background:
    radial-gradient(circle at 14% 14%, rgba(83,168,255,0.18), transparent 22%),
    radial-gradient(circle at 88% 16%, rgba(0,165,255,0.16), transparent 20%),
    linear-gradient(180deg, #f8fbff 0%, #eef5ff 100%);
  color: var(--ink);
  font-family: "PingFang SC", "Microsoft YaHei", "Noto Sans SC", "Segoe UI", sans-serif;
}
body {
  width: 1920px;
  height: 1080px;
}
a { color: inherit; text-decoration: none; }
code, pre {
  font-family: Consolas, "SFMono-Regular", "Courier New", monospace;
}
.page {
  position: relative;
  width: 1920px;
  height: 1080px;
  padding: 56px 80px 58px;
  overflow: hidden;
}
.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  pointer-events: none;
}
.bg-orb--one {
  right: -180px;
  top: -140px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(83,168,255,0.28), rgba(83,168,255,0) 70%);
}
.bg-orb--two {
  left: -160px;
  bottom: -180px;
  width: 460px;
  height: 460px;
  background: radial-gradient(circle, rgba(21,96,215,0.18), rgba(21,96,215,0) 72%);
}
.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(21,96,215,0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(21,96,215,0.05) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: radial-gradient(circle at center, rgba(0,0,0,0.65), transparent 82%);
  pointer-events: none;
}
.chrome, .title-block, .content, .page-footer {
  position: relative;
  z-index: 1;
}
.chrome {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}
.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-radius: 999px;
  border: 1px solid rgba(21,96,215,0.18);
  background: rgba(255,255,255,0.72);
  color: var(--primary);
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}
.chrome__right {
  color: var(--muted);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.08em;
}
.title-block {
  max-width: 1120px;
  margin-bottom: 24px;
}
.overline {
  margin: 0 0 10px;
  color: var(--primary);
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}
.title {
  margin: 0 0 12px;
  font-size: 64px;
  line-height: 1.05;
  letter-spacing: -0.04em;
  font-weight: 900;
}
.subtitle {
  margin: 0;
  max-width: 1060px;
  color: var(--muted);
  font-size: 22px;
  line-height: 1.65;
}
.content {
  display: block;
  height: calc(100% - 220px);
}
.content-tight { height: calc(100% - 220px); }
.content-wide { height: calc(100% - 220px); }
.cover-layout { height: calc(100% - 120px); }
.end-layout { height: calc(100% - 120px); display: flex; align-items: center; justify-content: center; }

.hero-grid {
  display: grid;
  grid-template-columns: 1.05fr .95fr;
  gap: 26px;
  height: 100%;
  align-items: stretch;
}
.hero-copy {
  padding: 18px 8px 0 0;
}
.hero-title {
  margin: 0 0 14px;
  font-size: 98px;
  line-height: .95;
  letter-spacing: -0.05em;
  font-weight: 900;
}
.hero-subtitle {
  margin: 0 0 14px;
  font-size: 28px;
  line-height: 1.5;
  color: var(--ink-soft);
  font-weight: 700;
}
.hero-copy p.hero-copy {
  margin: 0;
  max-width: 920px;
  font-size: 22px;
  line-height: 1.75;
  color: var(--muted);
}
.hero-stack {
  display: grid;
  gap: 18px;
  align-content: start;
}
.end-card {
  width: min(980px, 100%);
  padding: 48px 54px;
  border-radius: 38px;
  background: rgba(255,255,255,0.88);
  border: 1px solid var(--line);
  box-shadow: var(--shadow);
}
.end-kicker {
  margin: 0 0 10px;
  color: var(--primary);
  font-size: 18px;
  letter-spacing: 0.18em;
  font-weight: 900;
  text-transform: uppercase;
}
.end-title {
  margin: 0 0 12px;
  font-size: 88px;
  line-height: 1;
  font-weight: 900;
  letter-spacing: -0.05em;
}
.end-copy {
  margin: 0;
  color: var(--muted);
  font-size: 24px;
  line-height: 1.72;
}

.split {
  display: grid;
  grid-template-columns: 1.1fr .9fr;
  gap: 22px;
  align-items: stretch;
}
.stack {
  display: grid;
  gap: 18px;
  align-content: start;
}
.card, .img-panel, .mock-ui {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow);
}
.card {
  padding: 22px 24px;
  backdrop-filter: blur(6px);
}
.card--accent {
  background: linear-gradient(180deg, rgba(255,255,255,0.96), rgba(238,246,255,0.96));
}
.card h3 {
  margin: 0 0 12px;
  font-size: 26px;
  line-height: 1.2;
}
.card p {
  margin: 0;
  font-size: 18px;
  line-height: 1.72;
  color: var(--muted);
}
.card-note {
  margin-top: 14px;
  color: var(--ink-soft);
  font-size: 17px;
  line-height: 1.7;
}
.grid {
  display: grid;
  gap: 18px;
}
.grid-2 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
.grid-3 { grid-template-columns: repeat(3, minmax(0, 1fr)); }
.grid-4 { grid-template-columns: repeat(4, minmax(0, 1fr)); }
.metric-grid {
  display: grid;
  gap: 14px;
}
.metric-grid--2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}
.metric__value {
  font-size: 58px;
  line-height: 1;
  font-weight: 900;
  color: var(--primary);
}
.metric__label {
  margin-top: 8px;
  color: var(--muted);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.06em;
}
.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 16px;
  border-radius: 999px;
  background: #eef5ff;
  color: #245a99;
  border: 1px solid #d4e5ff;
  font-size: 15px;
  font-weight: 800;
}
.chip--strong {
  background: linear-gradient(135deg, rgba(21,96,215,0.12), rgba(83,168,255,0.10));
  color: var(--primary);
}
.callout {
  padding: 20px 24px;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(21,96,215,0.12), rgba(0,165,255,0.08));
  border: 1px solid rgba(21,96,215,0.16);
  color: var(--ink);
  font-size: 22px;
  line-height: 1.65;
  font-weight: 800;
}
.bullet-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 12px;
}
.bullet-list li {
  position: relative;
  padding-left: 24px;
  font-size: 18px;
  line-height: 1.68;
  color: var(--muted);
}
.bullet-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 11px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(180deg, var(--primary), var(--accent));
  box-shadow: 0 0 0 6px rgba(21,96,215,0.10);
}
.step {
  position: relative;
  padding: 18px 18px 18px 68px;
  border-radius: 24px;
  background: rgba(255,255,255,0.88);
  border: 1px solid var(--line);
  box-shadow: var(--shadow);
}
.step h3 {
  margin: 0 0 8px;
  font-size: 22px;
}
.step p {
  margin: 0;
  color: var(--muted);
  font-size: 16px;
  line-height: 1.65;
}
.step__num {
  position: absolute;
  left: 18px;
  top: 18px;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, var(--primary), var(--primary-2));
  color: #fff;
  font-size: 16px;
  font-weight: 900;
}
.code-panel {
  padding: 24px 26px;
  border-radius: 28px;
  background: #0f2440;
  color: #edf5ff;
  border: 1px solid rgba(95,163,255,0.28);
  box-shadow: var(--shadow);
  font-size: 18px;
  line-height: 1.8;
}
.code-panel code {
  color: #7dd2ff;
  font-weight: 700;
}
.img-panel {
  padding: 18px;
  display: grid;
  gap: 10px;
}
.img-panel__caption {
  padding: 4px 4px 0;
  font-size: 15px;
  color: var(--muted);
  letter-spacing: 0.12em;
  text-transform: uppercase;
  font-weight: 800;
}
.img-panel img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 22px;
  background: #fff;
}
.table-card .table-keys {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 6px 0 14px;
}
.table-keychip, .mock-badge {
  display: inline-flex;
  align-items: center;
  padding: 8px 11px;
  border-radius: 999px;
  background: #eef5ff;
  color: #245a99;
  border: 1px solid #d7e8ff;
  font-size: 14px;
  font-weight: 800;
}
.decision-card {
  min-height: 210px;
}
.decision-pill {
  display: inline-flex;
  align-items: center;
  padding: 10px 14px;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--primary), var(--primary-2));
  color: #fff;
  font-size: 15px;
  font-weight: 900;
  letter-spacing: 0.08em;
  margin-bottom: 14px;
}
.mock-ui {
  padding: 18px;
}
.tab-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}
.tab {
  padding: 12px 18px;
  border-radius: 16px;
  background: #edf4ff;
  color: #325c92;
  font-size: 16px;
  font-weight: 900;
}
.tab.is-active {
  background: linear-gradient(135deg, var(--primary), var(--primary-2));
  color: #fff;
}
.mock-pane {
  display: grid;
  grid-template-columns: 1.03fr .97fr;
  gap: 14px;
}
.mock-form, .mock-result {
  padding: 18px;
  border-radius: 22px;
  background: #f8fbff;
  border: 1px solid var(--line);
}
.mock-label, .result-title {
  font-size: 15px;
  font-weight: 900;
  color: var(--primary);
  letter-spacing: 0.06em;
  text-transform: uppercase;
}
.mock-field {
  height: 46px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #d7e6f9;
  margin-top: 12px;
}
.mock-field--lg {
  height: 108px;
}
.mock-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}
.result-title {
  margin-bottom: 10px;
}
.page-footer {
  position: absolute;
  left: 80px;
  right: 80px;
  bottom: 24px;
  display: flex;
  justify-content: space-between;
  color: var(--muted);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.08em;
}
.speaker-notes {
  display: none;
}
`
}

function deckIndex() {
  const manifest = slides
    .map((slide) => `    { file: "${slide.file}", label: "${slide.label}" }`)
    .join(',\n')
  return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AI 技术设计答辩</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body {
      width: 100%;
      height: 100%;
      overflow: hidden;
      background: #071324;
      font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
    }
    #stage {
      position: fixed;
      top: 50%;
      left: 50%;
      transform-origin: top left;
      will-change: transform;
      background: #fff;
      box-shadow: 0 24px 80px rgba(0,0,0,0.45);
    }
    iframe {
      width: 100%;
      height: 100%;
      border: 0;
      display: block;
      background: #fff;
    }
    .counter {
      position: fixed;
      right: 22px;
      bottom: 20px;
      z-index: 100;
      padding: 8px 14px;
      border-radius: 999px;
      background: rgba(7, 19, 36, 0.7);
      color: #fff;
      font-size: 13px;
      letter-spacing: 0.04em;
      font-variant-numeric: tabular-nums;
    }
    .nav-zone {
      position: fixed;
      top: 0;
      bottom: 0;
      width: 15%;
      z-index: 50;
      cursor: pointer;
    }
    .nav-zone.left { left: 0; }
    .nav-zone.right { right: 0; }
    @media print {
      @page { size: 1920px 1080px; margin: 0; }
      html, body { background: #fff; overflow: visible; }
      #stage, .counter, .nav-zone { display: none !important; }
      .print-stack { display: block; }
      .print-stack iframe {
        width: 1920px;
        height: 1080px;
        page-break-after: always;
      }
    }
  </style>
</head>
<body>
  <div id="stage"><iframe id="frame" src="about:blank"></iframe></div>
  <div class="nav-zone left" id="navL"></div>
  <div class="nav-zone right" id="navR"></div>
  <div class="counter" id="counter">1 / ${slides.length}</div>
  <div class="print-stack" id="printStack" style="display:none"></div>
  <script>
    (function () {
      const W = 1920;
      const H = 1080;
      const deck = [
${manifest}
      ];
      const stage = document.getElementById('stage');
      const frame = document.getElementById('frame');
      const counter = document.getElementById('counter');
      const printStack = document.getElementById('printStack');
      const storageKey = 'campus-trade-ai-deck-' + location.pathname;
      let current = 0;

      stage.style.width = W + 'px';
      stage.style.height = H + 'px';

      function fit() {
        const s = Math.min(window.innerWidth / W, window.innerHeight / H);
        const x = (window.innerWidth - W * s) / 2;
        const y = (window.innerHeight - H * s) / 2;
        stage.style.transform = 'translate(' + x + 'px,' + y + 'px) scale(' + s + ')';
      }

      function show(idx) {
        if (idx < 0 || idx >= deck.length) return;
        current = idx;
        frame.src = deck[idx].file;
        counter.textContent = (idx + 1) + ' / ' + deck.length + ' · ' + (deck[idx].label || '');
        try { localStorage.setItem(storageKey, String(idx)); } catch (_) {}
        if (location.hash !== '#' + (idx + 1)) {
          history.replaceState(null, '', '#' + (idx + 1));
        }
      }

      function next() { show(Math.min(current + 1, deck.length - 1)); }
      function prev() { show(Math.max(current - 1, 0)); }

      window.addEventListener('resize', fit);
      document.addEventListener('keydown', (e) => {
        if (e.target.tagName === 'INPUT' || e.target.tagName === 'TEXTAREA') return;
        switch (e.key) {
          case 'ArrowRight':
          case ' ':
          case 'PageDown':
            e.preventDefault(); next(); break;
          case 'ArrowLeft':
          case 'PageUp':
            e.preventDefault(); prev(); break;
          case 'Home':
            e.preventDefault(); show(0); break;
          case 'End':
            e.preventDefault(); show(deck.length - 1); break;
          case 'p':
          case 'P':
            window.print(); break;
          default:
            if (e.key >= '1' && e.key <= '9') {
              const i = parseInt(e.key, 10) - 1;
              if (i < deck.length) {
                e.preventDefault();
                show(i);
              }
            }
        }
      });
      document.getElementById('navL').addEventListener('click', prev);
      document.getElementById('navR').addEventListener('click', next);

      window.addEventListener('hashchange', () => {
        const match = location.hash.match(/^#(\\d+)$/);
        if (match) show(Math.min(parseInt(match[1], 10) - 1, deck.length - 1));
      });

      const hashMatch = location.hash.match(/^#(\\d+)$/);
      if (hashMatch) {
        current = Math.min(parseInt(hashMatch[1], 10) - 1, deck.length - 1);
      } else {
        try {
          const v = parseInt(localStorage.getItem(storageKey), 10);
          if (!isNaN(v) && v >= 0 && v < deck.length) current = v;
        } catch (_) {}
      }
      fit();
      show(current);

      window.addEventListener('beforeprint', () => {
        printStack.innerHTML = '';
        deck.forEach((item) => {
          const iframe = document.createElement('iframe');
          iframe.src = item.file;
          printStack.appendChild(iframe);
        });
        printStack.style.display = 'block';
        document.getElementById('stage').style.display = 'none';
      });
      window.addEventListener('afterprint', () => {
        printStack.innerHTML = '';
        printStack.style.display = 'none';
        document.getElementById('stage').style.display = '';
      });
    })();
  </script>
</body>
</html>`
}

function speechNotes() {
  const lines = [
    '# 5 分钟讲稿提纲',
    '',
    '建议节奏：封面和结尾各 10 秒，中间每页 12-18 秒，重点放在第 6-15 页。',
    '',
  ]

  slides.forEach((slide, index) => {
    lines.push(`## ${String(index + 1).padStart(2, '0')} ${slide.label}`)
    lines.push(slide.notes || '略')
    lines.push('')
  })

  return lines.join('\n')
}

function ensureDir(dir) {
  fs.mkdirSync(dir, { recursive: true })
}

function main() {
  ensureDir(sharedDir)
  ensureDir(slidesDir)
  fs.writeFileSync(path.join(sharedDir, 'tokens.css'), sharedTokens(), 'utf8')
  fs.writeFileSync(path.join(rootDir, 'index.html'), deckIndex(), 'utf8')
  fs.writeFileSync(path.join(rootDir, 'speech-notes.md'), speechNotes(), 'utf8')
  slides.forEach((slide, index) => {
    fs.writeFileSync(path.join(rootDir, slide.file), renderSlide(slide, index), 'utf8')
  })
  console.log(`Generated ${slides.length} slides in ${rootDir}`)
}

main()
