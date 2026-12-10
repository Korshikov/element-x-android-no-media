/*
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial
 */
package io.element.android.libraries.mediaupload.impl

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import io.element.android.libraries.mediaupload.api.MediaOptimizationConfig
import io.element.android.libraries.preferences.api.store.VideoCompressionPreset
import io.element.android.tests.testutils.robolectric.RobolectricTest
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DisabledMediaSenderTest : RobolectricTest() {
    @Test
    fun `media processing and sending are rejected`() = runTest {
        val uri = Uri.parse("content://example/media")
        val config = MediaOptimizationConfig(compressImages = true, videoCompressionPreset = VideoCompressionPreset.STANDARD)
        assertThat(DisabledMediaSender.preProcessMedia(uri, "image/jpeg", config).isFailure).isTrue()
        assertThat(DisabledMediaSender.sendMedia(uri, "image/jpeg", null, null, null, config).isFailure).isTrue()
        assertThat(DisabledMediaSender.sendVoiceMessage(uri, "audio/ogg", emptyList(), null).isFailure).isTrue()
        assertThat(DisabledMediaSender.sendGallery(emptyList(), null, null, null).isFailure).isTrue()
    }
}
