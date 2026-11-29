package org.thoughtcrime.securesms.util

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import org.signal.core.util.ThreadUtil
import org.signal.core.util.logging.Log
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * 100% on-device offline message translation using Google ML Kit.
 * Language models are downloaded once per language pair and executed completely locally.
 */
object OnDeviceTranslator {
  private val TAG = Log.tag(OnDeviceTranslator::class.java)

  data class TranslationEntry(
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String
  )

  private val cache = ConcurrentHashMap<Long, TranslationEntry>()

  @JvmStatic
  fun hasTranslation(messageId: Long): Boolean = cache.containsKey(messageId)

  @JvmStatic
  fun clearTranslation(messageId: Long) {
    cache.remove(messageId)
  }

  @JvmStatic
  fun getFormattedSuffix(messageId: Long): CharSequence? {
    val entry = cache[messageId] ?: return null
    val header = "Translated (${entry.sourceLang.uppercase(Locale.US)} → ${entry.targetLang.uppercase(Locale.US)})"
    val sb = SpannableStringBuilder()
    sb.append("\n\n")
    val headerStart = sb.length
    sb.append(header)
    sb.setSpan(StyleSpan(Typeface.ITALIC), headerStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.setSpan(RelativeSizeSpan(0.82f), headerStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.append("\n")
    sb.append(entry.translatedText)
    return sb
  }

  @JvmStatic
  fun translate(
    messageId: Long,
    rawText: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
  ) {
    val text = rawText.trim()
    if (text.isEmpty()) {
      ThreadUtil.runOnMain { onError("No text to translate") }
      return
    }

    val identifier = LanguageIdentification.getClient()
    identifier.identifyLanguage(text)
      .addOnSuccessListener { detectedTag ->
        identifier.close()
        val sourceLang = TranslateLanguage.fromLanguageTag(detectedTag)
        if (detectedTag == "und" || sourceLang == null) {
          ThreadUtil.runOnMain { onError("Could not detect message language") }
          return@addOnSuccessListener
        }

        val deviceTag = Locale.getDefault().language
        var targetLang = TranslateLanguage.fromLanguageTag(deviceTag) ?: TranslateLanguage.ENGLISH
        if (sourceLang == targetLang) {
          targetLang = if (targetLang == TranslateLanguage.ENGLISH) {
            ThreadUtil.runOnMain { onError("Message is already in your language") }
            return@addOnSuccessListener
          } else {
            TranslateLanguage.ENGLISH
          }
        }

        val options = TranslatorOptions.Builder()
          .setSourceLanguage(sourceLang)
          .setTargetLanguage(targetLang)
          .build()
        val translator = Translation.getClient(options)
        val conditions = DownloadConditions.Builder().build()

        translator.downloadModelIfNeeded(conditions)
          .addOnSuccessListener {
            translator.translate(text)
              .addOnSuccessListener { translated ->
                translator.close()
                cache[messageId] = TranslationEntry(translated, sourceLang, targetLang)
                ThreadUtil.runOnMain { onSuccess() }
              }
              .addOnFailureListener { err ->
                translator.close()
                Log.w(TAG, "On-device translate failed", err)
                ThreadUtil.runOnMain { onError("Translation failed: ${err.message ?: "unknown error"}") }
              }
          }
          .addOnFailureListener { err ->
            translator.close()
            Log.w(TAG, "Language model download failed", err)
            ThreadUtil.runOnMain { onError("Need internet once to download offline language pack") }
          }
      }
      .addOnFailureListener { err ->
        identifier.close()
        Log.w(TAG, "Language detection failed", err)
        ThreadUtil.runOnMain { onError("Language detection failed") }
      }
  }
}
