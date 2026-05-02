package com.vcam.app.camera

import android.graphics.SurfaceTexture
import android.opengl.*
import android.view.Surface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Uses OpenGL ES to split a single video input into multiple output surfaces.
 * This allows simultaneous virtual camera injection and floating preview.
 */
class FrameSplitter {
    private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglConfig: EGLConfig? = null

    private var inputTextureId: Int = -1
    private var inputSurfaceTexture: SurfaceTexture? = null
    private var inputSurface: Surface? = null

    private val outputSurfaces = CopyOnWriteArrayList<OutputSurface>()

    private var isRunning = false
    private var renderThread: Thread? = null

    private val vertexData = floatArrayOf(
        -1.0f, -1.0f, 0.0f, 0.0f,
        1.0f, -1.0f, 1.0f, 0.0f,
        -1.0f,  1.0f, 0.0f, 1.0f,
        1.0f,  1.0f, 1.0f, 1.0f
    )
    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertexData.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply { put(vertexData); position(0) }

    fun start(): Surface {
        initEGL()
        isRunning = true
        renderThread = Thread { renderLoop() }.apply { start() }

        // Wait for thread to initialize texture
        while (inputSurface == null) { Thread.sleep(10) }
        return inputSurface!!
    }

    fun addOutputSurface(surface: Surface, width: Int, height: Int) {
        if (eglDisplay == EGL14.EGL_NO_DISPLAY) return
        val eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, eglConfig, surface, intArrayOf(EGL14.EGL_NONE), 0)
        outputSurfaces.add(OutputSurface(surface, eglSurface, width, height))
    }

    fun removeOutputSurface(surface: Surface) {
        val iterator = outputSurfaces.iterator()
        while (iterator.hasNext()) {
            val os = iterator.next()
            if (os.surface == surface) {
                EGL14.eglDestroySurface(eglDisplay, os.eglSurface)
                outputSurfaces.remove(os)
                break
            }
        }
    }

    private fun initEGL() {
        eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(eglDisplay, version, 0, version, 1)

        val attribList = intArrayOf(
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, 1, numConfigs, 0)
        eglConfig = configs[0]

        val contextAttribs = intArrayOf(
            EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
            EGL14.EGL_NONE
        )
        eglContext = EGL14.eglCreateContext(eglDisplay, eglConfig, EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
    }

    private fun renderLoop() {
        val pbufferAttribs = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
        val dummySurface = EGL14.eglCreatePbufferSurface(eglDisplay, eglConfig, pbufferAttribs, 0)
        EGL14.eglMakeCurrent(eglDisplay, dummySurface, dummySurface, eglContext)

        inputTextureId = createExternalTexture()
        inputSurfaceTexture = SurfaceTexture(inputTextureId)
        inputSurface = Surface(inputSurfaceTexture)
        
        val lock = Object()
        inputSurfaceTexture?.setOnFrameAvailableListener {
            synchronized(lock) {
                lock.notifyAll()
            }
        }

        val program = createProgram()
        val aPosition = GLES20.glGetAttribLocation(program, "aPosition")
        val aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
        val uSTMatrix = GLES20.glGetUniformLocation(program, "uSTMatrix")

        val stMatrix = FloatArray(16)

        while (isRunning) {
            synchronized(lock) {
                lock.wait(500)
            }
            if (!isRunning) break

            inputSurfaceTexture?.updateTexImage()
            inputSurfaceTexture?.getTransformMatrix(stMatrix)

            for (os in outputSurfaces) {
                if (os.eglSurface == EGL14.EGL_NO_SURFACE) continue
                
                EGL14.eglMakeCurrent(eglDisplay, os.eglSurface, os.eglSurface, eglContext)
                GLES20.glViewport(0, 0, os.width, os.height)
                GLES20.glClearColor(0f, 0f, 0f, 1f)
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
                
                GLES20.glUseProgram(program)
                
                vertexBuffer.position(0)
                GLES20.glVertexAttribPointer(aPosition, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)
                GLES20.glEnableVertexAttribArray(aPosition)

                vertexBuffer.position(2)
                GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, 16, vertexBuffer)
                GLES20.glEnableVertexAttribArray(aTexCoord)

                GLES20.glUniformMatrix4fv(uSTMatrix, 1, false, stMatrix, 0)
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
                
                EGL14.eglSwapBuffers(eglDisplay, os.eglSurface)
            }
        }
        
        GLES20.glDeleteProgram(program)
        GLES20.glDeleteTextures(1, intArrayOf(inputTextureId), 0)
        EGL14.eglDestroySurface(eglDisplay, dummySurface)
        EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroyContext(eglDisplay, eglContext)
        EGL14.eglTerminate(eglDisplay)
    }

    private fun createExternalTexture(): Int {
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textures[0])
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        return textures[0]
    }

    private fun createProgram(): Int {
        val vShaderCode = """
            attribute vec4 aPosition;
            attribute vec4 aTexCoord;
            varying vec2 vTexCoord;
            uniform mat4 uSTMatrix;
            void main() {
                gl_Position = aPosition;
                vTexCoord = (uSTMatrix * aTexCoord).xy;
            }
        """.trimIndent()

        val fShaderCode = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 vTexCoord;
            uniform samplerExternalOES sTexture;
            void main() {
                gl_FragColor = texture2D(sTexture, vTexCoord);
            }
        """.trimIndent()

        val vertexShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also {
            GLES20.glShaderSource(it, vShaderCode)
            GLES20.glCompileShader(it)
        }
        val fragmentShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also {
            GLES20.glShaderSource(it, fShaderCode)
            GLES20.glCompileShader(it)
        }

        return GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }
    }

    fun release() {
        isRunning = false
        try { renderThread?.join(500) } catch (e: Exception) {}
        inputSurface?.release()
        inputSurfaceTexture?.release()
        inputSurface = null
        inputSurfaceTexture = null
    }

    private data class OutputSurface(
        val surface: Surface,
        val eglSurface: EGLSurface,
        val width: Int,
        val height: Int
    )
}
