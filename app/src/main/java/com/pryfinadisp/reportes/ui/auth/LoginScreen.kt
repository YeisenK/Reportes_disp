package com.pryfinadisp.reportes.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pryfinadisp.reportes.R
import com.pryfinadisp.reportes.ui.components.AppPasswordField
import com.pryfinadisp.reportes.ui.components.AppTextField
import com.pryfinadisp.reportes.ui.components.ErrorBanner
import com.pryfinadisp.reportes.ui.components.PrimaryButton

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onGoToRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val invalidMsg = stringResource(R.string.auth_error_required)
    val shortMsg = stringResource(R.string.auth_error_password_short)

    LaunchedEffect(state.success) {
        if (state.success) {
            viewModel.consumeSuccess()
            onLoggedIn()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.auth_login_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.auth_email),
                enabled = !state.loading,
                keyboardType = KeyboardType.Email,
            )
            AppPasswordField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.auth_password),
                enabled = !state.loading,
            )
            state.error?.let { ErrorBanner(message = it) }
            PrimaryButton(
                text = stringResource(R.string.auth_login_action),
                onClick = { viewModel.login(invalidMsg, shortMsg) },
                loading = state.loading,
            )
            TextButton(
                onClick = onGoToRegister,
                enabled = !state.loading,
            ) { Text(text = stringResource(R.string.auth_register_link)) }
        }
    }
}
