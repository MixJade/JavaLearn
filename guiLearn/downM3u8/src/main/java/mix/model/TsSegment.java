package mix.model;

/**
 * m3u8中的一个ts分段
 *
 * @param durationText #EXTINF 中的时长原文(已去掉 #EXTINF: 与结尾逗号),如 3、1.76
 * @param tsName       ts的文件名或路径
 * @param extinfLine   #EXTINF 所在行号(从1开始)
 * @param tsLine       ts 所在行号(从1开始)
 */
public record TsSegment(String durationText, String tsName, int extinfLine, int tsLine) {

    /**
     * 时长(秒),解析失败按 0 处理
     */
    public double duration() {
        try {
            return Double.parseDouble(durationText);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
