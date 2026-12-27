package com.example.video

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min

enum class VideoAspect(
    val id: String,
    val label: String,
    val width: Int,
    val height: Int,
) {
    VERTICAL("9_16", "Vertical 9:16", 576, 1024),
    SQUARE("1_1", "Cuadrado 1:1", 720, 720),
    HORIZONTAL("16_9", "Horizontal 16:9", 1024, 576),
}

data class VideoExportRequest(
    val imageUris: List<Uri>,
    val aspect: VideoAspect,
    val secondsPerSlide: Int,
    val titleOverlay: String,
    val preserveOriginal: Boolean = true,
    val isFrutinovela: Boolean = false,
)

data class VideoExportResult(
    val uri: Uri,
    val durationSeconds: Int,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
)

object GalleryToVideoEncoder {

    private const val MIME_TYPE = MediaFormat.MIMETYPE_VIDEO_AVC
    private const val FPS = 15
    private const val BIT_RATE = 2_400_000
    private const val I_FRAME_INTERVAL = 1
    private const val CROSSFADE_FRAMES = 6
    private const val TIMEOUT_US = 10_000L

    suspend fun exportVideo(
        context: Context,
        request: VideoExportRequest,
        onProgress: (Float) -> Unit,
    ): VideoExportResult = withContext(Dispatchers.IO) {
        require(request.imageUris.isNotEmpty()) { "Selecciona al menos una imagen." }

        val width = request.aspect.width
        val height = request.aspect.height
        val framesPerSlide = max(FPS, request.secondsPerSlide * FPS)

        // Validate URIs up front without keeping all decoded bitmaps in RAM (supports unlimited photos safely)
        val validUris = request.imageUris.filter { uri -> canDecodeImage(context, uri) }
        require(validUris.isNotEmpty()) { "No se pudieron leer las imágenes seleccionadas." }

        val totalFrames = validUris.size * framesPerSlide
        val cacheDir = File(context.cacheDir, "videos").apply { mkdirs() }
        val tempFile = File(cacheDir, "viquis_${System.currentTimeMillis()}.mp4")

        val codecInfo = selectAvcCodec()
            ?: throw IllegalStateException("Este dispositivo no tiene un codificador H.264 disponible.")
        val colorFormat = selectColorFormat(codecInfo)
        val isSemiPlanar = colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar

        val format = MediaFormat.createVideoFormat(MIME_TYPE, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
            setInteger(MediaFormat.KEY_BIT_RATE, BIT_RATE)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, I_FRAME_INTERVAL)
        }

        val codec = MediaCodec.createByCodecName(codecInfo.name)
        val muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false
        var trackIndex = -1
        val bufferInfo = MediaCodec.BufferInfo()

        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frameBitmap)
        val pixels = IntArray(width * height)
        val yuvBuffer = ByteArray(width * height * 3 / 2)

        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                height * 0.68f,
                0f,
                height.toFloat(),
                Color.TRANSPARENT,
                Color.argb(200, 0, 0, 0),
                Shader.TileMode.CLAMP,
            )
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = (min(width, height) * 0.064f)
            setShadowLayer(12f, 0f, 3f, Color.argb(180, 0, 0, 0))
        }
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 22, 22, 24)
        }
        val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 234, 67, 53)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = (min(width, height) * 0.036f)
        }
        val cleanTitle = request.titleOverlay.trim()

        var currentBitmap: Bitmap? = null
        var nextBitmap: Bitmap? = null

        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()

            var globalFrame = 0
            val slideCount = validUris.size

            currentBitmap = decodeScaledBitmap(context, validUris[0], width, height)

            for (slideIndex in 0 until slideCount) {
                if (currentBitmap == null) {
                    currentBitmap = decodeScaledBitmap(context, validUris[slideIndex], width, height)
                }
                nextBitmap = if (slideIndex + 1 < slideCount) {
                    decodeScaledBitmap(context, validUris[slideIndex + 1], width, height)
                } else {
                    null
                }
                val active = currentBitmap ?: continue

                for (localFrame in 0 until framesPerSlide) {
                    currentCoroutineContext().ensureActive()

                    val progressInSlide = localFrame.toFloat() / max(1, framesPerSlide - 1).toFloat()
                    canvas.drawColor(Color.BLACK)

                    imagePaint.alpha = 255
                    if (request.preserveOriginal) {
                        // Exact uncropped original photo: never alters or crops faces/details
                        drawFitCenterOriginal(canvas, active, width, height, imagePaint)
                    } else {
                        val zoomCurrent = if (slideIndex % 2 == 0) {
                            1.0f + progressInSlide * 0.07f
                        } else {
                            1.07f - progressInSlide * 0.07f
                        }
                        drawCenterCropScaled(canvas, active, width, height, zoomCurrent, imagePaint)
                    }

                    // Smooth crossfade to next photo at the end of the slide
                    if (nextBitmap != null && localFrame >= framesPerSlide - CROSSFADE_FRAMES) {
                        val fadeStep = (localFrame - (framesPerSlide - CROSSFADE_FRAMES) + 1).toFloat() /
                            (CROSSFADE_FRAMES + 1).toFloat()
                        imagePaint.alpha = (fadeStep.coerceIn(0f, 1f) * 255).toInt()
                        if (request.preserveOriginal) {
                            drawFitCenterOriginal(canvas, nextBitmap, width, height, imagePaint)
                        } else {
                            drawCenterCropScaled(canvas, nextBitmap, width, height, 1.0f, imagePaint)
                        }
                        imagePaint.alpha = 255
                    }

                    if (request.isFrutinovela) {
                        val label = "FRUTINOVELA · CAP ${slideIndex + 1}"
                        val textW = badgeTextPaint.measureText(label)
                        val padH = min(width, height) * 0.036f
                        val badgeH = badgeTextPaint.textSize * 2.0f
                        val topY = height * 0.045f
                        val rect = RectF(
                            (width - textW) / 2f - padH,
                            topY,
                            (width + textW) / 2f + padH,
                            topY + badgeH,
                        )
                        canvas.drawRoundRect(rect, badgeH / 2f, badgeH / 2f, badgeBgPaint)
                        canvas.drawRoundRect(rect, badgeH / 2f, badgeH / 2f, badgeStrokePaint)
                        val baseline = rect.centerY() - (badgeTextPaint.descent() + badgeTextPaint.ascent()) / 2f
                        canvas.drawText(label, width / 2f, baseline, badgeTextPaint)
                    }

                    if (cleanTitle.isNotEmpty()) {
                        canvas.drawRect(0f, height * 0.68f, width.toFloat(), height.toFloat(), scrimPaint)
                        drawWrappedTitle(canvas, cleanTitle, width, height, titlePaint)
                    }

                    frameBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
                    encodeArgbToYuv420(pixels, width, height, isSemiPlanar, yuvBuffer)

                    val inputIndex = codec.dequeueInputBuffer(TIMEOUT_US)
                    if (inputIndex >= 0) {
                        val inputBuf = codec.getInputBuffer(inputIndex)
                        inputBuf?.clear()
                        inputBuf?.put(yuvBuffer)
                        val ptsUs = globalFrame.toLong() * 1_000_000L / FPS.toLong()
                        codec.queueInputBuffer(inputIndex, 0, yuvBuffer.size, ptsUs, 0)
                    }

                    val drainResult = drainEncoder(
                        codec = codec,
                        muxer = muxer,
                        bufferInfo = bufferInfo,
                        endOfStream = false,
                        currentTrack = trackIndex,
                        isStarted = muxerStarted,
                    )
                    trackIndex = drainResult.first
                    muxerStarted = drainResult.second

                    globalFrame++
                    onProgress((globalFrame.toFloat() / totalFrames.toFloat()).coerceIn(0f, 0.96f))
                }

                // Recycle previous slide immediately so memory stays flat for unlimited photo counts
                runCatching { currentBitmap?.recycle() }
                currentBitmap = nextBitmap
                nextBitmap = null
            }

            // Signal end of stream
            val eosInputIndex = codec.dequeueInputBuffer(TIMEOUT_US)
            if (eosInputIndex >= 0) {
                val eosPts = globalFrame.toLong() * 1_000_000L / FPS.toLong()
                codec.queueInputBuffer(
                    eosInputIndex,
                    0,
                    0,
                    eosPts,
                    MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                )
            }
            val finalDrain = drainEncoder(
                codec = codec,
                muxer = muxer,
                bufferInfo = bufferInfo,
                endOfStream = true,
                currentTrack = trackIndex,
                isStarted = muxerStarted,
            )
            trackIndex = finalDrain.first
            muxerStarted = finalDrain.second
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) {
                runCatching { muxer.stop() }
            }
            runCatching { muxer.release() }
            frameBitmap.recycle()
            runCatching { currentBitmap?.recycle() }
            runCatching { nextBitmap?.recycle() }
        }

        val savedUri = publishVideoToGallery(context, tempFile)
        val fileSize = tempFile.length()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tempFile.delete()
        }

        onProgress(1f)
        VideoExportResult(
            uri = savedUri,
            durationSeconds = validUris.size * request.secondsPerSlide,
            width = width,
            height = height,
            sizeBytes = fileSize,
        )
    }

    private fun drainEncoder(
        codec: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        currentTrack: Int,
        isStarted: Boolean,
    ): Pair<Int, Boolean> {
        var trackIndex = currentTrack
        var muxerStarted = isStarted
        var loops = 0
        while (loops < 100) {
            val status = codec.dequeueOutputBuffer(bufferInfo, TIMEOUT_US)
            when {
                status == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                    loops++
                }

                status == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                }

                status >= 0 -> {
                    val encodedData: ByteBuffer? = codec.getOutputBuffer(status)
                    if (encodedData != null && bufferInfo.size > 0 && muxerStarted) {
                        encodedData.position(bufferInfo.offset)
                        encodedData.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                    }
                    codec.releaseOutputBuffer(status, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
        return trackIndex to muxerStarted
    }

    private fun publishVideoToGallery(context: Context, tempFile: File): Uri {
        val fileName = "Viquis_${System.currentTimeMillis()}.mp4"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/Viquis")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("No se pudo guardar el video en la galería.")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(tempFile).use { input ->
                    input.copyTo(out)
                }
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } else {
            val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.cacheDir
            val destDir = File(moviesDir, "Viquis").apply { mkdirs() }
            val destFile = File(destDir, fileName)
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destFile)
        }
    }

    private fun selectAvcCodec(): MediaCodecInfo? {
        val list = MediaCodecList(MediaCodecList.ALL_CODECS).codecInfos
        return list.firstOrNull { info ->
            info.isEncoder && info.supportedTypes.any { it.equals(MIME_TYPE, ignoreCase = true) }
        }
    }

    private fun selectColorFormat(info: MediaCodecInfo): Int {
        val caps = info.getCapabilitiesForType(MIME_TYPE)
        val formats = caps.colorFormats
        return when {
            formats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar

            formats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar

            else -> MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        }
    }

    private fun canDecodeImage(context: Context, uri: Uri): Boolean {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            bounds.outWidth > 0 && bounds.outHeight > 0
        } catch (_: Exception) {
            false
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, targetW: Int, targetH: Int): Bitmap? {
        return try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            while (bounds.outWidth / sample > targetW * 2 && bounds.outHeight / sample > targetH * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawFitCenterOriginal(
        canvas: Canvas,
        bitmap: Bitmap,
        targetW: Int,
        targetH: Int,
        paint: Paint,
    ) {
        val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val drawW: Float
        val drawH: Float
        if (srcRatio > dstRatio) {
            drawW = targetW.toFloat()
            drawH = drawW / srcRatio
        } else {
            drawH = targetH.toFloat()
            drawW = drawH * srcRatio
        }
        val left = (targetW - drawW) / 2f
        val top = (targetH - drawH) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawW, top + drawH), paint)
    }

    private fun drawCenterCropScaled(
        canvas: Canvas,
        bitmap: Bitmap,
        targetW: Int,
        targetH: Int,
        zoom: Float,
        paint: Paint,
    ) {
        val srcRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val drawW: Float
        val drawH: Float
        if (srcRatio > dstRatio) {
            drawH = targetH * zoom
            drawW = drawH * srcRatio
        } else {
            drawW = targetW * zoom
            drawH = drawW / srcRatio
        }
        val left = (targetW - drawW) / 2f
        val top = (targetH - drawH) / 2f
        canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawW, top + drawH), paint)
    }

    private fun drawWrappedTitle(
        canvas: Canvas,
        title: String,
        width: Int,
        height: Int,
        paint: Paint,
    ) {
        val maxLineW = width * 0.84f
        val words = title.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxLineW || current.isEmpty()) {
                current = candidate
            } else {
                lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        val shownLines = lines.take(2)
        val lineHeight = paint.textSize * 1.25f
        val baseY = height * 0.88f - (shownLines.size - 1) * lineHeight
        shownLines.forEachIndexed { idx, line ->
            canvas.drawText(line, width / 2f, baseY + idx * lineHeight, paint)
        }
    }

    private fun encodeArgbToYuv420(
        argb: IntArray,
        width: Int,
        height: Int,
        semiPlanar: Boolean,
        out: ByteArray,
    ) {
        val frameSize = width * height
        var yIndex = 0
        var uIndex = frameSize
        var vIndex = frameSize + frameSize / 4
        var index = 0

        for (j in 0 until height) {
            for (i in 0 until width) {
                val c = argb[index]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                out[yIndex++] = y.coerceIn(16, 235).toByte()

                if (j % 2 == 0 && i % 2 == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val ub = u.coerceIn(16, 240).toByte()
                    val vb = v.coerceIn(16, 240).toByte()
                    if (semiPlanar) {
                        out[uIndex++] = ub
                        out[uIndex++] = vb
                    } else {
                        out[uIndex++] = ub
                        out[vIndex++] = vb
                    }
                }
                index++
            }
        }
    }
}
