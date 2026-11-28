package dev.zoltex.flashdate.data

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Size
import androidx.core.graphics.get
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import dev.zoltex.flashdate.domain.Curation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

val GALLERY: Uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

fun photoUri(id: Long): Uri = ContentUris.withAppendedId(GALLERY, id)

class MediaIndexer(private val context: Context, private val dao: PhotoDao) {
    private data class GalleryRow(
        val id: Long,
        val modified: Long,
        val width: Int,
        val height: Int,
        val bucketId: Long,
        val bucketName: String,
    )

    private val mutex = Mutex()
    private val _indexing = MutableStateFlow(false)
    private val _visible = MutableStateFlow(0)
    val indexing: StateFlow<Boolean> = _indexing.asStateFlow()
    val visible: StateFlow<Int> = _visible.asStateFlow()

    suspend fun sync() = mutex.withLock {
        withContext(Dispatchers.IO) {
            _indexing.value = true
            try {
                val rows = queryGallery()
                val known = dao.stamps().associate { it.id to it.modified }
                val present = rows.mapTo(HashSet()) { it.id }
                known.keys.filter { it !in present }.chunked(500).forEach { dao.delete(it) }
                rows.filter { known[it.id] != it.modified }
                    .sortedByDescending { it.modified }
                    .chunked(24)
                    .forEach { chunk ->
                        ensureActive()
                        dao.upsert(chunk.map(::inspect))
                    }
            } finally {
                _indexing.value = false
            }
        }
    }

    @OptIn(FlowPreview::class)
    fun watch(scope: CoroutineScope) {
        val changes = callbackFlow {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    trySend(Unit)
                }
            }
            context.contentResolver.registerContentObserver(GALLERY, true, observer)
            awaitClose { context.contentResolver.unregisterContentObserver(observer) }
        }
        scope.launch { changes.debounce(1500).collect { sync() } }
    }

    fun isReadable(id: Long): Boolean = try {
        context.contentResolver.openFileDescriptor(photoUri(id), "r")?.use { true } ?: false
    } catch (e: IOException) {
        false
    } catch (e: SecurityException) {
        false
    }

    private fun queryGallery(): List<GalleryRow> {
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.RELATIVE_PATH,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.DATE_MODIFIED,
        )
        val rows = ArrayList<GalleryRow>()
        context.contentResolver.query(GALLERY, projection, null, null, null)?.use { cursor ->
            _visible.value = cursor.count
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH)
            val bucketColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val bucketNameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val heightColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val modifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
            while (cursor.moveToNext()) {
                val mime = cursor.getString(mimeColumn)?.lowercase(Locale.ROOT).orEmpty()
                val path = cursor.getString(pathColumn).orEmpty()
                if (mime in EXCLUDED_MIME || EXCLUDED_FOLDERS.any { path.contains(it, ignoreCase = true) }) continue
                rows += GalleryRow(
                    id = cursor.getLong(idColumn),
                    modified = cursor.getLong(modifiedColumn),
                    width = cursor.getInt(widthColumn),
                    height = cursor.getInt(heightColumn),
                    bucketId = cursor.getLong(bucketColumn),
                    bucketName = cursor.getString(bucketNameColumn) ?: path.trimEnd('/').substringAfterLast('/'),
                )
            }
        }
        return rows
    }

    private fun inspect(row: GalleryRow): PhotoEntity {
        val uri = photoUri(row.id)
        val exif = readExif(uri)
        val taken = exif?.let(::takenAt)
        val fromCamera = exif != null &&
            (!exif.getAttribute(ExifInterface.TAG_MAKE).isNullOrBlank() || !exif.getAttribute(ExifInterface.TAG_MODEL).isNullOrBlank())
        val dated = taken != null && taken.year >= 1990 && !taken.isAfter(LocalDateTime.now())
        val hash = if (fromCamera && dated) thumbnailHash(uri) else null
        val width = if (row.width > 0) row.width else exif?.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0) ?: 0
        val height = if (row.height > 0) row.height else exif?.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0) ?: 0
        return PhotoEntity(
            id = row.id,
            modified = row.modified,
            eligible = hash != null,
            takenAt = taken?.toEpochSecond(ZoneOffset.UTC) ?: 0L,
            width = width,
            height = height,
            dHash = hash ?: 0L,
            bucketId = row.bucketId,
            bucketName = row.bucketName,
        )
    }

    private fun readExif(uri: Uri): ExifInterface? = try {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { ExifInterface(it.fileDescriptor) }
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }

    private fun takenAt(exif: ExifInterface): LocalDateTime? {
        val raw = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)?.trim() ?: return null
        return try {
            LocalDateTime.parse(raw, EXIF_FORMAT)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    private fun thumbnailHash(uri: Uri): Long? = try {
        val thumbnail = context.contentResolver.loadThumbnail(uri, Size(96, 96), null)
        val small = thumbnail.scale(9, 8)
        val gray = IntArray(72) { i ->
            val pixel = small[i % 9, i / 9]
            (Color.red(pixel) * 299 + Color.green(pixel) * 587 + Color.blue(pixel) * 114) / 1000
        }
        if (small !== thumbnail) small.recycle()
        thumbnail.recycle()
        Curation.dHash(gray)
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }

    private companion object {
        val EXIF_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")
        val EXCLUDED_MIME = setOf("image/png", "image/gif", "image/webp")
        val EXCLUDED_FOLDERS = listOf(
            "Screenshots", "Screen recordings", "Download", "WhatsApp",
            "Telegram", "Snapchat", "Instagram", "Messenger",
        )
    }
}
