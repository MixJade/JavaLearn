package com.demo.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.model.entity.RecordPaper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.model.vo.PracticePaperVo;
import com.demo.model.vo.QuestResultVo;
import com.demo.model.vo.RecordHistoryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 试卷记录表 Mapper 接口
 * </p>
 *
 * @author MixJade
 * @since 2025-06-12
 */
@Mapper
public interface RecordPaperMapper extends BaseMapper<RecordPaper> {
    IPage<RecordPaper> getByPage(IPage<RecordPaper> page);

    /**
     * 刷题选择界面：每套试卷带上题数与做过的次数
     *
     * @return 试卷列表，没有试卷时为空集合
     */
    List<PracticePaperVo> getPracticeList();

    /**
     * 历史做题记录：按记录主键倒序
     *
     * @param paperId 试卷主键，为 null 时不按试卷过滤
     * @return 记录列表
     */
    List<RecordHistoryVo> getHistory(@Param("paperId") Integer paperId);


    /**
     * 一次刷题的逐题结果：题目内容与满分回查 exam_quest，避免记录表冗余存储
     *
     * @param recordId 试卷记录主键
     * @return 逐题结果，按题目序号升序
     */
    List<QuestResultVo> getRecordQuests(@Param("recordId") Integer recordId);
}
