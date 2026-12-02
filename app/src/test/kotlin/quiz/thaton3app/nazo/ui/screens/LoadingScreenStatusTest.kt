package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LoadingScreenStatusTest {

    @Test
    fun longProviderAndModelStatusRemainsOneLogicalLine() {
        val providerModel =
            "OpenRouter • meta-llama/llama-3.3-70b-instruct:free"

        assertEquals(
            "Using OpenRouter • meta-llama/llama-3.3-70b-instruct:free",
            loadingProviderStatusLabel(providerModel),
        )
        assertFalse(loadingProviderStatusLabel("OpenRouter •\nlong-model").contains('\n'))
        assertEquals(1, LOADING_PROVIDER_STATUS_MAX_LINES)
    }
}
