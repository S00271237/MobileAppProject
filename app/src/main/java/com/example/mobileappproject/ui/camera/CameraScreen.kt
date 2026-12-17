package com.example.mobileappproject.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mobileappproject.R
import com.example.mobileappproject.data.ProgressPhoto

@Composable
fun CameraScreen(
    photos: List<ProgressPhoto>,
    onPhotoTaken: (Bitmap) -> Unit,
    onDeletePhoto: (ProgressPhoto) -> Unit,
    isWide: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var allowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var message by remember { mutableStateOf("") }

    val camera = remember { LifecycleCameraController(context) }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        allowed = granted
        if (!granted) {
            message = context.getString(R.string.camera_permission_denied)
        }
    }

    LaunchedEffect(allowed) {
        if (allowed) {
            try {
                camera.bindToLifecycle(lifecycleOwner)
            } catch (e: Exception) {
                message = context.getString(R.string.camera_unavailable)
            }
        }
    }

    val takePhoto = {
        message = ""
        camera.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = image.toBitmap()
                        val matrix = Matrix().apply {
                            postRotate(image.imageInfo.rotationDegrees.toFloat())
                        }
                        val rotated = Bitmap.createBitmap(
                            bitmap, 0, 0,
                            bitmap.width, bitmap.height,
                            matrix, true
                        )
                        onPhotoTaken(rotated)
                        message = context.getString(R.string.photo_saved)
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    message = context.getString(R.string.photo_failed)
                }
            }
        )
    }

    if (isWide) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CameraPanel(
                allowed = allowed,
                message = message,
                camera = camera,
                onAllowClicked = { permission.launch(Manifest.permission.CAMERA) },
                onTakePhoto = takePhoto,
                isWide = true,
                modifier = Modifier.weight(1f)
            )
            PhotoGrid(
                photos = photos,
                onDeletePhoto = onDeletePhoto,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CameraPanel(
                allowed = allowed,
                message = message,
                camera = camera,
                onAllowClicked = { permission.launch(Manifest.permission.CAMERA) },
                onTakePhoto = takePhoto,
                isWide = false
            )
            PhotoGrid(
                photos = photos,
                onDeletePhoto = onDeletePhoto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CameraPanel(
    allowed: Boolean,
    message: String,
    camera: LifecycleCameraController,
    onAllowClicked: () -> Unit,
    onTakePhoto: () -> Unit,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!allowed) {
            Text(
                text = stringResource(R.string.camera_permission_needed),
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onAllowClicked) {
                Text(stringResource(R.string.allow_camera))
            }
        } else {
            Box(
                modifier = if (isWide) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clipToBounds()
                }
            ) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            controller = camera
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Button(
                onClick = onTakePhoto,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.take_photo))
            }
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun PhotoGrid(
    photos: List<ProgressPhoto>,
    onDeletePhoto: (ProgressPhoto) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.past_photos),
            style = MaterialTheme.typography.titleMedium
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(photos, key = { it.id }) { photo ->
                PhotoTile(
                    photo = photo,
                    onDeleteClicked = { onDeletePhoto(photo) }
                )
            }
        }
    }
}
@Composable
fun PhotoTile(
    photo: ProgressPhoto,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photo.filePath) {
        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
        BitmapFactory.decodeFile(photo.filePath, options)
    }

    Box(
        modifier = modifier.aspectRatio(1f)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.progress_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        IconButton(
            onClick = onDeleteClicked,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = stringResource(R.string.delete_photo)
            )
        }
    }
}