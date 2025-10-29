package com.controller.lib.entity;

/**
 *    @author : GeRui
 *    date   : 2025/9/4 19:42
 *    desc   : 
 *    version: 1.0
 */
// 下载结果基类
public abstract class DownloadResult {
  private final String url;

  public DownloadResult(String url) {
    this.url = url;
  }

  public String getUrl() {
    return url;
  }

  // 成功结果类
  public static class Success extends DownloadResult {
    private final String fileType;
    private final String customDirectiveContent;

    public Success(String url, String fileType,String customDirectiveContent) {
      super(url);
      this.fileType = fileType;
      this.customDirectiveContent = customDirectiveContent;
    }

    public String getFileType() {
      return fileType;
    }
    public String getCustomDirectiveContent() {
      return customDirectiveContent;
    }
  }

  // 失败结果类
  public static class Failure extends DownloadResult {
    private final String message;

    private final String fileType;
    private final String customDirectiveContent;

    public Failure(String url, String message, String fileType,String customDirectiveContent) {
      super(url);
      this.message = message;
      this.fileType = fileType;
      this.customDirectiveContent = customDirectiveContent;
    }

    public String getMessage() {
      return message;
    }
    public String getFileType() {
      return fileType;
    }
    public String getCustomDirectiveContent() {
      return customDirectiveContent;
    }
  }
}


