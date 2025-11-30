package dr.dcr.bestwalkday.data

import com.google.gson.annotations.SerializedName

data class GeocodingResponse(
    val name: String,
    @SerializedName("local_names") val localNames: Map<String, String>? = null,
    val lat: Double,
    val lon: Double,
    val country: String,
    val state: String? = null
)

