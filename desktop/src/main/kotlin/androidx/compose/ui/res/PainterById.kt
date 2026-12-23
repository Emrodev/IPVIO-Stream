package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.ipvio.stream.ResourceTable

/** Picture by its Android resource number; the build copies the pictures of the app into the class path. */
@Suppress("DEPRECATION")
@Composable
fun painterResource(id: Int): Painter = painterResource(ResourceTable.path(id))
