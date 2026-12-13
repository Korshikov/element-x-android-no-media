/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.share.impl

import android.content.Context
import android.content.Intent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import io.element.android.features.share.api.ShareIntentData
import io.element.android.features.share.api.ShareIntentHandler
import io.element.android.libraries.core.mimetype.MimeTypes
import io.element.android.libraries.di.annotations.ApplicationContext

@ContributesBinding(AppScope::class)
class DefaultShareIntentHandler(
    @ApplicationContext private val context: Context,
) : ShareIntentHandler {
    override fun handleIncomingShareIntent(
        intent: Intent,
    ): ShareIntentData? {
        if (intent.action != Intent.ACTION_SEND || intent.resolveType(context) != MimeTypes.PlainText) return null
        if (intent.hasExtra(Intent.EXTRA_STREAM) || intent.data != null) return null
        val clip = intent.clipData
        if (clip != null && (0 until clip.itemCount).any { clip.getItemAt(it).uri != null }) return null
        return handlePlainText(intent)
    }

    private fun handlePlainText(intent: Intent): ShareIntentData.PlainText? {
        val content = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        return if (content?.isNotEmpty() == true) {
            ShareIntentData.PlainText(content)
        } else {
            null
        }
    }
}
