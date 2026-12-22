package tj.rsdevteam.inmuslim.data.api

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Test

class UserAgentInterceptorTest {

    @Test
    fun `sends the app's user agent as the only one`() {
        val client = OkHttpClient.Builder()
            .addInterceptor(UserAgentInterceptor("Inmuslim/1.0"))
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .build()
            }
            .build()
        val request = Request.Builder()
            .url("https://example.com/")
            .header("User-Agent", "other")
            .build()

        val response = client.newCall(request).execute()

        assertEquals(listOf("Inmuslim/1.0"), response.request.headers("User-Agent"))
    }
}
