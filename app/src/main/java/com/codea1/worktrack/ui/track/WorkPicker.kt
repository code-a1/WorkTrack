package com.codea1.worktrack.ui.track

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.codea1.worktrack.R
import com.codea1.worktrack.data.Work

@Composable
fun WorkPicker(
    modifier: Modifier = Modifier,
    works: List<Work>,
    selectedWork: Work?,
    onWorkSelected: (Work?) -> Unit
) {
    LazyRow(
        modifier = modifier
    ) {
        items(works) { work ->
            InputChip(
                selected = if (selectedWork == null) false else selectedWork.id == work.id,
                onClick = {
                    if (selectedWork?.id == work.id) onWorkSelected(null) else onWorkSelected(
                        work
                    )
                },
                label = { Text(work.name) },
                leadingIcon = {
                    if (selectedWork == null || selectedWork.id != work.id) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(work.color))
                                .border(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    width = 2.dp
                                )
                                .size(18.dp)
                        ) {}
                    } else {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.selected_item)
                        )
                    }
                },
                modifier = Modifier
                    .padding(4.dp)
                    .animateItem(
                        fadeInSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                    )
            )
        }
    }
}