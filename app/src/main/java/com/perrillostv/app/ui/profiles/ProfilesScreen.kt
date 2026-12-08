package com.perrillostv.app.ui.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.perrillostv.app.R
import com.perrillostv.app.core.ServiceLocator
import com.perrillostv.app.data.model.Profile
import com.perrillostv.app.ui.components.AppLogo
import com.perrillostv.app.ui.components.ConfirmDialog
import com.perrillostv.app.ui.components.FocusableCard
import com.perrillostv.app.ui.components.ProfileAvatar
import com.perrillostv.app.ui.theme.Amber
import com.perrillostv.app.ui.theme.AvatarPalette
import com.perrillostv.app.ui.theme.Coral

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilesScreen() {
    val viewModel: ProfilesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ProfilesViewModel(ServiceLocator.preferences, ServiceLocator.xtream)
            }
        }
    )
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()

    var showEditor by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<Profile?>(null) }
    var deleteTarget by remember { mutableStateOf<Profile?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        AppLogo(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(22.dp)
        )

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 90.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.profiles_title),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.profiles_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(30.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                profiles.forEach { profile ->
                    ProfileTile(
                        profile = profile,
                        onSelect = { viewModel.select(profile) },
                        onEdit = {
                            editorTarget = profile
                            showEditor = true
                        },
                        onDelete = { deleteTarget = profile }
                    )
                }
                if (profiles.size < 3) {
                    AddProfileTile(
                        onClick = {
                            editorTarget = null
                            showEditor = true
                        }
                    )
                }
            }

            if (profiles.size >= 3) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.profile_limit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(26.dp))
            TextButton(onClick = { confirmLogout = true }) {
                Text(
                    text = stringResource(R.string.settings_logout),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showEditor) {
        ProfileEditorDialog(
            initial = editorTarget,
            onDismiss = {
                showEditor = false
                editorTarget = null
            },
            onSave = { profile ->
                viewModel.save(profile)
                showEditor = false
                editorTarget = null
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(R.string.profile_delete_confirm),
            confirmLabel = stringResource(R.string.action_delete),
            onDismiss = { deleteTarget = null },
            onConfirm = {
                viewModel.delete(target)
                deleteTarget = null
            }
        )
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = stringResource(R.string.settings_logout),
            message = stringResource(R.string.settings_logout_confirm),
            confirmLabel = stringResource(R.string.settings_logout),
            onDismiss = { confirmLogout = false },
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
            }
        )
    }
}

@Composable
private fun ProfileTile(
    profile: Profile,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier.width(164.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FocusableCard(
            onClick = onSelect,
            modifier = Modifier.size(136.dp),
            shape = CircleShape,
            focusedScale = 1.07f
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ProfileAvatar(
                    name = profile.name,
                    avatarIndex = profile.avatarIndex,
                    size = 136.dp,
                    kids = profile.kids
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = profile.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (profile.kids) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Amber,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.kids_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = Amber
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniIconButton(
                icon = Icons.Rounded.Edit,
                contentDescription = stringResource(R.string.profile_edit),
                onClick = onEdit
            )
            MiniIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = stringResource(R.string.action_delete),
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun AddProfileTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(164.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FocusableCard(
            onClick = onClick,
            modifier = Modifier.size(136.dp),
            shape = CircleShape,
            focusedScale = 1.07f
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.profile_add),
                    tint = Coral,
                    modifier = Modifier.size(46.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.profile_add),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun MiniIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    FocusableCard(
        onClick = onClick,
        modifier = Modifier.size(36.dp),
        shape = CircleShape,
        focusedScale = 1.16f
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileEditorDialog(
    initial: Profile?,
    onDismiss: () -> Unit,
    onSave: (Profile) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var avatarIndex by remember(initial) { mutableIntStateOf(initial?.avatarIndex ?: 0) }
    var kids by remember(initial) { mutableStateOf(initial?.kids ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (initial == null) R.string.profile_new else R.string.profile_edit
                )
            )
        },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileAvatar(
                        name = name,
                        avatarIndex = avatarIndex,
                        size = 62.dp,
                        kids = kids
                    )
                    Spacer(Modifier.width(14.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(20) },
                        label = { Text(stringResource(R.string.profile_name)) },
                        placeholder = { Text(stringResource(R.string.profile_name_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.profile_color),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AvatarPalette.indices.forEach { index ->
                        ColorDot(
                            index = index,
                            selected = avatarIndex == index,
                            onClick = { avatarIndex = index }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_kids),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(R.string.profile_kids_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = kids, onCheckedChange = { kids = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val base = initial ?: Profile()
                    onSave(
                        base.copy(
                            name = name.trim(),
                            avatarIndex = avatarIndex,
                            kids = kids
                        )
                    )
                }
            ) {
                Text(stringResource(R.string.profile_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ColorDot(index: Int, selected: Boolean, onClick: () -> Unit) {
    val (start, end) = AvatarPalette[index]
    FocusableCard(
        onClick = onClick,
        modifier = Modifier.size(42.dp),
        shape = CircleShape,
        focusedScale = 1.14f
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(start, end)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}
