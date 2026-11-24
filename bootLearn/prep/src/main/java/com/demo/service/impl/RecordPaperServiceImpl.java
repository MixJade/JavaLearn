package com.demo.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.mapper.RecordPaperMapper;
import com.demo.model.entity.ExamPaper;
import com.demo.model.entity.ExamQuest;
import com.demo.model.entity.ExamQuestOpt;
import com.demo.model.entity.RecordPaper;
import com.demo.model.entity.RecordQuest;
import com.demo.model.vo.AnswerItemVo;
import com.demo.model.vo.PracticeOptVo;
import com.demo.model.vo.PracticePaperVo;
import com.demo.model.vo.PracticeQuestVo;
import com.demo.model.vo.QuestAndOptVo;
import com.demo.model.vo.QuestResultVo;
import com.demo.model.vo.RecordHistoryVo;
import com.demo.model.vo.SubmitPaperVo;
import com.demo.model.vo.SubmitResultVo;
import com.demo.service.IExamPaperService;
import com.demo.service.IRecordPaperService;
import com.demo.service.IRecordQuestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 试卷记录表 服务实现类：分页查询 + 刷题业务
 * </p>
 *
 * @author MixJade
 * @since 2025-06-12
 */
@Service
public class RecordPaperServiceImpl extends ServiceImpl<RecordPaperMapper, RecordPaper> implements IRecordPaperService {
    private final IExamPaperService examPaperService;
    private final IRecordQuestService recordQuestService;

    @Autowired
    public RecordPaperServiceImpl(IExamPaperService examPaperService,
                                  IRecordQuestService recordQuestService) {
        this.examPaperService = examPaperService;
        this.recordQuestService = recordQuestService;
    }

    @Override
    public IPage<RecordPaper> getByPage(int pageNum, int pageSize) {
        return baseMapper.getByPage(new Page<>(pageNum, pageSize));
    }

    @Override
    public List<PracticePaperVo> getPaperList() {
        return baseMapper.getPracticeList();
    }

    @Override
    public List<PracticeQuestVo> getQuests(Integer paperId) {
        return examPaperService.getQuestAndOpts(paperId).stream()
                .map(vo -> new PracticeQuestVo(
                        vo.examQuest().getQuestId(),
                        vo.examQuest().getQuestNo(),
                        vo.examQuest().getQuestType(),
                        vo.examQuest().getOptLayout(),
                        vo.examQuest().getQuestContent(),
                        vo.examQuest().getScore(),
                        toOptVoList(vo.examQuestOpts())))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubmitResultVo submitPaper(SubmitPaperVo submit) {
        Map<Integer, AnswerItemVo> answerMap = submit.answers().stream()
                .collect(Collectors.toMap(AnswerItemVo::questId, answer -> answer));

        // 1.判分：选择题看选中选项的 is_correct，填空 / 大题比对文本
        List<QuestResultVo> questResults = new ArrayList<>();
        for (QuestAndOptVo vo : examPaperService.getQuestAndOpts(submit.paperId())) {
            ExamQuest quest = vo.examQuest();
            List<ExamQuestOpt> opts = vo.examQuestOpts();
            AnswerItemVo answer = answerMap.get(quest.getQuestId());

            QuestResultVo result = new QuestResultVo();
            result.setQuestId(quest.getQuestId());
            result.setQuestNo(quest.getQuestNo());
            result.setQuestType(quest.getQuestType());
            result.setQuestContent(quest.getQuestContent());
            result.setQuestAnalysis(quest.getQuestAnalysis());
            result.setOptList(toOptVoList(opts));
            result.setCorrectAnswer(buildCorrectAnswer(quest.getQuestType(), opts));
            result.setFullScore(quest.getScore());

            if (quest.getQuestType() == 1) {
                Integer myOptId = answer == null ? null : answer.optId();
                ExamQuestOpt picked = opts.stream()
                        .filter(opt -> opt.getOptId().equals(myOptId))
                        .findFirst().orElse(null);
                boolean correct = picked != null && Boolean.TRUE.equals(picked.getIsCorrect());
                result.setOpId(picked == null ? null : picked.getOptId());
                result.setMyAnswer(picked == null ? "" : optLabel(opts, picked));
                result.setCorrect(correct);
                result.setScore(correct ? quest.getScore() : 0);
            } else {
                String myAnswer = answer == null ? "" : answer.answer();
                boolean correct = isRightText(myAnswer, result.getCorrectAnswer());
                result.setMyAnswer(myAnswer);
                result.setCorrect(correct);
                result.setScore(correct ? quest.getScore() : 0);
            }
            questResults.add(result);
        }

        int finishScore = questResults.stream().mapToInt(QuestResultVo::getScore).sum();
        int correctCount = (int) questResults.stream().filter(q -> Boolean.TRUE.equals(q.getCorrect())).count();

        // 2.记录只在交卷时落库：开始时间由前端上报，完成时间取当前
        LocalDateTime finishTime = LocalDateTime.now();
        RecordPaper record = new RecordPaper();
        record.setPaperId(submit.paperId());
        record.setFinishScore(finishScore);
        record.setStartTime(submit.startTime());
        record.setFinishTime(finishTime);
        save(record);

        // 3.逐题记录：op_id 存选中的选项，op_name / correct_op_name 留字母或文本便于回看
        List<RecordQuest> recordQuests = questResults.stream().map(result -> {
            RecordQuest rq = new RecordQuest();
            rq.setRecordId(record.getRecordId());
            rq.setQuestId(result.getQuestId());
            rq.setQuestType(result.getQuestType());
            rq.setQuestNo(result.getQuestNo());
            rq.setOpId(result.getOpId());
            rq.setOpName(result.getMyAnswer());
            rq.setCorrectOpName(result.getCorrectAnswer());
            rq.setScore(result.getScore());
            return rq;
        }).toList();
        recordQuestService.saveBatch(recordQuests);

        // 总分直接取试卷表：题目保存时已回写
        ExamPaper paper = examPaperService.getById(submit.paperId());
        return new SubmitResultVo(record.getRecordId(), paper.getPaperId(), paper.getPaperName(),
                finishScore, paper.getTotalScore(), questResults.size(), correctCount,
                elapsedSeconds(record.getStartTime(), finishTime), finishTime, questResults);
    }

    @Override
    public List<RecordHistoryVo> getHistory(Integer paperId) {
        return baseMapper.getHistory(paperId);
    }

    @Override
    public SubmitResultVo getRecordDetail(Integer recordId) {
        RecordPaper record = getById(recordId);
        ExamPaper paper = examPaperService.getById(record.getPaperId());
        List<QuestResultVo> questResults = baseMapper.getRecordQuests(recordId);

        // 回看错题时展示全部选项：选项内容随题目一起带出
        Map<Integer, List<PracticeOptVo>> optMap = examPaperService.getQuestAndOpts(record.getPaperId()).stream()
                .collect(Collectors.toMap(vo -> vo.examQuest().getQuestId(), vo -> toOptVoList(vo.examQuestOpts())));
        questResults.forEach(result -> result.setOptList(optMap.getOrDefault(result.getQuestId(), List.of())));

        int correctCount = (int) questResults.stream().filter(q -> Boolean.TRUE.equals(q.getCorrect())).count();
        return new SubmitResultVo(record.getRecordId(), paper.getPaperId(), paper.getPaperName(),
                record.getFinishScore(), paper.getTotalScore(), questResults.size(), correctCount,
                elapsedSeconds(record.getStartTime(), record.getFinishTime()),
                record.getFinishTime(), questResults);
    }

    private List<PracticeOptVo> toOptVoList(List<ExamQuestOpt> opts) {
        return opts.stream().map(PracticeOptVo::of).toList();
    }

    /**
     * 选项字母：题目选项按主键升序返回，下标即 A/B/C
     */
    private String optLabel(List<ExamQuestOpt> opts, ExamQuestOpt picked) {
        return String.valueOf((char) ('A' + opts.indexOf(picked)));
    }

    /**
     * 正确答案：选择题取标记为正确的选项字母（多选按字母升序拼串）；
     * 填空 / 大题取标记为正确的第一个选项内容，没有标记时退化为第一个选项内容
     */
    private String buildCorrectAnswer(Integer questType, List<ExamQuestOpt> opts) {
        if (questType == 1) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < opts.size(); i++) {
                if (Boolean.TRUE.equals(opts.get(i).getIsCorrect()))
                    sb.append((char) ('A' + i));
            }
            return sb.toString();
        }
        for (ExamQuestOpt opt : opts) {
            if (Boolean.TRUE.equals(opt.getIsCorrect())) return opt.getOptCont();
        }
        return opts.isEmpty() ? "" : opts.get(0).getOptCont();
    }

    /**
     * 填空 / 大题判分：忽略空白与大小写
     */
    private boolean isRightText(String myAnswer, String correctAnswer) {
        return !myAnswer.isBlank() && !correctAnswer.isBlank()
                && myAnswer.equals(correctAnswer);
    }

    /**
     * 耗时秒数：start_time 是秒级 datetime，写入时会四舍五入，
     * 同一秒内交卷可能算出负数，这里夹到 0
     */
    private int elapsedSeconds(LocalDateTime start, LocalDateTime end) {
        return (int) Math.max(0, Duration.between(start, end).getSeconds());
    }
}
