/*
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial
 */
package io.element.android.libraries.mediaupload.impl

import android.net.Uri
import io.element.android.libraries.matrix.api.core.EventId
import io.element.android.libraries.mediaupload.api.MediaOptimizationConfig
import io.element.android.libraries.mediaupload.api.MediaSender
import io.element.android.libraries.mediaupload.api.MediaUploadInfo

internal object DisabledMediaSender : MediaSender {
    private fun <T> disabled(): Result<T> = Result.failure(UnsupportedOperationException("Media attachments are disabled"))

    override suspend fun preProcessMedia(uri: Uri, mimeType: String, mediaOptimizationConfig: MediaOptimizationConfig): Result<MediaUploadInfo> = disabled()

    override suspend fun sendPreProcessedMedia(
        mediaUploadInfo: MediaUploadInfo, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
    ): Result<Unit> = disabled()

    override suspend fun sendMedia(
        uri: Uri, mimeType: String, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
        mediaOptimizationConfig: MediaOptimizationConfig,
    ): Result<Unit> = disabled()

    override suspend fun sendVoiceMessage(uri: Uri, mimeType: String, waveForm: List<Float>, inReplyToEventId: EventId?): Result<Unit> = disabled()

    override suspend fun sendGallery(
        mediaUploadInfos: List<MediaUploadInfo>, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
    ): Result<Unit> = disabled()

    override fun cleanUp() = Unit
}
