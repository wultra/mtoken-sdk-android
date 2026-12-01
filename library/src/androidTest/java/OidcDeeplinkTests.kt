/*
 * Copyright 2026 Wultra s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.wultra.android.mtokensdk.test

import android.net.Uri
import com.wultra.android.mtokensdk.oidc.models.OIDCAuthorizationRequest
import com.wultra.android.mtokensdk.oidc.utils.OIDCUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OidcDeeplinkTests {

    private val request = OIDCAuthorizationRequest(
        authorizeUri = Uri.parse("https://example.com/authorize"),
        providerId = "test-provider",
        nonce = "test-nonce",
        state = "expected-state",
        codeVerifier = null
    )

    @Test
    fun missingCodeDoesNotExposeRedirect() {
        assertDeeplinkError(
            "test-app://callback?state=expected-state",
            "OIDCUtils: deeplink rejected because the 'code' parameter is missing"
        )
    }

    @Test
    fun missingStateDoesNotExposeRedirect() {
        assertDeeplinkError(
            "test-app://callback?code=test-code",
            "OIDCUtils: deeplink rejected because the 'state' parameter is missing"
        )
    }

    @Test
    fun invalidStateDoesNotExposeRedirect() {
        assertDeeplinkError(
            "test-app://callback?code=test-code&state=unexpected-state",
            "OIDCUtils: deeplink rejected because the 'state' parameter does not match"
        )
    }

    private fun assertDeeplinkError(redirect: String, expectedMessage: String) {
        val error = assertThrows(IllegalArgumentException::class.java) {
            OIDCUtils.processDeeplink(Uri.parse(redirect), request)
        }
        assertEquals(expectedMessage, error.message)
    }
}
