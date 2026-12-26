package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.sample_confirmation_label
import com.lukeneedham.bar.generated.resources.sample_confirmation_text
import com.lukeneedham.bar.generated.resources.sample_long_label
import com.lukeneedham.bar.generated.resources.sample_long_text
import com.lukeneedham.bar.generated.resources.sample_names_label
import com.lukeneedham.bar.generated.resources.sample_names_text
import com.lukeneedham.bar.generated.resources.sample_numbers_label
import com.lukeneedham.bar.generated.resources.sample_numbers_text
import com.lukeneedham.bar.generated.resources.sample_question_label
import com.lukeneedham.bar.generated.resources.sample_question_text
import com.lukeneedham.bar.generated.resources.sample_time_label
import com.lukeneedham.bar.generated.resources.sample_time_text
import org.jetbrains.compose.resources.StringResource

/** A text to try a voice on, which covers what is hard or telling for a voice in Bike Mode: the button shows [label], a tap puts [text] in the field. */
enum class SamplePreset(val label: StringResource, val text: StringResource) {
    /** A fixed phrase of the app: the shortest answer, where the delay before the first word shows most. */
    Confirmation(Res.string.sample_confirmation_label, Res.string.sample_confirmation_text),

    /** Times and dates read aloud. */
    Time(Res.string.sample_time_label, Res.string.sample_time_text),

    /** Numbers, decimals, units and an hour with minutes. */
    Numbers(Res.string.sample_numbers_label, Res.string.sample_numbers_text),

    /** Song titles and artists, and foreign names. */
    Names(Res.string.sample_names_label, Res.string.sample_names_text),

    /** The question Bike Mode asks when two songs fit. */
    Question(Res.string.sample_question_label, Res.string.sample_question_text),

    /** Several sentences, to hear the joins between the pieces that are fetched one after the other. */
    LongAnswer(Res.string.sample_long_label, Res.string.sample_long_text),
}
