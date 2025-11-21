"use client";

import { useEffect, useState, useRef } from "react";

interface Message {
  q: string;
  namespace?: string;
}

export default function Home() {
  const [messages, setMessages] = useState<
    { content: string; sender: "me" | "bot" }[]
  >([]);
  const [input, setInput] = useState("");
  const wsRef = useRef<WebSocket | null>(null);

  // WebSocket 接続
  useEffect(() => {
    wsRef.current = new WebSocket("ws://localhost:8080/ws/query");

    wsRef.current.onopen = () => console.log("WebSocket 接続成功");

    wsRef.current.onmessage = (event) => {
      setMessages((prev) => [...prev, { content: event.data, sender: "bot" }]);
    };

    wsRef.current.onclose = () => console.log("WebSocket 切断");
    wsRef.current.onerror = (err) => console.error("WebSocket エラー", err);

    return () => {
      if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
        wsRef.current.close();
      }
    };
  }, []);

  const sendMessage = () => {
    if (!input) return;
    const payload: Message = { q: input, namespace: "test" };

    if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify(payload));
      setMessages((prev) => [...prev, { content: input, sender: "me" }]);
      setInput("");
    } else {
      console.warn("WebSocket はまだ接続されていません");
    }
  };

  return (
    <div className="max-w-md mx-auto mt-10 p-4 bg-gray-50 rounded-xl shadow-lg flex flex-col space-y-4">
      {/* メッセージリスト */}
      <div className="flex-1 overflow-y-auto h-80 p-4 bg-white rounded-lg shadow-inner space-y-2">
        {messages.length === 0 && (
          <p className="text-gray-400 text-center">
            まだメッセージはありません
          </p>
        )}
        {messages.map((m, i) => (
          <div
            key={i}
            className={`p-2 rounded-xl max-w-[80%] wrap-break-word shadow ${
              m.sender === "me"
                ? "bg-blue-500 text-white ml-auto"
                : "bg-pink-100 text-gray-800 mr-auto"
            }`}
          >
            {m.sender === "me"
              ? `自分: ${m.content}`
              : `カスタマー: ${m.content}`}
          </div>
        ))}
      </div>

      {/* 入力フォーム */}
      <div className="flex space-x-2">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && sendMessage()}
          placeholder="質問を入力..."
          className="flex-1 p-3 rounded-xl border border-gray-300 focus:outline-none focus:ring-2 focus:ring-blue-400 shadow-sm"
        />
        <button
          onClick={sendMessage}
          className="px-4 py-3 bg-blue-500 text-white rounded-xl shadow hover:bg-blue-600 transition-colors"
        >
          送信
        </button>
      </div>
    </div>
  );
}
