package com.mcp.security;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lớp kiểm duyệt và chuẩn hóa câu lệnh SQL (Safe SQL Validator)
 */
public class SafeSqlValidator {

    private static final Pattern SELECT_START_PATTERN = Pattern.compile("^(?i)SELECT\\b.*", Pattern.DOTALL);
    private static final Pattern FORBIDDEN_KEYWORDS_PATTERN = Pattern.compile(
        "(?i)\\b(DROP|DELETE|UPDATE|INSERT|ALTER|TRUNCATE|GRANT|REVOKE|EXEC)\\b"
    );
    private static final Pattern DANGEROUS_CHARS_PATTERN = Pattern.compile("(--|/\\*|\\*/|;)");
    private static final Pattern LIMIT_PATTERN = Pattern.compile("(?i)\\bLIMIT\\s+(\\d+)\\b");

    private SafeSqlValidator() {}

    public static String validateAndSanitize(String rawSql) {
        if (rawSql == null || rawSql.trim().isEmpty()) {
            throw new SecurityException("Câu lệnh SQL không được để trống.");
        }

        String sql = rawSql.trim();

        if (!SELECT_START_PATTERN.matcher(sql).matches()) {
            throw new SecurityException("Chỉ cho phép thực thi câu lệnh SELECT tra cứu dữ liệu.");
        }

        Matcher dangerousCharMatcher = DANGEROUS_CHARS_PATTERN.matcher(sql);
        if (dangerousCharMatcher.find()) {
            String dangerousChar = dangerousCharMatcher.group(1);
            throw new SecurityException("Phát hiện từ khóa SQL nguy hiểm bị cấm: " + dangerousChar);
        }

        Matcher forbiddenMatcher = FORBIDDEN_KEYWORDS_PATTERN.matcher(sql);
        if (forbiddenMatcher.find()) {
            String forbiddenWord = forbiddenMatcher.group(1);
            throw new SecurityException("Phát hiện từ khóa SQL nguy hiểm bị cấm: " + forbiddenWord.toUpperCase());
        }

        Matcher limitMatcher = LIMIT_PATTERN.matcher(sql);
        if (limitMatcher.find()) {
            try {
                long limitValue = Long.parseLong(limitMatcher.group(1));
                if (limitValue > 100) {
                    return limitMatcher.replaceFirst("LIMIT 100");
                } else {
                    return sql;
                }
            } catch (NumberFormatException e) {
                return limitMatcher.replaceFirst("LIMIT 100");
            }
        } else {
            return sql + " LIMIT 100";
        }
    }
}
