package com.salih.iptv.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.salih.iptv.data.model.XtreamCredentials
import com.salih.iptv.data.repository.XtreamRepository
import com.salih.iptv.ui.components.FocusableTextField
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun LoginScreen(
    repository: XtreamRepository,
    onLoginSuccess: () -> Unit,
) {
    val saved = remember { repository.savedCredentials() }
    var serverUrl by remember { mutableStateOf(saved?.serverUrl.orEmpty()) }
    var username by remember { mutableStateOf(saved?.username.orEmpty()) }
    var password by remember { mutableStateOf(saved?.password.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val firstField = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 72.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Xtream IPTV",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Sunucu URL, kullanıcı adı ve şifrenizi girin. Bilgiler bu cihazda saklanır.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )

            Spacer(Modifier.height(8.dp))

            FocusableTextField(
                value = serverUrl,
                onValueChange = {
                    serverUrl = it
                    error = null
                },
                label = "Sunucu URL (örn. http://portal.example.com:8080)",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.focusRequester(firstField),
            )
            FocusableTextField(
                value = username,
                onValueChange = {
                    username = it
                    error = null
                },
                label = "Kullanıcı adı",
            )
            FocusableTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                },
                label = "Şifre",
                isPassword = true,
                keyboardType = KeyboardType.Password,
            )

            error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Button(
                onClick = {
                    val credentials = XtreamCredentials(
                        serverUrl = serverUrl.trim(),
                        username = username.trim(),
                        password = password,
                    )
                    if (!credentials.isComplete) {
                        error = "Tüm alanları doldurun."
                        return@Button
                    }
                    scope.launch {
                        saving = true
                        repository.saveCredentials(credentials)
                        saving = false
                        onLoginSuccess()
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (saving) "Kaydediliyor…" else "Kaydet ve kanalları yükle")
            }

            Text(
                text = "Mock mod aktif — gerçek Xtream API sonra bağlanacak.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            )
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        firstField.requestFocus()
    }
}
