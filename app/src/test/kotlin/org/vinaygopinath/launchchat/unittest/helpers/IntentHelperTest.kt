package org.vinaygopinath.launchchat.unittest.helpers

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.vinaygopinath.launchchat.helpers.IntentHelper
import org.vinaygopinath.launchchat.models.ChatApp
import org.vinaygopinath.launchchat.utils.DateUtils
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class IntentHelperTest {

    private val intentHelper = IntentHelper()
    private val dateUtils: DateUtils = mock<DateUtils>().apply {
        whenever(getCurrentInstant()).thenReturn(Instant.now())
    }

    @Test
    fun `encodes the message in the launch URI`() {
        val whatsapp = ChatApp.getPredefinedChatApps(dateUtils)
            .first { it.name == ChatApp.PREDEFINED_CHAT_APP_WHATSAPP_NAME }

        val intents = intentHelper.getChatAppIntentsForPhoneNumber(whatsapp, "+491234567", "Fish & Chips #1")

        assertThat(intents.appIntent?.dataString).endsWith("&text=Fish%20%26%20Chips%20%231")
        assertThat(intents.urlIntent?.dataString).endsWith("?text=Fish%20%26%20Chips%20%231")
    }

    @Test
    fun `builds the Viber chat URIs with the expected plus prefix`() {
        val viber = ChatApp.getPredefinedChatApps(dateUtils)
            .first { it.name == ChatApp.PREDEFINED_CHAT_APP_VIBER_NAME }

        val intents = intentHelper.getChatAppIntentsForPhoneNumber(viber, "+491234567", "Hi")

        assertThat(intents.appIntent?.dataString).isEqualTo("viber://chat?number=%2B491234567&draft=Hi")
        assertThat(intents.appIntent?.`package`).isEqualTo("com.viber.voip")
        assertThat(intents.urlIntent?.dataString).isEqualTo("https://viber.me/491234567?draft=Hi")
    }
}
