# Real-Time RAG Chat Sample

Spring Boot + Spring AI + PostgreSQL(pgvector) + WebSocket + React

このプロジェクトは、Spring Boot + Spring AI を使った
リアルタイム RAG（Retrieval Augmented Generation）チャットアプリ のサンプルです。

PostgreSQL(pgvector) に保存した文書を検索し、
ChatClient が回答を生成します。
WebSocket を用いてリアルタイムにチャットが更新されます。

## ✨ 機能一覧

- LLM(ChatClient) を利用したチャット応答

- pgvector に保存した埋め込みを使った RAG 検索

- VectorStore に対して文書のアップロード・検索

- WebSocket によるリアルタイムチャット

- React ベースのチャット画面

c\* url で REST API を簡単に動作確認

##🚀 セットアップ

1. PostgreSQL + pgvector

```
   CREATE EXTENSION IF NOT EXISTS vector;
```

テーブルは Spring AI が自動生成（initialize-schema: true の場合）

▶️ Backend（Spring Boot）

起動：

./gradlew bootRun

## 📡 動作確認（curl）

### ■ 文書アップロード（埋め込み生成 → VectorStore 保存）

```
curl -X POST "http://localhost:8080/api/upload" \
-F "file=@sample.docx" \
-F "namespace=test"
```

レスポンス例：saved: test

### ■ RAG クエリ（文書ベース質問）

```
curl -X GET "http://localhost:8080/api/query" \
  -G \
  --data-urlencode "q=経費精算の締め切りは？" \
  --data-urlencode "namespace=test"
```
