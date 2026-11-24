package com.demo.model.vo;

import com.demo.model.entity.ExamQuestOpt;

/**
 * 刷题用的选项：只有内容，刻意不含 is_correct，答案只在后端参与判分
 *
 * @param optId   选项主键
 * @param optCont 选项内容
 * @param imgName 图片名称
 * @since 2026-11-24
 */
public record PracticeOptVo(Integer optId, String optCont, String imgName) {

    public static PracticeOptVo of(ExamQuestOpt opt) {
        return new PracticeOptVo(opt.getOptId(), opt.getOptCont(), opt.getImgName());
    }
}
