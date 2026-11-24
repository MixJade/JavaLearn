package com.demo.model.vo;

import java.util.List;

/**
 * 单题的判分结果
 * <p>交卷时由判分逻辑组装；回看历史记录时直接由 record_quest 关联查询映射</p>
 *
 * @since 2026-11-24
 */
public class QuestResultVo {
    /**
     * 题目主键
     */
    private Integer questId;
    /**
     * 题目序号
     */
    private Integer questNo;
    /**
     * 题目类型,1选择,2填空,3大题
     */
    private Integer questType;
    /**
     * 题目内容
     */
    private String questContent;
    /**
     * 题目解析
     */
    private String questAnalysis;
    /**
     * 题目选项：回看错题时展示其它选项用，正确答案由 correctAnswer 的字母标出
     */
    private List<PracticeOptVo> optList;
    /**
     * 是否答对
     */
    private Boolean correct;
    /**
     * 我选中的选项主键（选择题），填空 / 大题为 null
     */
    private Integer opId;
    /**
     * 我的作答
     */
    private String myAnswer;
    /**
     * 正确答案
     */
    private String correctAnswer;
    /**
     * 本题得分
     */
    private Integer score;
    /**
     * 本题满分
     */
    private Integer fullScore;

    public Integer getQuestId() {
        return questId;
    }

    public void setQuestId(Integer questId) {
        this.questId = questId;
    }

    public Integer getQuestNo() {
        return questNo;
    }

    public void setQuestNo(Integer questNo) {
        this.questNo = questNo;
    }

    public Integer getQuestType() {
        return questType;
    }

    public void setQuestType(Integer questType) {
        this.questType = questType;
    }

    public String getQuestContent() {
        return questContent;
    }

    public void setQuestContent(String questContent) {
        this.questContent = questContent;
    }

    public String getQuestAnalysis() {
        return questAnalysis;
    }

    public void setQuestAnalysis(String questAnalysis) {
        this.questAnalysis = questAnalysis;
    }

    public List<PracticeOptVo> getOptList() {
        return optList;
    }

    public void setOptList(List<PracticeOptVo> optList) {
        this.optList = optList;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    public Integer getOpId() {
        return opId;
    }

    public void setOpId(Integer opId) {
        this.opId = opId;
    }

    public String getMyAnswer() {
        return myAnswer;
    }

    public void setMyAnswer(String myAnswer) {
        this.myAnswer = myAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getFullScore() {
        return fullScore;
    }

    public void setFullScore(Integer fullScore) {
        this.fullScore = fullScore;
    }
}
