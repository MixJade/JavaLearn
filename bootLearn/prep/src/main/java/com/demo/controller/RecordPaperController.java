package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.common.Result;
import com.demo.model.entity.RecordPaper;
import com.demo.model.vo.PracticePaperVo;
import com.demo.model.vo.PracticeQuestVo;
import com.demo.model.vo.RecordHistoryVo;
import com.demo.model.vo.SubmitPaperVo;
import com.demo.model.vo.SubmitResultVo;
import com.demo.service.IRecordPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 试卷记录表 前端控制器：分页查询 + 刷题
 * </p>
 *
 * @author MixJade
 * @since 2025-06-12
 */
@RestController
@RequestMapping("/api/recordPaper")
public class RecordPaperController {
    private final IRecordPaperService recordPaperService;

    @Autowired
    public RecordPaperController(IRecordPaperService recordPaperService) {
        this.recordPaperService = recordPaperService;
    }

    @PostMapping
    public Result add(@RequestBody RecordPaper recordPaper) {
        boolean addRes = recordPaperService.save(recordPaper);
        return Result.choice("添加", addRes);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        boolean deleteRes = recordPaperService.removeById(id);
        return Result.choice("删除", deleteRes);
    }

    @PutMapping
    public Result update(@RequestBody RecordPaper recordPaper) {
        boolean updateRes = recordPaperService.updateById(recordPaper);
        return Result.choice("修改", updateRes);
    }

    @GetMapping("/page")
    public IPage<RecordPaper> getPage(@RequestParam int pageNum, @RequestParam int pageSize) {
        return recordPaperService.getByPage(pageNum, pageSize);
    }

    /**
     * 刷题选择界面：试卷列表 + 各自的刷题概况
     */
    @GetMapping("/papers")
    public List<PracticePaperVo> getPapers() {
        return recordPaperService.getPaperList();
    }

    /**
     * 取整卷题目（不含答案）
     */
    @GetMapping("/{paperId}/quests")
    public List<PracticeQuestVo> getQuests(@PathVariable Integer paperId) {
        return recordPaperService.getQuests(paperId);
    }

    /**
     * 交卷判分
     */
    @PostMapping("/submit")
    public SubmitResultVo submit(@RequestBody SubmitPaperVo submit) {
        return recordPaperService.submitPaper(submit);
    }

    /**
     * 历史做题记录
     *
     * @param paperId 试卷主键，不传时查全部
     */
    @GetMapping("/history")
    public List<RecordHistoryVo> getHistory(@RequestParam(required = false) Integer paperId) {
        return recordPaperService.getHistory(paperId);
    }

    /**
     * 回看某一次做题的详情
     */
    @GetMapping("/record/{recordId}")
    public SubmitResultVo getRecord(@PathVariable Integer recordId) {
        return recordPaperService.getRecordDetail(recordId);
    }
}
