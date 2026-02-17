package com.xuecheng.media;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

//断点续传技术
public class BigFileTest {


    /**
     * @description 测试大文件上传
     * @param
     * @return void
     * @author Mr.M
     * @date 2022/9/13 9:05
     */
    //文件分块
    @Test
    public void testChunk() throws IOException {
        //源文件
        File sourceFile = new File("F:/pg/屏幕录制2.mp4");
        String chunkPath = "F:/pg/test_bigfile/chunk/";
        File chunkFolder  = new File(chunkPath);
        if (!chunkFolder.exists()) {
            chunkFolder.mkdirs();
        }
        //分开大小
        long chunkSize = 1024 * 1024 * 5;
        //分块数量
        long chunkNum = (long) Math.ceil(sourceFile.length() * 1.0 / chunkSize);
        //缓存大小
        byte[] b = new byte[1024];
        //使用RandomAccessFile读
        RandomAccessFile raf_read = new RandomAccessFile(sourceFile, "r");
        //分块
        for (int i = 0; i < chunkNum; i++) {
            File file = new File(chunkPath + i);
            if(file.exists()){
                file.delete();
            }
            boolean newFile = file.createNewFile();
            if(newFile){
                //向分块文件中写入数据
                RandomAccessFile raf_write = new RandomAccessFile(file, "rw");
                int len = -1;
                while ((len = raf_read.read(b)) != -1) {
                    raf_write.write(b, 0, len);
                    if(file.length() >= chunkSize){
                        break;
                    }

                }
                raf_write.close();
                System.out.println("完成分块"+i);
            }

        }

        raf_read.close();
    }

    //文件合并
    @Test
    public void testMerge() throws IOException {
    // 块文件
        File chunkFolder  = new File("F:/pg/test_bigfile/chunk/");
    //原始文件
        File originalFile  = new File("F:/pg/屏幕录制2.mp4");
    //合并文件
        File mergeFile  = new File("F:/pg/屏幕录制02.mp4");
        if (mergeFile.exists()) {
            mergeFile.delete();
        }
    //创建新的合并文件
        mergeFile.createNewFile();
        //写文件
        RandomAccessFile raf_write = new RandomAccessFile(mergeFile, "rw");
        byte[] b = new byte[1024];
        raf_write.seek(0);

        File[] files = chunkFolder.listFiles();
        List<File> filelist = Arrays.asList(files);
        //从小到大排序
        Collections.sort(filelist, new Comparator<File>() {
            @Override
            public int compare(File o1, File o2) {
                return Integer.parseInt(o1.getName()) - Integer.parseInt(o2.getName());
            }
        });
        //合并文件
        for (File chunkFile : filelist) {
            RandomAccessFile raf_read = new RandomAccessFile(chunkFile, "rw");
            int len = -1;
            while ((len = raf_read.read(b)) != -1) {
                raf_write.write(b, 0, len);

            }
            raf_read.close();
        }
        raf_write.close();

        //校验
        //校验文件
        try (

                FileInputStream fileInputStream = new FileInputStream(originalFile);
                FileInputStream mergeFileStream = new FileInputStream(mergeFile);

        ) {
            //取出原始文件的md5
            String originalMd5 = DigestUtils.md5Hex(fileInputStream);
            //取出合并文件的md5进行比较
            String mergeFileMd5 = DigestUtils.md5Hex(mergeFileStream);
            if (originalMd5.equals(mergeFileMd5)) {
                System.out.println("合并文件成功");
            } else {
                System.out.println("合并文件失败");
            }


        }

    }


}
