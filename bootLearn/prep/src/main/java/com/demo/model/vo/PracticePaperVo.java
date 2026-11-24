package com.demo.model.vo;

/**
 * 刷题选择界面：一套试卷 + 它的刷题概况
 *
 * @since 2026-11-24
 */
public class PracticePaperVo {
    /**
     * 试卷主键
     */
    private Integer paperId;
    /**
     * 试卷名称
     */
    private String paperName;
    /**
     * 题源分类名称
     */
    private String categoryName;
    /**
     * 总分
     */
    private Integer totalScore;
    /**
     * 考试时长(秒)
     */
    private Integer duration;
    /**
     * 题目数量
     */
    private Integer questCount;
    /**
     * 已做次数
     */
    private Integer practiceCount;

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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getQuestCount() {
        return questCount;
    }

    public void setQuestCount(Integer questCount) {
        this.questCount = questCount;
    }

    public Integer getPracticeCount() {
        return practiceCount;
    }

    public void setPracticeCount(Integer practiceCount) {
        this.practiceCount = practiceCount;
    }
}
