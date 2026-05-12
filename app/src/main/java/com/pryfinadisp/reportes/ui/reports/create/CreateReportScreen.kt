package com.pryfinadisp.reportes.ui.reports.create

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.pryfinadisp.reportes.R
import com.pryfinadisp.reportes.core.camera.ImageCaptureFile
import com.pryfinadisp.reportes.ui.components.AppTextField
import com.pryfinadisp.reportes.ui.components.ErrorBanner
import com.pryfinadisp.reportes.ui.components.PrimaryButton
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    onCreated: () -> Unit,
    onCancel: () -> Unit,
    viewModel: CreateReportViewModel = viewModel(factory = CreateReportViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val titleMissing = stringResource(R.string.create_error_title)
    val descriptionMissing = stringResource(R.string.create_error_description)
    val photoMissing = stringResource(R.string.create_error_photo)
    val locationMissing = stringResource(R.string.create_error_location)

    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showPermissionRationale by remember { mutableStateOf(false) }
    var permissionsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { saved ->
        if (saved && pendingPhotoUri != null) {
            viewModel.onPhotoTaken(pendingPhotoUri)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val cameraOk = result[Manifest.permission.CAMERA] == true
        val locationOk = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permissionsGranted = cameraOk && locationOk
        if (permissionsGranted) {
            viewModel.refreshLocation()
        } else {
            showPermissionRationale = true
        }
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        } else {
            viewModel.refreshLocation()
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            viewModel.consumeSuccess()
            onCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.create_title)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.content_desc_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = stringResource(R.string.create_field_title),
                enabled = !state.submitting,
            )
            AppTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                label = stringResource(R.string.create_field_description),
                enabled = !state.submitting,
                singleLine = false,
                minLines = 3,
            )

            PhotoSection(
                photoUri = state.photoUri,
                onTakePhoto = {
                    if (!permissionsGranted) {
                        showPermissionRationale = true
                        return@PhotoSection
                    }
                    scope.launch {
                        val file = ImageCaptureFile.createTempFile(context)
                        val uri = ImageCaptureFile.toContentUri(context, file)
                        pendingPhotoUri = uri
                        takePictureLauncher.launch(uri)
                    }
                },
                enabled = !state.submitting,
            )

            LocationSection(
                latLng = state.location,
                loading = state.locationLoading,
                onRefresh = {
                    if (!permissionsGranted) {
                        showPermissionRationale = true
                    } else {
                        viewModel.refreshLocation()
                    }
                },
                enabled = !state.submitting,
            )

            state.error?.let { ErrorBanner(message = it) }

            Spacer(modifier = Modifier.height(4.dp))
            PrimaryButton(
                text = stringResource(R.string.create_submit),
                onClick = {
                    viewModel.submit(
                        titleMissingMessage = titleMissing,
                        descriptionMissingMessage = descriptionMissing,
                        photoMissingMessage = photoMissing,
                        locationMissingMessage = locationMissing,
                    )
                },
                loading = state.submitting,
            )
        }
    }

    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text(text = stringResource(R.string.create_permissions_required)) },
            text = { Text(text = stringResource(R.string.create_permissions_required)) },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionRationale = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .setData("package:${context.packageName}".toUri())
                    runCatching { context.startActivity(intent) }
                }) { Text(text = stringResource(R.string.create_permissions_open_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text(text = stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun PhotoSection(
    photoUri: Uri?,
    onTakePhoto: () -> Unit,
    enabled: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.create_photo), style = MaterialTheme.typography.titleMedium)
        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.content_desc_photo),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
            )
            OutlinedButton(onClick = onTakePhoto, enabled = enabled) {
                Icon(imageVector = Icons.Filled.CameraAlt, contentDescription = null)
                Text(
                    text = stringResource(R.string.create_retake_photo),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        } else {
            OutlinedButton(
                onClick = onTakePhoto,
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(imageVector = Icons.Filled.CameraAlt, contentDescription = null)
                Text(
                    text = stringResource(R.string.create_take_photo),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun LocationSection(
    latLng: com.pryfinadisp.reportes.core.location.LatLng?,
    loading: Boolean,
    onRefresh: () -> Unit,
    enabled: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.create_location), style = MaterialTheme.typography.titleMedium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                when {
                    loading -> LocationRowLoading()
                    latLng != null -> LocationRowValue(latLng.latitude, latLng.longitude)
                    else -> Text(
                        text = stringResource(R.string.create_location_unavailable),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        }
        OutlinedButton(onClick = onRefresh, enabled = enabled && !loading) {
            Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
            Text(
                text = stringResource(R.string.create_location_refresh),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun LocationRowLoading() {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(text = stringResource(R.string.create_location_loading))
    }
}

@Composable
private fun LocationRowValue(latitude: Double, longitude: Double) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = stringResource(R.string.detail_coordinates, latitude, longitude))
    }
}
