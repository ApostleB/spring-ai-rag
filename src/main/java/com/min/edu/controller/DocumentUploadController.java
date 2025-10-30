package com.min.edu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.min.edu.service.EmbeddingService;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/documents")
public class DocumentUploadController {

    private final ChatModel chatModel;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        System.out.println("업로드 진입");
        try {
            embeddingService.processUploadPdf(file);
            System.out.println("UPLOAD PDF OK");
            return ResponseEntity.ok("UPLOAD PDF OK");
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("UPLOAD PDF ERROR : \n" + e.getMessage() + "\n\n");
        }
    }

    //"회사" 라는 단어를 벡터로 임베딩하고 값을 확인 및 테스트 하기 위해서 작성
    @PostMapping("/save")
    public ResponseEntity<String> embedAndStore(@RequestParam String text) {
        try {
            if(text == null || text.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("텍스트를 입력해주세요");
            }

            //1. Document 객체 생성
            Document document = new Document(text);

            //2. 선택적인 메타데이터 생성
            document.getMetadata().put("source", "embeding-api");

            //3. List <Document> 형태로 감싸서 저장
            vectorStore.accept(List.of(document));

            return ResponseEntity.ok("입력한 문장이 벡터 DB에 저장되었습니다.");
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("저장 중 오류 발생 : " + e.getMessage());
        }
    }
}
