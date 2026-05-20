-- 项目数据库兼容升级增量脚本
-- 适用场景：已有数据库已创建完成，但缺少当前项目所需的订单支付/退款字段、商品AI审核与投诉二次申诉字段
-- 执行方式：在 campus_trade 库中手动执行一次

USE campus_trade;

DROP PROCEDURE IF EXISTS apply_ai_governance_upgrade;
DELIMITER $$

CREATE PROCEDURE apply_ai_governance_upgrade()
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'product'
          AND COLUMN_NAME = 'audit_source'
    ) THEN
        ALTER TABLE product
            ADD COLUMN audit_source VARCHAR(20) DEFAULT 'ADMIN' COMMENT '审核来源 AI/ADMIN' AFTER audit_time;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'product'
          AND COLUMN_NAME = 'ai_audit_reason'
    ) THEN
        ALTER TABLE product
            ADD COLUMN ai_audit_reason TEXT COMMENT 'AI审核理由' AFTER audit_source;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'product'
          AND COLUMN_NAME = 'manual_review_recommended'
    ) THEN
        ALTER TABLE product
            ADD COLUMN manual_review_recommended TINYINT(1) DEFAULT 0 COMMENT '是否建议人工复核' AFTER ai_audit_reason;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'source_path'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN source_path VARCHAR(255) COMMENT '订单来源路径' AFTER trade_time;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'payment_status'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN payment_status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '支付状态 UNPAID-未付款 PAID-已付款 REFUNDED-已退款' AFTER seller_confirmed;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'refund_status'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN refund_status VARCHAR(20) DEFAULT 'NONE' COMMENT '退款状态 NONE-无退款 APPLYING-退款申请中 APPROVED-退款已同意 REJECTED-退款已拒绝' AFTER payment_status;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'paid_amount'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN paid_amount DECIMAL(10, 2) DEFAULT NULL COMMENT '付款金额' AFTER refund_status;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'paid_time'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN paid_time DATETIME DEFAULT NULL COMMENT '付款时间' AFTER paid_amount;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'refund_amount'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN refund_amount DECIMAL(10, 2) DEFAULT NULL COMMENT '退款金额' AFTER paid_time;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'refund_time'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN refund_time DATETIME DEFAULT NULL COMMENT '退款时间' AFTER refund_amount;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'rejected_by'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN rejected_by BIGINT DEFAULT NULL COMMENT '拒绝订单的用户ID' AFTER refund_time;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'orders'
          AND COLUMN_NAME = 'rejected_at'
    ) THEN
        ALTER TABLE orders
            ADD COLUMN rejected_at DATETIME DEFAULT NULL COMMENT '拒绝订单时间' AFTER rejected_by;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'report'
          AND COLUMN_NAME = 'appeal_level'
    ) THEN
        ALTER TABLE report
            ADD COLUMN appeal_level INT DEFAULT 1 COMMENT '投诉层级 1-首次投诉 2-二次投诉' AFTER handle_result;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'report'
          AND COLUMN_NAME = 'parent_report_id'
    ) THEN
        ALTER TABLE report
            ADD COLUMN parent_report_id BIGINT COMMENT '父投诉ID' AFTER appeal_level;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'report'
          AND COLUMN_NAME = 'decision_source'
    ) THEN
        ALTER TABLE report
            ADD COLUMN decision_source VARCHAR(20) DEFAULT 'AI' COMMENT '处理来源 AI/ADMIN' AFTER parent_report_id;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'report'
          AND COLUMN_NAME = 'ai_decision_reason'
    ) THEN
        ALTER TABLE report
            ADD COLUMN ai_decision_reason TEXT COMMENT 'AI处理理由' AFTER decision_source;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'report'
          AND COLUMN_NAME = 'finalized'
    ) THEN
        ALTER TABLE report
            ADD COLUMN finalized TINYINT(1) DEFAULT 0 COMMENT '是否终局' AFTER ai_decision_reason;
    END IF;

    UPDATE product
    SET audit_source = COALESCE(NULLIF(audit_source, ''), 'ADMIN'),
        manual_review_recommended = COALESCE(manual_review_recommended, 0)
    WHERE audit_source IS NULL
       OR audit_source = ''
       OR manual_review_recommended IS NULL;

    UPDATE orders
    SET payment_status = COALESCE(NULLIF(payment_status, ''), CASE
            WHEN status = 'COMPLETED' THEN 'PAID'
            ELSE 'UNPAID'
        END),
        refund_status = COALESCE(NULLIF(refund_status, ''), 'NONE')
    WHERE payment_status IS NULL
       OR payment_status = ''
       OR refund_status IS NULL
       OR refund_status = '';

    UPDATE report
    SET appeal_level = COALESCE(appeal_level, 1),
        parent_report_id = parent_report_id,
        decision_source = COALESCE(NULLIF(decision_source, ''), 'ADMIN'),
        finalized = CASE
            WHEN status IN ('RESOLVED', 'REJECTED') THEN 1
            ELSE COALESCE(finalized, 0)
        END
    WHERE appeal_level IS NULL
       OR decision_source IS NULL
       OR decision_source = ''
       OR finalized IS NULL;
END$$

DELIMITER ;

CALL apply_ai_governance_upgrade();
DROP PROCEDURE IF EXISTS apply_ai_governance_upgrade;
