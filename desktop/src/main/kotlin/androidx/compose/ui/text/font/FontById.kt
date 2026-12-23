package androidx.compose.ui.text.font

import com.ipvio.stream.ResourceTable

/** Font by its Android resource number; the build copies the fonts of the app into the class path. */
fun Font(resId: Int, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    androidx.compose.ui.text.platform.Font(ResourceTable.path(resId), weight, style)

/** A font installed on this computer, by its family name. An unknown name falls back to the default font. */
@JvmInline value class DeviceFontFamilyName(val name: String)
fun Font(familyName: DeviceFontFamilyName, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font =
    androidx.compose.ui.text.platform.SystemFont(familyName.name, weight, style)
