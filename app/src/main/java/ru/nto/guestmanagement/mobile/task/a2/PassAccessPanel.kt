package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.TestIds
import ru.nto.guestmanagement.mobile.ui.statusColor

/** A2. Метка статуса и QR-код (или заглушка «QR-код недоступен»). */
@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val now = timeProvider.now()
    val status = calculatePassStatus(data.pass, data.scans, now)
    val statusText = statusLabel(status)
    val statusColorValue = statusColorResource(status)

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = statusText,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .background(
                        color = statusColorValue,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .statusColor(statusColorValue)
                    .testTag(TestIds.PASS_STATUS),
            )
            if (status == PassStatus.ACTIVE) {
                PassQr(content = data.pass.qrCode)
            } else {
                Text(
                    text = "QR-код недоступен",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag(TestIds.PASS_QR_HIDDEN),
                )
            }
        }
    }
}

private fun statusLabel(status: PassStatus): String = when (status) {
    PassStatus.ACTIVE -> "Активен"
    PassStatus.NOT_STARTED -> "Ещё не действует"
    PassStatus.EXPIRED -> "Истёк"
    PassStatus.EXHAUSTED -> "Лимит проходов исчерпан"
    PassStatus.BLOCKED -> "Заблокирован"
}

@Composable
private fun statusColorResource(status: PassStatus): Color = when (status) {
    PassStatus.ACTIVE -> colorResource(R.color.status_active)
    PassStatus.NOT_STARTED -> colorResource(R.color.status_not_started)
    PassStatus.EXPIRED -> colorResource(R.color.status_expired)
    PassStatus.EXHAUSTED -> colorResource(R.color.status_exhausted)
    PassStatus.BLOCKED -> colorResource(R.color.status_blocked)
}
