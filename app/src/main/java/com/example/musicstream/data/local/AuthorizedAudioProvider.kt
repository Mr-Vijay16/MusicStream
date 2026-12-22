package com.example.musicstream.data.local

import com.example.musicstream.data.model.Song

/**
 * Implement this interface for a provider whose terms/API explicitly allow
 * offline downloads. The implementation must perform the provider's required
 * authentication and return a short-lived direct HTTPS audio download URL.
 *
 * Do not implement this by extracting stream URLs from YouTube Music.
 */
interface AuthorizedAudioProvider {
    val providerName: String

    suspend fun resolveAuthorizedDownloadUrl(song: Song): String?
}
