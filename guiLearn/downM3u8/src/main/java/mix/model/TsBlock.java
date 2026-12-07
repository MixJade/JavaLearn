package mix.model;

import java.util.List;
import java.util.Locale;

/**
 * m3u8中的一个播放组(被 #EXT-X-DISCONTINUITY 切分出来的一整段)
 * <p>
 * 一个播放组=广告插入的完整单元,删除时要整段删,所以必须保留组内全部ts。
 *
 * @param no       组序号,从1开始
 * @param segments 组内的ts分段,按文件顺序
 */
public record TsBlock(int no, List<TsSegment> segments) {

    /**
     * 判重时取前几个分段的时长作为指纹
     */
    private static final int DUP_HEAD_LEN = 4;

    /**
     * 组内ts数量
     */
    public int tsCount() {
        return segments.size();
    }

    /**
     * 组内第一个 #EXTINF 所在行号
     */
    public int startLine() {
        return segments.isEmpty() ? 0 : segments.get(0).extinfLine();
    }

    /**
     * 组内最后一个ts所在行号
     */
    public int endLine() {
        return segments.isEmpty() ? 0 : segments.get(segments.size() - 1).tsLine();
    }

    /**
     * 组内第一个ts的名字
     */
    public String startTs() {
        return segments.isEmpty() ? "" : segments.get(0).tsName();
    }

    /**
     * 判重用的指纹:前4段时长(归一化) + ts数量。
     * <p>
     * 加入ts数量是为了避免"正文块开头恰好也是相同4个时长"造成的误报:
     * 同一段广告被重复插入时,分段的时长与数量必然完全一致。
     */
    public String dupKey() {
        StringBuilder key = new StringBuilder();
        segments.stream()
                .limit(DUP_HEAD_LEN)
                .forEach(segment -> key.append(String.format(Locale.ROOT, "%.3f", segment.duration())).append('|'));
        return key.append(segments.size()).toString();
    }
}
