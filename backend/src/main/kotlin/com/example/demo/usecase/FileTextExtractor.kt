package com.example.demo.usecase


import org.apache.pdfbox.Loader
import org.apache.pdfbox.text.PDFTextStripper
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.InputStream
import org.springframework.stereotype.Component

@Component
class FileTextExtractor {

    fun extractText(fileName: String, inputStream: InputStream): String {

        return when {
            fileName.endsWith(".pdf", ignoreCase = true) -> extractPdf(inputStream)
            fileName.endsWith(".docx", ignoreCase = true) -> extractDocx(inputStream)
            else -> throw IllegalArgumentException("Unsupported file type: $fileName")
        }
    }

    private fun extractPdf(inputStream: InputStream): String {
        val bytes = inputStream.readAllBytes()
        Loader.loadPDF(bytes).use { doc ->
            return PDFTextStripper().getText(doc)
        }
    }

    private fun extractDocx(inputStream: InputStream): String {
        XWPFDocument(inputStream).use { doc ->
            return doc.paragraphs.joinToString("\n") { it.text }
        }
    }
}
