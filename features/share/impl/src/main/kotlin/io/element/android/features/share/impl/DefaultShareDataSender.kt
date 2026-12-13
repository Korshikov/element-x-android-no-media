/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.share.impl

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import io.element.android.features.share.api.OnSharedData
import io.element.android.features.share.api.ShareIntentData
import io.element.android.libraries.core.bool.orFalse
import io.element.android.libraries.core.extensions.runCatchingExceptions
import io.element.android.libraries.matrix.api.MatrixClient
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.room.JoinedRoom
import io.element.android.services.appnavstate.api.ActiveRoomsHolder

@ContributesBinding(AppScope::class)
class DefaultShareDataSender(
    private val activeRoomsHolder: ActiveRoomsHolder,
    private val onSharedData: OnSharedData,
) : ShareDataSender {
    override suspend fun send(
        client: MatrixClient,
        shareIntentData: ShareIntentData,
        roomIds: List<RoomId>,
    ): Result<Unit> = runCatchingExceptions {
        val result = when (shareIntentData) {
            is ShareIntentData.PlainText -> {
                roomIds
                    .map { roomId ->
                        client.findJoinedRoom(roomId)?.liveTimeline?.sendMessage(
                            body = shareIntentData.content,
                            htmlBody = null,
                            intentionalMentions = emptyList(),
                        )?.isSuccess.orFalse()
                    }
                    .all { it }
            }
            is ShareIntentData.Uris -> false
        }

        // Handle post-processing of shared data
        onSharedData(shareIntentData)

        if (!result) {
            error("Failed to handle incoming share intent")
        }
    }

    private suspend fun MatrixClient.findJoinedRoom(roomId: RoomId): JoinedRoom? {
        return activeRoomsHolder.getActiveRoom(sessionId)
            ?.takeIf { it.roomId == roomId }
            ?: getJoinedRoom(roomId)
    }
}
