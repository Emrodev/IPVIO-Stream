package androidx.annotation

/** Marks for Android's Lint; they do nothing here. */
@Retention(AnnotationRetention.BINARY) annotation class RequiresApi(val value: Int = 1, val api: Int = 1)
@Retention(AnnotationRetention.SOURCE) annotation class OptIn(vararg val markerClass: kotlin.reflect.KClass<out Annotation>)
