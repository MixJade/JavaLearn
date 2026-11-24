package com.demo.model.vo;

/**
 * 交卷时提交的单题作答
 *
 * @param questId 题目主键
 * @param optId   选择题选中的选项主键，填空 / 大题为 null
 * @param answer  填空 / 大题的作答文本，选择题为空串
 * @since 2026-11-24
 */
public record AnswerItemVo(Integer questId, Integer optId, String answer) {
}
