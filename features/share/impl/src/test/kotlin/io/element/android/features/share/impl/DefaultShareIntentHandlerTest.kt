/*
 * Copyright (c) 2026 Element Creations Ltd.
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 */
package io.element.android.features.share.impl

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import com.google.common.truth.Truth.assertThat
import io.element.android.features.share.api.ShareIntentData
import io.element.android.tests.testutils.robolectric.RobolectricTest
import org.junit.Test
import org.robolectric.RuntimeEnvironment

class DefaultShareIntentHandlerTest : RobolectricTest() {
    private val handler = DefaultShareIntentHandler(RuntimeEnvironment.getApplication())

    @Test
    fun `plain text sharing remains available`() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "shared text")
        }
        assertThat(handler.handleIncomingShareIntent(intent)).isEqualTo(ShareIntentData.PlainText("shared text"))
    }

    @Test
    fun `media and files are rejected before opening a share flow`() {
        for (mime in listOf("image/jpeg", "video/mp4", "audio/ogg", "application/pdf")) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, Uri.parse("content://sender/file"))
            }
            assertThat(handler.handleIncomingShareIntent(intent)).isNull()
        }
    }

    @Test
    fun `multiple attachments are rejected`() {
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/jpeg"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(Uri.parse("content://sender/photo")))
        }
        assertThat(handler.handleIncomingShareIntent(intent)).isNull()
    }

    @Test
    fun `a false text MIME type cannot carry an attachment`() {
        val base = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "caption")
        }
        val uri = Uri.parse("content://sender/file")
        assertThat(handler.handleIncomingShareIntent(Intent(base).putExtra(Intent.EXTRA_STREAM, uri))).isNull()
        assertThat(handler.handleIncomingShareIntent(Intent(base).apply { clipData = ClipData.newRawUri("file", uri) })).isNull()
        assertThat(handler.handleIncomingShareIntent(Intent(base).setDataAndType(uri, "text/plain"))).isNull()
    }
}
