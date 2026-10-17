package com.saltech.urdocs.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.util.Base64
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.saltech.urdocs.ml.BackgroundHelper
import com.saltech.urdocs.ml.FaceCropHelper
import com.saltech.urdocs.util.SecureScreen
import com.saltech.urdocs.ui.templates.saveBitmapToGallery
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONTokener
import java.io.ByteArrayOutputStream
import java.io.File

// ---- Draft persistence: para hindi mawala ang edits pag na-recreate ang screen ----

private fun draftFile(context: android.content.Context, htmlFileName: String): File {
    val dir = File(context.filesDir, "draft_templates")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, htmlFileName)
}

private fun loadDraftHtml(context: android.content.Context, htmlFileName: String): String? {
    val f = draftFile(context, htmlFileName)
    return if (f.exists()) {
        try { f.readText() } catch (e: Exception) { null }
    } else null
}

private fun saveDraftHtml(context: android.content.Context, htmlFileName: String, html: String) {
    if (html.isBlank()) return
    try {
        draftFile(context, htmlFileName).writeText(html)
    } catch (e: Exception) { }
}

private suspend fun getFullHtml(webView: WebView): String =
    suspendCancellableCoroutine { cont ->
        webView.evaluateJavascript("document.documentElement.outerHTML") { result ->
            val html = try {
                JSONTokener(result ?: "\"\"").nextValue() as? String ?: ""
            } catch (e: Exception) {
                ""
            }
            if (cont.isActive) cont.resume(html) { }
        }
    }

// ---- Auto-fit zoom: kinukuha totoong laki ng content (lapad at taas) pag natapos
// mag-load, tapos kinukumpyut yung tamang zoom % para kumasya sa screen nang walang
// scroll -- kahit maikli (Template 02) o mahaba (7+ sections) ang laman. Manual
// pinch zoom pa rin gumagana pagkatapos ng auto-fit. ----

private suspend fun autoFitZoom(webView: WebView) {
    if (webView.width <= 0 || webView.height <= 0) return
    // Fixed-width viewport meta (hal. width=794): na-fit na ng WebView natively, huwag nang mag-CSS zoom
    val fixedViewport = suspendCancellableCoroutine<Boolean> { cont ->
        webView.evaluateJavascript("""(function(){var m=document.querySelector('meta[name=viewport]');return (m&&/width=\d+/.test(m.content))?'1':'0';})()""") { r ->
            if (cont.isActive) cont.resume(r?.contains("1") == true) { }
        }
    }
    if (fixedViewport) return
    val js = "JSON.stringify({w: document.body.scrollWidth, h: document.body.scrollHeight})"
    val dims = suspendCancellableCoroutine<Pair<Float, Float>> { cont ->
        webView.evaluateJavascript(js) { result ->
            try {
                val clean = result?.replace("\\", "")?.trim('"') ?: "{}"
                val w = Regex(""""w":([0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                val h = Regex(""""h":([0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                if (cont.isActive) cont.resume(Pair(w, h)) { }
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(Pair(0f, 0f)) { }
            }
        }
    }
    val (contentW, contentH) = dims
    if (contentW <= 0f || contentH <= 0f) return

    val density = webView.resources.displayMetrics.density
    val viewWidthCss = webView.width / density
    val viewHeightCss = webView.height / density
    val scaleW = viewWidthCss / contentW
    val scaleH = viewHeightCss / contentH
    // fit both width AND height -- kunin yung mas maliit para walang lalagpas sa screen
    val targetScale = minOf(scaleW, scaleH, 1.0f).coerceAtLeast(0.1f)

    val zoomJs = """
        (function(){
          document.body.style.zoom = '$targetScale';
          document.body.style.display = 'flex';
          document.body.style.justifyContent = 'center';
          document.body.style.minHeight = '100vh';
        })();
    """.trimIndent()
    suspendCancellableCoroutine<Unit> { cont ->
        webView.evaluateJavascript(zoomJs) { if (cont.isActive) cont.resume(Unit) { } }
    }
}

private suspend fun fitTextOneLine(webView: WebView): Unit =
    suspendCancellableCoroutine { cont ->
        val js = """
            (function(){
              var MIN = 0.7;
              var els = document.querySelectorAll('body *');
              for (var i=0; i<els.length; i++){
                var el = els[i];
                var tag = el.tagName;
                if (tag==='SCRIPT'||tag==='STYLE'||tag==='LI') continue;
                if (el.children.length > 0) continue;
                if (!el.textContent || !el.textContent.trim()) continue;
                if (el.hasAttribute('data-fit')) {
                  el.style.fontSize = el.getAttribute('data-ofs');
                  el.style.whiteSpace = el.getAttribute('data-ows');
                  el.removeAttribute('data-fit');
                }
                var cs = window.getComputedStyle(el);
                if (cs.display === 'inline') continue;
                var fs = parseFloat(cs.fontSize);
                var lh = parseFloat(cs.lineHeight);
                if (isNaN(lh)) lh = fs * 1.25;
                if (el.clientHeight < lh * 1.5) continue;
                var ofs = el.style.fontSize;
                var ows = el.style.whiteSpace;
                var w0 = el.getBoundingClientRect().width;
                el.style.whiteSpace = 'nowrap';
                var tw = Math.max(el.scrollWidth, el.getBoundingClientRect().width);
                var ratio = w0 / tw;
                if (ratio >= MIN) {
                  el.setAttribute('data-ofs', ofs);
                  el.setAttribute('data-ows', ows);
                  el.setAttribute('data-fit', '1');
                  if (ratio < 1) el.style.fontSize = (fs * ratio * 0.98) + 'px';
                } else {
                  el.style.whiteSpace = ows;
                }
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
            if (cont.isActive) cont.resume(Unit) { }
        }
    }

private suspend fun centerPage(webView: WebView): Unit =
    suspendCancellableCoroutine { cont ->
        val js = """
            (function(){
              document.body.style.display='flex';
              document.body.style.justifyContent='center';
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
            if (cont.isActive) cont.resume(Unit) { }
        }
    }

private suspend fun shrinkOverflowingText(webView: WebView): Unit =
    suspendCancellableCoroutine { cont ->
        // Generic fix: kahit anong text element (pangalan, title, atbp) na lumalampas
        // sa lapad ng container niya (overflow horizontally) ay awtomatikong lilitaw
        // ang font-size hanggang kumasya -- gumagana sa lahat ng 150 templates nang
        // hindi na kailangang i-edit isa-isa.
        val js = """
            (function(){
              var all = document.querySelectorAll('h1,h2,h3,.name,.title,.header,.job-title,div,span,p');
              for (var i=0; i<all.length; i++){
                var el = all[i];
                var cs = window.getComputedStyle(el);
                if (cs.whiteSpace === 'nowrap' || el.scrollWidth > el.clientWidth + 2) {
                  var tries = 0;
                  var size = parseFloat(cs.fontSize);
                  while (el.scrollWidth > el.clientWidth + 2 && tries < 30 && size > 6) {
                    size = size * 0.94;
                    el.style.setProperty('font-size', size + 'px', 'important');
                    tries++;
                  }
                }
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
            if (cont.isActive) cont.resume(Unit) { }
        }
    }

private suspend fun neutralizeViewportHeight(webView: WebView): Unit =
    suspendCancellableCoroutine { cont ->
        // Gumagamit ng computed style (hindi CSSOM/stylesheet scan) kaya gumagana
        // kahit external .css file ang pinagmulan ng vh rule (na minsan naka-block
        // ng WebView security policy sa file:// URLs).
        val js = """
            (function(){
              var vh = window.innerHeight;
              var all = document.querySelectorAll('*');
              for (var i=0; i<all.length; i++){
                var el = all[i];
                var cs = window.getComputedStyle(el);
                var mh = parseFloat(cs.minHeight);
                var h = parseFloat(cs.height);
                if (mh && mh >= vh * 0.85) { el.style.setProperty('min-height','auto','important'); }
                if (h && h >= vh * 0.85 && cs.position !== 'fixed') { el.style.setProperty('height','auto','important'); }
              }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
            if (cont.isActive) cont.resume(Unit) { }
        }
    }

private suspend fun getDocumentHeightPx(webView: WebView, density: Float): Int =
    suspendCancellableCoroutine { cont ->
        webView.evaluateJavascript("document.body.scrollHeight.toString()") { result ->
            val cssHeight = result?.replace("\"", "")?.toFloatOrNull() ?: 0f
            if (cont.isActive) cont.resume((cssHeight * density).toInt()) { }
        }
    }

private data class ContentBox(val left: Int, val top: Int, val width: Int, val height: Int)

private suspend fun getContentBox(webView: WebView, density: Float): ContentBox =
    suspendCancellableCoroutine { cont ->
        val js = """
            (function(){
              var el = document.querySelector('.page') || document.body.firstElementChild || document.body;
              var r = el.getBoundingClientRect();
              return JSON.stringify({l:r.left, t:r.top, w:r.width, h:r.height});
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) { result ->
            try {
                val clean = result?.replace("\\", "")?.trim('"') ?: "{}"
                val l = Regex(""""l":([\-0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                val t = Regex(""""t":([\-0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                val w = Regex(""""w":([\-0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                val h = Regex(""""h":([\-0-9.]+)""").find(clean)?.groupValues?.get(1)?.toFloatOrNull() ?: 0f
                val box = ContentBox(
                    left = (l * density).toInt().coerceAtLeast(0),
                    top = (t * density).toInt().coerceAtLeast(0),
                    width = (w * density).toInt().coerceAtLeast(1),
                    height = (h * density).toInt().coerceAtLeast(1)
                )
                if (cont.isActive) cont.resume(box) { }
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(ContentBox(0, 0, webView.width, webView.height)) { }
            }
        }
    }

private suspend fun setZoom(webView: WebView, zoom: Float): Unit =
    suspendCancellableCoroutine { cont ->
        val js = "document.body.style.zoom = '" + zoom + "';"
        webView.evaluateJavascript(js) {
            if (cont.isActive) cont.resume(Unit) { }
        }
    }

private suspend fun captureFullWebView(webView: WebView, density: Float): Bitmap {
    val originalHeight = webView.height
    val originalLayerType = webView.layerType

    webView.setBackgroundColor(android.graphics.Color.WHITE)
    neutralizeViewportHeight(webView)
    shrinkOverflowingText(webView)
    delay(50)
    val rawHeight = getDocumentHeightPx(webView, density).coerceAtLeast(1)

    val targetHeight = (webView.width.toFloat() * webView.height / webView.width).toInt().coerceAtLeast(1)
    var docHeight = rawHeight
    if (rawHeight > targetHeight) {
        val zoom = targetHeight.toFloat() / rawHeight.toFloat()
        setZoom(webView, zoom)
        delay(80)
        docHeight = getDocumentHeightPx(webView, density).coerceAtLeast(1)
    }

    webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
    webView.measure(
        View.MeasureSpec.makeMeasureSpec(webView.width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(docHeight, View.MeasureSpec.EXACTLY)
    )
    webView.layout(0, 0, webView.width, docHeight)

    // give Chromium time to actually paint the newly expanded area
    delay(900)

    // 2x na resolution multiplier -- para kahit lumiit ang laman (zoom-fit), manatiling
    // sharp/malinaw ang text (hindi blurry) kapag na-scale papunta sa final output size.
    val renderScale = 2f
    val fullBmp = Bitmap.createBitmap(
        (webView.width * renderScale).toInt().coerceAtLeast(1),
        (docHeight * renderScale).toInt().coerceAtLeast(1),
        Bitmap.Config.ARGB_8888
    )
    val fullCanvas = Canvas(fullBmp)
    fullCanvas.drawColor(android.graphics.Color.WHITE)
    fullCanvas.scale(renderScale, renderScale)
    webView.draw(fullCanvas)

    // sukatin totoong content box (.page) at i-crop dun -- para mawala black/blank bars sa gilid
    val box = getContentBox(webView, density)
    val scaledLeft = (box.left * renderScale).toInt()
    val scaledTop = (box.top * renderScale).toInt()
    val scaledWidth = (box.width * renderScale).toInt().coerceAtLeast(1)
    val scaledHeight = (box.height * renderScale).toInt().coerceAtLeast(1)
    val cropWidth = scaledWidth.coerceAtMost(fullBmp.width - scaledLeft).coerceAtLeast(1)
    val cropHeight = scaledHeight.coerceAtMost(fullBmp.height - scaledTop).coerceAtLeast(1)
    val cropped = try {
        Bitmap.createBitmap(fullBmp, scaledLeft, scaledTop, cropWidth, cropHeight)
    } catch (e: Exception) {
        fullBmp
    }

    // restore
    webView.evaluateJavascript("document.body.style.zoom = '1';", null)
    webView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    webView.setLayerType(originalLayerType, null)
    webView.measure(
        View.MeasureSpec.makeMeasureSpec(webView.width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(originalHeight, View.MeasureSpec.EXACTLY)
    )
    webView.layout(0, 0, webView.width, originalHeight)

    return cropped
}

private fun shrinkToA4(source: Bitmap): Bitmap {
    val targetWidth = 1600
    val scale = targetWidth.toFloat() / source.width
    val targetHeight = (source.height * scale).toInt().coerceAtLeast(1)

    return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
}

@Composable
fun AiTemplateScreen(htmlFileName: String, onBack: () -> Unit = {}) {
    SecureScreen()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var topShift by remember { mutableStateOf(0f) }
    var showHint by remember { mutableStateOf(true) }
    var showUpgrade by remember { mutableStateOf(false) }
    var showPhotoTip by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(5000); showHint = false }

    // Igitna ang page (light templates lang) para pantay ang itim sa taas at baba
    fun recenter(view: WebView) {
        // Centering disabled — lahat top-aligned na kagaya ni Template 02
        topShift = 0f
    }

    fun fillFromAi(view: WebView) {
        val data = ResumeFillStore.takePending() ?: return
        isProcessing = true
        scope.launch {
            var ok = false
            try {
                val fieldsRaw = suspendCancellableCoroutine<String> { cont ->
                    view.evaluateJavascript(ResumeFill.READ_JS) { r ->
                        val s = try { JSONTokener(r).nextValue() as? String } catch (e: Exception) { null }
                        if (cont.isActive) cont.resume(s ?: "[]") { }
                    }
                }
                val map = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    ResumeFill.askFill(data, fieldsRaw)
                }
                if (map != null) {
                    suspendCancellableCoroutine<Unit> { cont ->
                        view.evaluateJavascript(ResumeFill.fillJs(map)) { if (cont.isActive) cont.resume(Unit) { } }
                    }
                    delay(200)
                    fitTextOneLine(view)
                    autoFitZoom(view)
                    ok = true
                }
            } catch (e: Exception) {
            } finally {
                isProcessing = false
                android.widget.Toast.makeText(
                    context,
                    if (ok) "Napunan na ni UR AI luv! I-edit mo na lang kung may mali." else "Hindi napunan ni UR AI, pwede mong i-type na lang.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Auto-save ng edits tuwing ilang segundo habang bukas ang screen -- para
    // hindi mawala ang mga na-type na content kapag na-recreate ang WebView
    // (bumalik sa screen, nag-rotate, na-kill ng system sa background, atbp.)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                try {
                    val input = context.contentResolver.openInputStream(uri)
                    val original = BitmapFactory.decodeStream(input)
                    input?.close()
                    if (original != null) {
                        val cropped = FaceCropHelper.cropTo2x2(original)
                        val whiteBg = BackgroundHelper.replaceWithWhiteBackground(cropped)
                        val stream = ByteArrayOutputStream()
                        whiteBg.compress(Bitmap.CompressFormat.PNG, 90, stream)
                        val base64 = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                        val js = """
                            (function(){
                              var el = document.querySelector('.avatar-circle, .photo-box, .photo-circle') || document.querySelector('.photo-slot, .photo-sq, .photo, .ph-placeholder');
                              if(el){
                                el.innerHTML = '';
                                el.style.backgroundImage = 'url(data:image/png;base64,$base64)';
                                el.style.backgroundSize = 'cover';
                                el.style.backgroundPosition = 'center';
                              }
                            })();
                        """.trimIndent()
                        webViewRef?.evaluateJavascript(js, null)
                    }
                } catch (e: Exception) {
                    // silently ignore for now
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
    PremiumWaveBackground(Modifier.fillMaxSize())
    Column(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth().graphicsLayer { translationY = topShift },
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            if (view != null) {
                                view.evaluateJavascript("""(function(){var p=document.querySelector('.page');if(p){var c=getComputedStyle(p).backgroundColor;if(c==='rgba(0, 0, 0, 0)'||c==='transparent'){p.style.setProperty('background','#fff','important');}}})();""", null)
                                if (htmlFileName == "resume_light_01.html" || htmlFileName.startsWith("ai_template_more_")) {
                                    view.evaluateJavascript("""(function(){var s=document.createElement('style');s.innerHTML='html,body{background:transparent!important}';document.head.appendChild(s);})();""", null)
                                }
                                recenter(view)
                                fillFromAi(view)
                                scope.launch {
                                    delay(250)
                                    fitTextOneLine(view)
                                    autoFitZoom(view)
                                    delay(400)
                                    autoFitZoom(view)
                                }
                            }
                        }
                        override fun onScaleChanged(view: WebView?, oldScale: Float, newScale: Float) {
                            if (view != null) recenter(view)
                        }
                    }
                    setOnTouchListener { _, ev -> if (ev.action == MotionEvent.ACTION_DOWN) showHint = false; false }
                    settings.javaScriptEnabled = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    loadUrl("file:///android_asset/templates/$htmlFileName")
                    webViewRef = this
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = { showPhotoTip = true },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1AB5A3))
            ) {
                Text(if (isProcessing) "\u23F3 Processing..." else "\u2B06 Upload")
            }
            Button(
                onClick = {
                    val wv = webViewRef
                    if (!ProStore.isUnlocked(context, htmlFileName.removeSuffix(".html"))) {
                        showUpgrade = true
                    } else if (wv != null && wv.width > 0 && !isDownloading) {
                        isDownloading = true
                        scope.launch {
                            try {
                                @Suppress("DEPRECATION")
                                val pageScale = wv.scale.takeIf { it > 0f } ?: context.resources.displayMetrics.density
                                val full = captureFullWebView(wv, pageScale)
                                val fitted = shrinkToA4(full)
                                saveBitmapToGallery(context, fitted, htmlFileName.removeSuffix(".html"))
                                fitTextOneLine(wv)
                                autoFitZoom(wv)
                            } finally {
                                isDownloading = false
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14161A))
            ) {
                Text(if (isDownloading) "\u23F3 Saving..." else "\u2B07 Download")
            }
        }
    }
    if (showHint) { PinchZoomHint(Modifier.align(Alignment.Center)) }
    if (showUpgrade) UpgradeDialog(templateKey = htmlFileName.removeSuffix(".html")) { showUpgrade = false }

    if (showPhotoTip) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPhotoTip = false },
            text = {
                androidx.compose.foundation.layout.Column(
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.Text(
                        "Gusto mo bang ayusin natin muna yang Image na e-upload mo palang or ok nayan?",
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    androidx.compose.material3.Text(
                        "Tap kalang dyan kung ano gusto mo kung ok naba or ayusin like change BG at clean face.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.OutlinedButton(onClick = {
                    showPhotoTip = false
                    val prompt = "Enhance this photo for a professional resume 2x2 ID: make the face clear and sharp, replace the background with plain white, keep my face and features exactly the same, no beauty filters."
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("prompt", prompt))
                    val url = "https://chatgpt.com/?q=" + android.net.Uri.encode(prompt)
                    try {
                        val tab = androidx.browser.customtabs.CustomTabsIntent.Builder().build()
                        tab.intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        tab.launchUrl(context, android.net.Uri.parse(url))
                    } catch (e: Exception) {
                        try {
                            val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(i)
                        } catch (e2: Exception) {}
                    }
                }) { androidx.compose.material3.Text("Ge? try natin") }
            },
            confirmButton = {
                androidx.compose.material3.Button(onClick = {
                    showPhotoTip = false
                    photoPickerLauncher.launch("image/*")
                }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4C8DFF), contentColor = androidx.compose.ui.graphics.Color.White)) { androidx.compose.material3.Text("Ok na to") }
            }
        )
    }
    }
}
