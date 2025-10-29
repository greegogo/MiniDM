package com.controller.lib.liblog

import com.elvishew.xlog.LogLevel
import com.elvishew.xlog.flattener.Flattener
import com.elvishew.xlog.flattener.Flattener2
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Created by Corey_Jia on 2025-06-30.
 */
class CustomFlattener : Flattener2 {
  // 日期格式化（线程安全优化：若需高并发，可改用 ThreadLocal<SimpleDateFormat>）
  private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())

  override fun flatten(
    timeMillis: Long,   // 日志产生的时间（毫秒）
    logLevel: Int,      // 日志级别（DEBUG/INFO/WARN/ERROR）
    tag: String?,       // 日志 Tag
    message: String     // 日志内容
  ): CharSequence {
    // 1. 时间戳转字符串（处理异常，避免崩溃）
    val timeStr = try {
      dateFormat.format(Date(timeMillis))
    } catch (e: Exception) {
      "TIME_FORMAT_ERROR" // 兜底，避免崩溃
    }

    // 2. 日志级别转缩写（D/I/W/E）
    val levelStr = when (logLevel) {
      LogLevel.DEBUG -> "D"
      LogLevel.INFO -> "I"
      LogLevel.WARN -> "W"
      LogLevel.ERROR -> "E"
      else -> "U" // 未知级别
    }

    // 3. 处理空 Tag
    val safeTag = tag ?: "NULL_TAG"

    // 4. 拼接最终格式（可按需添加线程名、进程号等）
    val threadName = Thread.currentThread().name
    return "$timeStr | $levelStr | $safeTag | Thread: $threadName | $message"
  }
}