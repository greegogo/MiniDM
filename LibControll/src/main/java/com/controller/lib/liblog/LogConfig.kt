package com.controller.lib.liblog

import android.content.Context
import com.elvishew.xlog.BuildConfig
import com.elvishew.xlog.LogConfiguration
import com.elvishew.xlog.LogLevel
import com.elvishew.xlog.XLog
import com.elvishew.xlog.interceptor.BlacklistTagsFilterInterceptor
import com.elvishew.xlog.printer.AndroidPrinter
import com.elvishew.xlog.printer.ConsolePrinter
import com.elvishew.xlog.printer.Printer
import com.elvishew.xlog.printer.file.FilePrinter
import com.elvishew.xlog.printer.file.backup.FileSizeBackupStrategy
import com.elvishew.xlog.printer.file.backup.FileSizeBackupStrategy2
import com.elvishew.xlog.printer.file.backup.NeverBackupStrategy
import com.elvishew.xlog.printer.file.clean.FileLastModifiedCleanStrategy
import com.elvishew.xlog.printer.file.naming.DateFileNameGenerator

class LogConfig private constructor() {
    companion object {
        private var instance: LogConfig? = null
        private lateinit var iLogEnable: ILogEnable

        @JvmStatic
        fun getInstance(): LogConfig {
            if (instance == null) {
                instance = LogConfig()
            }
            return instance!!
        }
    }

    fun init(context: Context, logEnable: ILogEnable) {
        iLogEnable = logEnable

        val config = LogConfiguration.Builder()
            // 指定日志级别，低于该级别的日志将不会被打印，默认为 LogLevel.ALL
//            .logLevel(if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE)
            .logLevel(LogLevel.ALL)
            // 指定 TAG，默认为 "X-LOG"
            //.tag("MY_TAG")
            // 允许打印线程信息，默认禁止
//            .enableThreadInfo()
            // 允许打印深度为 2 的调用栈信息，默认禁止
            .enableStackTrace(9)
            // 允许打印日志边框，默认禁止
            .enableBorder()
            // 指定 JSON 格式化器，默认为 DefaultJsonFormatter
            //.jsonFormatter(MyJsonFormatter())
            // 指定 XML 格式化器，默认为 DefaultXmlFormatter
            //.xmlFormatter(MyXmlFormatter())
            // 指定可抛出异常格式化器，默认为 DefaultThrowableFormatter
            //.throwableFormatter(MyThrowableFormatter())
            // 指定线程信息格式化器，默认为 DefaultThreadFormatter
            //.threadFormatter(MyThreadFormatter())
            // 指定调用栈信息格式化器，默认为 DefaultStackTraceFormatter
            .stackTraceFormatter(MyStackTraceFormatter())
            // 指定边框格式化器，默认为 DefaultBorderFormatter
            //.borderFormatter(MyBoardFormatter())
            // 为指定类型添加对象格式化器，默认使用 Object.toString()
            //.addObjectFormatter(AnyClass::class.java, AnyClassObjectFormatter())
            // 添加黑名单 TAG 过滤器
            .addInterceptor(
                BlacklistTagsFilterInterceptor(
                    "blacklist1",
                    "blacklist2",
                    "blacklist3"
                )
            )
            // 添加一个日志拦截器
            //.addInterceptor(MyInterceptor())
            .build()

        // 通过 android.util.Log 打印日志的打印器
        val androidPrinter = AndroidPrinter(true)
        // 通过 System.out 打印日志到控制台的打印器
        val consolePrinter = ConsolePrinter()
        // 打印日志到文件的打印器
        val filePrinter = FilePrinter.Builder(context.getExternalFilesDir(null)?.path.orEmpty())
            // 指定日志文件名生成器，默认为 ChangelessFileNameGenerator("log")
            .fileNameGenerator(DateFileNameGenerator())
            // 指定日志文件备份策略，默认为 FileSizeBackupStrategy(1024 * 1024)
            .backupStrategy(FileSizeBackupStrategy2(10 * 1024 * 1024, 10))
            // 指定日志文件清除策略，默认为 NeverCleanStrategy()
            .cleanStrategy(
                FileLastModifiedCleanStrategy(2L * 24L * 60L * 60L * 1000L)
            )
            // 指定日志平铺器，默认为 DefaultFlattener
            .flattener(CustomFlattener())
            // 指定日志写入器，默认为 SimpleWriter
            //.writer(MyWriter())
            .build()

        // 初始化 XLog
        XLog.init(
            // 指定日志配置，如果不指定，会默认使用 new LogConfiguration.Builder().build()
            config,
            // 添加任意多的打印器。如果没有添加任何打印器，会默认使用 AndroidPrinter(Android)/ConsolePrinter(java)
            androidPrinter,
            //consolePrinter,
            filePrinter
        )

        Timber.plant(object : Timber.HHTTree() {
            override fun isLogEnable(): Boolean {
                return iLogEnable.isLogEnable() || BuildConfig.DEBUG
            }
        })
    }
}