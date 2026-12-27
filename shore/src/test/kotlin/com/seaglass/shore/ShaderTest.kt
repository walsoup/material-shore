package com.seaglass.shore

import android.graphics.RuntimeShader
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** AGSL is compiled when the shader is constructed, so a build alone never catches a mistake in it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ShaderTest {
    @Test fun glassCompiles() { RuntimeShader(GLASS) }
    @Test fun causticCompiles() { RuntimeShader(CAUSTIC) }
}
