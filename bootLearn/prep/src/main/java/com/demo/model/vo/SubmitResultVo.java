package com.demo.model.vo;

import java.util.List;

/**
 * 交卷结果 / 历史记录详情
 *
 * @param recordId     试卷记录主键
 * @param paperId      试卷主键
 * @param paperName    试卷名称
 * @param finishScore  得分
 * @param totalScore   试卷总分
 * @param questCount   题目总数
 * @param correctCount 答对题数
 * @param duration     耗时(秒)
 * @param finishTime   完成时间
 * @param questResults 逐题结果
 * @since 2026-11-24
 */
public record SubmitResultVo(Integer recordId,
                             Integer paperId,
                             String paperName,
                             Integer finishScore,
                             Integer totalScore,
                             Integer questCount,
                             Integer correctCount,
                             Integer duration,
                             java.time.LocalDateTime finishTime,
                             List<QuestResultVo> questResults) {
}
