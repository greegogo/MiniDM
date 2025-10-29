package com.controller.lib.download;

import android.content.Context;
import android.os.Environment;
import android.text.TextUtils;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.controller.lib.constants.Constants;
import com.controller.lib.constants.DownloaderPath;
import com.controller.lib.entity.DownloadResult;
import com.controller.lib.entity.MediaValueEntity;
import com.controller.lib.liblog.Timber;
import com.controller.lib.utils.FileUtils;
import com.liulishuo.okdownload.DownloadTask;
import com.liulishuo.okdownload.OkDownload;
import com.liulishuo.okdownload.core.cause.EndCause;
import com.liulishuo.okdownload.core.cause.ResumeFailedCause;
import com.liulishuo.okdownload.core.listener.DownloadListener1;
import com.liulishuo.okdownload.core.listener.assist.Listener1Assist;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author : GeRui
 * date   : 2025/6/26 10:56
 * desc   :
 * version: 1.0
 */

public class OKDownloadHelper {
  private static volatile OKDownloadHelper instance;

  private final Map<String, DownloadTask> taskMap = new HashMap<>();

  private final List<DownloadResult> results = new ArrayList<>();
  private final AtomicInteger completedCount = new AtomicInteger(0);
  private int totalCount;
  private OKDownloadHelper() {
  }

  public static OKDownloadHelper getInstance() {
    if (instance == null) {
      synchronized (OKDownloadHelper.class) {
        if (instance == null) {
          instance = new OKDownloadHelper();
        }
      }
    }
    return instance;
  }

  public void initDownloader(Context context) {
    OkDownload.Builder builder = new OkDownload.Builder(context);
    OkDownload.setSingletonInstance(builder.build());
    //OkDownload.with().downloadDispatcher().setMaxParallelRunningCount(3); // 设置最大并行下载数
  }

  /**
   * 创建下载任务
   */
  private DownloadTask createTask(String url, String parentPath, String filename) {
    if (FileUtils.Companion.isFileExists(parentPath)) {
      FileUtils.Companion.createOrExistsDir(parentPath);
    }
    if (TextUtils.isEmpty(url) || TextUtils.isEmpty(parentPath)) {
      Timber.e("URL和存储路径不能为空");
      return null;
    }

    if (TextUtils.isEmpty(filename)) {
      filename = getFilenameFromUrl(url);
    }
    return new DownloadTask.Builder(url, parentPath, filename)
        .setMinIntervalMillisCallbackProcess(800)
        .setConnectionCount(1)
        .setPassIfAlreadyCompleted(false)
        .build();
  }
  /**
   * 下载多个文件
   * */
  public void downloadFiles(ArrayList<MediaValueEntity> mediaList, DownloadListCallback callback) {
    results.clear();
    completedCount.set(0);
    totalCount = mediaList.size();
    if (mediaList.isEmpty()) {
      callback.onDownloadCompleted(new ArrayList<>());
      return;
    }
    for(MediaValueEntity mediaValue:mediaList){
      try {
        String parentPath= DownloaderPath.DOWNLODER_MOVIES_FILE_PATH;
        if(TextUtils.equals(mediaValue.getFileType(),Constants.SET_DOWNLOAD_FILE)){
          parentPath= DownloaderPath.DOWNLODER_FILE_PATH;
        }
        boolean orExistsDir = FileUtils.Companion.createOrExistsDir(parentPath);
        String filePath = parentPath + mediaValue.getFileName();
        Timber.d("Directory exists or created: %s, Path: %s", orExistsDir, filePath);
        if(FileUtils.Companion.isFileExists(filePath)){
          String fileMD5 = FileUtils.Companion.getFileMD5(new File(filePath));
          Timber.d("File MD5: %s, Expected MD5: %s", fileMD5, mediaValue.getMD5());
          if(TextUtils.equals(fileMD5,mediaValue.getMD5())){
            Timber.d("File already exists and MD5 matches: %s", filePath);
            results.add(new DownloadResult.Success(filePath, mediaValue.getFileType(),mediaValue.getCustomDirectiveContent()));
            if(results.size()==mediaList.size()){
              if (callback != null) {
                callback.onDownloadCompleted(new ArrayList<>(results));
              }
              break;
            }
            completedCount.incrementAndGet();
            continue;
          }else{
            FileUtils.Companion.delete(filePath);
          }
        }
        DownloadTask task = createTask(mediaValue.getFileUrl(), parentPath, mediaValue.getFileName());
        if (task == null) {
          results.add(new DownloadResult.Failure(mediaValue.getFileUrl(), "无法创建下载任务", mediaValue.getFileType(),mediaValue.getCustomDirectiveContent()));
          continue;
        }
        taskMap.put(mediaValue.getFileUrl(), task);
        task.enqueue(new DownloadListener1() {
          @Override public void taskStart(@NonNull DownloadTask task,
              @NonNull Listener1Assist.Listener1Model model) {
            Timber.d("Download task started: %s", task.getUrl());
          }

          @Override public void retry(@NonNull DownloadTask task, @NonNull ResumeFailedCause cause) {

          }

          @Override
          public void connected(@NonNull DownloadTask task, int blockCount, long currentOffset,
              long totalLength) {

          }

          @Override
          public void progress(@NonNull DownloadTask task, long currentOffset, long totalLength) {
            Timber.d("Download progress: %s, currentOffset: %d, totalLength: %d, %d, %d",
                task.getUrl(), currentOffset, totalLength,task.getInfo().getTotalLength(),task.getInfo().getTotalOffset());
          }
          @Override public void taskEnd(@NonNull DownloadTask task, @NonNull EndCause cause,
              @Nullable Exception realCause, @NonNull Listener1Assist.Listener1Model model) {
            Timber.d("Download task ended: %s, cause: %s, realCause: %s", task.getUrl(), cause, realCause);
            synchronized (OKDownloadHelper.this) {
              if (cause == EndCause.COMPLETED) {
                String fileMD5 = FileUtils.Companion.getFileMD5(task.getFile());
                Timber.d("File MD5: %s,%s", fileMD5,mediaValue.getMD5());
                if(TextUtils.equals(fileMD5,mediaValue.getMD5())){
                  results.add(new DownloadResult.Success(task.getFile().getAbsolutePath(), mediaValue.getFileType(),mediaValue.getCustomDirectiveContent()));
                }else{
                  results.add(new DownloadResult.Failure(mediaValue.getFileUrl(), "文件MD5校验失败", mediaValue.getFileType(),mediaValue.getCustomDirectiveContent()));
                }
              } else {
                String errorMsg = realCause != null ? realCause.getMessage() : "未知错误";
                results.add(new DownloadResult.Failure(mediaValue.getFileUrl(), errorMsg, mediaValue.getFileType(),mediaValue.getCustomDirectiveContent()));
              }
              Timber.d("Completed %d out of %d tasks", completedCount.get(), totalCount);
              int current=completedCount.incrementAndGet();
              Timber.d("Current completed count: %d", current);
              if (current == totalCount) {
                if (callback != null) {
                  callback.onDownloadCompleted(new ArrayList<>(results));
                }
              }
            }
            task.cancel();
            taskMap.remove(task.getUrl());
          }
        });

      }catch (Exception e){
        e.printStackTrace();
      }
    }
  }
  /**
   * 开始下载
   *
   * @param isCoveredParentPath 是否清除文件夹
   *
   */
  public void startDownload(String url, String parentPath, String filename,String md5, DownloadListener listener,boolean isCoveredParentPath) {
   String filePath = parentPath + filename;
    boolean orExistsDir = FileUtils.Companion.createOrExistsDir(parentPath);
    Timber.d("Directory exists or created: %s, Path: %s", orExistsDir, parentPath);
    if(FileUtils.Companion.isFileExists(filePath)){
      File file = new File(filePath);
      String fileMD5 = FileUtils.Companion.getFileMD5(file);
      Timber.d("File MD5: %s, Expected MD5: %s", fileMD5, md5);
      if(TextUtils.equals(fileMD5,md5)){
        Timber.d("File already exists and MD5 matches: %s", filePath);
        listener.onDownloadFinish(file, null);
        return;
      }else{
        FileUtils.Companion.delete(filePath);
      }
    }
    //删除目录下的所有文件
    if(isCoveredParentPath){
      FileUtils.Companion.deleteFilesInDir(parentPath);
    }
    DownloadTask task = createTask(url, parentPath, filename);
    if (task == null) return;
    String key = task.getUrl();
    taskMap.put(key, task);
    task.enqueue(new DownloadListener1() {
      @Override public void taskStart(@NonNull DownloadTask task,
          @NonNull Listener1Assist.Listener1Model model) {
        Timber.d("Download task started: %s", task.getUrl());
      }

      @Override public void retry(@NonNull DownloadTask task, @NonNull ResumeFailedCause cause) {

      }

      @Override
      public void connected(@NonNull DownloadTask task, int blockCount, long currentOffset,
          long totalLength) {

      }

      @Override
      public void progress(@NonNull DownloadTask task, long currentOffset, long totalLength) {
        Timber.d("Download progress: %s, currentOffset: %d, totalLength: %d, %d, %d",
            task.getUrl(), currentOffset, totalLength,task.getInfo().getTotalLength(),task.getInfo().getTotalOffset());
        if (currentOffset == totalLength) {
          String fileMD5 = FileUtils.Companion.getFileMD5(task.getFile());
          Timber.d("File MD5: %s,%s", fileMD5,md5);

          if(TextUtils.equals(fileMD5,md5)){
            listener.onDownloadFinish(task.getFile(), task);
          }
        }
      }

      @Override public void taskEnd(@NonNull DownloadTask task, @NonNull EndCause cause,
          @Nullable Exception realCause, @NonNull Listener1Assist.Listener1Model model) {
        Timber.d("Download task ended: %s, cause: %s, realCause: %s", task.getUrl(), cause,
            realCause);
        task.cancel();
      }
    });
  }

  /**
   * 暂停下载
   */
  public void pauseAllDownload(String url) {
    DownloadTask task = taskMap.get(url);
    if (task != null) {
      OkDownload.with().downloadDispatcher().cancel(task);
    }
  }
  /**
   * 暂停下载
   */
  public void pauseAllDownloads() {
    taskMap.forEach((key, value) -> {
      OkDownload.with().downloadDispatcher().cancel(value);
    });
  }
  /**
   * 获取默认下载目录
   */
  public String getDefaultDownloadPath() {
    return Environment.getExternalStoragePublicDirectory(
        Environment.DIRECTORY_DOWNLOADS).getAbsolutePath();
  }

  private String getFilenameFromUrl(String url) {
    try {
      return url.substring(url.lastIndexOf('/') + 1);
    } catch (Exception e) {
      return "download_" + System.currentTimeMillis();
    }
  }


  public interface DownloadListener {
    void onDownloadFinish(File file, DownloadTask task);

    void onErrorEvent(DownloadTask task, Exception exception);
  }
  /**
   * 下载多个文件的回调接口
   * */
  public interface DownloadListCallback {
    void onDownloadCompleted(List<DownloadResult> results);
  }
}
