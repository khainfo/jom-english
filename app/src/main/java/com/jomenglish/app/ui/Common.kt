package com.jomenglish.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jomenglish.app.R

/** Full-screen page with safe padding for status and nav bars. */
@Composable
fun Page(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.background, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = color) {
        Column(
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            content = content,
        )
    }
}

/**
 * Pictures that phones from before about 2021 may not have, such as the kite and the chair
 * (made by tools/emoji-font). Anything not in it is drawn with the phone's own emoji.
 */
private val PictureFont = FontFamily(Font(R.font.newer_emoji))

/**
 * The font for [pic]. Families stay with the phone, which draws them in colour (every
 * Android has them); the picture font would split them, as it has only some of their parts.
 */
fun pictureFont(pic: String): FontFamily? =
    if ("\u200d👧" in pic || "\u200d👦" in pic) null else PictureFont

@Composable
fun Emoji(text: String, size: Int = 64, modifier: Modifier = Modifier) {
    Text(text, fontSize = size.sp, modifier = modifier, textAlign = TextAlign.Center, lineHeight = (size * 1.15).sp,
        fontFamily = pictureFont(text))
}

@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
}

/**
 * The bottom row of a lesson page: a small Back button and the big Next button.
 * [onBack] is null on the very first page, where Back is greyed out.
 */
@Composable
fun NavButtons(next: String, onBack: (() -> Unit)?, nextEnabled: Boolean = true, onNext: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = { onBack?.invoke() },
            enabled = onBack != null,
            modifier = Modifier.height(48.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
        ) { Text("◀ Back", fontSize = 16.sp, maxLines = 1) }
        BigButton(next, Modifier.weight(1f), enabled = nextEnabled, onClick = onNext)
    }
}

/** [text] with the characters in [lit] on a yellow background, as they are heard. */
@Composable
fun LitText(text: String, lit: IntRange?, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            append(text)
            if (lit != null && lit.last < text.length) {
                addStyle(SpanStyle(background = JomColors.Yellow), lit.first, lit.last + 1)
            }
        },
        style = style,
        modifier = modifier,
        textAlign = TextAlign.Center,
    )
}

/** [LitText] with letters small enough that no word breaks in the middle ("Wednesda-y"). */
@Composable
fun FittedLitText(text: String, lit: IntRange?, style: TextStyle, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val widest = text.split(" ").maxOf { measurer.measure(it, style, softWrap = false).size.width }
        // A little under the full width, so rounding never pushes the last letter out.
        val scale = minOf(1f, constraints.maxWidth * 0.98f / widest)
        LitText(text, lit, style.copy(fontSize = style.fontSize * scale))
    }
}

/**
 * A white letter tile that turns yellow with a green edge while its sound plays.
 * After the child has said it, [said] is true (green) or false (orange, try again).
 */
@Composable
fun LetterTile(
    letter: String, lit: Boolean, size: Dp, fontSize: TextUnit, corner: Dp, said: Boolean? = null, onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(Color.White)   // under the see-through colours, on any page colour
            .background(when {
                lit -> JomColors.Yellow
                said == true -> JomColors.Green.copy(alpha = 0.2f)
                said == false -> JomColors.Orange.copy(alpha = 0.45f)
                else -> Color.White
            })
            .border(4.dp, when {
                lit || said == true -> JomColors.Green
                said == false -> JomColors.Orange
                else -> Color(0xFFDDDDDD)
            }, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(letter, fontSize = fontSize, fontWeight = FontWeight.Bold) }
}

/** How many pictures a string shows: "🛏️🛏️" is 2, and joined emoji such as "🧑‍🍳" are 1. */
private fun pictureCount(pic: String): Int {
    val it = android.icu.text.BreakIterator.getCharacterInstance()
    it.setText(pic)
    var n = 0
    while (it.next() != android.icu.text.BreakIterator.DONE) n++
    return n
}

/** A word's picture, sized to fit a square of [size]. */
@Composable
fun FittedPic(pic: String, size: Dp) {
    // Days have no emoji, so they show the short Malay calendar name ("Isn"), a little smaller to fit.
    // Two or more emoji ("beds") are smaller too, so neither is cut off.
    val scale = if (pic.first().isLetter()) 0.38f else if (pictureCount(pic) > 1) 0.36f else 0.5f
    Emoji(pic, size = (size.value * scale).toInt())
}

/** A picture of up to [size], made smaller when several ("🦆🦆🦆🦆") would not fit in one row. */
@Composable
fun RowEmoji(pic: String, size: Int, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val wide = measurer.measure(pic, TextStyle(fontSize = size.sp, fontFamily = pictureFont(pic)), softWrap = false).size.width
        Emoji(pic, (size * minOf(1f, constraints.maxWidth * 0.96f / wide)).toInt(), modifier)
    }
}

/** A tappable picture tile. [state]: null = neutral, true = right, false = wrong. */
@Composable
fun PicTile(
    pic: String,
    label: String?,
    modifier: Modifier = Modifier,
    state: Boolean? = null,
    size: Dp = 104.dp,
    onClick: () -> Unit,
) {
    val border = when (state) {
        true -> JomColors.Green
        false -> JomColors.Red
        null -> Color(0xFFDDDDDD)
    }
    Column(
        modifier
            .answerMotion(state)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(4.dp, border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            FittedPic(pic, size)
        }
        if (label != null) {
            // Long words ("basketball") get smaller letters, so they stay on one line inside the tile.
            FittedLitText(label, null, MaterialTheme.typography.titleLarge, Modifier.width(size))
        }
    }
}

@Composable
fun RoundIconButton(text: String, modifier: Modifier = Modifier, color: Color = JomColors.Yellow, onClick: () -> Unit) {
    Box(
        modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, fontSize = 26.sp) }
}

/**
 * The Malay helper: shows the instruction in Malay when the profile has it on,
 * otherwise a "BM" button reveals it (and reads it aloud if a Malay voice exists).
 */
@Composable
fun Instruction(en: String, ms: String, alwaysShowMalay: Boolean, showMalay: Boolean, onToggleMalay: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(en, style = MaterialTheme.typography.titleLarge)
            if (alwaysShowMalay || showMalay) {
                Text(ms, style = MaterialTheme.typography.bodyMedium, color = JomColors.Blue)
            }
        }
        if (!alwaysShowMalay) {
            Spacer(Modifier.size(8.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (showMalay) JomColors.Blue else JomColors.Soft)
                    .clickable(onClick = onToggleMalay)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("BM", color = if (showMalay) Color.White else JomColors.Blue, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun StarRow(stars: Int, max: Int = 3, size: Int = 40) {
    Row(horizontalArrangement = Arrangement.Center) {
        repeat(max) { i -> Text(if (i < stars) "⭐" else "☆", fontSize = size.sp) }
    }
}
