/*
 * Tuisku, a silly notes app
 * Copyright (c) 2026 Omar
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.omaawr.tuisku.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.omaawr.tuisku.R

/**
 * Note card
 *
 * @param onClick - Upon clicking the note
 * @param onLongClick - Upon holding the note (which would cause the bottom sheet to spawn)
 * @param filename - Note filename
 * @param date - The note's last modified date
 */
@Composable
fun Note(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    filename: String,
    date: String,
    index: Int,
    count: Int
) {
    val listItemColors = ListItemDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        trailingContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    ListItem(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        onLongClick = onLongClick,
        colors = listItemColors,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        content = {
            if (filename != stringResource(R.string.untitled_note_name)) {
                Text(
                    text = filename,
                    fontSize = 18.sp
                )
            } else {
                Text(
                    text = stringResource(R.string.untitled_note_name) + " - " + stringResource(
                        R.string.note_last_modified_on_date,
                        date
                    ),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        },
        supportingContent = if (filename != stringResource(R.string.untitled_note_name)) {
            {
                Text(
                    text =
                        stringResource(
                            R.string.note_last_modified_on_date,
                            date
                        ),
                    fontSize = 12.sp
                )
            }
        } else {
            null
        }
    )
}