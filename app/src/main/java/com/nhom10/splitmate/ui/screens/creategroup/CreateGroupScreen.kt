package com.nhom10.splitmate.ui.screens.creategroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhom10.splitmate.R
import com.nhom10.splitmate.ui.components.MemberAvatar
import com.nhom10.splitmate.ui.components.splitMateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(onBack: () -> Unit, onCreated: (Long) -> Unit) {
    val viewModel = splitMateViewModel { CreateGroupViewModel(it.repository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val defaultName = stringResource(R.string.default_me_name)
    LaunchedEffect(Unit) { viewModel.loadMe(defaultName) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_create_group)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = { viewModel.save(onCreated) },
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth().imePadding().padding(16.dp),
            ) { Text(stringResource(R.string.action_create_group)) }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text(stringResource(R.string.label_group_name)) },
                    placeholder = { Text(stringResource(R.string.placeholder_group_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                OutlinedTextField(
                    value = state.description,
                    onValueChange = viewModel::onDescriptionChange,
                    label = { Text(stringResource(R.string.label_group_description)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Text(stringResource(R.string.label_members), style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = state.memberInput,
                        onValueChange = viewModel::onMemberInputChange,
                        label = { Text(stringResource(R.string.label_member_name)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { viewModel.addMember() }),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(onClick = { viewModel.addMember() }) {
                        Text(stringResource(R.string.action_add))
                    }
                }
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (state.myName.isNotEmpty()) {
                item {
                    ListItem(
                        leadingContent = { MemberAvatar(state.myName, 0) },
                        headlineContent = { Text(state.myName) },
                        supportingContent = { Text(stringResource(R.string.label_you)) },
                    )
                }
            }
            items(state.memberNames, key = { it }) { name ->
                ListItem(
                    leadingContent = { MemberAvatar(name, name.hashCode().toLong()) },
                    headlineContent = { Text(name) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.removeMember(name) }) {
                            Icon(Icons.Default.Close, stringResource(R.string.action_delete))
                        }
                    },
                )
            }
        }
    }
}
