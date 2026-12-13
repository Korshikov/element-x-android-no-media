/*
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial
 */
package io.element.android.libraries.mediaupload.impl

import android.net.Uri
import io.element.android.libraries.matrix.api.core.EventId
import io.element.android.libraries.mediaupload.api.MediaOptimizationConfig
import io.element.android.libraries.mediaupload.api.MediaSender
import io.element.android.libraries.mediaupload.api.MediaUploadInfo

internal class ImageOnlyMediaSender(private val delegate: MediaSender) : MediaSender by delegate {
    private fun <T> blocked(): Result<T> = Result.failure(UnsupportedOperationException("Only photo attachments are enabled"))

    override suspend fun preProcessMedia(uri: Uri, mimeType: String, mediaOptimizationConfig: MediaOptimizationConfig): Result<MediaUploadInfo> {
        if (!mimeType.startsWith("image/")) return blocked()
        val info = delegate.preProcessMedia(uri, mimeType, mediaOptimizationConfig).getOrElse { return Result.failure(it) }
        return if (info is MediaUploadInfo.Image) Result.success(info) else blocked()
    }

    override suspend fun sendPreProcessedMedia(
        mediaUploadInfo: MediaUploadInfo, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
    ): Result<Unit> = if (mediaUploadInfo is MediaUploadInfo.Image) {
        delegate.sendPreProcessedMedia(mediaUploadInfo, caption, formattedCaption, inReplyToEventId)
    } else {
        blocked()
    }

    override suspend fun sendMedia(
        uri: Uri, mimeType: String, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
        mediaOptimizationConfig: MediaOptimizationConfig,
    ): Result<Unit> {
        val info = preProcessMedia(uri, mimeType, mediaOptimizationConfig).getOrElse { return Result.failure(it) }
        return sendPreProcessedMedia(info, caption, formattedCaption, inReplyToEventId)
    }

    override suspend fun sendVoiceMessage(uri: Uri, mimeType: String, waveForm: List<Float>, inReplyToEventId: EventId?): Result<Unit> = blocked()

    override suspend fun sendGallery(
        mediaUploadInfos: List<MediaUploadInfo>, caption: String?, formattedCaption: String?, inReplyToEventId: EventId?,
    ): Result<Unit> = if (mediaUploadInfos.isNotEmpty() && mediaUploadInfos.all { it is MediaUploadInfo.Image }) {
        delegate.sendGallery(mediaUploadInfos, caption, formattedCaption, inReplyToEventId)
    } else {
        blocked()
    }
}
