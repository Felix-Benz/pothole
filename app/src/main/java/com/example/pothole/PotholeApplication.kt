package com.example.pothole

import android.app.Application
import com.example.pothole.data.FileReportRepository
import com.example.pothole.data.ReportRepository

class PotholeApplication : Application() {
    val reports: ReportRepository by lazy { FileReportRepository.create(this) }
}
