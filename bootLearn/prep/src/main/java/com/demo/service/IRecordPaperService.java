package com.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.model.entity.RecordPaper;
import com.demo.model.vo.PracticePaperVo;
import com.demo.model.vo.PracticeQuestVo;
import com.demo.model.vo.RecordHistoryVo;
import com.demo.model.vo.SubmitPaperVo;
import com.demo.model.vo.SubmitResultVo;

import java.util.List;

/**
 * <p>
 * 试卷记录表 服务类
 * </p>
 *
 * @author MixJade
 * @since 2025-08-29
 */
public interface IRecordPaperService extends IService<RecordPaper> {
    IPage<RecordPaper> getByPage(int pageNum, int pageSize);

    /**
     * 刷题选择界面：试卷列表 + 各自的刷题概况
     */
    List<PracticePaperVo> getPaperList();

    /**
     * 取整卷题目（不含答案）
     */
    List<PracticeQuestVo> getQuests(Integer paperId);

    /**
     * 交卷：判分并落库试卷记录与逐题记录，返回逐题结果
     */
    SubmitResultVo submitPaper(SubmitPaperVo submit);

    /**
     * 历史做题记录
     *
     * @param paperId 试卷主键，为 null 时查全部
     */
    List<RecordHistoryVo> getHistory(Integer paperId);

    /**
     * 回看某一次做题的详情
     */
    SubmitResultVo getRecordDetail(Integer recordId);
}
