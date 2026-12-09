package com.specialed.assistant.api.profile;

import tools.jackson.databind.JsonNode;

/** 在 JSON 类型转换前校验建档参数，避免小数、布尔值等被静默转换。 */
public final class StudentInput {
    private StudentInput() {}

    public static void requireText(JsonNode body, String field, int maxLength) {
        JsonNode value = body.path(field);
        if (!value.isString() || value.asString().isBlank()
                || value.asString().codePointCount(0, value.asString().length()) > maxLength) {
            throw new IllegalArgumentException("字段 " + field + " 必须为非空文本，最多 " + maxLength + " 个字符");
        }
    }

    public static void validateAge(JsonNode value, boolean allowNumericString) {
        if (value == null || value.isNull()) return;
        if (value.isIntegralNumber() && value.canConvertToInt()
                && value.asInt() >= 0 && value.asInt() <= 255) return;
        // 首次登记页面使用微信 input 的字符串值。
        if (allowNumericString && value.isString() && value.asString().matches("[0-9]{1,3}")
                && Integer.parseInt(value.asString()) <= 255) return;
        throw new IllegalArgumentException("年龄必须为 0 到 255 之间的整数");
    }

    public static void validateGender(JsonNode value, boolean allowChinese) {
        if (value == null || value.isNull()) return;
        if (value.isString() && switch (value.asString()) {
            case "MALE", "FEMALE" -> true;
            case "男", "女" -> allowChinese;
            default -> false;
        }) return;
        throw new IllegalArgumentException("性别取值不合法");
    }
}
