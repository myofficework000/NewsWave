package com.example.newswithcleancode.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.newswithcleancode.R
import com.example.newswithcleancode.model.News
import com.example.newswithcleancode.ui.theme.Calisto
import com.example.newswithcleancode.ui.theme.RockWell
import com.example.newswithcleancode.utils.extractDate

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun NewsBrief(data: News) {
    val context = LocalContext.current
    val articleUri = Uri.parse(data.url.trim()).takeIf {
        it.isHierarchical && (it.scheme.equals("https", ignoreCase = true) ||
            it.scheme.equals("http", ignoreCase = true)) && !it.host.isNullOrBlank()
    }
    val openArticleLabel = stringResource(R.string.open_article)
    val browserUnavailable = stringResource(R.string.browser_unavailable)
    val articleModifier = if (articleUri != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = openArticleLabel) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, articleUri))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, browserUnavailable, Toast.LENGTH_SHORT).show()
            }
        }
    } else Modifier

    ConstraintLayout(Modifier.fillMaxWidth().then(articleModifier)) {
        val (img, content) = createRefs()

        val guide1 = createGuidelineFromStart(0.3f)

        GlideImage(
            model = data.image,
            contentDescription = "",
            modifier = Modifier
                .fillMaxWidth(0.25f)
                .constrainAs(img) {
                    linkTo(top = content.top, bottom = content.bottom)
                    linkTo(start = parent.start, end = guide1)
                    height = Dimension.fillToConstraints
                },
            contentScale = ContentScale.Crop
        ) {
            it.placeholder(R.drawable.baseline_more_horiz_24)
                .error(R.drawable.baseline_newspaper_24)
        }

        Column(
            Modifier.constrainAs(content) {
                linkTo(start = guide1, end = parent.end)
                width = Dimension.fillToConstraints
            },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                modifier = Modifier.padding(top = 8.dp, end = 4.dp),
                text = data.title,
                maxLines = 2,
                lineHeight = 18.sp,
                fontFamily = RockWell,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 6.dp, end = 4.dp),
                text = data.description ?: "",
                maxLines = 3,
                color = Black.copy(alpha = 0.7f),
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Calisto
            )
            Spacer(Modifier.height(1.dp))
            Text(
                modifier = Modifier.padding(top = 8.dp),
                text = data.published.extractDate(),
                lineHeight = 18.sp,
                fontSize = 15.sp,
                color = Color.Gray,
                fontFamily = Calisto
            )
            if (articleUri != null) {
                Text(
                    text = stringResource(R.string.read_full_article),
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    color = Color(0xFF165C9A),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}