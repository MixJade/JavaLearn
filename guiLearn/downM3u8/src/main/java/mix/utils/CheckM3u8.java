package mix.utils;

import mix.model.TsBlock;
import mix.model.TsSegment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 检查m3u8中的疑似广告
 * <p>
 * 按 #EXT-X-DISCONTINUITY 把文件切成播放组,再从两个角度找广告:
 * 1.重复播放组:同一段内容被插入多次,每次插入都是独立的一个块,必须分别删除;
 * 2.ts数量过少的播放组:正片分段多且时长杂乱,少于9个ts的组基本是插播广告。
 *
 * @since 2024-10-16 18:01:14
 */
public class CheckM3u8 {
    /**
     * ts 少于该数量的播放组,视为疑似广告
     */
    private static final int MIN_TS_COUNT = 9;

    /**
     * 判重时一个块至少要有几个ts(只有1个ts的块交给短块检查)
     */
    private static final int DUP_MIN_TS_COUNT = 2;

    private CheckM3u8() {
    }

    /**
     * 检查m3u8中的疑似广告(重复播放组 + ts数量过少的播放组)
     *
     * @param m3u8FilePath m3u8文件路径
     * @return 供界面显示的检查结果
     */
    public static String checkAd(String m3u8FilePath) {
        List<TsBlock> blocks;
        try {
            blocks = parseBlocks(Path.of(m3u8FilePath));
        } catch (IOException e) {
            return "读取 m3u8 失败:" + m3u8FilePath + "(" + e.getClass().getSimpleName() + ")";
        }
        return buildReport(blocks);
    }

    /**
     * 解析m3u8,按 #EXT-X-DISCONTINUITY 切分成播放组
     *
     * @param path m3u8文件路径
     * @return 播放组列表,按文件顺序
     */
    private static List<TsBlock> parseBlocks(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

        List<TsBlock> blocks = new ArrayList<>();
        List<TsSegment> segments = new ArrayList<>();
        String durationText = "";
        int extinfLine = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            int lineNo = i + 1;
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#EXT-X-DISCONTINUITY")) {
                if (!segments.isEmpty()) {
                    blocks.add(new TsBlock(blocks.size() + 1, List.copyOf(segments)));
                    segments.clear();
                }
                continue;
            }
            if (line.startsWith("#EXTINF:")) {
                // 形如 #EXTINF:3, 或 #EXTINF:1.76,
                int comma = line.indexOf(',');
                durationText = (comma > 0 ? line.substring(0, comma) : line)
                        .substring("#EXTINF:".length())
                        .trim();
                extinfLine = lineNo;
                continue;
            }
            if (line.startsWith("#")) {
                continue;
            }
            // 其余非#开头且非空的行走认为ts
            segments.add(new TsSegment(durationText, line, extinfLine > 0 ? extinfLine : lineNo, lineNo));
            durationText = "";
            extinfLine = 0;
        }
        // 文件末尾的最后一个块
        if (!segments.isEmpty()) {
            blocks.add(new TsBlock(blocks.size() + 1, List.copyOf(segments)));
        }
        return blocks;
    }

    /**
     * 生成检查结果:只给出要删的行号与每段的第一个ts
     *
     * @param blocks 播放组列表
     * @return 结果文本
     */
    private static String buildReport(List<TsBlock> blocks) {
        if (blocks.size() == 1) {
            return "没有 #EXT-X-DISCONTINUITY,无法切分播放组,不检查广告";
        }

        List<List<TsBlock>> dupGroups = findDupGroups(blocks);
        Set<Integer> dupBlockNos = new HashSet<>();
        dupGroups.forEach(group -> group.forEach(block -> dupBlockNos.add(block.no())));

        // 过短的块:排除最后一个块(视频结尾本身就是收尾的几秒)与已列在重复组里的块
        TsBlock lastBlock = blocks.get(blocks.size() - 1);
        List<TsBlock> shortBlocks = blocks.stream()
                .filter(block -> block.tsCount() < MIN_TS_COUNT)
                .filter(block -> block.no() != lastBlock.no())
                .filter(block -> !dupBlockNos.contains(block.no()))
                .toList();

        StringBuilder out = new StringBuilder();
        out.append("共 ").append(blocks.size()).append(" 个播放组:重复组 ").append(dupGroups.size()).append(" 处");
        if (!dupGroups.isEmpty()) {
            out.append('(').append(dupBlockNos.size()).append(" 个块)");
        }
        out.append(",ts 过少 ").append(shortBlocks.size()).append(" 个");
        if (lastBlock.tsCount() < MIN_TS_COUNT) {
            out.append("(末尾收尾块已忽略)");
        }
        out.append('\n');

        for (int i = 0; i < dupGroups.size(); i++) {
            List<TsBlock> group = dupGroups.get(i);
            out.append("\n【重复组 ").append(i + 1).append("】").append(group.get(0).tsCount())
                    .append(" 个ts一组,出现 ").append(group.size()).append(" 次,都要删\n");
            group.forEach(block -> appendBlockLine(out, block));
        }
        if (dupGroups.isEmpty()) {
            out.append("\n【重复组】未发现\n");
        }

        out.append("\n【ts 过少(< ").append(MIN_TS_COUNT).append(" 个)】");
        if (shortBlocks.isEmpty()) {
            out.append("未发现\n");
            return out.toString();
        }
        out.append('\n');
        shortBlocks.forEach(block -> appendBlockLine(out, block));
        return out.toString();
    }

    /**
     * 按指纹分组,筛出出现两次以上的重复播放组(保持文件中的先后顺序)
     */
    private static List<List<TsBlock>> findDupGroups(List<TsBlock> blocks) {
        Map<String, List<TsBlock>> blockMap = new LinkedHashMap<>();
        for (TsBlock block : blocks) {
            if (block.tsCount() < DUP_MIN_TS_COUNT) {
                continue;
            }
            blockMap.computeIfAbsent(block.dupKey(), key -> new ArrayList<>()).add(block);
        }
        return blockMap.values().stream()
                .filter(group -> group.size() > 1)
                .toList();
    }

    /**
     * 一个块一行:行号范围 + 第一个ts
     */
    private static void appendBlockLine(StringBuilder out, TsBlock block) {
        out.append("  第 ").append(block.startLine()).append('-').append(block.endLine()).append(" 行  ")
                .append(block.startTs()).append('\n');
    }
}
