package coil.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.layout.ContentScale
import coil.request.ImageRequest

typealias AsyncImagePainter = coil3.compose.AsyncImagePainter

@Composable
fun AsyncImage(
    model: Any?, contentDescription: String?, modifier: Modifier = Modifier,
    onLoading: ((coil3.compose.AsyncImagePainter.State.Loading) -> Unit)? = null,
    onSuccess: ((coil3.compose.AsyncImagePainter.State.Success) -> Unit)? = null,
    onError: ((coil3.compose.AsyncImagePainter.State.Error) -> Unit)? = null,
    alignment: Alignment = Alignment.Center, contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = DefaultAlpha, colorFilter: ColorFilter? = null
) = coil3.compose.AsyncImage(
    model = if (model is ImageRequest) model.c3 else model, contentDescription = contentDescription, modifier = modifier,
    onLoading = onLoading, onSuccess = onSuccess, onError = onError, alignment = alignment, contentScale = contentScale, alpha = alpha, colorFilter = colorFilter
)
