package com.perrillostv.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.perrillostv.app.R
import com.perrillostv.app.core.ServiceLocator
import com.perrillostv.app.ui.components.BrandButton
import com.perrillostv.app.ui.theme.Coral
import com.perrillostv.app.ui.theme.Cream
import com.perrillostv.app.ui.theme.Ink
import com.perrillostv.app.ui.theme.Midnight
import com.perrillostv.app.ui.theme.Teal

@Composable
fun LoginScreen() {
    val viewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                AuthViewModel(ServiceLocator.xtream, ServiceLocator.preferences)
            }
        }
    )

    var server by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var listName by rememberSaveable { mutableStateOf("") }

    val state = viewModel.state
    val errorText = when (state.error) {
        AuthError.FIELDS -> stringResource(R.string.login_error_fields)
        AuthError.CREDENTIALS -> stringResource(R.string.login_error_credentials)
        null -> null
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Midnight, Ink)))
    ) {
        Box(
            Modifier
                .size(520.dp)
                .offset(x = (-160).dp, y = (-180).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Coral.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
        )
        Box(
            Modifier
                .size(460.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 120.dp, y = 160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Teal.copy(alpha = 0.2f), Color.Transparent)
                    )
                )
        )

        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val horizontal = maxWidth > 820.dp
            if (horizontal) {
                Row(Modifier.fillMaxSize()) {
                    BrandPanel(Modifier.weight(1.15f).fillMaxHeight())
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoginForm(
                            server = server,
                            onServerChange = { server = it },
                            username = username,
                            onUsernameChange = { username = it },
                            password = password,
                            onPasswordChange = { password = it },
                            listName = listName,
                            onListNameChange = { listName = it },
                            loading = state.loading,
                            error = errorText,
                            internalScroll = true,
                            onConnect = { viewModel.login(server, username, password, listName) },
                            modifier = Modifier.widthIn(max = 520.dp)
                        )
                    }
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompactBrandHeader(Modifier.padding(vertical = 18.dp))
                    LoginForm(
                        server = server,
                        onServerChange = { server = it },
                        username = username,
                        onUsernameChange = { username = it },
                        password = password,
                        onPasswordChange = { password = it },
                        listName = listName,
                        onListNameChange = { listName = it },
                        loading = state.loading,
                        error = errorText,
                        internalScroll = false,
                        onConnect = { viewModel.login(server, username, password, listName) },
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun BrandPanel(modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.tv_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Midnight.copy(alpha = 0.55f), Midnight)
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Midnight.copy(alpha = 0.4f), Color.Transparent, Midnight.copy(alpha = 0.95f))
                    )
                )
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(38.dp)
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Cream,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.brand_tagline),
                color = Cream.copy(alpha = 0.72f),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun CompactBrandHeader(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Perrillos",
                color = Cream,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.size(6.dp))
            Box(
                Modifier
                    .background(Teal, RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text("TV", color = Midnight, fontWeight = FontWeight.Black)
            }
        }
        Text(
            text = stringResource(R.string.brand_tagline),
            color = Cream.copy(alpha = 0.65f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun LoginForm(
    server: String,
    onServerChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    listName: String,
    onListNameChange: (String) -> Unit,
    loading: Boolean,
    error: String?,
    internalScroll: Boolean,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF19172B)
    ) {
        val columnModifier = if (internalScroll) {
            Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(28.dp)
        } else {
            Modifier.padding(24.dp)
        }
        Column(columnModifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Cream
            )
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Cream.copy(alpha = 0.65f)
            )
            Spacer(Modifier.height(4.dp))

            LoginField(
                value = server,
                onValueChange = onServerChange,
                label = stringResource(R.string.login_server),
                placeholder = stringResource(R.string.login_server_hint),
                keyboardType = KeyboardType.Uri
            )
            LoginField(
                value = username,
                onValueChange = onUsernameChange,
                label = stringResource(R.string.login_user),
                keyboardType = KeyboardType.Text
            )
            LoginField(
                value = password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.login_pass),
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
            LoginField(
                value = listName,
                onValueChange = onListNameChange,
                label = stringResource(R.string.login_list_name),
                placeholder = stringResource(R.string.login_list_name_hint),
                keyboardType = KeyboardType.Text
            )

            if (error != null) {
                Text(
                    text = error,
                    color = Color(0xFFFF8A80),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(2.dp))
            BrandButton(
                text = stringResource(R.string.login_button),
                modifier = Modifier.fillMaxWidth(),
                onClick = onConnect
            )
            if (loading) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Coral,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.login_validating),
                        color = Cream.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text(
                text = stringResource(R.string.login_secure),
                color = Cream.copy(alpha = 0.45f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream,
            unfocusedTextColor = Cream,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = Coral,
            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
            focusedLabelColor = Coral,
            unfocusedLabelColor = Cream.copy(alpha = 0.6f),
            focusedPlaceholderColor = Cream.copy(alpha = 0.35f),
            unfocusedPlaceholderColor = Cream.copy(alpha = 0.35f),
            cursorColor = Coral
        ),
        modifier = modifier.fillMaxWidth()
    )
}
