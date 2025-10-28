package com.example.lhubackend.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 支援多種前端時間格式的 LocalDateTime 反序列化：
 *  - 2025-10-09T04:26:58.272Z (ISO_OFFSET_DATE_TIME / UTC)
 *  - 2025-10-09T04:26:58.272 (含毫秒無時區)
 *  - 2025-10-09T04:26:58 (秒)
 *  - 2025-10-09 04:26:58 (空白分隔)
 */
public class FlexibleLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    private static final List<DateTimeFormatter> FORMATTERS = new ArrayList<>();
    static {
        FORMATTERS.add(DateTimeFormatter.ISO_OFFSET_DATE_TIME); // 帶 Z 或 +08:00
        FORMATTERS.add(DateTimeFormatter.ISO_LOCAL_DATE_TIME);  // 2025-10-09T04:26:58.272
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        FORMATTERS.add(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        String text = p.getText();
        if (text == null || text.isBlank()) {
            return null;
        }
        text = text.trim();
        for (DateTimeFormatter f : FORMATTERS) {
            try {
                if (f == DateTimeFormatter.ISO_OFFSET_DATE_TIME) {
                    // 先嘗試 OffsetDateTime
                    OffsetDateTime odt = OffsetDateTime.parse(text, f);
                    return odt.toLocalDateTime();
                }
                return LocalDateTime.parse(text, f);
            } catch (DateTimeParseException ignored) {
            }
        }
        throw InvalidFormatException.from(p, "無法解析日期時間，請確認格式 (支援: ISO8601 / yyyy-MM-dd'T'HH:mm:ss[.SSS][Z])", text, LocalDateTime.class);
    }
}
