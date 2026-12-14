package com.persist.reports.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.persist.reports.dto.PdfDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
public class PdfService {

    /**
     * Greate pdf from html template
     * @param pdfDTO
     * @return
     */
    public byte[] createPdf (PdfDTO pdfDTO){
        log.info("PdfService.createPdf ");
        try {
            Document document = new Document(PageSize.A4);
            document.setMargins(45, 45, 50, 50);
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();
            document.addAuthor("Persist");
            document.addCreator("Persists - creator");
            document.addSubject("Acta de entrega");
            document.addCreationDate();
            document.addTitle("Acta de entrega");

            // Nombre de archivo generado por el servidor: nunca se usa texto del cliente como
            // ruta (evita path traversal) y cada reporte tiene su propio logo (evita mezclas).
            String imageId = UUID.randomUUID().toString();
            try {
                this.convertImage(pdfDTO, imageId);

                String template = pdfDTO.isHasHeader() ? getHeader(imageId, pdfDTO.getProjectName()).concat(pdfDTO.getHtmlTemplate()) : pdfDTO.getHtmlTemplate();

                XMLWorkerHelper.getInstance()
                        .parseXHtml(writer, document, new StringReader(template));
                document.close();
            } finally {
                Files.deleteIfExists(imagePath(imageId));
            }

            return out.toByteArray();
        }catch (DocumentException ex) {
            log.error(ex.getMessage(), ex);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            e.printStackTrace();
        }
        return null;
    }

    public static Path imagePath(String imageId) {
        return Paths.get(System.getProperty("java.io.tmpdir"), imageId + ".jpg");
    }

    private void convertImage(PdfDTO pdfDTO, String imageId){
        try {
            if(!pdfDTO.isHasHeader()){
                return;
            }

            String images [] = pdfDTO.getBase64Image().split(",");

            if(images.length < 2){
                return;
            }

            byte[] decodedBytes = Base64.getDecoder().decode(images[1]);
            Files.write(imagePath(imageId), decodedBytes);
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
    }

    private String getHeader(String imageId, String name){
        return String.format("<p align='left'>" +
                "<img height='60px' style='object-fit: contain;' src='http://localhost:8082/api-report/v1/images/%s' alt='%s'/>" +
                "</p>", imageId, name);
    }

}
