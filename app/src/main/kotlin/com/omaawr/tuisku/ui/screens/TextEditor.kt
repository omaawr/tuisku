/*
 * Tuisku, a silly notes app
 * Copyright (c) 2026 Omar
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.omaawr.tuisku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omaawr.tuisku.R
import com.omaawr.tuisku.components.ShareFile
import com.omaawr.tuisku.ui.viewmodels.TextEditorUiState
import com.omaawr.tuisku.ui.viewmodels.TextEditorViewModel
import com.omaawr.tuisku.widget.AppWidget
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

/**
 * Text editor page
 *
 * @param modifier - Modifier for the page (usually unused aswell)
 * @param path - File path used to read decrypted content
 * @param onBack - Upon navigating back (obviously)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TextEditor(
    modifier: Modifier = Modifier,
    path: String,
    onBack: () -> Unit
) {
    val viewModel: TextEditorViewModel = koinViewModel()
    val uiState = viewModel.uiState
    val bytes = File(path).readBytes()
    val decryptedData = viewModel.decrypt(bytes).collectAsStateWithLifecycle(initialValue = null)
    val useAutoSave = viewModel.useAutoSave.collectAsStateWithLifecycle(initialValue = false)
    val notesWidgetsListIsNotEmpty = viewModel.notesWidgetsList.collectAsStateWithLifecycle(initialValue = emptyList()).value.isNotEmpty()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    val textFieldState = rememberTextFieldState()
    val shareFile = remember { mutableStateOf(false) }
    val saved = remember { mutableStateOf(false) }
    val lastSaved = remember { mutableStateOf("") }

    if (shareFile.value) {
        ShareFile(textFieldState.text.toString())

        shareFile.value = false
    }

    when {
        decryptedData.value !== null -> {
            LaunchedEffect(Unit) {
                lastSaved.value = decryptedData.value!!
                textFieldState.setTextAndPlaceCursorAtEnd(decryptedData.value!!)
            }

            uiState.loading = false
            uiState.loaded = true
        }

        decryptedData.value == null -> {
            uiState.loading = true
        }
    }

    if (useAutoSave.value) {
        LaunchedEffect(key1 = textFieldState.text) {
            val text = textFieldState.text.toString()

            // opening a note fills the field, which shouldn't count as an edit
            if (text == lastSaved.value) {
                saved.value = true
                return@LaunchedEffect
            }

            if (saved.value) saved.value = false

            delay(800L.milliseconds)
            viewModel.encrypt(text, path)
            if (notesWidgetsListIsNotEmpty) AppWidget().updateAll(ctx)

            lastSaved.value = text
            saved.value = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.go_back)
                        )
                    }
                },
                actions = {
                    if (!uiState.loading) {
                        IconButton(
                            onClick = {
                                viewModel.encrypt(textFieldState.text.toString(), path)
                                if (notesWidgetsListIsNotEmpty) {
                                    scope.launch {
                                        AppWidget().updateAll(ctx)
                                    }
                                }

                                if (useAutoSave.value) saved.value = true
                            },
                            enabled = !saved.value
                        ) {
                            Icon(
                                painter = if (useAutoSave.value) {
                                    painterResource(R.drawable.ic_auto_save)
                                } else {
                                    painterResource(R.drawable.ic_save)
                                },
                                contentDescription = stringResource(R.string.save_note)
                            )
                        }

                        IconButton(onClick = {
                            shareFile.value = true
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = stringResource(R.string.share_note)
                            )
                        }
                    }
                },
            )
        }
    ) { innerPadding ->
        Content(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .fillMaxSize(),
            textFieldState = textFieldState,
            uiState = uiState
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Content(
    modifier: Modifier,
    textFieldState: TextFieldState,
    uiState: TextEditorUiState
) {
    LazyColumn(
        modifier = modifier
    ) {
        when {
            uiState.loading -> {
                item(key = "LOADING_INDICATOR") {
                    Column(
                        modifier = Modifier.fillParentMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ContainedLoadingIndicator()
                    }
                }
            }

            uiState.loaded -> {
                item(key = "TEXT_FIELD") {
                    TextField(
                        modifier = Modifier.fillParentMaxSize(),
                        placeholder = {
                            Text(stringResource(R.string.type_here))
                        },
                        state = textFieldState,
                        colors = TextFieldDefaults.colors(
                            // i should probably do something about this
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            errorContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}