/*
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial
 */
package io.element.android.libraries.mediaupload.impl

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import io.element.android.libraries.matrix.api.media.FileInfo
import io.element.android.libraries.matrix.api.media.ImageInfo
import io.element.android.libraries.mediaupload.api.MediaOptimizationConfig
import io.element.android.libraries.mediaupload.api.MediaUploadInfo
import io.element.android.libraries.mediaupload.test.FakeMediaSender
import io.element.android.libraries.preferences.api.store.VideoCompressionPreset
import io.element.android.tests.testutils.robolectric.RobolectricTest
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.File

class ImageOnlyMediaSenderTest : RobolectricTest() {
    private val config = MediaOptimizationConfig(true, VideoCompressionPreset.STANDARD)
    private val image = MediaUploadInfo.Image(File("photo.jpg"), ImageInfo(null, null, "image/jpeg", 1, null, null, null), null)
    private val file = MediaUploadInfo.AnyFile(File("video.mp4"), FileInfo("video/mp4", 1, null, null))
    private val uri = Uri.parse("content://test/photo")

    @Test
    fun `photos are processed and sent through the real sender`() = runTest {
        var sent = 0
        val sender = ImageOnlyMediaSender(FakeMediaSender(
            preProcessMediaResult = { Result.success(image) },
            sendPreProcessedMediaResult = { sent++; Result.success(Unit) },
        ))
        assertThat(sender.sendMedia(uri, "image/jpeg", null, null, null, config).isSuccess).isTrue()
        assertThat(sent).isEqualTo(1)
    }

    @Test
    fun `video audio and files cannot reach preprocessing`() = runTest {
        val sender = ImageOnlyMediaSender(FakeMediaSender())
        for (mime in listOf("video/mp4", "audio/ogg", "application/octet-stream")) {
            assertThat(sender.preProcessMedia(uri, mime, config).isFailure).isTrue()
        }
        assertThat(sender.sendVoiceMessage(uri, "audio/ogg", emptyList(), null).isFailure).isTrue()
    }

    @Test
    fun `an image MIME type cannot bypass the processed media type check`() = runTest {
        val sender = ImageOnlyMediaSender(FakeMediaSender(preProcessMediaResult = { Result.success(file) }))
        assertThat(sender.sendMedia(uri, "image/jpeg", null, null, null, config).isFailure).isTrue()
        assertThat(sender.sendPreProcessedMedia(file, null, null, null).isFailure).isTrue()
    }

    @Test
    fun `only galleries containing photos can be sent`() = runTest {
        var sent = 0
        val sender = ImageOnlyMediaSender(FakeMediaSender(sendGalleryResult = { sent++; Result.success(Unit) }))
        assertThat(sender.sendGallery(listOf(image), null, null, null).isSuccess).isTrue()
        assertThat(sender.sendGallery(listOf(image, file), null, null, null).isFailure).isTrue()
        assertThat(sender.sendGallery(emptyList(), null, null, null).isFailure).isTrue()
        assertThat(sent).isEqualTo(1)
    }

    @Test
    fun `preprocessing failures are preserved`() = runTest {
        val error = IllegalStateException("processing failed")
        val sender = ImageOnlyMediaSender(FakeMediaSender(preProcessMediaResult = { Result.failure(error) }))
        assertThat(sender.sendMedia(uri, "image/jpeg", null, null, null, config).exceptionOrNull()).isSameInstanceAs(error)
    }
}
