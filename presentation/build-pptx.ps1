$ErrorActionPreference = 'Stop'

$OutputPath = if ($env:PPTX_OUTPUT_PATH) { $env:PPTX_OUTPUT_PATH } else { Join-Path ([Environment]::GetFolderPath('Desktop')) '2022414130111黄海森毕业答辩PPT.pptx' }
Add-Type -AssemblyName System.Drawing

$ppLayoutBlank = 12
$ppSaveAsOpenXMLPresentation = 24
$msoTextOrientationHorizontal = 1
$msoFalse = 0
$msoTrue = -1
$msoShapeRectangle = 1
$msoShapeRoundedRectangle = 5
$msoShapeOval = 9
$ppAlignLeft = 1
$ppAlignCenter = 2
$ppAlignRight = 3
$msoAutoSizeTextToFitShape = 2

$Theme = @{
    Bg = '#FFFFFF'
    Ink = '#10253F'
    InkSoft = '#204264'
    Muted = '#5C7897'
    Line = '#D6E6FB'
    Surface = '#FFFFFF'
    SurfaceBlue = '#F7FBFF'
    Primary = '#1560D7'
    PrimarySoft = '#EAF3FF'
    Accent = '#53A8FF'
    Accent2 = '#00A5FF'
    Strong = '#0E4CB3'
}

function Get-OleColor([string]$Hex) {
    $color = [System.Drawing.ColorTranslator]::FromHtml($Hex)
    return [int]($color.R + 256 * $color.G + 65536 * $color.B)
}

function Set-ShapeFill($shape, [string]$Hex, [int]$Transparency = 0) {
    $shape.Fill.Visible = $msoTrue
    $shape.Fill.Solid()
    $shape.Fill.ForeColor.RGB = Get-OleColor $Hex
    $shape.Fill.Transparency = $Transparency / 100.0
}

function Set-ShapeLine($shape, [string]$Hex = $null, [double]$Weight = 1, [int]$Transparency = 0) {
    if ([string]::IsNullOrWhiteSpace($Hex)) {
        $shape.Line.Visible = $msoFalse
        return
    }
    $shape.Line.Visible = $msoTrue
    $shape.Line.ForeColor.RGB = Get-OleColor $Hex
    $shape.Line.Weight = $Weight
    $shape.Line.Transparency = $Transparency / 100.0
}

function Add-Rect($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Fill, [string]$Line = $null, [double]$Weight = 1) {
    $shape = $slide.Shapes.AddShape($msoShapeRoundedRectangle, $Left, $Top, $Width, $Height)
    Set-ShapeFill $shape $Fill
    Set-ShapeLine $shape $Line $Weight
    return $shape
}

function Add-Oval($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Fill, [int]$Transparency = 50) {
    $shape = $slide.Shapes.AddShape($msoShapeOval, $Left, $Top, $Width, $Height)
    Set-ShapeFill $shape $Fill $Transparency
    Set-ShapeLine $shape $null
    return $shape
}

function Add-TextBox(
    $slide,
    [double]$Left,
    [double]$Top,
    [double]$Width,
    [double]$Height,
    [string]$Text,
    [int]$FontSize = 20,
    [string]$FontName = 'Microsoft YaHei',
    [string]$Color = '#10253F',
    [int]$Align = 1,
    [switch]$Bold,
    [switch]$Italic
) {
    try {
        $shape = $slide.Shapes.AddTextbox($msoTextOrientationHorizontal, $Left, $Top, $Width, $Height)
    } catch {
        throw "Add-TextBox failed: left=$Left top=$Top width=$Width height=$Height text=$Text"
    }
    $shape.TextFrame.MarginLeft = 0
    $shape.TextFrame.MarginRight = 0
    $shape.TextFrame.MarginTop = 0
    $shape.TextFrame.MarginBottom = 0
    try { $shape.TextFrame.WordWrap = $msoTrue } catch {}
    $shape.Line.Visible = $msoFalse
    $shape.Fill.Visible = $msoFalse
    $shape.TextFrame.TextRange.Text = $Text
    $range = $shape.TextFrame.TextRange
    $range.Font.Name = $FontName
    $range.Font.Size = $FontSize
    $range.Font.Bold = $(if ($Bold) { $msoTrue } else { $msoFalse })
    $range.Font.Italic = $(if ($Italic) { $msoTrue } else { $msoFalse })
    $range.Font.Color.RGB = Get-OleColor $Color
    $range.ParagraphFormat.Alignment = $Align
    try { $shape.TextFrame2.WordWrap = $msoTrue } catch {}
    try { $shape.TextFrame2.AutoSize = $msoAutoSizeTextToFitShape } catch {}
    return $shape
}

function Add-Card($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Title, [string]$Body, [string]$Fill = '#FFFFFF') {
    Add-Rect $slide $Left $Top $Width $Height $Fill $Theme.Line 1.2 | Out-Null
    Add-TextBox $slide ($Left + 18) ($Top + 14) ($Width - 36) 32 $Title 24 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    Add-TextBox $slide ($Left + 18) ($Top + 52) ($Width - 36) ($Height - 60) $Body 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
}

function Add-Chip($slide, [double]$Left, [double]$Top, [double]$Width, [string]$Text, [string]$Fill = '#EAF3FF', [string]$TextColor = '#245A99') {
    Add-Rect $slide $Left $Top $Width 30 $Fill '#D7E8FF' 1 | Out-Null
    Add-TextBox $slide $Left ($Top + 5) $Width 18 $Text 20 'Microsoft YaHei' $TextColor 2 -Bold | Out-Null
}

function Add-StepCard($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [int]$No, [string]$Title, [string]$Body) {
    Add-Rect $slide $Left $Top $Width $Height '#FFFFFF' $Theme.Line 1.1 | Out-Null
    $bubble = $slide.Shapes.AddShape($msoShapeOval, $Left + 14, $Top + 14, 34, 34)
    Set-ShapeFill $bubble $Theme.Primary
    Set-ShapeLine $bubble $null
    Add-TextBox $slide ($Left + 14) ($Top + 21) 34 16 "$No" 20 'Microsoft YaHei' '#FFFFFF' 2 -Bold | Out-Null
    Add-TextBox $slide ($Left + 58) ($Top + 14) ($Width - 72) 26 $Title 24 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    Add-TextBox $slide ($Left + 58) ($Top + 44) ($Width - 72) ($Height - 50) $Body 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
}

function Add-DecisionCard($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Label, [string]$Body) {
    Add-Rect $slide $Left $Top $Width $Height '#FFFFFF' $Theme.Line 1.1 | Out-Null
    Add-Rect $slide ($Left + 18) ($Top + 16) 110 30 $Theme.Primary $null 0 | Out-Null
    Add-TextBox $slide ($Left + 18) ($Top + 22) 110 16 $Label 20 'Microsoft YaHei' '#FFFFFF' 2 -Bold | Out-Null
    Add-TextBox $slide ($Left + 18) ($Top + 56) ($Width - 36) ($Height - 64) $Body 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
}

function Add-Callout($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Text) {
    Add-Rect $slide $Left $Top $Width $Height '#EEF5FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide ($Left + 20) ($Top + 16) ($Width - 40) ($Height - 20) $Text 22 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
}

function Add-PicturePanel($slide, [string]$ImagePath, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Caption) {
    Add-Rect $slide $Left $Top $Width $Height '#FFFFFF' $Theme.Line 1.2 | Out-Null
    Add-TextBox $slide ($Left + 16) ($Top + 10) ($Width - 32) 22 $Caption 20 'Microsoft YaHei' $Theme.Muted 1 -Bold | Out-Null
    $imgTop = $Top + 28
    $imgHeight = $Height - 40
    $slide.Shapes.AddPicture($ImagePath, $msoFalse, $msoTrue, ($Left + 12), $imgTop, ($Width - 24), $imgHeight) | Out-Null
}

function Add-MockBadge($slide, [double]$Left, [double]$Top, [string]$Text) {
    Add-Chip $slide $Left $Top 58 $Text '#EEF5FF' '#245A99'
}

function Add-FlowBox($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height, [string]$Text, [int]$FontSize = 20, [switch]$Dashed) {
    $shape = $slide.Shapes.AddShape($msoShapeRectangle, $Left, $Top, $Width, $Height)
    Set-ShapeFill $shape '#FFFFFF'
    Set-ShapeLine $shape '#AFC9EB' 1
    if ($Dashed) {
        try { $shape.Line.DashStyle = 4 } catch {}
    }
    Add-TextBox $slide ($Left + 4) ($Top + 4) ($Width - 8) ($Height - 8) $Text $FontSize 'Microsoft YaHei' $Theme.Ink 2 -Bold | Out-Null
    return $shape
}

function Add-FlowArrow($slide, [double]$Left, [double]$Top, [double]$Width, [double]$Height) {
    $arrow = $slide.Shapes.AddShape(33, $Left, $Top, $Width, $Height)
    Set-ShapeFill $arrow $Theme.Primary
    Set-ShapeLine $arrow $null
    return $arrow
}

function Initialize-Slide($presentation, [string]$Kicker, [string]$PageMark, [string]$Title = '', [string]$Subtitle = '') {
    $slide = $presentation.Slides.Add($presentation.Slides.Count + 1, $ppLayoutBlank)
    $background = $slide.Background.Fill
    $background.Visible = $msoTrue
    $background.Solid()
    $background.ForeColor.RGB = Get-OleColor $Theme.Bg

    Add-Oval $slide 720 -120 230 230 $Theme.Accent 82 | Out-Null
    Add-Oval $slide -140 370 260 260 $Theme.Primary 88 | Out-Null

    Add-Rect $slide 42 22 170 26 '#FFFFFF' '#D7E8FF' 1 | Out-Null
    Add-TextBox $slide 52 26 200 20 $Kicker 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 812 26 104 20 $PageMark 20 'Microsoft YaHei' $Theme.Muted $ppAlignRight -Bold | Out-Null

    if ($Title) {
        Add-TextBox $slide 42 58 850 42 $Title 40 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    }
    if ($Subtitle) {
        Add-TextBox $slide 42 104 840 34 $Subtitle 24 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
    }

    Add-TextBox $slide 42 506 420 18 '校园二手交易平台 · AI 技术设计版' 20 'Microsoft YaHei' $Theme.Muted 1 -Bold | Out-Null
    Add-TextBox $slide 852 506 64 18 ($PageMark.Split('/')[0].Trim()) 20 'Microsoft YaHei' $Theme.Muted $ppAlignRight -Bold | Out-Null
    return $slide
}

$docRoot = Split-Path -Parent $PSScriptRoot
$Docs = @{
    Architecture = Join-Path $docRoot 'docs\campus-trade-architecture.png'
    AiClass = Join-Path $docRoot 'docs\campus-trade-ai-class-a4-xl.png'
    AiSequence = Join-Path $docRoot 'docs\07-ai-sequence.png'
}

foreach ($file in $Docs.Values) {
    if (-not (Test-Path $file)) {
        throw "Missing required asset: $file"
    }
}

$powerPoint = $null
$presentation = $null

try {
    $powerPoint = New-Object -ComObject PowerPoint.Application
    $powerPoint.Visible = $msoTrue
    $presentation = $powerPoint.Presentations.Add()
    $presentation.PageSetup.SlideWidth = 960
    $presentation.PageSetup.SlideHeight = 540

    $slide = Initialize-Slide $presentation '毕业论文答辩' '01 / 23'
    Add-TextBox $slide 42 70 570 64 '基于SpringBoot的AI校园二手交易平台设计与实现' 28 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    Add-TextBox $slide 42 142 420 32 '黄海森 · 2022414130111' 20 'Microsoft YaHei' $Theme.InkSoft 1 -Bold | Out-Null
    Add-TextBox $slide 42 182 520 54 '围绕“背景意义、相关工作、自我工作、结论展望”展开，重点汇报 AI 技术设计与本人完成的核心工作。' 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
    Add-Chip $slide 42 244 128 '背景意义' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 180 244 128 '相关工作' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 318 244 128 '自我工作' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 456 244 128 '结论展望' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Card $slide 590 70 290 112 '论文核心方向' '校园交易 + AI 辅助。围绕交易、协同、治理三个维度展开。' '#F8FBFF'
    Add-Card $slide 590 202 290 112 '答辩重点' '重点汇报系统功能、技术路线、AI 主创新与本人完成工作的难点。' '#F8FBFF'
    Add-Card $slide 590 334 290 112 '设计风格' '16:9、白底、雅黑、少动画，保证答辩场景下的清晰可读。' '#FFFFFF'

    $slide = Initialize-Slide $presentation '答辩架构' '02 / 23' 'PPT 内容分为四个部分' '严格按“背景意义、相关工作、自我工作、结论展望”的结构展开，自我工作是占比最大的核心部分。'
    Add-DecisionCard $slide 42 162 190 150 'Part 1' '背景意义：说明课题来源、调查发现和研究意义。'
    Add-DecisionCard $slide 256 162 190 150 'Part 2' '相关工作：说明前人工作、现有平台和研究缺口。'
    Add-DecisionCard $slide 470 162 190 150 'Part 3' '自我工作：重点讲系统功能、技术路线、创新点和数据支撑。'
    Add-DecisionCard $slide 684 162 190 150 'Part 4' '结论展望：总结收获、后续工作，并以参考文献和 Q&A 收尾。'
    Add-Callout $slide 42 336 832 78 '后续第 6 到第 17 页都是自我工作部分，其中 AI 设计是最核心的汇报重点。'

    $slide = Initialize-Slide $presentation '背景意义' '03 / 23' '课题来源：校园二手交易确实存在真实痛点' '论文摘要和绪论都指出：校园二手交易需求强，但现有方式在真实性、效率和治理性上都有明显短板。'
    Add-Card $slide 42 156 268 146 '身份与信任不足' '微信群、QQ群式交易缺少校园身份约束，交易双方真实性难以保障。'
    Add-Card $slide 326 156 268 146 '决策成本较高' '商品推荐、价格判断主要依赖用户个人经验，筛选效率低、定价不明确。'
    Add-Card $slide 610 156 268 146 '治理支持不足' '交易后的争议处理、信用反馈和平台治理机制不够完善。'
    Add-Callout $slide 42 334 836 82 '因此，本课题希望构建一个面向校园场景、具备 AI 辅助能力的二手交易平台，提高交易效率、降低沟通成本，并提升平台治理能力。'

    $slide = Initialize-Slide $presentation '相关工作' '04 / 23' '前人的平台研究已经很多，但校园场景仍有空白' '论文中指出，通用二手平台功能成熟，但在高校内部场景下，身份约束、校园信任和线下交易配套并没有被充分开发。'
    Add-Card $slide 42 150 404 116 '已有工作' '主流二手平台已具备商品发布、搜索、聊天、信用评价和售后支持等能力。'
    Add-Card $slide 470 150 408 116 '校园场景差异' '交易对象集中在同校学生，交易范围有限，更强调身份真实性、信用和线下交付的安全性。'
    Add-Card $slide 42 286 404 116 '现有不足' '通用平台缺少针对校园的身份校验、求购模式和更细粒度的平台治理能力。'
    Add-Card $slide 470 286 408 116 '我的切入点' '在保留交易闭环的同时，引入 AI 做推荐、定价、审核和投诉首审，让平台更智能、更可控。'

    $slide = Initialize-Slide $presentation '系统功能' '05 / 23' '毕业设计系统的核心功能概览' '除了创新点，本系统也完整覆盖了校园二手交易平台该有的主要功能，形成了较完整的业务闭环。'
    Add-Card $slide 42 150 264 122 '前台功能' '注册登录、校园认证、商品发布、求购发布、商品浏览、收藏与个人中心。'
    Add-Card $slide 322 150 264 122 '交易功能' '私聊沟通、订单创建、付款退款、确认交易、评价反馈与信用沉淀。'
    Add-Card $slide 602 150 276 122 '治理功能' '商品审核、投诉举报、二次申诉、管理员处理与 AI 辅助核对。'
    Add-Callout $slide 42 308 836 90 '也就是说，这不是一个只会推荐和定价的 demo，而是一个把“信息发布、交易协同、售后治理、智能辅助”连成闭环的完整系统。'

    $slide = Initialize-Slide $presentation '流程图' '06 / 23' '系统与 AI 核心流程图' '这一页粗略说明整个平台的主流程，同时单独突出 AI 决策链是如何嵌入业务里的。'
    Add-Rect $slide 42 132 242 336 '#1F57B7' '#1F57B7' 1 | Out-Null
    Add-TextBox $slide 62 156 202 52 '4.1 系统流程与 AI 设计' 20 'Microsoft YaHei' '#FFFFFF' 1 -Bold | Out-Null
    Add-TextBox $slide 62 224 202 170 '平台先完成注册、发布、聊天、订单流转；在这个基础上，我把 AI 放进推荐、定价、审核和投诉首审四个节点，用来降低决策成本并提升治理效率。' 20 'Microsoft YaHei' '#F5FAFF' 1 | Out-Null
    Add-Chip $slide 62 392 72 '业务流' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 140 392 72 'AI流' '#F7FBFF' $Theme.Primary | Out-Null

    Add-Rect $slide 316 138 474 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 328 142 160 20 '平台操作流程图' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 184 86 38 '注册登录' 20 -Dashed | Out-Null
    Add-TextBox $slide 406 188 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 430 184 86 38 '发布信息' 20 -Dashed | Out-Null
    Add-TextBox $slide 518 188 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 542 184 86 38 '私聊协商' 20 -Dashed | Out-Null
    Add-TextBox $slide 630 188 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 654 184 70 38 '下单' 20 -Dashed | Out-Null
    Add-TextBox $slide 726 188 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 748 184 40 38 '评' 20 -Dashed | Out-Null

    Add-Rect $slide 316 254 474 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 328 258 150 20 'AI 决策流程图' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 300 86 38 '需求输入' 20 -Dashed | Out-Null
    Add-TextBox $slide 412 304 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 436 300 104 38 '站内检索' 20 -Dashed | Out-Null
    Add-TextBox $slide 542 304 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 566 300 126 38 'AI 生成建议' 20 -Dashed | Out-Null
    Add-TextBox $slide 694 304 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 718 300 70 38 '返回' 20 -Dashed | Out-Null

    Add-Rect $slide 316 324 474 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 328 328 170 20 '投诉治理流程图' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 370 90 38 '发起投诉' 20 -Dashed | Out-Null
    Add-TextBox $slide 410 374 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 434 370 92 38 'AI 首审' 20 -Dashed | Out-Null
    Add-TextBox $slide 528 374 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 552 370 110 38 '人工复核' 20 -Dashed | Out-Null
    Add-TextBox $slide 664 374 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 688 370 100 38 '处理落库' 20 -Dashed | Out-Null
    Add-TextBox $slide 850 136 42 30 '1' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 850 252 42 30 '2' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 850 368 42 30 '3' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null

    $slide = Initialize-Slide $presentation '主要创新' '07 / 23' 'AI 不是自由生成，而是站内约束后的解释' '我限制模型只能在候选商品里做选择，避免编造站外商品和虚假链接。'
    Add-Rect $slide 42 146 390 164 '#0F2440' '#5FA3FF' 1 | Out-Null
    Add-TextBox $slide 58 160 360 136 "导购助手角色`n仅推荐候选商品`n输出：SUMMARY / ANSWER / RECOMMEND" 20 'Microsoft YaHei' '#EDF5FF' 1 | Out-Null
    Add-Card $slide 456 140 422 108 '输入约束' 'message / category / conditionLevel / limit。先由 ProductService 找到站内候选集。'
    Add-Card $slide 456 258 422 108 '我做的关键点' '把商品 ID 锁定在候选集里，模型只负责排序和解释，不负责“编商品”。'
    Add-Card $slide 456 376 422 108 '防幻觉' '如果推荐项没有命中候选集，就自动回退到站内前排商品。'

    $slide = Initialize-Slide $presentation 'AI 定价' '08 / 23' '定价把 AI 建议和规则兜底结合起来' '模型负责给解释，规则负责保底，最终给出一个可发布、可理解的价格区间。'
    Add-Card $slide 42 140 392 96 'AI 输入' '标题、描述、分类、成色、原价、卖家信誉分、站内参考商品。'
    Add-Card $slide 42 248 392 96 '输出' '建议价格区间、推荐发布价、2-3 条理由、1 条出售建议。'
    Add-Callout $slide 42 360 392 88 '推荐价 = 原价 × 成色系数 × 信用修正；区间 = 推荐价 × [0.95, 1.08]。'
    Add-Rect $slide 462 146 416 272 '#FFFFFF' $Theme.Line 1.2 | Out-Null
    Add-TextBox $slide 482 164 160 24 '规则兜底' 20 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    Add-Chip $slide 482 204 94 '全新 0.80' | Out-Null
    Add-Chip $slide 584 204 110 '几乎全新 0.72' | Out-Null
    Add-Chip $slide 706 204 112 '轻微痕迹 0.62' | Out-Null
    Add-Chip $slide 482 236 114 '明显痕迹 0.50' | Out-Null
    Add-Chip $slide 606 236 118 '信誉分 ≥105 ×1.03' | Out-Null
    Add-Chip $slide 736 236 122 '区间 [0.95,1.08]' | Out-Null
    Add-TextBox $slide 482 282 364 108 '如果 AI 超时或格式异常，就直接返回规则估价结果。这样卖家至少能拿到一个可用答案，而不是整个页面失败。' 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null

    $slide = Initialize-Slide $presentation 'AI 审核' '09 / 23' '商品审核做成三态，而不是二值判断' '我没有只做“过 / 不过”，而是保留 REVIEW 给人工复核，避免模型过度自信。'
    Add-DecisionCard $slide 42 160 260 152 'APPROVE' '商品正常、描述充分、价格合理，可上架。'
    Add-DecisionCard $slide 330 160 260 152 'REJECT' '明显违规、风险高或不适合校园交易。'
    Add-DecisionCard $slide 618 160 260 152 'REVIEW' '信息不足或风险不确定，转人工复核。'
    Add-Card $slide 42 324 404 112 '审核输入' 'title / description / price / originalPrice / category / conditionLevel / tradeLocation / seller credit'
    Add-Card $slide 460 324 418 112 '输出协议' 'DECISION / SUMMARY / REASON。程序按前缀解析，而不是让前端猜模型是什么意思。'

    $slide = Initialize-Slide $presentation 'AI 投诉首审' '10 / 23' '投诉治理也做成 AI 首审 + 人工复核' 'AI 负责先分流，复杂纠纷再交给管理员，让系统既高效又可控。'
    Add-DecisionCard $slide 42 160 260 152 'RESOLVED' '投诉理由充分，平台可给出初步处理结论。'
    Add-DecisionCard $slide 330 160 260 152 'REJECTED' '证据明显不足或不成立，直接驳回。'
    Add-DecisionCard $slide 618 160 260 152 'ESCALATE' '信息不足以判断，升级给管理员处理。'
    Add-Card $slide 42 324 404 112 '数据落库' 'appeal_level / parent_report_id / decision_source / ai_decision_reason / finalized'
    Add-Card $slide 460 324 418 112 '业务意义' '把重复性的初审交给 AI，把真正需要裁决的复杂问题留给人工。'

    $slide = Initialize-Slide $presentation '结构化输出' '11 / 23' '我先定义输出协议，再让模型回答' '这样前端和后端都能稳定解析，不会因为模型换一种说法就把业务打乱。'
    Add-Rect $slide 42 146 396 252 '#0F2440' '#5FA3FF' 1 | Out-Null
    Add-TextBox $slide 58 162 362 220 "统一前缀协议`nSUMMARY / ANSWER / RECOMMEND`nDECISION / REASON / HANDLE_RESULT" 20 'Microsoft YaHei' '#EDF5FF' 1 | Out-Null
    Add-Card $slide 458 140 420 96 '解析方式' '按前缀读取字段，再映射到 DTO。解析失败时直接走兜底，不把不稳定文本交给前端。'
    Add-Card $slide 458 252 420 96 '结构化返回' 'AiSuggestionResponse / AiChatResponseDTO / AiProductAuditDecisionDTO / AiReportDecisionDTO'
    Add-Card $slide 458 364 420 96 '统一字段' 'enabled / success / scene / title / summary / reason / rawContent / errorMessage'

    $slide = Initialize-Slide $presentation '次要创新 1' '12 / 23' '实时通信容错：WebSocket + JWT + HTTP 降级' '这个设计保证了聊天在网络抖动、握手失败或连接异常时仍然可用。'
    Add-Rect $slide 42 128 240 340 '#1F57B7' '#1F57B7' 1 | Out-Null
    Add-TextBox $slide 62 156 200 52 '创新点 1：通信容错' 20 'Microsoft YaHei' '#FFFFFF' 1 -Bold | Out-Null
    Add-TextBox $slide 62 220 200 170 '聊天先走 WebSocket/STOMP 实时链路，在 CONNECT 阶段由 JWT 完成鉴权；如果连接失败或中断，前端自动切换到 HTTP 发送与消息拉取。' 20 'Microsoft YaHei' '#F5FAFF' 1 | Out-Null
    Add-Chip $slide 62 392 72 'JWT鉴权' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 140 392 72 '实时消息' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 62 426 72 'HTTP降级' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 140 426 72 '消息回刷' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Rect $slide 314 144 488 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 326 148 180 20 '聊天主链路' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 194 84 38 '前端连接' 20 -Dashed | Out-Null
    Add-TextBox $slide 404 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 428 194 100 38 'JWT握手' 20 -Dashed | Out-Null
    Add-TextBox $slide 530 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 554 194 104 38 'STOMP订阅' 20 -Dashed | Out-Null
    Add-TextBox $slide 660 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 684 194 94 38 '实时收发' 20 -Dashed | Out-Null
    Add-Rect $slide 314 276 488 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 326 280 180 20 '降级链路' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 326 86 38 '连接异常' 20 -Dashed | Out-Null
    Add-TextBox $slide 406 330 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 430 326 90 38 'HTTP发送' 20 -Dashed | Out-Null
    Add-TextBox $slide 522 330 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 546 326 96 38 '拉取刷新' 20 -Dashed | Out-Null
    Add-TextBox $slide 850 142 42 30 '1' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 850 268 42 30 '2' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null

    $slide = Initialize-Slide $presentation '次要创新 2' '13 / 23' '治理闭环：投诉二次申诉 + 终局落库' '这个设计让投诉不是“处理完就结束”，而是能持续追踪、复核并最终闭环。'
    Add-Rect $slide 42 128 240 340 '#1F57B7' '#1F57B7' 1 | Out-Null
    Add-TextBox $slide 62 156 200 52 '创新点 2：治理闭环' 20 'Microsoft YaHei' '#FFFFFF' 1 -Bold | Out-Null
    Add-TextBox $slide 62 220 200 170 '投诉治理不只做一次性处理，而是把 appeal_level、parent_report_id、decision_source、finalized 等字段一起落库，让二次申诉、管理员复核和最终裁决都能被追踪。' 20 'Microsoft YaHei' '#F5FAFF' 1 | Out-Null
    Add-Chip $slide 62 392 72 '一级投诉' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 140 392 72 '二次申诉' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 62 426 72 '来源记录' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Chip $slide 140 426 72 '终局状态' '#F7FBFF' $Theme.Primary | Out-Null
    Add-Rect $slide 314 144 488 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 326 148 180 20 '投诉处理主链路' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 194 88 38 '发起投诉' 20 -Dashed | Out-Null
    Add-TextBox $slide 408 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 432 194 92 38 'AI首审' 20 -Dashed | Out-Null
    Add-TextBox $slide 526 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 550 194 106 38 '人工复核' 20 -Dashed | Out-Null
    Add-TextBox $slide 658 198 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 682 194 88 38 '结果落库' 20 -Dashed | Out-Null
    Add-Rect $slide 314 276 488 28 '#EAF3FF' '#CFE2FF' 1 | Out-Null
    Add-TextBox $slide 326 280 180 20 '二次申诉与终局' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-FlowBox $slide 318 326 82 38 '二次申诉' 20 -Dashed | Out-Null
    Add-TextBox $slide 402 330 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 426 326 92 38 '升级处理' 20 -Dashed | Out-Null
    Add-TextBox $slide 520 330 18 20 '→' 20 'Microsoft YaHei' $Theme.Primary 2 -Bold | Out-Null
    Add-FlowBox $slide 544 326 106 38 '终局标记' 20 -Dashed | Out-Null
    Add-TextBox $slide 850 142 42 30 '1' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 850 268 42 30 '2' 30 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null

    $slide = Initialize-Slide $presentation '技术概览' '14 / 23' '所用技术与系统实现概览' '这部分粗略说明系统用到的主要技术，帮助老师快速把握整体技术路线。'
    Add-Card $slide 42 156 268 136 '前端' 'Vue 3 + Vite + Pinia + Element Plus。负责页面组件、状态管理和表单交互。'
    Add-Card $slide 326 156 268 136 '后端' 'Spring Boot 3 + Spring Security + JWT + MyBatis-Plus。负责接口、鉴权、业务逻辑和持久化。'
    Add-Card $slide 610 156 268 136 '通信与存储' 'WebSocket + STOMP + Redis + MySQL + MinIO。负责实时聊天、缓存、数据和图片资源。'
    Add-Callout $slide 42 324 836 78 '技术栈的选择核心是：成熟、稳定、便于课程项目落地，同时能支撑 AI 辅助与实时通信两类能力。'

    $slide = Initialize-Slide $presentation '数据落库' '15 / 23' 'AI 结果必须进入数据治理层' '如果结论只停留在页面上，就没法审计、没法复盘，也没法支撑二次处理。'
    Add-Card $slide 42 164 268 170 'product' "audit_source`nai_audit_reason`nmanual_review_recommended`n`n商品审核来源和 AI 理由都入库。"
    Add-Card $slide 326 164 268 170 'report' "appeal_level`nparent_report_id`ndecision_source`nai_decision_reason`nfinalized`n`n投诉治理结果可追踪。"
    Add-Card $slide 610 164 268 170 'orders' "payment_status`nrefund_status`nsource_path`n`n订单支持支付、退款和来源追溯。"
    Add-Callout $slide 42 368 836 72 '我理解的 AI 设计，不只是“调用模型”，还包括“让模型结论可追踪、可审计、可复盘”。'

    $slide = Initialize-Slide $presentation '功能展示' '16 / 23' '系统功能与页面效果概览' '这一页粗略展示平台前台和后台功能，让答辩时能同时覆盖“功能”和“界面”。'
    Add-Rect $slide 42 138 836 252 '#FFFFFF' $Theme.Line 1.2 | Out-Null
    Add-Rect $slide 60 160 130 34 $Theme.Primary $null 0 | Out-Null
    Add-TextBox $slide 60 167 130 20 '商品推荐' 20 'Microsoft YaHei' '#FFFFFF' 2 -Bold | Out-Null
    Add-Rect $slide 202 160 130 34 '#EDF4FF' '#D7E8FF' 1 | Out-Null
    Add-TextBox $slide 202 167 130 20 '价格建议' 20 'Microsoft YaHei' '#325C92' 2 -Bold | Out-Null
    Add-Rect $slide 60 196 374 170 '#F8FBFF' $Theme.Line 1 | Out-Null
    Add-TextBox $slide 76 214 190 20 '想买什么 / 估价信息' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-Rect $slide 76 238 338 52 '#FFFFFF' '#D7E6F9' 1 | Out-Null
    Add-MockBadge $slide 76 302 '分类' | Out-Null
    Add-MockBadge $slide 142 302 '成色' | Out-Null
    Add-MockBadge $slide 208 302 '数量' | Out-Null
    Add-Rect $slide 76 334 338 28 '#FFFFFF' '#D7E6F9' 1 | Out-Null
    Add-Rect $slide 454 196 404 170 '#F8FBFF' $Theme.Line 1 | Out-Null
    Add-TextBox $slide 470 214 140 20 'AI 生成结果' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-Rect $slide 470 238 356 62 '#FFFFFF' '#D7E6F9' 1 | Out-Null
    Add-MockBadge $slide 470 314 'AI生成' | Out-Null
    Add-MockBadge $slide 538 314 '兜底' | Out-Null
    Add-MockBadge $slide 602 314 '超时提示' | Out-Null
    Add-Card $slide 42 404 404 82 '前台功能' '商品发布、求购发布、聊天、订单、收藏、评价。'
    Add-Card $slide 470 404 408 82 '后台功能' '用户管理、认证审核、商品审核、投诉处理。'

    $slide = Initialize-Slide $presentation '工作亮点' '17 / 23' '我的工作亮点总结' '这里把主要创新与两个次要创新并列总结，方便答辩时最后统一回收。'
    Add-Card $slide 42 156 268 184 '主要创新' 'AI 统一服务 + 站内候选集约束 + 结构化输出协议 + fallback。把推荐、定价、审核、投诉首审做成可控的 AI 决策链。'
    Add-Card $slide 326 156 268 184 '次要创新 1' 'WebSocket + JWT 握手认证 + HTTP 降级发送。保证聊天场景在网络波动或连接异常时依然可用。'
    Add-Card $slide 610 156 268 184 '次要创新 2' '投诉二次申诉 + appeal_level + decision_source + finalized 落库。让治理结果可追踪、可复核、可终局化。'
    Add-Callout $slide 42 364 836 74 '这三个点分别对应“AI 决策能力、实时协同能力、平台治理能力”，也是我答辩时最值得展开讲的部分。'

    $slide = Initialize-Slide $presentation '实现难点' '18 / 23' '实现过程中的主要难点' '这些难点基本都来自“业务复杂度”和“系统稳定性”两个方面。'
    Add-Card $slide 42 154 268 128 '难点 1' 'AI 输出不稳定。解决办法是固定前缀协议、DTO 解析和统一 fallback。'
    Add-Card $slide 326 154 268 128 '难点 2' '实时聊天的认证与降级。解决办法是 JWT 握手鉴权 + HTTP 降级发送。'
    Add-Card $slide 610 154 268 128 '难点 3' '治理结果闭环。解决办法是让投诉、申诉、处理来源和终局状态都落库。'
    Add-Callout $slide 42 336 836 78 '这些难点的共同点是：都不能只看单一功能，而要把整条业务链路和异常分支一起考虑进去。'

    $slide = Initialize-Slide $presentation '项目收获' '19 / 23' '完成本次毕业设计后的主要收获' '对我来说，最大的收获不是单个页面或接口，而是完整经历了系统从设计到落地的全过程。'
    Add-Card $slide 42 154 268 128 '收获 1' '掌握了前后端联调、AI 接入和系统化落地方法。'
    Add-Card $slide 326 154 268 128 '收获 2' '理解了“先限定输入，再限定输出，再谈模型效果”的工程思路。'
    Add-Card $slide 610 154 268 128 '收获 3' '对校园二手平台的业务闭环和治理逻辑有了更完整的认识。'
    Add-Callout $slide 42 336 836 78 '这次项目让我从“会写功能”进一步走到了“会做系统”。'

    $slide = Initialize-Slide $presentation '结论' '20 / 23' '项目结论' '本项目已经基本实现校园二手交易平台的核心业务闭环，并通过 AI 辅助显著增强了推荐、定价和治理能力。'
    Add-Card $slide 42 164 404 148 '结论 1' '平台已实现注册登录、校园认证、商品与求购、聊天、订单、投诉、后台审核等主要功能。'
    Add-Card $slide 470 164 408 148 '结论 2' 'AI 模块不是孤立功能，而是嵌入在推荐、定价、审核和投诉首审等关键节点中。'
    Add-Callout $slide 42 348 836 72 '整体上，项目既满足课程设计要求，也具备继续扩展为更完整系统的结构基础。'

    $slide = Initialize-Slide $presentation '展望' '21 / 23' '后续优化方向' '论文最后也指出，系统还可以在推荐能力、可视化和移动端体验上继续完善。'
    Add-Card $slide 42 160 268 138 '展望 1' '继续优化推荐和定价模型，使“小森助手”更贴近用户需求。'
    Add-Card $slide 326 160 268 138 '展望 2' '增强后台统计和可视化能力，方便管理员查看平台运行情况。'
    Add-Card $slide 610 160 268 138 '展望 3' '继续完善移动端适配、日志监控和治理规则，提高系统稳定性。'
    Add-Callout $slide 42 334 836 82 '也就是说，这个毕业设计已经完成“可运行原型”，后续仍有进一步工程化和产品化空间。'

    $slide = Initialize-Slide $presentation '参考文献' '22 / 23' '论文引用的核心文献' '按照答辩 PPT 的常规结构，倒数第二页放参考文献，便于老师对应论文内容来源。'
    Add-Card $slide 42 150 836 254 '主要参考文献' "1. 俞一鸣等：校园二手平台护权机制，2026。`n2. 周佳敏：二手交易平台用户感知价值研究，2024。`n3. Frank 等：AI Chatbots in Customer Service，2025。`n4. 张磊等：AI系统影响评估审查，2026。`n5. 李紫沂：AI赋能内容审核研究，2025。" '#FFFFFF'
    Add-Callout $slide 42 424 836 54 '相关平台设计、AI 客服、AI 审核和影响评估的引用，均来自你的论文终版内容。'

    $slide = Initialize-Slide $presentation 'Q & A' '23 / 23'
    Add-Rect $slide 148 126 664 248 '#FFFFFF' $Theme.Line 1.2 | Out-Null
    Add-TextBox $slide 180 162 140 20 'Q & A' 20 'Microsoft YaHei' $Theme.Primary 1 -Bold | Out-Null
    Add-TextBox $slide 180 188 440 54 '谢谢' 38 'Microsoft YaHei' $Theme.Ink 1 -Bold | Out-Null
    Add-TextBox $slide 180 252 556 70 '如果老师需要，我可以进一步展开介绍系统架构、AI 推荐、AI 定价、AI 审核和投诉治理的实现细节。' 20 'Microsoft YaHei' $Theme.Muted 1 | Out-Null
    Add-Chip $slide 180 316 132 '系统架构' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 324 316 132 'AI 推荐' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 468 316 132 'AI 定价' '#F0F7FF' $Theme.Primary | Out-Null
    Add-Chip $slide 612 316 132 'AI 治理' '#F0F7FF' $Theme.Primary | Out-Null

    $outDir = Split-Path -Parent $OutputPath
    if (-not (Test-Path $outDir)) {
        New-Item -ItemType Directory -Path $outDir -Force | Out-Null
    }

    if (Test-Path $OutputPath) {
        Remove-Item $OutputPath -Force
    }

    $presentation.SaveAs($OutputPath, $ppSaveAsOpenXMLPresentation)
    Write-Output "Saved PPTX to: $OutputPath"
}
finally {
    if ($presentation) {
        $presentation.Close()
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($presentation) | Out-Null
    }
    if ($powerPoint) {
        $powerPoint.Quit()
        [System.Runtime.InteropServices.Marshal]::ReleaseComObject($powerPoint) | Out-Null
    }
    [GC]::Collect()
    [GC]::WaitForPendingFinalizers()
}
