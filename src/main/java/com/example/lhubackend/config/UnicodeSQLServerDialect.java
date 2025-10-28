package com.example.lhubackend.config;

import org.hibernate.dialect.SQLServerDialect;

/**
 * 自定義SQL Server方言，優化Unicode支援
 * 簡化版本以避免已棄用的API問題
 */
public class UnicodeSQLServerDialect extends SQLServerDialect {
    
    public UnicodeSQLServerDialect() {
        super();
        // 基本的SQL Server方言，依賴Hibernate的內建Unicode支援
    }
}
