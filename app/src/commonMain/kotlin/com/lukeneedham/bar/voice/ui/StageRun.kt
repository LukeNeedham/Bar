package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.RunReport

/** One later stage of a command on the voice test page: [heard] is what the listening for it heard (null when nothing), [report] what came of it. */
data class StageRun(val heard: String?, val report: RunReport)
