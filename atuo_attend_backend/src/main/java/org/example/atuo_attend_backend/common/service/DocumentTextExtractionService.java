package org.example.atuo_attend_backend.common.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.EncryptedDocumentException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 使用 Apache Tika 从上传文档中提取纯文本，供 AI 智能录入等场景复用。
 */
@Service
public class DocumentTextExtractionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentTextExtractionService.class);

    /** 与报价 AI 解析上限对齐 */
    public static final int MAX_TEXT_LENGTH = 100_000;
    /** 单文件大小上限 20MB */
    public static final long MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024;

    private final Tika tika = new Tika();

    public boolean isSupportedRequirementDocument(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".pdf")
                || lower.endsWith(".doc") || lower.endsWith(".docx")
                || lower.endsWith(".txt")
                || lower.endsWith(".md") || lower.endsWith(".markdown")
                || lower.endsWith(".rtf");
    }

    public boolean isPlainTextFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".txt")
                || lower.endsWith(".md") || lower.endsWith(".markdown");
    }

    /**
     * 从上传文件中提取文本。
     *
     * @return map: text, fileName, charCount, truncated (boolean)
     */
    public Map<String, Object> extractFromUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("无法识别文件名");
        }
        if (!isSupportedRequirementDocument(originalName)) {
            throw new IllegalArgumentException("不支持的文件格式，请上传 .txt / .md / .pdf / .doc / .docx 文件");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("文件过大，请控制在 20MB 以内");
        }

        String text;
        try (InputStream is = file.getInputStream()) {
            text = tika.parseToString(is);
        } catch (EncryptedDocumentException e) {
            throw new IllegalArgumentException("文档已加密，无法提取文本，请解除密码保护后重试");
        } catch (Exception e) {
            log.error("Failed to extract text from upload: fileName={}", originalName, e);
            throw new IllegalArgumentException("文档解析失败：" + humanizeParseError(e));
        }

        if (text == null) {
            text = "";
        }
        text = text.replace('\u0000', ' ').trim();
        if (text.isBlank()) {
            throw new IllegalArgumentException("未能从文档中提取到可读文本（常见于扫描版 PDF、空白或纯图片文件）");
        }

        boolean truncated = false;
        if (text.length() > MAX_TEXT_LENGTH) {
            text = text.substring(0, MAX_TEXT_LENGTH);
            truncated = true;
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("text", text);
        out.put("fileName", originalName);
        out.put("charCount", text.length());
        out.put("truncated", truncated);
        return out;
    }

    private static String humanizeParseError(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) {
            return "请确认文件未损坏且格式正确";
        }
        if (msg.length() > 200) {
            return msg.substring(0, 200) + "…";
        }
        return msg;
    }
}
