package com.controller.lib.liblog

import com.elvishew.xlog.formatter.stacktrace.StackTraceFormatter

class MyStackTraceFormatter : StackTraceFormatter {
    override fun format(trace: Array<StackTraceElement>): String {
        val sb = StringBuilder()
        // 过滤掉非具体代码调用的信息，若 size 大于 5 直接从第六个开始
        val startIndex = if (trace.size > 5) 5 else 0
        for (i in startIndex until trace.size) {
            val element = trace[i]
            if ((element.className.startsWith("com.hht") || element.className.startsWith("com.hite"))
                && !element.className.startsWith("com.hht.lib_log")) {
                sb.append(element.toString()).append("\n")
                if (element.className.startsWith("com.hht.lib")) {
                    continue
                } else {
                    break
                }
            }
        }
        return sb.toString()
    }
}