package com.example.ballighandroidapp.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.helpers.LocaleHelper
import com.example.ballighandroidapp.ui.theme.Primary

@Composable
fun LanguageSwitcherRow() {
    val context = LocalContext.current
    val currentLang = LocaleHelper.getPersistedLanguage(context)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = Primary.copy(alpha = 0.08f)
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.padding(10.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = stringResource(id = R.string.settings_app_language),
            modifier = Modifier.weight(1f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0F172A)
        )

        Surface(
            modifier = Modifier.height(32.dp),
            shape = RoundedCornerShape(16.dp),
            color = Primary.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Arabic Option
                Text(
                    text = stringResource(id = R.string.settings_lang_arabic),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (currentLang == "ar") Primary else Color.Transparent)
                        .clickable {
                            if (currentLang != "ar") {
                                LocaleHelper.setLanguage(context, "ar")
                                (context as? Activity)?.recreate()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    color = if (currentLang == "ar") Color.White else Color.Gray
                )

                // English Option
                Text(
                    text = stringResource(id = R.string.settings_lang_english),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (currentLang == "en") Primary else Color.Transparent)
                        .clickable {
                            if (currentLang != "en") {
                                LocaleHelper.setLanguage(context, "en")
                                (context as? Activity)?.recreate()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    color = if (currentLang == "en") Color.White else Color.Gray
                )
            }
        }
    }
}
