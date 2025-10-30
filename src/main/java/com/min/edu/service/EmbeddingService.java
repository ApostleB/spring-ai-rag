package com.min.edu.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingService {
    private final VectorStore vectorStore;

    public void processUploadPdf(MultipartFile file) throws IOException {
        // 1. 사용자가 업로드한 PDF파일을 임시 파일로 생성
        File tmpFile = File.createTempFile("uploaded", ".pdf");

        file.transferTo(tmpFile);
        Resource fileResource = new FileSystemResource(tmpFile);
        try {

            PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                    .withPageTopMargin(0) // PDF페이지 상단 여백 설정
                    .withPageExtractedTextFormatter(    //페이지에서 추출된 텍스트를 포맷팅 하는 방식 지정
                            ExtractedTextFormatter.builder()
                                    .withNumberOfBottomTextLinesToDelete(0) //페이지 상단에서 삭제할 텍스트 줄 수
                                    .build()) //
                    .withPagesPerDocument(1) // 한번에 처리할 수 있는 페이지 지정
                    .build();
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(fileResource, config);

            List<Document> documents = pdfReader.get();

            /*
                문서를 분할하기 위한 TokenTextSpliter

                파라미터 설명 순서대로
                defaultCunkSize (기본 청크 크기)
                minChunkSizeChars ( 청크의 최소 문자 크기 )
                minChunkLengthToEmbed ( 임베딩에 포함되기 위한 청크의 최소 길이 )
                maxNumChunks ( 생성할 수 있는 청크의 최대 개수 )
                keepSeparator (분리 기호 유지 여부 )

             */
            TokenTextSplitter splitter = new TokenTextSplitter(1000,400,10,5000,true);
            List<Document> splitDocuments = splitter.apply(documents);

            // PgVector Store에 저장
            vectorStore.accept(splitDocuments);

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            // 임시 파일 삭제
            tmpFile.delete();
        }
    }
}
