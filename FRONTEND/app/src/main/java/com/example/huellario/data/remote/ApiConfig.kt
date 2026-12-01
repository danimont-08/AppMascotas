package com.example.huellario.data.remote

object ApiConfig {

    enum class NetworkMode {
        EMULATOR,     // Emulador estándar de Android Studio (10.0.2.2)
        LOCAL_WIFI,   // Celular físico conectado a la misma red Wi-Fi
        HOTSPOT,      // Hotspot de Windows

    }

    // MODO DE RED:
    var currentMode: NetworkMode = NetworkMode.EMULATOR


    var wifiIp: String = "192.168.66.172"


    var hotspotIp: String = "192.168.137.1"

    private const val PORT = "3000"

    val baseUrl: String
        get() = when (currentMode) {
            NetworkMode.EMULATOR -> "http://10.0.2.2:$PORT/api/"
            NetworkMode.LOCAL_WIFI -> "http://$wifiIp:$PORT/api/"
            NetworkMode.HOTSPOT -> "http://$hotspotIp:$PORT/api/"

        }


    fun resolveImageUrl(photoUrl: String?): String? {
        if (photoUrl.isNullOrBlank()) return null
        val server = baseUrl.removeSuffix("api/").removeSuffix("/")
        // Las fotos subidas viven en /uploads del backend. El backend guarda la URL completa con la
        // dirección que tenía al subirla (localhost, una IP de Wi-Fi vieja...), así que se reescribe
        // siempre con la dirección actual para que la foto cargue en el emulador o en el celular.
        val uploadsIndex = photoUrl.indexOf("/uploads/")
        if (uploadsIndex >= 0) return server + photoUrl.substring(uploadsIndex)
        return if (photoUrl.startsWith("http")) {
            photoUrl
        } else {
            "$server/${photoUrl.removePrefix("/")}"
        }
    }
}
