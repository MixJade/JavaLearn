package com.demo.model.vo;

import java.time.LocalDateTime;

/**
 * 历史做题记录：一次已完成的刷题
 *
 * @since 2026-11-24
 */
public class RecordHistoryVo {
    /**
     * 记录主键
     */
    private Integer recordId;
    /**
     * 试卷主键
     */
    private Integer paperId;
    /**
     * 试卷名称
     */
    private String paperName;
    /**
     * 得分
     */
    private Integer finishScore;
    /**
     * 试卷总分
     */
    private Integer totalScore;
    /**
     * 题目总数
     */
    private Integer questCount;
    /**
     * 答对题数
     */
    private Integer correctCount;
    /**
     * 耗时(秒)
     */
    private Integer duration;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    public Integer getRecordId() {
        return recordId;
    }

    public void setRecordId(Integer recordId) {
        this.recordId = recordId;
    }

    public Integer getPaperId() {
        return paperId;
    }

    public void setPaperId(Integer paperId) {
        this.paperId = paperId;
    }

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    public Integer getFinishScore() {
        return finishScore;
    }

    public void setFinishScore(Integer finishScore) {
        this.finishScore = finishScore;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getQuestCount() {
        return questCount;
    }

    public void setQuestCount(Integer questCount) {
        this.questCount = questCount;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(LocalDateTime finishTime) {
        this.finishTime = finishTime;
    }
}
