package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter

private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val validPeriodText = formatValidPeriod(pass)
    val entriesLimitText = formatEntriesLimit(pass.maxEntries)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            val organization = pass.visitor.organization
            if (!organization.isNullOrBlank()) {
                Text(
                    text = organization,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }
            Text(
                text = validPeriodText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )
            Text(
                text = entriesLimitText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

private fun formatValidPeriod(pass: PassDetails): String {
    val from = pass.validFrom
    val to = pass.validTo
    return if (from.toLocalDate() == to.toLocalDate()) {
        "Действует ${from.format(DATE_FORMATTER)}, ${from.format(TIME_FORMATTER)}–${to.format(TIME_FORMATTER)}"
    } else {
        "Действует с ${from.format(DATE_TIME_FORMATTER)} по ${to.format(DATE_TIME_FORMATTER)}"
    }
}

private fun formatEntriesLimit(maxEntries: Int): String {
    if (maxEntries == 1) return "Разовый пропуск"
    return "Лимит: $maxEntries ${entriesWordForm(maxEntries)}"
}

private fun entriesWordForm(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        mod10 == 1 && mod100 != 11 -> "проход"
        mod10 in 2..4 && mod100 !in 12..14 -> "прохода"
        else -> "проходов"
    }
}
