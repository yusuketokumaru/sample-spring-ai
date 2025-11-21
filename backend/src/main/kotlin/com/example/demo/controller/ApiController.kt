package com.example.demo.controller

import com.example.demo.usecase.EmbeddingUseCase
import com.example.demo.usecase.RAGQueryUseCase
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile


@RestController
@RequestMapping("/api")
class ApiController(
    private val embeddingUseCase: EmbeddingUseCase,
    private val ragQueryUseCase: RAGQueryUseCase
) {
    @PostMapping("/upload")
    fun upload(@RequestParam file: MultipartFile, @RequestParam(required = false) namespace: String?):String {
        return embeddingUseCase.embedFile(file, namespace)
    }


    @GetMapping("/query")
    fun query(@RequestParam q: String, @RequestParam(required = false) namespace: String?):String?{
        return  ragQueryUseCase.answer(q, namespace)
    }

}
