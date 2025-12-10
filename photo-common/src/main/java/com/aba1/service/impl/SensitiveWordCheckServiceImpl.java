package com.aba1.service.impl;

import com.aba1.entity.dto.SensitiveCheckResult;
import com.aba1.entity.po.InterceptionRecords;
import com.aba1.entity.po.SensitiveWords;
import com.aba1.entity.query.SensitiveWordsQuery;
import com.aba1.service.InterceptionRecordsService;
import com.aba1.service.SensitiveWordCheckService;
import com.aba1.service.SensitiveWordsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 敏感词检查服务实现
 */
@Service
public class SensitiveWordCheckServiceImpl implements SensitiveWordCheckService {

    @Resource
    private SensitiveWordsService sensitiveWordsService;

    @Resource
    private InterceptionRecordsService interceptionRecordsService;

    @Override
    public SensitiveCheckResult checkText(String text) {
        SensitiveCheckResult result = new SensitiveCheckResult();

        if (text == null || text.trim().isEmpty()) {
            return result;
        }

        // 查询所有生效的敏感词（状态为0）
        SensitiveWordsQuery query = new SensitiveWordsQuery();
        query.setSensitiveWordsStatus("0");
        List<SensitiveWords> sensitiveWordsList = sensitiveWordsService.findListByParam(query);

        if (sensitiveWordsList == null || sensitiveWordsList.isEmpty()) {
            return result;
        }

        String processedText = text;
        int maxLevel = 0;

        // 遍历所有敏感词进行检查
        for (SensitiveWords sensitiveWord : sensitiveWordsList) {
            String word = sensitiveWord.getWord();
            Integer level = sensitiveWord.getLevel();

            if (text.contains(word)) {
                // 记录检测到的敏感词
                result.getDetectedWords().add(word);

                // 更新最高级别
                if (level != null && level > maxLevel) {
                    maxLevel = level;
                }

                // 如果是2级，替换为*
                if (level != null && level == 2) {
                    StringBuilder replacement = new StringBuilder();
                    for (int i = 0; i < word.length(); i++) {
                        replacement.append("*");
                    }
                    processedText = processedText.replace(word, replacement.toString());
                }
            }
        }

        result.setMaxLevel(maxLevel);
        result.setProcessedText(processedText);

        // 根据最高级别设置检查结果
        if (maxLevel >= 3) {
            result.setPassed(false);
            result.setMessage("内容包含禁止发布的敏感词，请修改后重试");
        } else if (maxLevel == 2) {
            result.setPassed(true);
            result.setMessage("内容包含敏感词，已自动替换");
        } else if (maxLevel == 1) {
            result.setPassed(true);
            result.setMessage("内容包含敏感词，请注意言论规范");
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void recordInterception(String contentType, Long contentId, String detectedWords, String originalText) {
        InterceptionRecords record = new InterceptionRecords();
        record.setInterceptionType(contentType);
        record.setInterceptionId(contentId);
        record.setInterceptionText(originalText + " [检测到敏感词: " + detectedWords + "]");
        interceptionRecordsService.add(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void incrementInterceptionCount(String word) {
        // 查询敏感词
        SensitiveWordsQuery query = new SensitiveWordsQuery();
        query.setWord(word);
        List<SensitiveWords> list = sensitiveWordsService.findListByParam(query);

        if (list != null && !list.isEmpty()) {
            SensitiveWords sensitiveWord = list.get(0);
            Integer count = sensitiveWord.getInterceptionQuantity();
            if (count == null) {
                count = 0;
            }
            sensitiveWord.setInterceptionQuantity(count + 1);
            sensitiveWordsService.updateSensitiveWordsById(sensitiveWord, sensitiveWord.getId());
        }
    }
}
