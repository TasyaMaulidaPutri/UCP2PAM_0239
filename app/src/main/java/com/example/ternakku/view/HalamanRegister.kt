package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel
import com.example.ternakku.viewmodel.StatusUiRegister

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRegister(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.statusUiRegister
    val uiState = viewModel.uiStateRegister
    val context = LocalContext.current
    val pesanSukses = stringResource(R.string.register_berhasil)

    // Jika register sukses -> tampilkan Toast lalu kembali ke Login
    LaunchedEffect(status) {
        if (status is StatusUiRegister.Success) {
            Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
            navigateBack()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            OutlinedTextField(
                value = uiState.username,
                onValueChange = { viewModel.updateUiState(uiState.copy(username = it)) },
                label = { Text(stringResource(R.string.username)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.email,
                onValueChange = { viewModel.updateUiState(uiState.copy(email = it)) },
                label = { Text(stringResource(R.string.email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.password,
                onValueChange = { viewModel.updateUiState(uiState.copy(password = it)) },
                label = { Text(stringResource(R.string.password)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.aturan_register),
                style = MaterialTheme.typography.bodySmall
            )

            if (status is StatusUiRegister.Error) {
                Text(
                    text = status.pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = viewModel::register,
                enabled = uiState.isEntryValid && status !is StatusUiRegister.Loading,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (status is StatusUiRegister.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.register))
                }
            }
        }
    }
}
