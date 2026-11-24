package com.demo.model.vo;

import java.util.List;

/**
 * 刷题用的题目：只带选项内容，不带 is_correct 与解析，避免答案提前泄露到前端
 *
 * @param questId      题目主键
 * @param questNo      题目序号
 * @param questType    题目类型,1选择,2填空,3大题
 * @param optLayout    选项排序方式,1一列,2两列
 * @param questContent 题目内容
 * @param score        分值
 * @param opts         选项列表，按库中顺序（下标即 A/B/C）
 * @since 2026-11-24
 */
public record PracticeQuestVo(Integer questId,
                              Integer questNo,
                              Integer questType,
                              Integer optLayout,
                              String questContent,
                              Integer score,
                              List<PracticeOptVo> opts) {
}
