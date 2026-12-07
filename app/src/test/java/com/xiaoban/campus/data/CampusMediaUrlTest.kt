package com.xiaoban.campus.data
import org.junit.Assert.assertEquals
import org.junit.Test

class CampusMediaUrlTest {
    private val wifi = "http://192.168.101.239:8082"
    @Test fun oldLocalPhotosUseSelectedBackend() {
        for (origin in listOf("http://127.0.0.1:8080", "http://10.0.2.2:8080", "http://192.168.10.2:8082"))
            assertEquals("$wifi/profile/upload/photo.jpg", campusMediaSource("$origin/profile/upload/photo.jpg", wifi))
        assertEquals("$wifi/profile/avatars/1/photo.jpg", campusMediaSource("/profile/avatars/1/photo.jpg", "$wifi/"))
    }
    @Test fun unrelatedImagesAndPrivateUrisStayUnchanged() {
        for (url in listOf("https://example.com/profile/upload/photo.jpg", "content://media/1", "private:test", "http://127.0.0.1:8080/app/v1/safety/identity/me", "http://user@127.0.0.1:8080/profile/upload/a.jpg"))
            assertEquals(url, campusMediaSource(url, wifi))
    }
}
