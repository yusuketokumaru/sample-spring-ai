package com.example.demo.usecase

import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import org.springframework.ai.document.Document
import org.springframework.ai.vectorstore.VectorStore

@Component
class EmbeddingUseCase(
    private val vectorStore: VectorStore,
    private val fileTextExtractor: FileTextExtractor
) {
    fun embedFile(file: MultipartFile, namespace: String? = null): String {
        val fileName = file.originalFilename ?: "unknown"
        val text = fileTextExtractor.extractText(fileName, file.inputStream)

        val metadata = mutableMapOf("filename" to fileName as Any)
        metadata["namespace"] = namespace?: "other"

        vectorStore.add(listOf(Document(text, metadata)))
        return "Embedded $fileName"
    }
}
