package com.xuecheng.media.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.j256.simplemagic.ContentInfo;
import com.j256.simplemagic.ContentInfoUtil;
import com.xuecheng.base.exception.XueChengPlusException;
import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.base.model.RestResponse;
import com.xuecheng.media.mapper.MediaFilesMapper;
import com.xuecheng.media.mapper.MediaProcessMapper;
import com.xuecheng.media.model.dto.QueryMediaParamsDto;
import com.xuecheng.media.model.dto.UploadFileParamsDto;
import com.xuecheng.media.model.dto.UploadFileResultDto;
import com.xuecheng.media.model.po.MediaFiles;
import com.xuecheng.media.model.po.MediaProcess;
import com.xuecheng.media.service.MediaFileService;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @description TODO
 * @author Mr.M
 * @date 2022/9/10 8:58
 * @version 1.0
 */
 @Service
 @Slf4j
public class MediaFileServiceImpl implements MediaFileService {

  @Autowired
 MediaFilesMapper mediaFilesMapper;
 @Autowired
 MinioClient minioClient;
 @Autowired
 MediaFileService mediaFileService;
 @Autowired
 MediaProcessMapper mediaProcessMapper;


 //普通文件桶
 @Value("${minio.bucket.files}")
 private String bucket_Files;
 //视频文件桶
 @Value("${minio.bucket.videofiles}")
 private String bucket_Video;

 @Override
 public PageResult<MediaFiles> queryMediaFiels(Long companyId,PageParams pageParams, QueryMediaParamsDto queryMediaParamsDto) {

  //构建查询条件对象
  LambdaQueryWrapper<MediaFiles> queryWrapper = new LambdaQueryWrapper<>();
  
  //分页对象
  Page<MediaFiles> page = new Page<>(pageParams.getPageNo(), pageParams.getPageSize());
  // 查询数据内容获得结果
  Page<MediaFiles> pageResult = mediaFilesMapper.selectPage(page, queryWrapper);
  // 获取数据列表
  List<MediaFiles> list = pageResult.getRecords();
  // 获取数据总数
  long total = pageResult.getTotal();
  // 构建结果集
  PageResult<MediaFiles> mediaListResult = new PageResult<>(list, total, pageParams.getPageNo(), pageParams.getPageSize());
  return mediaListResult;

 }

 // 根据扩展名获取
private String getMimeType(String extension){
  if(extension==null)
   extension = "";
//根据扩展名取出mimeType
 ContentInfo extensionMatch = ContentInfoUtil.findExtensionMatch(extension);
 //通用mimeType，字节流
 String mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
 if(extensionMatch!=null){
  mimeType = extensionMatch.getMimeType();
 }
 return mimeType;

}

//获取文件默认存储目录路径 年/月/日
 private String getDefaultFolderPath(){
  SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

  return sdf.format(new Date()).replace("-", "/")+"/";
 }

 //获取文件的md5
 private String getFileMd5(File file){
  try (FileInputStream fileInputStream = new FileInputStream(file)) {
   String fileMd5 = DigestUtils.md5Hex(fileInputStream);
   return fileMd5;
  } catch (Exception e) {
   e.printStackTrace();
   return null;
  }

 }


 /**
  * @description 将文件写入minIO
  * @param localFilePath  文件地址
  * @param bucket  桶
  * @param objectName 对象名称
  * @return void
  * @author Mr.M
  * @date 2022/10/12 21:22
  */
 public boolean addMediaFilesToMinIO(String localFilePath,String mimeType,String bucket, String objectName){

  try {
   UploadObjectArgs testbucket = UploadObjectArgs.builder()
           .bucket(bucket)
           .object(objectName)
           .filename(localFilePath)
           .contentType(mimeType)
           .build();
   minioClient.uploadObject(testbucket);
   log.debug("上传文件到minio成功,bucket:{},objectName:{}",bucket,objectName);
   System.out.println("上传成功");
   return true;
  } catch (Exception e) {
   e.printStackTrace();
   log.error("上传文件到minio出错,bucket:{},objectName:{},错误原因:{}",bucket,objectName,e.getMessage(),e);
   XueChengPlusException.cast("上传文件到文件系统失败");
  }
  return false;

 }

 /**
  * @description 将文件信息添加到文件表
  * @param companyId  机构id
  * @param fileMd5  文件md5值
  * @param uploadFileParamsDto  上传文件的信息
  * @param bucket  桶
  * @param objectName 对象名称
  * @return com.xuecheng.media.model.po.MediaFiles
  * @author Mr.M
  * @date 2022/10/12 21:22
  */
 @Transactional
 public MediaFiles addMediaFilesToDb(Long companyId,String fileMd5,UploadFileParamsDto uploadFileParamsDto,String bucket,String objectName){
  //从数据库查询文件
  MediaFiles mediaFiles = mediaFilesMapper.selectById(fileMd5);
  if (mediaFiles == null) {
   mediaFiles = new MediaFiles();
   //拷贝基本信息
   BeanUtils.copyProperties(uploadFileParamsDto, mediaFiles);
   mediaFiles.setId(fileMd5);
   mediaFiles.setFileId(fileMd5);
   mediaFiles.setCompanyId(companyId);
   mediaFiles.setUrl("/" + bucket + "/" + objectName);
   mediaFiles.setBucket(bucket);
   mediaFiles.setFilePath(objectName);
   mediaFiles.setCreateDate(LocalDateTime.now());
   mediaFiles.setAuditStatus("002003");
   mediaFiles.setStatus("1");
   //保存文件信息到文件表
   int insert = mediaFilesMapper.insert(mediaFiles);
   if (insert < 0) {
    log.error("保存文件信息到数据库失败,{}",mediaFiles.toString());
    XueChengPlusException.cast("保存文件信息失败");
   }

   //添加到待处理任务表
   addWaitingTask(mediaFiles);
   log.debug("保存文件信息到数据库成功,{}",mediaFiles.toString());

  }

  return mediaFiles;

 }

 /**
  * 添加待处理任务
  * @param mediaFiles 媒资文件信息
  */
 private void addWaitingTask(MediaFiles mediaFiles){

  //文件名称
  String filename = mediaFiles.getFilename();
 // 文件扩展名
  String extension = filename.substring(filename.lastIndexOf("."));
  //获取文件的 minetype
  String mimeType = getMimeType(extension);
  if(mimeType.equals("video/mp4")){ //如果是MP4视屏文件则写入待处理任务
   MediaProcess mediaProcess = new MediaProcess();
   BeanUtils.copyProperties(mediaFiles, mediaProcess);
   mediaProcess.setStatus("1");//待处理
    mediaProcess.setCreateDate(LocalDateTime.now()); //创建时间
   mediaProcess.setUrl(null);
   mediaProcess.setFailCount(0); //失败次数 默认0
   mediaProcessMapper.insert(mediaProcess);
  } else if (mimeType.equals("video/x-msvideo")) {
   MediaProcess mediaProcess = new MediaProcess();
   BeanUtils.copyProperties(mediaFiles, mediaProcess);
   mediaProcess.setStatus("1");//待处理
   mediaProcess.setCreateDate(LocalDateTime.now()); //创建时间
   mediaProcess.setUrl(null);
   mediaProcess.setFailCount(0); //失败次数 默认0
   mediaProcessMapper.insert(mediaProcess);
  }


 }


 /**
  * @description 检查文件是否存在
  * @param fileMd5 文件的md5
  * @return com.xuecheng.base.model.RestResponse<java.lang.Boolean> true表示文件存在，false文件不存在
  * @author Mr.M
  * @date 2022/9/10 9:05
  */
 @Override
 public RestResponse<Boolean> checkFile(String fileMd5) {
  //查询信息
  MediaFiles mediaFiles = mediaFilesMapper.selectById(fileMd5);
  if (mediaFiles != null) {
   //桶
   String bucket = mediaFiles.getBucket();
   String filePath = mediaFiles.getFilePath();
   InputStream inputStream = null;

   try {
    inputStream = minioClient.getObject(
            GetObjectArgs.builder()
                    .bucket(bucket)
                    .object(filePath)
                    .build());


    if (inputStream != null) {
     //文件已存在
     return RestResponse.success(true);
    }
//    inputStream.close();
   } catch (Exception e) {

   }

  }
  //文件不存在
  return RestResponse.success(false);
 }

 /**
  * @description 检查分块是否存在
  * @param fileMd5 文件md5
  * @param chunkIndex 分块序号
  * @return com.xuecheng.base.model.RestResponse<java.lang.Boolean> true表示分块存在，false分块不存在
  * @author Mr.M
  * @date 2022/9/10 9:05
  */
 @Override
 public RestResponse<Boolean> checkChunk(String fileMd5, int chunkIndex) {
  //得到分块文件目录
  String chunkFileFolderPath  = getChunkFileFolderPath(fileMd5);
  //得到分块文件的路径
  String chunkFilePath = chunkFileFolderPath + chunkIndex;
  InputStream fileInputStream = null;
  try {
   fileInputStream = minioClient.getObject(
           GetObjectArgs.builder()
                   .bucket(bucket_Video)
                   .object(chunkFilePath)
                   .build());


   if (fileInputStream != null) {
    //分块已存在
    return RestResponse.success(true);
   }
//   fileInputStream.close();

  } catch (Exception e) {

  }
  //分块未存在
  return RestResponse.success(false);

 }
/**
  * @description 上传分块文件
  * @param fileMd5 文件md5
  * @param chunk 分块序号
  * @param localChunkFilePath 分块文件本地路径
  * @return com.xuecheng.base.model.RestResponse
  * @author Mr.M
  * @date 2022/9/10 9:05
  */
 @Override
 public RestResponse uploadChunk(String fileMd5, int chunk, String localChunkFilePath) {

  //得到分块文件的目录路径
   String chunkFileFolderPath  = getChunkFileFolderPath(fileMd5);
  //得到分块文件的路径
  String chunkFilePath = chunkFileFolderPath + chunk;
  //mimeType
  String mimeType = getMimeType(null);
  //将文件存储至minIO
  boolean b = addMediaFilesToMinIO(localChunkFilePath, mimeType, bucket_Video, chunkFilePath);
  if(!b){
   log.debug("上传分块文件失败:{}", chunkFilePath);
   return RestResponse.validfail(false, "上传分块失败");
  }
  log.debug("上传分块文件成功:{}",chunkFilePath);
  return RestResponse.success(true);
 }
/**
  * @description 合并文件
  * @param companyId 机构id
  * @param fileMd5 文件md5
  * @param chunkTotal 分块总和
  * @param uploadFileParamsDto 文件信息
  * @return com.xuecheng.base.model.RestResponse
  * @author Mr.M
  * @date 2022/9/10 9:05
  */
 @Override
 public RestResponse mergechunks(Long companyId, String fileMd5, int chunkTotal, UploadFileParamsDto uploadFileParamsDto) {
  //=====获取分块文件路径=====
  String chunkFileFolderPath = getChunkFileFolderPath(fileMd5);
  //组成将分块文件路径组成
  List<ComposeSource> sources = Stream.iterate(0, i -> ++i)
          .limit(chunkTotal)
          .map(i ->
          ComposeSource.builder()
           .bucket(bucket_Video)
           .object(chunkFileFolderPath.concat(Integer.toString(i)))
           .build())
          .collect(Collectors.toList());
  //=====合并=====
  //文件名称
  String fileName = uploadFileParamsDto.getFilename();
  //文件扩展名
  String extName = fileName.substring(fileName.lastIndexOf("."));
  //合并文件路径
  String mergeFilePath = getFilePathByMd5(fileMd5, extName);

  try {
   //合并文件
   minioClient.composeObject(
           ComposeObjectArgs.builder()
            .bucket(bucket_Video)
            .object(mergeFilePath)
            .sources(sources)
            .build());
   log.debug("合并文件成功:{}",mergeFilePath);
  } catch (Exception e) {
   log.error("合并文件失败,fileMd5:{},异常:{}",fileMd5,e.getMessage(),e);
   return RestResponse.validfail(false, "合并文件失败。");
  }

  //验证MD5
  //下载合并后的文件
  File miniofile = downloadFileFromMinIO(bucket_Video, mergeFilePath);
  if(miniofile== null){
   log.debug("下载合并后文件失败,mergeFilePath:{}",mergeFilePath);
   return RestResponse.validfail(false, "下载合并文件失败。");
  }

  try (InputStream newFileInputStream = new FileInputStream(miniofile)) {
   //minio上文件的md5值
   String md5Hex = DigestUtils.md5Hex(newFileInputStream);
   //比较md5值，不一致则说明文件不完整
   if(!fileMd5.equals(md5Hex)){
    return RestResponse.validfail(false, "文件合并校验失败，最终上传失败。");
   }
   //文件大小
   uploadFileParamsDto.setFileSize(miniofile.length());
  }catch (Exception e){
   log.debug("校验文件失败,fileMd5:{},异常:{}",fileMd5,e.getMessage(),e);
   return RestResponse.validfail(false, "文件合并校验失败，最终上传失败。");
  }finally {
   if(miniofile!=null){
    miniofile.delete();
   }
  }

  //文件入库
  MediaFiles mediaFiles = mediaFileService.addMediaFilesToDb(companyId, fileMd5, uploadFileParamsDto, bucket_Video, mergeFilePath);
  if(mediaFiles==null){
   return RestResponse.validfail(false, "保存文件信息到数据库失败，最终上传失败。");
  }
  //=====清除分块文件=====
  clearChunkFiles(chunkFileFolderPath,chunkTotal);
  return RestResponse.success(true);

 }



 /**
  * 从minio下载文件
  * @param bucket 桶
  * @param objectName 对象名称
  * @return 下载后的文件
  */
 public File downloadFileFromMinIO(String bucket,String objectName){
  //临时文件
  File minioFile = null;
  FileOutputStream outputStream = null;
  try{
   InputStream stream = minioClient.getObject(GetObjectArgs.builder()
           .bucket(bucket)
           .object(objectName)
           .build());
   //创建临时文件
   minioFile=File.createTempFile("minio", ".merge");
   outputStream = new FileOutputStream(minioFile);
   IOUtils.copy(stream,outputStream);
   return minioFile;
  } catch (Exception e) {
   e.printStackTrace();
  }finally {
   if(outputStream!=null){
    try {
     outputStream.close();
    } catch (IOException e) {
     e.printStackTrace();
    }
   }
  }
  return null;
 }

 @Override
 public MediaFiles getFileById(String mediaId) {
  MediaFiles mediaFiles = mediaFilesMapper.selectById(mediaId);
  return mediaFiles;
 }

 /**
  * 得到合并后的文件的地址
  * @param fileMd5 文件id即md5值
  * @param fileExt 文件扩展名
  * @return
  */
 private String getFilePathByMd5(String fileMd5,String fileExt){
  return   fileMd5.substring(0,1) + "/" + fileMd5.substring(1,2) + "/" + fileMd5 + "/" +fileMd5 +fileExt;
 }


// private void clearChunkFiles(String chunkFileFolderPath,int chunkTotal){
//
//  try {
//   List<DeleteObject> deleteObjects = Stream.iterate(0, i -> ++i)
//           .limit(chunkTotal)
//           .map(i -> new DeleteObject(chunkFileFolderPath.concat(Integer.toString(i))))
//           .collect(Collectors.toList());
//
//   RemoveObjectsArgs removeObjectsArgs = RemoveObjectsArgs.builder().bucket("video").objects(deleteObjects).build();
//   Iterable<Result<DeleteError>> results = minioClient.removeObjects(removeObjectsArgs);
//   results.forEach(r->{
//    DeleteError deleteError = null;
//    try {
//     deleteError = r.get();
//    } catch (Exception e) {
//     e.printStackTrace();
//     log.error("清楚分块文件失败,objectname:{}",deleteError.objectName(),e);
//    }
//   });
//  } catch (Exception e) {
//   e.printStackTrace();
//   log.error("清楚分块文件失败,chunkFileFolderPath:{}",chunkFileFolderPath,e);
//  }
//
//
// }
//




 //得到分块文件的目录

 /**
  * 清除分块文件
  * @param chunkFileFolderPath 分块文件路径
  * @param chunkTotal 分块文件总数
  */
 private void clearChunkFiles(String chunkFileFolderPath,int chunkTotal){
  try {
   log.debug("开始清除分块文件，路径:{}，总数:{}", chunkFileFolderPath, chunkTotal);

   List<DeleteObject> deleteObjects = Stream.iterate(0, i -> ++i)
           .limit(chunkTotal)
           .map(i -> new DeleteObject(chunkFileFolderPath.concat(Integer.toString(i))))
           .collect(Collectors.toList());

   // 修复1: 使用配置的桶名而不是硬编码的"video"
   RemoveObjectsArgs removeObjectsArgs = RemoveObjectsArgs.builder()
           .bucket(bucket_Video)
           .objects(deleteObjects)
           .build();

   Iterable<Result<DeleteError>> results = minioClient.removeObjects(removeObjectsArgs);

   // 修复2: 改进异常处理逻辑
   results.forEach(r->{
    try {
     DeleteError deleteError = r.get();
     // 修复3: 添加null检查
     if (deleteError != null) {
      log.warn("删除分块文件失败，对象名:{}，错误码:{}，错误信息:{}",
              deleteError.objectName(), deleteError.code(), deleteError.message());
     }
    } catch (Exception e) {
     // 修复4: 当get()方法抛出异常时，提供更好的错误信息
     log.error("处理删除结果时发生异常，分块路径:{}，异常信息:{}", chunkFileFolderPath, e.getMessage(), e);
    }
   });

   log.debug("分块文件清除完成，路径:{}", chunkFileFolderPath);

  } catch (Exception e) {
   // 修复5: 记录原始异常但不中断主流程
   log.error("清除分块文件过程中发生异常，路径:{}，异常信息:{}", chunkFileFolderPath, e.getMessage(), e);
  }
 }

 // 添加这个辅助方法到类中
 private String getDeleteErrorInfo(DeleteError deleteError) {
  if (deleteError == null) {
   return "未知错误";
  }

  StringBuilder errorInfo = new StringBuilder();
  if (deleteError.objectName() != null) {
   errorInfo.append("对象名: ").append(deleteError.objectName());
  }
  if (deleteError.code() != null) {
   if (errorInfo.length() > 0) errorInfo.append(", ");
   errorInfo.append("错误码: ").append(deleteError.code());
  }
  if (deleteError.message() != null) {
   if (errorInfo.length() > 0) errorInfo.append(", ");
   errorInfo.append("错误信息: ").append(deleteError.message());
  }

  return errorInfo.length() > 0 ? errorInfo.toString() : "无错误详情";
 }


 private String getChunkFileFolderPath(String fileMd5) {
  return fileMd5.substring(0, 1) + "/" + fileMd5.substring(1, 2) + "/" + fileMd5 + "/" + "chunk" + "/";
 }


 /**
 * @description 上传文件
 * @param companyId 机构id
 * @param uploadFileParamsDto 文件信息
 * @param localFilePath 文件本地路径
 * @return com.xuecheng.media.model.dto.UploadFileResultDto
 * @author Mr.M
 * @date 2022/9/10 9:05
 */
 @Override
 public UploadFileResultDto uploadFile(Long companyId, UploadFileParamsDto uploadFileParamsDto, String localFilePath,String objectName) {

  File file = new File(localFilePath);
  if (!file.exists()) {
   XueChengPlusException.cast("文件不存在");
  }
  //文件名称
  String filename = uploadFileParamsDto.getFilename();
  //文件扩展名
  String extension = filename.substring(filename.lastIndexOf("."));
  //文件mimeType
  String mimeType = getMimeType(extension);
  //文件的md5值
  String fileMd5 = getFileMd5(file);
  //文件的默认目录
  String defaultFolderPath = getDefaultFolderPath();
  if(StringUtils.isEmpty(objectName)){
   //存储到minio中的对象名(带目录)
   objectName = defaultFolderPath + fileMd5 + extension;
  }
  //将文件上传到minio
  boolean b = addMediaFilesToMinIO(localFilePath, mimeType, bucket_Files, objectName);
  //文件大小
  uploadFileParamsDto.setFileSize(file.length());
  //将文件信息存储到数据库
  MediaFiles mediaFiles = mediaFileService.addMediaFilesToDb(companyId, fileMd5, uploadFileParamsDto, bucket_Files, objectName);
  //准备返回数据
  UploadFileResultDto uploadFileResultDto = new UploadFileResultDto();
  BeanUtils.copyProperties(mediaFiles, uploadFileResultDto);
  return uploadFileResultDto;
 }



}
