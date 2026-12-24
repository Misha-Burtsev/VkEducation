package io.mmaltsev.vkeducation

import android.app.Application
import io.mmaltsev.vkeducation.di.AppContainer

class VkEducationApplication : Application() {
    val container by lazy { AppContainer(this) }
}
