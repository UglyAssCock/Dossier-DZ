package com.dossierdz.app.templates

import com.dossierdz.app.ui.motion.pressScale
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dossierdz.app.ads.AdMobManager
import com.dossierdz.app.ads.findActivity
import com.dossierdz.app.data.Dossier
import com.dossierdz.app.ui.theme.DzCrimsonRed
import com.dossierdz.app.ui.theme.DzForestGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class LetterFieldInputs(
    val fullName: String = "",
    val address: String = "",
    val phone: String = "",
    val cityWilaya: String = "",
    val recipientTitle: String = "",
    val customDetails: String = ""
)

object LetterTemplateExporter {

    private fun todayDateAr(): String =
        SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date())

    fun buildFormalArabicLetterLines(
        dossier: Dossier,
        inputs: LetterFieldInputs,
        includeExtendedVariant: Boolean
    ): List<String> {
        val subjectAr = dossier.title.ar
        val senderName = inputs.fullName.ifBlank { "........................................" }
        val senderAddr = inputs.address.ifBlank { "........................................" }
        val senderPhone = inputs.phone.ifBlank { "........................................" }
        val city = inputs.cityWilaya.ifBlank { "...................." }
        val recipient = inputs.recipientTitle.ifBlank { defaultRecipientFor(dossier.id) }
        val bodyParagraphs = buildBodyParagraphsAr(dossier.id, subjectAr, inputs.customDetails, includeExtendedVariant)

        return buildList {
            add("بسم الله الرحمن الرحيم")
            add("$city في: ${todayDateAr()}")
            add("")
            add("الاسم واللقب: $senderName")
            add("العنوان: $senderAddr")
            add("رقم الهاتف: $senderPhone")
            add("")
            add("إلى السيد(ة): $recipient")
            add("")
            add("الموضوع: $subjectAr")
            add("")
            add("سلام تام بوجود مولانا الإمام، وبعد،")
            addAll(bodyParagraphs)
            add("")
            add("المرفقات: ملف إداري مرفق بالوثائق الثبوتية اللازمة.")
            add("")
            add("وفي انتظار ردكم الإيجابي، تقبلوا مني سيدي(تي) فائق عبارات التقدير والاحترام.")
            add("")
            add("إمضاء المعني(ة):")
            add(if (inputs.fullName.isNotBlank()) inputs.fullName else "........................")

            if (includeExtendedVariant) {
                add("")
                add("--------------------------------------------------")
                add("Version Française (Modèle Bilingue Bonus) :")
                add("$city, le ${todayDateAr()}")
                add("Nom et Prénom : $senderName")
                add("Adresse : $senderAddr | Tél : $senderPhone")
                add("À l'attention de : Monsieur / Madame le Responsable compétent")
                add("Objet : ${dossier.title.fr}")
                add("Madame, Monsieur,")
                add("J'ai l'honneur de solliciter votre haute bienveillance afin de bien vouloir examiner ma présente demande relative à l'objet susmentionné (${dossier.title.fr}), appuyée par les pièces justificatives ci-jointes.")
                add("Dans l'attente d'une suite favorable, veuillez agréer, Madame, Monsieur, l'expression de ma profonde considération.")
                add("Signature : $senderName")
            }
        }
    }

    private fun defaultRecipientFor(dossierId: String): String = when (dossierId) {
        "tpl_social_housing_letter" -> "رئيس الدائرة / رئيس لجنة توزيع السكن"
        "tpl_building_permit_letter", "tpl_residence_cert_letter" -> "رئيس المجلس الشعبي البلدي"
        "tpl_surname_change_letter" -> "السيد وكيل الجمهورية لدى المحكمة المختصة"
        "tpl_social_aid_letter" -> "مدير النشاط الاجتماعي والتضامن / رئيس البلدية"
        else -> "مدير المؤسسة / رئيس المصلحة المختصة"
    }

    private fun buildBodyParagraphsAr(
        dossierId: String,
        subjectAr: String,
        customNote: String,
        extended: Boolean
    ): List<String> {
        val mainParagraph = when (dossierId) {
            "tpl_recruitment_letter", "tpl_job_application" ->
                "يشرّفني أن أتقدم إلى سيادتكم المحترمة بطلبي هذا قصد الترشح لمنصب عمل لدى مؤسستكم الموقرة، حيث إنني أستوفي المؤهلات العلمية والعملية المطلوبة وأتمتع بالجدية وروح المسؤولية لأداء المهام المنوطة بي على أكمل وجه."
            "tpl_exam_participation" ->
                "يشرّفني أن ألتمس من سيادتكم تسجيل ترشحي للمشاركة في المسابقة المفتوحة لدى هيئتكم، علماً أنني أتوفر على الشهادة والتخصص والشروط القانونية المحددة في إعلان المسابقة."
            "tpl_transfer_letter" ->
                "يشرّفني أن أتقدم إلى سيادتكم بطلب الموافقة على تحويلي الإداري نظراً لظروفي العائلية والاجتماعية المبررة في الوثائق المرفقة، بما يضمن استمرارية أدائي المهني في أحسن الظروف."
            "tpl_resignation_letter" ->
                "يؤسفني أن أتقدم إلى سيادتكم بطلب قبول استقالتي من منصبي الحالي لأسباب شخصية ومهنية، مع التزامي التام باحترام فترة الإشعار المسبق القانونية وتسليم المهام وفق الأصول المعمول بها."
            "tpl_leave_letter", "tpl_exceptional_leave" ->
                "يشرّفني أن ألتمس من سيادتكم الموافقة على منحي عطلة وفق الأحكام التنظيمية السارية، وذلك للأسباب المبينة في الوثائق التبريرية المرفقة بهذا الطلب."
            "tpl_work_cert_letter", "tpl_salary_cert_letter" ->
                "يشرّفني أن ألتمس من مصالحكم المختصة تسليمي الوثيقة الإدارية المذكورة في الموضوع لاستعمالها في ملف إداري في حدود ما يسمح به القانون."
            "tpl_social_housing_letter" ->
                "يشرّفني أن أتقدم إلى سيادتكم بطلب الاستفادة من سكن عمومي إيجاري (اجتماعي)، نظراً لوضعيتي السكنية والاجتماعية الموضحة في الملف المرفق واستيفائي للشروط القانونية المحددة."
            "tpl_admin_appeal_letter", "tpl_file_review_letter" ->
                "يشرّفني أن أرفع إلى سيادتكم هذا الطعن الإداري قصد التفضل بإعادة دراسة ملفي على ضوء المعطيات والوثائق التبريرية الجديدة المرفقة طيه."
            "tpl_building_permit_letter" ->
                "يشرّفني أن أتقدم إلى سيادتكم بطلب الحصول على رخصة بناء على القطعة الأرضية المرفق سند ملكيتها ومخططها الهندسي المعدّ من طرف مكتب دراسات معتمد."
            "tpl_admin_complaint" ->
                "يشرّفني أن أعرض على سيادتكم هذه العريضة الإدارية للتدخل قصد تسوية الوضعية الموضحة تفاصيلها ومستنداتها الثبوتية في المرفقات، وفق القوانين والتنظيمات السارية."
            else ->
                "يشرّفني أن أتقدم إلى سيادتكم المحترمة بطلبي هذا المتمثل في ($subjectAr)، راجياً منكم التفضل بدراسته واتخاذ الإجراءات اللازمة بشأنه وفق التنظيمات المعمول بها."
        }

        return buildList {
            add(mainParagraph)
            if (customNote.isNotBlank()) {
                add("تفاصيل إضافية: ${customNote.trim()}")
            }
            if (extended) {
                add("كما أحيطكم علماً أن كافة البيانات المصرح بها صحيحة ومرفقة بالنسخ القانونية الكاملة، وأضع نفسي تحت تصرف مصالحكم لتقديم أي توضيح إضافي عند الاقتضاء.")
            }
        }
    }

    /**
     * Generates a clean, printable A4 PDF bytes array using Android's native PdfDocument & RTL StaticLayout.
     */
    fun generatePdfBytes(lines: List<String>, copiesCount: Int = 1): ByteArray {
        val pdf = PdfDocument()
        val pageWidth = 595   // Standard A4 width at 72 DPI
        val pageHeight = 842  // Standard A4 height at 72 DPI
        val margin = 48

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(10, 104, 54)
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val fullText = lines.joinToString("\n")
        val contentWidth = pageWidth - (margin * 2)

        repeat(copiesCount.coerceIn(1, 3)) { copyIdx ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, copyIdx + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            // Subtle header accent line
            canvas.drawLine(
                margin.toFloat(),
                36f,
                (pageWidth - margin).toFloat(),
                36f,
                titlePaint
            )

            canvas.save()
            canvas.translate(margin.toFloat(), 52f)

            val staticLayout = StaticLayout.Builder
                .obtain(fullText, 0, fullText.length, textPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(6f, 1.25f)
                .setIncludePad(true)
                .build()

            staticLayout.draw(canvas)
            canvas.restore()
            pdf.finishPage(page)
        }

        val out = ByteArrayOutputStream()
        pdf.writeTo(out)
        pdf.close()
        return out.toByteArray()
    }

    /**
     * Generates a genuine OpenXML Microsoft Word (.docx) file with RTL Arabic (<w:bidi/>) paragraphs.
     */
    fun generateDocxBytes(lines: List<String>, copiesCount: Int = 1): ByteArray {
        val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>"""

        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        val docRelsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

        val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:docDefaults>
    <w:rPrDefault>
      <w:rPr>
        <w:rFonts w:ascii="Arial" w:hAnsi="Arial" w:cs="Arial"/>
        <w:sz w:val="26"/>
        <w:szCs w:val="28"/>
        <w:lang w:val="fr-FR" w:bidi="ar-DZ"/>
      </w:rPr>
    </w:rPrDefault>
  </w:docDefaults>
</w:styles>"""

        fun escapeXml(s: String): String = s
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        val paragraphsXml = buildString {
            val totalCopies = copiesCount.coerceIn(1, 3)
            for (copy in 0 until totalCopies) {
                lines.forEach { line ->
                    val isFrenchLine = line.firstOrNull()?.let { it in 'A'..'Z' || it in 'a'..'z' } == true
                    val isBold = line.startsWith("الموضوع:") || line.startsWith("إلى السيد") || line.startsWith("Objet :")
                    val align = if (isFrenchLine) "left" else "right"
                    val bidiTag = if (isFrenchLine) "" else "<w:bidi/>"
                    val boldTag = if (isBold) "<w:b/><w:bCs/>" else ""
                    val rtlRunTag = if (isFrenchLine) "" else "<w:rtl/>"

                    append("<w:p>")
                    append("<w:pPr>$bidiTag<w:jc w:val=\"$align\"/><w:spacing w:after=\"120\" w:line=\"320\" w:lineRule=\"auto\"/></w:pPr>")
                    if (line.isNotBlank()) {
                        append("<w:r><w:rPr>$boldTag$rtlRunTag</w:rPr><w:t xml:space=\"preserve\">${escapeXml(line)}</w:t></w:r>")
                    }
                    append("</w:p>")
                }
                if (copy < totalCopies - 1) {
                    append("<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>")
                }
            }
        }

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $paragraphsXml
    <w:sectPr>
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134"/>
      <w:bidi/>
    </w:sectPr>
  </w:body>
</w:document>"""

        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            fun putEntry(path: String, content: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            putEntry("[Content_Types].xml", contentTypesXml)
            putEntry("_rels/.rels", relsXml)
            putEntry("word/_rels/document.xml.rels", docRelsXml)
            putEntry("word/styles.xml", stylesXml)
            putEntry("word/document.xml", documentXml)
        }
        return out.toByteArray()
    }

    fun writeToUri(context: Context, uri: Uri, bytes: ByteArray): Boolean {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { os: OutputStream ->
                os.write(bytes)
                os.flush()
            } ?: error("Null OutputStream")
            true
        }.getOrDefault(false)
    }

    fun shareGeneratedFile(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ) {
        runCatching {
            val dir = File(context.cacheDir, "templates").apply { mkdirs() }
            val file = File(dir, fileName)
            file.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, fileName))
        }.onFailure {
            Toast.makeText(context, "تعذّر مشاركة الملف", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Interactive PDF & Word (.docx) Generator Card displayed on all 20 Administrative Letter Templates
 * (نماذج الطلبات الخطية) + Optional Voluntary Rewarded Ad Bonus Pack.
 */
@Composable
fun ReadyLetterExportSection(
    dossier: Dossier,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isBonusUnlocked by AdMobManager.isBonusTemplatesUnlocked.collectAsStateWithLifecycle()
    val isRewardedReady by AdMobManager.isRewardedAdReady.collectAsStateWithLifecycle()

    var fullName by rememberSaveable(dossier.id) { mutableStateOf("") }
    var address by rememberSaveable(dossier.id) { mutableStateOf("") }
    var phone by rememberSaveable(dossier.id) { mutableStateOf("") }
    var cityWilaya by rememberSaveable(dossier.id) { mutableStateOf("") }
    var recipientTitle by rememberSaveable(dossier.id) { mutableStateOf("") }
    var customDetails by rememberSaveable(dossier.id) { mutableStateOf("") }
    var useBonusExtendedMode by rememberSaveable(dossier.id) { mutableStateOf(false) }
    var showRewardConfirmDialog by remember { mutableStateOf(false) }

    var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        AdMobManager.isPerformingCriticalTask = false
        val bytes = pendingBytes
        if (uri != null && bytes != null) {
            scope.launch(Dispatchers.IO) {
                val ok = LetterTemplateExporter.writeToUri(context, uri, bytes)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        if (ok) "تم حفظ ملف PDF بنجاح" else "تعذّر حفظ ملف PDF",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val createDocxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
    ) { uri ->
        AdMobManager.isPerformingCriticalTask = false
        val bytes = pendingBytes
        if (uri != null && bytes != null) {
            scope.launch(Dispatchers.IO) {
                val ok = LetterTemplateExporter.writeToUri(context, uri, bytes)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        if (ok) "تم حفظ ملف Word (.docx) بنجاح" else "تعذّر حفظ ملف Word",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val currentInputs = LetterFieldInputs(
        fullName = fullName,
        address = address,
        phone = phone,
        cityWilaya = cityWilaya,
        recipientTitle = recipientTitle,
        customDetails = customDetails
    )

    val previewLines = remember(dossier.id, currentInputs, isBonusUnlocked, useBonusExtendedMode) {
        LetterTemplateExporter.buildFormalArabicLetterLines(
            dossier = dossier,
            inputs = currentInputs,
            includeExtendedVariant = isBonusUnlocked && useBonusExtendedMode
        )
    }

    if (showRewardConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRewardConfirmDialog = false },
            title = {
                Text(
                    text = "فتح الصيغ الإضافية والنسخ المتعددة (اختياري)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "مشاهدة هذا الإعلان اختيارية تماماً.\n\n" +
                        "ماذا ستحصل عليه بعد إكمال الإعلان؟\n" +
                        "• فتح الصيغة الإدارية الموسّعة + النسخة المزدوجة (عربي / فرنسي) لجميع نماذج الطلبات لمدة 24 ساعة.\n" +
                        "• إمكانية توليد ملف PDF أو Word يحتوي على عدة نسخ جاهزة دفعة واحدة.\n\n" +
                        "ملاحظة: النموذج الأساسي بصيغة PDF و Word متاح مجاناً دون الحاجة لمشاهدة أي إعلان."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRewardConfirmDialog = false
                        AdMobManager.showOptionalRewardedAd(
                            activity = context.findActivity(),
                            onRewardEarned = {
                                useBonusExtendedMode = true
                                Toast.makeText(
                                    context,
                                    "تم فتح الصيغ الإضافية والنسخة المزدوجة لمدة 24 ساعة",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            onAdUnavailable = {
                                Toast.makeText(
                                    context,
                                    "لا يتوفر إعلان مكافأة حالياً — يمكنك تحميل النموذج الأساسي مجاناً",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    },
                    modifier = Modifier.pressScale(),
                    colors = ButtonDefaults.buttonColors(containerColor = DzForestGreen)
                ) {
                    Icon(imageVector = Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاهدة الإعلان الاختياري")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRewardConfirmDialog = false }, modifier = Modifier.pressScale()) {
                    Text("لاحقاً")
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Optional Personalization & Ready Download Card (PDF & Word)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.5.dp, DzForestGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "تحميل النموذج الجاهز بصيغة PDF و Word (.docx)",
                    style = MaterialTheme.typography.titleMedium,
                    color = DzForestGreen,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "يمكنك تحميل النموذج فارغاً جاهزاً للطباعة والملء اليدوي فوراً، أو إدخال بياناتك أدناه ليتم إدراجها تلقائياً داخل ملف PDF وملف Word:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("الاسم واللقب (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cityWilaya,
                        onValueChange = { cityWilaya = it },
                        label = { Text("الولاية / البلدية") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الهاتف") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("العنوان") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = recipientTitle,
                    onValueChange = { recipientTitle = it },
                    label = { Text("الجهة المرسل إليها (تلقائي إن تُرك فارغاً)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = customDetails,
                    onValueChange = { customDetails = it },
                    label = { Text("تفاصيل إضافية تود إدراجها في الطلب (اختياري)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Standard Free Download Buttons: PDF + Word (.docx)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            // Suppress fullscreen ads during PDF generation & save
                            AdMobManager.isPerformingCriticalTask = true
                            val copies = if (isBonusUnlocked && useBonusExtendedMode) 2 else 1
                            scope.launch(Dispatchers.Default) {
                                val bytes = LetterTemplateExporter.generatePdfBytes(previewLines, copies)
                                withContext(Dispatchers.Main) {
                                    pendingBytes = bytes
                                    createPdfLauncher.launch("${dossier.id}.pdf")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).pressScale(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DzCrimsonRed)
                    ) {
                        Icon(imageVector = Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تحميل PDF", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            AdMobManager.isPerformingCriticalTask = true
                            val copies = if (isBonusUnlocked && useBonusExtendedMode) 2 else 1
                            scope.launch(Dispatchers.Default) {
                                val bytes = LetterTemplateExporter.generateDocxBytes(previewLines, copies)
                                withContext(Dispatchers.Main) {
                                    pendingBytes = bytes
                                    createDocxLauncher.launch("${dossier.id}.docx")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).pressScale(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8))
                    ) {
                        Icon(imageVector = Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تحميل Word", fontWeight = FontWeight.Bold)
                    }
                }

                // Quick Share Buttons (PDF / Word via FileProvider)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            AdMobManager.isPerformingCriticalTask = true
                            scope.launch(Dispatchers.Default) {
                                val bytes = LetterTemplateExporter.generatePdfBytes(previewLines, 1)
                                withContext(Dispatchers.Main) {
                                    LetterTemplateExporter.shareGeneratedFile(
                                        context = context,
                                        fileName = "${dossier.id}.pdf",
                                        mimeType = "application/pdf",
                                        bytes = bytes
                                    )
                                    AdMobManager.isPerformingCriticalTask = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة PDF")
                    }

                    OutlinedButton(
                        onClick = {
                            AdMobManager.isPerformingCriticalTask = true
                            scope.launch(Dispatchers.Default) {
                                val bytes = LetterTemplateExporter.generateDocxBytes(previewLines, 1)
                                withContext(Dispatchers.Main) {
                                    LetterTemplateExporter.shareGeneratedFile(
                                        context = context,
                                        fileName = "${dossier.id}.docx",
                                        mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        bytes = bytes
                                    )
                                    AdMobManager.isPerformingCriticalTask = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة Word")
                    }
                }
            }
        }

        // 2. Voluntary Rewarded Ad Bonus Unlock Card (Section 1E & 2 TEMPLATES)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        tint = DzForestGreen
                    )
                    Text(
                        text = if (isBonusUnlocked) {
                            "الصيغ الإضافية والنسخة المزدوجة مفعّلة"
                        } else {
                            "ميزة إضافية اختيارية: صيغة موسّعة + نسخة عربي/فرنسي"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isBonusUnlocked) {
                    FilledTonalButton(
                        onClick = { useBonusExtendedMode = !useBonusExtendedMode },
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            if (useBonusExtendedMode) {
                                "مفعّل حالياً: الصيغة الموسّعة + النسخة الفرنسية المزدوجة ونسختان للطباعة"
                            } else {
                                "تفعيل الصيغة الموسّعة والنسخة الفرنسية في الملف"
                            }
                        )
                    }
                } else {
                    Text(
                        text = "يمكنك اختيارياً مشاهدة إعلان قصير لفتح الصيغة الموسّعة والنسخة المزدوجة (عربي/فرنسي) وتوليد نسختين إداريتين معاً لمدة 24 ساعة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = { showRewardConfirmDialog = true },
                        modifier = Modifier.fillMaxWidth().pressScale(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(imageVector = Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isRewardedReady) {
                                "مشاهدة إعلان اختياري لفتح الصيغ الإضافية"
                            } else {
                                "فتح الصيغ الإضافية (إعلان مكافأة اختياري)"
                            }
                        )
                    }
                }
            }
        }

        // 3. Live Preview of the Formal Arabic Letter
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "معاينة نص الطلب الجاهز",
                        style = MaterialTheme.typography.labelMedium,
                        color = DzForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = previewLines.joinToString("\n"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
