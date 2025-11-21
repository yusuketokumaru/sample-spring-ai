package com.example.demo.usecase

import org.springframework.stereotype.Component
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.ai.vectorstore.SearchRequest
import org.springframework.ai.document.Document
import org.springframework.ai.chat.client.ChatClient

@Component
class RAGQueryUseCase(
    private val vectorStore: VectorStore,
    private val chatClient: ChatClient
) {
    fun answer(query: String, namespace: String? = null, topK: Int = 5): String? {
//        // 1キャッシュ検索
//        val cacheRequest = SearchRequest.builder()
//            .query(query)
//            .topK(5)
//            .similarityThreshold(0.85)
//            .filterExpression("type == 'qa'")
//            .build()
//        val cacheDocs = vectorStore.similaritySearch(cacheRequest)
//
//        val bestCache = cacheDocs.maxByOrNull { it.score ?: 0.0 }
//        bestCache?.let {
//            return bestCache.text  // キャッシュヒットなら即返す
//        }

        // 1)回答を検索
        val searchRequest = SearchRequest.builder()
            .query(query)
            .topK(topK)
            .filterExpression("type != 'qa'")
            .build()

        // VectorStore から類似ドキュメント取得
        val docs = vectorStore.similaritySearch(searchRequest)

        // 3) RAG: 文書のコンテキスト取得
        val contextText = docs.joinToString("\n")

        val prompt = """
            あなたはアシスタントです。
            以下の情報のみを参考に質問に答えてください。
            情報にない場合は「この情報には答えがありません」と返してください。
            

            【情報】
            $contextText

            【質問】
            $query
        """.trimIndent()

        // LLM に問い合わせ
        val answer = chatClient.prompt().user(prompt).call().content()
//        answer?.let {
//            // 4) キャッシュとして保存（質問 + 回答）
//            vectorStore.add(
//                listOf(
//                    Document(
//                        it, mapOf(
//                            "query" to query as Any,
//                            "namespace" to (namespace ?: "") as Any,
//                            "type" to "qa" as Any // キャッシュかどうか識別
//                        )
//                    )
//                )
//            )
//        }
        return answer
    }
}
