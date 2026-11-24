package com.demo.model.vo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交卷请求：一次刷题的完整作答，记录也在此时落库
 *
 * @param paperId   试卷主键
 * @param startTime 开始做题的时刻，由前端上报，用于算耗时
 * @param answers   逐题作答
 * @since 2026-11-24
 */
public record SubmitPaperVo(Integer paperId, LocalDateTime startTime, List<AnswerItemVo> answers) {
}
