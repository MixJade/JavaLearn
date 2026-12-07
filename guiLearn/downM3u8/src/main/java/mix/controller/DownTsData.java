package mix.controller;

import mix.model.TsName;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 公共变量类
 */
public class DownTsData {
    private static final String DEAL_ITEM_NAME = "dealItemList.txt"; // 已完成清单的文件名
    private final String DIR_PATH; // ts存放的文件夹
    private final List<TsName> ALL_TS_LIST; // 完整清单(m3u8解析结果),供生成失败清单使用
    private final CopyOnWriteArrayList<TsName> TS_LIST = new CopyOnWriteArrayList<>(),
            alreadyTlList = new CopyOnWriteArrayList<>();
    private final AtomicInteger ERROR_COUNT = new AtomicInteger(0);

    public DownTsData(List<TsName> tsList, String dirPath) {
        DIR_PATH = dirPath;
        // 先留一份完整清单,下面筛掉已完成的项会改动传入的列表
        ALL_TS_LIST = List.copyOf(tsList);
        readDingItemFromFile(tsList);
        TS_LIST.addAll(tsList);
    }

    /**
     * 获取下一项待处理，并从待选列表中移除
     *
     * @return 下一项待处理的
     */
    TsName getNextItem() {
        if (TS_LIST.isEmpty()) {
            return null;
        }
        return TS_LIST.remove(0);
    }

    public int getProgress() {
        return alreadyTlList.size();
    }

    /**
     * 将已完成的项目加入已完成列表
     *
     * @param item 已完成项目
     */
    void setProgress(TsName item) {
        alreadyTlList.add(item);
    }

    /**
     * 从文件中读取已完成的项目，并与传来的列表进行筛选
     *
     * @param tsList 传来的列表
     */
    private void readDingItemFromFile(List<TsName> tsList) {
        try {
            Path filePath = Paths.get(DIR_PATH, DEAL_ITEM_NAME);
            if (Files.exists(filePath)) {
                // 文件存在
                List<String> lines = Files.readAllLines(filePath);
                List<TsName> haveTsName = new ArrayList<>();
                for (String line : lines) {
                    haveTsName.add(new TsName("", line));
                }
                // 循环并筛选掉已处理的
                tsList.removeAll(haveTsName);
                // 将已处理的加入已处理列表
                alreadyTlList.addAll(haveTsName);
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * 在程序结束时,将所有已完成的项目写入文件中
     */
    public void writeDealItemToFile() {
        writeNamesToFile(DEAL_ITEM_NAME, alreadyTlList.stream().map(TsName::fileName).toList());
    }

    /**
     * 生成下载失败清单:清单上有、但不在已完成清单里的ts。
     * <p>
     * 与重下失败ts的逻辑一致,直接拿完整清单减去已完成列表,文件只给人看,不参与程序运行。
     *
     * @return 失败清单的绝对路径,没有失败项或写入失败时返回 null
     */
    public String writeFailItemToFile() {
        Set<String> doneNames = alreadyTlList.stream()
                .map(TsName::fileName)
                .collect(Collectors.toSet());
        List<String> failNames = ALL_TS_LIST.stream()
                .map(TsName::fileName)
                .filter(name -> !doneNames.contains(name))
                .toList();
        if (failNames.isEmpty()) {
            return null;
        }
        return writeNamesToFile("下载失败清单（此清单仅供查看不参与程序运行）.txt", failNames);
    }

    /**
     * 将文件名列表写入文件夹下的指定文件(一行一个)
     *
     * @return 写入的文件绝对路径,写入失败时返回 null
     */
    private String writeNamesToFile(String fileName, List<String> names) {
        File file = new File(DIR_PATH, fileName);
        try {
            // 创建新文件
            if (!file.exists()) {
                //noinspection ResultOfMethodCallIgnored
                file.createNewFile();
            }
            // 创建FileWriter对象
            FileWriter writer = new FileWriter(file);
            // 向文件写入内容
            writer.write(String.join("\n", names));
            writer.close();
            return file.getAbsolutePath();
        } catch (IOException ignored) {
            return null;
        }
    }

    void addErrorCount() {
        ERROR_COUNT.incrementAndGet();
    }

    public int getErrCount() {
        return ERROR_COUNT.get();
    }
}
