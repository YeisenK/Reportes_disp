package com.pryfinadisp.reportes.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REPORTS_LIST = "reports"
    const val CREATE_REPORT = "reports/new"
    const val REPORT_DETAIL = "reports/{reportId}"
    const val REPORT_DETAIL_ARG = "reportId"

    fun reportDetail(id: Int): String = "reports/$id"
}
